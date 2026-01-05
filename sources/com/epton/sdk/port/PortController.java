package com.epton.sdk.port;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import android_serialport_api.vendele_util.VendeleComUtil;
import com.epton.sdk.SerialPort;
import com.epton.sdk.a.c;
import com.epton.sdk.a.d;
import com.epton.sdk.callback.ADH812ResultListener;
import com.epton.sdk.callback.ADH812StateListener;
import com.epton.sdk.callback.DevicesStateListener;
import com.epton.sdk.callback.ResultCallBack;
import en.openvem.standardv2.config.CommandUtil;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import kotlin.UByte;

/* loaded from: classes.dex */
public class PortController {
    static OutputStream a = null;
    static boolean b = false;
    private static final String c = "PortController";
    private static byte[] d;
    private static int e;
    private static int f;
    private static int g;
    private static int h;
    private static int i;
    private static int j;
    private static int k;
    private static SerialPort l;
    private static InputStream m;
    private static boolean n;
    private static boolean o = true;
    private static DevicesStateListener p;
    private static ADH812StateListener q;
    private static ADH812ResultListener r;
    private static boolean s;

    /* loaded from: classes2.dex */
    private static class a extends Thread {
        private a() {
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws IOException {
            while (PortController.o) {
                try {
                    byte[] bArr = new byte[64];
                    if (PortController.m == null) {
                        return;
                    }
                    SystemClock.sleep(30L);
                    int i = PortController.m.read(bArr);
                    if (i > 0) {
                        PortController.b(bArr, i);
                    }
                } catch (IOException | IndexOutOfBoundsException e) {
                    e.printStackTrace();
                    return;
                }
            }
        }
    }

    /* loaded from: classes2.dex */
    private static class b extends Thread {
        private b() {
        }

