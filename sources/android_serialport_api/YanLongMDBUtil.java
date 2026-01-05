package android_serialport_api;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android_serialport_api.age.AgeMode;
import android_serialport_api.m801x.CallBack.M8o1PayModel;
import android_serialport_api.m801x.CallBack.MdbPosCallBack;
import android_serialport_api.m801x.CallBack.MdbZero;
import android_serialport_api.m801x.ComModel;
import android_serialport_api.vendele_util.VendeleComUtil;
import com.facebook.stetho.dumpapp.Framer;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.pos.PosMsg;
import en.openvem.standardv2.pos.YanLongMDBUtilMsg;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.UByte;
import org.greenrobot.eventbus.EventBus;

/* loaded from: classes2.dex */
public class YanLongMDBUtil {
    public static final String com_CONFIG_COIN_LIMIT = "0600F3";
    public static final String com_CONFIG_PAPER_MONEY_LIMIT = "0600FA";
    public static final String com_CREDIT_CARD_CHARGE = "100003";
    public static final String com_ENABLE_DISABLE_FUNCTION = "060007";
    public static final String com_QUERY_COIN_AMOUNT_AUTH = "030001";
    public static final String com_QUERY_COIN_CHANGE = "030011";
    public static final String com_QUERY_COIN_DENOMINATION_COUNT = "030021";
    public static final String com_QUERY_COIN_STATUS = "0300000001";
    public static final String com_QUERY_PAPER_MONEY_CHANGE = "030013";
    public static final String com_QUERY_REFUND_STATUS = "030006";
    public static final String com_QUERY_RESOLUTION = "0300F7";
    public static final String com_QUERY_UNREFUNDED_AMOUNT = "030003";
    public static final String com_REFUND_COIN = "060006";
    public static final String com_RESET_MDB = "060008";
    public static final String com_SET_PULSE_BASE = "0600FE";
    public static final String com_SET_PURCHASE_AGE = "0600F6";
    public static final String com_SET_REDEEMER_BASE = "0600FD";
    public static final String com_SET_RESOLUTION = "0600F7";
    public static final String com_SHIPMENT_STATUS = "060005";
    public static YanLongMDBUtil instance = null;
    private static final String pathname = "/dev/ttyS3";
    private BufferedReader br;
    private ScheduledFuture<?> keepAliveFuture;
    public double pay_cion;
    public int pay_cion_Cashjl;
    public volatile Query_Type query_Type;
    ScheduledFuture<?> retryFuture;
    public static String SendDatd = "";
    public static String com_addr = VendeleComUtil.CMD_POLL;
    public static String com_data = "";
    private SerialPort serialPort = null;
    private InputStream inputStream = null;
    private OutputStream outputStream = null;
    private Thread receiveThread = null;
    private boolean flag = false;
    private String RecData = "";
    private String TAG = getClass().getSimpleName();
    private int tem_time = 1500;
    public int retryCount = 0;
    private final int MAX_RETRIES = 6;
    private final int RETRY_DELAY_MS = 3000;
    public boolean statusResponseReceived = false;
    private ScheduledExecutorService scheduledExecutorService2 = Executors.newSingleThreadScheduledExecutor();
    private AtomicInteger currentTaskId = new AtomicInteger(0);
    public int deliver_status = 0;
    public int selectStatus = 0;
    public double minPos = -1.0d;
    private String com_send_type = "";
    private String comType = "";
    private int tem_count = 0;
    public double zero = 0.0d;
    public double zero_all = 0.0d;
    public double totPrice = 0.0d;
    public List<String> cash_pay_mode = new ArrayList();
    public int first_code = 0;
    private int sendTime = 500;
    public boolean pay_post_status = false;
    public boolean isCpm_Pay_Post = false;
    public int age = 0;
    public boolean isSendPos = false;
    public List<ComModel> cmdData = new ArrayList();
    private ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
    public boolean isNoReturn = false;
    public boolean mdbCashEnabled = false;
    public boolean mdbPosEnabled = false;
    public String channel = "";
    public int price = 0;
    public int Need_change_amount = 0;

    public enum Query_Type {
        AGE_AUTHENTICATION,
        PAYMENT_STATUS,
        UNREFUNDED_AMOUNT,
        HARDWARE_CONFIGURATION,
        KEEP_CONNECTION
    }

    static /* synthetic */ String access$384(YanLongMDBUtil x0, Object x1) {
        String str = x0.RecData + x1;
        x0.RecData = str;
        return str;
    }

    public void recordCashPayment(String paymentType) {
        this.cash_pay_mode.add(paymentType);
    }

    public String getCashPaymentType() {
        boolean hasCoin = false;
        boolean hasPaper = false;
        for (String paymentType : this.cash_pay_mode) {
            if (paymentType == "coin") {
                hasCoin = true;
            } else if (paymentType == ConfigUtil.pay_code_paper) {
                hasPaper = true;
            }
        }
        if (hasCoin && hasPaper) {
            return ConfigUtil.pay_code_coin_paper;
        }
        if (hasCoin) {
            return "coin";
        }
        if (hasPaper) {
            return ConfigUtil.pay_code_paper;
        }
        return null;
    }

    public void pay_cancel() {
        send_ENABLE_DISABLE_FUNCTION(false, false, false, false);
        int i = this.pay_cion_Cashjl;
        if (i > 0) {
            send_REFUND_COIN(i);
            if (WaimaoV3Activity.instance != null) {
                WaimaoV3Activity.instance.show_changeRefundDialog();
            }
        }
        send_SHIPMENT_STATUS(false);
    }

