package com.qiniu.android.dns;

import android.os.Build;
import com.qiniu.android.dns.Record;
import com.qiniu.android.dns.http.DomainNotOwn;
import com.qiniu.android.dns.local.Hosts;
import com.qiniu.android.dns.util.LruCache;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.commons.cli.HelpFormatter;

/* loaded from: classes2.dex */
public final class DnsManager {
    private final LruCache<String, Record[]> cache;
    private final Hosts hosts;
    private volatile int index;
    private volatile NetworkInfo info;
    public QueryErrorHandler queryErrorHandler;
    private final IResolver[] resolvers;
    private final IpSorter sorter;

    public interface QueryErrorHandler {
        void queryError(Exception exc, String str);
    }

    public DnsManager(NetworkInfo info, IResolver[] resolvers) {
        this(info, resolvers, null);
    }

    public DnsManager(NetworkInfo info, IResolver[] resolvers, IpSorter sorter) {
        this.hosts = new Hosts();
        this.info = null;
        this.index = 0;
        this.info = info == null ? NetworkInfo.normal : info;
        this.resolvers = (IResolver[]) resolvers.clone();
        this.cache = new LruCache<>();
        this.sorter = sorter == null ? new DummySorter() : sorter;
    }

    private static Record[] trimCname(Record[] records) {
        ArrayList<Record> a = new ArrayList<>(records.length);
        for (Record r : records) {
            if (r != null && r.type == 1) {
                a.add(r);
            }
        }
        return (Record[]) a.toArray(new Record[a.size()]);
    }

    private static void rotate(Record[] records) {
        if (records != null && records.length > 1) {
            Record first = records[0];
            System.arraycopy(records, 1, records, 0, records.length - 1);
            records[records.length - 1] = first;
        }
    }

    private static String[] records2Ip(Record[] records) {
        if (records == null || records.length == 0) {
            return null;
        }
        ArrayList<String> a = new ArrayList<>(records.length);
        for (Record r : records) {
            a.add(r.value);
        }
        if (a.size() == 0) {
            return null;
        }
        return (String[]) a.toArray(new String[a.size()]);
    }

