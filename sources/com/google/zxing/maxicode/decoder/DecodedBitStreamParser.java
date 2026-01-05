package com.google.zxing.maxicode.decoder;

import com.facebook.stetho.dumpapp.Framer;
import com.google.zxing.common.DecoderResult;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttWireMessage;

/* loaded from: classes2.dex */
final class DecodedBitStreamParser {
    private static final char ECI = 65530;
    private static final char FS = 28;
    private static final char GS = 29;
    private static final char LATCHA = 65527;
    private static final char LATCHB = 65528;
    private static final char LOCK = 65529;
    private static final char NS = 65531;
    private static final char PAD = 65532;
    private static final char RS = 30;
    private static final char SHIFTA = 65520;
    private static final char SHIFTB = 65521;
    private static final char SHIFTC = 65522;
    private static final char SHIFTD = 65523;
    private static final char SHIFTE = 65524;
    private static final char THREESHIFTA = 65526;
    private static final char TWOSHIFTA = 65525;
    private static final NumberFormat NINE_DIGITS = new DecimalFormat("000000000");
    private static final NumberFormat THREE_DIGITS = new DecimalFormat("000");
    private static final String[] SETS = {"\nABCDEFGHIJKLMNOPQRSTUVWXYZ\ufffa\u001c\u001d\u001e\ufffb ￼\"#$%&'()*+,-./0123456789:\ufff1\ufff2\ufff3\ufff4\ufff8", "`abcdefghijklmnopqrstuvwxyz\ufffa\u001c\u001d\u001e\ufffb{￼}~\u007f;<=>?[\\]^_ ,./:@!|￼\ufff5\ufff6￼\ufff0\ufff2\ufff3\ufff4\ufff7", "ÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖ×ØÙÚ\ufffa\u001c\u001d\u001eÛÜÝÞßª¬±²³µ¹º¼½¾\u0080\u0081\u0082\u0083\u0084\u0085\u0086\u0087\u0088\u0089\ufff7 \ufff9\ufff3\ufff4\ufff8", "àáâãäåæçèéêëìíîïðñòóôõö÷øùú\ufffa\u001c\u001d\u001e\ufffbûüýþÿ¡¨«¯°´·¸»¿\u008a\u008b\u008c\u008d\u008e\u008f\u0090\u0091\u0092\u0093\u0094\ufff7 \ufff2\ufff9\ufff4\ufff8", "\u0000\u0001\u0002\u0003\u0004\u0005\u0006\u0007\b\t\n\u000b\f\r\u000e\u000f\u0010\u0011\u0012\u0013\u0014\u0015\u0016\u0017\u0018\u0019\u001a\ufffa￼￼\u001b\ufffb\u001c\u001d\u001e\u001f\u009f ¢£¤¥¦§©\u00ad®¶\u0095\u0096\u0097\u0098\u0099\u009a\u009b\u009c\u009d\u009e\ufff7 \ufff2\ufff3\ufff9\ufff8", "\u0000\u0001\u0002\u0003\u0004\u0005\u0006\u0007\b\t\n\u000b\f\r\u000e\u000f\u0010\u0011\u0012\u0013\u0014\u0015\u0016\u0017\u0018\u0019\u001a\u001b\u001c\u001d\u001e\u001f !\"#$%&'()*+,-./0123456789:;<=>?"};

    private DecodedBitStreamParser() {
    }

    static DecoderResult decode(byte[] bytes, int mode) {
        String postcode;
        StringBuilder result = new StringBuilder(144);
        switch (mode) {
            case 2:
            case 3:
                if (mode == 2) {
                    int pc = getPostCode2(bytes);
                    NumberFormat df = new DecimalFormat("0000000000".substring(0, getPostCode2Length(bytes)));
                    postcode = df.format(pc);
                } else {
                    postcode = getPostCode3(bytes);
                }
                NumberFormat numberFormat = THREE_DIGITS;
                String country = numberFormat.format(getCountry(bytes));
                String service = numberFormat.format(getServiceClass(bytes));
                result.append(getMessage(bytes, 10, 84));
                if (result.toString().startsWith("[)>\u001e01\u001d")) {
                    result.insert(9, postcode + GS + country + GS + service + GS);
                    break;
                } else {
                    result.insert(0, postcode + GS + country + GS + service + GS);
                    break;
                }
            case 4:
                result.append(getMessage(bytes, 1, 93));
                break;
            case 5:
                result.append(getMessage(bytes, 1, 77));
                break;
        }
        return new DecoderResult(bytes, result.toString(), null, String.valueOf(mode));
    }

    private static int getBit(int bit, byte[] bytes) {
        int bit2 = bit - 1;
        return (bytes[bit2 / 6] & (1 << (5 - (bit2 % 6)))) == 0 ? 0 : 1;
    }

    private static int getInt(byte[] bytes, byte[] x) {
        if (x.length == 0) {
            throw new IllegalArgumentException();
        }
        int val = 0;
        for (int i = 0; i < x.length; i++) {
            val += getBit(x[i], bytes) << ((x.length - i) - 1);
        }
        return val;
    }

    private static int getCountry(byte[] bytes) {
        return getInt(bytes, new byte[]{53, 54, 43, 44, Framer.STDIN_FRAME_PREFIX, 46, 47, 48, 37, 38});
    }

