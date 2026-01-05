package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import kotlin.jvm.internal.ByteCompanionObject;
import okio.Utf8;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.Text;

/* loaded from: classes2.dex */
public class Base64 {
    public static final int BASE64DEFAULTLENGTH = 76;
    private static final int BASELENGTH = 255;
    private static final int EIGHTBIT = 8;
    private static final int FOURBYTE = 4;
    private static final int LOOKUPLENGTH = 64;
    private static final char PAD = '=';
    private static final int SIGN = -128;
    private static final int SIXTEENBIT = 16;
    private static final int TWENTYFOURBITGROUP = 24;
    private static final byte[] base64Alphabet = new byte[255];
    private static final char[] lookUpBase64Alphabet = new char[64];

    static {
        int i;
        int i2;
        int i3 = 0;
        for (int i4 = 0; i4 < 255; i4++) {
            base64Alphabet[i4] = -1;
        }
        for (int i5 = 90; i5 >= 65; i5--) {
            base64Alphabet[i5] = (byte) (i5 - 65);
        }
        int i6 = 122;
        while (true) {
            i = 26;
            if (i6 < 97) {
                break;
            }
            base64Alphabet[i6] = (byte) ((i6 - 97) + 26);
            i6--;
        }
        int i7 = 57;
        while (true) {
            i2 = 52;
            if (i7 < 48) {
                break;
            }
            base64Alphabet[i7] = (byte) ((i7 - 48) + 52);
            i7--;
        }
        byte[] bArr = base64Alphabet;
        bArr[43] = 62;
        bArr[47] = Utf8.REPLACEMENT_BYTE;
        for (int i8 = 0; i8 <= 25; i8++) {
            lookUpBase64Alphabet[i8] = (char) (i8 + 65);
        }
        int i9 = 0;
        while (i <= 51) {
            lookUpBase64Alphabet[i] = (char) (i9 + 97);
            i++;
            i9++;
        }
        while (i2 <= 61) {
            lookUpBase64Alphabet[i2] = (char) (i3 + 48);
            i2++;
            i3++;
        }
        char[] cArr = lookUpBase64Alphabet;
        cArr[62] = '+';
        cArr[63] = '/';
    }

    private Base64() {
    }

    /* JADX WARN: Code restructure failed: missing block: B:21:0x006b, code lost:
    
        r11 = r1[0];
        r2 = r1[1];
        r3 = r1[2];
        r1 = r1[3];
        r4 = com.sun.org.apache.xml.internal.security.utils.Base64.base64Alphabet;
        r11 = r4[r11];
        r2 = r4[r2];
        r7 = r4[r3];
        r8 = r4[r1];
     */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x007d, code lost:
    
        if (r7 == (-1)) goto L27;
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x007f, code lost:
    
        if (r8 != (-1)) goto L25;
     */
    /* JADX WARN: Code restructure failed: missing block: B:25:0x0082, code lost:
    
        r12.write((byte) ((r11 << 2) | (r2 >> 4)));
        r12.write((byte) (((r2 & 15) << 4) | ((r7 >> 2) & 15)));
        r11 = (r7 << 6) | r8;
     */
    /* JADX WARN: Code restructure failed: missing block: B:26:0x0099, code lost:
    
        r12.write((byte) r11);
     */
    /* JADX WARN: Code restructure failed: missing block: B:28:0x00a2, code lost:
    
        if (isPad(r3) == false) goto L37;
     */
    /* JADX WARN: Code restructure failed: missing block: B:30:0x00a8, code lost:
    
        if (isPad(r1) == false) goto L37;
     */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x00ac, code lost:
    
        if ((r2 & 15) != 0) goto L35;
     */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x00ae, code lost:
    
        r11 = r11 << 2;
        r0 = r2 >> 4;
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x00b1, code lost:
    
        r11 = r11 | r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:36:0x00b8, code lost:
    
        throw new com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException("decoding.general");
     */
    /* JADX WARN: Code restructure failed: missing block: B:38:0x00bd, code lost:
    
        if (isPad(r3) != false) goto L47;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x00c3, code lost:
    
        if (isPad(r1) == false) goto L47;
     */
    /* JADX WARN: Code restructure failed: missing block: B:41:0x00c5, code lost:
    
        r1 = r4[r3];
     */
    /* JADX WARN: Code restructure failed: missing block: B:42:0x00c9, code lost:
    
        if ((r1 & 3) != 0) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x00cb, code lost:
    
        r12.write((byte) ((r11 << 2) | (r2 >> 4)));
        r11 = (r2 & 15) << 4;
        r0 = (r1 >> 2) & 15;
     */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x00db, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:46:0x00e1, code lost:
    
