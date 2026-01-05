package com.epton.sdk.port;

import android.util.Log;
import android_serialport_api.vendele_util.VendeleComUtil;
import com.epton.sdk.a.b;
import com.epton.sdk.a.c;
import com.epton.sdk.callback.ResultCallBack;
import en.openvem.standardv2.config.CommandUtil;
import en.openvem.standardv2.config.ConfigUtil;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class ADH815Port {
    static boolean A = false;
    static boolean B = false;
    static boolean C = false;
    static boolean D = false;
    static boolean H = false;
    static boolean I = false;
    static boolean J = false;
    static boolean K = false;
    static boolean L = false;
    static boolean M = false;
    static boolean N = false;
    static boolean O = false;
    static boolean P = false;
    static boolean Q = false;
    static boolean R = false;
    static boolean S = false;
    static boolean T = false;
    static boolean U = false;
    static String V = null;
    static String W = null;
    static String X = null;
    static String Y = null;
    static String Z = null;
    static ResultCallBack a = null;
    static String aa = null;
    static String ab = null;
    static String ac = null;
    static String ad = null;
    static String ae = null;
    private static final String af = "ADH815Port";
    private static Timer ah;
    private static Timer ai;
    private static Timer aj;
    static ResultCallBack b;
    static ResultCallBack c;
    public static String curRunMode;
    public static String curRunMode2;
    public static String curRunMode3;
    public static byte curTemp;
    public static byte curTemp2;
    public static byte curTemp3;
    static int d;
    static int e;
    static int f;
    static int g;
    static int h;
    static int i;
    static int j;
    static int k;
    static int l;
    static boolean m;
    static boolean n;
    static boolean o;
    static boolean p;
    static boolean q;
    static boolean r;
    static boolean s;
    static boolean t;
    static boolean u;
    static boolean v;
    static boolean w;
    static boolean x;
    static boolean y;
    static boolean z;
    private static int ag = 100;
    public static int ADH815State = -1;
    public static int ADH815State2 = -1;
    public static int ADH815State3 = -1;
    static boolean E = true;
    static boolean F = true;
    static boolean G = true;

    static void a() {
        String str = ae + VendeleComUtil.CMD_SLOT_DRIVER_TRANSFOR;
        PortController.a(str + PortController.a(b.b(str)), "查询");
    }

    static void a(int i2, int i3) throws Throwable {
        String str = ae + CommandUtil.RECDATA_04 + String.format(Locale.CHINA, "%02d", Integer.valueOf(i3)) + b.a(b.a(i2));
        String strA = PortController.a(b.b(str));
        PortController.a(str + strA, "set temp value");
        if (PortController.b) {
            c.a("set temp value:" + str + strA);
        }
    }

    static void a(int i2, ResultCallBack resultCallBack) {
        ResultCallBack resultCallBack2;
        ResultCallBack resultCallBack3;
        int i3;
        ResultCallBack resultCallBack4;
        if (i2 >= 0 && i2 < (i3 = ag)) {
            m = true;
            j = i2;
            String hexString = Integer.toHexString(i2 % i3);
            if (hexString.length() < 2) {
                hexString = ConfigUtil.WX_FACE_YONG_UNKNOW + hexString;
            }
            ab = hexString;
            a = resultCallBack;
            H = true;
            if (PortController.a == null && (resultCallBack4 = a) != null) {
                resultCallBack4.onFailure(j, VendeleComUtil.CMD_POLL, "os为空");
                m = false;
                H = false;
                Timer timer = ah;
                if (timer != null) {
                    timer.cancel();
                    ah.purge();
                    ah = null;
                }
            }
            Timer timer2 = ah;
            if (timer2 != null) {
                timer2.cancel();
                ah.purge();
                ah = null;
            }
            Timer timer3 = new Timer();
            ah = timer3;
            timer3.schedule(new TimerTask() { // from class: com.epton.sdk.port.ADH815Port.1
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    if (!ADH815Port.H || ADH815Port.a == null) {
                        return;
                    }
                    ADH815Port.a.onFailure(ADH815Port.j, "02", "超时");
                    ADH815Port.m = false;
                    ADH815Port.ADH815State = 0;
                }
            }, 15000L);
            p = true;
            return;
        }
        int i4 = ag;
        if (i2 >= i4 && i2 < i4 * 2) {
            n = true;
            k = i2;
            String hexString2 = Integer.toHexString(i2 % i4);
            if (hexString2.length() < 2) {
                hexString2 = ConfigUtil.WX_FACE_YONG_UNKNOW + hexString2;
            }
            ac = hexString2;
            b = resultCallBack;
            I = true;
            if (PortController.a == null && (resultCallBack3 = b) != null) {
                resultCallBack3.onFailure(k, VendeleComUtil.CMD_POLL, "os为空");
                n = false;
                I = false;
                Timer timer4 = ai;
                if (timer4 != null) {
                    timer4.cancel();
                    ai.purge();
                    ai = null;
                }
            }
            Timer timer5 = ai;
            if (timer5 != null) {
                timer5.cancel();
                ai.purge();
                ai = null;
            }
            Timer timer6 = new Timer();
            ai = timer6;
            timer6.schedule(new TimerTask() { // from class: com.epton.sdk.port.ADH815Port.2
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    if (!ADH815Port.I || ADH815Port.b == null) {
                        return;
                    }
                    ADH815Port.b.onFailure(ADH815Port.k, "02", "超时");
                    ADH815Port.n = false;
                    ADH815Port.ADH815State2 = 0;
                }
            }, 15000L);
            q = true;
            return;
        }
        if (i2 >= i4 * 2) {
            o = true;
            l = i2;
            String hexString3 = Integer.toHexString(i2 % i4);
            if (hexString3.length() < 2) {
                hexString3 = ConfigUtil.WX_FACE_YONG_UNKNOW + hexString3;
            }
            ad = hexString3;
            c = resultCallBack;
            J = true;
            if (PortController.a == null && (resultCallBack2 = c) != null) {
                resultCallBack2.onFailure(l, VendeleComUtil.CMD_POLL, "os为空");
                o = false;
                J = false;
                Timer timer7 = aj;
                if (timer7 != null) {
                    timer7.cancel();
                    aj.purge();
                    aj = null;
                }
            }
            Timer timer8 = aj;
            if (timer8 != null) {
                timer8.cancel();
                aj.purge();
                aj = null;
            }
            Timer timer9 = new Timer();
            aj = timer9;
            timer9.schedule(new TimerTask() { // from class: com.epton.sdk.port.ADH815Port.3
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    if (!ADH815Port.J || ADH815Port.c == null) {
                        return;
                    }
                    ADH815Port.c.onFailure(ADH815Port.l, "02", "超时");
                    ADH815Port.o = false;
                    ADH815Port.ADH815State3 = 0;
                }
            }, 15000L);
            r = true;
        }
    }

    static void a(String str) throws Throwable {
        String str2 = ae + "05" + str;
        String str3 = str2 + PortController.a(b.b(str2));
        PortController.a(str3, "出货");
        Log.d(af, "出货:" + str3);
        if (PortController.b) {
            c.a("execute:" + str3);
        }
    }

    static void a(String str, String str2) throws Throwable {
        String str3 = ae + "21" + str + "00";
        String str4 = str3 + PortController.a(b.b(str3));
        PortController.a(str4, str2);
        if (PortController.b) {
            c.a(str2 + str4);
        }
    }

    static void b() throws Throwable {
        String str = ae + "06";
        String str2 = str + PortController.a(b.b(str));
        PortController.a(str2, "重置");
        Log.d(af, "重置:" + str2);
        if (PortController.b) {
            c.a("ack:" + str2);
        }
    }

    static void c() {
        String str = ae + "20";
        PortController.a(str + PortController.a(b.b(str)), "读取驱动板运行模式");
    }
}
