package com.tbtech.lynn.sell.serial;

import com.tbtech.lynn.sell.c.o;
import java.io.InputStream;
import java.util.HashMap;
import kotlin.UByte;

/* loaded from: classes2.dex */
public class a {
    private final int b;
    private final int c;
    private b n;
    private final String a = a.class.getName();
    private int d = 0;
    private boolean e = false;
    private byte[] f = new byte[1024];
    private final byte[] g = {-86, 85};
    private final byte[] h = {-61, 60};
    private final int[] i = {4, 8, 9, 10};
    private int j = 0;
    private int k = 0;
    private int l = 0;
    private boolean m = true;

    public a(InputStream inputStream) {
        if (inputStream != null) {
            new Thread(new c(this, inputStream)).start();
        }
    }

    private static int a(byte b) {
        int i = b & UByte.MAX_VALUE;
        try {
            char[] cArr = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
            StringBuilder sb = new StringBuilder(2);
            sb.append(cArr[(i & 240) >>> 4]);
            sb.append(cArr[i & 15]);
            return Integer.valueOf(sb.toString()).intValue();
        } catch (Exception e) {
            return i;
        }
    }

    private void a(int i, int i2) {
        if (!com.tbtech.lynn.sell.b.b.B()) {
            com.tbtech.lynn.sell.b.b.d(true);
        }
        switch (i2) {
            case 16:
                if (!this.m) {
                    this.m = true;
                    this.n.c(i, this.k);
                    this.k = 0;
                    break;
                }
                break;
            case 17:
                if (!this.m) {
                    this.m = true;
                    this.n.d(i, this.k);
                    this.k = 0;
                    break;
                }
                break;
            case 32:
            case 33:
            case 34:
            case 35:
            case 36:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 43:
            case 44:
            case 45:
            case 46:
            case 47:
                this.n.a(i, Integer.toHexString(i2));
                break;
            case 62:
            case 94:
            case 113:
                if (this.l != i2) {
                    this.l = i2;
                    this.n.f(i, i2);
                    break;
                }
                break;
            case 64:
            case 65:
            case 66:
            case 67:
            case 68:
            case 69:
                if (this.m) {
                    this.m = false;
                    this.k = i2;
                    this.n.e(i, i2);
                    break;
                }
                break;
            case 120:
                com.tbtech.lynn.sell.b.b.d(false);
                break;
        }
    }

