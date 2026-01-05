package com.qiniu.android.common;

import com.qiniu.android.common.Zone;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.request.RequestTransaction;
import com.qiniu.android.storage.UpToken;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class AutoZone extends Zone {
    private Map<String, ZonesInfo> ZonesInfoMap = new ConcurrentHashMap();
    private ArrayList<RequestTransaction> transactions = new ArrayList<>();
    private String ucServer;

    public void setUcServer(String ucServer) {
        this.ucServer = ucServer;
    }

    public List<String> getUcServerList() {
        if (this.ucServer != null) {
            ArrayList<String> serverList = new ArrayList<>();
            serverList.add(this.ucServer);
            return serverList;
        }
        ArrayList<String> serverList2 = new ArrayList<>();
        serverList2.add(Config.preQueryHost00);
        serverList2.add(Config.preQueryHost01);
        return serverList2;
    }

    @Override // com.qiniu.android.common.Zone
    public ZonesInfo getZonesInfo(UpToken token) {
        if (token == null) {
            return null;
        }
        ZonesInfo zonesInfo = this.ZonesInfoMap.get(token.index());
        return zonesInfo;
    }

    @Override // com.qiniu.android.common.Zone
    public void preQuery(final UpToken token, final Zone.QueryHandler completeHandler) {
        ZonesInfo zonesInfo = getZonesInfo(token);
        if (zonesInfo != null) {
            completeHandler.complete(0, null, null);
        } else {
            final RequestTransaction transaction = createUploadRequestTransaction(token);
            transaction.queryUploadHosts(true, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.common.AutoZone.1
                @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
                public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) throws JSONException {
                    if (responseInfo != null && responseInfo.isOK() && response != null) {
                        ZonesInfo zonesInfoP = ZonesInfo.createZonesInfo(response);
                        AutoZone.this.ZonesInfoMap.put(token.index(), zonesInfoP);
                        completeHandler.complete(0, responseInfo, requestMetrics);
                    } else if (responseInfo.isNetworkBroken()) {
                        completeHandler.complete(-1, responseInfo, requestMetrics);
                    } else {
                        ZonesInfo zonesInfoP2 = FixedZone.localsZoneInfo().getZonesInfo(token);
                        AutoZone.this.ZonesInfoMap.put(token.index(), zonesInfoP2);
                        completeHandler.complete(0, responseInfo, requestMetrics);
                    }
                    AutoZone.this.destroyUploadRequestTransaction(transaction);
                }
            });
        }
    }

    private RequestTransaction createUploadRequestTransaction(UpToken token) {
        List<String> hosts = getUcServerList();
        RequestTransaction transaction = new RequestTransaction(hosts, ZoneInfo.EmptyRegionId, token);
        this.transactions.add(transaction);
        return transaction;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void destroyUploadRequestTransaction(RequestTransaction transaction) {
        this.transactions.remove(transaction);
    }
}
