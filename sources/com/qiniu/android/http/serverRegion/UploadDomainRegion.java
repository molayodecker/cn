package com.qiniu.android.http.serverRegion;

import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.dns.DnsPrefetcher;
import com.qiniu.android.http.dns.IDnsNetworkAddress;
import com.qiniu.android.http.request.IUploadRegion;
import com.qiniu.android.http.request.IUploadServer;
import com.qiniu.android.storage.GlobalConfiguration;
import com.qiniu.android.utils.Utils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class UploadDomainRegion implements IUploadRegion {
    private HashMap<String, UploadServerDomain> domainHashMap;
    private ArrayList<String> domainHostList;
    private boolean hasGot;
    private boolean isAllFrozen;
    private HashMap<String, UploadServerDomain> oldDomainHashMap;
    private ArrayList<String> oldDomainHostList;
    private UploadServerFreezeManager partialFreezeManager = new UploadServerFreezeManager();
    private ZoneInfo zoneInfo;

    @Override // com.qiniu.android.http.request.IUploadRegion
    public boolean isValid() {
        return !this.isAllFrozen && (this.domainHostList.size() > 0 || this.oldDomainHostList.size() > 0);
    }

    @Override // com.qiniu.android.http.request.IUploadRegion
    public ZoneInfo getZoneInfo() {
        return this.zoneInfo;
    }

    @Override // com.qiniu.android.http.request.IUploadRegion
    public void setupRegionData(ZoneInfo zoneInfo) {
        if (zoneInfo == null) {
            return;
        }
        this.zoneInfo = zoneInfo;
        this.isAllFrozen = false;
        ArrayList<String> domainHostList = new ArrayList<>();
        if (zoneInfo.domains != null) {
            domainHostList.addAll(zoneInfo.domains);
        }
        this.domainHostList = domainHostList;
        this.domainHashMap = createDomainDictionary(domainHostList);
        ArrayList<String> oldDomainHostList = new ArrayList<>();
        if (zoneInfo.old_domains != null) {
            oldDomainHostList.addAll(zoneInfo.old_domains);
        }
        this.oldDomainHostList = oldDomainHostList;
        this.oldDomainHashMap = createDomainDictionary(oldDomainHostList);
    }

    @Override // com.qiniu.android.http.request.IUploadRegion
    public IUploadServer getNextServer(boolean isOldServer, ResponseInfo responseInfo, IUploadServer freezeServer) throws NumberFormatException {
        if (this.isAllFrozen) {
            return null;
        }
        freezeServerIfNeed(responseInfo, freezeServer);
        ArrayList<String> hostList = isOldServer ? this.oldDomainHostList : this.domainHostList;
        HashMap<String, UploadServerDomain> domainInfo = isOldServer ? this.oldDomainHashMap : this.domainHashMap;
        IUploadServer server = null;
        Iterator<String> it = hostList.iterator();
        while (it.hasNext()) {
            String host = it.next();
            UploadServerDomain domain = domainInfo.get(host);
            if (domain != null) {
                server = domain.getServer(new UploadServerFreezeManager[]{this.partialFreezeManager, UploadServerFreezeManager.getInstance()});
            }
            if (server != null) {
                break;
            }
        }
        if (server == null && !this.hasGot && hostList.size() > 0) {
            double dRandom = Math.random();
            double size = hostList.size();
            Double.isNaN(size);
            int index = (int) (dRandom * size);
            String host2 = hostList.get(index);
            UploadServerDomain domain2 = domainInfo.get(host2);
            if (domain2 != null) {
                server = domain2.getOneServer();
            }
            unfreezeServer(server);
        }
        this.hasGot = true;
        if (server == null) {
            this.isAllFrozen = true;
        }
        return server;
    }

    private void freezeServerIfNeed(ResponseInfo responseInfo, IUploadServer freezeServer) {
        if (responseInfo == null || freezeServer == null || freezeServer.getServerId() == null) {
            return;
        }
        if (!responseInfo.canConnectToHost() || responseInfo.isHostUnavailable()) {
            UploadServerDomain domain = this.domainHashMap.get(freezeServer.getServerId());
            if (domain != null) {
                domain.freeze(freezeServer.getIp(), this.partialFreezeManager, GlobalConfiguration.getInstance().partialHostFrozenTime);
            }
            UploadServerDomain domain2 = this.oldDomainHashMap.get(freezeServer.getServerId());
            if (domain2 != null) {
                domain2.freeze(freezeServer.getIp(), this.partialFreezeManager, GlobalConfiguration.getInstance().partialHostFrozenTime);
            }
        }
        if (responseInfo.isHostUnavailable()) {
            UploadServerDomain domain3 = this.domainHashMap.get(freezeServer.getServerId());
            if (domain3 != null) {
                domain3.freeze(freezeServer.getIp(), UploadServerFreezeManager.getInstance(), GlobalConfiguration.getInstance().globalHostFrozenTime);
            }
            UploadServerDomain domain4 = this.oldDomainHashMap.get(freezeServer.getServerId());
            if (domain4 != null) {
                domain4.freeze(freezeServer.getIp(), UploadServerFreezeManager.getInstance(), GlobalConfiguration.getInstance().globalHostFrozenTime);
            }
        }
    }

    private void unfreezeServer(IUploadServer freezeServer) {
        if (freezeServer == null || freezeServer.getServerId() == null) {
            return;
        }
        UploadServerDomain domain = this.domainHashMap.get(freezeServer.getServerId());
        if (domain != null) {
            domain.unfreeze(freezeServer.getIp(), new UploadServerFreezeManager[]{this.partialFreezeManager, UploadServerFreezeManager.getInstance()});
        }
        UploadServerDomain domain2 = this.oldDomainHashMap.get(freezeServer.getServerId());
        if (domain2 != null) {
            domain2.unfreeze(freezeServer.getIp(), new UploadServerFreezeManager[]{this.partialFreezeManager, UploadServerFreezeManager.getInstance()});
        }
    }

    private HashMap<String, UploadServerDomain> createDomainDictionary(List<String> hosts) {
        HashMap<String, UploadServerDomain> domainHashMap = new HashMap<>();
        for (int i = 0; i < hosts.size(); i++) {
            String host = hosts.get(i);
            UploadServerDomain domain = new UploadServerDomain(host);
            domainHashMap.put(host, domain);
        }
        return domainHashMap;
    }

    private static class UploadServerDomain {
        protected final String host;
        private boolean isAllFrozen = false;
        protected ArrayList<UploadIpGroup> ipGroupList = new ArrayList<>();

        protected UploadServerDomain(String host) {
            this.host = host;
        }

        protected IUploadServer getServer(UploadServerFreezeManager[] freezeManagerList) throws NumberFormatException {
            String str;
            if (this.isAllFrozen || (str = this.host) == null || str.length() == 0) {
                return null;
            }
            ArrayList<UploadIpGroup> arrayList = this.ipGroupList;
            if (arrayList == null || arrayList.size() == 0) {
                createIpGroupList();
            }
            ArrayList<UploadIpGroup> arrayList2 = this.ipGroupList;
            if (arrayList2 != null && arrayList2.size() > 0) {
                UploadServer server = null;
                Iterator<UploadIpGroup> it = this.ipGroupList.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    UploadIpGroup ipGroup = it.next();
                    if (ipGroup.groupType != null && !isGroupFrozenByFreezeManagers(ipGroup.groupType, freezeManagerList)) {
                        IDnsNetworkAddress networkAddress = ipGroup.getNetworkAddress();
                        String str2 = this.host;
                        server = new UploadServer(str2, str2, networkAddress.getIpValue(), networkAddress.getSourceValue(), networkAddress.getTimestampValue());
                        break;
                    }
                }
                if (server == null) {
                    this.isAllFrozen = true;
                }
                return server;
            }
            String groupType = Utils.getIpType(null, this.host);
            if (groupType != null && !isGroupFrozenByFreezeManagers(groupType, freezeManagerList)) {
                String str3 = this.host;
                return new UploadServer(str3, str3, null, null, null);
            }
            this.isAllFrozen = true;
            return null;
        }

        protected boolean isGroupFrozenByFreezeManagers(String groupType, UploadServerFreezeManager[] freezeManagerList) {
            if (groupType == null) {
                return true;
            }
            if (freezeManagerList == null || freezeManagerList.length == 0) {
                return false;
            }
            boolean isFrozen = false;
            for (UploadServerFreezeManager freezeManager : freezeManagerList) {
                isFrozen = freezeManager.isFreezeHost(this.host, groupType);
                if (isFrozen) {
                    break;
                }
            }
            return isFrozen;
        }

        protected UploadServer getOneServer() {
            String str = this.host;
            if (str == null || str.length() == 0) {
                return null;
            }
            ArrayList<UploadIpGroup> arrayList = this.ipGroupList;
            if (arrayList != null && arrayList.size() > 0) {
                double dRandom = Math.random();
                double size = this.ipGroupList.size();
                Double.isNaN(size);
                int index = (int) (dRandom * size);
                UploadIpGroup ipGroup = this.ipGroupList.get(index);
                IDnsNetworkAddress inetAddress = ipGroup.getNetworkAddress();
                String str2 = this.host;
                UploadServer server = new UploadServer(str2, str2, inetAddress.getIpValue(), inetAddress.getSourceValue(), inetAddress.getTimestampValue());
                return server;
            }
            String str3 = this.host;
            return new UploadServer(str3, str3, null, null, null);
        }

        private synchronized void createIpGroupList() {
            ArrayList<UploadIpGroup> arrayList = this.ipGroupList;
            if (arrayList == null || arrayList.size() <= 0) {
                List<IDnsNetworkAddress> networkAddresses = DnsPrefetcher.getInstance().getInetAddressByHost(this.host);
                if (networkAddresses != null && networkAddresses.size() != 0) {
                    HashMap<String, ArrayList<IDnsNetworkAddress>> ipGroupInfo = new HashMap<>();
                    for (IDnsNetworkAddress networkAddress : networkAddresses) {
                        String ipValue = networkAddress.getIpValue();
                        if (ipValue != null) {
                            String groupType = Utils.getIpType(ipValue, this.host);
                            if (groupType != null) {
                                ArrayList<IDnsNetworkAddress> groupNetworkAddresses = ipGroupInfo.get(groupType);
                                if (groupNetworkAddresses == null) {
                                    groupNetworkAddresses = new ArrayList<>();
                                }
                                groupNetworkAddresses.add(networkAddress);
                                ipGroupInfo.put(groupType, groupNetworkAddresses);
                            }
                        }
                    }
                    ArrayList<UploadIpGroup> ipGroupList = new ArrayList<>();
                    for (String groupType2 : ipGroupInfo.keySet()) {
                        ArrayList<IDnsNetworkAddress> addresses = ipGroupInfo.get(groupType2);
                        UploadIpGroup ipGroup = new UploadIpGroup(groupType2, addresses);
                        ipGroupList.add(ipGroup);
                    }
                    this.ipGroupList = ipGroupList;
                }
            }
        }

        protected void freeze(String ip, UploadServerFreezeManager freezeManager, int frozenTime) {
            if (freezeManager == null) {
                return;
            }
            String str = this.host;
            freezeManager.freezeHost(str, Utils.getIpType(ip, str), frozenTime);
        }

        protected void unfreeze(String ip, UploadServerFreezeManager[] freezeManagerList) {
            if (freezeManagerList == null || freezeManagerList.length == 0) {
                return;
            }
            for (UploadServerFreezeManager freezeManager : freezeManagerList) {
                String str = this.host;
                freezeManager.unfreezeHost(str, Utils.getIpType(ip, str));
            }
        }
    }

    private static class UploadIpGroup {
        private final ArrayList<IDnsNetworkAddress> addressList;
        private final String groupType;

        protected UploadIpGroup(String groupType, ArrayList<IDnsNetworkAddress> addressList) {
            this.groupType = groupType;
            this.addressList = addressList;
        }

        protected IDnsNetworkAddress getNetworkAddress() {
            ArrayList<IDnsNetworkAddress> arrayList = this.addressList;
            if (arrayList == null || arrayList.size() == 0) {
                return null;
            }
            double dRandom = Math.random();
            double size = this.addressList.size();
            Double.isNaN(size);
            int index = (int) (dRandom * size);
            return this.addressList.get(index);
        }
    }
}
