package android_serialport_api;

import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.utils.DataUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes2.dex */
public class ICCardSerialPortUtil {
    public static ICCardSerialPortUtil instance;
    private static final String pathname = SystemData.iccard_com;
    private BufferedReader br;
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String RecData = "";
    private String TAG = "ICCardSerialPortUtil";

    static /* synthetic */ String access$284(ICCardSerialPortUtil x0, Object x1) {
        String str = x0.RecData + x1;
        x0.RecData = str;
        return str;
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

    public static ICCardSerialPortUtil getInstance() {
        if (instance == null) {
            instance = new ICCardSerialPortUtil();
        }
        return instance;
    }

    private ICCardSerialPortUtil() {
        Log.e("ICCardSerialPortUtil", "ICCardSerialPortUtil");
    }

    public void openSerialPort() {
        Log.i(this.TAG, "打开串口");
        try {
            String str = pathname;
            if (!fileIsExists(str) || this.flag || str.equals("NONE")) {
                return;
            }
            SerialPort serialPort = new SerialPort(new File(str), ConfigUtil.baudrate, 0);
            this.serialPort = serialPort;
            this.inputStream = serialPort.getInputStream();
            this.outputStream = this.serialPort.getOutputStream();
            this.flag = true;
            receiveSerialPort();
            Log.i(this.TAG, "打开串口成功" + str);
            LogToFile.d(LogToFile.LOG_COM, "串口打开成功:" + this.TAG, "M810");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void closeSerialPort() throws IOException {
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

    public void sendSerialPort(String data) throws IOException {
        try {
            if (fileIsExists(pathname)) {
                byte[] sendData = DataUtil.hexStringToBytes(data);
                this.outputStream.write(sendData);
                this.outputStream.flush();
                Log.e("发送串口数据", data);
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
        Thread thread = new Thread() { // from class: android_serialport_api.ICCardSerialPortUtil.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws IOException {
                byte[] readData = new byte[1024];
                while (ICCardSerialPortUtil.this.flag) {
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (ICCardSerialPortUtil.this.inputStream != null) {
                        int size = ICCardSerialPortUtil.this.inputStream.read(readData);
                        if (size > 0) {
                            ICCardSerialPortUtil.access$284(ICCardSerialPortUtil.this, DataUtil.bytesToHexString(readData, size));
                            int length = ICCardSerialPortUtil.this.RecData.length();
                            Log.i("readData", ICCardSerialPortUtil.this.RecData);
                            if (length >= 16) {
                                Log.i(ICCardSerialPortUtil.this.TAG, DataUtil.hex2String(ICCardSerialPortUtil.this.RecData));
                                if (length <= 16) {
                                    String s = DataUtil.parseString16ToLong(DataUtil.hex2String(ICCardSerialPortUtil.this.RecData)) + "";
                                    PayCallBack.doPay(s);
                                    Log.i("卡号:", s);
                                }
                                ICCardSerialPortUtil.this.RecData = "";
                            }
                        }
                    } else {
                        return;
                    }
                }
            }
        };
        this.receiveThread = thread;
        thread.start();
    }
}
