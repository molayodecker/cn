package com.sun.org.apache.xml.internal.security.utils;

import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes2.dex */
public class UnsyncBufferedOutputStream extends OutputStream {
    private static ThreadLocal bufCahce = new ThreadLocal() { // from class: com.sun.org.apache.xml.internal.security.utils.UnsyncBufferedOutputStream.1
        @Override // java.lang.ThreadLocal
        protected synchronized Object initialValue() {
            return new byte[8192];
        }
    };
    static final int size = 8192;
    final OutputStream out;
    int pointer = 0;
    final byte[] buf = (byte[]) bufCahce.get();

    public UnsyncBufferedOutputStream(OutputStream outputStream) {
        this.out = outputStream;
    }

    private final void flushBuffer() throws IOException {
        int i = this.pointer;
        if (i > 0) {
            this.out.write(this.buf, 0, i);
        }
        this.pointer = 0;
    }

    @Override // java.io.OutputStream, java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        flush();
    }

    @Override // java.io.OutputStream, java.io.Flushable
    public void flush() throws IOException {
        flushBuffer();
        this.out.flush();
    }

    @Override // java.io.OutputStream
    public void write(int i) throws IOException {
        if (this.pointer >= 8192) {
            flushBuffer();
        }
        byte[] bArr = this.buf;
        int i2 = this.pointer;
        this.pointer = i2 + 1;
        bArr[i2] = (byte) i;
    }

    @Override // java.io.OutputStream
    public void write(byte[] bArr) throws IOException {
        write(bArr, 0, bArr.length);
    }

    @Override // java.io.OutputStream
    public void write(byte[] bArr, int i, int i2) throws IOException {
        int i3 = this.pointer + i2;
        if (i3 > 8192) {
            flushBuffer();
            if (i2 > 8192) {
                this.out.write(bArr, i, i2);
                return;
            }
            i3 = i2;
        }
        System.arraycopy(bArr, i, this.buf, this.pointer, i2);
        this.pointer = i3;
    }
}
