package en.openvem.standardv2.utils;

import android.util.Log;
import android_serialport_api.ZlxjSerialPortUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;

/* loaded from: classes3.dex */
public class CommandSendUtil {
    public static final int CODE_DELIVER = 2;
    public static final int CODE_TEST = 1;
    private static String TAG = "CommandSendUtil";

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0071  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void openSerial() {
        /*
            java.lang.String r0 = en.openvem.standardv2.module.mysqlite.goodsdata.SystemData.drive_code
            int r1 = r0.hashCode()
            switch(r1) {
                case -2110226207: goto L67;
                case -1633238246: goto L5d;
                case 64002: goto L53;
                case 2398267: goto L49;
                case 72828110: goto L3e;
                case 79623916: goto L34;
                case 81502030: goto L29;
                case 149071875: goto L1f;
                case 499338471: goto L15;
                case 1271725862: goto Lb;
                default: goto L9;
            }
        L9:
            goto L71
        Lb:
            java.lang.String r1 = "CV138191"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 4
            goto L72
        L15:
            java.lang.String r1 = "XM2018004A"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 1
            goto L72
        L1f:
            java.lang.String r1 = "TB_ADH815_SDK"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 6
            goto L72
        L29:
            java.lang.String r1 = "VD606"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 8
            goto L72
        L34:
            java.lang.String r1 = "TBSDK"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 5
            goto L72
        L3e:
            java.lang.String r1 = "M810x"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 9
            goto L72
        L49:
            java.lang.String r1 = "Milk"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 0
            goto L72
        L53:
            java.lang.String r1 = "A01"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 3
            goto L72
        L5d:
            java.lang.String r1 = "ZY_SDK"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 7
            goto L72
        L67:
            java.lang.String r1 = "XcAutomatV1"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 2
            goto L72
        L71:
            r0 = -1
        L72:
            switch(r0) {
                case 0: goto Le1;
                case 1: goto Ld2;
                case 2: goto Lc3;
                case 3: goto Lb4;
                case 4: goto La5;
                case 5: goto L9d;
                case 6: goto L95;
                case 7: goto L8d;
                case 8: goto L77;
                case 9: goto L77;
                default: goto L75;
            }
        L75:
            goto Lf0
        L77:
            android_serialport_api.VD606.VD606SerialPortUtil r0 = android_serialport_api.VD606.VD606SerialPortUtil.getInstance()
            r0.openSrialPort()
            android_serialport_api.ICCardSerialPortUtil r0 = android_serialport_api.ICCardSerialPortUtil.getInstance()
            r0.openSerialPort()
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            r0.openSrialPort()
            goto Lf0
        L8d:
            android_serialport_api.ZYSerialPortUtil r0 = android_serialport_api.ZYSerialPortUtil.getInstance()
            r0.openSrialPort()
            goto Lf0
        L95:
            en.openvem.standardv2.module.main.MyApplication r0 = en.openvem.standardv2.module.main.MyApplication.getInstance()
            r0.initADH815Port()
            goto Lf0
        L9d:
            android_serialport_api.TbUtil r0 = android_serialport_api.TbUtil.getInstance()
            r0.initTb()
            goto Lf0
        La5:
            android_serialport_api.VendelecSerialPortUtil r0 = android_serialport_api.VendelecSerialPortUtil.getInstance()
            r0.openSrialPort()
            android_serialport_api.ICCardSerialPortUtil r0 = android_serialport_api.ICCardSerialPortUtil.getInstance()
            r0.openSerialPort()
            goto Lf0
        Lb4:
            android_serialport_api.SerialPortUtil r0 = android_serialport_api.SerialPortUtil.getInstance()
            r0.openSrialPort()
            android_serialport_api.ICCardSerialPortUtil r0 = android_serialport_api.ICCardSerialPortUtil.getInstance()
            r0.openSerialPort()
            goto Lf0
        Lc3:
            android_serialport_api.XcAutomatV1SerialPortUtil r0 = android_serialport_api.XcAutomatV1SerialPortUtil.getInstance()
            r0.openSrialPort()
            android_serialport_api.ICCardSerialPortUtil r0 = android_serialport_api.ICCardSerialPortUtil.getInstance()
            r0.openSerialPort()
            goto Lf0
        Ld2:
            android_serialport_api.XiaoMingSerialPortUtil r0 = android_serialport_api.XiaoMingSerialPortUtil.getInstance()
            r0.openSrialPort()
            android_serialport_api.ICCardSerialPortUtil r0 = android_serialport_api.ICCardSerialPortUtil.getInstance()
            r0.openSerialPort()
            goto Lf0
        Le1:
            android_serialport_api.ZlxjSerialPortUtil r0 = android_serialport_api.ZlxjSerialPortUtil.getInstance()
            r0.openSrialPort()
            android_serialport_api.ICCardSerialPortUtil r0 = android_serialport_api.ICCardSerialPortUtil.getInstance()
            r0.openSerialPort()
        Lf0:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.utils.CommandSendUtil.openSerial():void");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:26:0x0050  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void closeSerial() throws java.io.IOException {
        /*
            java.lang.String r0 = en.openvem.standardv2.module.mysqlite.goodsdata.SystemData.drive_code
            int r1 = r0.hashCode()
            switch(r1) {
                case -2110226207: goto L46;
                case -1633238246: goto L3c;
                case 64002: goto L32;
                case 2398267: goto L28;
                case 149071875: goto L1e;
                case 499338471: goto L14;
                case 1271725862: goto La;
                default: goto L9;
            }
        L9:
            goto L50
        La:
            java.lang.String r1 = "CV138191"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 4
            goto L51
        L14:
            java.lang.String r1 = "XM2018004A"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 1
            goto L51
        L1e:
            java.lang.String r1 = "TB_ADH815_SDK"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 5
            goto L51
        L28:
            java.lang.String r1 = "Milk"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 0
            goto L51
        L32:
            java.lang.String r1 = "A01"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 3
            goto L51
        L3c:
            java.lang.String r1 = "ZY_SDK"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 6
            goto L51
        L46:
            java.lang.String r1 = "XcAutomatV1"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9
            r0 = 2
            goto L51
        L50:
            r0 = -1
        L51:
            switch(r0) {
                case 0: goto L81;
                case 1: goto L79;
                case 2: goto L71;
                case 3: goto L69;
                case 4: goto L61;
                case 5: goto L5d;
                case 6: goto L55;
                default: goto L54;
            }
        L54:
            goto L89
        L55:
            android_serialport_api.ZYSerialPortUtil r0 = android_serialport_api.ZYSerialPortUtil.getInstance()
            r0.closeSerialPort()
            goto L89
        L5d:
            com.epton.sdk.port.PortController.closeSerialPort()
            goto L89
        L61:
            android_serialport_api.VendelecSerialPortUtil r0 = android_serialport_api.VendelecSerialPortUtil.getInstance()
            r0.closeSerialPort()
            goto L89
        L69:
            android_serialport_api.SerialPortUtil r0 = android_serialport_api.SerialPortUtil.getInstance()
            r0.closeSerialPort()
            goto L89
        L71:
            android_serialport_api.XcAutomatV1SerialPortUtil r0 = android_serialport_api.XcAutomatV1SerialPortUtil.getInstance()
            r0.closeSerialPort()
            goto L89
        L79:
            android_serialport_api.XiaoMingSerialPortUtil r0 = android_serialport_api.XiaoMingSerialPortUtil.getInstance()
            r0.closeSerialPort()
            goto L89
        L81:
            android_serialport_api.ZlxjSerialPortUtil r0 = android_serialport_api.ZlxjSerialPortUtil.getInstance()
            r0.closeSerialPort()
        L89:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.utils.CommandSendUtil.closeSerial():void");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Removed duplicated region for block: B:5:0x002f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void sendDeliver(android.content.Context r19, int r20, java.lang.String r21) {
        /*
            Method dump skipped, instructions count: 1004
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.utils.CommandSendUtil.sendDeliver(android.content.Context, int, java.lang.String):void");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:11:0x0025  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void selectDeliver(java.lang.String r3) {
        /*
            java.lang.String r0 = en.openvem.standardv2.utils.CommandSendUtil.TAG
            java.lang.String r1 = "selectDeliver"
            android.util.Log.e(r0, r1)
            java.lang.String r0 = en.openvem.standardv2.module.mysqlite.goodsdata.SystemData.drive_code
            int r1 = r0.hashCode()
            switch(r1) {
                case 2398267: goto L1b;
                case 1271725862: goto L11;
                default: goto L10;
            }
        L10:
            goto L25
        L11:
            java.lang.String r1 = "CV138191"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L10
            r0 = 1
            goto L26
        L1b:
            java.lang.String r1 = "Milk"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L10
            r0 = 0
            goto L26
        L25:
            r0 = -1
        L26:
            switch(r0) {
                case 0: goto L32;
                case 1: goto L2a;
                default: goto L29;
            }
        L29:
            goto L40
        L2a:
            java.lang.String r0 = "02"
            java.lang.String r1 = ""
            android_serialport_api.vendele_util.VendeleCommandUtil.setCmdAndData(r0, r1)
            goto L40
        L32:
            r0 = 3
            java.lang.String r1 = en.openvem.standardv2.utils.DataUtil.intTo4ByteHex(r3)
            java.lang.String r2 = "01"
            java.lang.String r0 = en.openvem.standardv2.utils.DataUtil.command(r2, r0, r1)
            android_serialport_api.ZlxjSerialPortUtil.SendData = r0
        L40:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.utils.CommandSendUtil.selectDeliver(java.lang.String):void");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:14:0x002f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void sendTem() {
        /*
            java.lang.String r0 = en.openvem.standardv2.utils.CommandSendUtil.TAG
            java.lang.String r1 = "sendTem"
            android.util.Log.e(r0, r1)
            java.lang.String r0 = en.openvem.standardv2.module.mysqlite.goodsdata.SystemData.drive_code
            int r1 = r0.hashCode()
            switch(r1) {
                case 64002: goto L25;
                case 2398267: goto L1b;
                case 1271725862: goto L11;
                default: goto L10;
            }
        L10:
            goto L2f
        L11:
            java.lang.String r1 = "CV138191"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L10
            r0 = 2
            goto L30
        L1b:
            java.lang.String r1 = "Milk"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L10
            r0 = 0
            goto L30
        L25:
            java.lang.String r1 = "A01"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L10
            r0 = 1
            goto L30
        L2f:
            r0 = -1
        L30:
            switch(r0) {
                case 0: goto L51;
                case 1: goto L47;
                case 2: goto L34;
                default: goto L33;
            }
        L33:
            goto L52
        L34:
            java.lang.String r0 = "07"
            java.lang.String r1 = ""
            android_serialport_api.vendele_util.VendeleCommandUtil.setCmdAndData(r0, r1)
            android_serialport_api.VendelecSerialPortUtil r0 = android_serialport_api.VendelecSerialPortUtil.getInstance()
            java.lang.String r1 = android_serialport_api.vendele_util.VendeleCommandUtil.command()
            r0.sendSerialPort(r1)
            goto L52
        L47:
            android_serialport_api.SerialPortUtil r0 = android_serialport_api.SerialPortUtil.getInstance()
            java.lang.String r1 = android_serialport_api.SerialPortUtil.SendData
            r0.sendSerialPort(r1)
            goto L52
        L51:
        L52:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.utils.CommandSendUtil.sendTem():void");
    }

    public static void clearFloor() {
        char c;
        String str = SystemData.drive_code;
        switch (str.hashCode()) {
            case 2398267:
                if (str.equals(ModelUtil.Milk)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                ZlxjSerialPortUtil.SendData = DataUtil.command("70", 3, "3201");
                Log.e(TAG, "clear_floor");
                break;
        }
    }

    public static void setStock(String shopcode, String stock) throws NumberFormatException {
        char c;
        String str = SystemData.drive_code;
        switch (str.hashCode()) {
            case 2398267:
                if (str.equals(ModelUtil.Milk)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                String code = DataUtil.intTo4ByteHex(shopcode);
                String remain_stock = DataUtil.intTo2ByteHex(Integer.parseInt(stock));
                ZlxjSerialPortUtil.SendData = DataUtil.command("13", 4, code + remain_stock);
                Log.i(TAG, "setStock");
                break;
        }
    }
}