        /* JADX WARN: Removed duplicated region for block: B:100:0x0179  */
        @Override // java.lang.Thread, java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public void run() throws java.lang.Throwable {
            /*
                Method dump skipped, instructions count: 791
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: com.epton.sdk.port.PortController.b.run():void");
        }
    }

    static String a(byte[] bArr) {
        String hexString = Integer.toHexString(com.epton.sdk.a.a.a(bArr));
        if (hexString.length() % 2 != 0) {
            hexString = ConfigUtil.WX_FACE_YONG_UNKNOW + hexString;
        }
        if (hexString.length() < 4) {
            hexString = "00" + hexString;
        }
        return hexString.substring(2) + hexString.substring(0, 2);
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:0x0014, code lost:
    
        if (com.epton.sdk.port.ADH815Port.T != false) goto L6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:16:0x001c, code lost:
    
        if (com.epton.sdk.port.ADH815Port.U != false) goto L6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:18:0x001f, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:19:?, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:5:0x0005, code lost:
    
        if (com.epton.sdk.port.ADH815Port.S != false) goto L6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:6:0x0007, code lost:
    
        d(r1, r2, r3);
     */
    /* JADX WARN: Code restructure failed: missing block: B:7:0x000b, code lost:
    
        b(r1, r2, r3);
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static void a(com.epton.sdk.callback.ResultCallBack r1, int r2, java.lang.String r3) throws java.lang.Throwable {
        /*
            r0 = 1
            if (r2 != r0) goto Lf
            boolean r0 = com.epton.sdk.port.ADH815Port.S
            if (r0 == 0) goto Lb
        L7:
            d(r1, r2, r3)
            goto L1f
        Lb:
            b(r1, r2, r3)
            goto L1f
        Lf:
            r0 = 2
            if (r2 != r0) goto L17
            boolean r0 = com.epton.sdk.port.ADH815Port.T
            if (r0 == 0) goto Lb
            goto L7
        L17:
            r0 = 3
            if (r2 != r0) goto L1f
            boolean r0 = com.epton.sdk.port.ADH815Port.U
            if (r0 == 0) goto Lb
            goto L7
        L1f:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.epton.sdk.port.PortController.a(com.epton.sdk.callback.ResultCallBack, int, java.lang.String):void");
    }

    private static void a(String str) {
        String strA = com.epton.sdk.a.b.a(d);
        if (n) {
            Log.d(c, "收到" + str + "指令:" + strA);
        }
        d = null;
        e = 0;
    }

    static synchronized void a(String str, String str2) {
        try {
            byte[] bArrB = com.epton.sdk.a.b.b(str);
            if (n) {
                Log.d(c, "发送" + str2 + "数据:" + str);
            }
            a.write(bArrB);
            a.flush();
        } catch (IOException e2) {
            e2.printStackTrace();
        }
    }

    private static void b(ResultCallBack resultCallBack, int i2, String str) throws Throwable {
        if (d[4] != 0) {
            c(resultCallBack, i2, str);
            return;
        }
        if (resultCallBack != null) {
            resultCallBack.onSuccess(i2 == 1 ? ADH815Port.j : i2 == 2 ? ADH815Port.k : ADH815Port.l, 0);
        }
        if (n) {
            Log.d(c, "出货成功");
        }
        if (b) {
            c.a("出货成功" + str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized void b(byte[] bArr, int i2) {
        String str;
        String str2;
        String str3;
        String str4;
        ResultCallBack resultCallBack;
        int i3;
        byte[] bArrA = com.epton.sdk.a.b.a(d, bArr, i2);
        d = bArrA;
        if (bArrA == null) {
            return;
        }
        if (bArrA.length > 1) {
            if (bArrA[0] == 0) {
                int i4 = g;
                if (i4 == 1) {
                    h = 0;
                } else if (i4 == 2) {
                    i = 0;
                } else if (i4 == 3) {
                    j = 0;
                }
            } else if (bArrA[0] == 10) {
                k = 0;
            }
        }
        String strA = com.epton.sdk.a.b.a(bArrA);
        int i5 = e + i2;
        e = i5;
        byte[] bArr2 = d;
        if (bArr2.length == 4 && bArr2[1] == 6) {
            if (b) {
                c.a("重置返回数据" + strA);
            }
            str = "重置返回数据";
        } else {
            if (bArr2.length != 5 || bArr2[1] != 5) {
                if (bArr2.length == 6 && bArr2[1] == 33) {
                    if (b) {
                        c.a("815设置模式返回数据" + strA);
                    }
                    if (n) {
                        Log.d(c, "815设置模式" + strA);
                    }
                    byte[] bArr3 = d;
                    if (bArr3[0] == 1) {
                        if (bArr3[2] == 0 || bArr3[2] == 16 || (bArr3[2] & UByte.MAX_VALUE) == 32 || (bArr3[2] & UByte.MAX_VALUE) == 8 || (bArr3[2] & UByte.MAX_VALUE) == 24 || (bArr3[2] & UByte.MAX_VALUE) == 40) {
                            ADH815Port.S = false;
                        } else if ((bArr3[2] & UByte.MAX_VALUE) == 128 || (bArr3[2] & UByte.MAX_VALUE) == 144 || (bArr3[2] & UByte.MAX_VALUE) == 160 || (bArr3[2] & UByte.MAX_VALUE) == 176 || (bArr3[2] & UByte.MAX_VALUE) == 136 || (bArr3[2] & UByte.MAX_VALUE) == 152 || (bArr3[2] & UByte.MAX_VALUE) == 168 || (bArr3[2] & UByte.MAX_VALUE) == 184) {
                            ADH815Port.S = true;
                        }
                    } else if (bArr3[0] == 2) {
                        if (bArr3[2] == 0 || bArr3[2] == 16 || (bArr3[2] & UByte.MAX_VALUE) == 32 || (bArr3[2] & UByte.MAX_VALUE) == 8 || (bArr3[2] & UByte.MAX_VALUE) == 24 || (bArr3[2] & UByte.MAX_VALUE) == 40) {
                            ADH815Port.T = false;
                        } else if ((bArr3[2] & UByte.MAX_VALUE) == 128 || (bArr3[2] & UByte.MAX_VALUE) == 144 || (bArr3[2] & UByte.MAX_VALUE) == 160 || (bArr3[2] & UByte.MAX_VALUE) == 176 || (bArr3[2] & UByte.MAX_VALUE) == 136 || (bArr3[2] & UByte.MAX_VALUE) == 152 || (bArr3[2] & UByte.MAX_VALUE) == 168 || (bArr3[2] & UByte.MAX_VALUE) == 184) {
                            ADH815Port.T = true;
                        }
                    } else if (bArr3[0] == 3) {
                        if (bArr3[2] == 0 || bArr3[2] == 16 || (bArr3[2] & UByte.MAX_VALUE) == 32 || (bArr3[2] & UByte.MAX_VALUE) == 8 || (bArr3[2] & UByte.MAX_VALUE) == 24 || (bArr3[2] & UByte.MAX_VALUE) == 40) {
                            ADH815Port.U = false;
                        } else if ((bArr3[2] & UByte.MAX_VALUE) == 128 || (bArr3[2] & UByte.MAX_VALUE) == 144 || (bArr3[2] & UByte.MAX_VALUE) == 160 || (bArr3[2] & UByte.MAX_VALUE) == 176 || (bArr3[2] & UByte.MAX_VALUE) == 136 || (bArr3[2] & UByte.MAX_VALUE) == 152 || (bArr3[2] & UByte.MAX_VALUE) == 168 || (bArr3[2] & UByte.MAX_VALUE) == 184) {
                            ADH815Port.U = true;
                        }
                    }
                    d = null;
                } else if (bArr2.length == 7 && bArr2[1] == 4) {
                    if (n) {
                        Log.d(c, "收到设置温度返回指令" + strA);
                    }
                    if (b) {
                        c.a("收到设置温度返回指令" + strA);
                    }
                    d = null;
                } else if (bArr2.length == 6 && bArr2[1] == 32) {
                    if (n) {
                        Log.d(c, "收到读取模式返回指令" + strA);
                    }
                    if (b) {
                        c.a("收到读取模式返回指令" + strA);
                    }
                    String strSubstring = strA.substring(4, 6);
                    int i6 = g;
                    if (i6 == 1) {
                        ADH815Port.curRunMode = strSubstring;
                    } else if (i6 == 2) {
                        ADH815Port.curRunMode2 = strSubstring;
                    } else {
                        ADH815Port.curRunMode3 = strSubstring;
                    }
                    p.onModeChanged();
                    d = null;
                } else if (bArr2.length == 6 && bArr2[1] == 33) {
                    if (n) {
                        Log.d(c, "收到设置模式返回指令" + strA);
                    }
                    if (b) {
                        c.a("收到设置模式返回指令" + strA);
                    }
                    d = null;
                } else if (bArr2.length == 13 && bArr2[0] == 0 && bArr2[1] == 3) {
                    int i7 = g;
                    if (i7 == 1) {
                        ADH815Port.ADH815State = bArr2[2];
                        ADH815Port.curTemp = d[10];
                    } else if (i7 == 2) {
                        ADH815Port.ADH815State2 = bArr2[2];
                        ADH815Port.curTemp2 = d[10];
                    } else {
                        ADH815Port.ADH815State3 = bArr2[2];
                        ADH815Port.curTemp3 = d[10];
                    }
                    if (n) {
                        Log.d(c, "轮询返回数据" + strA);
                    }
                    byte[] bArr4 = d;
                    if (bArr4[2] != 2) {
                        if (bArr4[2] == 1) {
                            if (n) {
                                str3 = c;
                                str4 = "出货中" + strA;
                                Log.d(str3, str4);
                            }
                        } else if (bArr4[2] == 0 && n) {
                            str3 = c;
                            str4 = "815空闲" + strA;
                            Log.d(str3, str4);
                        }
                    }
                    if (n) {
                        Log.d(c, "货道号" + ADH815Port.j + "，出货结束,msg:" + strA);
                    }
                    if (b) {
                        c.a("出货结束,msg:" + strA);
                    }
                    int i8 = g;
                    if (i8 == 1) {
                        ADH815Port.H = false;
                        ADH815Port.s = true;
                        ADH815Port.m = false;
                        resultCallBack = ADH815Port.a;
                        i3 = g;
                    } else if (i8 == 2) {
                        ADH815Port.I = false;
                        ADH815Port.t = true;
                        ADH815Port.n = false;
                        resultCallBack = ADH815Port.b;
                        i3 = g;
                    } else {
                        ADH815Port.J = false;
                        ADH815Port.u = true;
                        ADH815Port.o = false;
                        resultCallBack = ADH815Port.c;
                        i3 = g;
                    }
                    a(resultCallBack, i3, strA);
                    DevicesStateListener devicesStateListener = p;
                    if (devicesStateListener != null) {
                        devicesStateListener.onStateChanged(new int[]{ADH815Port.ADH815State, ADH815Port.ADH815State2, ADH815Port.ADH815State3}, new byte[]{ADH815Port.curTemp, ADH815Port.curTemp2, ADH815Port.curTemp3});
                    }
                    d = null;
                } else {
                    if (i5 != 27 || bArr2[0] != 10 || bArr2[1] != 1) {
                        if (i5 == 33 && bArr2[1] == 3) {
                            ADH812Port.boardState = bArr2[2];
                            ADH812Port.curLayerCount = d[4];
                            ADH812Port.doorCloseLimiter = (d[5] >> 0) & 1;
                            ADH812Port.g = (d[5] >> 1) & 1;
                            ADH812Port.bottomLimiter = (d[5] >> 2) & 1;
                            ADH812Port.topLimiter = (d[5] >> 3) & 1;
                            ADH812Port.magneticSwitch = (d[5] >> 4) & 1;
                            ADH812Port.checkPickSensor1 = (d[5] >> 5) & 1;
                            ADH812Port.checkPickSensor2 = (d[5] >> 6) & 1;
                            ADH812Port.commonError = strA.substring(12, 16);
                            ADH812Port.haltError = strA.substring(16, 20);
                            byte[] bArr5 = d;
                            ADH812Port.cur812Temp = (short) com.epton.sdk.a.b.b(new byte[]{0, 0, bArr5[10], bArr5[11]});
                            ADH812Port.currentLayer = d[12];
                            byte[] bArr6 = d;
                            ADH812Port.platformCoordinate = (short) com.epton.sdk.a.b.b(new byte[]{0, 0, bArr6[15], bArr6[16]});
                            ADH812Port.debugBuffer = com.epton.sdk.a.b.a(Arrays.copyOfRange(d, 17, 27));
                            if (ADH812Port.boardState == 0) {
                                str2 = "812空闲";
                            } else if (ADH812Port.boardState == 1) {
                                if (((d[3] >> 1) & 1) == 1) {
                                    if (n) {
                                        Log.d("PortControllerTest", "升降梯到位");
                                    }
                                    ADH812ResultListener aDH812ResultListener = r;
                                    if (aDH812ResultListener != null) {
                                        aDH812ResultListener.on812Located();
                                    }
                                } else if (n) {
                                    Log.d("PortControllerTest", "未到位");
                                }
                                str2 = "运行中";
                            } else if (ADH812Port.boardState == 2) {
                                ADH812Port.C = false;
                                ADH812Port.h = true;
                                ADH812ResultListener aDH812ResultListener2 = r;
                                if (aDH812ResultListener2 != null) {
                                    aDH812ResultListener2.on812Success(ADH812Port.a);
                                }
                                str2 = "执行成功";
                            } else if (ADH812Port.boardState == 3) {
                                ADH812Port.C = false;
                                ADH812Port.h = true;
                                ADH812ResultListener aDH812ResultListener3 = r;
                                if (aDH812ResultListener3 != null) {
                                    aDH812ResultListener3.on812Failure(ADH815Port.j);
                                }
                                str2 = "执行失败";
                            } else {
                                str2 = ADH812Port.boardState == 4 ? "初始化状态" : ADH812Port.boardState == 5 ? "运行即将结束" : ADH812Port.boardState == 6 ? "扫描中" : ADH812Port.boardState == 7 ? "扫描完成" : ADH812Port.boardState == 8 ? "故障状态" : ADH812Port.boardState == 9 ? "调试状态" : ADH812Port.boardState == 16 ? "门打开状态" : "未知状态";
                            }
                            a(str2);
                            ADH812StateListener aDH812StateListener = q;
                            if (aDH812StateListener != null) {
                                aDH812StateListener.on812StateReturned(ADH812Port.boardState);
                            }
                        } else if (i5 == 6 && bArr2[1] == 4) {
                            str = "温控返回";
                        } else if (i5 == 7 && bArr2[1] == 5) {
                            str = "定位指令返回";
                        } else if (i5 == 6 && bArr2[1] == 6) {
                            str = "升降梯归位";
                        } else if (i5 == 6 && bArr2[1] == 7) {
                            str = "扫描返回";
                        } else if (i5 == 6 && bArr2[1] == 8) {
                            str = "出货完成返回";
                        } else if (i5 == 6 && bArr2[1] == 9) {
                            str = "故障清除返回";
                        } else if (i5 == 6 && bArr2[1] == 16) {
                            str = "调试开关返回";
                        } else if (i5 == 6 && bArr2[1] == 17) {
                            str = "手动调试返回";
                        } else if (i5 == 6 && bArr2[1] == 19) {
                            str = "读输入点返回";
                        } else if (i5 == 7 && bArr2[1] == 20) {
                            str = "强制do返回";
                        } else if (i5 == 28 && bArr2[1] == 11) {
                            ADH812Port.E = (short) com.epton.sdk.a.b.b(new byte[]{0, 0, bArr2[2], bArr2[3]});
                            if (ADH812Port.G == null) {
                                ADH812Port.G = new int[10];
                            }
                            for (int i9 = 0; i9 < ADH812Port.curLayerCount; i9++) {
                                int[] iArr = ADH812Port.G;
                                int i10 = (ADH812Port.curLayerCount - 1) - i9;
                                byte[] bArr7 = d;
                                int i11 = (i9 * 2) + 4;
                                iArr[i10] = com.epton.sdk.a.b.b(new byte[]{0, 0, bArr7[i11], bArr7[i11 + 1]});
                            }
                            ADH812StateListener aDH812StateListener2 = q;
                            if (aDH812StateListener2 != null) {
                                aDH812StateListener2.on812CoordinateReturned(ADH812Port.G);
                            }
                            str = "读扫描返回";
                        } else if (i5 == 6 && bArr2[1] == 12) {
                            str = "设置层坐标返回";
                        } else if (i5 == 6 && bArr2[1] == 48) {
                            str = "开始运行返回";
                        } else if (bArr2.length > 33) {
                            str = "未知数据";
                        }
                    }
                    ADH812Port.v = (bArr2[2] & 1) == 1;
                    ADH812Port.B = com.epton.sdk.a.b.c(com.epton.sdk.a.b.a(Arrays.copyOfRange(d, 7, 22)));
                    ADH812StateListener aDH812StateListener3 = q;
                    if (aDH812StateListener3 != null) {
                        aDH812StateListener3.onVersionReturn(ADH812Port.v, ADH812Port.B);
                    }
                    str = "获取812版本";
                }
                e = 0;
            }
            if (b) {
                c.a("启动电机返回数据" + strA);
            }
            str = "启动电机返回数据";
        }
        a(str);
    }

    static /* synthetic */ int c() {
        int i2 = h;
        h = i2 + 1;
        return i2;
    }

