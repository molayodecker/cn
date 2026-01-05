package com.epton.sdk.a;

import android_serialport_api.VD606.VD606SerialPortUtil;
import com.facebook.stetho.dumpapp.Framer;
import kotlin.jvm.internal.ByteCompanionObject;
import okio.Utf8;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttWireMessage;

/* loaded from: classes2.dex */
public class a {
    static byte[] a = {0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 1, -64, ByteCompanionObject.MIN_VALUE, 65, 0, -63, -127, 64};
    static byte[] b = {0, -64, -63, 1, -61, 3, 2, -62, -58, 6, 7, -57, 5, -59, -60, 4, -52, MqttWireMessage.MESSAGE_TYPE_PINGREQ, MqttWireMessage.MESSAGE_TYPE_PINGRESP, -51, 15, -49, -50, MqttWireMessage.MESSAGE_TYPE_DISCONNECT, 10, -54, -53, MqttWireMessage.MESSAGE_TYPE_UNSUBACK, -55, 9, 8, -56, -40, 24, 25, -39, 27, -37, -38, 26, 30, -34, -33, 31, -35, 29, 28, -36, 20, -44, -43, 21, -41, 23, 22, -42, -46, 18, 19, -45, 17, -47, -48, 16, -16, 48, Framer.STDOUT_FRAME_PREFIX, -15, 51, -13, -14, Framer.STDERR_FRAME_PREFIX, 54, -10, -9, 55, -11, 53, 52, -12, 60, -4, -3, 61, -1, Utf8.REPLACEMENT_BYTE, 62, -2, -6, 58, 59, -5, 57, -7, -8, 56, 40, -24, -23, 41, -21, 43, 42, -22, -18, 46, 47, -17, Framer.STDIN_FRAME_PREFIX, -19, -20, 44, -28, 36, 37, -27, 39, -25, -26, 38, 34, -30, -29, 35, -31, Framer.ENTER_FRAME_PREFIX, 32, -32, -96, 96, 97, VD606SerialPortUtil.RESP_READ_STATUS, 99, VD606SerialPortUtil.RESP_CLEAR_RESULT, VD606SerialPortUtil.RESP_DELIVERY, 98, 102, VD606SerialPortUtil.RESP_READ_LOCK_STATUS, VD606SerialPortUtil.RESP_SCAN_ALL_LOCK_STATUS, 103, VD606SerialPortUtil.RESP_READ_VERSION, 101, 100, VD606SerialPortUtil.RESP_REBOOT, 108, -84, -83, 109, -81, 111, 110, -82, -86, 106, 107, -85, 105, -87, -88, 104, Framer.EXIT_FRAME_PREFIX, -72, -71, 121, -69, 123, 122, -70, -66, 126, ByteCompanionObject.MAX_VALUE, -65, 125, -67, -68, 124, -76, 116, 117, -75, 119, -73, -74, 118, 114, -78, -77, 115, -79, 113, 112, -80, 80, -112, -111, 81, -109, 83, 82, -110, -106, 86, 87, -105, 85, -107, -108, 84, -100, 92, 93, -99, Framer.STDIN_REQUEST_FRAME_PREFIX, -97, -98, 94, 90, -102, -101, 91, -103, 89, 88, -104, -120, 72, 73, -119, 75, -117, -118, 74, 78, -114, -113, 79, -115, 77, 76, -116, 68, -124, -123, 69, -121, 71, 70, -122, -126, 66, 67, -125, 65, -127, ByteCompanionObject.MIN_VALUE, 64};

    public static int a(byte[] bArr) {
        return a(bArr, 0, bArr.length);
    }

    public static int a(byte[] bArr, int i, int i2) {
        return a(bArr, i, i2, 65535);
    }

    public static int a(byte[] bArr, int i, int i2, int i3) {
        int i4 = (65280 & i3) >> 8;
        int i5 = i3 & 255;
        int i6 = 0;
        while (i6 < i2) {
            int i7 = (i5 ^ bArr[i + i6]) & 255;
            int i8 = i4 ^ a[i7];
            i6++;
            i4 = b[i7];
            i5 = i8;
        }
        return ((i4 & 255) << 8) | (i5 & 255 & 65535);
    }
}
