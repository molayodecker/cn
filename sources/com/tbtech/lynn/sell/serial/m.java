package com.tbtech.lynn.sell.serial;

import java.util.TimerTask;

/* loaded from: classes2.dex */
final class m extends TimerTask {
    private /* synthetic */ SerialOperation a;
    private final /* synthetic */ int b;

    m(SerialOperation serialOperation, int i) {
        this.a = serialOperation;
        this.b = i;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public final void run() {
        this.a.S++;
        if (!com.tbtech.lynn.sell.b.b.t()) {
            this.a.c();
            return;
        }
        if ((this.a.S * 200) - (this.b * 100) >= 1200) {
            this.a.c();
            if (this.a.f != null) {
                this.a.f.b();
            }
            if (this.a.af != null && !this.a.H) {
                this.a.af.onOpenCellFailListener(com.tbtech.lynn.sell.b.b.u(), com.tbtech.lynn.sell.b.b.v(), 16);
            }
            com.tbtech.lynn.sell.b.b.w();
        }
    }
}