    private static void c(ResultCallBack resultCallBack, int i2, String str) throws Throwable {
        String str2;
        String str3;
        if (n) {
            Log.d(c, "bufArray[4]" + ((int) d[4]));
        }
        byte[] bArr = d;
        if (bArr[4] == 1) {
            str2 = CommandUtil.RECDATA_04;
            str3 = "电机过流";
        } else if (bArr[4] == 2) {
            str2 = "05";
            str3 = "电机断线";
        } else if (bArr[4] == 3) {
            str2 = "06";
            str3 = "未检测到停止信号";
        } else {
            str2 = "99";
            str3 = "未知错误2";
        }
        if (resultCallBack != null) {
            resultCallBack.onFailure(i2 == 1 ? ADH815Port.j : i2 == 2 ? ADH815Port.k : ADH815Port.l, str2, str3);
        }
        if (n) {
            Log.d(c, "出货失败,错误码:" + str2 + ",失败原因:" + str3 + "," + str);
        }
        if (b) {
            c.a("出货失败,错误码:" + str2 + ",失败原因:" + str3 + "," + str);
        }
    }

    public static void clearError() {
        ADH812Port.m = true;
    }

    public static void closeSerialPort() {
        s = true;
    }

    static /* synthetic */ int d() {
        int i2 = i;
        i = i2 + 1;
        return i2;
    }

