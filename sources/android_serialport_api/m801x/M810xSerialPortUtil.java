package android_serialport_api.m801x;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android_serialport_api.SerialPort;
import android_serialport_api.vendele_util.VendeleComUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.TimeUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import kotlin.UByte;

/* loaded from: classes.dex */
public class M810xSerialPortUtil {
    public static final String com_0003 = "E10300030002";
    public static final String com_0004 = "E10300040002";
    public static final String com_Tem = "010300040002";
    public static final String com_deliver = "0300030001";
    public static final String com_get_Acceptable_value_coins = "E1030007000A";
    public static final String com_get_Coin_dispenser_balance = "E10300060008";
    public static final String com_get_accepted_papermoney = "E1030009000A";
    public static final String com_get_age = "E103000B0001";
    public static final String com_get_allow_accepted_coin = "E103000C0001";
    public static final String com_get_allow_accepted_papermoney = "E103000D0001";
    public static final String com_get_papermoney_dispenser_balance = "E103000A0008";
    public static final String com_mdb_configuration = "E10300010002";
    public static final String com_mdb_deliver = "100001000204";
    public static final String com_mdb_post_zero = "E1102001000204";
    public static final String com_mdb_price_select = "E10300030002";
    public static final String com_mdb_select_zero = "E10300050002";
    public static final String com_pay_cancel = "E10610020001";
    public static final String com_pay_post = "E1102004000306";
    public static final String com_pay_post_success = "E10610010001";
    public static final String com_pay_result = "E1061003";
    public static final String com_pay_vacancies = "E10300050002";
    public static final String com_relay = "01060001";
    public static final String com_send_age = "E1061008";
    public static final String com_send_collection_completed = "E10610010001";
    public static final String com_send_time = "E1102005000408";
    public static final String com_set_accepted_coin = "E1061004";
    public static final String com_set_accepted_papermoney = "E1061005";
    public static final String com_version = "E10300020002";
    public static M810xSerialPortUtil instance;
    private BufferedReader br;
    public double pay_cion;
    private static final String pathname = SystemData.core_com;
    public static String SendDatd = "";
    public static String com_addr = VendeleComUtil.CMD_POLL;
    public static final List<Double> accepted_coinsValues = new ArrayList();
    public static final List<Double> accepted_billValues = new ArrayList();
    public static final Map<Integer, Integer> coinCounts = new HashMap();
    public static final Map<Integer, Boolean> billTypes = new HashMap();
    public static final Map<Integer, Boolean> coinTypes = new HashMap();
    public static final Map<Integer, Integer> papermoney_Counts = new HashMap();
    public static String com_data = "";
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String RecData = "";
    private String TAG = getClass().getSimpleName();
    private int tem_time = 1500;
    public int deliver_status = 0;
    public int selectStatus = 0;
    public double minPos = -1.0d;
    private String com_send_type = "";
    private String comType = "";
    private int tem_count = 0;
    public double zero = 0.0d;
    public double zero_all = 0.0d;
    public double totPrice = 0.0d;
    public int first_code = 0;
    private int sendTime = 500;
    public boolean pay_post_status = false;
    public boolean isCpm_Pay_Post = false;
    public int age = 0;
    public boolean isSendPos = false;
    public String isHgOrc = "";
    public List<ComModel> cmdData = new ArrayList();
    private ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();

    static /* synthetic */ String access$484(M810xSerialPortUtil x0, Object x1) {
        String str = x0.RecData + x1;
        x0.RecData = str;
        return str;
    }

    static /* synthetic */ int access$708(M810xSerialPortUtil x0) {
        int i = x0.tem_count;
        x0.tem_count = i + 1;
        return i;
    }

