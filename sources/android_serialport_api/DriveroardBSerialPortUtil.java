package android_serialport_api;

import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.utils.DataUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes2.dex */
public class DriveroardBSerialPortUtil {
    public static BufferedReader br = null;
    static DriveroardBSerialPortUtil instance = null;
    private static final String pathname = "/dev/ttyS1";
    private static SerialPort serialPort = null;
    private String RecData;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private OnRecData onRecData = null;

    public interface OnRecData {
        void getData(String data);
    }

    static /* synthetic */ String access$284(DriveroardBSerialPortUtil x0, Object x1) {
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

    public static DriveroardBSerialPortUtil getInstance() {
        if (instance == null) {
            instance = new DriveroardBSerialPortUtil();
        }
        return instance;
    }

    private DriveroardBSerialPortUtil() {
    }

    public void openSrialPort() {
        Log.i("test", "打开串口");
        try {
            if (fileIsExists(pathname) && !this.flag) {
                SerialPort serialPort2 = new SerialPort(new File(pathname), ConfigUtil.baudrate, 0);
                serialPort = serialPort2;
                this.inputStream = serialPort2.getInputStream();
                this.outputStream = serialPort.getOutputStream();
                this.flag = true;
                receiveSerialPort();
            }
        } catch (IOException e) {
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
        Log.i("test", "发送串口数据");
        try {
            if (fileIsExists(pathname)) {
                this.RecData = "";
                byte[] sendData = DataUtil.hexStringToBytes(data);
                this.outputStream.write(sendData);
                this.outputStream.flush();
                Log.i("teststring", "串口数据发送成功" + data);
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

    public void receiveSerialPort() {
        if (this.receiveThread != null) {
            return;
        }
        Thread thread = new Thread() { // from class: android_serialport_api.DriveroardBSerialPortUtil.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws IOException, NumberFormatException {
                byte[] readData;
                while (DriveroardBSerialPortUtil.this.flag) {
                    try {
                        readData = new byte[1024];
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    if (DriveroardBSerialPortUtil.this.inputStream != null) {
                        int size = DriveroardBSerialPortUtil.this.inputStream.read(readData);
                        DriveroardBSerialPortUtil.access$284(DriveroardBSerialPortUtil.this, DataUtil.bytesToHexString(readData, size));
                        if (DriveroardBSerialPortUtil.this.RecData.length() >= 4) {
                            String length_hex = DriveroardBSerialPortUtil.this.RecData.substring(2, 4);
                            int length = Integer.parseInt(length_hex, 16);
                            if (length == DriveroardBSerialPortUtil.this.RecData.length() && DriveroardBSerialPortUtil.this.onRecData != null) {
                                DriveroardBSerialPortUtil.this.onRecData.getData(DriveroardBSerialPortUtil.this.RecData);
                            }
                        }
                        Log.e("readData", DataUtil.bytesToHexString(readData, size));
                        Log.e("RecData", DriveroardBSerialPortUtil.this.RecData);
                    } else {
                        return;
                    }
                }
            }
        };
        this.receiveThread = thread;
        thread.start();
    }

    public void setOnSetMachineInfo(OnRecData dataReceiveListener) {
        this.onRecData = dataReceiveListener;
    }
}