    public void pay_post_success() {
        if (this.pay_post_status) {
            this.scheduledExecutorService.schedule(new Runnable() { // from class: android_serialport_api.YanLongMDBUtil.1
                @Override // java.lang.Runnable
                public void run() {
                    YanLongMDBUtil.this.pay_post_status = false;
                    YanLongMDBUtil.this.isCpm_Pay_Post = false;
                }
            }, 500L, TimeUnit.MILLISECONDS);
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

    public static YanLongMDBUtil getInstance() {
        if (instance == null) {
            instance = new YanLongMDBUtil();
        }
        return instance;
    }

    private YanLongMDBUtil() {
        Log.e(this.TAG, "VendelecSerialPortUtil");
    }

    public void openSrialPort() {
        Log.i(this.TAG, "打开串口");
        try {
            if (!fileIsExists("/dev/ttyS3") || this.flag || "/dev/ttyS3".equals("NONE")) {
                return;
            }
            SerialPort serialPort = new SerialPort(new File("/dev/ttyS3"), ConfigUtil.baudrate, 0);
            this.serialPort = serialPort;
            this.inputStream = serialPort.getInputStream();
            this.outputStream = this.serialPort.getOutputStream();
            this.flag = true;
            receiveSerialPort();
            send_RESET_MDB();
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() { // from class: android_serialport_api.YanLongMDBUtil.2
                @Override // java.lang.Runnable
                public void run() {
                    YanLongMDBUtil.this.send_QUERY_RESOLUTION();
                }
            }, 1000L);
            Log.i(this.TAG, "YanLongMDBUtil 串口打开成功");
            LogToFile.d(LogToFile.LOG_COM, "YanLongMDBUtil 串口打开成功:", "M810");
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
        throw new UnsupportedOperationException("Method not decompiled: android_serialport_api.YanLongMDBUtil.removeCmd(java.lang.String):void");
    }

    public synchronized void sendSerialPort() {
        try {
            if (this.flag && fileIsExists("/dev/ttyS3")) {
                List<ComModel> list = this.cmdData;
                if (list != null && list.size() > 0) {
                    String data = this.cmdData.get(0).getCmd();
                    this.comType = this.cmdData.get(0).getCmdType();
                    boolean isDelete = this.cmdData.get(0).isDelete();
                    byte[] sendData = DataUtil.hexStringToBytes(data);
                    if (sendData != null) {
                        this.outputStream.write(sendData);
                        this.outputStream.flush();
                        Log.e("YanLongMDBUtil 发送串口数据", data);
                        this.cmdData.get(0).setSend(true);
                    }
                    if (!isDelete) {
                        this.cmdData.remove(0);
                    }
                    LogToFile.d(LogToFile.LOG_COM, "YanLongMDBUtil 串口发送数据:" + data, "M810");
                }
                this.RecData = "";
            }
        } catch (IOException e) {
            e.printStackTrace();
            Log.i("teststring", "串口数据发送失败");
        }
    }

    private void receiveSerialPort() {
        if (this.receiveThread != null) {
            return;
        }
        Thread thread = new Thread() { // from class: android_serialport_api.YanLongMDBUtil.3
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws InterruptedException, IOException {
                byte[] readData;
                Exception e;
                int size;
                String refundStatus;
                String cardState;
                String str_cardStatus;
                byte[] readData2 = new byte[1024];
                while (YanLongMDBUtil.this.flag) {
                    try {
                        Thread.sleep(YanLongMDBUtil.this.sendTime);
                    } catch (Exception e2) {
                        readData = readData2;
                        e = e2;
                    }
                    if (YanLongMDBUtil.this.inputStream != null) {
                        int count = YanLongMDBUtil.this.inputStream.available();
                        if (count == 0 || (size = YanLongMDBUtil.this.inputStream.read(readData2)) <= 0) {
                            readData = readData2;
                        } else {
                            YanLongMDBUtil.access$384(YanLongMDBUtil.this, DataUtil.bytesToHexString(readData2, size));
                            DataUtil.Log(YanLongMDBUtil.this.TAG, false, "YanLongMDBUtil 串口接收:" + YanLongMDBUtil.this.RecData + ",com_addr:" + YanLongMDBUtil.com_addr, true);
                            if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_SET_PURCHASE_AGE)) {
                                try {
                                    byte[] responseData = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                    if (responseData.length < 8) {
                                        DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置购买年龄返回数据长度不足", true);
                                    } else {
                                        byte[] dataWithoutCRC = new byte[responseData.length - 2];
                                        System.arraycopy(responseData, 0, dataWithoutCRC, 0, dataWithoutCRC.length);
                                        byte[] calculatedCRC = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC);
                                        byte[] receivedCRC = {responseData[responseData.length - 2], responseData[responseData.length - 1]};
                                        if (calculatedCRC[0] != receivedCRC[0] || calculatedCRC[1] != receivedCRC[1]) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置购买年龄返回数据 CRC 校验失败", true);
                                        } else {
                                            int setAge = responseData[5] & UByte.MAX_VALUE;
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, false, "设置购买年龄成功，年龄为: " + setAge, true);
                                        }
                                    }
                                    readData = readData2;
                                } catch (Exception e3) {
                                    readData = readData2;
                                    e = e3;
                                    e.printStackTrace();
                                    readData2 = readData;
                                }
                            } else {
                                int i = 4;
                                if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_QUERY_COIN_AMOUNT_AUTH)) {
                                    byte[] responseData2 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                    if (responseData2.length >= 14) {
                                        byte[] dataWithoutCRC2 = new byte[responseData2.length - 2];
                                        System.arraycopy(responseData2, 0, dataWithoutCRC2, 0, dataWithoutCRC2.length);
                                        byte[] calculatedCRC2 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC2);
                                        byte[] receivedCRC2 = {responseData2[responseData2.length - 2], responseData2[responseData2.length - 1]};
                                        if (calculatedCRC2[0] != receivedCRC2[0] || calculatedCRC2[1] != receivedCRC2[1]) {
                                            readData = readData2;
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询入币金额及身份验证情况返回数据 CRC 校验失败", true);
                                        } else {
                                            YanLongMDBUtil.this.statusResponseReceived = true;
                                            YanLongMDBUtil.this.retryCount = 0;
                                            if (YanLongMDBUtil.this.retryFuture != null && !YanLongMDBUtil.this.retryFuture.isDone()) {
                                                YanLongMDBUtil.this.retryFuture.cancel(false);
                                            }
                                            int xx = responseData2[3] & UByte.MAX_VALUE;
                                            int yy = responseData2[4] & UByte.MAX_VALUE;
                                            int coinHigh = responseData2[5] & UByte.MAX_VALUE;
                                            int coinLow = responseData2[6] & UByte.MAX_VALUE;
                                            int billHigh = responseData2[7] & UByte.MAX_VALUE;
                                            int billLow = responseData2[8] & UByte.MAX_VALUE;
                                            readData = readData2;
                                            try {
                                                int refundHigh = responseData2[9] & UByte.MAX_VALUE;
                                                int count2 = responseData2[10];
                                                int refundLow = count2 & 255;
                                                int i2 = responseData2[11] & 255;
                                                int escrowHigh = responseData2[12];
                                                int i3 = escrowHigh & 255;
                                                int escrowLow = responseData2[13];
                                                int i4 = escrowLow & 255;
                                                int ageHigh = responseData2[14];
                                                int ageLow = ageHigh & 255;
                                                if (YanLongMDBUtil.this.query_Type != Query_Type.AGE_AUTHENTICATION) {
                                                    if (YanLongMDBUtil.this.query_Type != Query_Type.HARDWARE_CONFIGURATION) {
                                                        if (YanLongMDBUtil.this.query_Type != Query_Type.PAYMENT_STATUS) {
                                                            if (YanLongMDBUtil.this.query_Type != Query_Type.UNREFUNDED_AMOUNT) {
                                                                if (YanLongMDBUtil.this.query_Type == Query_Type.KEEP_CONNECTION) {
                                                                    if (YanLongMDBUtil.this.keepAliveFuture != null && !YanLongMDBUtil.this.keepAliveFuture.isDone()) {
                                                                        YanLongMDBUtil.this.keepAliveFuture.cancel(false);
                                                                    }
                                                                    YanLongMDBUtil yanLongMDBUtil = YanLongMDBUtil.this;
                                                                    yanLongMDBUtil.keepAliveFuture = yanLongMDBUtil.scheduledExecutorService.schedule(new Runnable() { // from class: android_serialport_api.YanLongMDBUtil.3.3
                                                                        @Override // java.lang.Runnable
                                                                        public void run() {
                                                                            if (YanLongMDBUtil.this.query_Type == Query_Type.KEEP_CONNECTION) {
                                                                                Log.d(YanLongMDBUtil.this.TAG, "query_Type == Query_Type.KEEP_CONNECTION  继续获取");
                                                                                YanLongMDBUtil.getInstance().retryCount = 0;
                                                                                YanLongMDBUtil.getInstance().statusResponseReceived = false;
                                                                                YanLongMDBUtil.this.send_QUERY_COIN_AMOUNT_AUTH(false, Query_Type.KEEP_CONNECTION);
                                                                                return;
                                                                            }
                                                                            DataUtil.Log(YanLongMDBUtil.this.TAG, false, "query_Type 已改变，不再重发", true);
                                                                        }
                                                                    }, 1000L, TimeUnit.MILLISECONDS);
                                                                }
                                                            } else {
                                                                int refundAmount = (refundHigh * 256) + refundLow;
                                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "退币退不完零钱入币金额倍数: " + refundAmount, true);
                                                                double d = (double) (YanLongMDBUtil.this.Need_change_amount - refundAmount);
                                                                double d2 = YanLongMDBUtil.this.minPos;
                                                                Double.isNaN(d);
                                                                double actualRefundAmount = d * d2;
                                                                MdbZero m = new MdbZero();
                                                                m.setStatus(2);
                                                                m.setCash(actualRefundAmount);
                                                                m.setTotalCash_amount(YanLongMDBUtil.getInstance().pay_cion);
                                                                double cion = YanLongMDBUtil.getInstance().pay_cion - actualRefundAmount;
                                                                m.setPay_cash(cion);
                                                                double d3 = refundAmount;
                                                                double d4 = YanLongMDBUtil.this.minPos;
                                                                Double.isNaN(d3);
                                                                m.setCashNotRefunded_amount(d3 * d4);
                                                                YanLongMDBUtil.getInstance().pay_cion = 0.0d;
                                                                YanLongMDBUtil.getInstance().pay_cion_Cashjl = 0;
                                                                EventBus.getDefault().post(m);
                                                                M8o1PayModel m2 = new M8o1PayModel();
                                                                m2.setM810_vacancies(YanLongMDBUtil.getInstance().pay_cion);
                                                                m2.setM810_vacancies_str(new DecimalFormat("##0.00").format(YanLongMDBUtil.getInstance().pay_cion));
                                                                EventBus.getDefault().post(m2);
                                                                if (refundAmount > 0) {
                                                                    StringBuilder sb = new StringBuilder();
                                                                    sb.append("找零不足，未退完金额：");
                                                                    double d5 = refundAmount;
                                                                    double d6 = YanLongMDBUtil.this.minPos;
                                                                    Double.isNaN(d5);
                                                                    sb.append(d5 * d6);
                                                                    PostUtil.machineError(VendeleComUtil.CMD_SLOT_DRIVER_TRANSFOR, sb.toString());
                                                                }
                                                                Log.d(YanLongMDBUtil.this.TAG, "查询退币未退完金额成功，计算已找零金额为: " + actualRefundAmount);
                                                                YanLongMDBUtil.getInstance().retryCount = 0;
                                                                YanLongMDBUtil.getInstance().statusResponseReceived = false;
                                                                YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, Query_Type.KEEP_CONNECTION);
                                                                YanLongMDBUtil.getInstance().send_ENABLE_DISABLE_FUNCTION(false, false, true, false);
                                                            }
                                                        } else {
                                                            int cardState_code = yy & 255;
                                                            switch (cardState_code) {
                                                                case 0:
                                                                    cardState = "正常状态";
                                                                    break;
                                                                case 1:
                                                                    cardState = "刷卡状态";
                                                                    break;
                                                                case 2:
                                                                    cardState = "扣款成功";
                                                                    break;
                                                                case 3:
                                                                    cardState = "按下退币杆";
                                                                    break;
                                                                default:
                                                                    cardState = "未知状态";
                                                                    break;
                                                            }
                                                            final int coinAmount = (coinHigh * 256) + coinLow;
                                                            final int billAmount = (billHigh * 256) + billLow;
                                                            Log.d(YanLongMDBUtil.this.TAG, "XX YY: " + xx + " " + yy);
                                                            String str = YanLongMDBUtil.this.TAG;
                                                            StringBuilder sb2 = new StringBuilder();
                                                            sb2.append("硬币入币金额倍数: ");
                                                            sb2.append(coinAmount);
                                                            Log.d(str, sb2.toString());
                                                            Log.d(YanLongMDBUtil.this.TAG, "纸币入币金额倍数: " + billAmount);
                                                            if (YanLongMDBUtil.this.mdbCashEnabled) {
                                                                if (YanLongMDBUtil.this.pay_cion > 0.0d || coinAmount > 0 || billAmount > 0) {
                                                                    int Amount = 0;
                                                                    if (coinAmount > 0) {
                                                                        DataUtil.Log(YanLongMDBUtil.this.TAG, false, "硬币入币金额倍数: " + coinAmount, true);
                                                                        Amount = 0 + coinAmount;
                                                                        YanLongMDBUtil.this.recordCashPayment("coin");
                                                                    }
                                                                    if (billAmount > 0) {
                                                                        DataUtil.Log(YanLongMDBUtil.this.TAG, false, "纸币入币金额倍数: " + billAmount, true);
                                                                        Amount += billAmount;
                                                                        YanLongMDBUtil.this.recordCashPayment(ConfigUtil.pay_code_paper);
                                                                    }
                                                                    YanLongMDBUtil yanLongMDBUtil2 = YanLongMDBUtil.this;
                                                                    double d7 = yanLongMDBUtil2.pay_cion;
                                                                    double d8 = Amount;
                                                                    double d9 = YanLongMDBUtil.this.minPos;
                                                                    Double.isNaN(d8);
                                                                    yanLongMDBUtil2.pay_cion = d7 + (d8 * d9);
                                                                    YanLongMDBUtil.this.pay_cion_Cashjl += Amount;
                                                                    if (YanLongMDBUtil.this.pay_cion > 0.0d && YanLongMDBUtil.this.mdbPosEnabled) {
                                                                        YanLongMDBUtil.this.send_ENABLE_DISABLE_FUNCTION(true, true, false, true);
                                                                        YanLongMDBUtil.this.send_SHIPMENT_STATUS(false);
                                                                    }
                                                                    DataUtil.Log(YanLongMDBUtil.this.TAG, false, "接收到金额:" + YanLongMDBUtil.this.pay_cion, true);
                                                                    M8o1PayModel m3 = new M8o1PayModel();
                                                                    m3.setM810_vacancies(YanLongMDBUtil.this.pay_cion);
                                                                    m3.setM810_vacancies_str(new DecimalFormat("##0.00").format(YanLongMDBUtil.this.pay_cion));
                                                                    EventBus.getDefault().post(m3);
                                                                    YanLongMDBUtil.this.scheduledExecutorService.schedule(new Runnable() { // from class: android_serialport_api.YanLongMDBUtil.3.1
                                                                        @Override // java.lang.Runnable
                                                                        public void run() {
                                                                            PosMsg posMsg = new PosMsg();
                                                                            posMsg.setPosMsg(ConfigUtil.currency + "" + YanLongMDBUtil.this.pay_cion);
                                                                            posMsg.setPay_cion(YanLongMDBUtil.this.pay_cion);
                                                                            String paymentCode = YanLongMDBUtil.this.getCashPaymentType();
                                                                            posMsg.setPay_code(paymentCode);
                                                                            if (coinAmount > 0 || billAmount > 0) {
                                                                                posMsg.setIsNewPay(true);
                                                                            } else {
                                                                                posMsg.setIsNewPay(false);
                                                                            }
                                                                            EventBus.getDefault().post(posMsg);
                                                                        }
                                                                    }, 10L, TimeUnit.MILLISECONDS);
                                                                } else if (YanLongMDBUtil.this.mdbCashEnabled) {
                                                                    YanLongMDBUtil.getInstance().retryCount = 0;
                                                                    YanLongMDBUtil.getInstance().statusResponseReceived = false;
                                                                    YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, Query_Type.PAYMENT_STATUS);
                                                                }
                                                            }
                                                            if (YanLongMDBUtil.this.mdbPosEnabled) {
                                                                if (cardState_code == 0) {
                                                                    YanLongMDBUtil.this.send_CREDIT_CARD_CHARGE();
                                                                    YanLongMDBUtil.getInstance().retryCount = 0;
                                                                    YanLongMDBUtil.getInstance().statusResponseReceived = false;
                                                                    YanLongMDBUtil.this.send_QUERY_COIN_AMOUNT_AUTH(false, Query_Type.PAYMENT_STATUS);
                                                                } else if (cardState_code != 1 && cardState_code == 2) {
                                                                    YanLongMDBUtil yanLongMDBUtil3 = YanLongMDBUtil.this;
                                                                    double d10 = yanLongMDBUtil3.price;
                                                                    double d11 = YanLongMDBUtil.this.minPos;
                                                                    Double.isNaN(d10);
                                                                    yanLongMDBUtil3.pay_cion = d10 * d11;
                                                                    DataUtil.Log(YanLongMDBUtil.this.TAG, false, "pos 扣款成功处理 接收到金额:" + YanLongMDBUtil.this.pay_cion, true);
                                                                    M8o1PayModel m4 = new M8o1PayModel();
                                                                    m4.setM810_vacancies(YanLongMDBUtil.this.pay_cion);
                                                                    m4.setM810_vacancies_str(new DecimalFormat("##0.00").format(YanLongMDBUtil.this.pay_cion));
                                                                    EventBus.getDefault().post(m4);
                                                                    YanLongMDBUtil.this.scheduledExecutorService.schedule(new Runnable() { // from class: android_serialport_api.YanLongMDBUtil.3.2
                                                                        @Override // java.lang.Runnable
                                                                        public void run() {
                                                                            PosMsg posMsg = new PosMsg();
                                                                            posMsg.setPosMsg(ConfigUtil.currency + "" + YanLongMDBUtil.this.pay_cion);
                                                                            posMsg.setPay_cion(YanLongMDBUtil.this.pay_cion);
                                                                            posMsg.setPay_code("pos");
                                                                            EventBus.getDefault().post(posMsg);
                                                                        }
                                                                    }, 500L, TimeUnit.MILLISECONDS);
                                                                } else {
                                                                    YanLongMDBUtil.getInstance().retryCount = 0;
                                                                    YanLongMDBUtil.getInstance().statusResponseReceived = false;
                                                                    YanLongMDBUtil.this.send_QUERY_COIN_AMOUNT_AUTH(false, Query_Type.PAYMENT_STATUS);
                                                                }
                                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "刷卡器当前状态:" + cardState, true);
                                                            }
                                                        }
                                                    } else {
                                                        boolean coinStatus = (xx & 1) == 0;
                                                        boolean billStatus = (xx & 2) == 0;
                                                        boolean cardStatus = (xx & 4) == 0;
                                                        boolean exchangerStatus = (xx & 8) == 0;
                                                        boolean mdbCoinEnabled = (xx & 16) == 0;
                                                        if ((xx & 32) == 0) {
                                                        }
                                                        if ((xx & 64) == 0) {
                                                        }
                                                        boolean z = (xx & 128) == 0;
                                                        MdbPosCallBack.doPosMin(0, 1.0d);
                                                        Log.d(YanLongMDBUtil.this.TAG, "所有设备状态查询成功：");
                                                        String str2 = YanLongMDBUtil.this.TAG;
                                                        StringBuilder sb3 = new StringBuilder();
                                                        sb3.append("硬币器状态:");
                                                        String str3 = "正常";
                                                        sb3.append(coinStatus ? "正常" : "异常");
                                                        Log.d(str2, sb3.toString());
                                                        String str4 = YanLongMDBUtil.this.TAG;
                                                        StringBuilder sb4 = new StringBuilder();
                                                        sb4.append("纸币器状态:");
                                                        sb4.append(billStatus ? "正常" : "异常");
                                                        Log.d(str4, sb4.toString());
                                                        String str5 = YanLongMDBUtil.this.TAG;
                                                        StringBuilder sb5 = new StringBuilder();
                                                        sb5.append("刷卡器状态:");
                                                        sb5.append(cardStatus ? "正常" : "异常");
                                                        Log.d(str5, sb5.toString());
                                                        String str6 = YanLongMDBUtil.this.TAG;
                                                        StringBuilder sb6 = new StringBuilder();
                                                        sb6.append("兑币器状态:");
                                                        if (!exchangerStatus) {
                                                            str3 = "异常";
                                                        }
                                                        sb6.append(str3);
                                                        Log.d(str6, sb6.toString());
                                                    }
                                                } else {
                                                    switch (ageLow) {
                                                        case 0:
                                                            str_cardStatus = "未刷卡";
                                                            break;
                                                        case 1:
                                                            str_cardStatus = "未检测到年龄";
                                                            break;
                                                        case 2:
                                                            str_cardStatus = "低于限制年龄";
                                                            break;
                                                        case 3:
                                                            str_cardStatus = "大等于限制年龄";
                                                            break;
                                                        default:
                                                            str_cardStatus = "未知状态";
                                                            break;
                                                    }
                                                    AgeMode ageMode = new AgeMode();
                                                    if (ageLow == 3) {
                                                        DataUtil.Log(YanLongMDBUtil.this.TAG, false, "身份认证成功", true);
                                                        ageMode.setAge(21);
                                                        EventBus.getDefault().post(ageMode);
                                                    } else if (ageLow == 2) {
                                                        ageMode.setAge(0);
                                                        EventBus.getDefault().post(ageMode);
                                                    }
                                                    Log.d(YanLongMDBUtil.this.TAG, "刷卡情况: " + str_cardStatus);
                                                }
                                                Log.d(YanLongMDBUtil.this.TAG, "查询入币金额及身份验证情况成功：");
                                            } catch (Exception e4) {
                                                e = e4;
                                                e.printStackTrace();
                                                readData2 = readData;
                                            }
                                        }
                                    } else {
                                        readData = readData2;
                                        DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询入币金额及身份验证情况返回数据长度不足", true);
                                    }
                                } else {
                                    readData = readData2;
                                    if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_QUERY_RESOLUTION)) {
                                        byte[] responseData3 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData3.length < 7) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询入币、退币分辨率返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC3 = new byte[responseData3.length - 2];
                                            System.arraycopy(responseData3, 0, dataWithoutCRC3, 0, dataWithoutCRC3.length);
                                            byte[] calculatedCRC3 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC3);
                                            byte[] receivedCRC3 = {responseData3[responseData3.length - 2], responseData3[responseData3.length - 1]};
                                            if (calculatedCRC3[0] != receivedCRC3[0] || calculatedCRC3[1] != receivedCRC3[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询入币、退币分辨率返回数据 CRC 校验失败", true);
                                            } else {
                                                int resolutionCode = responseData3[4] & 255;
                                                switch (resolutionCode) {
                                                    case 0:
                                                        YanLongMDBUtil.this.minPos = 0.01d;
                                                        break;
                                                    case 1:
                                                        YanLongMDBUtil.this.minPos = 1.0d;
                                                        break;
                                                    case 2:
                                                        YanLongMDBUtil.this.minPos = 10.0d;
                                                        break;
                                                    case 3:
                                                        YanLongMDBUtil.this.minPos = 100.0d;
                                                        break;
                                                    default:
                                                        YanLongMDBUtil.this.minPos = -1.0d;
                                                        break;
                                                }
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "查询入币、退币分辨率成功，分辨率为: " + YanLongMDBUtil.this.minPos, true);
                                                MdbPosCallBack.doPosMin(-1, YanLongMDBUtil.this.minPos);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_SET_RESOLUTION)) {
                                        byte[] responseData4 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData4.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置分辨率返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC4 = new byte[responseData4.length - 2];
                                            System.arraycopy(responseData4, 0, dataWithoutCRC4, 0, dataWithoutCRC4.length);
                                            byte[] calculatedCRC4 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC4);
                                            byte[] receivedCRC4 = {responseData4[responseData4.length - 2], responseData4[responseData4.length - 1]};
                                            if (calculatedCRC4[0] != receivedCRC4[0] || calculatedCRC4[1] != receivedCRC4[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置分辨率返回数据 CRC 校验失败", true);
                                            } else {
                                                int setResolution = responseData4[5] & 255;
                                                switch (setResolution) {
                                                    case 0:
                                                        YanLongMDBUtil.this.minPos = 0.01d;
                                                        break;
                                                    case 1:
                                                        YanLongMDBUtil.this.minPos = 1.0d;
                                                        break;
                                                    case 2:
                                                        YanLongMDBUtil.this.minPos = 10.0d;
                                                        break;
                                                    case 3:
                                                        YanLongMDBUtil.this.minPos = 100.0d;
                                                        break;
                                                    default:
                                                        YanLongMDBUtil.this.minPos = -1.0d;
                                                        break;
                                                }
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "设置分辨率成功，当前分辨率为: " + YanLongMDBUtil.this.minPos, true);
                                                YanLongMDBUtilMsg yanLongMDBUtilMsg = new YanLongMDBUtilMsg();
                                                yanLongMDBUtilMsg.setPosMsg("Resolution setting successful, current resolution is: " + YanLongMDBUtil.this.minPos);
                                                EventBus.getDefault().post(yanLongMDBUtilMsg);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_RESET_MDB)) {
                                        byte[] responseData5 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData5.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "复位 MDB 转换盒返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC5 = new byte[responseData5.length - 2];
                                            System.arraycopy(responseData5, 0, dataWithoutCRC5, 0, dataWithoutCRC5.length);
                                            byte[] calculatedCRC5 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC5);
                                            byte[] receivedCRC5 = {responseData5[responseData5.length - 2], responseData5[responseData5.length - 1]};
                                            if (calculatedCRC5[0] != receivedCRC5[0] || calculatedCRC5[1] != receivedCRC5[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "复位 MDB 转换盒返回数据 CRC 校验失败", true);
                                            } else {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "复位 MDB 转换盒成功", true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_ENABLE_DISABLE_FUNCTION)) {
                                        byte[] responseData6 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData6.length >= 8) {
                                            byte[] dataWithoutCRC6 = new byte[responseData6.length - 2];
                                            System.arraycopy(responseData6, 0, dataWithoutCRC6, 0, dataWithoutCRC6.length);
                                            byte[] calculatedCRC6 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC6);
                                            byte[] receivedCRC6 = {responseData6[responseData6.length - 2], responseData6[responseData6.length - 1]};
                                            if (calculatedCRC6[0] != receivedCRC6[0] || calculatedCRC6[1] != receivedCRC6[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "使能或禁止功能返回数据 CRC 校验失败", true);
                                            } else {
                                                int xx2 = responseData6[5] & 255;
                                                boolean mdbCoinEnabled2 = (xx2 & 1) == 0;
                                                boolean mdbBillEnabled = (xx2 & 2) == 0;
                                                boolean mdbCardEnabled = (xx2 & 4) == 0;
                                                boolean pulseCoinEnabled = (xx2 & 8) == 0;
                                                Log.d(YanLongMDBUtil.this.TAG, "使能或禁止功能操作成功：");
                                                String str7 = YanLongMDBUtil.this.TAG;
                                                StringBuilder sb7 = new StringBuilder();
                                                sb7.append("MDB 硬币器使能状态: ");
                                                String str8 = "使能";
                                                sb7.append(mdbCoinEnabled2 ? "使能" : "禁止");
                                                Log.d(str7, sb7.toString());
                                                String str9 = YanLongMDBUtil.this.TAG;
                                                StringBuilder sb8 = new StringBuilder();
                                                sb8.append("MDB 纸币器使能状态: ");
                                                sb8.append(mdbBillEnabled ? "使能" : "禁止");
                                                Log.d(str9, sb8.toString());
                                                String str10 = YanLongMDBUtil.this.TAG;
                                                StringBuilder sb9 = new StringBuilder();
                                                sb9.append("MDB 刷卡器使能状态: ");
                                                sb9.append(mdbCardEnabled ? "使能" : "禁止");
                                                Log.d(str10, sb9.toString());
                                                String str11 = YanLongMDBUtil.this.TAG;
                                                StringBuilder sb10 = new StringBuilder();
                                                sb10.append("脉冲硬币器使能状态: ");
                                                if (!pulseCoinEnabled) {
                                                    str8 = "禁止";
                                                }
                                                sb10.append(str8);
                                                Log.d(str11, sb10.toString());
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_SHIPMENT_STATUS)) {
                                        byte[] responseData7 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData7.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "出货状态下发返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC7 = new byte[responseData7.length - 2];
                                            System.arraycopy(responseData7, 0, dataWithoutCRC7, 0, dataWithoutCRC7.length);
                                            byte[] calculatedCRC7 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC7);
                                            byte[] receivedCRC7 = {responseData7[responseData7.length - 2], responseData7[responseData7.length - 1]};
                                            if (calculatedCRC7[0] != receivedCRC7[0] || calculatedCRC7[1] != receivedCRC7[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "出货状态下发返回数据 CRC 校验失败", true);
                                            } else {
                                                int status = responseData7[5] & 255;
                                                String result = status == 1 ? "出货成功" : "出货失败";
                                                Log.d(YanLongMDBUtil.this.TAG, "出货状态下发成功，结果: " + result);
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "出货状态下发成功，结果: " + result, true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_CREDIT_CARD_CHARGE)) {
                                        byte[] responseData8 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData8.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, false, "信用卡刷卡请求扣款返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC8 = new byte[responseData8.length - 2];
                                            System.arraycopy(responseData8, 0, dataWithoutCRC8, 0, dataWithoutCRC8.length);
                                            byte[] calculatedCRC8 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC8);
                                            byte[] receivedCRC8 = {responseData8[responseData8.length - 2], responseData8[responseData8.length - 1]};
                                            if (calculatedCRC8[0] != receivedCRC8[0] || calculatedCRC8[1] != receivedCRC8[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "信用卡刷卡请求扣款返回数据 CRC 校验失败", true);
                                            } else if (responseData8[1] == 16) {
                                                Log.d(YanLongMDBUtil.this.TAG, "信用卡刷卡请求扣款成功");
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "信用卡刷卡请求扣款成功", true);
                                            } else if (responseData8[1] == 144) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "信用卡刷卡请求扣款异常", true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_REFUND_COIN)) {
                                        byte[] responseData9 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData9.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "退币返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC9 = new byte[responseData9.length - 2];
                                            System.arraycopy(responseData9, 0, dataWithoutCRC9, 0, dataWithoutCRC9.length);
                                            byte[] calculatedCRC9 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC9);
                                            byte[] receivedCRC9 = {responseData9[responseData9.length - 2], responseData9[responseData9.length - 1]};
                                            if (calculatedCRC9[0] != receivedCRC9[0] || calculatedCRC9[1] != receivedCRC9[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "退币返回数据 CRC 校验失败", true);
                                            } else {
                                                int amountHigh = responseData9[4] & UByte.MAX_VALUE;
                                                int amountLow = responseData9[5] & UByte.MAX_VALUE;
                                                int amount = (amountHigh << 8) | amountLow;
                                                double d12 = amount;
                                                double d13 = YanLongMDBUtil.this.minPos;
                                                Double.isNaN(d12);
                                                double actualAmount = d12 * d13;
                                                YanLongMDBUtil.this.Need_change_amount = amount;
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "设置退币成功，设置退币金额为: " + actualAmount, true);
                                                YanLongMDBUtil.this.send_QUERY_REFUND_STATUS();
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_QUERY_REFUND_STATUS)) {
                                        byte[] responseData10 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData10.length < 7) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询退币状态返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC10 = new byte[responseData10.length - 2];
                                            System.arraycopy(responseData10, 0, dataWithoutCRC10, 0, dataWithoutCRC10.length);
                                            byte[] calculatedCRC10 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC10);
                                            byte[] receivedCRC10 = {responseData10[responseData10.length - 2], responseData10[responseData10.length - 1]};
                                            if (calculatedCRC10[0] != receivedCRC10[0] || calculatedCRC10[1] != receivedCRC10[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询退币状态返回数据 CRC 校验失败", true);
                                            } else {
                                                int status2 = responseData10[4] & 255;
                                                switch (status2) {
                                                    case 0:
                                                        refundStatus = "退币中";
                                                        YanLongMDBUtil.this.send_QUERY_REFUND_STATUS();
                                                        break;
                                                    case 1:
                                                        refundStatus = "退币完成";
                                                        DataUtil.Log(YanLongMDBUtil.this.TAG, false, "查询退币状态 退币完成", true);
                                                        YanLongMDBUtil.getInstance().retryCount = 0;
                                                        YanLongMDBUtil.getInstance().statusResponseReceived = false;
                                                        YanLongMDBUtil.this.send_QUERY_COIN_AMOUNT_AUTH(false, Query_Type.UNREFUNDED_AMOUNT);
                                                        break;
                                                    default:
                                                        refundStatus = "未知状态";
                                                        break;
                                                }
                                                Log.d(YanLongMDBUtil.this.TAG, "查询退币状态成功，状态为: " + refundStatus);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_CONFIG_PAPER_MONEY_LIMIT)) {
                                        byte[] responseData11 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData11.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "配置纸币器入币限制功能返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC11 = new byte[responseData11.length - 2];
                                            System.arraycopy(responseData11, 0, dataWithoutCRC11, 0, dataWithoutCRC11.length);
                                            byte[] calculatedCRC11 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC11);
                                            byte[] receivedCRC11 = {responseData11[responseData11.length - 2], responseData11[responseData11.length - 1]};
                                            if (calculatedCRC11[0] != receivedCRC11[0] || calculatedCRC11[1] != receivedCRC11[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "配置纸币器入币限制功能返回数据 CRC 校验失败", true);
                                            } else {
                                                int setLimitType = responseData11[5] & 255;
                                                String limitTypeStr = setLimitType == 0 ? "由硬币器零钱控制" : "不受限制";
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "配置纸币器入币限制功能成功，限制类型为: " + limitTypeStr, true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_QUERY_PAPER_MONEY_CHANGE)) {
                                        byte[] responseData12 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData12.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询纸币器零钱存量返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC12 = new byte[responseData12.length - 2];
                                            System.arraycopy(responseData12, 0, dataWithoutCRC12, 0, dataWithoutCRC12.length);
                                            byte[] calculatedCRC12 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC12);
                                            byte[] receivedCRC12 = {responseData12[responseData12.length - 2], responseData12[responseData12.length - 1]};
                                            if (calculatedCRC12[0] != receivedCRC12[0] || calculatedCRC12[1] != receivedCRC12[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询纸币器零钱存量返回数据 CRC 校验失败", true);
                                            } else {
                                                int amount1 = responseData12[3] & UByte.MAX_VALUE;
                                                int amount2 = responseData12[4] & UByte.MAX_VALUE;
                                                int amount3 = responseData12[5] & UByte.MAX_VALUE;
                                                int amount4 = responseData12[6] & UByte.MAX_VALUE;
                                                int totalAmount = (amount1 << 24) | (amount2 << 16) | (amount3 << 8) | amount4;
                                                double d14 = totalAmount;
                                                double d15 = YanLongMDBUtil.this.minPos;
                                                Double.isNaN(d14);
                                                double actualAmount2 = d14 * d15;
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "查询纸币器零钱存量成功，实际金额为: " + actualAmount2, true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_CONFIG_COIN_LIMIT)) {
                                        byte[] responseData13 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData13.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "配置硬币器入币限制功能返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC13 = new byte[responseData13.length - 2];
                                            System.arraycopy(responseData13, 0, dataWithoutCRC13, 0, dataWithoutCRC13.length);
                                            byte[] calculatedCRC13 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC13);
                                            byte[] receivedCRC13 = {responseData13[responseData13.length - 2], responseData13[responseData13.length - 1]};
                                            if (calculatedCRC13[0] != receivedCRC13[0] || calculatedCRC13[1] != receivedCRC13[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "配置硬币器入币限制功能返回数据 CRC 校验失败", true);
                                            } else {
                                                int setLimitParam = responseData13[5] & UByte.MAX_VALUE;
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "配置硬币器入币限制功能成功，限制参数为: " + setLimitParam, true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_QUERY_COIN_CHANGE)) {
                                        byte[] responseData14 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData14.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询硬币器零钱存量返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC14 = new byte[responseData14.length - 2];
                                            System.arraycopy(responseData14, 0, dataWithoutCRC14, 0, dataWithoutCRC14.length);
                                            byte[] calculatedCRC14 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC14);
                                            byte[] receivedCRC14 = {responseData14[responseData14.length - 2], responseData14[responseData14.length - 1]};
                                            if (calculatedCRC14[0] != receivedCRC14[0] || calculatedCRC14[1] != receivedCRC14[1]) {
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询硬币器零钱存量返回数据 CRC 校验失败", true);
                                            } else {
                                                int amount12 = responseData14[3] & UByte.MAX_VALUE;
                                                int amount22 = responseData14[4] & UByte.MAX_VALUE;
                                                int amount32 = responseData14[5] & UByte.MAX_VALUE;
                                                int amount42 = responseData14[6] & UByte.MAX_VALUE;
                                                int totalAmount2 = (amount12 << 24) | (amount22 << 16) | (amount32 << 8) | amount42;
                                                double d16 = totalAmount2;
                                                double d17 = YanLongMDBUtil.this.minPos;
                                                Double.isNaN(d16);
                                                double actualAmount3 = d16 * d17;
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "查询硬币器零钱存量成功，实际金额为: " + actualAmount3, true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_QUERY_COIN_DENOMINATION_COUNT)) {
                                        byte[] responseData15 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData15.length < 20) {
                                            Log.e(YanLongMDBUtil.this.TAG, "查询硬币器零钱币种及个数返回数据长度不足");
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询硬币器零钱币种及个数返回数据长度不足", true);
                                        } else {
                                            byte[] dataWithoutCRC15 = new byte[responseData15.length - 2];
                                            System.arraycopy(responseData15, 0, dataWithoutCRC15, 0, dataWithoutCRC15.length);
                                            byte[] calculatedCRC15 = YanLongMDBUtil.this.calculateCRC(dataWithoutCRC15);
                                            byte[] receivedCRC15 = {responseData15[responseData15.length - 2], responseData15[responseData15.length - 1]};
                                            if (calculatedCRC15[0] != receivedCRC15[0] || calculatedCRC15[1] != receivedCRC15[1]) {
                                                Log.e(YanLongMDBUtil.this.TAG, "查询硬币器零钱币种及个数返回数据 CRC 校验失败");
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, true, "查询硬币器零钱币种及个数返回数据 CRC 校验失败", true);
                                            } else {
                                                StringBuilder result2 = new StringBuilder("查询硬币器零钱币种及个数成功：\n");
                                                int i5 = 0;
                                                while (i5 < 8) {
                                                    int denominationCode = responseData15[(i5 * 2) + 3] & UByte.MAX_VALUE;
                                                    int count_ = responseData15[(i5 * 2) + i] & UByte.MAX_VALUE;
                                                    double d18 = denominationCode;
                                                    double d19 = YanLongMDBUtil.this.minPos;
                                                    Double.isNaN(d18);
                                                    double denomination = d18 * d19;
                                                    result2.append("币种: ");
                                                    result2.append(denomination);
                                                    result2.append(" 元，个数: ");
                                                    result2.append(count_);
                                                    result2.append("\n");
                                                    i5++;
                                                    i = 4;
                                                }
                                                Log.d(YanLongMDBUtil.this.TAG, result2.toString());
                                                DataUtil.Log(YanLongMDBUtil.this.TAG, false, "查询硬币器零钱币种及个数:" + result2.toString(), true);
                                            }
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_SET_REDEEMER_BASE)) {
                                        byte[] responseData16 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData16.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置兑币器退币基数返回数据长度不足", true);
                                        } else if (!Arrays.equals(YanLongMDBUtil.this.calculateCRC(Arrays.copyOfRange(responseData16, 0, responseData16.length - 2)), new byte[]{responseData16[responseData16.length - 2], responseData16[responseData16.length - 1]})) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置兑币器退币基数CRC校验失败", true);
                                        } else {
                                            int baseHigh = responseData16[4] & UByte.MAX_VALUE;
                                            int baseLow = responseData16[5] & UByte.MAX_VALUE;
                                            int baseValue = (baseHigh << 8) | baseLow;
                                            YanLongMDBUtilMsg yanLongMDBUtilMsg2 = new YanLongMDBUtilMsg();
                                            yanLongMDBUtilMsg2.setPosMsg("Successfully set the withdrawal base for the coin dispenser, base value:" + baseValue);
                                            EventBus.getDefault().post(yanLongMDBUtilMsg2);
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, false, "设置兑币器退币基数成功，基数值: " + baseValue, true);
                                        }
                                    } else if (YanLongMDBUtil.this.comType.equals(YanLongMDBUtil.com_SET_PULSE_BASE)) {
                                        byte[] responseData17 = DataUtil.hexStringToBytes(YanLongMDBUtil.this.RecData);
                                        if (responseData17.length < 8) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置脉冲入币基数返回数据长度不足", true);
                                        } else if (!Arrays.equals(YanLongMDBUtil.this.calculateCRC(Arrays.copyOfRange(responseData17, 0, responseData17.length - 2)), new byte[]{responseData17[responseData17.length - 2], responseData17[responseData17.length - 1]})) {
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, true, "设置脉冲入币基数CRC校验失败", true);
                                        } else {
                                            int baseHigh2 = responseData17[4] & UByte.MAX_VALUE;
                                            int baseLow2 = responseData17[5] & UByte.MAX_VALUE;
                                            int baseValue2 = (baseHigh2 << 8) | baseLow2;
                                            YanLongMDBUtilMsg yanLongMDBUtilMsg3 = new YanLongMDBUtilMsg();
                                            yanLongMDBUtilMsg3.setPosMsg("Successfully set the pulse deposit base, base value:" + baseValue2);
                                            EventBus.getDefault().post(yanLongMDBUtilMsg3);
                                            DataUtil.Log(YanLongMDBUtil.this.TAG, false, "设置脉冲入币基数成功，基数值: " + baseValue2, true);
                                        }
                                    }
                                }
                            }
                        }
                        YanLongMDBUtil.this.sendSerialPort();
                        readData2 = readData;
                    } else {
                        return;
                    }
                }
            }
        };
        this.receiveThread = thread;
        thread.start();
    }

    private String formatDouble(double d) {
        return String.format(".2f", Double.valueOf(d));
    }

    public void send_SET_PURCHASE_AGE(int age) {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, -10, 0, (byte) age};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_SET_PURCHASE_AGE);
        sendSerialPort(hexData);
    }

    public void send_QUERY_COIN_AMOUNT_AUTH(final boolean isDelete, final Query_Type query_Type_) {
        ScheduledFuture<?> scheduledFuture = this.retryFuture;
        if (scheduledFuture != null && !scheduledFuture.isDone()) {
            this.retryFuture.cancel(false);
        }
        ScheduledFuture<?> scheduledFuture2 = this.keepAliveFuture;
        if (scheduledFuture2 != null && !scheduledFuture2.isDone()) {
            this.keepAliveFuture.cancel(false);
        }
        if (this.retryCount >= 6) {
            Log.e(this.TAG, "超过最大重试次数，取消发送读取状态指令");
            return;
        }
        if (this.statusResponseReceived) {
            Log.i(this.TAG, "已收到读取状态的响应，不再重发");
            return;
        }
        final int myTaskId = this.currentTaskId.incrementAndGet();
        if (this.query_Type != query_Type_) {
            DataUtil.Log(this.TAG, false, "send_QUERY_COIN_AMOUNT_AUTH 切换了 query_Type :" + query_Type_, true);
        }
        this.query_Type = query_Type_;
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 3, 0, 0, 0, 6};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        removeCmd(com_QUERY_COIN_AMOUNT_AUTH);
        setCom_send_type(com_QUERY_COIN_AMOUNT_AUTH);
        sendSerialPort(hexData, isDelete);
        this.retryCount++;
        this.retryFuture = this.scheduledExecutorService2.schedule(new Runnable() { // from class: android_serialport_api.YanLongMDBUtil.4
            @Override // java.lang.Runnable
            public void run() {
                if (myTaskId != YanLongMDBUtil.this.currentTaskId.get()) {
                    DataUtil.Log(YanLongMDBUtil.this.TAG, false, "send_QUERY_COIN_AMOUNT_AUTH 重发判断 任务ID不匹配，跳过", true);
                    return;
                }
                if (!YanLongMDBUtil.this.statusResponseReceived && YanLongMDBUtil.this.retryCount < 6) {
                    Log.e(YanLongMDBUtil.this.TAG, "没收到QUERY_COIN_AMOUNT_AUTH回复 重发 query_Type_:" + query_Type_);
                    LogToFile.d(LogToFile.LOG_COM, "没收到QUERY_COIN_AMOUNT_AUTH回复 重发 query_Type_:" + query_Type_, YanLongMDBUtil.this.TAG);
                    YanLongMDBUtil.this.send_QUERY_COIN_AMOUNT_AUTH(isDelete, query_Type_);
                    return;
                }
                if (YanLongMDBUtil.this.retryCount >= 6) {
                    Log.e(YanLongMDBUtil.this.TAG, "超过最大重试次数，取消发送读取状态指令");
                    LogToFile.d(LogToFile.LOG_COM, "超过最大重试次数，取消发送读取状态指令", YanLongMDBUtil.this.TAG);
                }
            }
        }, 3000L, TimeUnit.MILLISECONDS);
    }

    public void send_QUERY_RESOLUTION() {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 3, 0, -9, 0, 1};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_QUERY_RESOLUTION);
        sendSerialPort(hexData);
    }

    public void send_SET_RESOLUTION(int resolutionCode) {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, -9, 0, (byte) resolutionCode};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_SET_RESOLUTION);
        sendSerialPort(hexData);
    }

    public void send_RESET_MDB() {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, 8, 0, 1};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_RESET_MDB);
        sendSerialPort(hexData);
    }

    public void send_ENABLE_DISABLE_FUNCTION(boolean mdbCoinEnabled, boolean mdbBillEnabled, boolean mdbCardEnabled, boolean pulseCoinEnabled) {
        if (mdbCoinEnabled || mdbBillEnabled || pulseCoinEnabled) {
            this.mdbCashEnabled = true;
        } else {
            this.mdbCashEnabled = false;
        }
        this.mdbPosEnabled = mdbCardEnabled;
        int xx = 0;
        if (!mdbCoinEnabled) {
            xx = 0 | 1;
        }
        if (!mdbBillEnabled) {
            xx |= 2;
        }
        if (1 == 0) {
            xx |= 4;
        }
        if (!pulseCoinEnabled) {
            xx |= 8;
        }
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, 7, 0, (byte) xx};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_ENABLE_DISABLE_FUNCTION);
        sendSerialPort(hexData);
    }

    public void send_DISABLE_ALL_FUNCTION() {
        int xx = 0;
        if (0 == 0) {
            xx = 0 | 1;
        }
        if (0 == 0) {
            xx |= 2;
        }
        if (1 == 0) {
            xx |= 4;
        }
        if (0 == 0) {
            xx |= 8;
        }
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, 7, 0, (byte) xx};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_ENABLE_DISABLE_FUNCTION);
        sendSerialPort(hexData);
    }

    public void send_SHIPMENT_STATUS(boolean z) {
        byte[] bArr = {(byte) Integer.parseInt(com_addr, 16), 6, 0, 5, 0, z ? (byte) 1 : (byte) 0};
        byte[] bArrCalculateCRC = calculateCRC(bArr);
        byte[] bArr2 = new byte[bArr.length + bArrCalculateCRC.length];
        System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        System.arraycopy(bArrCalculateCRC, 0, bArr2, bArr.length, bArrCalculateCRC.length);
        String strBytesToHexString = DataUtil.bytesToHexString(bArr2);
        setCom_send_type(com_SHIPMENT_STATUS);
        sendSerialPort(strBytesToHexString);
    }

    public void send_CREDIT_CARD_CHARGE() throws NumberFormatException {
        int channelInt = Integer.parseInt(this.channel);
        int i = this.price;
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 16, 0, 3, 0, 2, 0, (byte) channelInt, (byte) (i >> 8), (byte) (i & 255)};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_CREDIT_CARD_CHARGE);
        sendSerialPort(hexData);
    }

    public void send_REFUND_COIN(int amount) {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, 6, (byte) (amount >> 8), (byte) (amount & 255)};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_REFUND_COIN);
        sendSerialPort(hexData);
    }

    public void send_QUERY_REFUND_STATUS() {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 3, 0, 6, 0, 1};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_QUERY_REFUND_STATUS);
        sendSerialPort(hexData);
    }

    public void send_CONFIG_PAPER_MONEY_LIMIT(int limitType) {
        String data = com_addr + com_CONFIG_PAPER_MONEY_LIMIT + "00" + String.format("%02X", Integer.valueOf(limitType));
        byte[] crc = calculateCRC(DataUtil.hexStringToBytes(data));
        String data2 = data + DataUtil.bytesToHexString(crc);
        setCom_send_type(com_CONFIG_PAPER_MONEY_LIMIT);
        sendSerialPort(data2);
    }

    public void send_QUERY_PAPER_MONEY_CHANGE() {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 3, 0, 19, 0, 2};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_QUERY_PAPER_MONEY_CHANGE);
        sendSerialPort(hexData);
    }

    public void send_CONFIG_COIN_LIMIT(int limitParam) {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, -13, 0, (byte) limitParam};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_CONFIG_COIN_LIMIT);
        sendSerialPort(hexData);
    }

    public void send_QUERY_COIN_CHANGE() {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 3, 0, 17, 0, 2};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_QUERY_COIN_CHANGE);
        sendSerialPort(hexData);
    }

    public void send_QUERY_COIN_DENOMINATION_COUNT() {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 3, 0, Framer.ENTER_FRAME_PREFIX, 0, 8};
        byte[] crc = calculateCRC(data);
        byte[] fullData = new byte[data.length + crc.length];
        System.arraycopy(data, 0, fullData, 0, data.length);
        System.arraycopy(crc, 0, fullData, data.length, crc.length);
        String hexData = DataUtil.bytesToHexString(fullData);
        setCom_send_type(com_QUERY_COIN_DENOMINATION_COUNT);
        sendSerialPort(hexData);
    }

    public void send_SET_REDEEMER_BASE(int base) {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, -3, (byte) (base >> 8), (byte) (base & 255)};
        byte[] crc = calculateCRC(data);
        byte[] fullData = Arrays.copyOf(data, data.length + 2);
        System.arraycopy(crc, 0, fullData, data.length, 2);
        setCom_send_type(com_SET_REDEEMER_BASE);
        sendSerialPort(DataUtil.bytesToHexString(fullData));
    }

    public void send_SET_PULSE_BASE(int base) {
        byte[] data = {(byte) Integer.parseInt(com_addr, 16), 6, 0, -2, (byte) (base >> 8), (byte) (base & 255)};
        byte[] crc = calculateCRC(data);
        byte[] fullData = Arrays.copyOf(data, data.length + 2);
        System.arraycopy(crc, 0, fullData, data.length, 2);
        setCom_send_type(com_SET_PULSE_BASE);
        sendSerialPort(DataUtil.bytesToHexString(fullData));
    }

    public void m801_result(int result) {
        this.deliver_status = result;
        if (result == 1) {
            send_SHIPMENT_STATUS(true);
        } else {
            send_SHIPMENT_STATUS(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public byte[] calculateCRC(byte[] data) {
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

    public void send_CoinRestriction(Boolean isCoinRestriction) {
        byte restrictionValue = isCoinRestriction.booleanValue();
        byte[] command = {1, 6, 0, -6, 0, restrictionValue};
        byte[] crc = CRCUtil.computeCRC(command);
        String commandHex = DataUtil.bytesToHexString(appendByte(appendByte(command, crc[0]), crc[1]));
        Log.i(this.TAG, "-------------------串口发送值为 : " + commandHex);
        sendSerialPort(commandHex);
    }

    private byte[] appendByte(byte[] array, byte value) {
        byte[] newArray = new byte[array.length + 1];
        System.arraycopy(array, 0, newArray, 0, array.length);
        newArray[array.length] = value;
        return newArray;
    }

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