    private static void d(ResultCallBack resultCallBack, int i2, String str) throws Throwable {
        StringBuilder sb;
        String str2;
        String str3;
        if (resultCallBack == null) {
            return;
        }
        int i3 = i2 == 1 ? ADH815Port.j : i2 == 2 ? ADH815Port.k : ADH815Port.l;
        byte[] bArr = d;
        if (bArr[4] == 0) {
            resultCallBack.onSuccess(i3, 0);
            if (n) {
                Log.d(c, "出货成功");
            }
            if (!b) {
                return;
            } else {
                sb = new StringBuilder();
            }
        } else if (bArr[4] == 1) {
            resultCallBack.onSuccess(i3, 1);
            if (!b) {
                return;
            } else {
                sb = new StringBuilder();
            }
        } else if (bArr[4] == 2) {
            resultCallBack.onSuccess(i3, 2);
            if (!b) {
                return;
            } else {
                sb = new StringBuilder();
            }
        } else {
            if (bArr[4] != 3) {
                if (bArr[4] == 4) {
                    str2 = "11";
                    str3 = "无故障,但出货失败";
                    resultCallBack.onFailure(i3, "11", "无故障,但出货失败");
                    if (!b) {
                        return;
                    } else {
                        sb = new StringBuilder();
                    }
                } else if (bArr[4] == 5) {
                    str2 = CommandUtil.RECDATA_04;
                    str3 = "电机过流";
                    resultCallBack.onFailure(i3, CommandUtil.RECDATA_04, "电机过流");
                    if (!b) {
                        return;
                    } else {
                        sb = new StringBuilder();
                    }
                } else if (bArr[4] == 6) {
                    str2 = "05";
                    str3 = "电机断线";
                    resultCallBack.onFailure(i3, "05", "电机断线");
                    if (!b) {
                        return;
                    } else {
                        sb = new StringBuilder();
                    }
                } else {
                    if (bArr[4] != 7) {
                        resultCallBack.onFailure(i3, "99", "未知错误");
                        if (b) {
                            sb = new StringBuilder();
                            sb.append("出货失败,错误码:");
                            sb.append("99");
                            sb.append(",失败原因:");
                            sb.append("未知错误");
                            sb.append(",2,");
                            sb.append(str);
                            c.a(sb.toString());
                        }
                        return;
                    }
                    str2 = "06";
                    str3 = "未检测到停止信号";
                    resultCallBack.onFailure(i3, "06", "未检测到停止信号");
                    if (!b) {
                        return;
                    } else {
                        sb = new StringBuilder();
                    }
                }
                sb.append("出货失败,错误码:");
                sb.append(str2);
                sb.append(",失败原因:");
                sb.append(str3);
                sb.append(",");
                sb.append(str);
                c.a(sb.toString());
            }
            resultCallBack.onSuccess(i3, 3);
            if (!b) {
                return;
            } else {
                sb = new StringBuilder();
            }
        }
        sb.append("出货成功");
        sb.append(str);
        c.a(sb.toString());
    }

