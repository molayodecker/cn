package com.qiniu.android.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import kotlin.UByte;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;

/* loaded from: classes2.dex */
public final class FileRecorder implements Recorder {
    public String directory;

    public FileRecorder(String directory) throws IOException {
        this.directory = directory;
        File f = new File(directory);
        if (!f.exists()) {
            boolean r = f.mkdirs();
            if (!r) {
                throw new IOException("mkdir failed");
            }
        } else {
            boolean r2 = f.isDirectory();
            if (!r2) {
                throw new IOException("does not mkdir");
            }
        }
    }

    private static String hash(String base) throws NoSuchAlgorithmException {
        try {
            MessageDigest digest = MessageDigest.getInstance(MessageDigestAlgorithms.SHA_1);
            byte[] hash = digest.digest(base.getBytes());
            StringBuffer hexString = new StringBuffer();
            for (byte b : hash) {
                hexString.append(Integer.toString((b & UByte.MAX_VALUE) + 256, 16).substring(1));
            }
            return hexString.toString();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override // com.qiniu.android.storage.Recorder
    public void set(String key, byte[] data) throws IOException {
        if (key == null) {
            return;
        }
        File f = new File(this.directory, hash(key));
        FileOutputStream fo = null;
        try {
            fo = new FileOutputStream(f);
            fo.write(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (fo != null) {
            try {
                fo.close();
            } catch (IOException e2) {
                e2.printStackTrace();
            }
        }
    }

    @Override // com.qiniu.android.storage.Recorder
    public byte[] get(String key) throws IOException {
        File f = new File(this.directory, hash(key));
        FileInputStream fi = null;
        byte[] data = null;
        int read = 0;
        try {
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (outOfDate(f)) {
            f.delete();
            return null;
        }
        data = new byte[(int) f.length()];
        fi = new FileInputStream(f);
        read = fi.read(data);
        if (fi != null) {
            try {
                fi.close();
            } catch (IOException e2) {
                e2.printStackTrace();
            }
        }
        if (read == 0) {
            return null;
        }
        return data;
    }

    private boolean outOfDate(File f) {
        return f.lastModified() + 172800000 < new Date().getTime();
    }

    @Override // com.qiniu.android.storage.Recorder
    public void del(String key) {
        File f = new File(this.directory, hash(key));
        f.delete();
    }

    @Override // com.qiniu.android.storage.Recorder
    public String getFileName() {
        return null;
    }
}
