package android_serialport_api.sg2038Model;

import ZtlApi.ZtlManager;
import android.util.Log;
import android_serialport_api.SerialPort;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.utils.DataUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import org.greenrobot.eventbus.EventBus;

/* loaded from: classes2.dex */
public class SG2038SerialPortUtil {
    public static SG2038SerialPortUtil instance;
    private BufferedReader br;
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String pathname = "/dev/ttyACM";
    private String RecData = "";
    private String TAG = "SG2038SerialPortUtil";

    static /* synthetic */ String access$284(SG2038SerialPortUtil x0, Object x1) {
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

    public static SG2038SerialPortUtil getInstance() {
        if (instance == null) {
            instance = new SG2038SerialPortUtil();
        }
        return instance;
    }

    private SG2038SerialPortUtil() {
        Log.e("SG2038SerialPortUtil", "ICCardSerialPortUtil");
    }

    public void openSerialPort() {
        Log.i(this.TAG, "打开串口");
        for (int i = 0; i < 10; i++) {
            try {
                String fileName = this.pathname + i;
                Log.i(this.TAG, "pathname：" + fileName);
                if (fileIsExists(fileName)) {
                    if (!this.flag) {
                        int result = ZtlManager.GetInstance().execRootCmdSilent("chmod -R 777 /dev/ttyACM*");
                        Log.i(this.TAG, "执行：chmod -R 777 /dev/ttyACM*,result:" + result);
                        SerialPort serialPort = new SerialPort(new File(fileName), ConfigUtil.baudrate, 0);
                        this.serialPort = serialPort;
                        this.inputStream = serialPort.getInputStream();
                        this.outputStream = this.serialPort.getOutputStream();
                        this.flag = true;
                        receiveSerialPort();
                        Log.i(this.TAG, "打开串口成功" + fileName);
                        return;
                    }
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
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
            if (fileIsExists(this.pathname)) {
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
        Thread thread = new Thread() { // from class: android_serialport_api.sg2038Model.SG2038SerialPortUtil.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws IOException {
                byte[] readData = new byte[1024];
                while (SG2038SerialPortUtil.this.flag) {
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (SG2038SerialPortUtil.this.inputStream != null) {
                        int size = SG2038SerialPortUtil.this.inputStream.read(readData);
                        if (size > 0) {
                            SG2038SerialPortUtil.access$284(SG2038SerialPortUtil.this, DataUtil.bytesToHexString(readData, size));
                            SG2038SerialPortUtil.this.RecData.length();
                            Log.i("readData", SG2038SerialPortUtil.this.RecData);
                            if (SG2038SerialPortUtil.this.RecData.contains("0a") || SG2038SerialPortUtil.this.RecData.contains(ConfigUtil.modleA)) {
                                SG2038SerialPortUtil sG2038SerialPortUtil = SG2038SerialPortUtil.this;
                                sG2038SerialPortUtil.RecData = sG2038SerialPortUtil.RecData.substring(0, SG2038SerialPortUtil.this.RecData.indexOf("0a"));
                                Log.i("readData2", SG2038SerialPortUtil.this.RecData);
                                sg2038Model sg2038Model = new sg2038Model();
                                sg2038Model.setSg2038Data(DataUtil.hex2String(SG2038SerialPortUtil.this.RecData));
                                EventBus.getDefault().post(sg2038Model);
                                SG2038SerialPortUtil.this.RecData = "";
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
