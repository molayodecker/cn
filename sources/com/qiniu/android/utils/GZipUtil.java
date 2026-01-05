package com.qiniu.android.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/* loaded from: classes2.dex */
public class GZipUtil {
    public static byte[] gZip(String string) {
        if (string == null) {
            return null;
        }
        return gZip(string.getBytes());
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:12:0x001c -> B:28:0x002e). Please report as a decompilation issue!!! */
    public static byte[] gZip(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        if (bytes.length == 0) {
            return bytes;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GZIPOutputStream gzip = null;
        try {
            try {
                gzip = new GZIPOutputStream(out);
                gzip.write(bytes);
                gzip.close();
            } catch (IOException e) {
                if (gzip != null) {
                    gzip.close();
                }
            } catch (Throwable th) {
                if (gzip != null) {
                    try {
                        gzip.close();
                    } catch (IOException e2) {
                    }
                }
                throw th;
            }
        } catch (IOException e3) {
        }
        return out.toByteArray();
    }

    public static byte[] gUnzip(byte[] bytes) throws IOException {
        if (bytes == null) {
            return null;
        }
        if (bytes.length == 0) {
            return bytes;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
        GZIPInputStream gunzip = null;
        try {
            try {
                gunzip = new GZIPInputStream(in);
                byte[] buffer = new byte[256];
                while (true) {
                    int n = gunzip.read(buffer);
                    if (n < 0) {
                        break;
                    }
                    out.write(buffer, 0, n);
                }
                gunzip.close();
            } catch (IOException e) {
                if (gunzip != null) {
                    gunzip.close();
                }
            } catch (Throwable th) {
                if (gunzip != null) {
                    try {
                        gunzip.close();
                    } catch (IOException e2) {
                    }
                }
                throw th;
            }
        } catch (IOException e3) {
        }
        return out.toByteArray();
    }
}
