package com.sun.org.apache.xml.internal.security.c14n.implementations;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;
import kotlin.jvm.internal.ByteCompanionObject;
import okio.Utf8;

/* loaded from: classes2.dex */
public class UtfHelpper {
    public static final byte[] getStringInUtf8(String str) {
        int i;
        int i2;
        byte b;
        int length = str.length();
        byte[] bArr = new byte[length];
        int i3 = 0;
        boolean z = false;
        int i4 = 0;
        while (i3 < length) {
            int i5 = i3 + 1;
            char cCharAt = str.charAt(i3);
            if (cCharAt < 128) {
                i = i4 + 1;
                bArr[i4] = (byte) cCharAt;
            } else {
                char c = '?';
                if ((cCharAt < 55296 || cCharAt > 56319) && (cCharAt < 56320 || cCharAt > 57343)) {
                    if (!z) {
                        byte[] bArr2 = new byte[length * 3];
                        System.arraycopy(bArr, 0, bArr2, 0, i4);
                        bArr = bArr2;
                        z = true;
                    }
                    if (cCharAt > 2047) {
                        char c2 = (char) (cCharAt >>> '\f');
                        byte b2 = c2 > 0 ? (byte) ((c2 & 15) | (-32)) : (byte) -32;
                        i2 = i4 + 1;
                        bArr[i4] = b2;
                        b = ByteCompanionObject.MIN_VALUE;
                    } else {
                        c = 31;
                        i2 = i4;
                        b = -64;
                    }
                    char c3 = (char) (cCharAt >>> 6);
                    if (c3 > 0) {
                        b = (byte) (b | (c & c3));
                    }
                    int i6 = i2 + 1;
                    bArr[i2] = b;
                    i4 = i6 + 1;
                    bArr[i6] = (byte) ((cCharAt & '?') | 128);
                    i3 = i5;
                } else {
                    i = i4 + 1;
                    bArr[i4] = Utf8.REPLACEMENT_BYTE;
                }
            }
            i3 = i5;
            i4 = i;
        }
        if (!z) {
            return bArr;
        }
        byte[] bArr3 = new byte[i4];
        System.arraycopy(bArr, 0, bArr3, 0, i4);
        return bArr3;
    }

    static final void writeByte(String str, OutputStream outputStream, Map map) throws IOException {
        byte[] stringInUtf8 = (byte[]) map.get(str);
        if (stringInUtf8 == null) {
            stringInUtf8 = getStringInUtf8(str);
            map.put(str, stringInUtf8);
        }
        outputStream.write(stringInUtf8);
    }

    static final void writeCharToUtf8(char c, OutputStream outputStream) throws IOException {
        int i;
        char c2;
        if (c < 128) {
            outputStream.write(c);
            return;
        }
        if ((c >= 55296 && c <= 56319) || (c >= 56320 && c <= 57343)) {
            outputStream.write(63);
            return;
        }
        if (c > 2047) {
            char c3 = (char) (c >>> '\f');
            outputStream.write(c3 > 0 ? 224 | (c3 & 15) : 224);
            i = 128;
            c2 = '?';
        } else {
            i = 192;
            c2 = 31;
        }
        char c4 = (char) (c >>> 6);
        if (c4 > 0) {
            i |= c2 & c4;
        }
        outputStream.write(i);
        outputStream.write((c & 63) | 128);
    }

    static final void writeStringToUtf8(String str, OutputStream outputStream) throws IOException {
        int i;
        int length = str.length();
        int i2 = 0;
        while (i2 < length) {
            int i3 = i2 + 1;
            int iCharAt = str.charAt(i2);
            if (iCharAt < 128) {
                outputStream.write(iCharAt);
            } else {
                char c = '?';
                if ((iCharAt < 55296 || iCharAt > 56319) && (iCharAt < 56320 || iCharAt > 57343)) {
                    if (iCharAt > 2047) {
                        char c2 = (char) (iCharAt >>> 12);
                        outputStream.write(c2 > 0 ? 224 | (c2 & 15) : 224);
                        i = 128;
                    } else {
                        i = 192;
                        c = 31;
                    }
                    char c3 = (char) (iCharAt >>> 6);
                    if (c3 > 0) {
                        i |= c & c3;
                    }
                    outputStream.write(i);
                    iCharAt = (iCharAt & 63) | 128;
                    outputStream.write(iCharAt);
                } else {
                    outputStream.write(63);
                }
            }
            i2 = i3;
        }
    }
}
