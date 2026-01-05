package com.google.android.exoplayer2.ui;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.RelativeSizeSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import androidx.core.view.ViewCompat;
import com.google.android.exoplayer2.text.CaptionStyleCompat;
import com.google.android.exoplayer2.text.Cue;
import com.google.android.exoplayer2.util.Util;

/* loaded from: classes2.dex */
final class SubtitlePainter {
    private static final float INNER_PADDING_RATIO = 0.125f;
    private static final String TAG = "SubtitlePainter";
    private boolean applyEmbeddedFontSizes;
    private boolean applyEmbeddedStyles;
    private int backgroundColor;
    private Rect bitmapRect;
    private float bottomPaddingFraction;
    private final float cornerRadius;
    private Bitmap cueBitmap;
    private float cueBitmapHeight;
    private float cueLine;
    private int cueLineAnchor;
    private int cueLineType;
    private float cuePosition;
    private int cuePositionAnchor;
    private float cueSize;
    private CharSequence cueText;
    private Layout.Alignment cueTextAlignment;
    private int edgeColor;
    private int edgeType;
    private int foregroundColor;
    private final RectF lineBounds = new RectF();
    private final float outlineWidth;
    private final Paint paint;
    private int parentBottom;
    private int parentLeft;
    private int parentRight;
    private int parentTop;
    private final float shadowOffset;
    private final float shadowRadius;
    private final float spacingAdd;
    private final float spacingMult;
    private StaticLayout textLayout;
    private int textLeft;
    private int textPaddingX;
    private final TextPaint textPaint;
    private float textSizePx;
    private int textTop;
    private int windowColor;

    public SubtitlePainter(Context context) {
        int[] viewAttr = {android.R.attr.lineSpacingExtra, android.R.attr.lineSpacingMultiplier};
        TypedArray styledAttributes = context.obtainStyledAttributes(null, viewAttr, 0, 0);
        this.spacingAdd = styledAttributes.getDimensionPixelSize(0, 0);
        this.spacingMult = styledAttributes.getFloat(1, 1.0f);
        styledAttributes.recycle();
        Resources resources = context.getResources();
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        int twoDpInPx = Math.round((displayMetrics.densityDpi * 2.0f) / 160.0f);
        this.cornerRadius = twoDpInPx;
        this.outlineWidth = twoDpInPx;
        this.shadowRadius = twoDpInPx;
        this.shadowOffset = twoDpInPx;
        TextPaint textPaint = new TextPaint();
        this.textPaint = textPaint;
        textPaint.setAntiAlias(true);
        textPaint.setSubpixelText(true);
        Paint paint = new Paint();
        this.paint = paint;
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
    }

