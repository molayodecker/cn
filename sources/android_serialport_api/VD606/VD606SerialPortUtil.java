package android_serialport_api.VD606;

import android.util.Log;
import android_serialport_api.SerialPort;
import android_serialport_api.m801x.ComModel;
import android_serialport_api.vendele_util.VendeleComUtil;
import android_serialport_api.vendele_util.VendeleCommandUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.CallBack.CommandCallBack;
import en.openvem.standardv2.module.CallBack.MotorTestCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes2.dex */
public class VD606SerialPortUtil {
    public static final byte CMD_CLEAR_RESULT = 3;
    public static final byte CMD_DELIVERY = 2;
    public static final byte CMD_READ_LOCK_STATUS = 6;
    public static final byte CMD_READ_STATUS = 1;
    public static final byte CMD_READ_VERSION = 5;
    public static final byte CMD_REBOOT = 4;
    public static final byte CMD_SCAN_ALL_LOCK_STATUS = 7;
    private static final byte END_MARKER = -18;
    private static final byte MACHINE_TYPE = 83;
    public static final byte RESP_CLEAR_RESULT = -93;
    public static final byte RESP_DELIVERY = -94;
    public static final byte RESP_READ_LOCK_STATUS = -90;
    public static final byte RESP_READ_STATUS = -95;
    public static final byte RESP_READ_VERSION = -91;
    public static final byte RESP_REBOOT = -92;
    public static final byte RESP_SCAN_ALL_LOCK_STATUS = -89;
    public static VD606SerialPortUtil instance;
    private BufferedReader br;
    public double pay_cion;
    ScheduledFuture<?> retryFuture;
    private static final String pathname = SystemData.core_com;
    public static String SendDatd = "";
    public static String com_addr = VendeleComUtil.CMD_POLL;
    public static byte MACHINE_ADDR = 0;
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
    public boolean isSendPos = false;
    public List<ComModel> cmdData = new ArrayList();
    private ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
    private AtomicInteger currentTaskId = new AtomicInteger(0);
    public int retryCount = 0;
    private final int MAX_RETRIES = 6;
    private final int RETRY_DELAY_MS = 3000;
    public boolean statusResponseReceived = false;

