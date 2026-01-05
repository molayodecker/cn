package en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr;

import kotlin.UByte;

/* loaded from: classes3.dex */
public class Exif {
    private static final String TAG = "CameraExif";

    /* JADX WARN: Code restructure failed: missing block: B:36:0x0063, code lost:
    
        android.util.Log.e(en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.Exif.TAG, "Invalid length");
     */
    /* JADX WARN: Code restructure failed: missing block: B:38:0x0069, code lost:
    
        r1 = r3;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static int getOrientation(byte[] r11) {
        /*
            Method dump skipped, instructions count: 236
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.Exif.getOrientation(byte[]):int");
    }

    private static int pack(byte[] bytes, int offset, int length, boolean littleEndian) {
        int step = 1;
        if (littleEndian) {
            offset += length - 1;
            step = -1;
        }
        int value = 0;
        while (true) {
            int length2 = length - 1;
            if (length > 0) {
                value = (value << 8) | (bytes[offset] & UByte.MAX_VALUE);
                offset += step;
                length = length2;
            } else {
                return value;
            }
        }
    }
}
