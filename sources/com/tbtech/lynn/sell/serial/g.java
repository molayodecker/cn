package com.tbtech.lynn.sell.serial;

import android.content.Intent;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
final class g extends TimerTask {
    private /* synthetic */ SerialOperation a;
    private final /* synthetic */ Timer b;

    g(SerialOperation serialOperation, Timer timer) {
        this.a = serialOperation;
        this.b = timer;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public final void run() {
        Intent intent = new Intent();
        intent.setAction("sdk_boradcast_action");
        intent.putExtra("uploadDataUrl", "http://data.tb-tech.cn/device/advert/data/upload");
        this.a.d.sendBroadcast(intent);
        this.b.cancel();
    }
}
