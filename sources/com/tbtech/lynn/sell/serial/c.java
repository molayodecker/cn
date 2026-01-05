package com.tbtech.lynn.sell.serial;

import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes2.dex */
public final class c implements Runnable {
    private InputStream a;
    private byte[] b = new byte[512];
    private /* synthetic */ a c;

    public c(a aVar, InputStream inputStream) {
        this.c = aVar;
        this.a = inputStream;
    }

    @Override // java.lang.Runnable
    public final void run() throws IOException {
        while (true) {
            InputStream inputStream = this.a;
            if (inputStream == null) {
                return;
            }
            try {
                int i = inputStream.read(this.b);
                if (i > 0) {
                    byte[] bArr = new byte[i];
                    System.arraycopy(this.b, 0, bArr, 0, i);
                    a.a(this.c, i, bArr);
                } else if (i < 0) {
                    return;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
