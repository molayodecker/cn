package android_serialport_api;

import android.util.Log;
import android_serialport_api.vendele_util.VendeleComUtil;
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
import java.text.DecimalFormat;

/* loaded from: classes2.dex */
public class ZYSerialPortUtil {
    public static ZYSerialPortUtil instance;
    private static final String pathname = SystemData.core_com;
    private String TAG;
    private BufferedReader br;
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String RecData = "";

    static /* synthetic */ String access$284(ZYSerialPortUtil x0, Object x1) {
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

    public static ZYSerialPortUtil getInstance() {
        if (instance == null) {
            instance = new ZYSerialPortUtil();
        }
        return instance;
    }

    private ZYSerialPortUtil() {
        String simpleName = getClass().getSimpleName();
        this.TAG = simpleName;
        Log.e(simpleName, "ZYSerialPortUtil");
    }

    public void openSrialPort() {
        Log.i(this.TAG, "打开串口");
        try {
            String str = pathname;
            if (fileIsExists(str) && !this.flag) {
                SerialPort serialPort = new SerialPort(new File(str), ConfigUtil.baudrate_19200, 0);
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
        Thread thread = new Thread() { // from class: android_serialport_api.ZYSerialPortUtil.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws IOException {
                int size;
                byte[] readData = new byte[1024];
                new DecimalFormat("#.0");
                while (ZYSerialPortUtil.this.flag) {
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (ZYSerialPortUtil.this.inputStream != null) {
                        int count = ZYSerialPortUtil.this.inputStream.available();
                        if (count != 0 && (size = ZYSerialPortUtil.this.inputStream.read(readData)) > 0) {
                            ZYSerialPortUtil.access$284(ZYSerialPortUtil.this, DataUtil.bytesToHexString(readData, size));
                            int length = ZYSerialPortUtil.this.RecData.length();
                            if (length >= 18) {
                                String top = ZYSerialPortUtil.this.RecData.substring(0, 4);
                                String cmd = ZYSerialPortUtil.this.RecData.substring(4, 6);
                                String code = ZYSerialPortUtil.this.RecData.substring(8, 10);
                                String status = ZYSerialPortUtil.this.RecData.substring(10, 12);
                                String data = ZYSerialPortUtil.this.RecData.substring(6, 16);
                                if (top.equalsIgnoreCase("555A")) {
                                    if (cmd.equals(VendeleComUtil.CMD_SLOT_DRIVER_TRANSFOR)) {
                                        if (status.equals("00")) {
                                            MotorTestCallBack.doMotorStatus(true);
                                            CommandCallBack.doDelvier(1, Integer.parseInt(code), "success");
                                        } else {
                                            MotorTestCallBack.doMotorStatus(false);
                                            CommandCallBack.doDelvier(2, Integer.parseInt(code), YedPayConfig.PAY_MANT_STATUS_FAILED);
                                        }
                                    }
                                    ZYSerialPortUtil.this.sendSerialPort(ZYSerialPortUtil.ackCommond(cmd, data));
                                }
                                ZYSerialPortUtil.this.RecData = "";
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

    public static String sendCommond(String code) throws NumberFormatException {
        String xor = "00" + code + "000000";
        String byte9 = DataUtil.checkXor(xor);
        return "AAA5" + VendeleComUtil.CMD_SLOT_DRIVER_TRANSFOR + xor + byte9;
    }

    public static String ackCommond(String cmd, String data) throws NumberFormatException {
        String byte9 = DataUtil.checkXor(data);
        return "AAA500" + data + byte9;
    }
}
