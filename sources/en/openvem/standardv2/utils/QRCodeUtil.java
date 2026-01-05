package en.openvem.standardv2.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.qiniu.android.common.Constants;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

/* loaded from: classes3.dex */
public class QRCodeUtil {
    private static int QR_WIDTH = 300;
    private static int QR_HEIGHT = 300;

    public static Bitmap createQRImage(String content, int widthPix, int heightPix, Bitmap logoBm) throws UnsupportedEncodingException {
        if (content != null) {
            try {
                if (!"".equals(content)) {
                    Map<EncodeHintType, Object> hints = new HashMap<>();
                    hints.put(EncodeHintType.CHARACTER_SET, Constants.UTF_8);
                    hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
                    BitMatrix bitMatrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, widthPix, heightPix, hints);
                    int[] pixels = new int[widthPix * heightPix];
                    for (int y = 0; y < heightPix; y++) {
                        for (int x = 0; x < widthPix; x++) {
                            if (bitMatrix.get(x, y)) {
                                pixels[(y * widthPix) + x] = -16777216;
                            } else {
                                pixels[(y * widthPix) + x] = -1;
                            }
                        }
                    }
                    Bitmap bitmap = Bitmap.createBitmap(widthPix, heightPix, Bitmap.Config.ARGB_8888);
                    try {
                        bitmap.setPixels(pixels, 0, widthPix, 0, 0, widthPix, heightPix);
                        if (logoBm != null) {
                            return addLogo(bitmap, logoBm);
                        }
                        return bitmap;
                    } catch (WriterException e) {
                        e = e;
                        e.printStackTrace();
                        return null;
                    }
                }
            } catch (WriterException e2) {
                e = e2;
            }
        }
        return null;
    }

    private static Bitmap addLogo(Bitmap src, Bitmap logo) {
        if (src == null) {
            return null;
        }
        if (logo == null) {
            return src;
        }
        int srcWidth = src.getWidth();
        int srcHeight = src.getHeight();
        int logoWidth = logo.getWidth();
        int logoHeight = logo.getHeight();
        if (srcWidth == 0 || srcHeight == 0) {
            return null;
        }
        if (logoWidth == 0 || logoHeight == 0) {
            return src;
        }
        float scaleFactor = ((srcWidth * 1.0f) / 5.0f) / logoWidth;
        Bitmap bitmap = Bitmap.createBitmap(srcWidth, srcHeight, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(bitmap);
            canvas.drawBitmap(src, 0.0f, 0.0f, (Paint) null);
            canvas.scale(scaleFactor, scaleFactor, srcWidth / 2, srcHeight / 2);
            canvas.drawBitmap(logo, (srcWidth - logoWidth) / 2, (srcHeight - logoHeight) / 2, (Paint) null);
            canvas.save();
            canvas.restore();
            return bitmap;
        } catch (Exception e) {
            e.getStackTrace();
            return null;
        }
    }

    public static Bitmap createQRImage(String url) throws UnsupportedEncodingException {
        if (url != null) {
            try {
                if (!"".equals(url) && url.length() >= 1) {
                    Hashtable<EncodeHintType, String> hints = new Hashtable<>();
                    hints.put(EncodeHintType.CHARACTER_SET, Constants.UTF_8);
                    BitMatrix bitMatrix = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, QR_WIDTH, QR_HEIGHT, hints);
                    int[] pixels = new int[QR_WIDTH * QR_HEIGHT];
                    int y = 0;
                    while (true) {
                        int i = QR_HEIGHT;
                        if (y < i) {
                            for (int x = 0; x < QR_WIDTH; x++) {
                                if (bitMatrix.get(x, y)) {
                                    pixels[(QR_WIDTH * y) + x] = -16777216;
                                } else {
                                    pixels[(QR_WIDTH * y) + x] = -1;
                                }
                            }
                            y++;
                        } else {
                            int y2 = QR_WIDTH;
                            Bitmap bitmap = Bitmap.createBitmap(y2, i, Bitmap.Config.ARGB_8888);
                            int i2 = QR_WIDTH;
                            bitmap.setPixels(pixels, 0, i2, 0, 0, i2, QR_HEIGHT);
                            return bitmap;
                        }
                    }
                }
            } catch (WriterException e) {
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }
}
