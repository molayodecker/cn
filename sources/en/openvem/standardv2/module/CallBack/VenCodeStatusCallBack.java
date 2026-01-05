package en.openvem.standardv2.module.CallBack;

import android.util.Log;
import en.openvem.standardv2.module.interfase.VenCodeStatusInterfase;

/* loaded from: classes3.dex */
public class VenCodeStatusCallBack {
    public static VenCodeStatusInterfase venCodeStatusInterfase = null;

    public static void setCallBack(VenCodeStatusInterfase callBack) {
        venCodeStatusInterfase = callBack;
    }

    public static void code_status(int status) {
        if (venCodeStatusInterfase == null) {
        }
        Log.e("VenCodeStatusCallBack", "code_status");
        switch (status) {
            case 0:
                venCodeStatusInterfase.code_status(status, "");
                break;
            case 1:
                venCodeStatusInterfase.code_status(status, "无效的索引");
                break;
            case 3:
                venCodeStatusInterfase.code_status(status, "电机没有检测到转动");
                break;
            case 4:
                venCodeStatusInterfase.code_status(status, "电机回路中没有电流，可能插头没有插好，也可能是线断了");
                break;
            case 5:
                venCodeStatusInterfase.code_status(status, "电机短路或者电流过大");
                break;
            case 6:
                venCodeStatusInterfase.code_status(status, "电机开始检测到可以转动，但是一直没有收到转动结束的信号");
                break;
            case 50:
                venCodeStatusInterfase.code_status(status, "升降机光眼故障");
                break;
            case 51:
                venCodeStatusInterfase.code_status(status, "升降台有货物");
                break;
        }
    }
}
