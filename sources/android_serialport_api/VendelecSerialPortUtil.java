package android_serialport_api;

import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes2.dex */
public class VendelecSerialPortUtil {
    public static VendelecSerialPortUtil instance;
    private String TAG;
    private BufferedReader br;
    private int tem_time;
    private static final String pathname = SystemData.core_com;
    public static String SendDatd = "";
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String RecData = "";

    static /* synthetic */ String access$284(VendelecSerialPortUtil x0, Object x1) {
        String str = x0.RecData + x1;
        x0.RecData = str;
        return str;
    }

    static /* synthetic */ int access$310(VendelecSerialPortUtil x0) {
        int i = x0.tem_time;
        x0.tem_time = i - 1;
        return i;
    }

    private boolean fileIsExists(String strFile) {
        try {
            File f = new File(strFile);
            if (!f.exists()) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static VendelecSerialPortUtil getInstance() {
        if (instance == null) {
            instance = new VendelecSerialPortUtil();
        }
        return instance;
    }

    private VendelecSerialPortUtil() {
        String simpleName = getClass().getSimpleName();
        this.TAG = simpleName;
        this.tem_time = 1500;
        Log.e(simpleName, "VendelecSerialPortUtil");
    }

    public void openSrialPort() {
        Log.i(this.TAG, "打开串口");
        try {
            String str = pathname;
            if (fileIsExists(str) && !this.flag) {
                SerialPort serialPort = new SerialPort(new File(str), ConfigUtil.baudrate, 0);
                this.serialPort = serialPort;
                this.inputStream = serialPort.getInputStream();
                this.outputStream = this.serialPort.getOutputStream();
                this.flag = true;
                CommandSendUtil.sendTem();
                receiveSerialPort();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void closeSerialPort() {
        Log.i("test", "关闭串口");
        try {
            if (this.flag) {
                InputStream inputStream = this.inputStream;
                if (inputStream != null) {
                    inputStream.close();
                }
                OutputStream outputStream = this.outputStream;
                if (outputStream != null) {
                    outputStream.close();
                }
                this.flag = false;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendSerialPort(String data) {
        try {
            if (fileIsExists(pathname)) {
                byte[] sendData = DataUtil.hexStringToBytes(data);
                this.outputStream.write(sendData);
                this.outputStream.flush();
                this.RecData = "";
            }
        } catch (IOException e) {
            e.printStackTrace();
            Log.i("teststring", "串口数据发送失败");
        }
    }

    public void sendSerialPort(byte[] data) throws IOException {
        Log.i("test", "发送串口数据");
        try {
            this.outputStream.write(data);
            this.outputStream.flush();
            this.RecData = "";
            Log.i("test", "串口数据发送成功" + DataUtil.bytesToHexString(data));
        } catch (IOException e) {
            e.printStackTrace();
            Log.i("test", "串口数据发送失败");
        }
    }

    private void receiveSerialPort() {
        if (this.receiveThread != null) {
            return;
        }
        Thread thread = new Thread() { // from class: android_serialport_api.VendelecSerialPortUtil.1
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            /* JADX WARN: Removed duplicated region for block: B:38:0x00df  */
            @Override // java.lang.Thread, java.lang.Runnable
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void run() throws java.lang.InterruptedException, java.io.IOException, java.lang.NumberFormatException {
                /*
                    Method dump skipped, instructions count: 766
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: android_serialport_api.VendelecSerialPortUtil.AnonymousClass1.run():void");
            }
        };
        this.receiveThread = thread;
        thread.start();
    }
}
