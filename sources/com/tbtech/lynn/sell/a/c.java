package com.tbtech.lynn.sell.a;

import java.io.IOException;

/* loaded from: classes2.dex */
public final class c implements Runnable {
    private /* synthetic */ a a;

    public c(a aVar) {
        this.a = aVar;
    }

    @Override // java.lang.Runnable
    public final void run() throws IOException {
        while (!this.a.a) {
            try {
                if (this.a.e != null && this.a.j != null) {
                    this.a.e.write(this.a.j);
                    this.a.e.flush();
                    this.a.j = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (this.a.l && System.currentTimeMillis() - this.a.g > this.a.m && System.currentTimeMillis() - this.a.h > this.a.m) {
                this.a.h = System.currentTimeMillis();
                if (this.a.e != null) {
                    try {
                        this.a.e.write(this.a.n);
                        this.a.e.flush();
                    } catch (IOException e2) {
                        e2.printStackTrace();
                    }
                }
            }
            if ((!this.a.l && System.currentTimeMillis() - this.a.g > this.a.i * 1000) || (this.a.l && System.currentTimeMillis() - this.a.g > this.a.m * 3)) {
                break;
            }
        }
        this.a.a();
    }
}
