package ZtlApi;

import android.util.Log;

/* loaded from: classes2.dex */
public class ZtlI2C {
    int chipID;
    String filePath;

    public static native void i2c_close();

    public static native int i2c_open(String str, int i, int i2);

    public static native byte[] i2c_read(int i, int i2);

    public static native int i2c_write(int i, byte[] bArr, int i2);

    static {
        try {
            System.loadLibrary("customi2c");
        } catch (Exception e) {
            Log.e("ZtlI2C", "缺少so库，请联系智通利技术支持");
            e.printStackTrace();
        }
    }

    public boolean open(String filePath, int chipID, int addrLen) {
        this.filePath = filePath;
        this.chipID = chipID;
        return i2c_open(filePath, chipID, addrLen) > 0;
    }

    public void flash_write(int addr, byte[] data, int ncount) {
        i2c_write(addr, data, ncount);
    }

    public byte[] flash_read(int addr, int ncount) {
        return i2c_read(addr, ncount);
    }

    public void chip_write(int cmd, byte[] data, int ncount) {
        i2c_write(cmd, data, ncount);
    }

    public byte[] chip_read(int cmd, int ncount) {
        return i2c_read(cmd, ncount);
    }

    public void close() {
        i2c_close();
    }
}
