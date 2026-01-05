package com.qiniu.android.http.dns;

import com.qiniu.android.dns.DnsManager;
import com.qiniu.android.dns.Domain;
import com.qiniu.android.dns.IResolver;
import com.qiniu.android.dns.NetworkInfo;
import com.qiniu.android.dns.Record;
import com.qiniu.android.dns.http.DnspodFree;
import com.qiniu.android.utils.Constants;
import com.qiniu.android.utils.Utils;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class HappyDns implements Dns {
    private DnsManager dnsManager;

    interface DnsQueryErrorHandler extends DnsManager.QueryErrorHandler {
    }

    public HappyDns() {
        IResolver[] resolvers = {new SystemResolver(), new DnspodFree()};
        this.dnsManager = new DnsManager(NetworkInfo.normal, resolvers);
    }

    void setQueryErrorHandler(DnsQueryErrorHandler handler) {
        this.dnsManager.queryErrorHandler = handler;
    }

    @Override // com.qiniu.android.http.dns.Dns
    public List<IDnsNetworkAddress> lookup(String hostname) throws UnknownHostException {
        String source;
        Domain domain = new Domain(hostname);
        List<IDnsNetworkAddress> addressList = null;
        try {
            Record[] records = this.dnsManager.queryRecords(domain);
            if (records != null && records.length > 0) {
                addressList = new ArrayList<>();
                for (Record record : records) {
                    if (record.source == Record.Source.System) {
                        source = DataSQLiteHelper.TB_NAME_SYSTEM;
                    } else if (record.source == Record.Source.DnspodFree || record.source == Record.Source.DnspodEnterprise) {
                        source = "httpdns";
                    } else if (record.source == Record.Source.Unknown) {
                        source = Constants.NETWORK_CLASS_UNKNOWN;
                    } else {
                        source = "customized";
                    }
                    DnsNetworkAddress address = new DnsNetworkAddress(hostname, record.value, Long.valueOf(record.ttl), source, Long.valueOf(record.timeStamp));
                    addressList.add(address);
                }
            }
        } catch (IOException e) {
        }
        return addressList;
    }

    private static class SystemResolver implements IResolver {
        private SystemResolver() {
        }

        @Override // com.qiniu.android.dns.IResolver
        public Record[] resolve(Domain domain, NetworkInfo info) throws IOException {
            long timestamp = Utils.currentTimestamp();
            ArrayList<Record> records = new ArrayList<>();
            List<InetAddress> inetAddresses = new SystemDns().lookupInetAddress(domain.domain);
            for (InetAddress inetAddress : inetAddresses) {
                Record record = new Record(inetAddress.getHostAddress(), 1, 120, timestamp, Record.Source.System);
                records.add(record);
            }
            return (Record[]) records.toArray(new Record[0]);
        }
    }
}
