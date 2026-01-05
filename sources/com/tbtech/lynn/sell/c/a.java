package com.tbtech.lynn.sell.c;

import kotlin.UByte;

/* loaded from: classes2.dex */
public final class a {
    private static byte a(int i) {
        return (byte) (((i / 10) << 4) + (i % 10));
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

    public static String a(byte[] bArr) {
        if (bArr == null) {
            return "";
        }
        char[] cArr = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        StringBuilder sb = new StringBuilder(bArr.length << 1);
        for (int i = 0; i < bArr.length; i++) {
            sb.append(cArr[(bArr[i] & 240) >>> 4]);
            sb.append(cArr[bArr[i] & 15]);
            sb.append(" ");
        }
        return sb.toString();
    }
}
