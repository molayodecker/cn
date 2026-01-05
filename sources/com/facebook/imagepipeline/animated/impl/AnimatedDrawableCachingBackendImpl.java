package com.facebook.imagepipeline.animated.impl;

import android.app.ActivityManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import androidx.collection.SparseArrayCompat;
import bolts.Continuation;
import bolts.Task;
import com.facebook.common.executors.SerialExecutorService;
import com.facebook.common.logging.FLog;
import com.facebook.common.references.CloseableReference;
import com.facebook.common.references.ResourceReleaser;
import com.facebook.common.time.MonotonicClock;
import com.facebook.imagepipeline.animated.base.AnimatedDrawableBackend;
import com.facebook.imagepipeline.animated.base.AnimatedDrawableCachingBackend;
import com.facebook.imagepipeline.animated.base.AnimatedDrawableFrameInfo;
import com.facebook.imagepipeline.animated.base.AnimatedDrawableOptions;
import com.facebook.imagepipeline.animated.base.DelegatingAnimatedDrawableBackend;
import com.facebook.imagepipeline.animated.impl.AnimatedImageCompositor;
import com.facebook.imagepipeline.animated.util.AnimatedDrawableUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes2.dex */
public class AnimatedDrawableCachingBackendImpl extends DelegatingAnimatedDrawableBackend implements AnimatedDrawableCachingBackend {
    private static final int PREFETCH_FRAMES = 3;
    private static final Class<?> TAG = AnimatedDrawableCachingBackendImpl.class;
    private static final AtomicInteger sTotalBitmaps = new AtomicInteger();
    private final ActivityManager mActivityManager;
    private final AnimatedDrawableBackend mAnimatedDrawableBackend;
    private final AnimatedDrawableOptions mAnimatedDrawableOptions;
    private final AnimatedDrawableUtil mAnimatedDrawableUtil;
    private final AnimatedImageCompositor mAnimatedImageCompositor;
    private final double mApproxKiloBytesToHoldAllFrames;
    private final WhatToKeepCachedArray mBitmapsToKeepCached;
    private final SparseArrayCompat<CloseableReference<Bitmap>> mCachedBitmaps;
    private int mCurrentFrameIndex;
    private final SparseArrayCompat<Task<Object>> mDecodesInFlight;
    private final SerialExecutorService mExecutorService;
    private final List<Bitmap> mFreeBitmaps;
    private final double mMaximumKiloBytes;
    private final MonotonicClock mMonotonicClock;
    private final ResourceReleaser<Bitmap> mResourceReleaserForBitmaps;

    public AnimatedDrawableCachingBackendImpl(SerialExecutorService executorService, ActivityManager activityManager, AnimatedDrawableUtil animatedDrawableUtil, MonotonicClock monotonicClock, AnimatedDrawableBackend animatedDrawableBackend, AnimatedDrawableOptions options) {
        super(animatedDrawableBackend);
        this.mExecutorService = executorService;
        this.mActivityManager = activityManager;
        this.mAnimatedDrawableUtil = animatedDrawableUtil;
        this.mMonotonicClock = monotonicClock;
        this.mAnimatedDrawableBackend = animatedDrawableBackend;
        this.mAnimatedDrawableOptions = options;
        this.mMaximumKiloBytes = options.maximumBytes >= 0 ? options.maximumBytes / 1024 : getDefaultMaxBytes(activityManager) / 1024;
        this.mAnimatedImageCompositor = new AnimatedImageCompositor(animatedDrawableBackend, new AnimatedImageCompositor.Callback() { // from class: com.facebook.imagepipeline.animated.impl.AnimatedDrawableCachingBackendImpl.1
            @Override // com.facebook.imagepipeline.animated.impl.AnimatedImageCompositor.Callback
            public void onIntermediateResult(int frameNumber, Bitmap bitmap) {
                AnimatedDrawableCachingBackendImpl.this.maybeCacheBitmapDuringRender(frameNumber, bitmap);
            }

            @Override // com.facebook.imagepipeline.animated.impl.AnimatedImageCompositor.Callback
            public CloseableReference<Bitmap> getCachedBitmap(int frameNumber) {
                return AnimatedDrawableCachingBackendImpl.this.getCachedOrPredecodedFrame(frameNumber);
            }
        });
        this.mResourceReleaserForBitmaps = new ResourceReleaser<Bitmap>() { // from class: com.facebook.imagepipeline.animated.impl.AnimatedDrawableCachingBackendImpl.2
            @Override // com.facebook.common.references.ResourceReleaser
            public void release(Bitmap value) {
                AnimatedDrawableCachingBackendImpl.this.releaseBitmapInternal(value);
            }
        };
        this.mFreeBitmaps = new ArrayList();
        this.mDecodesInFlight = new SparseArrayCompat<>(10);
        this.mCachedBitmaps = new SparseArrayCompat<>(10);
        this.mBitmapsToKeepCached = new WhatToKeepCachedArray(animatedDrawableBackend.getFrameCount());
        this.mApproxKiloBytesToHoldAllFrames = ((animatedDrawableBackend.getRenderedWidth() * animatedDrawableBackend.getRenderedHeight()) / 1024) * animatedDrawableBackend.getFrameCount() * 4;
    }

