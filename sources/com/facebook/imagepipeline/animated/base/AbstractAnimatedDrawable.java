package com.facebook.imagepipeline.animated.base;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import com.facebook.common.logging.FLog;
import com.facebook.common.references.CloseableReference;
import com.facebook.common.time.MonotonicClock;
import com.facebook.drawable.base.DrawableWithCaches;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/* loaded from: classes2.dex */
public abstract class AbstractAnimatedDrawable extends Drawable implements Animatable, DrawableWithCaches {
    private static final int NO_FRAME = -1;
    private static final int POLL_FOR_RENDERED_FRAME_MS = 5;
    private static final Class<?> TAG = AnimatedDrawable.class;
    private static final long WATCH_DOG_TIMER_MIN_TIMEOUT_MS = 1000;
    private static final long WATCH_DOG_TIMER_POLL_INTERVAL_MS = 2000;
    private AnimatedDrawableCachingBackend mAnimatedDrawableBackend;
    private final AnimatedDrawableDiagnostics mAnimatedDrawableDiagnostics;
    private boolean mApplyTransformation;
    private final int mDurationMs;
    private final int mFrameCount;
    private boolean mHaveWatchdogScheduled;
    private boolean mInvalidateTaskScheduled;
    private boolean mIsRunning;
    private CloseableReference<Bitmap> mLastDrawnFrame;
    private volatile String mLogId;
    private final MonotonicClock mMonotonicClock;
    private int mPendingRenderedFrameMonotonicNumber;
    private int mPendingRenderedFrameNumber;
    private final ScheduledExecutorService mScheduledExecutorServiceForUiThread;
    private int mScheduledFrameMonotonicNumber;
    private int mScheduledFrameNumber;
    private long mStartTimeMs;
    private final int mTotalLoops;
    private final Paint mTransparentPaint;
    private boolean mWaitingForDraw;
    private final Paint mPaint = new Paint(6);
    private final Rect mDstRect = new Rect();
    private int mLastDrawnFrameNumber = -1;
    private int mLastDrawnFrameMonotonicNumber = -1;
    private long mLastInvalidateTimeMs = -1;
    private float mSx = 1.0f;
    private float mSy = 1.0f;
    private long mNextFrameTaskMs = -1;
    private final Runnable mStartTask = new Runnable() { // from class: com.facebook.imagepipeline.animated.base.AbstractAnimatedDrawable.1
        @Override // java.lang.Runnable
        public void run() {
            AbstractAnimatedDrawable.this.onStart();
        }
    };
    private final Runnable mNextFrameTask = new Runnable() { // from class: com.facebook.imagepipeline.animated.base.AbstractAnimatedDrawable.2
        @Override // java.lang.Runnable
        public void run() {
            FLog.v((Class<?>) AbstractAnimatedDrawable.TAG, "(%s) Next Frame Task", AbstractAnimatedDrawable.this.mLogId);
            AbstractAnimatedDrawable.this.onNextFrame();
        }
    };
    private final Runnable mInvalidateTask = new Runnable() { // from class: com.facebook.imagepipeline.animated.base.AbstractAnimatedDrawable.3
        @Override // java.lang.Runnable
        public void run() {
            FLog.v((Class<?>) AbstractAnimatedDrawable.TAG, "(%s) Invalidate Task", AbstractAnimatedDrawable.this.mLogId);
            AbstractAnimatedDrawable.this.mInvalidateTaskScheduled = false;
            AbstractAnimatedDrawable.this.doInvalidateSelf();
        }
    };
    private final Runnable mWatchdogTask = new Runnable() { // from class: com.facebook.imagepipeline.animated.base.AbstractAnimatedDrawable.4
        @Override // java.lang.Runnable
        public void run() {
            FLog.v((Class<?>) AbstractAnimatedDrawable.TAG, "(%s) Watchdog Task", AbstractAnimatedDrawable.this.mLogId);
            AbstractAnimatedDrawable.this.doWatchdogCheck();
        }
    };

    public AbstractAnimatedDrawable(ScheduledExecutorService scheduledExecutorServiceForUiThread, AnimatedDrawableCachingBackend animatedDrawableBackend, AnimatedDrawableDiagnostics animatedDrawableDiagnostics, MonotonicClock monotonicClock) {
        this.mScheduledExecutorServiceForUiThread = scheduledExecutorServiceForUiThread;
        this.mAnimatedDrawableBackend = animatedDrawableBackend;
        this.mAnimatedDrawableDiagnostics = animatedDrawableDiagnostics;
        this.mMonotonicClock = monotonicClock;
        this.mDurationMs = animatedDrawableBackend.getDurationMs();
        this.mFrameCount = this.mAnimatedDrawableBackend.getFrameCount();
        animatedDrawableDiagnostics.setBackend(this.mAnimatedDrawableBackend);
        this.mTotalLoops = this.mAnimatedDrawableBackend.getLoopCount();
        Paint paint = new Paint();
        this.mTransparentPaint = paint;
        paint.setColor(0);
        paint.setStyle(Paint.Style.FILL);
        resetToPreviewFrame();
    }

