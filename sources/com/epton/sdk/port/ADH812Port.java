package com.epton.sdk.port;

import com.epton.sdk.a.b;
import en.openvem.standardv2.config.ConfigUtil;
import java.util.Timer;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttWireMessage;

/* loaded from: classes2.dex */
public class ADH812Port {
    static String A;
    static String B;
    static boolean C;
    static boolean D;
    static short E;
    static int[] G;
    private static Timer H;
    static int a;
    static int b;
    public static byte boardState;
    public static int bottomLimiter;
    static int c;
    public static int checkPickSensor1;
    public static int checkPickSensor2;
    public static String commonError;
    public static short cur812Temp;
    public static int curLayerCount;
    public static byte currentLayer;
    static int d;
    public static String debugBuffer;
    public static int doorCloseLimiter;
    static int e;
    static int f;
    static int g;
    static boolean h;
    public static String haltError;
    static boolean i;
    static boolean j;
    static boolean k;
    static boolean l;
    static boolean m;
    public static int magneticSwitch;
    static boolean n;
    static boolean o;
    public static short platformCoordinate;
    static boolean q;
    static boolean r;
    static boolean s;
    static boolean t;
    public static int topLimiter;
    static boolean u;
    static boolean v;
    static String w;
    static String x;
    static String y;
    static String z;
    static boolean p = true;
    static int[] F = new int[10];

    static void a() {
        byte[] bArr = {10, 1};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "查询ID");
    }

    static void a(int i2) {
        String hexString = Integer.toHexString(i2);
        if (hexString.length() < 2) {
            hexString = ConfigUtil.WX_FACE_YONG_UNKNOW + hexString;
        }
        byte[] bArr = {10, 5, b.b(hexString)[0]};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "升降梯定位");
    }

    static void a(int i2, String str) {
        String hexString = Integer.toHexString(i2);
        if (hexString.length() < 2) {
            hexString = ConfigUtil.WX_FACE_YONG_UNKNOW + hexString;
        }
        byte[] bArr = {10, 17, b.b(hexString)[0], b.b(str)[0]};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "手动调试");
    }

    static void a(String str) {
        byte[] bArr = {10, 8, b.b(str)[0]};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "出货完成");
    }

    static void a(String str, int i2) {
        String hexString = Integer.toHexString(i2);
        if (hexString.length() % 2 != 0) {
            hexString = ConfigUtil.WX_FACE_YONG_UNKNOW + hexString;
        }
        if (hexString.length() < 4) {
            hexString = "00" + hexString;
        }
        byte[] bArr = {10, 4, b.b(str)[0], b.b(hexString)[0], b.b(hexString)[1]};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "温控");
    }

    static void a(int[] iArr) {
        String str = "0A0C";
        for (int i2 = 0; i2 < 10; i2++) {
            str = str + b.a(Integer.toHexString(iArr[i2]));
        }
        PortController.a(str + PortController.a(b.b(str)) + "0D0A", "设置层坐标");
    }

    static synchronized void b() {
        byte[] bArr = {10, 3};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "轮询");
    }

    static void b(String str) {
        byte[] bArr = {10, 16, b.b(str)[0]};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "调试开关");
    }

    static void c() {
        byte[] bArr = {10, 6};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "升降梯归位");
    }

    static void c(String str) {
        byte[] bArr = {10, 20, b.b(str)[0]};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "强制Do");
    }

    static void d() {
        byte[] bArr = {10, 7};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "扫描------------------------------------");
    }

    static void e() {
        byte[] bArr = {10, 9};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "故障清除");
    }

    static void f() {
        byte[] bArr = {10, MqttWireMessage.MESSAGE_TYPE_UNSUBACK};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "读取扫描数据");
    }

    static void g() {
        byte[] bArr = {10, 19};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "读输入点");
    }

    static void h() {
        byte[] bArr = {10, 48};
        PortController.a(b.a(bArr) + PortController.a(bArr) + "0D0A", "开始运行");
    }
}