        throw new com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException("decoding.general");
     */
    /* JADX WARN: Code restructure failed: missing block: B:48:0x00e8, code lost:
    
        throw new com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException("decoding.general");
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static final void decode(java.io.InputStream r11, java.io.OutputStream r12) throws com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException, java.io.IOException {
        /*
            Method dump skipped, instructions count: 234
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.utils.Base64.decode(java.io.InputStream, java.io.OutputStream):void");
    }

    public static final void decode(String str, OutputStream outputStream) throws Base64DecodingException, IOException {
        byte[] bArr = new byte[str.length()];
        decode(bArr, outputStream, getBytesInternal(str, bArr));
    }

    public static final void decode(byte[] bArr, OutputStream outputStream) throws Base64DecodingException, IOException {
        decode(bArr, outputStream, -1);
    }

    protected static final void decode(byte[] bArr, OutputStream outputStream, int i) throws Base64DecodingException, IOException {
        int i2;
        if (i == -1) {
            i = removeWhiteSpace(bArr);
        }
        if (i % 4 != 0) {
            throw new Base64DecodingException("decoding.divisible.four");
        }
        int i3 = i / 4;
        if (i3 == 0) {
            return;
        }
        int i4 = 0;
        int i5 = i3 - 1;
        while (i5 > 0) {
            byte[] bArr2 = base64Alphabet;
            int i6 = i4 + 1;
            byte b = bArr2[bArr[i4]];
            int i7 = i6 + 1;
            byte b2 = bArr2[bArr[i6]];
            int i8 = i7 + 1;
            byte b3 = bArr2[bArr[i7]];
            int i9 = i8 + 1;
            byte b4 = bArr2[bArr[i8]];
            if (b == -1 || b2 == -1 || b3 == -1 || b4 == -1) {
                throw new Base64DecodingException("decoding.general");
            }
            outputStream.write((byte) ((b << 2) | (b2 >> 4)));
            outputStream.write((byte) (((b2 & 15) << 4) | ((b3 >> 2) & 15)));
            outputStream.write((byte) ((b3 << 6) | b4));
            i5--;
            i4 = i9;
        }
        byte[] bArr3 = base64Alphabet;
        int i10 = i4 + 1;
        int i11 = bArr3[bArr[i4]];
        int i12 = i10 + 1;
        int i13 = bArr3[bArr[i10]];
        if (i11 == -1 || i13 == -1) {
            throw new Base64DecodingException("decoding.general");
        }
        int i14 = i12 + 1;
        byte b5 = bArr[i12];
        int i15 = bArr3[b5];
        byte b6 = bArr[i14];
        int i16 = bArr3[b6];
        if (i15 != -1 && i16 != -1) {
            outputStream.write((byte) ((i11 << 2) | (i13 >> 4)));
            outputStream.write((byte) (((i13 & 15) << 4) | ((i15 >> 2) & 15)));
            i2 = i15 << 6;
        } else if (isPad(b5) && isPad(b6)) {
            if ((i13 & 15) != 0) {
                throw new Base64DecodingException("decoding.general");
            }
            i2 = i11 << 2;
            i16 = i13 >> 4;
        } else {
            if (isPad(b5) || !isPad(b6)) {
                throw new Base64DecodingException("decoding.general");
            }
            if ((i15 & 3) != 0) {
                throw new Base64DecodingException("decoding.general");
            }
            outputStream.write((byte) ((i11 << 2) | (i13 >> 4)));
            i2 = (i13 & 15) << 4;
            i16 = (i15 >> 2) & 15;
        }
        outputStream.write((byte) (i2 | i16));
    }

    public static final byte[] decode(BufferedReader bufferedReader) throws Base64DecodingException, IOException {
        UnsyncByteArrayOutputStream unsyncByteArrayOutputStream = new UnsyncByteArrayOutputStream();
        while (true) {
            String line = bufferedReader.readLine();
            if (line == null) {
                return unsyncByteArrayOutputStream.toByteArray();
            }
            unsyncByteArrayOutputStream.write(decode(line));
        }
    }

    public static final byte[] decode(String str) throws Base64DecodingException {
        if (str == null) {
            return null;
        }
        byte[] bArr = new byte[str.length()];
        return decodeInternal(bArr, getBytesInternal(str, bArr));
    }

    public static final byte[] decode(Element element) throws Base64DecodingException {
        StringBuffer stringBuffer = new StringBuffer();
        for (Node firstChild = element.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (firstChild.getNodeType() == 3) {
                stringBuffer.append(((Text) firstChild).getData());
            }
        }
        return decode(stringBuffer.toString());
    }

    public static final byte[] decode(byte[] bArr) throws Base64DecodingException {
        return decodeInternal(bArr, -1);
    }

    public static final BigInteger decodeBigIntegerFromElement(Element element) throws Base64DecodingException {
        return new BigInteger(1, decode(element));
    }

    public static final BigInteger decodeBigIntegerFromText(Text text) throws Base64DecodingException {
        return new BigInteger(1, decode(text.getData()));
    }

    protected static final byte[] decodeInternal(byte[] bArr, int i) throws Base64DecodingException {
        byte[] bArr2;
        if (i == -1) {
            i = removeWhiteSpace(bArr);
        }
        if (i % 4 != 0) {
            throw new Base64DecodingException("decoding.divisible.four");
        }
        int i2 = i / 4;
        int i3 = 0;
        if (i2 == 0) {
            return new byte[0];
        }
        int i4 = i2 - 1;
        int i5 = i4 * 4;
        int i6 = i4 * 3;
        byte[] bArr3 = base64Alphabet;
        int i7 = i5 + 1;
        byte b = bArr3[bArr[i5]];
        int i8 = i7 + 1;
        byte b2 = bArr3[bArr[i7]];
        if (b == -1 || b2 == -1) {
            throw new Base64DecodingException("decoding.general");
        }
        int i9 = i8 + 1;
        byte b3 = bArr[i8];
        byte b4 = bArr3[b3];
        byte b5 = bArr[i9];
        byte b6 = bArr3[b5];
        if (b4 != -1 && b6 != -1) {
            bArr2 = new byte[i6 + 3];
            int i10 = i6 + 1;
            bArr2[i6] = (byte) ((b << 2) | (b2 >> 4));
            bArr2[i10] = (byte) (((b2 & 15) << 4) | ((b4 >> 2) & 15));
            bArr2[i10 + 1] = (byte) ((b4 << 6) | b6);
        } else if (isPad(b3) && isPad(b5)) {
            if ((b2 & 15) != 0) {
                throw new Base64DecodingException("decoding.general");
            }
            bArr2 = new byte[i6 + 1];
            bArr2[i6] = (byte) ((b << 2) | (b2 >> 4));
        } else {
            if (isPad(b3) || !isPad(b5)) {
                throw new Base64DecodingException("decoding.general");
            }
            if ((b4 & 3) != 0) {
                throw new Base64DecodingException("decoding.general");
            }
            bArr2 = new byte[i6 + 2];
            bArr2[i6] = (byte) ((b << 2) | (b2 >> 4));
            bArr2[i6 + 1] = (byte) (((b2 & 15) << 4) | ((b4 >> 2) & 15));
        }
        int i11 = 0;
        while (i4 > 0) {
            byte[] bArr4 = base64Alphabet;
            int i12 = i3 + 1;
            byte b7 = bArr4[bArr[i3]];
            int i13 = i12 + 1;
            byte b8 = bArr4[bArr[i12]];
            int i14 = i13 + 1;
            byte b9 = bArr4[bArr[i13]];
            int i15 = i14 + 1;
            byte b10 = bArr4[bArr[i14]];
            if (b7 == -1 || b8 == -1 || b9 == -1 || b10 == -1) {
                throw new Base64DecodingException("decoding.general");
            }
            int i16 = i11 + 1;
            bArr2[i11] = (byte) ((b7 << 2) | (b8 >> 4));
            int i17 = i16 + 1;
            bArr2[i16] = (byte) (((b8 & 15) << 4) | ((b9 >> 2) & 15));
            i11 = i17 + 1;
            bArr2[i17] = (byte) (b10 | (b9 << 6));
            i4--;
            i3 = i15;
        }
        return bArr2;
    }

    public static final String encode(BigInteger bigInteger) {
        return encode(getBytes(bigInteger, bigInteger.bitLength()));
    }

    public static final String encode(byte[] bArr) {
        return encode(bArr, XMLUtils.ignoreLineBreaks() ? Integer.MAX_VALUE : 76);
    }

    public static final String encode(byte[] bArr, int i) {
        byte b;
        int i2;
        int i3 = i;
        if (i3 < 4) {
            i3 = Integer.MAX_VALUE;
        }
        if (bArr == null) {
            return null;
        }
        int length = bArr.length * 8;
        if (length == 0) {
            return "";
        }
        int i4 = length % 24;
        int i5 = length / 24;
        int i6 = i4 != 0 ? i5 + 1 : i5;
        int i7 = (i6 - 1) / (i3 / 4);
        char[] cArr = new char[(i6 * 4) + i7];
        int i8 = 0;
        int i9 = 0;
        int i10 = 0;
        int i11 = 0;
        while (i8 < i7) {
            int i12 = 0;
            while (i12 < 19) {
                int i13 = i11 + 1;
                byte b2 = bArr[i11];
                int i14 = i13 + 1;
                byte b3 = bArr[i13];
                int i15 = i14 + 1;
                byte b4 = bArr[i14];
                byte b5 = (byte) (b3 & 15);
                byte b6 = (byte) (b2 & 3);
                int i16 = b2 & ByteCompanionObject.MIN_VALUE;
                int i17 = b2 >> 2;
                if (i16 != 0) {
                    i17 ^= 192;
                }
                byte b7 = (byte) i17;
                int i18 = b3 & ByteCompanionObject.MIN_VALUE;
                int i19 = b3 >> 4;
                if (i18 != 0) {
                    i19 ^= 240;
                }
                byte b8 = (byte) i19;
                int i20 = b4 >> 6;
                if ((b4 & ByteCompanionObject.MIN_VALUE) != 0) {
                    i20 ^= 252;
                }
                int i21 = i10 + 1;
                char[] cArr2 = lookUpBase64Alphabet;
                cArr[i10] = cArr2[b7];
                int i22 = i21 + 1;
                cArr[i21] = cArr2[(b6 << 4) | b8];
                int i23 = i22 + 1;
                cArr[i22] = cArr2[((byte) i20) | (b5 << 2)];
                i10 = i23 + 1;
                cArr[i23] = cArr2[b4 & Utf8.REPLACEMENT_BYTE];
                i9++;
                i12++;
                i11 = i15;
            }
            cArr[i10] = '\n';
            i8++;
            i10++;
        }
        while (i9 < i5) {
            int i24 = i11 + 1;
            byte b9 = bArr[i11];
            int i25 = i24 + 1;
            byte b10 = bArr[i24];
            i11 = i25 + 1;
            byte b11 = bArr[i25];
            byte b12 = (byte) (b10 & 15);
            byte b13 = (byte) (b9 & 3);
            int i26 = b9 & ByteCompanionObject.MIN_VALUE;
            int i27 = b9 >> 2;
            if (i26 != 0) {
                i27 ^= 192;
            }
            byte b14 = (byte) i27;
            int i28 = b10 & ByteCompanionObject.MIN_VALUE;
            int i29 = b10 >> 4;
            if (i28 != 0) {
                i29 ^= 240;
            }
            byte b15 = (byte) i29;
            int i30 = (b11 & ByteCompanionObject.MIN_VALUE) == 0 ? b11 >> 6 : (b11 >> 6) ^ 252;
            int i31 = i10 + 1;
            char[] cArr3 = lookUpBase64Alphabet;
            cArr[i10] = cArr3[b14];
            int i32 = i31 + 1;
            cArr[i31] = cArr3[b15 | (b13 << 4)];
            int i33 = i32 + 1;
            cArr[i32] = cArr3[(b12 << 2) | ((byte) i30)];
            i10 = i33 + 1;
            cArr[i33] = cArr3[b11 & Utf8.REPLACEMENT_BYTE];
            i9++;
        }
        if (i4 == 8) {
            byte b16 = bArr[i11];
            byte b17 = (byte) (b16 & 3);
            int i34 = b16 & ByteCompanionObject.MIN_VALUE;
            int i35 = b16 >> 2;
            if (i34 != 0) {
                i35 ^= 192;
            }
            int i36 = i10 + 1;
            char[] cArr4 = lookUpBase64Alphabet;
            cArr[i10] = cArr4[(byte) i35];
            int i37 = i36 + 1;
            cArr[i36] = cArr4[b17 << 4];
            cArr[i37] = PAD;
            cArr[i37 + 1] = PAD;
        } else if (i4 == 16) {
            byte b18 = bArr[i11];
            byte b19 = bArr[i11 + 1];
            byte b20 = (byte) (b19 & 15);
            byte b21 = (byte) (b18 & 3);
            int i38 = b18 & ByteCompanionObject.MIN_VALUE;
            int i39 = b18 >> 2;
            if (i38 != 0) {
                i39 ^= 192;
            }
            byte b22 = (byte) i39;
            if ((b19 & ByteCompanionObject.MIN_VALUE) == 0) {
                b = 4;
                i2 = b19 >> 4;
            } else {
                b = 4;
                i2 = (b19 >> 4) ^ 240;
            }
            int i40 = i10 + 1;
            char[] cArr5 = lookUpBase64Alphabet;
            cArr[i10] = cArr5[b22];
            int i41 = i40 + 1;
            cArr[i40] = cArr5[((byte) i2) | (b21 << b)];
            cArr[i41] = cArr5[b20 << 2];
            cArr[i41 + 1] = PAD;
        }
        return new String(cArr);
    }

    public static final byte[] encode(BigInteger bigInteger, int i) {
        int i2 = ((i + 7) >> 3) << 3;
        if (i2 < bigInteger.bitLength()) {
            throw new IllegalArgumentException(I18n.translate("utils.Base64.IllegalBitlength"));
        }
        byte[] byteArray = bigInteger.toByteArray();
        int i3 = 1;
        if (bigInteger.bitLength() % 8 != 0 && (bigInteger.bitLength() / 8) + 1 == i2 / 8) {
            return byteArray;
        }
        int length = byteArray.length;
        if (bigInteger.bitLength() % 8 == 0) {
            length--;
        } else {
            i3 = 0;
        }
        int i4 = i2 / 8;
        int i5 = i4 - length;
        byte[] bArr = new byte[i4];
        System.arraycopy(byteArray, i3, bArr, i5, length);
        return bArr;
    }

    public static final Element encodeToElement(Document document, String str, byte[] bArr) {
        Element elementCreateElementInSignatureSpace = XMLUtils.createElementInSignatureSpace(document, str);
        elementCreateElementInSignatureSpace.appendChild(document.createTextNode(encode(bArr)));
        return elementCreateElementInSignatureSpace;
    }

    public static final void fillElementWithBigInteger(Element element, BigInteger bigInteger) {
        String strEncode = encode(bigInteger);
        if (strEncode.length() > 76) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("\n");
            stringBuffer.append(strEncode);
            stringBuffer.append("\n");
            strEncode = stringBuffer.toString();
        }
        element.appendChild(element.getOwnerDocument().createTextNode(strEncode));
    }

    static final byte[] getBytes(BigInteger bigInteger, int i) {
        int i2 = ((i + 7) >> 3) << 3;
        if (i2 < bigInteger.bitLength()) {
            throw new IllegalArgumentException(I18n.translate("utils.Base64.IllegalBitlength"));
        }
        byte[] byteArray = bigInteger.toByteArray();
        int i3 = 1;
        if (bigInteger.bitLength() % 8 != 0 && (bigInteger.bitLength() / 8) + 1 == i2 / 8) {
            return byteArray;
        }
        int length = byteArray.length;
        if (bigInteger.bitLength() % 8 == 0) {
            length--;
        } else {
            i3 = 0;
        }
        int i4 = i2 / 8;
        int i5 = i4 - length;
        byte[] bArr = new byte[i4];
        System.arraycopy(byteArray, i3, bArr, i5, length);
        return bArr;
    }

    protected static final int getBytesInternal(String str, byte[] bArr) {
        int length = str.length();
        int i = 0;
        for (int i2 = 0; i2 < length; i2++) {
            byte bCharAt = (byte) str.charAt(i2);
            if (!isWhiteSpace(bCharAt)) {
                bArr[i] = bCharAt;
                i++;
            }
        }
        return i;
    }

    protected static final boolean isPad(byte b) {
        return b == 61;
    }

    protected static final boolean isWhiteSpace(byte b) {
        return b == 32 || b == 13 || b == 10 || b == 9;
    }

    protected static final int removeWhiteSpace(byte[] bArr) {
        if (bArr == null) {
            return 0;
        }
        int i = 0;
        for (byte b : bArr) {
            if (!isWhiteSpace(b)) {
                bArr[i] = b;
                i++;
            }
        }
        return i;
    }
}
