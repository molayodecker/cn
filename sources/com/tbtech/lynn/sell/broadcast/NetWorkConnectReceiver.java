package com.tbtech.lynn.sell.broadcast;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.NetworkInfo;

/* loaded from: classes2.dex */
public class NetWorkConnectReceiver extends BroadcastReceiver {
    private a a;

    public NetWorkConnectReceiver() {
    }

    public NetWorkConnectReceiver(a aVar) {
        this.a = aVar;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        NetworkInfo networkInfo;
        a aVar;
        if ("android.net.conn.CONNECTIVITY_CHANGE".equals(intent.getAction()) && (networkInfo = (NetworkInfo) intent.getParcelableExtra("networkInfo")) != null && NetworkInfo.State.CONNECTED == networkInfo.getState() && networkInfo.isAvailable() && networkInfo.isConnected() && (aVar = this.a) != null) {
            aVar.a();
        }
    }

    public void setOnNetworkListe(a aVar) {
        this.a = aVar;
    }
}
