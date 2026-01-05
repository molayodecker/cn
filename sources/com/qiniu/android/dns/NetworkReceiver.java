package com.qiniu.android.dns;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Uri;

/* loaded from: classes2.dex */
public final class NetworkReceiver extends BroadcastReceiver {
    private static final Uri PREFERRED_APN_URI = Uri.parse("content://telephony/carriers/preferapn");
    private static DnsManager mdnsManager;

    /* JADX WARN: Removed duplicated region for block: B:36:0x0096  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static com.qiniu.android.dns.NetworkInfo createNetInfo(android.net.NetworkInfo r10, android.content.Context r11) {
        /*
            if (r10 != 0) goto L5
            com.qiniu.android.dns.NetworkInfo r0 = com.qiniu.android.dns.NetworkInfo.noNetwork
            return r0
        L5:
            r0 = 0
            int r1 = r10.getType()
            r2 = 1
            if (r1 != r2) goto L12
            com.qiniu.android.dns.NetworkInfo$NetSatus r2 = com.qiniu.android.dns.NetworkInfo.NetSatus.WIFI
            r0 = 0
            goto L97
        L12:
            com.qiniu.android.dns.NetworkInfo$NetSatus r3 = com.qiniu.android.dns.NetworkInfo.NetSatus.MOBILE
            android.content.ContentResolver r4 = r11.getContentResolver()
            android.net.Uri r5 = com.qiniu.android.dns.NetworkReceiver.PREFERRED_APN_URI
            r6 = 0
            r7 = 0
            r8 = 0
            r9 = 0
            android.database.Cursor r4 = r4.query(r5, r6, r7, r8, r9)
            if (r4 == 0) goto L4a
            r4.moveToFirst()
            java.lang.String r5 = "user"
            int r5 = r4.getColumnIndex(r5)
            java.lang.String r5 = r4.getString(r5)
            boolean r6 = android.text.TextUtils.isEmpty(r5)
            if (r6 != 0) goto L4a
            java.lang.String r6 = "ctwap"
            boolean r6 = r5.startsWith(r6)
            if (r6 != 0) goto L49
            java.lang.String r6 = "ctnet"
            boolean r6 = r5.startsWith(r6)
            if (r6 == 0) goto L4a
        L49:
            r0 = 1
        L4a:
            r4.close()
            if (r0 == r2) goto L96
            java.lang.String r2 = r10.getExtraInfo()
            if (r2 == 0) goto L96
            java.util.Locale r5 = java.util.Locale.getDefault()
            java.lang.String r2 = r2.toLowerCase(r5)
            java.lang.String r5 = "cmwap"
            boolean r5 = r2.equals(r5)
            if (r5 != 0) goto L93
            java.lang.String r5 = "cmnet"
            boolean r5 = r2.equals(r5)
            if (r5 == 0) goto L6e
            goto L93
        L6e:
            java.lang.String r5 = "3gnet"
            boolean r5 = r2.equals(r5)
            if (r5 != 0) goto L90
            java.lang.String r5 = "uninet"
            boolean r5 = r2.equals(r5)
            if (r5 != 0) goto L90
            java.lang.String r5 = "3gwap"
            boolean r5 = r2.equals(r5)
            if (r5 != 0) goto L90
            java.lang.String r5 = "uniwap"
            boolean r5 = r2.equals(r5)
            if (r5 == 0) goto L96
        L90:
            r0 = 2
            r2 = r3
            goto L97
        L93:
            r0 = 3
            r2 = r3
            goto L97
        L96:
            r2 = r3
        L97:
            com.qiniu.android.dns.NetworkInfo r3 = new com.qiniu.android.dns.NetworkInfo
            r3.<init>(r2, r0)
            return r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.qiniu.android.dns.NetworkReceiver.createNetInfo(android.net.NetworkInfo, android.content.Context):com.qiniu.android.dns.NetworkInfo");
    }

    public static void setDnsManager(DnsManager dnsManager) {
        mdnsManager = dnsManager;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (mdnsManager == null) {
            return;
        }
        ConnectivityManager manager = (ConnectivityManager) context.getSystemService("connectivity");
        android.net.NetworkInfo activeInfo = manager.getActiveNetworkInfo();
        NetworkInfo info = createNetInfo(activeInfo, context);
        mdnsManager.onNetworkChange(info);
    }
}
