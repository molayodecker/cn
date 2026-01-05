package com.bumptech.glide.gifdecoder;

import android.graphics.Bitmap;
import android.os.Build;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Iterator;
import kotlin.UByte;

/* loaded from: classes2.dex */
public class GifDecoder {
    private static final int DISPOSAL_BACKGROUND = 2;
    private static final int DISPOSAL_NONE = 1;
    private static final int DISPOSAL_PREVIOUS = 3;
    private static final int DISPOSAL_UNSPECIFIED = 0;
    private static final int INITIAL_FRAME_POINTER = -1;
    private static final int MAX_STACK_SIZE = 4096;
    private static final int NULL_CODE = -1;
    public static final int STATUS_FORMAT_ERROR = 1;
    public static final int STATUS_OK = 0;
    public static final int STATUS_OPEN_ERROR = 2;
    public static final int STATUS_PARTIAL_DECODE = 3;
    private int[] act;
    private BitmapProvider bitmapProvider;
    private byte[] data;
    private int framePointer;
    private byte[] mainPixels;
    private int[] mainScratch;
    private GifHeaderParser parser;
    private byte[] pixelStack;
    private short[] prefix;
    private Bitmap previousImage;
    private ByteBuffer rawData;
    private boolean savePrevious;
    private int status;
    private byte[] suffix;
    private static final String TAG = GifDecoder.class.getSimpleName();
    private static final Bitmap.Config BITMAP_CONFIG = Bitmap.Config.ARGB_8888;
    private final byte[] block = new byte[256];
    private GifHeader header = new GifHeader();

    public interface BitmapProvider {
        Bitmap obtain(int i, int i2, Bitmap.Config config);

        void release(Bitmap bitmap);
    }

    public GifDecoder(BitmapProvider provider) {
        this.bitmapProvider = provider;
    }

    public int getWidth() {
        return this.header.width;
    }

    public int getHeight() {
        return this.header.height;
    }

    public byte[] getData() {
        return this.data;
    }

    public int getStatus() {
        return this.status;
    }

    public void advance() {
        this.framePointer = (this.framePointer + 1) % this.header.frameCount;
    }

    public int getDelay(int n) {
        if (n < 0 || n >= this.header.frameCount) {
            return -1;
        }
        int delay = this.header.frames.get(n).delay;
        return delay;
    }

    public int getNextDelay() {
        int i;
        if (this.header.frameCount <= 0 || (i = this.framePointer) < 0) {
            return -1;
        }
        return getDelay(i);
    }

    public int getFrameCount() {
        return this.header.frameCount;
    }

    public int getCurrentFrameIndex() {
        return this.framePointer;
    }

    public void resetFrameIndex() {
        this.framePointer = -1;
    }

    public int getLoopCount() {
        return this.header.loopCount;
    }

    public synchronized Bitmap getNextFrame() {
        if (this.header.frameCount <= 0 || this.framePointer < 0) {
            String str = TAG;
            if (Log.isLoggable(str, 3)) {
                Log.d(str, "unable to decode frame, frameCount=" + this.header.frameCount + " framePointer=" + this.framePointer);
            }
            this.status = 1;
        }
        int i = this.status;
        if (i != 1 && i != 2) {
            this.status = 0;
            GifFrame currentFrame = this.header.frames.get(this.framePointer);
            GifFrame previousFrame = null;
            int previousIndex = this.framePointer - 1;
            if (previousIndex >= 0) {
                previousFrame = this.header.frames.get(previousIndex);
            }
            if (currentFrame.lct == null) {
                this.act = this.header.gct;
            } else {
                this.act = currentFrame.lct;
                if (this.header.bgIndex == currentFrame.transIndex) {
                    this.header.bgColor = 0;
                }
            }
            int save = 0;
            if (currentFrame.transparency) {
                save = this.act[currentFrame.transIndex];
                this.act[currentFrame.transIndex] = 0;
            }
            if (this.act == null) {
                String str2 = TAG;
                if (Log.isLoggable(str2, 3)) {
                    Log.d(str2, "No Valid Color Table");
                }
                this.status = 1;
                return null;
            }
            Bitmap result = setPixels(currentFrame, previousFrame);
            if (currentFrame.transparency) {
                this.act[currentFrame.transIndex] = save;
            }
            return result;
        }
        String str3 = TAG;
        if (Log.isLoggable(str3, 3)) {
            Log.d(str3, "Unable to decode frame, status=" + this.status);
        }
        return null;
    }

