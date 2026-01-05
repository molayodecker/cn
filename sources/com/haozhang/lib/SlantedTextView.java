package com.haozhang.lib;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;

/* loaded from: classes2.dex */
public class SlantedTextView extends View {
    public static final int MODE_LEFT = 0;
    public static final int MODE_LEFT_BOTTOM = 2;
    public static final int MODE_LEFT_BOTTOM_TRIANGLE = 6;
    public static final int MODE_LEFT_TRIANGLE = 4;
    public static final int MODE_RIGHT = 1;
    public static final int MODE_RIGHT_BOTTOM = 3;
    public static final int MODE_RIGHT_BOTTOM_TRIANGLE = 7;
    public static final int MODE_RIGHT_TRIANGLE = 5;
    public static final int ROTATE_ANGLE = 45;
    private int mMode;
    private Paint mPaint;
    private int mSlantedBackgroundColor;
    private float mSlantedLength;
    private String mSlantedText;
    private int mTextColor;
    private TextPaint mTextPaint;
    private float mTextSize;

    public SlantedTextView(Context context) {
        this(context, null);
    }

    public SlantedTextView(Context context, AttributeSet attrs) {
        this(context, attrs, -1);
    }

    public SlantedTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mSlantedLength = 40.0f;
        this.mTextSize = 16.0f;
        this.mSlantedBackgroundColor = 0;
        this.mTextColor = -1;
        this.mSlantedText = "";
        this.mMode = 0;
        init(attrs);
    }

    public SlantedTextView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mSlantedLength = 40.0f;
        this.mTextSize = 16.0f;
        this.mSlantedBackgroundColor = 0;
        this.mTextColor = -1;
        this.mSlantedText = "";
        this.mMode = 0;
        init(attrs);
    }

    public void init(AttributeSet attrs) {
        TypedArray array = getContext().obtainStyledAttributes(attrs, R.styleable.SlantedTextView);
        this.mTextSize = array.getDimension(R.styleable.SlantedTextView_slantedTextSize, this.mTextSize);
        this.mTextColor = array.getColor(R.styleable.SlantedTextView_slantedTextColor, this.mTextColor);
        this.mSlantedLength = array.getDimension(R.styleable.SlantedTextView_slantedLength, this.mSlantedLength);
        this.mSlantedBackgroundColor = array.getColor(R.styleable.SlantedTextView_slantedBackgroundColor, this.mSlantedBackgroundColor);
        if (array.hasValue(R.styleable.SlantedTextView_slantedText)) {
            this.mSlantedText = array.getString(R.styleable.SlantedTextView_slantedText);
        }
        if (array.hasValue(R.styleable.SlantedTextView_slantedMode)) {
            this.mMode = array.getInt(R.styleable.SlantedTextView_slantedMode, 0);
        }
        array.recycle();
        Paint paint = new Paint();
        this.mPaint = paint;
        paint.setStyle(Paint.Style.FILL);
        this.mPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OVER));
        this.mPaint.setAntiAlias(true);
        this.mPaint.setColor(this.mSlantedBackgroundColor);
        TextPaint textPaint = new TextPaint(1);
        this.mTextPaint = textPaint;
        textPaint.setAntiAlias(true);
        this.mTextPaint.setTextSize(this.mTextSize);
        this.mTextPaint.setColor(this.mTextColor);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        drawBackground(canvas);
        drawText(canvas);
    }

    private void drawBackground(Canvas canvas) {
        Path path = new Path();
        int w = getWidth();
        int h = getHeight();
        if (w != h) {
            throw new IllegalStateException("SlantedTextView's width must equal to height");
        }
        switch (this.mMode) {
            case 0:
                path = getModeLeftPath(path, w, h);
                break;
            case 1:
                path = getModeRightPath(path, w, h);
                break;
            case 2:
                path = getModeLeftBottomPath(path, w, h);
                break;
            case 3:
                path = getModeRightBottomPath(path, w, h);
                break;
            case 4:
                path = getModeLeftTrianglePath(path, w, h);
                break;
            case 5:
                path = getModeRightTrianglePath(path, w, h);
                break;
            case 6:
                path = getModeLeftBottomTrianglePath(path, w, h);
                break;
            case 7:
                path = getModeRightBottomTrianglePath(path, w, h);
                break;
        }
        path.close();
        canvas.drawPath(path, this.mPaint);
        canvas.save();
    }

    private Path getModeLeftPath(Path path, int w, int h) {
        path.moveTo(w, 0.0f);
        path.lineTo(0.0f, h);
        path.lineTo(0.0f, h - this.mSlantedLength);
        path.lineTo(w - this.mSlantedLength, 0.0f);
        return path;
    }

    private Path getModeRightPath(Path path, int w, int h) {
        path.lineTo(w, h);
        path.lineTo(w, h - this.mSlantedLength);
        path.lineTo(this.mSlantedLength, 0.0f);
        return path;
    }

    private Path getModeLeftBottomPath(Path path, int w, int h) {
        path.lineTo(w, h);
        path.lineTo(w - this.mSlantedLength, h);
        path.lineTo(0.0f, this.mSlantedLength);
        return path;
    }

    private Path getModeRightBottomPath(Path path, int w, int h) {
        path.moveTo(0.0f, h);
        path.lineTo(this.mSlantedLength, h);
        path.lineTo(w, this.mSlantedLength);
        path.lineTo(w, 0.0f);
        return path;
    }

    private Path getModeLeftTrianglePath(Path path, int w, int h) {
        path.lineTo(0.0f, h);
        path.lineTo(w, 0.0f);
        return path;
    }

    private Path getModeRightTrianglePath(Path path, int w, int h) {
        path.lineTo(w, 0.0f);
        path.lineTo(w, h);
        return path;
    }

    private Path getModeLeftBottomTrianglePath(Path path, int w, int h) {
        path.lineTo(w, h);
        path.lineTo(0.0f, h);
        return path;
    }

    private Path getModeRightBottomTrianglePath(Path path, int w, int h) {
        path.moveTo(0.0f, h);
        path.lineTo(w, h);
        path.lineTo(w, 0.0f);
        return path;
    }

    private void drawText(Canvas canvas) {
        int w = (int) (canvas.getWidth() - (this.mSlantedLength / 2.0f));
        int h = (int) (canvas.getHeight() - (this.mSlantedLength / 2.0f));
        float[] xy = calculateXY(canvas, w, h);
        float toX = xy[0];
        float toY = xy[1];
        float centerX = xy[2];
        float centerY = xy[3];
        float angle = xy[4];
        canvas.rotate(angle, centerX, centerY);
        canvas.drawText(this.mSlantedText, toX, toY, this.mTextPaint);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private float[] calculateXY(Canvas canvas, int w, int h) {
        float[] xy = new float[5];
        int offset = (int) (this.mSlantedLength / 2.0f);
        switch (this.mMode) {
            case 0:
            case 4:
                Rect rect = new Rect(0, 0, w, h);
                RectF rectF = new RectF(rect);
                TextPaint textPaint = this.mTextPaint;
                String str = this.mSlantedText;
                rectF.right = textPaint.measureText(str, 0, str.length());
                rectF.bottom = this.mTextPaint.descent() - this.mTextPaint.ascent();
                rectF.left += (rect.width() - rectF.right) / 2.0f;
                rectF.top += (rect.height() - rectF.bottom) / 2.0f;
                xy[0] = rectF.left;
                xy[1] = rectF.top - this.mTextPaint.ascent();
                xy[2] = w / 2;
                xy[3] = h / 2;
                xy[4] = -45.0f;
                return xy;
            case 1:
            case 5:
                Rect rect2 = new Rect(offset, 0, w + offset, h);
                RectF rectF2 = new RectF(rect2);
                TextPaint textPaint2 = this.mTextPaint;
                String str2 = this.mSlantedText;
                rectF2.right = textPaint2.measureText(str2, 0, str2.length());
                rectF2.bottom = this.mTextPaint.descent() - this.mTextPaint.ascent();
                rectF2.left += (rect2.width() - rectF2.right) / 2.0f;
                rectF2.top += (rect2.height() - rectF2.bottom) / 2.0f;
                xy[0] = rectF2.left;
                xy[1] = rectF2.top - this.mTextPaint.ascent();
                xy[2] = (w / 2) + offset;
                xy[3] = h / 2;
                xy[4] = 45.0f;
                return xy;
            case 2:
            case 6:
                Rect rect3 = new Rect(0, offset, w, h + offset);
                RectF rectF3 = new RectF(rect3);
                TextPaint textPaint3 = this.mTextPaint;
                String str3 = this.mSlantedText;
                rectF3.right = textPaint3.measureText(str3, 0, str3.length());
                rectF3.bottom = this.mTextPaint.descent() - this.mTextPaint.ascent();
                rectF3.left += (rect3.width() - rectF3.right) / 2.0f;
                rectF3.top += (rect3.height() - rectF3.bottom) / 2.0f;
                xy[0] = rectF3.left;
                xy[1] = rectF3.top - this.mTextPaint.ascent();
                xy[2] = w / 2;
                xy[3] = (h / 2) + offset;
                xy[4] = 45.0f;
                return xy;
            case 3:
            case 7:
                Rect rect4 = new Rect(offset, offset, w + offset, h + offset);
                RectF rectF4 = new RectF(rect4);
                TextPaint textPaint4 = this.mTextPaint;
                String str4 = this.mSlantedText;
                rectF4.right = textPaint4.measureText(str4, 0, str4.length());
                rectF4.bottom = this.mTextPaint.descent() - this.mTextPaint.ascent();
                rectF4.left += (rect4.width() - rectF4.right) / 2.0f;
                rectF4.top += (rect4.height() - rectF4.bottom) / 2.0f;
                xy[0] = rectF4.left;
                xy[1] = rectF4.top - this.mTextPaint.ascent();
                xy[2] = (w / 2) + offset;
                xy[3] = (h / 2) + offset;
                xy[4] = -45.0f;
                return xy;
            default:
                return xy;
        }
    }

    public SlantedTextView setText(String str) {
        this.mSlantedText = str;
        postInvalidate();
        return this;
    }

    public SlantedTextView setText(int res) throws Resources.NotFoundException {
        String str = getResources().getString(res);
        if (!TextUtils.isEmpty(str)) {
            setText(str);
        }
        return this;
    }

    public String getText() {
        return this.mSlantedText;
    }

    public SlantedTextView setSlantedBackgroundColor(int color) {
        this.mSlantedBackgroundColor = color;
        this.mPaint.setColor(color);
        postInvalidate();
        return this;
    }

    public SlantedTextView setTextColor(int color) {
        this.mTextColor = color;
        this.mTextPaint.setColor(color);
        postInvalidate();
        return this;
    }

    public SlantedTextView setMode(int mode) {
        int i = this.mMode;
        if (i > 7 || i < 0) {
            throw new IllegalArgumentException(mode + "is illegal argument ,please use right value");
        }
        this.mMode = mode;
        postInvalidate();
        return this;
    }

    public int getMode() {
        return this.mMode;
    }

    public SlantedTextView setTextSize(int size) {
        float f = size;
        this.mTextSize = f;
        this.mPaint.setTextSize(f);
        postInvalidate();
        return this;
    }

    public SlantedTextView setSlantedLength(int length) {
        this.mSlantedLength = length;
        postInvalidate();
        return this;
    }
}
