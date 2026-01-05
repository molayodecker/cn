package com.facebook.imageutils;

import com.facebook.common.logging.FLog;
import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes2.dex */
class TiffUtil {
    private static final Class<?> TAG = TiffUtil.class;
    public static final int TIFF_BYTE_ORDER_BIG_END = 1296891946;
    public static final int TIFF_BYTE_ORDER_LITTLE_END = 1229531648;
    public static final int TIFF_TAG_ORIENTATION = 274;
    public static final int TIFF_TYPE_SHORT = 3;

    TiffUtil() {
    }

    public static int getAutoRotateAngleFromOrientation(int orientation) {
        switch (orientation) {
            case 1:
                break;
            case 3:
                break;
            case 6:
                break;
            case 8:
                break;
            default:
                FLog.i(TAG, "Unsupported orientation");
                break;
        }
        return 0;
    }

    public static int readOrientationFromTIFF(InputStream is, int length) throws IOException {
        TiffHeader tiffHeader = new TiffHeader();
        int length2 = readTiffHeader(is, length, tiffHeader);
        int toSkip = tiffHeader.firstIfdOffset - 8;
        if (length2 == 0 || toSkip > length2) {
            return 0;
        }
        is.skip(toSkip);
        return getOrientationFromTiffEntry(is, moveToTiffEntryWithTag(is, length2 - toSkip, tiffHeader.isLittleEndian, 274), tiffHeader.isLittleEndian);
    }

    private static class TiffHeader {
        int byteOrder;
        int firstIfdOffset;
        boolean isLittleEndian;

        private TiffHeader() {
        }
    }

    private static int readTiffHeader(InputStream is, int length, TiffHeader tiffHeader) throws IOException {
        if (length <= 8) {
            return 0;
        }
        tiffHeader.byteOrder = StreamProcessor.readPackedInt(is, 4, false);
        int length2 = length - 4;
        if (tiffHeader.byteOrder != 1229531648 && tiffHeader.byteOrder != 1296891946) {
            FLog.e(TAG, "Invalid TIFF header");
            return 0;
        }
        tiffHeader.isLittleEndian = tiffHeader.byteOrder == 1229531648;
        tiffHeader.firstIfdOffset = StreamProcessor.readPackedInt(is, 4, tiffHeader.isLittleEndian);
        int length3 = length2 - 4;
        if (tiffHeader.firstIfdOffset < 8 || tiffHeader.firstIfdOffset - 8 > length3) {
            FLog.e(TAG, "Invalid offset");
            return 0;
        }
        return length3;
    }

    /* JADX WARN: Code restructure failed: missing block: B:14:0x0028, code lost:
    
        return 0;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static int moveToTiffEntryWithTag(java.io.InputStream r6, int r7, boolean r8, int r9) throws java.io.IOException {
        /*
            r0 = 0
            r1 = 14
            if (r7 >= r1) goto L6
            return r0
        L6:
            r1 = 2
            int r2 = com.facebook.imageutils.StreamProcessor.readPackedInt(r6, r1, r8)
            int r7 = r7 + (-2)
        Ld:
            int r3 = r2 + (-1)
            if (r2 <= 0) goto L28
            r2 = 12
            if (r7 < r2) goto L28
            int r2 = com.facebook.imageutils.StreamProcessor.readPackedInt(r6, r1, r8)
            int r7 = r7 + (-2)
            if (r2 != r9) goto L1e
            return r7
        L1e:
            r4 = 10
            r6.skip(r4)
            int r7 = r7 + (-10)
            r2 = r3
            goto Ld
        L28:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.facebook.imageutils.TiffUtil.moveToTiffEntryWithTag(java.io.InputStream, int, boolean, int):int");
    }

    private static int getOrientationFromTiffEntry(InputStream is, int length, boolean isLittleEndian) throws IOException {
        if (length < 10) {
            return 0;
        }
        int type = StreamProcessor.readPackedInt(is, 2, isLittleEndian);
        if (type != 3) {
            return 0;
        }
        int count = StreamProcessor.readPackedInt(is, 4, isLittleEndian);
        if (count != 1) {
            return 0;
        }
        int value = StreamProcessor.readPackedInt(is, 2, isLittleEndian);
        StreamProcessor.readPackedInt(is, 2, isLittleEndian);
        return value;
    }
}
