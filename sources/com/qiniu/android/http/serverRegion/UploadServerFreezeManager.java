package com.qiniu.android.http.serverRegion;

import com.qiniu.android.utils.Constants;
import com.qiniu.android.utils.Utils;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes2.dex */
public class UploadServerFreezeManager {
    private static final UploadServerFreezeManager manager = new UploadServerFreezeManager();
    private ConcurrentHashMap<String, UploadServerFreezeItem> frozenInfo = new ConcurrentHashMap<>();

    public static UploadServerFreezeManager getInstance() {
        return manager;
    }

    public boolean isFreezeHost(String host, String type) {
        if (host == null || host.length() == 0) {
            return true;
        }
        String infoKey = getItemInfoKey(host, type);
        UploadServerFreezeItem item = this.frozenInfo.get(infoKey);
        if (item != null && item.isFrozenByDate(new Date())) {
            return true;
        }
        return false;
    }

    public void freezeHost(String host, String type, int frozenTime) {
        if (host == null || host.length() == 0) {
            return;
        }
        String infoKey = getItemInfoKey(host, type);
        UploadServerFreezeItem item = this.frozenInfo.get(infoKey);
        if (item == null) {
            item = new UploadServerFreezeItem(host, type);
            this.frozenInfo.put(infoKey, item);
        }
        item.freeze(frozenTime);
    }

    public void unfreezeHost(String host, String type) {
        String infoKey;
        if (host != null && host.length() != 0 && (infoKey = getItemInfoKey(host, type)) != null) {
            this.frozenInfo.remove(infoKey);
        }
    }

    private String getItemInfoKey(String host, String type) {
        Object[] objArr = new Object[2];
        String str = Constants.NETWORK_CLASS_UNKNOWN;
        objArr[0] = host != null ? host : Constants.NETWORK_CLASS_UNKNOWN;
        if (type != null) {
            str = type;
        }
        objArr[1] = str;
        return String.format("%s:%s", objArr);
    }

    private static class UploadServerFreezeItem {
        protected Date freezeDate;
        protected final String host;
        protected final String type;

        protected UploadServerFreezeItem(String host, String type) {
            this.host = host;
            this.type = type;
        }

        /* JADX WARN: Removed duplicated region for block: B:9:0x0012  */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        protected synchronized boolean isFrozenByDate(java.util.Date r7) {
            /*
                r6 = this;
                monitor-enter(r6)
                r0 = 1
                java.util.Date r1 = r6.freezeDate     // Catch: java.lang.Throwable -> L15
                if (r1 == 0) goto L12
                long r1 = r1.getTime()     // Catch: java.lang.Throwable -> L15
                long r3 = r7.getTime()     // Catch: java.lang.Throwable -> L15
                int r5 = (r1 > r3 ? 1 : (r1 == r3 ? 0 : -1))
                if (r5 >= 0) goto L13
            L12:
                r0 = 0
            L13:
                monitor-exit(r6)
                return r0
            L15:
                r7 = move-exception
                monitor-exit(r6)
                throw r7
            */
            throw new UnsupportedOperationException("Method not decompiled: com.qiniu.android.http.serverRegion.UploadServerFreezeManager.UploadServerFreezeItem.isFrozenByDate(java.util.Date):boolean");
        }

        protected synchronized void freeze(int frozenTime) {
            this.freezeDate = new Date(Utils.currentTimestamp() + (frozenTime * 1000));
        }
    }
}