    private void a(int i, int i2, int i3) {
        if (i2 > 1) {
            this.n.b(i, i2, i3);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:72:0x0138  */
    /* JADX WARN: Removed duplicated region for block: B:85:0x013a A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void a(int r11, byte[] r12) {
        /*
            Method dump skipped, instructions count: 434
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.tbtech.lynn.sell.serial.a.a(int, byte[]):void");
    }

    /* JADX WARN: Removed duplicated region for block: B:72:0x0138  */
    /* JADX WARN: Removed duplicated region for block: B:85:0x013a A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static /* synthetic */ void a(com.tbtech.lynn.sell.serial.a r10, int r11, byte[] r12) {
        /*
            Method dump skipped, instructions count: 434
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.tbtech.lynn.sell.serial.a.a(com.tbtech.lynn.sell.serial.a, int, byte[]):void");
    }

    /* JADX WARN: Removed duplicated region for block: B:35:0x007f  */
    /* JADX WARN: Removed duplicated region for block: B:76:0x011a  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x011c A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void a(byte[] r8) {
        /*
            Method dump skipped, instructions count: 402
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.tbtech.lynn.sell.serial.a.a(byte[]):void");
    }

    private void b(byte[] bArr) {
        new StringBuilder("parseData = --------- ").append(o.a(bArr));
        com.tbtech.lynn.sell.c.c.a();
        com.tbtech.lynn.sell.b.b.a(bArr[3] & UByte.MAX_VALUE);
        com.tbtech.lynn.sell.b.b.b(bArr[4] & UByte.MAX_VALUE);
        com.tbtech.lynn.sell.b.b.c(bArr[5] & UByte.MAX_VALUE);
        int i = bArr[6] & UByte.MAX_VALUE;
        com.tbtech.lynn.sell.b.b.d(i);
        com.tbtech.lynn.sell.b.b.e(bArr[7]);
        com.tbtech.lynn.sell.b.b.f(bArr[8] & UByte.MAX_VALUE);
        int i2 = bArr[9] & UByte.MAX_VALUE;
        if (i2 > 1) {
            i2 = 1;
        }
        com.tbtech.lynn.sell.b.b.g(i2);
        com.tbtech.lynn.sell.b.b.m(bArr[10] & UByte.MAX_VALUE);
        com.tbtech.lynn.sell.b.b.h(bArr[11] & UByte.MAX_VALUE);
        int iA = a(bArr[12]);
        com.tbtech.lynn.sell.b.b.i(iA);
        com.tbtech.lynn.sell.b.b.j(a(bArr[13]));
        com.tbtech.lynn.sell.b.b.k(((bArr[14] & UByte.MAX_VALUE) << 8) + (bArr[15] & UByte.MAX_VALUE));
        com.tbtech.lynn.sell.b.b.l(bArr[16] & UByte.MAX_VALUE);
        com.tbtech.lynn.sell.b.b.n(bArr[17] & UByte.MAX_VALUE);
        com.tbtech.lynn.sell.b.b.a(a(bArr[21]) / 10.0f);
        com.tbtech.lynn.sell.b.b.q(bArr[18] & UByte.MAX_VALUE);
        com.tbtech.lynn.sell.b.b.t(bArr[19]);
        com.tbtech.lynn.sell.b.b.u(bArr[20] & UByte.MAX_VALUE);
        if (com.tbtech.lynn.sell.b.b.t()) {
            if (com.tbtech.lynn.sell.b.b.a() == com.tbtech.lynn.sell.b.b.u() && com.tbtech.lynn.sell.b.b.c() == com.tbtech.lynn.sell.b.b.v()) {
                int iU = com.tbtech.lynn.sell.b.b.u();
                int iV = com.tbtech.lynn.sell.b.b.v();
                if (i == 1) {
                    this.e = true;
                    b bVar = this.n;
                    if (bVar != null) {
                        bVar.a(iU, iV);
                    }
                }
                if (this.e && i == 2) {
                    com.tbtech.lynn.sell.b.b.w();
                    this.e = false;
                    b bVar2 = this.n;
                    if (bVar2 != null) {
                        bVar2.b(iU, iV);
                    }
                }
                if (iA != 0) {
                    int[] iArr = this.i;
                    int i3 = 0;
                    while (true) {
                        if (i3 >= 4) {
                            break;
                        }
                        int i4 = iArr[i3];
                        if (iA == i4) {
                            this.e = false;
                            com.tbtech.lynn.sell.b.b.w();
                            b bVar3 = this.n;
                            if (bVar3 != null) {
                                bVar3.a(iU, iV, i4);
                            }
                        } else {
                            i3++;
                        }
                    }
                }
            }
        }
        HashMap map = new HashMap();
        map.put("cabinetID", Integer.valueOf(com.tbtech.lynn.sell.b.b.a()));
        map.put("buttonKey", Integer.valueOf(com.tbtech.lynn.sell.b.b.b()));
        map.put("cabinetTemp", Integer.valueOf(com.tbtech.lynn.sell.b.b.d()));
        map.put("cabinetLight", Integer.valueOf(com.tbtech.lynn.sell.b.b.e()));
        map.put("defogStatus", Integer.valueOf(com.tbtech.lynn.sell.b.b.f()));
        map.put("cabinetDoor", Integer.valueOf(com.tbtech.lynn.sell.b.b.g()));
        map.put("errorCode", Integer.valueOf(com.tbtech.lynn.sell.b.b.h()));
        map.put("recentErrCode", Integer.valueOf(com.tbtech.lynn.sell.b.b.i()));
        map.put("recentErrTime", Integer.valueOf(com.tbtech.lynn.sell.b.b.j()));
        map.put("tempControlStatus", Integer.valueOf(com.tbtech.lynn.sell.b.b.k()));
        map.put("mcuVersion", Float.valueOf(com.tbtech.lynn.sell.b.b.l()));
        map.put("settingTemp", Integer.valueOf(com.tbtech.lynn.sell.b.b.m()));
        map.put("currentAD", Integer.valueOf(com.tbtech.lynn.sell.b.b.n()));
        map.put("subsidiaryTemp", Integer.valueOf(com.tbtech.lynn.sell.b.b.x()));
        map.put("dropGoodsSignal", Integer.valueOf(com.tbtech.lynn.sell.b.b.y()));
        map.put("ageingStatus", Integer.valueOf(com.tbtech.lynn.sell.b.b.s()));
        b bVar4 = this.n;
        if (bVar4 != null) {
            bVar4.a(com.tbtech.lynn.sell.c.b.a(map));
            this.n.a(bArr);
        }
    }

    private void c(byte[] bArr) {
        int i = bArr[3] & UByte.MAX_VALUE;
        if (this.n != null) {
            int i2 = bArr[4] & UByte.MAX_VALUE;
            if (!com.tbtech.lynn.sell.b.b.B()) {
                com.tbtech.lynn.sell.b.b.d(true);
            }
            switch (i2) {
                case 16:
                    if (!this.m) {
                        this.m = true;
                        this.n.c(i, this.k);
                        this.k = 0;
                        break;
                    }
                    break;
                case 17:
                    if (!this.m) {
                        this.m = true;
                        this.n.d(i, this.k);
                        this.k = 0;
                        break;
                    }
                    break;
                case 32:
                case 33:
                case 34:
                case 35:
                case 36:
                case 37:
                case 38:
                case 39:
                case 40:
                case 41:
                case 42:
                case 43:
                case 44:
                case 45:
                case 46:
                case 47:
                    this.n.a(i, Integer.toHexString(i2));
                    break;
                case 62:
                case 94:
                case 113:
                    if (this.l != i2) {
                        this.l = i2;
                        this.n.f(i, i2);
                        break;
                    }
                    break;
                case 64:
                case 65:
                case 66:
                case 67:
                case 68:
                case 69:
                    if (this.m) {
                        this.m = false;
                        this.k = i2;
                        this.n.e(i, i2);
                        break;
                    }
                    break;
                case 120:
                    com.tbtech.lynn.sell.b.b.d(false);
                    break;
            }
            int i3 = bArr[5] & UByte.MAX_VALUE;
            if (i3 != 0 && this.j != i3) {
                this.j = i3;
                if (i3 > 0) {
                    this.n.g(i, i3);
                }
            }
            int i4 = bArr[6] & UByte.MAX_VALUE;
            int i5 = bArr[7] & UByte.MAX_VALUE;
            if (i4 > 1) {
                this.n.b(i, i4, i5);
            }
        }
    }

    private static boolean c() {
        return com.tbtech.lynn.sell.b.b.a() == com.tbtech.lynn.sell.b.b.u() && com.tbtech.lynn.sell.b.b.c() == com.tbtech.lynn.sell.b.b.v();
    }

    private boolean d(byte[] bArr) {
        if (bArr == null) {
            return false;
        }
        if (bArr.length == 1 && bArr[0] == this.g[0]) {
            return true;
        }
        byte b = bArr[0];
        byte[] bArr2 = this.g;
        return b == bArr2[0] && bArr[1] == bArr2[1];
    }

    private boolean e(byte[] bArr) {
        if (bArr == null) {
            return false;
        }
        if (bArr.length == 1 && bArr[0] == this.h[0]) {
            return true;
        }
        int length = bArr.length;
        byte b = bArr[length - 2];
        byte[] bArr2 = this.h;
        return b == bArr2[0] && bArr[length - 1] == bArr2[1];
    }

    public final void a() {
        this.k = 0;
        this.j = 0;
    }

    public final void a(b bVar) {
        this.n = bVar;
    }

    public final void b() {
        this.e = false;
    }
}
