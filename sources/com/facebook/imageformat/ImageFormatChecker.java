package com.facebook.imageformat;

import com.facebook.common.internal.ByteStreams;
import com.facebook.common.internal.Closeables;
import com.facebook.common.internal.Ints;
import com.facebook.common.internal.Preconditions;
import com.facebook.common.internal.Throwables;
import com.facebook.common.webp.WebpSupportStatus;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import org.apache.http.protocol.HTTP;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttWireMessage;

/* loaded from: classes2.dex */
public class ImageFormatChecker {
    private static final byte[] BMP_HEADER;
    private static final int EXTENDED_WEBP_HEADER_LENGTH = 21;
    private static final byte[] GIF_HEADER_87A;
    private static final byte[] GIF_HEADER_89A;
    private static final int GIF_HEADER_LENGTH = 6;
    private static final byte[] JPEG_HEADER;
    private static final int MAX_HEADER_LENGTH;
    private static final byte[] PNG_HEADER;
    private static final int SIMPLE_WEBP_HEADER_LENGTH = 20;

    private ImageFormatChecker() {
    }

    private static ImageFormat doGetImageFormat(byte[] imageHeaderBytes, int headerSize) {
        Preconditions.checkNotNull(imageHeaderBytes);
        if (WebpSupportStatus.isWebpHeader(imageHeaderBytes, 0, headerSize)) {
            return getWebpFormat(imageHeaderBytes, headerSize);
        }
        if (isJpegHeader(imageHeaderBytes, headerSize)) {
            return ImageFormat.JPEG;
        }
        if (isPngHeader(imageHeaderBytes, headerSize)) {
            return ImageFormat.PNG;
        }
        if (isGifHeader(imageHeaderBytes, headerSize)) {
            return ImageFormat.GIF;
        }
        if (isBmpHeader(imageHeaderBytes, headerSize)) {
            return ImageFormat.BMP;
        }
        return ImageFormat.UNKNOWN;
    }

    private static int readHeaderFromStream(InputStream is, byte[] imageHeaderBytes) throws IOException {
        Preconditions.checkNotNull(is);
        Preconditions.checkNotNull(imageHeaderBytes);
        int length = imageHeaderBytes.length;
        int i = MAX_HEADER_LENGTH;
        Preconditions.checkArgument(length >= i);
        if (is.markSupported()) {
            try {
                is.mark(i);
                return ByteStreams.read(is, imageHeaderBytes, 0, i);
            } finally {
                is.reset();
            }
        }
        return ByteStreams.read(is, imageHeaderBytes, 0, i);
    }

    public static ImageFormat getImageFormat(InputStream is) throws IOException {
        Preconditions.checkNotNull(is);
        byte[] imageHeaderBytes = new byte[MAX_HEADER_LENGTH];
        int headerSize = readHeaderFromStream(is, imageHeaderBytes);
        return doGetImageFormat(imageHeaderBytes, headerSize);
    }

    public static ImageFormat getImageFormat_WrapIOException(InputStream is) {
        try {
            return getImageFormat(is);
        } catch (IOException ioe) {
            throw Throwables.propagate(ioe);
        }
    }

    public static ImageFormat getImageFormat(String filename) {
        FileInputStream fileInputStream = null;
        try {
            fileInputStream = new FileInputStream(filename);
            return getImageFormat(fileInputStream);
        } catch (IOException e) {
            return ImageFormat.UNKNOWN;
        } finally {
            Closeables.closeQuietly(fileInputStream);
        }
    }

    private static boolean matchBytePattern(byte[] byteArray, int offset, byte[] pattern) {
        Preconditions.checkNotNull(byteArray);
        Preconditions.checkNotNull(pattern);
        Preconditions.checkArgument(offset >= 0);
        if (pattern.length + offset > byteArray.length) {
            return false;
        }
        for (int i = 0; i < pattern.length; i++) {
            if (byteArray[i + offset] != pattern[i]) {
                return false;
            }
        }
        return true;
    }

    private static byte[] asciiBytes(String value) {
        Preconditions.checkNotNull(value);
        try {
            return value.getBytes(HTTP.ASCII);
        } catch (UnsupportedEncodingException uee) {
            throw new RuntimeException("ASCII not found!", uee);
        }
    }

    private static ImageFormat getWebpFormat(byte[] imageHeaderBytes, int headerSize) {
        Preconditions.checkArgument(WebpSupportStatus.isWebpHeader(imageHeaderBytes, 0, headerSize));
        if (WebpSupportStatus.isSimpleWebpHeader(imageHeaderBytes, 0)) {
            return ImageFormat.WEBP_SIMPLE;
        }
        if (WebpSupportStatus.isLosslessWebpHeader(imageHeaderBytes, 0)) {
            return ImageFormat.WEBP_LOSSLESS;
        }
        if (WebpSupportStatus.isExtendedWebpHeader(imageHeaderBytes, 0, headerSize)) {
            if (WebpSupportStatus.isAnimatedWebpHeader(imageHeaderBytes, 0)) {
                return ImageFormat.WEBP_ANIMATED;
            }
            if (WebpSupportStatus.isExtendedWebpHeaderWithAlpha(imageHeaderBytes, 0)) {
                return ImageFormat.WEBP_EXTENDED_WITH_ALPHA;
            }
            return ImageFormat.WEBP_EXTENDED;
        }
        return ImageFormat.UNKNOWN;
    }

    static {
        byte[] bArr = {-1, -40, -1};
        JPEG_HEADER = bArr;
        byte[] bArr2 = {-119, 80, 78, 71, MqttWireMessage.MESSAGE_TYPE_PINGRESP, 10, 26, 10};
        PNG_HEADER = bArr2;
        GIF_HEADER_87A = asciiBytes("GIF87a");
        GIF_HEADER_89A = asciiBytes("GIF89a");
        byte[] bArrAsciiBytes = asciiBytes("BM");
        BMP_HEADER = bArrAsciiBytes;
        MAX_HEADER_LENGTH = Ints.max(21, 20, bArr.length, bArr2.length, 6, bArrAsciiBytes.length);
    }

    private static boolean isJpegHeader(byte[] imageHeaderBytes, int headerSize) {
        byte[] bArr = JPEG_HEADER;
        return headerSize >= bArr.length && matchBytePattern(imageHeaderBytes, 0, bArr);
    }

    private static boolean isPngHeader(byte[] imageHeaderBytes, int headerSize) {
        byte[] bArr = PNG_HEADER;
        return headerSize >= bArr.length && matchBytePattern(imageHeaderBytes, 0, bArr);
    }

    private static boolean isGifHeader(byte[] imageHeaderBytes, int headerSize) {
        if (headerSize < 6) {
            return false;
        }
        return matchBytePattern(imageHeaderBytes, 0, GIF_HEADER_87A) || matchBytePattern(imageHeaderBytes, 0, GIF_HEADER_89A);
    }

    private static boolean isBmpHeader(byte[] imageHeaderBytes, int headerSize) {
        byte[] bArr = BMP_HEADER;
        if (headerSize < bArr.length) {
            return false;
        }
        return matchBytePattern(imageHeaderBytes, 0, bArr);
    }
}
