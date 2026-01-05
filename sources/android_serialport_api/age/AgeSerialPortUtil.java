package android_serialport_api.age;

import android.util.Log;
import android_serialport_api.SerialPort;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.utils.DataUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import org.apache.commons.cli.HelpFormatter;
import org.greenrobot.eventbus.EventBus;

/* loaded from: classes2.dex */
public class AgeSerialPortUtil {
    public static final String LED_OFF = "05E8040001FF0E";
    public static final String LED_ON = "05E7040001FF0F";
    public static AgeSerialPortUtil instance;
    private BufferedReader br;
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String pathname = SystemData.age_com;
    private String RecData = "";
    private String TAG = "AgeSerialPortUtil";

    static /* synthetic */ String access$284(AgeSerialPortUtil x0, Object x1) {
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

    public static AgeSerialPortUtil getInstance() {
        if (instance == null) {
            instance = new AgeSerialPortUtil();
        }
        return instance;
    }

    private AgeSerialPortUtil() {
        Log.e("AgeSerialPortUtil", "ICCardSerialPortUtil");
    }

    public void openSerialPort() {
        Log.i(this.TAG, "打开串口");
        try {
            if (!fileIsExists(this.pathname) || this.flag || this.pathname.equals("NONE")) {
                return;
            }
            SerialPort serialPort = new SerialPort(new File(this.pathname), ConfigUtil.baudrate, 0);
            this.serialPort = serialPort;
            this.inputStream = serialPort.getInputStream();
            this.outputStream = this.serialPort.getOutputStream();
            this.flag = true;
            receiveSerialPort();
            Log.i(this.TAG, "串口打开成功");
            LogToFile.d(LogToFile.LOG_COM, "串口打开成功:AgeSerialPortUtil", "M810");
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
            this.RecData = "";
            this.outputStream.write(data);
            this.outputStream.flush();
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
        Thread thread = new Thread() { // from class: android_serialport_api.age.AgeSerialPortUtil.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws IOException {
                String str;
                String str2;
                String str3;
                byte[] readData;
                String str4 = "AgeSerialPortUtil age:";
                String str5 = "AgeSerialPortUtil Invalid date format in RecData: ";
                String str6 = ConfigUtil.WX_FACE_YONG_UNKNOW;
                byte[] readData2 = new byte[1024];
                while (AgeSerialPortUtil.this.flag) {
                    try {
                    } catch (Exception e) {
                        e = e;
                        str = str4;
                        str2 = str5;
                        str3 = str6;
                        readData = readData2;
                    }
                    if (AgeSerialPortUtil.this.inputStream != null) {
                        int size = AgeSerialPortUtil.this.inputStream.read(readData2);
                        if (size <= 0) {
                            str = str4;
                            str2 = str5;
                            str3 = str6;
                            readData = readData2;
                        } else {
                            try {
                                AgeSerialPortUtil.access$284(AgeSerialPortUtil.this, DataUtil.bytes2String(readData2));
                                Log.i(AgeSerialPortUtil.this.TAG, "readData:" + AgeSerialPortUtil.this.RecData);
                                LogToFile.d(LogToFile.LOG_COM, "AgeSerialPortUtil接收到数据2:" + AgeSerialPortUtil.this.RecData, "M810");
                                String hexData = DataUtil.bytesToHexString(readData2, readData2.length);
                                String str7 = AgeSerialPortUtil.this.TAG;
                                StringBuilder sb = new StringBuilder();
                                readData = readData2;
                                try {
                                    sb.append("AgeSerialPortUtil Raw Hex Data: ");
                                    sb.append(hexData);
                                    Log.i(str7, sb.toString());
                                    LogToFile.d(LogToFile.LOG_COM, "AgeSerialPortUtil Raw Hex Data:" + hexData, "M810");
                                    if (AgeSerialPortUtil.this.RecData.length() >= 8) {
                                        AgeSerialPortUtil ageSerialPortUtil = AgeSerialPortUtil.this;
                                        ageSerialPortUtil.RecData = ageSerialPortUtil.RecData.trim();
                                        AgeSerialPortUtil ageSerialPortUtil2 = AgeSerialPortUtil.this;
                                        ageSerialPortUtil2.RecData = ageSerialPortUtil2.RecData.replaceAll("[\\x00]", "");
                                        if (AgeSerialPortUtil.this.RecData.matches("\\d{8}")) {
                                            String first = AgeSerialPortUtil.this.RecData.substring(0, 1);
                                            try {
                                                String three = AgeSerialPortUtil.this.RecData.substring(2, 3);
                                                if ((!first.equals(str6) && !first.equals(ConfigUtil.WX_FACE_YONG)) || (!three.equals(str6) && !three.equals(ConfigUtil.WX_FACE_YONG) && !three.equals(ConfigUtil.WX_FACE_YONG_NOT) && !three.equals("3"))) {
                                                    try {
                                                        String str8 = AgeSerialPortUtil.this.TAG;
                                                        StringBuilder sb2 = new StringBuilder();
                                                        sb2.append(str5);
                                                        str3 = str6;
                                                        try {
                                                            sb2.append(AgeSerialPortUtil.this.RecData);
                                                            Log.e(str8, sb2.toString());
                                                            LogToFile.d(LogToFile.LOG_COM, str5 + AgeSerialPortUtil.this.RecData, "M810");
                                                            str = str4;
                                                            str2 = str5;
                                                        } catch (Exception e2) {
                                                            e = e2;
                                                            str = str4;
                                                            str2 = str5;
                                                            e.printStackTrace();
                                                            AgeSerialPortUtil.this.RecData = "";
                                                            readData2 = readData;
                                                            str4 = str;
                                                            str6 = str3;
                                                            str5 = str2;
                                                        }
                                                    } catch (Exception e3) {
                                                        e = e3;
                                                        str3 = str6;
                                                    }
                                                } else {
                                                    str3 = str6;
                                                    StringBuilder sb3 = new StringBuilder();
                                                    str2 = str5;
                                                    try {
                                                        sb3.append(AgeSerialPortUtil.this.RecData.substring(4, 8));
                                                        sb3.append(HelpFormatter.DEFAULT_OPT_PREFIX);
                                                        sb3.append(AgeSerialPortUtil.this.RecData.substring(0, 2));
                                                        sb3.append(HelpFormatter.DEFAULT_OPT_PREFIX);
                                                        sb3.append(AgeSerialPortUtil.this.RecData.substring(2, 4));
                                                        String readAge = sb3.toString();
                                                        try {
                                                            int age = AgeSerialPortUtil.getAge(AgeSerialPortUtil.parse(readAge));
                                                            Log.i(AgeSerialPortUtil.this.TAG, str4 + age);
                                                            LogToFile.d(LogToFile.LOG_COM, str4 + age, "M810");
                                                            AgeMode ageMode = new AgeMode();
                                                            ageMode.setAge(age);
                                                            EventBus.getDefault().post(ageMode);
                                                            str = str4;
                                                        } catch (Exception e4) {
                                                            String str9 = AgeSerialPortUtil.this.TAG;
                                                            StringBuilder sb4 = new StringBuilder();
                                                            sb4.append("AgeSerialPortUtil Error calculating age: ");
                                                            str = str4;
                                                            try {
                                                                sb4.append(e4.getMessage());
                                                                Log.e(str9, sb4.toString());
                                                                LogToFile.d(LogToFile.LOG_COM, "AgeSerialPortUtil Error calculating age: " + e4.getMessage(), "M810");
                                                            } catch (Exception e5) {
                                                                e = e5;
                                                                try {
                                                                    e.printStackTrace();
                                                                    AgeSerialPortUtil.this.RecData = "";
                                                                } catch (Exception e6) {
                                                                    e = e6;
                                                                    e.printStackTrace();
                                                                    readData2 = readData;
                                                                    str4 = str;
                                                                    str6 = str3;
                                                                    str5 = str2;
                                                                }
                                                                readData2 = readData;
                                                                str4 = str;
                                                                str6 = str3;
                                                                str5 = str2;
                                                            }
                                                        }
                                                    } catch (Exception e7) {
                                                        e = e7;
                                                        str = str4;
                                                    }
                                                }
                                            } catch (Exception e8) {
                                                e = e8;
                                                str = str4;
                                                str2 = str5;
                                                str3 = str6;
                                            }
                                        } else {
                                            str = str4;
                                            str2 = str5;
                                            str3 = str6;
                                            Log.e(AgeSerialPortUtil.this.TAG, "AgeSerialPortUtil Received data does not match expected date format: " + AgeSerialPortUtil.this.RecData);
                                            LogToFile.d(LogToFile.LOG_COM, "AgeSerialPortUtil Received data does not match expected date format: " + AgeSerialPortUtil.this.RecData, "M810");
                                        }
                                    } else {
                                        str = str4;
                                        str2 = str5;
                                        str3 = str6;
                                        Log.e(AgeSerialPortUtil.this.TAG, "AgeSerialPortUtil Received data is too short: " + AgeSerialPortUtil.this.RecData);
                                        LogToFile.d(LogToFile.LOG_COM, "AgeSerialPortUtil Received data is too short: " + AgeSerialPortUtil.this.RecData, "M810");
                                    }
                                } catch (Exception e9) {
                                    e = e9;
                                    str = str4;
                                    str2 = str5;
                                    str3 = str6;
                                }
                            } catch (Exception e10) {
                                e = e10;
                                str = str4;
                                str2 = str5;
                                str3 = str6;
                                readData = readData2;
                            }
                            AgeSerialPortUtil.this.RecData = "";
                        }
                        readData2 = readData;
                        str4 = str;
                        str6 = str3;
                        str5 = str2;
                    } else {
                        return;
                    }
                }
            }
        };
        this.receiveThread = thread;
        thread.start();
    }

    public static Date parse(String strDate) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.parse(strDate);
    }

    public static int getAge(Date birthDay) throws Exception {
        Calendar cal = Calendar.getInstance();
        if (cal.before(birthDay)) {
            Log.i("getAge", "出生日期晚于当前时间，无法计算");
            LogToFile.d(LogToFile.LOG_COM, "出生日期晚于当前时间，无法计算", "M810");
        }
        int yearNow = cal.get(1);
        int monthNow = cal.get(2);
        int dayOfMonthNow = cal.get(5);
        cal.setTime(birthDay);
        int yearBirth = cal.get(1);
        int monthBirth = cal.get(2);
        int dayOfMonthBirth = cal.get(5);
        int age = yearNow - yearBirth;
        if (monthNow <= monthBirth) {
            if (monthNow == monthBirth) {
                return dayOfMonthNow < dayOfMonthBirth ? age - 1 : age;
            }
            return age - 1;
        }
        return age;
    }
}