    public static void debugMode(boolean z) {
        ADH812Port.x = z ? VendeleComUtil.CMD_POLL : "00";
        ADH812Port.n = true;
    }

    public static void debugOpt(int i2, String str) {
        ADH812Port.f = i2;
        ADH812Port.y = str;
        ADH812Port.o = true;
    }

    static /* synthetic */ int e() {
        int i2 = j;
        j = i2 + 1;
        return i2;
    }

    public static void enable812(boolean z, int i2) {
        ADH812Port.b = i2;
        ADH812Port.D = z;
    }

    public static void enableLog(boolean z) {
        n = z;
    }

    public static void enableLoggers(Context context, boolean z) {
        c.a(context);
        b = true;
    }

    public static void enableSalve(boolean z, boolean z2) {
        ADH815Port.Q = z;
        ADH815Port.R = z2;
    }

    static /* synthetic */ int f() {
        int i2 = k;
        k = i2 + 1;
        return i2;
    }

    public static int get815State(int i2) {
        return i2 == 0 ? ADH815Port.ADH815State : i2 == 1 ? ADH815Port.ADH815State2 : ADH815Port.ADH815State3;
    }

    public static void getADH812Version() {
        ADH812Port.p = true;
    }

    public static boolean init(Context context, String str, int i2, int i3) {
        try {
            o = true;
            s = false;
            SerialPort serialPortA = new d().a(str, i2, i3);
            l = serialPortA;
            m = serialPortA.getInputStream();
            a = l.getOutputStream();
            new a().start();
            new b().start();
            return true;
        } catch (IOException e2) {
            e2.printStackTrace();
            return false;
        } catch (NullPointerException e3) {
            e3.printStackTrace();
            return false;
        }
    }