    protected synchronized void finalize() throws Throwable {
        super.finalize();
        if (this.mCachedBitmaps.size() > 0) {
            FLog.d(TAG, "Finalizing with rendered bitmaps");
        }
        sTotalBitmaps.addAndGet(-this.mFreeBitmaps.size());
        this.mFreeBitmaps.clear();
    }

    private Bitmap createNewBitmap() {
        Class<?> cls = TAG;
        FLog.v(cls, "Creating new bitmap");
        AtomicInteger atomicInteger = sTotalBitmaps;
        atomicInteger.incrementAndGet();
        FLog.v(cls, "Total bitmaps: %d", Integer.valueOf(atomicInteger.get()));
        return Bitmap.createBitmap(this.mAnimatedDrawableBackend.getRenderedWidth(), this.mAnimatedDrawableBackend.getRenderedHeight(), Bitmap.Config.ARGB_8888);
    }

    @Override // com.facebook.imagepipeline.animated.base.DelegatingAnimatedDrawableBackend, com.facebook.imagepipeline.animated.base.AnimatedDrawableBackend
    public void renderFrame(int frameNumber, Canvas canvas) {
        throw new IllegalStateException();
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableCachingBackend
    public CloseableReference<Bitmap> getBitmapForFrame(int frameNumber) {
        this.mCurrentFrameIndex = frameNumber;
        CloseableReference<Bitmap> result = getBitmapForFrameInternal(frameNumber, false);
        schedulePrefetches();
        return result;
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableCachingBackend
    public CloseableReference<Bitmap> getPreviewBitmap() {
        return getAnimatedImageResult().getPreviewBitmap();
    }

    CloseableReference<Bitmap> getBitmapForFrameBlocking(int frameNumber) {
        this.mCurrentFrameIndex = frameNumber;
        CloseableReference<Bitmap> result = getBitmapForFrameInternal(frameNumber, true);
        schedulePrefetches();
        return result;
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableBackend
    public AnimatedDrawableCachingBackend forNewBounds(Rect bounds) {
        AnimatedDrawableBackend newBackend = this.mAnimatedDrawableBackend.forNewBounds(bounds);
        if (newBackend == this.mAnimatedDrawableBackend) {
            return this;
        }
        return new AnimatedDrawableCachingBackendImpl(this.mExecutorService, this.mActivityManager, this.mAnimatedDrawableUtil, this.mMonotonicClock, newBackend, this.mAnimatedDrawableOptions);
    }

    @Override // com.facebook.imagepipeline.animated.base.DelegatingAnimatedDrawableBackend, com.facebook.imagepipeline.animated.base.AnimatedDrawableBackend
    public synchronized void dropCaches() {
        this.mBitmapsToKeepCached.setAll(false);
        dropBitmapsThatShouldNotBeCached();
        for (Bitmap freeBitmap : this.mFreeBitmaps) {
            freeBitmap.recycle();
            sTotalBitmaps.decrementAndGet();
        }
        this.mFreeBitmaps.clear();
        this.mAnimatedDrawableBackend.dropCaches();
        FLog.v(TAG, "Total bitmaps: %d", Integer.valueOf(sTotalBitmaps.get()));
    }

    @Override // com.facebook.imagepipeline.animated.base.DelegatingAnimatedDrawableBackend, com.facebook.imagepipeline.animated.base.AnimatedDrawableBackend
    public int getMemoryUsage() {
        int bytes = 0;
        synchronized (this) {
            for (Bitmap bitmap : this.mFreeBitmaps) {
                bytes += this.mAnimatedDrawableUtil.getSizeOfBitmap(bitmap);
            }
            for (int i = 0; i < this.mCachedBitmaps.size(); i++) {
                CloseableReference<Bitmap> bitmapReference = this.mCachedBitmaps.valueAt(i);
                bytes += this.mAnimatedDrawableUtil.getSizeOfBitmap(bitmapReference.get());
            }
        }
        return bytes + this.mAnimatedDrawableBackend.getMemoryUsage();
    }

    @Override // com.facebook.imagepipeline.animated.base.AnimatedDrawableCachingBackend
    public void appendDebugOptionString(StringBuilder sb) {
        if (this.mAnimatedDrawableOptions.forceKeepAllFramesInMemory) {
            sb.append("Pinned To Memory");
        } else {
            if (this.mApproxKiloBytesToHoldAllFrames < this.mMaximumKiloBytes) {
                sb.append("within ");
            } else {
                sb.append("exceeds ");
            }
            this.mAnimatedDrawableUtil.appendMemoryString(sb, (int) this.mMaximumKiloBytes);
        }
        if (shouldKeepAllFramesInMemory() && this.mAnimatedDrawableOptions.allowPrefetching) {
            sb.append(" MT");
        }
    }

    private CloseableReference<Bitmap> getBitmapForFrameInternal(int frameNumber, boolean forceImmediate) {
        boolean renderedOnCallingThread = false;
        long startMs = this.mMonotonicClock.now();
        try {
            synchronized (this) {
                this.mBitmapsToKeepCached.set(frameNumber, true);
                CloseableReference<Bitmap> bitmapReference = getCachedOrPredecodedFrame(frameNumber);
                if (bitmapReference != null) {
                    long elapsedMs = this.mMonotonicClock.now() - startMs;
                    if (elapsedMs > 10) {
                        String comment = 0 != 0 ? "renderedOnCallingThread" : 0 != 0 ? "deferred" : "ok";
                        FLog.v(TAG, "obtainBitmap for frame %d took %d ms (%s)", Integer.valueOf(frameNumber), Long.valueOf(elapsedMs), comment);
                    }
                    return bitmapReference;
                }
                if (!forceImmediate) {
                    long elapsedMs2 = this.mMonotonicClock.now() - startMs;
                    if (elapsedMs2 > 10) {
                        String comment2 = 0 != 0 ? "renderedOnCallingThread" : 1 != 0 ? "deferred" : "ok";
                        FLog.v(TAG, "obtainBitmap for frame %d took %d ms (%s)", Integer.valueOf(frameNumber), Long.valueOf(elapsedMs2), comment2);
                    }
                    return null;
                }
                renderedOnCallingThread = true;
                CloseableReference<Bitmap> bitmapReference2 = obtainBitmapInternal();
                try {
                    this.mAnimatedImageCompositor.renderFrame(frameNumber, bitmapReference2.get());
                    maybeCacheRenderedBitmap(frameNumber, bitmapReference2);
                    CloseableReference<Bitmap> closeableReferenceM8clone = bitmapReference2.m8clone();
                    long elapsedMs3 = this.mMonotonicClock.now() - startMs;
                    if (elapsedMs3 > 10) {
                        String comment3 = 1 != 0 ? "renderedOnCallingThread" : 0 != 0 ? "deferred" : "ok";
                        FLog.v(TAG, "obtainBitmap for frame %d took %d ms (%s)", Integer.valueOf(frameNumber), Long.valueOf(elapsedMs3), comment3);
                    }
                    return closeableReferenceM8clone;
                } finally {
                    bitmapReference2.close();
                }
            }
        } catch (Throwable th) {
            long elapsedMs4 = this.mMonotonicClock.now() - startMs;
            if (elapsedMs4 > 10) {
                String comment4 = !renderedOnCallingThread ? 0 != 0 ? "deferred" : "ok" : "renderedOnCallingThread";
                FLog.v(TAG, "obtainBitmap for frame %d took %d ms (%s)", Integer.valueOf(frameNumber), Long.valueOf(elapsedMs4), comment4);
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void maybeCacheBitmapDuringRender(int frameNumber, Bitmap bitmap) {
        boolean cacheBitmap = false;
        synchronized (this) {
            boolean shouldCache = this.mBitmapsToKeepCached.get(frameNumber);
            if (shouldCache) {
                cacheBitmap = this.mCachedBitmaps.get(frameNumber) == null;
            }
        }
        if (cacheBitmap) {
            copyAndCacheBitmapDuringRendering(frameNumber, bitmap);
        }
    }

    private void copyAndCacheBitmapDuringRendering(int frameNumber, Bitmap sourceBitmap) {
        CloseableReference<Bitmap> destBitmapReference = obtainBitmapInternal();
        try {
            Canvas copyCanvas = new Canvas(destBitmapReference.get());
            copyCanvas.drawColor(0, PorterDuff.Mode.SRC);
            copyCanvas.drawBitmap(sourceBitmap, 0.0f, 0.0f, (Paint) null);
            maybeCacheRenderedBitmap(frameNumber, destBitmapReference);
        } finally {
            destBitmapReference.close();
        }
    }

    private CloseableReference<Bitmap> obtainBitmapInternal() {
        Bitmap bitmap;
        synchronized (this) {
            long nowNanos = System.nanoTime();
            long waitUntilNanos = TimeUnit.NANOSECONDS.convert(20L, TimeUnit.MILLISECONDS) + nowNanos;
            while (this.mFreeBitmaps.isEmpty() && nowNanos < waitUntilNanos) {
                try {
                    TimeUnit.NANOSECONDS.timedWait(this, waitUntilNanos - nowNanos);
                    nowNanos = System.nanoTime();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            }
            if (this.mFreeBitmaps.isEmpty()) {
                bitmap = createNewBitmap();
            } else {
                bitmap = this.mFreeBitmaps.remove(r4.size() - 1);
            }
        }
        return CloseableReference.of(bitmap, this.mResourceReleaserForBitmaps);
    }

    synchronized void releaseBitmapInternal(Bitmap bitmap) {
        this.mFreeBitmaps.add(bitmap);
    }

    private synchronized void schedulePrefetches() {
        AnimatedDrawableFrameInfo frameInfo = this.mAnimatedDrawableBackend.getFrameInfo(this.mCurrentFrameIndex);
        boolean keepOnePreceding = frameInfo.disposalMethod == AnimatedDrawableFrameInfo.DisposalMethod.DISPOSE_TO_PREVIOUS;
        int startFrame = Math.max(0, this.mCurrentFrameIndex - (keepOnePreceding ? 1 : 0));
        int numToPrefetch = Math.max(this.mAnimatedDrawableOptions.allowPrefetching ? 3 : 0, keepOnePreceding ? 1 : 0);
        int endFrame = (startFrame + numToPrefetch) % this.mAnimatedDrawableBackend.getFrameCount();
        cancelFuturesOutsideOfRange(startFrame, endFrame);
        if (!shouldKeepAllFramesInMemory()) {
            this.mBitmapsToKeepCached.setAll(true);
            this.mBitmapsToKeepCached.removeOutsideRange(startFrame, endFrame);
            int frameNumber = startFrame;
            while (true) {
                if (frameNumber < 0) {
                    break;
                }
                if (this.mCachedBitmaps.get(frameNumber) == null) {
                    frameNumber--;
                } else {
                    this.mBitmapsToKeepCached.set(frameNumber, true);
                    break;
                }
            }
            dropBitmapsThatShouldNotBeCached();
        }
        if (this.mAnimatedDrawableOptions.allowPrefetching) {
            doPrefetch(startFrame, numToPrefetch);
        } else {
            int i = this.mCurrentFrameIndex;
            cancelFuturesOutsideOfRange(i, i);
        }
    }

    private static int getDefaultMaxBytes(ActivityManager activityManager) {
        int memory = activityManager.getMemoryClass();
        if (memory > 32) {
            return 5242880;
        }
        return 3145728;
    }

    private boolean shouldKeepAllFramesInMemory() {
        return this.mAnimatedDrawableOptions.forceKeepAllFramesInMemory || this.mApproxKiloBytesToHoldAllFrames < this.mMaximumKiloBytes;
    }

    private synchronized void doPrefetch(int startFrame, int count) {
        for (int i = 0; i < count; i++) {
            final int frameNumber = (startFrame + i) % this.mAnimatedDrawableBackend.getFrameCount();
            boolean hasCached = hasCachedOrPredecodedFrame(frameNumber);
            Task<Object> future = this.mDecodesInFlight.get(frameNumber);
            if (!hasCached && future == null) {
                final Task<Object> newFuture = Task.call(new Callable<Object>() { // from class: com.facebook.imagepipeline.animated.impl.AnimatedDrawableCachingBackendImpl.3
                    @Override // java.util.concurrent.Callable
                    public Object call() {
                        AnimatedDrawableCachingBackendImpl.this.runPrefetch(frameNumber);
                        return null;
                    }
                }, this.mExecutorService);
                this.mDecodesInFlight.put(frameNumber, newFuture);
                newFuture.continueWith(new Continuation<Object, Object>() { // from class: com.facebook.imagepipeline.animated.impl.AnimatedDrawableCachingBackendImpl.4
                    @Override // bolts.Continuation
                    public Object then(Task<Object> task) throws Exception {
                        AnimatedDrawableCachingBackendImpl.this.onFutureFinished(newFuture, frameNumber);
                        return null;
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runPrefetch(int frameNumber) {
        synchronized (this) {
            if (this.mBitmapsToKeepCached.get(frameNumber)) {
                if (hasCachedOrPredecodedFrame(frameNumber)) {
                    return;
                }
                CloseableReference<Bitmap> preDecodedFrame = this.mAnimatedDrawableBackend.getPreDecodedFrame(frameNumber);
                try {
                    if (preDecodedFrame != null) {
                        maybeCacheRenderedBitmap(frameNumber, preDecodedFrame);
                    } else {
                        CloseableReference<Bitmap> bitmapReference = obtainBitmapInternal();
                        try {
                            this.mAnimatedImageCompositor.renderFrame(frameNumber, bitmapReference.get());
                            maybeCacheRenderedBitmap(frameNumber, bitmapReference);
                            FLog.v(TAG, "Prefetch rendered frame %d", Integer.valueOf(frameNumber));
                        } finally {
                            bitmapReference.close();
                        }
                    }
                } finally {
                    CloseableReference.closeSafely(preDecodedFrame);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void onFutureFinished(Task<?> future, int frameNumber) {
        int index = this.mDecodesInFlight.indexOfKey(frameNumber);
        if (index >= 0) {
            Task<?> futureAtIndex = (Task) this.mDecodesInFlight.valueAt(index);
            if (futureAtIndex == future) {
                this.mDecodesInFlight.removeAt(index);
                if (future.getError() != null) {
                    FLog.v(TAG, future.getError(), "Failed to render frame %d", Integer.valueOf(frameNumber));
                }
            }
        }
    }

    private synchronized void cancelFuturesOutsideOfRange(int startFrame, int endFrame) {
        int index = 0;
        while (index < this.mDecodesInFlight.size()) {
            int frameNumber = this.mDecodesInFlight.keyAt(index);
            boolean outsideRange = AnimatedDrawableUtil.isOutsideRange(startFrame, endFrame, frameNumber);
            if (outsideRange) {
                this.mDecodesInFlight.valueAt(index);
                this.mDecodesInFlight.removeAt(index);
            } else {
                index++;
            }
        }
    }

    private synchronized void dropBitmapsThatShouldNotBeCached() {
        int index = 0;
        while (index < this.mCachedBitmaps.size()) {
            int frameNumber = this.mCachedBitmaps.keyAt(index);
            boolean keepCached = this.mBitmapsToKeepCached.get(frameNumber);
            if (!keepCached) {
                CloseableReference<Bitmap> bitmapReference = this.mCachedBitmaps.valueAt(index);
                this.mCachedBitmaps.removeAt(index);
                bitmapReference.close();
            } else {
                index++;
            }
        }
    }

    private synchronized void maybeCacheRenderedBitmap(int frameNumber, CloseableReference<Bitmap> bitmapReference) {
        if (this.mBitmapsToKeepCached.get(frameNumber)) {
            int existingIndex = this.mCachedBitmaps.indexOfKey(frameNumber);
            if (existingIndex >= 0) {
                CloseableReference<Bitmap> oldReference = this.mCachedBitmaps.valueAt(existingIndex);
                oldReference.close();
                this.mCachedBitmaps.removeAt(existingIndex);
            }
            this.mCachedBitmaps.put(frameNumber, bitmapReference.m8clone());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized CloseableReference<Bitmap> getCachedOrPredecodedFrame(int frameNumber) {
        CloseableReference<Bitmap> ret;
        ret = CloseableReference.cloneOrNull(this.mCachedBitmaps.get(frameNumber));
        if (ret == null) {
            ret = this.mAnimatedDrawableBackend.getPreDecodedFrame(frameNumber);
        }
        return ret;
    }

    /* JADX WARN: Removed duplicated region for block: B:9:0x0014  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private synchronized boolean hasCachedOrPredecodedFrame(int r2) {
        /*
            r1 = this;
            monitor-enter(r1)
            androidx.collection.SparseArrayCompat<com.facebook.common.references.CloseableReference<android.graphics.Bitmap>> r0 = r1.mCachedBitmaps     // Catch: java.lang.Throwable -> L17
            java.lang.Object r0 = r0.get(r2)     // Catch: java.lang.Throwable -> L17
            if (r0 != 0) goto L14
            com.facebook.imagepipeline.animated.base.AnimatedDrawableBackend r0 = r1.mAnimatedDrawableBackend     // Catch: java.lang.Throwable -> L17
            boolean r0 = r0.hasPreDecodedFrame(r2)     // Catch: java.lang.Throwable -> L17
            if (r0 == 0) goto L12
            goto L14
        L12:
            r0 = 0
            goto L15
        L14:
            r0 = 1
        L15:
            monitor-exit(r1)
            return r0
        L17:
            r2 = move-exception
            monitor-exit(r1)
            throw r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.facebook.imagepipeline.animated.impl.AnimatedDrawableCachingBackendImpl.hasCachedOrPredecodedFrame(int):boolean");
    }

    synchronized Map<Integer, Task<?>> getDecodesInFlight() {
        Map<Integer, Task<?>> map;
        map = new HashMap<>();
        for (int i = 0; i < this.mDecodesInFlight.size(); i++) {
            map.put(Integer.valueOf(this.mDecodesInFlight.keyAt(i)), this.mDecodesInFlight.valueAt(i));
        }
        return map;
    }

    synchronized Set<Integer> getFramesCached() {
        Set<Integer> set;
        set = new HashSet<>();
        for (int i = 0; i < this.mCachedBitmaps.size(); i++) {
            set.add(Integer.valueOf(this.mCachedBitmaps.keyAt(i)));
        }
        return set;
    }
}