    static /* synthetic */ String access$384(VD606SerialPortUtil x0, Object x1) {
        String str = x0.RecData + x1;
        x0.RecData = str;
        return str;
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

    public static VD606SerialPortUtil getInstance() {
        if (instance == null) {
            instance = new VD606SerialPortUtil();
        }
        return instance;
    }

    private VD606SerialPortUtil() {
        Log.e(this.TAG, "VendelecSerialPortUtil");
    }

    public void openSrialPort() {
        Log.i(this.TAG, "打开串口");
        try {
            String str = pathname;
            if (!fileIsExists(str) || this.flag || str.equals("NONE")) {
                return;
            }
            SerialPort serialPort = new SerialPort(new File(str), ConfigUtil.baudrate_38400, 0);
            this.serialPort = serialPort;
            this.inputStream = serialPort.getInputStream();
            this.outputStream = this.serialPort.getOutputStream();
            this.flag = true;
            receiveSerialPort();
            sendReadVersionCommand();
            Log.i(this.TAG, "串口打开成功");
            LogToFile.d(LogToFile.LOG_COM, "串口打开成功:", "M810");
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
        throw new UnsupportedOperationException("Method not decompiled: android_serialport_api.VD606.VD606SerialPortUtil.removeCmd(java.lang.String):void");
    }

    public synchronized void sendSerialPort() {
        try {
            if (this.flag && fileIsExists(pathname)) {
                List<ComModel> list = this.cmdData;
                if (list != null && list.size() > 0) {
                    String data = this.cmdData.get(0).getCmd();
                    boolean isDelete = this.cmdData.get(0).isDelete();
                    byte[] sendData = DataUtil.hexStringToBytes(data);
                    if (sendData != null) {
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

    private void receiveSerialPort() {
        if (this.receiveThread != null) {
            return;
        }
        Thread thread = new Thread() { // from class: android_serialport_api.VD606.VD606SerialPortUtil.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws InterruptedException, IOException {
                int size;
                byte[] readData = new byte[1024];
                while (VD606SerialPortUtil.this.flag) {
                    try {
                        Thread.sleep(VD606SerialPortUtil.this.sendTime);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (VD606SerialPortUtil.this.inputStream != null) {
                        int count = VD606SerialPortUtil.this.inputStream.available();
                        if (count != 0 && (size = VD606SerialPortUtil.this.inputStream.read(readData)) > 0) {
                            VD606SerialPortUtil.access$384(VD606SerialPortUtil.this, DataUtil.bytesToHexString(readData, size));
                            DataUtil.Log(VD606SerialPortUtil.this.TAG, false, "VD606 串口接收:" + VD606SerialPortUtil.this.RecData + ",com_addr:" + VD606SerialPortUtil.com_addr, true);
                            VD606SerialPortUtil vD606SerialPortUtil = VD606SerialPortUtil.this;
                            vD606SerialPortUtil.handleReceivedData(DataUtil.hexStringToBytes(vD606SerialPortUtil.RecData));
                        }
                        VD606SerialPortUtil.this.sendSerialPort();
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

    private void parseStatusResponse(byte[] response) throws NumberFormatException {
        String deliveryMessage;
        if (response.length < 10 || response[2] != -95) {
            return;
        }
        this.statusResponseReceived = true;
        this.retryCount = 0;
        ScheduledFuture<?> scheduledFuture = this.retryFuture;
        if (scheduledFuture != null && !scheduledFuture.isDone()) {
            this.retryFuture.cancel(false);
        }
        byte b = response[3];
        int errorCode = response[4];
        int deliveryResult = response[5];
        int temperature = response[6];
        int maxCurrent = response[7];
        int avgCurrent = response[8];
        int runTime = response[9];
        String errorMessage = "";
        int motorResult = errorCode & 3;
        int dropDetection = (errorCode >> 2) & 1;
        switch (motorResult) {
            case 0:
                errorMessage = "";
                break;
            case 1:
                errorMessage = "电机未接入或霍尔板有问题；";
                break;
            case 2:
                errorMessage = "运行超时；";
                break;
            case 3:
                errorMessage = "电机编号错误；";
                break;
        }
        switch (dropDetection) {
            case 0:
                errorMessage = errorMessage + "";
                break;
            case 1:
                errorMessage = errorMessage + "掉货光幕感应失败；";
                break;
        }
        if (errorMessage.isEmpty()) {
            errorMessage = "无错误";
        }
        switch (deliveryResult) {
            case 0:
                deliveryMessage = "空闲等待";
                getInstance().retryCount = 0;
                getInstance().statusResponseReceived = false;
                sendReadStatusCommand();
                break;
            case 1:
                deliveryMessage = "正在出货";
                getInstance().retryCount = 0;
                getInstance().statusResponseReceived = false;
                sendReadStatusCommand();
                break;
            case 2:
                deliveryMessage = "出货成功";
                MotorTestCallBack.doMotorStatus(true);
                CommandCallBack.doDelvier(1, Integer.parseInt(VendeleCommandUtil.code), null);
                sendClearResultCommand();
                break;
            case 3:
                deliveryMessage = "出货失败";
                MotorTestCallBack.doMotorStatus(false);
                CommandCallBack.doDelvier(2, Integer.parseInt(VendeleCommandUtil.code), "出货失败，故障码:" + motorResult + ":" + errorMessage);
                sendClearResultCommand();
                break;
            default:
                deliveryMessage = "未知出货结果: " + deliveryResult;
                break;
        }
        Log.d(this.TAG, "读取机器状态结果：");
        Log.d(this.TAG, "错误码: " + errorCode + "，错误信息: " + errorMessage);
        Log.d(this.TAG, "出货结果: " + deliveryResult + "，出货信息: " + deliveryMessage);
        Log.d(this.TAG, "当前温度: " + temperature + "℃");
        Log.d(this.TAG, "最大运行电流: " + maxCurrent);
        Log.d(this.TAG, "平均电流: " + avgCurrent);
        Log.d(this.TAG, "运行时间: " + runTime);
        DataUtil.Log(this.TAG, false, "出货结果: " + deliveryResult + "，出货信息: " + deliveryMessage, true);
        DataUtil.Log(this.TAG, false, "错误码: " + errorCode + "，错误信息: " + errorMessage, true);
        StringBuilder sb = new StringBuilder();
        sb.append(temperature);
        sb.append("");
        PostUtil.updateTemperature(sb.toString(), ConfigUtil.WX_FACE_YONG_UNKNOW);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleReceivedData(byte[] data) throws NumberFormatException {
        if (data.length < 5 || data[data.length - 1] != -18) {
            return;
        }
        switch (data[2]) {
            case -95:
                parseStatusResponse(data);
                break;
            case -94:
                parseDeliveryResponse(data);
                break;
            case -93:
                parseClearResultResponse(data);
                break;
            case -91:
                parseVersionResponse(data);
                break;
            case -90:
                parseLockStatusResponse(data);
                break;
            case -89:
                parseAllLockStatusResponse(data);
                break;
        }
    }

    private String buildBasePacket(byte command, byte[] data) {
        ByteBuffer buffer = ByteBuffer.allocate(data.length + 4 + 2);
        buffer.put(MACHINE_TYPE);
        buffer.put(MACHINE_ADDR);
        buffer.put(command);
        buffer.put((byte) data.length);
        byte checksum = calculateChecksum(command, data);
        buffer.put(data);
        buffer.put(checksum);
        buffer.put(END_MARKER);
        return DataUtil.bytesToHexString(buffer.array());
    }

    private byte calculateChecksum(byte command, byte[] data) {
        byte checksum = (byte) (MACHINE_ADDR ^ MACHINE_TYPE);
        byte checksum2 = (byte) (((byte) data.length) ^ ((byte) (checksum ^ command)));
        for (byte b : data) {
            checksum2 = (byte) (checksum2 ^ b);
        }
        return checksum2;
    }

    public void sendDeliveryCommand(int shelf, int channel, int param, int maxTime) {
        byte[] data = {(byte) shelf, (byte) channel, (byte) param, (byte) maxTime};
        String packet = buildBasePacket((byte) 2, data);
        sendSerialPort(packet);
        LogToFile.d(LogToFile.LOG_COM, "sendDeliveryCommand packet: " + packet, this.TAG);
    }

    public void sendReadStatusCommand() {
        ScheduledFuture<?> scheduledFuture = this.retryFuture;
        if (scheduledFuture != null && !scheduledFuture.isDone()) {
            this.retryFuture.cancel(false);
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
        byte[] data = new byte[0];
        String packet = buildBasePacket((byte) 1, data);
        sendSerialPort(packet);
        this.retryCount++;
        this.retryFuture = this.scheduledExecutorService.schedule(new Runnable() { // from class: android_serialport_api.VD606.VD606SerialPortUtil.2
            @Override // java.lang.Runnable
            public void run() {
                if (myTaskId != VD606SerialPortUtil.this.currentTaskId.get()) {
                    DataUtil.Log(VD606SerialPortUtil.this.TAG, false, "sendReadStatusCommand 重发判断 任务ID不匹配，跳过", true);
                    return;
                }
                if (!VD606SerialPortUtil.this.statusResponseReceived && VD606SerialPortUtil.this.retryCount < 6) {
                    Log.e(VD606SerialPortUtil.this.TAG, "没收到读取机器状态回复 重发");
                    LogToFile.d(LogToFile.LOG_COM, "没收到读取机器状态回复 重发", VD606SerialPortUtil.this.TAG);
                    VD606SerialPortUtil.this.sendReadStatusCommand();
                } else if (VD606SerialPortUtil.this.retryCount >= 6) {
                    Log.e(VD606SerialPortUtil.this.TAG, "超过最大重试次数，取消发送读取状态指令");
                    LogToFile.d(LogToFile.LOG_COM, "超过最大重试次数，取消发送读取状态指令", VD606SerialPortUtil.this.TAG);
                }
            }
        }, 3000L, TimeUnit.MILLISECONDS);
    }

    public void sendClearResultCommand() {
        byte[] data = new byte[0];
        String packet = buildBasePacket((byte) 3, data);
        sendSerialPort(packet);
    }

    public void sendRebootCommand() {
        byte[] data = new byte[0];
        String packet = buildBasePacket((byte) 4, data);
        sendSerialPort(packet);
    }

    public void sendReadVersionCommand() {
        byte[] data = new byte[0];
        String packet = buildBasePacket((byte) 5, data);
        sendSerialPort(packet);
    }

    public void sendReadLockStatusCommand() {
        byte[] data = new byte[0];
        String packet = buildBasePacket((byte) 6, data);
        sendSerialPort(packet);
    }

    public void sendScanAllLockStatusCommand() {
        byte[] data = new byte[0];
        String packet = buildBasePacket((byte) 7, data);
        sendSerialPort(packet);
    }

    private void parseVersionResponse(byte[] response) {
        if (response.length < 5 || response[2] != -91) {
            return;
        }
        int length = response[3];
        StringBuilder version = new StringBuilder();
        for (int i = 0; i < length; i++) {
            version.append((char) response[i + 4]);
        }
        DataUtil.Log(this.TAG, false, "机器版本号: " + version.toString(), true);
        sendClearResultCommand();
    }

    private void parseLockStatusResponse(byte[] response) {
        if (response.length < 5 || response[2] != -90) {
            return;
        }
        int status = response[3];
        String str = this.TAG;
        StringBuilder sb = new StringBuilder();
        sb.append("格子锁状态: ");
        sb.append(status == 0 ? "断开" : "闭合");
        DataUtil.Log(str, false, sb.toString(), true);
    }

    private void parseAllLockStatusResponse(byte[] response) {
        if (response.length < 105 || response[2] != -89) {
            return;
        }
        int length = response[3];
        for (int i = 0; i < length; i++) {
            int status = response[i + 4];
            String str = this.TAG;
            StringBuilder sb = new StringBuilder();
            sb.append("格子锁 ");
            sb.append(i);
            sb.append(" 状态: ");
            sb.append(status == 0 ? "断开" : "闭合");
            DataUtil.Log(str, false, sb.toString(), true);
        }
    }

    private void parseDeliveryResponse(byte[] response) {
        String resultMessage;
        if (response.length < 5 || response[2] != -94) {
            return;
        }
        int resultCode = response[3];
        switch (resultCode) {
            case 0:
                resultMessage = "出货正常";
                sendReadStatusCommand();
                break;
            case 1:
                resultMessage = "电机编号错误";
                break;
            case 2:
                resultMessage = "当前有另外电机正在运行";
                break;
            case 3:
                resultMessage = "运行结果未清除";
                break;
            default:
                resultMessage = "未知结果码: " + resultCode;
                break;
        }
        DataUtil.Log(this.TAG, false, "出货命令返回结果: " + resultMessage, true);
    }

    private void parseClearResultResponse(byte[] response) {
        if (response.length < 5 || response[2] != -93) {
            return;
        }
        int packetLength = response[3];
        int checksum = response[(packetLength + 4) - 1];
        DataUtil.Log(this.TAG, false, "清除运行结果返回，数据包长度: " + packetLength + ", 校验码: " + checksum, true);
    }
}
