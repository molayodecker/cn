package org.conscrypt;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes3.dex */
class OpenSSLBIOInputStream extends FilterInputStream {
    private long ctx;

    OpenSSLBIOInputStream(InputStream is, boolean isFinite) {
        super(is);
        this.ctx = NativeCrypto.create_BIO_InputStream(this, isFinite);
    }

    long getBioContext() {
        return this.ctx;
    }

    void release() {
        NativeCrypto.BIO_free_all(this.ctx);
    }

    int gets(byte[] buffer) throws IOException {
        int inputByte;
        if (buffer == null || buffer.length == 0) {
            return 0;
        }
        int offset = 0;
        while (offset < buffer.length && (inputByte = read()) != -1) {
            if (inputByte == 10) {
                if (offset != 0) {
                    break;
                }
            } else {
                buffer[offset] = (byte) inputByte;
                offset++;
            }
        }
        return offset;
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read(byte[] buffer) throws IOException {
        return read(buffer, 0, buffer.length);
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read(byte[] buffer, int offset, int len) throws IOException {
        if (offset < 0 || len < 0 || len > buffer.length - offset) {
            throw new IndexOutOfBoundsException("Invalid bounds");
        }
        if (len == 0) {
            return 0;
        }
        int totalRead = 0;
        do {
            int read = super.read(buffer, offset + totalRead, (len - totalRead) - offset);
            if (read == -1) {
                break;
            }
            totalRead += read;
        } while (offset + totalRead < len);
        if (totalRead == 0) {
            return -1;
        }
        return totalRead;
    }
}