    public static void liftLocation(int i2) {
        ADH812Port.e = ADH812Port.b - (i2 / 10);
        ADH812Port.a = i2;
        ADH812Port.i = true;
    }

    public static void outGoods(int i2, ResultCallBack resultCallBack) {
        ADH815Port.a(i2, resultCallBack);
    }

    public static void outOver(String str) {
        ADH812Port.a(str);
    }

    public static void readCoordinate() {
        ADH812Port.q = true;
    }

    public static void run() {
        ADH812Port.k = true;
    }

    public static void set812Temp(String str, int i2) {
        ADH812Port.A = str;
        ADH812Port.c = i2;
        ADH812Port.u = true;
    }

    public static void set815Mode(int i2, String str) {
        if (i2 == 1) {
            ADH815Port.V = str;
            ADH815Port.K = true;
            ADH815Port.N = true;
        } else if (i2 == 2) {
            ADH815Port.W = str;
            ADH815Port.L = true;
            ADH815Port.O = true;
        } else {
            if (i2 != 3) {
                Log.e(c, "未知主板编号!");
                return;
            }
            ADH815Port.X = str;
            ADH815Port.M = true;
            ADH815Port.P = true;
        }
    }

    public static void setAdh812ResultListener(ADH812ResultListener aDH812ResultListener) {
        r = aDH812ResultListener;
    }

    public static void setAdh812StateListener(ADH812StateListener aDH812StateListener) {
        q = aDH812StateListener;
    }

    public static void setCoordinate(int i2, int i3) {
        if (ADH812Port.F == null) {
            ADH812Port.F = new int[10];
        }
        ADH812Port.F[ADH812Port.b - i2] = i3;
        ADH812Port.r = true;
    }

    public static void setStateListener(DevicesStateListener devicesStateListener) {
        p = devicesStateListener;
    }

    public static void setTemperature(int i2, int i3) {
        ADH815Port.g = i2;
        ADH815Port.d = i3;
        ADH815Port.v = true;
    }

    public static void setTemperature2(int i2, int i3) {
        ADH815Port.h = i2;
        ADH815Port.e = i3;
        ADH815Port.w = true;
    }

    public static void setTemperature3(int i2, int i3) {
        ADH815Port.i = i2;
        ADH815Port.f = i3;
        ADH815Port.x = true;
    }

    public static void setTotalLayerCount(int i2) {
        ADH812Port.b = i2;
    }
}