    private void resetToPreviewFrame() {
        int frameForPreview = this.mAnimatedDrawableBackend.getFrameForPreview();
        this.mScheduledFrameNumber = frameForPreview;
        this.mScheduledFrameMonotonicNumber = frameForPreview;
        this.mPendingRenderedFrameNumber = -1;
        this.mPendingRenderedFrameMonotonicNumber = -1;
    }

    protected void finalize() throws Throwable {
        super.finalize();
        CloseableReference<Bitmap> closeableReference = this.mLastDrawnFrame;
        if (closeableReference != null) {
            closeableReference.close();
            this.mLastDrawnFrame = null;
        }
    }

    public void setLogId(String logId) {
        this.mLogId = logId;
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicWidth() {
        return this.mAnimatedDrawableBackend.getWidth();
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicHeight() {
        return this.mAnimatedDrawableBackend.getHeight();
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
        this.mPaint.setAlpha(alpha);
        doInvalidateSelf();
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter cf) {
        this.mPaint.setColorFilter(cf);
        doInvalidateSelf();
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    @Override // android.graphics.drawable.Drawable
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        this.mApplyTransformation = true;
        CloseableReference<Bitmap> closeableReference = this.mLastDrawnFrame;
        if (closeableReference != null) {
            closeableReference.close();
            this.mLastDrawnFrame = null;
        }
        this.mLastDrawnFrameNumber = -1;
        this.mLastDrawnFrameMonotonicNumber = -1;
        this.mAnimatedDrawableBackend.dropCaches();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onStart() {
        if (!this.mIsRunning) {
            return;
        }
        this.mAnimatedDrawableDiagnostics.onStartMethodBegin();
        try {
            long jNow = this.mMonotonicClock.now();
            this.mStartTimeMs = jNow;
            this.mScheduledFrameNumber = 0;
            this.mScheduledFrameMonotonicNumber = 0;
            long nextFrameMs = jNow + this.mAnimatedDrawableBackend.getDurationMsForFrame(0);
            scheduleSelf(this.mNextFrameTask, nextFrameMs);
            this.mNextFrameTaskMs = nextFrameMs;
            doInvalidateSelf();
        } finally {
            this.mAnimatedDrawableDiagnostics.onStartMethodEnd();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onNextFrame() {
        this.mNextFrameTaskMs = -1L;
        if (!this.mIsRunning || this.mDurationMs == 0) {
            return;
        }
        this.mAnimatedDrawableDiagnostics.onNextFrameMethodBegin();
        try {
            computeAndScheduleNextFrame(true);
        } finally {
            this.mAnimatedDrawableDiagnostics.onNextFrameMethodEnd();
        }
    }

    private void computeAndScheduleNextFrame(boolean scheduleNextFrame) {
        if (this.mDurationMs == 0) {
            return;
        }
        long nowMs = this.mMonotonicClock.now();
        long j = this.mStartTimeMs;
        int i = this.mDurationMs;
        int loops = (int) ((nowMs - j) / i);
        int i2 = this.mTotalLoops;
        if (i2 > 0 && loops >= i2) {
            return;
        }
        int timestampMs = (int) ((nowMs - j) % i);
        int newCurrentFrameNumber = this.mAnimatedDrawableBackend.getFrameForTimestampMs(timestampMs);
        boolean changed = this.mScheduledFrameNumber != newCurrentFrameNumber;
        this.mScheduledFrameNumber = newCurrentFrameNumber;
        this.mScheduledFrameMonotonicNumber = (this.mFrameCount * loops) + newCurrentFrameNumber;
        if (!scheduleNextFrame) {
            return;
        }
        if (changed) {
            doInvalidateSelf();
            return;
        }
        int durationMs = (this.mAnimatedDrawableBackend.getTimestampMsForFrame(newCurrentFrameNumber) + this.mAnimatedDrawableBackend.getDurationMsForFrame(this.mScheduledFrameNumber)) - timestampMs;
        int nextFrame = (this.mScheduledFrameNumber + 1) % this.mFrameCount;
        long nextFrameMs = durationMs + nowMs;
        long j2 = this.mNextFrameTaskMs;
        if (j2 == -1 || j2 > nextFrameMs) {
            FLog.v(TAG, "(%s) Next frame (%d) in %d ms", this.mLogId, Integer.valueOf(nextFrame), Integer.valueOf(durationMs));
            unscheduleSelf(this.mNextFrameTask);
            scheduleSelf(this.mNextFrameTask, nextFrameMs);
            this.mNextFrameTaskMs = nextFrameMs;
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        CloseableReference<Bitmap> previewBitmapReference;
        CloseableReference<Bitmap> closeableReference;
        this.mAnimatedDrawableDiagnostics.onDrawMethodBegin();
        try {
            this.mWaitingForDraw = false;
            if (this.mIsRunning && !this.mHaveWatchdogScheduled) {
                this.mScheduledExecutorServiceForUiThread.schedule(this.mWatchdogTask, 2000L, TimeUnit.MILLISECONDS);
                this.mHaveWatchdogScheduled = true;
            }
            if (this.mApplyTransformation) {
                this.mDstRect.set(getBounds());
                if (!this.mDstRect.isEmpty()) {
                    AnimatedDrawableCachingBackend newBackend = this.mAnimatedDrawableBackend.forNewBounds(this.mDstRect);
                    AnimatedDrawableCachingBackend animatedDrawableCachingBackend = this.mAnimatedDrawableBackend;
                    if (newBackend != animatedDrawableCachingBackend) {
                        animatedDrawableCachingBackend.dropCaches();
                        this.mAnimatedDrawableBackend = newBackend;
                        this.mAnimatedDrawableDiagnostics.setBackend(newBackend);
                    }
                    this.mSx = this.mDstRect.width() / this.mAnimatedDrawableBackend.getRenderedWidth();
                    this.mSy = this.mDstRect.height() / this.mAnimatedDrawableBackend.getRenderedHeight();
                    this.mApplyTransformation = false;
                }
            }
            if (this.mDstRect.isEmpty()) {
                return;
            }
            canvas.save();
            canvas.scale(this.mSx, this.mSy);
            boolean didDrawFrame = false;
            int i = this.mPendingRenderedFrameNumber;
            if (i != -1) {
                boolean rendered = renderFrame(canvas, i, this.mPendingRenderedFrameMonotonicNumber);
                didDrawFrame = false | rendered;
                if (rendered) {
                    FLog.v(TAG, "(%s) Rendered pending frame %d", this.mLogId, Integer.valueOf(this.mPendingRenderedFrameNumber));
                    this.mPendingRenderedFrameNumber = -1;
                    this.mPendingRenderedFrameMonotonicNumber = -1;
                } else {
                    FLog.v(TAG, "(%s) Trying again later for pending %d", this.mLogId, Integer.valueOf(this.mPendingRenderedFrameNumber));
                    scheduleInvalidatePoll();
                }
            }
            if (this.mPendingRenderedFrameNumber == -1) {
                if (this.mIsRunning) {
                    computeAndScheduleNextFrame(false);
                }
                boolean rendered2 = renderFrame(canvas, this.mScheduledFrameNumber, this.mScheduledFrameMonotonicNumber);
                didDrawFrame |= rendered2;
                if (rendered2) {
                    FLog.v(TAG, "(%s) Rendered current frame %d", this.mLogId, Integer.valueOf(this.mScheduledFrameNumber));
                    if (this.mIsRunning) {
                        computeAndScheduleNextFrame(true);
                    }
                } else {
                    FLog.v(TAG, "(%s) Trying again later for current %d", this.mLogId, Integer.valueOf(this.mScheduledFrameNumber));
                    this.mPendingRenderedFrameNumber = this.mScheduledFrameNumber;
                    this.mPendingRenderedFrameMonotonicNumber = this.mScheduledFrameMonotonicNumber;
                    scheduleInvalidatePoll();
                }
            }
            if (!didDrawFrame && (closeableReference = this.mLastDrawnFrame) != null) {
                canvas.drawBitmap(closeableReference.get(), 0.0f, 0.0f, this.mPaint);
                didDrawFrame = true;
                FLog.v(TAG, "(%s) Rendered last known frame %d", this.mLogId, Integer.valueOf(this.mLastDrawnFrameNumber));
            }
            if (!didDrawFrame && (previewBitmapReference = this.mAnimatedDrawableBackend.getPreviewBitmap()) != null) {
                canvas.drawBitmap(previewBitmapReference.get(), 0.0f, 0.0f, this.mPaint);
                previewBitmapReference.close();
                FLog.v(TAG, "(%s) Rendered preview frame", this.mLogId);
                didDrawFrame = true;
            }
            if (!didDrawFrame) {
                canvas.drawRect(0.0f, 0.0f, this.mDstRect.width(), this.mDstRect.height(), this.mTransparentPaint);
                FLog.v(TAG, "(%s) Failed to draw a frame", this.mLogId);
            }
            canvas.restore();
            this.mAnimatedDrawableDiagnostics.drawDebugOverlay(canvas, this.mDstRect);
        } finally {
            this.mAnimatedDrawableDiagnostics.onDrawMethodEnd();
        }
    }

    private void scheduleInvalidatePoll() {
        if (this.mInvalidateTaskScheduled) {
            return;
        }
        this.mInvalidateTaskScheduled = true;
        scheduleSelf(this.mInvalidateTask, 5L);
    }

    public boolean didLastDrawRender() {
        return this.mLastDrawnFrame != null;
    }

    private boolean renderFrame(Canvas canvas, int frameNumber, int frameMonotonicNumber) {
        int i;
        CloseableReference<Bitmap> bitmapReference = this.mAnimatedDrawableBackend.getBitmapForFrame(frameNumber);
        if (bitmapReference != null) {
            canvas.drawBitmap(bitmapReference.get(), 0.0f, 0.0f, this.mPaint);
            CloseableReference<Bitmap> closeableReference = this.mLastDrawnFrame;
            if (closeableReference != null) {
                closeableReference.close();
            }
            if (this.mIsRunning && frameMonotonicNumber > (i = this.mLastDrawnFrameMonotonicNumber)) {
                int droppedFrames = (frameMonotonicNumber - i) - 1;
                this.mAnimatedDrawableDiagnostics.incrementDrawnFrames(1);
                this.mAnimatedDrawableDiagnostics.incrementDroppedFrames(droppedFrames);
                if (droppedFrames > 0) {
                    FLog.v(TAG, "(%s) Dropped %d frames", this.mLogId, Integer.valueOf(droppedFrames));
                }
            }
            this.mLastDrawnFrame = bitmapReference;
            this.mLastDrawnFrameNumber = frameNumber;
            this.mLastDrawnFrameMonotonicNumber = frameMonotonicNumber;
            FLog.v(TAG, "(%s) Drew frame %d", this.mLogId, Integer.valueOf(frameNumber));
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doWatchdogCheck() {
        boolean hasNotAdvancedFrameWithinTimeout = false;
        this.mHaveWatchdogScheduled = false;
        if (!this.mIsRunning) {
            return;
        }
        long now = this.mMonotonicClock.now();
        boolean hasNotDrawnWithinTimeout = this.mWaitingForDraw && now - this.mLastInvalidateTimeMs > 1000;
        long j = this.mNextFrameTaskMs;
        if (j != -1 && now - j > 1000) {
            hasNotAdvancedFrameWithinTimeout = true;
        }
        if (hasNotDrawnWithinTimeout || hasNotAdvancedFrameWithinTimeout) {
            dropCaches();
            doInvalidateSelf();
        } else {
            this.mScheduledExecutorServiceForUiThread.schedule(this.mWatchdogTask, 2000L, TimeUnit.MILLISECONDS);
            this.mHaveWatchdogScheduled = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doInvalidateSelf() {
        this.mWaitingForDraw = true;
        this.mLastInvalidateTimeMs = this.mMonotonicClock.now();
        invalidateSelf();
    }

    boolean isWaitingForDraw() {
        return this.mWaitingForDraw;
    }

    boolean isWaitingForNextFrame() {
        return this.mNextFrameTaskMs != -1;
    }

    int getScheduledFrameNumber() {
        return this.mScheduledFrameNumber;
    }

    @Override // android.graphics.drawable.Animatable
    public void start() {
        if (this.mDurationMs == 0 || this.mFrameCount <= 1) {
            return;
        }
        this.mIsRunning = true;
        scheduleSelf(this.mStartTask, this.mMonotonicClock.now());
    }

    @Override // android.graphics.drawable.Animatable
    public void stop() {
        this.mIsRunning = false;
    }

    @Override // android.graphics.drawable.Animatable
    public boolean isRunning() {
        return this.mIsRunning;
    }

    @Override // android.graphics.drawable.Drawable
    protected boolean onLevelChange(int level) {
        int frame;
        if (this.mIsRunning || (frame = this.mAnimatedDrawableBackend.getFrameForTimestampMs(level)) == this.mScheduledFrameNumber) {
            return false;
        }
        try {
            this.mScheduledFrameNumber = frame;
            this.mScheduledFrameMonotonicNumber = frame;
            doInvalidateSelf();
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    @Override // com.facebook.drawable.base.DrawableWithCaches
    public void dropCaches() {
        FLog.v(TAG, "(%s) Dropping caches", this.mLogId);
        CloseableReference<Bitmap> closeableReference = this.mLastDrawnFrame;
        if (closeableReference != null) {
            closeableReference.close();
            this.mLastDrawnFrame = null;
            this.mLastDrawnFrameNumber = -1;
            this.mLastDrawnFrameMonotonicNumber = -1;
        }
        this.mAnimatedDrawableBackend.dropCaches();
    }

    protected int getDuration() {
        return this.mDurationMs;
    }

    protected AnimatedDrawableCachingBackend getAnimatedDrawableBackend() {
        return this.mAnimatedDrawableBackend;
    }
}
