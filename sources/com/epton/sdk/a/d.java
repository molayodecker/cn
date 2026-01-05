package com.epton.sdk.a;

import android.util.Log;
import com.epton.sdk.SerialPort;
import java.io.File;

/* loaded from: classes2.dex */
public class d {
    public com.epton.sdk.a a = new com.epton.sdk.a();
    private SerialPort b = null;
    private String c = "SerialSdk";

    public SerialPort a(int i, int i2) {
        if (this.b == null) {
            try {
                this.b = new SerialPort(new File("/dev/ttyO" + i), i2, 0);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return this.b;
    }

    public SerialPort a(String str, int i, int i2) {
        if (this.b == null) {
            try {
                String str2 = "/dev/" + str + i;
                Log.e(this.c, str2 + "," + i2);
                this.b = new SerialPort(new File(str2), i2, 0);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return this.b;
    }

    public void a() {
        SerialPort serialPort = this.b;
        if (serialPort != null) {
            serialPort.close();
            this.b = null;
        }
    }
}
