package com.facebook.imagepipeline.animated.impl;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.SystemClock;
import android.text.TextPaint;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import com.facebook.common.logging.FLog;
import com.facebook.imagepipeline.animated.base.AnimatedDrawableCachingBackend;
import com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics;
import com.facebook.imagepipeline.animated.util.AnimatedDrawableUtil;

/* loaded from: classes2.dex */
public class AnimatedDrawableDiagnosticsImpl implements AnimatedDrawableDiagnostics {
    private static final Class<?> TAG = AnimatedDrawableDiagnostics.class;
    private AnimatedDrawableCachingBackend mAnimatedDrawableBackend;
    private final AnimatedDrawableUtil mAnimatedDrawableUtil;
    private final TextPaint mDebugTextPaint;
    private final DisplayMetrics mDisplayMetrics;
    private long mLastTimeStamp;
    private final RollingStat mDroppedFramesStat = new RollingStat();
    private final RollingStat mDrawnFrames = new RollingStat();
    private final StringBuilder sbTemp = new StringBuilder();

    public AnimatedDrawableDiagnosticsImpl(AnimatedDrawableUtil animatedDrawableUtil, DisplayMetrics displayMetrics) {
        this.mAnimatedDrawableUtil = animatedDrawableUtil;
        this.mDisplayMetrics = displayMetrics;
        TextPaint textPaint = new TextPaint();
        this.mDebugTextPaint = textPaint;
        textPaint.setColor(-16776961);
        textPaint.setTextSize(convertDpToPx(14));
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void setBackend(AnimatedDrawableCachingBackend animatedDrawableBackend) {
        this.mAnimatedDrawableBackend = animatedDrawableBackend;
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void onStartMethodBegin() {
        this.mLastTimeStamp = SystemClock.uptimeMillis();
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void onStartMethodEnd() {
        long elapsedMs = SystemClock.uptimeMillis() - this.mLastTimeStamp;
        if (elapsedMs > 3) {
            FLog.v(TAG, "onStart took %d", Long.valueOf(elapsedMs));
        }
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void onNextFrameMethodBegin() {
        this.mLastTimeStamp = SystemClock.uptimeMillis();
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void onNextFrameMethodEnd() {
        long elapsedMs = SystemClock.uptimeMillis() - this.mLastTimeStamp;
        if (elapsedMs > 3) {
            FLog.v(TAG, "onNextFrame took %d", Long.valueOf(elapsedMs));
        }
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void incrementDroppedFrames(int droppedFrames) {
        this.mDroppedFramesStat.incrementStats(droppedFrames);
        if (droppedFrames > 0) {
            FLog.v(TAG, "Dropped %d frames", Integer.valueOf(droppedFrames));
        }
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void incrementDrawnFrames(int drawnFrames) {
        this.mDrawnFrames.incrementStats(drawnFrames);
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void onDrawMethodBegin() {
        this.mLastTimeStamp = SystemClock.uptimeMillis();
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void onDrawMethodEnd() {
        long elapsedMs = SystemClock.uptimeMillis() - this.mLastTimeStamp;
        FLog.v(TAG, "draw took %d", Long.valueOf(elapsedMs));
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableDiagnostics
    public void drawDebugOverlay(Canvas canvas, Rect destRect) {
        int droppedFrame10 = this.mDroppedFramesStat.getSum(10);
        int drawnFrames10 = this.mDrawnFrames.getSum(10);
        int totalFrames = drawnFrames10 + droppedFrame10;
        int leftMargin = convertDpToPx(10);
        int x = leftMargin;
        int y = convertDpToPx(20);
        int spacingBetweenTextPx = convertDpToPx(5);
        if (totalFrames > 0) {
            int percentage = (drawnFrames10 * 100) / totalFrames;
            this.sbTemp.setLength(0);
            this.sbTemp.append(percentage);
            this.sbTemp.append("%");
            StringBuilder sb = this.sbTemp;
            canvas.drawText(sb, 0, sb.length(), x, y, this.mDebugTextPaint);
            TextPaint textPaint = this.mDebugTextPaint;
            StringBuilder sb2 = this.sbTemp;
            x = ((int) (x + textPaint.measureText(sb2, 0, sb2.length()))) + spacingBetweenTextPx;
        }
        int bytesUsed = this.mAnimatedDrawableBackend.getMemoryUsage();
        this.sbTemp.setLength(0);
        this.mAnimatedDrawableUtil.appendMemoryString(this.sbTemp, bytesUsed);
        TextPaint textPaint2 = this.mDebugTextPaint;
        StringBuilder sb3 = this.sbTemp;
        float textWidth = textPaint2.measureText(sb3, 0, sb3.length());
        if (x + textWidth > destRect.width()) {
            x = leftMargin;
            y = (int) (y + this.mDebugTextPaint.getTextSize() + spacingBetweenTextPx);
        }
        StringBuilder sb4 = this.sbTemp;
        canvas.drawText(sb4, 0, sb4.length(), x, y, this.mDebugTextPaint);
        int x2 = ((int) (x + textWidth)) + spacingBetweenTextPx;
        this.sbTemp.setLength(0);
        this.mAnimatedDrawableBackend.appendDebugOptionString(this.sbTemp);
        TextPaint textPaint3 = this.mDebugTextPaint;
        StringBuilder sb5 = this.sbTemp;
        if (x2 + textPaint3.measureText(sb5, 0, sb5.length()) > destRect.width()) {
            x2 = leftMargin;
            y = (int) (y + this.mDebugTextPaint.getTextSize() + spacingBetweenTextPx);
        }
        StringBuilder sb6 = this.sbTemp;
        canvas.drawText(sb6, 0, sb6.length(), x2, y, this.mDebugTextPaint);
    }

    private int convertDpToPx(int dips) {
        return (int) TypedValue.applyDimension(1, dips, this.mDisplayMetrics);
    }
}
