package com.qiniu.android.http.dns;

import com.qiniu.android.common.Config;
import com.qiniu.android.common.FixedZone;
import com.qiniu.android.common.Zone;
import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.common.ZonesInfo;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.dns.HappyDns;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.storage.GlobalConfiguration;
import com.qiniu.android.storage.UpToken;
import com.qiniu.android.utils.AndroidNetwork;
import com.qiniu.android.utils.Utils;
import com.qiniu.android.utils.Wait;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONException;

/* loaded from: classes2.dex */
public class DnsPrefetcher {
    private static final DnsPrefetcher dnsPrefetcher = new DnsPrefetcher();
    private final HappyDns happyDns;
    public String lastPrefetchErrorMessage;
    private boolean isPrefetching = false;
    private DnsCacheInfo dnsCacheInfo = null;
    private ConcurrentHashMap<String, List<IDnsNetworkAddress>> addressDictionary = new ConcurrentHashMap<>();

    private DnsPrefetcher() {
        HappyDns happyDns = new HappyDns();
        this.happyDns = happyDns;
        happyDns.setQueryErrorHandler(new HappyDns.DnsQueryErrorHandler() { // from class: com.qiniu.android.http.dns.DnsPrefetcher.1
            @Override // com.qiniu.android.dns.DnsManager.QueryErrorHandler
            public void queryError(Exception e, String host) {
                DnsPrefetcher.this.lastPrefetchErrorMessage = e.getMessage();
            }
        });
    }

    public static DnsPrefetcher getInstance() {
        return dnsPrefetcher;
    }

    public boolean recoverCache() throws SocketException {
        byte[] data;
        try {
            DnsCacheFile recorder = new DnsCacheFile(GlobalConfiguration.getInstance().dnsCacheDir);
            String localIp = AndroidNetwork.getHostIP();
            if (localIp == null || localIp.length() == 0 || (data = recorder.get(localIp)) == null) {
                return true;
            }
            return recoverDnsCache(data);
        } catch (IOException e) {
            return true;
        }
    }

    public void localFetch() throws JSONException, IOException {
        if (!prepareToPreFetch()) {
            return;
        }
        preFetchHosts(getLocalPreHost());
        recorderDnsCache();
        endPreFetch();
    }

    public boolean checkAndPrefetchDnsIfNeed(Zone currentZone, UpToken token) throws JSONException, IOException {
        if (!prepareToPreFetch()) {
            return false;
        }
        preFetchHosts(getCurrentZoneHosts(currentZone, token));
        recorderDnsCache();
        endPreFetch();
        return true;
    }

    public void invalidNetworkAddress(IDnsNetworkAddress address) {
        if (address == null || address.getHostValue() == null) {
            return;
        }
        String host = address.getHostValue();
        List<IDnsNetworkAddress> addressList = this.addressDictionary.get(host);
        ArrayList<IDnsNetworkAddress> addressListNew = new ArrayList<>();
        for (IDnsNetworkAddress addressP : addressList) {
            if (!addressP.getIpValue().equals(addressP.getIpValue())) {
                addressListNew.add(addressP);
            }
        }
        this.addressDictionary.put(host, addressListNew);
    }

    public List<IDnsNetworkAddress> getInetAddressByHost(String host) {
        List<IDnsNetworkAddress> addressList;
        if (isDnsOpen() && (addressList = this.addressDictionary.get(host)) != null && addressList.size() > 0) {
            return addressList;
        }
        return null;
    }

    public void checkWhetherCachedDnsValid() throws JSONException, IOException {
        if (!prepareToPreFetch()) {
            return;
        }
        preFetchHosts((String[]) this.addressDictionary.keySet().toArray(new String[0]));
        recorderDnsCache();
        endPreFetch();
    }

    private synchronized boolean prepareToPreFetch() {
        if (!isDnsOpen()) {
            return false;
        }
        if (isPrefetching()) {
            return false;
        }
        String localIp = AndroidNetwork.getHostIP();
        if (localIp == null || getDnsCacheInfo() == null || !localIp.equals(getDnsCacheInfo().getLocalIp())) {
            clearPreHosts();
        }
        setPrefetching(true);
        return true;
    }

    private void endPreFetch() {
        setPrefetching(false);
    }

    private void preFetchHosts(String[] fetchHosts) {
        String[] nextFetchHosts = preFetchHosts(fetchHosts, GlobalConfiguration.getInstance().dns);
        preFetchHosts(nextFetchHosts, this.happyDns);
    }

    private String[] preFetchHosts(String[] preHosts, Dns dns) {
        if (preHosts == null || preHosts.length == 0) {
            return null;
        }
        if (dns == null) {
            return preHosts;
        }
        ArrayList<String> failHosts = new ArrayList<>();
        for (String host : preHosts) {
            int rePreNum = 0;
            boolean isSuccess = false;
            while (true) {
                if (rePreNum >= GlobalConfiguration.getInstance().dnsRepreHostNum) {
                    break;
                }
                if (preFetchHost(host, dns)) {
                    isSuccess = true;
                    break;
                }
                rePreNum++;
            }
            if (!isSuccess) {
                failHosts.add(host);
            }
        }
        return (String[]) failHosts.toArray(new String[0]);
    }

