package com.shuyu.gsyvideoplayer.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import en.openvem.standardv2.R2;
import java.io.IOException;
import java.io.OutputStream;
import kotlin.UByte;

/* loaded from: classes2.dex */
public class AnimatedGifEncoder {
    protected int colorDepth;
    protected byte[] colorTab;
    protected int height;
    protected Bitmap image;
    protected byte[] indexedPixels;
    protected OutputStream out;
    protected byte[] pixels;
    protected int transIndex;
    protected int width;
    protected int x = 0;
    protected int y = 0;
    protected int transparent = -1;
    protected int repeat = -1;
    protected int delay = 0;
    protected boolean started = false;
    protected boolean[] usedEntry = new boolean[256];
    protected int palSize = 7;
    protected int dispose = -1;
    protected boolean closeStream = false;
    protected boolean firstFrame = true;
    protected boolean sizeSet = false;
    protected int sample = 10;

    public void setDelay(int ms) {
        this.delay = ms / 10;
    }

    public void setDispose(int code) {
        if (code >= 0) {
            this.dispose = code;
        }
    }

    public void setRepeat(int iter) {
        if (iter >= 0) {
            this.repeat = iter;
        }
    }

    public void setTransparent(int c) {
        this.transparent = c;
    }

    public boolean addFrame(Bitmap im) {
        if (im == null || !this.started) {
            return false;
        }
        try {
            if (!this.sizeSet) {
                setSize(im.getWidth(), im.getHeight());
            }
            this.image = im;
            getImagePixels();
            analyzePixels();
            if (this.firstFrame) {
                writeLSD();
                writePalette();
                if (this.repeat >= 0) {
                    writeNetscapeExt();
                }
            }
            writeGraphicCtrlExt();
            writeImageDesc();
            if (!this.firstFrame) {
                writePalette();
            }
            writePixels();
            this.firstFrame = false;
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean finish() throws IOException {
        if (!this.started) {
            return false;
        }
        boolean ok = true;
        this.started = false;
        try {
            this.out.write(59);
            this.out.flush();
            if (this.closeStream) {
                this.out.close();
            }
        } catch (IOException e) {
            ok = false;
        }
        this.transIndex = 0;
        this.out = null;
        this.image = null;
        this.pixels = null;
        this.indexedPixels = null;
        this.colorTab = null;
        this.closeStream = false;
        this.firstFrame = true;
        return ok;
    }

    public void setFrameRate(float fps) {
        if (fps != 0.0f) {
            this.delay = (int) (100.0f / fps);
        }
    }

    public void setQuality(int quality) {
        if (quality < 1) {
            quality = 1;
        }
        this.sample = quality;
    }

    public void setSize(int w, int h) {
        this.width = w;
        this.height = h;
        if (w < 1) {
            this.width = R2.attr.editTextBackground;
        }
        if (h < 1) {
            this.height = 240;
        }
        this.sizeSet = true;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean start(OutputStream os) {
        if (os == null) {
            return false;
        }
        boolean ok = true;
        this.closeStream = false;
        this.out = os;
        try {
            writeString("GIF89a");
        } catch (IOException e) {
            ok = false;
        }
        this.started = ok;
        return ok;
    }

    protected void analyzePixels() {
        byte[] bArr = this.pixels;
        int len = bArr.length;
        int nPix = len / 3;
        this.indexedPixels = new byte[nPix];
        NeuQuant nq = new NeuQuant(bArr, len, this.sample);
        this.colorTab = nq.process();
        int i = 0;
        while (true) {
            byte[] bArr2 = this.colorTab;
            if (i >= bArr2.length) {
                break;
            }
            byte temp = bArr2[i];
            bArr2[i] = bArr2[i + 2];
            bArr2[i + 2] = temp;
            this.usedEntry[i / 3] = false;
            i += 3;
        }
        int k = 0;
        int i2 = 0;
        while (i2 < nPix) {
            byte[] bArr3 = this.pixels;
            int k2 = k + 1;
            int k3 = k2 + 1;
            int index = nq.map(bArr3[k] & 255, bArr3[k2] & 255, bArr3[k3] & UByte.MAX_VALUE);
            this.usedEntry[index] = true;
            this.indexedPixels[i2] = (byte) index;
            i2++;
            k = k3 + 1;
        }
        this.pixels = null;
        this.colorDepth = 8;
        this.palSize = 7;
        int i3 = this.transparent;
        if (i3 != -1) {
            this.transIndex = findClosest(i3);
        }
    }

    protected int findClosest(int c) {
        byte[] bArr = this.colorTab;
        if (bArr == null) {
            return -1;
        }
        int r = (c >> 16) & 255;
        int g = (c >> 8) & 255;
        int b = (c >> 0) & 255;
        int minpos = 0;
        int dmin = 16777216;
        int len = bArr.length;
        int dr = 0;
        while (dr < len) {
            byte[] bArr2 = this.colorTab;
            int i = dr + 1;
            int dr2 = r - (bArr2[dr] & 255);
            int i2 = i + 1;
            int dg = g - (bArr2[i] & 255);
            int db = b - (bArr2[i2] & UByte.MAX_VALUE);
            int d = (dr2 * dr2) + (dg * dg) + (db * db);
            int index = i2 / 3;
            if (this.usedEntry[index] && d < dmin) {
                dmin = d;
                minpos = index;
            }
            dr = i2 + 1;
        }
        return minpos;
    }

    protected void getImagePixels() {
        int w = this.image.getWidth();
        int h = this.image.getHeight();
        int i = this.width;
        if (w != i || h != this.height) {
            Bitmap temp = Bitmap.createBitmap(i, this.height, Bitmap.Config.RGB_565);
            Canvas g = new Canvas(temp);
            g.drawBitmap(this.image, 0.0f, 0.0f, new Paint());
            this.image = temp;
        }
        int[] data = getImageData(this.image);
        this.pixels = new byte[data.length * 3];
        for (int i2 = 0; i2 < data.length; i2++) {
            int td = data[i2];
            int tind = i2 * 3;
            byte[] bArr = this.pixels;
            int tind2 = tind + 1;
            bArr[tind] = (byte) ((td >> 0) & 255);
            bArr[tind2] = (byte) ((td >> 8) & 255);
            bArr[tind2 + 1] = (byte) ((td >> 16) & 255);
        }
    }

    protected int[] getImageData(Bitmap img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] data = new int[w * h];
        img.getPixels(data, 0, w, 0, 0, w, h);
        return data;
    }

    protected void writeGraphicCtrlExt() throws IOException {
        int transp;
        int disp;
        this.out.write(33);
        this.out.write(R2.attr.contentInsetStartWithNavigation);
        this.out.write(4);
        if (this.transparent == -1) {
            transp = 0;
            disp = 0;
        } else {
            transp = 1;
            disp = 2;
        }
        int i = this.dispose;
        if (i >= 0) {
            disp = i & 7;
        }
        this.out.write((disp << 2) | 0 | 0 | transp);
        writeShort(this.delay);
        this.out.write(this.transIndex);
        this.out.write(0);
    }

    protected void writeImageDesc() throws IOException {
        this.out.write(44);
        writeShort(this.x);
        writeShort(this.y);
        writeShort(this.width);
        writeShort(this.height);
        if (this.firstFrame) {
            this.out.write(0);
        } else {
            this.out.write(this.palSize | 128);
        }
    }

    protected void writeLSD() throws IOException {
        writeShort(this.width);
        writeShort(this.height);
        this.out.write(this.palSize | 240);
        this.out.write(0);
        this.out.write(0);
    }

    protected void writeNetscapeExt() throws IOException {
        this.out.write(33);
        this.out.write(255);
        this.out.write(11);
        writeString("NETSCAPE2.0");
        this.out.write(3);
        this.out.write(1);
        writeShort(this.repeat);
        this.out.write(0);
    }

    protected void writePalette() throws IOException {
        OutputStream outputStream = this.out;
        byte[] bArr = this.colorTab;
        outputStream.write(bArr, 0, bArr.length);
        int n = 768 - this.colorTab.length;
        for (int i = 0; i < n; i++) {
            this.out.write(0);
        }
    }

    protected void writePixels() throws IOException {
        LZWEncoder encoder = new LZWEncoder(this.width, this.height, this.indexedPixels, this.colorDepth);
        encoder.encode(this.out);
    }

    protected void writeShort(int value) throws IOException {
        this.out.write(value & 255);
        this.out.write((value >> 8) & 255);
    }

    protected void writeString(String s) throws IOException {
        for (int i = 0; i < s.length(); i++) {
            this.out.write((byte) s.charAt(i));
        }
    }
}