    public void draw(Cue cue, boolean applyEmbeddedStyles, boolean applyEmbeddedFontSizes, CaptionStyleCompat style, float textSizePx, float bottomPaddingFraction, Canvas canvas, int cueBoxLeft, int cueBoxTop, int cueBoxRight, int cueBoxBottom) {
        boolean isTextCue = cue.bitmap == null;
        int windowColor = ViewCompat.MEASURED_STATE_MASK;
        if (isTextCue) {
            if (TextUtils.isEmpty(cue.text)) {
                return;
            } else {
                windowColor = (cue.windowColorSet && applyEmbeddedStyles) ? cue.windowColor : style.windowColor;
            }
        }
        if (areCharSequencesEqual(this.cueText, cue.text) && Util.areEqual(this.cueTextAlignment, cue.textAlignment) && this.cueBitmap == cue.bitmap && this.cueLine == cue.line && this.cueLineType == cue.lineType && Util.areEqual(Integer.valueOf(this.cueLineAnchor), Integer.valueOf(cue.lineAnchor)) && this.cuePosition == cue.position && Util.areEqual(Integer.valueOf(this.cuePositionAnchor), Integer.valueOf(cue.positionAnchor)) && this.cueSize == cue.size && this.cueBitmapHeight == cue.bitmapHeight && this.applyEmbeddedStyles == applyEmbeddedStyles && this.applyEmbeddedFontSizes == applyEmbeddedFontSizes && this.foregroundColor == style.foregroundColor && this.backgroundColor == style.backgroundColor && this.windowColor == windowColor && this.edgeType == style.edgeType && this.edgeColor == style.edgeColor && Util.areEqual(this.textPaint.getTypeface(), style.typeface) && this.textSizePx == textSizePx && this.bottomPaddingFraction == bottomPaddingFraction && this.parentLeft == cueBoxLeft && this.parentTop == cueBoxTop && this.parentRight == cueBoxRight && this.parentBottom == cueBoxBottom) {
            drawLayout(canvas, isTextCue);
            return;
        }
        this.cueText = cue.text;
        this.cueTextAlignment = cue.textAlignment;
        this.cueBitmap = cue.bitmap;
        this.cueLine = cue.line;
        this.cueLineType = cue.lineType;
        this.cueLineAnchor = cue.lineAnchor;
        this.cuePosition = cue.position;
        this.cuePositionAnchor = cue.positionAnchor;
        this.cueSize = cue.size;
        this.cueBitmapHeight = cue.bitmapHeight;
        this.applyEmbeddedStyles = applyEmbeddedStyles;
        this.applyEmbeddedFontSizes = applyEmbeddedFontSizes;
        this.foregroundColor = style.foregroundColor;
        this.backgroundColor = style.backgroundColor;
        this.windowColor = windowColor;
        this.edgeType = style.edgeType;
        this.edgeColor = style.edgeColor;
        this.textPaint.setTypeface(style.typeface);
        this.textSizePx = textSizePx;
        this.bottomPaddingFraction = bottomPaddingFraction;
        this.parentLeft = cueBoxLeft;
        this.parentTop = cueBoxTop;
        this.parentRight = cueBoxRight;
        this.parentBottom = cueBoxBottom;
        if (isTextCue) {
            setupTextLayout();
        } else {
            setupBitmapLayout();
        }
        drawLayout(canvas, isTextCue);
    }

    private void setupTextLayout() {
        CharSequence cueText;
        int textLeft;
        int anchorPosition;
        int textTop;
        int firstLineHeight;
        int parentWidth = this.parentRight - this.parentLeft;
        int parentHeight = this.parentBottom - this.parentTop;
        this.textPaint.setTextSize(this.textSizePx);
        int textPaddingX = (int) ((this.textSizePx * INNER_PADDING_RATIO) + 0.5f);
        int availableWidth = parentWidth - (textPaddingX * 2);
        float f = this.cueSize;
        if (f != Float.MIN_VALUE) {
            availableWidth = (int) (availableWidth * f);
        }
        if (availableWidth <= 0) {
            Log.w(TAG, "Skipped drawing subtitle cue (insufficient space)");
            return;
        }
        if (this.applyEmbeddedFontSizes && this.applyEmbeddedStyles) {
            cueText = this.cueText;
        } else if (!this.applyEmbeddedStyles) {
            cueText = this.cueText.toString();
        } else {
            SpannableStringBuilder newCueText = new SpannableStringBuilder(this.cueText);
            int cueLength = newCueText.length();
            AbsoluteSizeSpan[] absSpans = (AbsoluteSizeSpan[]) newCueText.getSpans(0, cueLength, AbsoluteSizeSpan.class);
            RelativeSizeSpan[] relSpans = (RelativeSizeSpan[]) newCueText.getSpans(0, cueLength, RelativeSizeSpan.class);
            for (AbsoluteSizeSpan absSpan : absSpans) {
                newCueText.removeSpan(absSpan);
            }
            for (RelativeSizeSpan relSpan : relSpans) {
                newCueText.removeSpan(relSpan);
            }
            cueText = newCueText;
        }
        Layout.Alignment alignment = this.cueTextAlignment;
        if (alignment == null) {
            alignment = Layout.Alignment.ALIGN_CENTER;
        }
        Layout.Alignment textAlignment = alignment;
        StaticLayout staticLayout = new StaticLayout(cueText, this.textPaint, availableWidth, textAlignment, this.spacingMult, this.spacingAdd, true);
        this.textLayout = staticLayout;
        int textHeight = staticLayout.getHeight();
        int textWidth = 0;
        int lineCount = this.textLayout.getLineCount();
        for (int i = 0; i < lineCount; i++) {
            textWidth = Math.max((int) Math.ceil(this.textLayout.getLineWidth(i)), textWidth);
        }
        if (this.cueSize != Float.MIN_VALUE && textWidth < availableWidth) {
            textWidth = availableWidth;
        }
        int textWidth2 = textWidth + (textPaddingX * 2);
        float f2 = this.cuePosition;
        if (f2 != Float.MIN_VALUE) {
            int iRound = Math.round(parentWidth * f2);
            int i2 = this.parentLeft;
            int anchorPosition2 = iRound + i2;
            int i3 = this.cuePositionAnchor;
            textLeft = Math.max(i3 == 2 ? anchorPosition2 - textWidth2 : i3 == 1 ? ((anchorPosition2 * 2) - textWidth2) / 2 : anchorPosition2, i2);
            anchorPosition = Math.min(textLeft + textWidth2, this.parentRight);
        } else {
            int textRight = parentWidth - textWidth2;
            textLeft = textRight / 2;
            anchorPosition = textLeft + textWidth2;
        }
        int textWidth3 = anchorPosition - textLeft;
        if (textWidth3 <= 0) {
            Log.w(TAG, "Skipped drawing subtitle cue (invalid horizontal positioning)");
            return;
        }
        float f3 = this.cueLine;
        if (f3 == Float.MIN_VALUE) {
            textTop = (this.parentBottom - textHeight) - ((int) (parentHeight * this.bottomPaddingFraction));
        } else {
            if (this.cueLineType == 0) {
                firstLineHeight = Math.round(parentHeight * f3) + this.parentTop;
            } else {
                int firstLineHeight2 = this.textLayout.getLineBottom(0) - this.textLayout.getLineTop(0);
                float f4 = this.cueLine;
                firstLineHeight = f4 >= 0.0f ? Math.round(f4 * firstLineHeight2) + this.parentTop : Math.round((f4 + 1.0f) * firstLineHeight2) + this.parentBottom;
            }
            int i4 = this.cueLineAnchor;
            textTop = i4 == 2 ? firstLineHeight - textHeight : i4 == 1 ? ((firstLineHeight * 2) - textHeight) / 2 : firstLineHeight;
            int i5 = textTop + textHeight;
            int i6 = this.parentBottom;
            if (i5 > i6) {
                textTop = i6 - textHeight;
            } else if (textTop < this.parentTop) {
                textTop = this.parentTop;
            }
        }
        this.textLayout = new StaticLayout(cueText, this.textPaint, textWidth3, textAlignment, this.spacingMult, this.spacingAdd, true);
        this.textLeft = textLeft;
        this.textTop = textTop;
        this.textPaddingX = textPaddingX;
    }

