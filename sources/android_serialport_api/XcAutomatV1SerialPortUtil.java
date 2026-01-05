package android_serialport_api;

import android.util.Log;
import android_serialport_api.vendele_util.VendeleComUtil;
import en.openvem.standardv2.config.CommandUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.YedPayConfig;
import en.openvem.standardv2.module.CallBack.CommandCallBack;
import en.openvem.standardv2.module.CallBack.MotorTestCallBack;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.utils.DataUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes2.dex */
public class XcAutomatV1SerialPortUtil {
    public static XcAutomatV1SerialPortUtil instance;
    private String TAG;
    private BufferedReader br;
    private int tem_time;
    private static final String pathname = SystemData.core_com;
    public static String SendData = CommandUtil.ACK;
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String RecData = "";

    static /* synthetic */ String access$284(XcAutomatV1SerialPortUtil x0, Object x1) {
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

    public static XcAutomatV1SerialPortUtil getInstance() {
        if (instance == null) {
            instance = new XcAutomatV1SerialPortUtil();
        }
        return instance;
    }

    private XcAutomatV1SerialPortUtil() {
        String simpleName = getClass().getSimpleName();
        this.TAG = simpleName;
        this.tem_time = 1500;
        Log.e(simpleName, "XcAutomatV1SerialPortUtil");
    }

    public void openSrialPort() {
        Log.i("test", "打开串口");
        try {
            String str = pathname;
            if (fileIsExists(str) && !this.flag) {
                SerialPort serialPort = new SerialPort(new File(str), ConfigUtil.baudrate, 0);
                this.serialPort = serialPort;
                this.inputStream = serialPort.getInputStream();
                this.outputStream = this.serialPort.getOutputStream();
                this.flag = true;
                receiveSerialPort();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void closeSerialPort() throws IOException {
        Log.i(this.TAG, "关闭串口");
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
            Log.i(this.TAG, "串口数据发送失败");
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
            Log.i(this.TAG, "串口数据发送失败");
        }
    }

    private void receiveSerialPort() {
        if (this.receiveThread != null) {
            return;
        }
        Thread thread = new Thread() { // from class: android_serialport_api.XcAutomatV1SerialPortUtil.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws IOException, NumberFormatException {
                byte[] readData = new byte[1024];
                while (XcAutomatV1SerialPortUtil.this.flag) {
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (XcAutomatV1SerialPortUtil.this.inputStream != null) {
                        int size = XcAutomatV1SerialPortUtil.this.inputStream.read(readData);
                        if (size > 0) {
                            XcAutomatV1SerialPortUtil.access$284(XcAutomatV1SerialPortUtil.this, DataUtil.bytesToHexString(readData, size));
                            if (XcAutomatV1SerialPortUtil.this.RecData.length() >= 12) {
                                String AA = XcAutomatV1SerialPortUtil.this.RecData.substring(0, 2);
                                String CC = XcAutomatV1SerialPortUtil.this.RecData.substring(10, 12);
                                String commad = XcAutomatV1SerialPortUtil.this.RecData.substring(4, 6);
                                if (AA.equals("aa") && CC.equals("cc")) {
                                    if (commad.equals("00")) {
                                        int status = Integer.parseInt(XcAutomatV1SerialPortUtil.this.RecData.substring(6, 8));
                                        String code = XcAutomatV1SerialPortUtil.this.RecData.substring(8, 10);
                                        if (status == 1) {
                                            MotorTestCallBack.doMotorStatus(true);
                                            CommandCallBack.doDelvier(1, Integer.parseInt(code, 16), "success");
                                        } else {
                                            MotorTestCallBack.doMotorStatus(false);
                                            CommandCallBack.doDelvier(2, Integer.parseInt(code, 16), YedPayConfig.PAY_MANT_STATUS_FAILED);
                                        }
                                    } else if (commad.equals(VendeleComUtil.CMD_SLOT_DRIVER_TRANSFOR)) {
                                        int status2 = Integer.parseInt(XcAutomatV1SerialPortUtil.this.RecData.substring(6, 8));
                                        String code2 = XcAutomatV1SerialPortUtil.this.RecData.substring(8, 10);
                                        if (status2 == 1) {
                                            MotorTestCallBack.doMotorStatus(true);
                                            CommandCallBack.doDelvier(1, Integer.parseInt(code2, 16), "success");
                                        } else {
                                            MotorTestCallBack.doMotorStatus(false);
                                            CommandCallBack.doDelvier(2, Integer.parseInt(code2, 16), YedPayConfig.PAY_MANT_STATUS_FAILED);
                                        }
                                    }
                                }
                                XcAutomatV1SerialPortUtil.this.RecData = "";
                            }
                            Log.e("readData", XcAutomatV1SerialPortUtil.this.RecData);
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