    public void pay_post_success() {
        if (this.pay_post_status) {
            this.scheduledExecutorService.schedule(new Runnable() { // from class: android_serialport_api.m801x.M810xSerialPortUtil.1
                @Override // java.lang.Runnable
                public void run() {
                    M810xSerialPortUtil.this.setCom_send_type("E10610010001");
                    M810xSerialPortUtil.this.sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf("E10610010001")));
                    M810xSerialPortUtil.this.pay_post_status = false;
                }
            }, 500L, TimeUnit.MILLISECONDS);
        }
    }

    public void m801_result(int result) {
        setCom_send_type(com_pay_result);
        if (result == 1) {
            sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf("E10610030001")));
        } else {
            sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf("E10610030000")));
        }
    }

    public String getCom_send_type() {
        return this.com_send_type;
    }

    public void setCom_send_type(String com_send_type) {
        this.com_send_type = com_send_type;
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

    public static M810xSerialPortUtil getInstance() {
        if (instance == null) {
            instance = new M810xSerialPortUtil();
        }
        return instance;
    }

    private M810xSerialPortUtil() {
        Log.e(this.TAG, "VendelecSerialPortUtil");
    }

    public void openSrialPort() {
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
            setCom_send_type(com_version);
            sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(com_version)));
            try {
                this.minPos = Double.parseDouble(MyApplication.getInstance().getConfig("M801_S", "-1"));
            } catch (Exception e) {
                e.printStackTrace();
            }
            Handler handler_ = new Handler(Looper.getMainLooper());
            handler_.postDelayed(new Runnable() { // from class: android_serialport_api.m801x.M810xSerialPortUtil.2
                @Override // java.lang.Runnable
                public void run() {
                    M810xSerialPortUtil.this.setCom_send_type(M810xSerialPortUtil.com_get_allow_accepted_papermoney);
                    M810xSerialPortUtil.this.sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_get_allow_accepted_papermoney)));
                    M810xSerialPortUtil.this.setCom_send_type(M810xSerialPortUtil.com_get_Acceptable_value_coins);
                    M810xSerialPortUtil.this.sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_get_Acceptable_value_coins)));
                    M810xSerialPortUtil.this.setCom_send_type(M810xSerialPortUtil.com_get_allow_accepted_coin);
                    M810xSerialPortUtil.this.sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_get_allow_accepted_coin)));
                }
            }, 500L);
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() { // from class: android_serialport_api.m801x.M810xSerialPortUtil.3
                @Override // java.lang.Runnable
                public void run() {
                    M810xSerialPortUtil.this.send_get_accepted_papermoney();
                }
            }, 2000L);
            new Thread(new Runnable() { // from class: android_serialport_api.m801x.M810xSerialPortUtil.4
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        byte[] date = {(byte) (TimeUtil.getYearInt() >> 8), (byte) TimeUtil.getYearInt(), (byte) TimeUtil.getMonthInt(), (byte) TimeUtil.getDateInt(), (byte) TimeUtil.getHourInt(), (byte) TimeUtil.getMinuteInt(), (byte) TimeUtil.getSecondInt(), 0};
                        String cmdData = DataUtil.bytesToHexString(date);
                        while (cmdData.length() < 16) {
                            cmdData = ConfigUtil.WX_FACE_YONG_UNKNOW + cmdData;
                        }
                        Log.e(M810xSerialPortUtil.this.TAG, "当前时间:" + cmdData);
                        String data = M810xSerialPortUtil.com_send_time + cmdData;
                        M810xSerialPortUtil.this.setCom_send_type(M810xSerialPortUtil.com_send_time);
                        M810xSerialPortUtil.this.sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(data)));
                        byte[] date2 = {(byte) (M810xSerialPortUtil.this.age >> 8), (byte) M810xSerialPortUtil.this.age};
                        String ageData = DataUtil.bytesToHexString(date2);
                        while (ageData.length() < 4) {
                            ageData = ConfigUtil.WX_FACE_YONG_UNKNOW + ageData;
                        }
                        String ageData2 = M810xSerialPortUtil.com_send_age + ageData;
                        M810xSerialPortUtil.this.setCom_send_type(M810xSerialPortUtil.com_send_age);
                        M810xSerialPortUtil.this.sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(ageData2)));
                        Log.e(M810xSerialPortUtil.this.TAG, "当前年龄:" + M810xSerialPortUtil.this.age);
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                }
            }).start();
            Log.i(this.TAG, "串口打开成功");
            LogToFile.d(LogToFile.LOG_COM, "串口打开成功:", "M810");
        } catch (Exception e2) {
            e2.printStackTrace();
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

    public synchronized void sendSerialPort(String data) {
        int len;
        try {
            len = this.cmdData.size();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (len > 30) {
            return;
        }
        ComModel comModel = new ComModel();
        comModel.setCmd(data);
        comModel.setCmdType(this.com_send_type);
        this.cmdData.add(comModel);
        if (this.com_send_type.equals(com_pay_cancel)) {
            ComModel comModel2 = new ComModel();
            comModel2.setCmd(null);
            comModel2.setCmdType(this.com_send_type);
            this.cmdData.add(comModel2);
            ComModel comModel3 = new ComModel();
            comModel3.setCmd(null);
            comModel3.setCmdType(this.com_send_type);
            this.cmdData.add(comModel3);
            return;
        }
        return;
    }

    public synchronized void sendSerialPort(String data, boolean isDelete) {
        int len;
        try {
            len = this.cmdData.size();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (len > 30) {
            return;
        }
        boolean isAdd = false;
        String comType = this.com_send_type;
        Iterator<ComModel> it = this.cmdData.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            ComModel c = it.next();
            if (c.getCmdType().equals(comType)) {
                isAdd = true;
                break;
            }
        }
        if (isAdd) {
            return;
        }
        ComModel comModel = new ComModel();
        comModel.setCmd(data);
        comModel.setCmdType(comType);
        comModel.setDelete(isDelete);
        this.cmdData.add(comModel);
    }

    /* JADX WARN: Code restructure failed: missing block: B:7:0x001c, code lost:
    
        r3.cmdData.remove(r1);
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public synchronized void removeCmd(java.lang.String r4) {
        /*
            r3 = this;
            monitor-enter(r3)
            java.util.List<android_serialport_api.m801x.ComModel> r0 = r3.cmdData     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            int r0 = r0.size()     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            r1 = 0
        L8:
            if (r1 >= r0) goto L25
            java.util.List<android_serialport_api.m801x.ComModel> r2 = r3.cmdData     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            java.lang.Object r2 = r2.get(r1)     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            android_serialport_api.m801x.ComModel r2 = (android_serialport_api.m801x.ComModel) r2     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            java.lang.String r2 = r2.getCmdType()     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            boolean r2 = r2.equals(r4)     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            if (r2 == 0) goto L22
            java.util.List<android_serialport_api.m801x.ComModel> r2 = r3.cmdData     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            r2.remove(r1)     // Catch: java.lang.Throwable -> L26 java.lang.Exception -> L28
            goto L25
        L22:
            int r1 = r1 + 1
            goto L8
        L25:
            goto L2c
        L26:
            r4 = move-exception
            goto L2e
        L28:
            r0 = move-exception
            r0.printStackTrace()     // Catch: java.lang.Throwable -> L26
        L2c:
            monitor-exit(r3)
            return
        L2e:
            monitor-exit(r3)
            goto L31
        L30:
            throw r4
        L31:
            goto L30
        */
        throw new UnsupportedOperationException("Method not decompiled: android_serialport_api.m801x.M810xSerialPortUtil.removeCmd(java.lang.String):void");
    }

    public synchronized void sendSerialPort() {
        try {
            if (this.flag && fileIsExists(pathname)) {
                List<ComModel> list = this.cmdData;
                if (list != null && list.size() > 0) {
                    String data = this.cmdData.get(0).getCmd();
                    this.comType = this.cmdData.get(0).getCmdType();
                    boolean isDelete = this.cmdData.get(0).isDelete();
                    byte[] sendData = DataUtil.hexStringToBytes(data);
                    if (sendData != null) {
                        if (this.comType.equals("E10610010001") || this.comType.equals(com_pay_cancel)) {
                            this.isCpm_Pay_Post = false;
                        }
                        this.outputStream.write(sendData);
                        this.outputStream.flush();
                        Log.e("发送串口数据", data);
                        this.cmdData.get(0).setSend(true);
                    }
                    if (!isDelete) {
                        this.cmdData.remove(0);
                    }
                    LogToFile.d(LogToFile.LOG_COM, "串口发送数据:" + data, "M810");
                }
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
        Thread thread = new Thread() { // from class: android_serialport_api.m801x.M810xSerialPortUtil.5
            /* JADX WARN: Removed duplicated region for block: B:325:0x0d17 A[EXC_TOP_SPLITTER, SYNTHETIC] */
            @Override // java.lang.Thread, java.lang.Runnable
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void run() throws java.lang.InterruptedException, java.io.IOException, java.lang.NumberFormatException {
                /*
                    Method dump skipped, instructions count: 3524
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: android_serialport_api.m801x.M810xSerialPortUtil.AnonymousClass5.run():void");
            }
        };
        this.receiveThread = thread;
        thread.start();
    }

    public void send_get_accepted_papermoney() {
        setCom_send_type(com_get_accepted_papermoney);
        sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(com_get_accepted_papermoney)));
    }

    public void send_get_Coin_dispenser_balance() {
        setCom_send_type(com_get_Coin_dispenser_balance);
        sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(com_get_Coin_dispenser_balance)));
    }

    public void send_set_accepted_papermoney(Map<Integer, Boolean> billTypes2) {
        int types = 0;
        for (Map.Entry<Integer, Boolean> entry : billTypes2.entrySet()) {
            if (entry.getValue().booleanValue()) {
                types |= 1 << (entry.getKey().intValue() - 1);
            }
        }
        String typesHex = String.format("%04X", Integer.valueOf(types));
        setCom_send_type(com_set_accepted_papermoney);
        String com_ = com_set_accepted_papermoney + typesHex;
        sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(com_)));
    }

    public void send_set_accepted_coin(Map<Integer, Boolean> billTypes2) {
        int types = 0;
        for (Map.Entry<Integer, Boolean> entry : billTypes2.entrySet()) {
            if (entry.getValue().booleanValue()) {
                types |= 1 << (entry.getKey().intValue() - 1);
            }
        }
        String typesHex = String.format("%04X", Integer.valueOf(types));
        setCom_send_type(com_set_accepted_coin);
        String com_ = com_set_accepted_coin + typesHex;
        sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(com_)));
    }

    public void send_get_papermoney_dispenser_balance() {
        setCom_send_type(com_get_papermoney_dispenser_balance);
        sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(com_get_papermoney_dispenser_balance)));
    }

    private String formatDouble(double d) {
        return String.format(".2f", Double.valueOf(d));
    }

    public void send_CoinRestriction(Boolean bool) {
        byte[] bArr;
        if (bool.booleanValue()) {
            bArr = new byte[]{1, 6, 0, -6, 0, 0, 104, 59};
        } else {
            bArr = new byte[]{1, 6, 0, -6, 0, 1, 104, 59};
        }
        byte[] bArrAppendByte = appendByte(bArr, bool.booleanValue() ? (byte) 1 : (byte) 0);
        byte[] bArrComputeCRC = CRCUtil.computeCRC(bArrAppendByte);
        String strBytesToHexString = DataUtil.bytesToHexString(appendByte(appendByte(bArrAppendByte, bArrComputeCRC[0]), bArrComputeCRC[1]));
        Log.i(this.TAG, "-------------------串口发送值为 : " + strBytesToHexString);
        sendSerialPort(strBytesToHexString);
    }

    private byte[] appendByte(byte[] array, byte value) {
        byte[] newArray = new byte[array.length + 1];
        System.arraycopy(array, 0, newArray, 0, array.length);
        newArray[array.length] = value;
        return newArray;
    }

    /* loaded from: classes2.dex */
    public static class CRCUtil {
        public static byte[] computeCRC(byte[] data) {
            int crc = 65535;
            for (byte b : data) {
                crc ^= b & UByte.MAX_VALUE;
                for (int i = 0; i < 8; i++) {
                    if ((crc & 1) != 0) {
                        crc = (crc >> 1) ^ 40961;
                    } else {
                        crc >>= 1;
                    }
                }
            }
            return new byte[]{(byte) (crc & 255), (byte) ((crc >> 8) & 255)};
        }
    }
}
