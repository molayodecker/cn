package com.qiniu.android.http.dns;

import com.qiniu.android.storage.Recorder;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/* loaded from: classes2.dex */
public class DnsCacheFile implements Recorder {
    public String directory;
    public File f;

    public DnsCacheFile(String directory) throws IOException {
        if (directory == null) {
            throw new IOException("directory invalid");
        }
        this.directory = directory;
        File file = new File(directory);
        this.f = file;
        if (!file.exists()) {
            boolean r = this.f.mkdirs();
            if (!r) {
                throw new IOException("mkdir failed");
            }
        }
        if (!this.f.isDirectory()) {
            throw new IOException("does not mkdir");
        }
    }

    @Override // com.qiniu.android.storage.Recorder
    public void set(String key, byte[] data) throws IOException {
        File[] fs = this.f.listFiles();
        if (fs == null) {
            return;
        }
        if (fs.length > 0) {
            for (File file : fs) {
                del(file.getName());
            }
        }
        File f = new File(this.directory, key);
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
        File f = new File(this.directory, key);
        FileInputStream fi = null;
        byte[] data = null;
        int read = 0;
        try {
            data = new byte[(int) f.length()];
            fi = new FileInputStream(f);
            read = fi.read(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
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

    @Override // com.qiniu.android.storage.Recorder
    public String getFileName() {
        return "dnsCache";
    }

    @Override // com.qiniu.android.storage.Recorder
    public void del(String key) {
        if (key != null) {
            File f = new File(this.directory, key);
            f.delete();
        }
    }
}
