package com.qiniu.android.utils;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/* loaded from: classes2.dex */
public final class Etag {
    public static String data(byte[] data, int offset, int length) throws IOException {
        InputStream in = null;
        try {
            try {
                in = new ByteArrayInputStream(data, offset, length);
                String strStream = stream(in, length);
                try {
                    in.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return strStream;
            } catch (IOException e2) {
                e2.printStackTrace();
                if (in == null) {
                    return null;
                }
                try {
                    in.close();
                    return null;
                } catch (Exception e3) {
                    e3.printStackTrace();
                    return null;
                }
            }
        } catch (Throwable th) {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception e4) {
                    e4.printStackTrace();
                }
            }
            throw th;
        }
    }

    public static String data(byte[] data) {
        return data(data, 0, data.length);
    }

    public static String file(File file) throws IOException {
        InputStream in = null;
        try {
            in = new FileInputStream(file);
            String strStream = stream(in, file.length());
            try {
                in.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return strStream;
        } catch (Throwable th) {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
            throw th;
        }
    }

    public static String file(String filePath) throws IOException {
        File f = new File(filePath);
        return file(f);
    }

    public static String stream(InputStream in, long len) throws IOException {
        if (len == 0) {
            return "Fto5o-5ea0sNMlW_75VgGJCv2AcJ";
        }
        byte[] buffer = new byte[65536];
        byte[][] blocks = new byte[(int) (((len + 4194304) - 1) / 4194304)][];
        for (int i = 0; i < blocks.length; i++) {
            long left = len - (i * 4194304);
            long read = left > 4194304 ? 4194304L : left;
            blocks[i] = oneBlock(buffer, in, (int) read);
        }
        return resultEncode(blocks);
    }

    private static byte[] oneBlock(byte[] buffer, InputStream in, int len) throws NoSuchAlgorithmException, IOException {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("sha-1");
            int buffSize = buffer.length;
            while (len != 0) {
                int next = buffSize > len ? len : buffSize;
                in.read(buffer, 0, next);
                sha1.update(buffer, 0, next);
                len -= next;
            }
            return sha1.digest();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String resultEncode(byte[][] sha1s) throws NoSuchAlgorithmException {
        byte head = 22;
        byte[] finalHash = sha1s[0];
        int len = finalHash.length;
        byte[] ret = new byte[len + 1];
        if (sha1s.length != 1) {
            head = -106;
            try {
                MessageDigest sha1 = MessageDigest.getInstance("sha-1");
                for (byte[] s : sha1s) {
                    sha1.update(s);
                }
                finalHash = sha1.digest();
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
                return null;
            }
        }
        ret[0] = head;
        System.arraycopy(finalHash, 0, ret, 1, len);
        return UrlSafeBase64.encodeToString(ret);
    }
}
