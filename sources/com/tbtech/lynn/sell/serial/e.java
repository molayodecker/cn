package com.tbtech.lynn.sell.serial;

import java.io.IOException;
import java.util.TimerTask;

/* loaded from: classes2.dex */
final class e extends TimerTask {
    private /* synthetic */ d a;

    e(d dVar) {
        this.a = dVar;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public final void run() throws IOException {
        if (this.a.g > 0) {
            if (this.a.m != null && this.a.m.size() > 0) {
                d dVar = this.a;
                dVar.b((byte[]) dVar.m.get(0));
                this.a.m.remove(0);
            } else if (com.tbtech.lynn.sell.b.b.A() || com.tbtech.lynn.sell.b.b.z()) {
                d dVar2 = this.a;
                dVar2.b(dVar2.a(0));
            } else {
                d dVar3 = this.a;
                dVar3.n = dVar3.n >= com.tbtech.lynn.sell.b.b.o() ? 0 : this.a.n;
                this.a.a();
                this.a.n++;
            }
            this.a.g = 0;
        }
        this.a.g++;
    }
}