    public int read(InputStream is, int contentLength) throws IOException {
        if (is != null) {
            int capacity = contentLength > 0 ? contentLength + 4096 : 16384;
            try {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream(capacity);
                byte[] data = new byte[16384];
                while (true) {
                    int nRead = is.read(data, 0, data.length);
                    if (nRead == -1) {
                        break;
                    }
                    buffer.write(data, 0, nRead);
                }
                buffer.flush();
                read(buffer.toByteArray());
            } catch (IOException e) {
                Log.w(TAG, "Error reading data from stream", e);
            }
        } else {
            this.status = 2;
        }
        if (is != null) {
            try {
                is.close();
            } catch (IOException e2) {
                Log.w(TAG, "Error closing stream", e2);
            }
        }
        return this.status;
    }

    public void clear() {
        this.header = null;
        this.data = null;
        this.mainPixels = null;
        this.mainScratch = null;
        Bitmap bitmap = this.previousImage;
        if (bitmap != null) {
            this.bitmapProvider.release(bitmap);
        }
        this.previousImage = null;
        this.rawData = null;
    }

    public void setData(GifHeader header, byte[] data) {
        this.header = header;
        this.data = data;
        this.status = 0;
        this.framePointer = -1;
        ByteBuffer byteBufferWrap = ByteBuffer.wrap(data);
        this.rawData = byteBufferWrap;
        byteBufferWrap.rewind();
        this.rawData.order(ByteOrder.LITTLE_ENDIAN);
        this.savePrevious = false;
        Iterator i$ = header.frames.iterator();
        while (true) {
            if (!i$.hasNext()) {
                break;
            }
            GifFrame frame = i$.next();
            if (frame.dispose == 3) {
                this.savePrevious = true;
                break;
            }
        }
        this.mainPixels = new byte[header.width * header.height];
        this.mainScratch = new int[header.width * header.height];
    }

    private GifHeaderParser getHeaderParser() {
        if (this.parser == null) {
            this.parser = new GifHeaderParser();
        }
        return this.parser;
    }

    public int read(byte[] data) {
        this.data = data;
        this.header = getHeaderParser().setData(data).parseHeader();
        if (data != null) {
            ByteBuffer byteBufferWrap = ByteBuffer.wrap(data);
            this.rawData = byteBufferWrap;
            byteBufferWrap.rewind();
            this.rawData.order(ByteOrder.LITTLE_ENDIAN);
            this.mainPixels = new byte[this.header.width * this.header.height];
            this.mainScratch = new int[this.header.width * this.header.height];
            this.savePrevious = false;
            Iterator i$ = this.header.frames.iterator();
            while (true) {
                if (!i$.hasNext()) {
                    break;
                }
                GifFrame frame = i$.next();
                if (frame.dispose == 3) {
                    this.savePrevious = true;
                    break;
                }
            }
        }
        return this.status;
    }