    private boolean preFetchHost(String preHost, Dns dns) {
        if (preHost == null || preHost.length() == 0) {
            return false;
        }
        List<IDnsNetworkAddress> preAddressList = this.addressDictionary.get(preHost);
        if (preAddressList != null && preAddressList.size() > 0) {
            return true;
        }
        List<IDnsNetworkAddress> addressList = new ArrayList<>();
        try {
            List<IDnsNetworkAddress> preIAddressList = dns.lookup(preHost);
            if (preIAddressList != null && preIAddressList.size() > 0) {
                for (IDnsNetworkAddress preIAddress : preIAddressList) {
                    DnsNetworkAddress address = new DnsNetworkAddress(preIAddress.getHostValue(), preIAddress.getIpValue(), Long.valueOf(preIAddress.getTtlValue() != null ? preIAddress.getTtlValue().longValue() : GlobalConfiguration.getInstance().dnsCacheTime), preIAddress.getSourceValue(), preIAddress.getTimestampValue());
                    addressList.add(address);
                }
            }
        } catch (UnknownHostException e) {
        }
        if (addressList.size() <= 0) {
            return false;
        }
        this.addressDictionary.put(preHost, addressList);
        return true;
    }

    private boolean recoverDnsCache(byte[] data) throws JSONException {
        DnsCacheInfo dnsCacheInfo = DnsCacheInfo.createDnsCacheInfoByData(data);
        if (dnsCacheInfo == null || dnsCacheInfo.getInfo() == null || dnsCacheInfo.getInfo().size() == 0) {
            return false;
        }
        this.addressDictionary.putAll(dnsCacheInfo.getInfo());
        dnsCacheInfo.setInfo(this.addressDictionary);
        setDnsCacheInfo(dnsCacheInfo);
        return false;
    }

    private boolean recorderDnsCache() throws JSONException, IOException {
        String currentTime = Utils.currentTimestamp() + "";
        String localIp = AndroidNetwork.getHostIP();
        if (localIp == null) {
            return false;
        }
        DnsCacheInfo dnsCacheInfo = new DnsCacheInfo(currentTime, localIp, this.addressDictionary);
        try {
            DnsCacheFile recorder = new DnsCacheFile(GlobalConfiguration.getInstance().dnsCacheDir);
            setDnsCacheInfo(dnsCacheInfo);
            byte[] data = dnsCacheInfo.toJsonData();
            if (data == null) {
                return false;
            }
            recorder.set(dnsCacheInfo.cacheKey(), data);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private void clearPreHosts() {
        this.addressDictionary.clear();
    }

    private String[] getLocalPreHost() {
        ArrayList<String> localHosts = new ArrayList<>();
        String[] fixedHosts = getFixedZoneHosts();
        localHosts.addAll(Arrays.asList(fixedHosts));
        localHosts.add(Config.preQueryHost00);
        localHosts.add(Config.preQueryHost01);
        localHosts.add(Config.upLogURL);
        return (String[]) localHosts.toArray(new String[0]);
    }

    private String[] getCurrentZoneHosts(Zone currentZone, UpToken token) throws InterruptedException {
        if (currentZone == null || token == null) {
            return null;
        }
        final Wait wait = new Wait();
        currentZone.preQuery(token, new Zone.QueryHandler() { // from class: com.qiniu.android.http.dns.DnsPrefetcher.2
            @Override // com.qiniu.android.common.Zone.QueryHandler
            public void complete(int code, ResponseInfo responseInfo, UploadRegionRequestMetrics metrics) {
                wait.stopWait();
            }
        });
        wait.startWait();
        ZonesInfo autoZonesInfo = currentZone.getZonesInfo(token);
        ArrayList<String> autoHosts = new ArrayList<>();
        if (autoZonesInfo != null && autoZonesInfo.zonesInfo != null && autoZonesInfo.zonesInfo.size() > 0) {
            Iterator<ZoneInfo> it = autoZonesInfo.zonesInfo.iterator();
            while (it.hasNext()) {
                ZoneInfo zoneInfo = it.next();
                if (zoneInfo != null && zoneInfo.allHosts != null) {
                    autoHosts.addAll(zoneInfo.allHosts);
                }
            }
        }
        return (String[]) autoHosts.toArray(new String[0]);
    }

    private String[] getFixedZoneHosts() {
        ArrayList<String> localHosts = new ArrayList<>();
        FixedZone fixedZone = FixedZone.localsZoneInfo();
        ZonesInfo zonesInfo = fixedZone.getZonesInfo(null);
        Iterator<ZoneInfo> it = zonesInfo.zonesInfo.iterator();
        while (it.hasNext()) {
            ZoneInfo zoneInfo = it.next();
            if (zoneInfo != null && zoneInfo.allHosts != null) {
                localHosts.addAll(zoneInfo.allHosts);
            }
        }
        return (String[]) localHosts.toArray(new String[0]);
    }

    private String[] getCacheHosts() {
        return (String[]) this.addressDictionary.keySet().toArray(new String[0]);
    }

    public boolean isDnsOpen() {
        return GlobalConfiguration.getInstance().isDnsOpen;
    }

    public synchronized boolean isPrefetching() {
        return this.isPrefetching;
    }

    private synchronized void setPrefetching(boolean isPrefetching) {
        this.isPrefetching = isPrefetching;
    }

    private synchronized DnsCacheInfo getDnsCacheInfo() {
        return this.dnsCacheInfo;
    }

    private synchronized void setDnsCacheInfo(DnsCacheInfo dnsCacheInfo) {
        this.dnsCacheInfo = dnsCacheInfo;
    }
}
