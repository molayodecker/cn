package com.tbtech.lynn.sell.c;

import kotlin.UByte;

/* loaded from: classes2.dex */
public final class p {
    public static byte a(byte[] bArr) {
        int i = 0;
        if (bArr == null || bArr.length <= 6) {
            return (byte) 0;
        }
        int length = bArr.length - 3;
        for (int i2 = 2; i2 < length; i2++) {
            i += bArr[i2] & UByte.MAX_VALUE;
        }
        return (byte) i;
    }
}