    /* JADX WARN: Incorrect condition in loop: B:19:0x0049 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private android.graphics.Bitmap setPixels(com.bumptech.glide.gifdecoder.GifFrame r19, com.bumptech.glide.gifdecoder.GifFrame r20) {
        /*
            Method dump skipped, instructions count: 236
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.bumptech.glide.gifdecoder.GifDecoder.setPixels(com.bumptech.glide.gifdecoder.GifFrame, com.bumptech.glide.gifdecoder.GifFrame):android.graphics.Bitmap");
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r12v12 */
    /* JADX WARN: Type inference failed for: r12v3 */
    /* JADX WARN: Type inference failed for: r12v4 */
    /* JADX WARN: Type inference failed for: r12v5, types: [short] */
    /* JADX WARN: Type inference failed for: r12v6 */
    private void decodeBitmapData(GifFrame gifFrame) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        short s;
        if (gifFrame != null) {
            this.rawData.position(gifFrame.bufferFrameStart);
        }
        if (gifFrame == null) {
            i = this.header.width;
            i2 = this.header.height;
        } else {
            i = gifFrame.iw;
            i2 = gifFrame.ih;
        }
        int i6 = i * i2;
        byte[] bArr = this.mainPixels;
        if (bArr == null || bArr.length < i6) {
            this.mainPixels = new byte[i6];
        }
        if (this.prefix == null) {
            this.prefix = new short[4096];
        }
        if (this.suffix == null) {
            this.suffix = new byte[4096];
        }
        if (this.pixelStack == null) {
            this.pixelStack = new byte[4097];
        }
        int i7 = read();
        int i8 = 1;
        int i9 = 1 << i7;
        int i10 = i9 + 1;
        int i11 = i9 + 2;
        int i12 = -1;
        int i13 = i7 + 1;
        int i14 = (1 << i13) - 1;
        for (int i15 = 0; i15 < i9; i15++) {
            this.prefix[i15] = 0;
            this.suffix[i15] = (byte) i15;
        }
        int i16 = 0;
        int i17 = 0;
        int i18 = 0;
        int i19 = 0;
        int block = 0;
        int i20 = 0;
        int i21 = 0;
        int i22 = 0;
        while (true) {
            if (i22 >= i6) {
                break;
            }
            if (block == 0) {
                block = readBlock();
                if (block <= 0) {
                    this.status = 3;
                    break;
                }
                i16 = 0;
            }
            i21 += (this.block[i16] & UByte.MAX_VALUE) << i20;
            i16 += i8;
            block--;
            int i23 = i19;
            int i24 = i20 + 8;
            while (i24 >= i13) {
                int i25 = i21 & i14;
                i21 >>= i13;
                i24 -= i13;
                if (i25 == i9) {
                    i13 = i7 + 1;
                    i14 = (i8 << i13) - 1;
                    i11 = i9 + 2;
                    i12 = -1;
                } else {
                    if (i25 > i11) {
                        this.status = 3;
                    } else if (i25 != i10) {
                        if (i12 == -1) {
                            this.pixelStack[i18] = this.suffix[i25 == true ? 1 : 0];
                            i12 = i25 == true ? 1 : 0;
                            i23 = i25 == true ? 1 : 0;
                            i18++;
                            i8 = 1;
                        } else {
                            if (i25 < i11) {
                                i3 = i7;
                                i4 = i23;
                                i5 = i24;
                                s = i25;
                            } else {
                                i3 = i7;
                                i4 = i23;
                                i5 = i24;
                                this.pixelStack[i18] = (byte) i4;
                                s = i12;
                                i18++;
                            }
                            while (s >= i9) {
                                this.pixelStack[i18] = this.suffix[s];
                                s = this.prefix[s];
                                i18++;
                                i4 = i4;
                            }
                            byte[] bArr2 = this.suffix;
                            int i26 = bArr2[s] & UByte.MAX_VALUE;
                            int i27 = i18 + 1;
                            int i28 = i9;
                            this.pixelStack[i18] = (byte) i26;
                            if (i11 < 4096) {
                                this.prefix[i11] = (short) i12;
                                bArr2[i11] = (byte) i26;
                                i11++;
                                if ((i11 & i14) == 0 && i11 < 4096) {
                                    i13++;
                                    i14 += i11;
                                }
                            }
                            i12 = i25 == true ? 1 : 0;
                            i18 = i27;
                            while (i18 > 0) {
                                i18--;
                                this.mainPixels[i17] = this.pixelStack[i18];
                                i22++;
                                i17++;
                            }
                            i7 = i3;
                            i9 = i28;
                            i8 = 1;
                            int i29 = i5;
                            i23 = i26;
                            i24 = i29;
                        }
                    }
                    i20 = i24;
                    i19 = i23;
                    i8 = 1;
                    break;
                }
            }
            i19 = i23;
            i20 = i24;
            i8 = 1;
        }
        for (int i30 = i17; i30 < i6; i30++) {
            this.mainPixels[i30] = 0;
        }
    }

    private int read() {
        try {
            int curByte = this.rawData.get() & UByte.MAX_VALUE;
            return curByte;
        } catch (Exception e) {
            this.status = 1;
            return 0;
        }
    }

    private int readBlock() {
        int blockSize = read();
        int n = 0;
        if (blockSize > 0) {
            while (n < blockSize) {
                int count = blockSize - n;
                try {
                    this.rawData.get(this.block, n, count);
                    n += count;
                } catch (Exception e) {
                    Log.w(TAG, "Error Reading Block", e);
                    this.status = 1;
                }
            }
        }
        return n;
    }

    private Bitmap getNextBitmap() {
        BitmapProvider bitmapProvider = this.bitmapProvider;
        int i = this.header.width;
        int i2 = this.header.height;
        Bitmap.Config config = BITMAP_CONFIG;
        Bitmap result = bitmapProvider.obtain(i, i2, config);
        if (result == null) {
            result = Bitmap.createBitmap(this.header.width, this.header.height, config);
        }
        setAlpha(result);
        return result;
    }

    private static void setAlpha(Bitmap bitmap) {
        if (Build.VERSION.SDK_INT >= 12) {
            bitmap.setHasAlpha(true);
        }
    }
}