    /* JADX WARN: Removed duplicated region for block: B:15:0x0060  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x0064  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void setupBitmapLayout() {
        /*
            r11 = this;
            int r0 = r11.parentRight
            int r1 = r11.parentLeft
            int r0 = r0 - r1
            int r2 = r11.parentBottom
            int r3 = r11.parentTop
            int r2 = r2 - r3
            float r1 = (float) r1
            float r4 = (float) r0
            float r5 = r11.cuePosition
            float r4 = r4 * r5
            float r1 = r1 + r4
            float r3 = (float) r3
            float r4 = (float) r2
            float r5 = r11.cueLine
            float r4 = r4 * r5
            float r3 = r3 + r4
            float r4 = (float) r0
            float r5 = r11.cueSize
            float r4 = r4 * r5
            int r4 = java.lang.Math.round(r4)
            float r5 = r11.cueBitmapHeight
            r6 = 1
            int r6 = (r5 > r6 ? 1 : (r5 == r6 ? 0 : -1))
            if (r6 == 0) goto L30
            float r6 = (float) r2
            float r6 = r6 * r5
            int r5 = java.lang.Math.round(r6)
            goto L46
        L30:
            float r5 = (float) r4
            android.graphics.Bitmap r6 = r11.cueBitmap
            int r6 = r6.getHeight()
            float r6 = (float) r6
            android.graphics.Bitmap r7 = r11.cueBitmap
            int r7 = r7.getWidth()
            float r7 = (float) r7
            float r6 = r6 / r7
            float r5 = r5 * r6
            int r5 = java.lang.Math.round(r5)
        L46:
            int r6 = r11.cueLineAnchor
            r7 = 1
            r8 = 2
            if (r6 != r8) goto L51
            float r6 = (float) r4
        L4e:
            float r6 = r1 - r6
            goto L58
        L51:
            if (r6 != r7) goto L57
            int r6 = r4 / 2
            float r6 = (float) r6
            goto L4e
        L57:
            r6 = r1
        L58:
            int r6 = java.lang.Math.round(r6)
            int r9 = r11.cuePositionAnchor
            if (r9 != r8) goto L64
            float r7 = (float) r5
        L61:
            float r7 = r3 - r7
            goto L6b
        L64:
            if (r9 != r7) goto L6a
            int r7 = r5 / 2
            float r7 = (float) r7
            goto L61
        L6a:
            r7 = r3
        L6b:
            int r7 = java.lang.Math.round(r7)
            android.graphics.Rect r8 = new android.graphics.Rect
            int r9 = r6 + r4
            int r10 = r7 + r5
            r8.<init>(r6, r7, r9, r10)
            r11.bitmapRect = r8
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.ui.SubtitlePainter.setupBitmapLayout():void");
    }

    private void drawLayout(Canvas canvas, boolean isTextCue) {
        if (isTextCue) {
            drawTextLayout(canvas);
        } else {
            drawBitmapLayout(canvas);
        }
    }

    private void drawTextLayout(Canvas canvas) {
        StaticLayout layout = this.textLayout;
        if (layout == null) {
            return;
        }
        int saveCount = canvas.save();
        canvas.translate(this.textLeft, this.textTop);
        if (Color.alpha(this.windowColor) > 0) {
            this.paint.setColor(this.windowColor);
            canvas.drawRect(-this.textPaddingX, 0.0f, layout.getWidth() + this.textPaddingX, layout.getHeight(), this.paint);
        }
        if (Color.alpha(this.backgroundColor) > 0) {
            this.paint.setColor(this.backgroundColor);
            float previousBottom = layout.getLineTop(0);
            int lineCount = layout.getLineCount();
            for (int i = 0; i < lineCount; i++) {
                float lineTextBoundLeft = layout.getLineLeft(i);
                float lineTextBoundRight = layout.getLineRight(i);
                this.lineBounds.left = lineTextBoundLeft - this.textPaddingX;
                this.lineBounds.right = this.textPaddingX + lineTextBoundRight;
                this.lineBounds.top = previousBottom;
                this.lineBounds.bottom = layout.getLineBottom(i);
                previousBottom = this.lineBounds.bottom;
                float lineTextWidth = lineTextBoundRight - lineTextBoundLeft;
                if (lineTextWidth > 0.0f) {
                    RectF rectF = this.lineBounds;
                    float f = this.cornerRadius;
                    canvas.drawRoundRect(rectF, f, f, this.paint);
                }
            }
        }
        int i2 = this.edgeType;
        if (i2 == 1) {
            this.textPaint.setStrokeJoin(Paint.Join.ROUND);
            this.textPaint.setStrokeWidth(this.outlineWidth);
            this.textPaint.setColor(this.edgeColor);
            this.textPaint.setStyle(Paint.Style.FILL_AND_STROKE);
            layout.draw(canvas);
        } else if (i2 == 2) {
            TextPaint textPaint = this.textPaint;
            float f2 = this.shadowRadius;
            float f3 = this.shadowOffset;
            textPaint.setShadowLayer(f2, f3, f3, this.edgeColor);
        } else if (i2 == 3 || i2 == 4) {
            boolean raised = i2 == 3;
            int colorUp = raised ? -1 : this.edgeColor;
            int colorDown = raised ? this.edgeColor : -1;
            float offset = this.shadowRadius / 2.0f;
            this.textPaint.setColor(this.foregroundColor);
            this.textPaint.setStyle(Paint.Style.FILL);
            this.textPaint.setShadowLayer(this.shadowRadius, -offset, -offset, colorUp);
            layout.draw(canvas);
            this.textPaint.setShadowLayer(this.shadowRadius, offset, offset, colorDown);
        }
        this.textPaint.setColor(this.foregroundColor);
        this.textPaint.setStyle(Paint.Style.FILL);
        layout.draw(canvas);
        this.textPaint.setShadowLayer(0.0f, 0.0f, 0.0f, 0);
        canvas.restoreToCount(saveCount);
    }

    private void drawBitmapLayout(Canvas canvas) {
        canvas.drawBitmap(this.cueBitmap, (Rect) null, this.bitmapRect, (Paint) null);
    }

    private static boolean areCharSequencesEqual(CharSequence first, CharSequence second) {
        return first == second || (first != null && first.equals(second));
    }
}
