package com.tbtech.lynn.sell.serial;

import com.tbtech.lynn.sell.c.p;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class d {
    private Timer b;
    private TimerTask c;
    private int d;
    private final int e;
    private final int f;
    private final int h;
    private final byte i;
    private OutputStream l;
    private f o;
    private final String a = d.class.getName();
    private int g = 1;
    private final byte[] j = {-86, 85};
    private final byte[] k = {-61, 60};
    private List m = new ArrayList();
    private int n = 0;

    public d(OutputStream outputStream, int i) {
        this.d = 50;
        this.l = outputStream;
        this.d = i;
        this.d = i < 50 ? 50 : i;
        b();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public byte[] a(int i) {
        byte[] bArr = new byte[16];
        byte[] bArr2 = this.j;
        bArr[0] = bArr2[0];
        bArr[1] = bArr2[1];
        bArr[2] = -29;
        bArr[3] = (byte) i;
        bArr[5] = 1;
        bArr[13] = p.a(bArr);
        byte[] bArr3 = this.k;
        bArr[14] = bArr3[0];
        bArr[15] = bArr3[1];
        return bArr;
    }

    private void b() {
        TimerTask timerTask = this.c;
        if (timerTask != null) {
            timerTask.cancel();
            this.c = null;
        }
        Timer timer = this.b;
        if (timer != null) {
            timer.cancel();
            this.b = null;
        }
        this.g = 0;
        this.b = new Timer();
        e eVar = new e(this);
        this.c = eVar;
        Timer timer2 = this.b;
        int i = this.d;
        timer2.schedule(eVar, i, i);
        for (int i2 = 0; i2 < 5; i2++) {
            a(a(0));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void b(byte[] bArr) throws IOException {
        try {
            if (this.l != null) {
                f fVar = this.o;
                if (fVar != null) {
                    fVar.a(bArr);
                }
                this.g = 0;
                com.tbtech.lynn.sell.c.c.a(this.a, "sendData2Serial bytes = " + com.tbtech.lynn.sell.c.a.a(bArr));
                this.l.write(bArr);
                this.l.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void c() {
        TimerTask timerTask = this.c;
        if (timerTask != null) {
            timerTask.cancel();
            this.c = null;
        }
        Timer timer = this.b;
        if (timer != null) {
            timer.cancel();
            this.b = null;
        }
        this.g = 0;
        this.b = new Timer();
        e eVar = new e(this);
        this.c = eVar;
        Timer timer2 = this.b;
        int i = this.d;
        timer2.schedule(eVar, i, i);
    }

    private void d() {
        TimerTask timerTask = this.c;
        if (timerTask != null) {
            timerTask.cancel();
            this.c = null;
        }
        Timer timer = this.b;
        if (timer != null) {
            timer.cancel();
            this.b = null;
        }
        this.g = 0;
    }

    public final void a() throws IOException {
        byte[] bArr = new byte[16];
        byte[] bArr2 = this.j;
        bArr[0] = bArr2[0];
        bArr[1] = bArr2[1];
        bArr[2] = -32;
        bArr[3] = (byte) this.n;
        bArr[4] = (byte) com.tbtech.lynn.sell.b.b.p();
        bArr[5] = (byte) com.tbtech.lynn.sell.b.b.q();
        bArr[8] = (byte) com.tbtech.lynn.sell.b.b.r();
        bArr[13] = p.a(bArr);
        byte[] bArr3 = this.k;
        bArr[14] = bArr3[0];
        bArr[15] = bArr3[1];
        b(bArr);
    }

    public final void a(f fVar) {
        this.o = fVar;
    }

    public final void a(byte[] bArr) {
        List list = this.m;
        if (list != null) {
            list.add(bArr);
        }
    }
}