    private static int getServiceClass(byte[] bytes) {
        return getInt(bytes, new byte[]{55, 56, 57, 58, 59, 60, Framer.STDOUT_FRAME_PREFIX, Framer.STDERR_FRAME_PREFIX, 51, 52});
    }

    private static int getPostCode2Length(byte[] bytes) {
        return getInt(bytes, new byte[]{39, 40, 41, 42, 31, 32});
    }

    private static int getPostCode2(byte[] bytes) {
        return getInt(bytes, new byte[]{Framer.ENTER_FRAME_PREFIX, 34, 35, 36, 25, 26, 27, 28, 29, 30, 19, 20, 21, 22, 23, 24, MqttWireMessage.MESSAGE_TYPE_PINGRESP, MqttWireMessage.MESSAGE_TYPE_DISCONNECT, 15, 16, 17, 18, 7, 8, 9, 10, MqttWireMessage.MESSAGE_TYPE_UNSUBACK, MqttWireMessage.MESSAGE_TYPE_PINGREQ, 1, 2});
    }

    private static String getPostCode3(byte[] bytes) {
        String[] strArr = SETS;
        return String.valueOf(new char[]{strArr[0].charAt(getInt(bytes, new byte[]{39, 40, 41, 42, 31, 32})), strArr[0].charAt(getInt(bytes, new byte[]{Framer.ENTER_FRAME_PREFIX, 34, 35, 36, 25, 26})), strArr[0].charAt(getInt(bytes, new byte[]{27, 28, 29, 30, 19, 20})), strArr[0].charAt(getInt(bytes, new byte[]{21, 22, 23, 24, MqttWireMessage.MESSAGE_TYPE_PINGRESP, MqttWireMessage.MESSAGE_TYPE_DISCONNECT})), strArr[0].charAt(getInt(bytes, new byte[]{15, 16, 17, 18, 7, 8})), strArr[0].charAt(getInt(bytes, new byte[]{9, 10, MqttWireMessage.MESSAGE_TYPE_UNSUBACK, MqttWireMessage.MESSAGE_TYPE_PINGREQ, 1, 2}))});
    }

    /* JADX WARN: Incorrect condition in loop: B:20:0x006f */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.String getMessage(byte[] r10, int r11, int r12) {
        /*
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            r1 = -1
            r2 = 0
            r3 = 0
            r4 = r11
        L9:
            int r5 = r11 + r12
            if (r4 >= r5) goto L6b
            java.lang.String[] r5 = com.google.zxing.maxicode.decoder.DecodedBitStreamParser.SETS
            r5 = r5[r2]
            r6 = r10[r4]
            char r5 = r5.charAt(r6)
            switch(r5) {
                case 65520: goto L59;
                case 65521: goto L59;
                case 65522: goto L59;
                case 65523: goto L59;
                case 65524: goto L59;
                case 65525: goto L55;
                case 65526: goto L51;
                case 65527: goto L4e;
                case 65528: goto L4b;
                case 65529: goto L49;
                case 65530: goto L1a;
                case 65531: goto L1e;
                default: goto L1a;
            }
        L1a:
            r0.append(r5)
            goto L61
        L1e:
            int r4 = r4 + 1
            r6 = r10[r4]
            int r6 = r6 << 24
            int r4 = r4 + 1
            r7 = r10[r4]
            int r7 = r7 << 18
            int r6 = r6 + r7
            int r4 = r4 + 1
            r7 = r10[r4]
            int r7 = r7 << 12
            int r6 = r6 + r7
            int r4 = r4 + 1
            r7 = r10[r4]
            int r7 = r7 << 6
            int r6 = r6 + r7
            int r4 = r4 + 1
            r7 = r10[r4]
            int r6 = r6 + r7
            java.text.NumberFormat r7 = com.google.zxing.maxicode.decoder.DecodedBitStreamParser.NINE_DIGITS
            long r8 = (long) r6
            java.lang.String r7 = r7.format(r8)
            r0.append(r7)
            goto L61
        L49:
            r1 = -1
            goto L61
        L4b:
            r2 = 1
            r1 = -1
            goto L61
        L4e:
            r2 = 0
            r1 = -1
            goto L61
        L51:
            r3 = r2
            r2 = 0
            r1 = 3
            goto L61
        L55:
            r3 = r2
            r2 = 0
            r1 = 2
            goto L61
        L59:
            r3 = r2
            r6 = 65520(0xfff0, float:9.1813E-41)
            int r2 = r5 - r6
            r1 = 1
        L61:
            int r6 = r1 + (-1)
            if (r1 != 0) goto L67
            r1 = r3
            r2 = r1
        L67:
            int r4 = r4 + 1
            r1 = r6
            goto L9
        L6b:
            int r4 = r0.length()
            if (r4 <= 0) goto L8a
            int r4 = r0.length()
            int r4 = r4 + (-1)
            char r4 = r0.charAt(r4)
            r5 = 65532(0xfffc, float:9.183E-41)
            if (r4 != r5) goto L8a
            int r4 = r0.length()
            int r4 = r4 + (-1)
            r0.setLength(r4)
            goto L6b
        L8a:
            java.lang.String r4 = r0.toString()
            return r4
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.zxing.maxicode.decoder.DecodedBitStreamParser.getMessage(byte[], int, int):java.lang.String");
    }
}
