package com.tbtech.lynn.sell.a;

import java.io.IOException;
import java.util.TimerTask;

/* loaded from: classes2.dex */
final class l extends TimerTask {
    private /* synthetic */ d a;

    l(d dVar) {
        this.a = dVar;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public final void run() throws IOException {
        if (this.a.x >= 10) {
            d.e(this.a);
        } else {
            d.d(this.a);
        }
        this.a.m();
    }
}
