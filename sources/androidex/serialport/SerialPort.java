package androidex.serialport;

import android.os.Build;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes2.dex */
public class SerialPort {
    private final String a;
    private final boolean b;
    private FileDescriptor c;
    private FileInputStream d;
    private FileOutputStream e;
    private a f;

    static {
        System.loadLibrary("_serial_port");
    }

    public SerialPort() {
        this.c = null;
        this.d = null;
        this.e = null;
    }

    private SerialPort(File file, int i, int i2) throws IOException {
        this.c = null;
        this.d = null;
        this.e = null;
        if (!file.canRead() || !file.canWrite()) {
            try {
                Process processExec = Runtime.getRuntime().exec("/system/xbin/su");
                processExec.getOutputStream().write(("chmod 777 " + file.getAbsolutePath() + "\nexit\n").getBytes());
                if (processExec.waitFor() != 0 || !file.canRead() || !file.canWrite()) {
                    throw new SecurityException();
                }
            } catch (Exception e) {
                System.out.println("this method error");
                e.printStackTrace();
                throw new SecurityException();
            }
        }
        FileDescriptor fileDescriptorOpen = open(file.getAbsolutePath(), i, 0);
        this.c = fileDescriptorOpen;
        if (fileDescriptorOpen == null) {
            throw new IOException();
        }
        this.d = new FileInputStream(this.c);
        this.e = new FileOutputStream(this.c);
    }

    private InputStream a() {
        return this.d;
    }

    private OutputStream b() {
        return this.e;
    }

    private static native FileDescriptor open(String str, int i, int i2);

    public final void a(int i, a aVar) {
        this.f = aVar;
        if (this.d == null && this.e == null) {
            try {
                SerialPort serialPort = new SerialPort(new File(Build.PRODUCT.contains("rk312") ? "/dev/ttyS1" : ConfigUtil.PATH_NAME2), i, 0);
                FileOutputStream fileOutputStream = serialPort.e;
                FileInputStream fileInputStream = serialPort.d;
                a aVar2 = this.f;
                if (aVar2 == null || fileInputStream == null || fileOutputStream == null) {
                    return;
                }
                aVar2.a(fileInputStream, fileOutputStream);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public native void close();

    public native String getTAG();
}
