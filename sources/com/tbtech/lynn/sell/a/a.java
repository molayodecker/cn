package com.tbtech.lynn.sell.a;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.UnknownHostException;

/* loaded from: classes2.dex */
public final class a implements Runnable {
    private boolean a;
    private byte[] b;
    private String c;
    private int d;
    private OutputStream e;
    private InputStream f;
    private long g;
    private long h;
    private int i;
    private byte[] j;
    private Socket k;
    private boolean l;
    private int m;
    private byte[] n;
    private b o;

    private a(String str, int i, int i2, b bVar) {
        this.a = false;
        this.b = new byte[1024];
        this.l = false;
        this.m = 20000;
        this.n = new byte[1];
        this.c = str;
        this.d = i;
        this.i = i2;
        this.o = bVar;
    }

    public a(String str, int i, b bVar) {
        this.a = false;
        this.b = new byte[1024];
        this.l = false;
        this.m = 20000;
        this.n = new byte[1];
        this.c = str;
        this.d = i;
        this.o = bVar;
        this.l = true;
    }

    private void a(int i) {
        this.i = i;
    }

    private void a(boolean z) {
        this.l = z;
    }

    public final void a() throws IOException {
        this.a = true;
        this.j = null;
        this.b = null;
        try {
            OutputStream outputStream = this.e;
            if (outputStream != null) {
                outputStream.close();
            }
            InputStream inputStream = this.f;
            if (inputStream != null) {
                inputStream.close();
            }
            Socket socket = this.k;
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public final void a(byte[] bArr) {
        this.j = bArr;
    }

    @Override // java.lang.Runnable
    public final void run() throws IOException {
        try {
            Socket socket = new Socket(this.c, this.d);
            this.k = socket;
            this.e = socket.getOutputStream();
            this.f = this.k.getInputStream();
            long jCurrentTimeMillis = System.currentTimeMillis();
            this.g = jCurrentTimeMillis;
            this.h = jCurrentTimeMillis;
            b bVar = this.o;
            if (bVar != null) {
                bVar.b();
            }
            new Thread(new c(this)).start();
            while (!this.a) {
                InputStream inputStream = this.f;
                if (inputStream != null) {
                    try {
                        int i = inputStream.read(this.b);
                        if (i < 0) {
                            break;
                        }
                        byte[] bArr = new byte[i];
                        System.arraycopy(this.b, 0, bArr, 0, i);
                        this.g = System.currentTimeMillis();
                        b bVar2 = this.o;
                        if (bVar2 != null) {
                            bVar2.a(bArr);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            b bVar3 = this.o;
            if (bVar3 != null) {
                bVar3.c();
            }
        } catch (UnknownHostException e2) {
            b bVar4 = this.o;
            if (bVar4 != null) {
                bVar4.a();
            }
            e2.printStackTrace();
        } catch (IOException e3) {
            b bVar5 = this.o;
            if (bVar5 != null) {
                bVar5.a();
            }
            e3.printStackTrace();
        } finally {
            a();
        }
    }
}