    public static boolean validIP(String ip) {
        if (ip == null || ip.length() < 7 || ip.length() > 15 || ip.contains(HelpFormatter.DEFAULT_OPT_PREFIX)) {
            return false;
        }
        try {
            int y = ip.indexOf(46);
            if (y != -1 && Integer.parseInt(ip.substring(0, y)) > 255) {
                return false;
            }
            int y2 = y + 1;
            int x = ip.indexOf(46, y2);
            if (x != -1 && Integer.parseInt(ip.substring(y2, x)) > 255) {
                return false;
            }
            int x2 = x + 1;
            int y3 = ip.indexOf(46, x2);
            if (y3 != -1 && Integer.parseInt(ip.substring(x2, y3)) > 255 && Integer.parseInt(ip.substring(y3 + 1, ip.length() - 1)) > 255) {
                if (ip.charAt(ip.length() - 1) != '.') {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean needHttpDns() {
        try {
            TimeZone zone = TimeZone.getDefault();
            String id = zone.getID();
            if (!"Asia/Shanghai".equals(id) && !"Asia/Chongqing".equals(id) && !"Asia/Harbin".equals(id)) {
                if (!"Asia/Urumqi".equals(id)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String[] query(String domain) throws IOException {
        return query(new Domain(domain));
    }

    public String[] query(Domain domain) throws IOException {
        if (domain == null) {
            throw new IOException("null domain");
        }
        if (domain.domain == null || domain.domain.trim().length() == 0) {
            throw new IOException("empty domain " + domain.domain);
        }
        if (validIP(domain.domain)) {
            return new String[]{domain.domain};
        }
        String[] r = queryInternal(domain);
        if (r == null || r.length <= 1) {
            return r;
        }
        return this.sorter.sort(r);
    }

    public Record[] queryRecords(String domain) throws IOException {
        return queryRecords(new Domain(domain));
    }

    public Record[] queryRecords(Domain domain) throws IOException {
        if (domain == null) {
            throw new IOException("null domain");
        }
        if (domain.domain == null || domain.domain.trim().length() == 0) {
            throw new IOException("empty domain " + domain.domain);
        }
        if (validIP(domain.domain)) {
            Record record = new Record(domain.domain, 1, 600, new Date().getTime(), Record.Source.Unknown);
            return new Record[]{record};
        }
        return queryRecordInternal(domain);
    }

    private String[] queryInternal(Domain domain) throws IOException {
        Record[] records = queryRecordInternal(domain);
        if (records == null || records.length == 0) {
            return null;
        }
        return records2Ip(records);
    }

    private Record[] queryRecordInternal(Domain domain) throws IOException {
        String[] rs;
        String[] ret;
        Record[] records = null;
        if (domain.hostsFirst && (ret = this.hosts.query(domain, this.info)) != null && ret.length != 0) {
            Record[] records2 = new Record[ret.length];
            for (int i = 0; i < ret.length; i++) {
                records2[i] = new Record(ret[i], 1, 600, new Date().getTime(), Record.Source.Unknown);
            }
            return records2;
        }
        synchronized (this.cache) {
            if (this.info.equals(NetworkInfo.normal) && Network.isNetworkChanged()) {
                this.cache.clear();
                synchronized (this.resolvers) {
                    this.index = 0;
                }
            } else {
                records = this.cache.get(domain.domain);
                if (records != null && records.length != 0) {
                    if (!records[0].isExpired()) {
                        if (records.length > 1) {
                            rotate(records);
                        }
                        return records;
                    }
                    records = null;
                }
            }
            IOException lastE = null;
            int firstOk = this.index;
            int i2 = 0;
            while (true) {
                IResolver[] iResolverArr = this.resolvers;
                if (i2 >= iResolverArr.length) {
                    break;
                }
                int pos = (firstOk + i2) % iResolverArr.length;
                NetworkInfo before = this.info;
                String ip = Network.getIp();
                try {
                    records = this.resolvers[pos].resolve(domain, this.info);
                } catch (DomainNotOwn e) {
                } catch (IOException e2) {
                    lastE = e2;
                    e2.printStackTrace();
                    QueryErrorHandler queryErrorHandler = this.queryErrorHandler;
                    if (queryErrorHandler != null) {
                        queryErrorHandler.queryError(e2, domain.domain);
                    }
                } catch (Exception e22) {
                    if (Build.VERSION.SDK_INT >= 9) {
                        lastE = new IOException(e22);
                    }
                    e22.printStackTrace();
                    QueryErrorHandler queryErrorHandler2 = this.queryErrorHandler;
                    if (queryErrorHandler2 != null) {
                        queryErrorHandler2.queryError(e22, domain.domain);
                    }
                }
                String ip2 = Network.getIp();
                if (this.info != before || ((records != null && records.length != 0) || !ip.equals(ip2))) {
                    break;
                }
                synchronized (this.resolvers) {
                    if (this.index == firstOk) {
                        this.index++;
                        if (this.index == this.resolvers.length) {
                            this.index = 0;
                        }
                    }
                }
                i2++;
            }
            if (records == null || records.length == 0) {
                if (!domain.hostsFirst && (rs = this.hosts.query(domain, this.info)) != null && rs.length != 0) {
                    Record[] records3 = new Record[rs.length];
                    for (int i3 = 0; i3 < rs.length; i3++) {
                        records3[i3] = new Record(rs[i3], 1, 600, new Date().getTime(), Record.Source.Unknown);
                    }
                    return records3;
                }
                if (lastE != null) {
                    throw lastE;
                }
                IOException e3 = new UnknownHostException(domain.domain);
                QueryErrorHandler queryErrorHandler3 = this.queryErrorHandler;
                if (queryErrorHandler3 != null) {
                    queryErrorHandler3.queryError(e3, domain.domain);
                    throw e3;
                }
                throw e3;
            }
            Record[] records4 = trimCname(records);
            if (records4.length == 0) {
                throw new UnknownHostException("no A records");
            }
            synchronized (this.cache) {
                this.cache.put(domain.domain, records4);
            }
            return records4;
        }
    }

    public InetAddress[] queryInetAdress(Domain domain) throws IOException {
        String[] ips = query(domain);
        InetAddress[] addresses = new InetAddress[ips.length];
        for (int i = 0; i < ips.length; i++) {
            addresses[i] = InetAddress.getByName(ips[i]);
        }
        return addresses;
    }

    public void onNetworkChange(NetworkInfo info) {
        clearCache();
        this.info = info == null ? NetworkInfo.normal : info;
        synchronized (this.resolvers) {
            this.index = 0;
        }
    }

    private void clearCache() {
        synchronized (this.cache) {
            this.cache.clear();
        }
    }

    public DnsManager putHosts(String domain, String ip, int provider) {
        this.hosts.put(domain, new Hosts.Value(ip, provider));
        return this;
    }

    public DnsManager putHosts(String domain, String ip) {
        this.hosts.put(domain, ip);
        return this;
    }

    private static class DummySorter implements IpSorter {
        private AtomicInteger pos;

        private DummySorter() {
            this.pos = new AtomicInteger();
        }

        @Override // com.qiniu.android.dns.IpSorter
        public String[] sort(String[] ips) {
            return ips;
        }
    }
}
