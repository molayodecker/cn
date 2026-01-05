package com.facebook.imagepipeline.image;

import android.graphics.Bitmap;
import com.facebook.common.internal.Preconditions;
import com.facebook.common.references.CloseableReference;
import com.facebook.common.references.ResourceReleaser;
import com.facebook.imageutils.BitmapUtil;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class CloseableAnimatedBitmap extends CloseableBitmap {
    private List<CloseableReference<Bitmap>> mBitmapReferences;
    private volatile List<Bitmap> mBitmaps;
    private volatile List<Integer> mDurations;

    public CloseableAnimatedBitmap(List<CloseableReference<Bitmap>> bitmapReferences, List<Integer> durations) {
        Preconditions.checkNotNull(bitmapReferences);
        Preconditions.checkState(bitmapReferences.size() >= 1, "Need at least 1 frame!");
        this.mBitmapReferences = new ArrayList();
        this.mBitmaps = new ArrayList();
        for (CloseableReference<Bitmap> bitmapReference : bitmapReferences) {
            this.mBitmapReferences.add(bitmapReference.m8clone());
            this.mBitmaps.add(bitmapReference.get());
        }
        this.mDurations = (List) Preconditions.checkNotNull(durations);
        Preconditions.checkState(this.mDurations.size() == this.mBitmaps.size(), "Arrays length mismatch!");
    }

    public CloseableAnimatedBitmap(List<Bitmap> bitmaps, List<Integer> durations, ResourceReleaser<Bitmap> resourceReleaser) {
        Preconditions.checkNotNull(bitmaps);
        Preconditions.checkState(bitmaps.size() >= 1, "Need at least 1 frame!");
        this.mBitmaps = new ArrayList();
        this.mBitmapReferences = new ArrayList();
        for (Bitmap bitmap : bitmaps) {
            this.mBitmapReferences.add(CloseableReference.of(bitmap, resourceReleaser));
            this.mBitmaps.add(bitmap);
        }
        this.mDurations = (List) Preconditions.checkNotNull(durations);
        Preconditions.checkState(this.mDurations.size() == this.mBitmaps.size(), "Arrays length mismatch!");
    }

    @Override // com.facebook.imagepipeline.image.CloseableImage, java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        synchronized (this) {
            List<CloseableReference<Bitmap>> bitmapReferences = this.mBitmapReferences;
            if (bitmapReferences == null) {
                return;
            }
            this.mBitmapReferences = null;
            this.mBitmaps = null;
            this.mDurations = null;
            CloseableReference.closeSafely(bitmapReferences);
        }
    }

    @Override // com.facebook.imagepipeline.image.CloseableImage
    public synchronized boolean isClosed() {
        return this.mBitmaps == null;
    }

    public List<Bitmap> getBitmaps() {
        return this.mBitmaps;
    }

    public List<Integer> getDurations() {
        return this.mDurations;
    }

    @Override // com.facebook.imagepipeline.image.CloseableBitmap
    public Bitmap getUnderlyingBitmap() {
        List<Bitmap> bitmaps = this.mBitmaps;
        if (bitmaps != null) {
            return bitmaps.get(0);
        }
        return null;
    }

    @Override // com.facebook.imagepipeline.image.CloseableImage
    public int getSizeInBytes() {
        List<Bitmap> bitmaps = this.mBitmaps;
        if (bitmaps == null || bitmaps.size() == 0) {
            return 0;
        }
        return BitmapUtil.getSizeInBytes(bitmaps.get(0)) * bitmaps.size();
    }

    @Override // com.facebook.imagepipeline.image.ImageInfo
    public int getWidth() {
        List<Bitmap> bitmaps = this.mBitmaps;
        if (bitmaps == null) {
            return 0;
        }
        return bitmaps.get(0).getWidth();
    }

    @Override // com.facebook.imagepipeline.image.ImageInfo
    public int getHeight() {
        List<Bitmap> bitmaps = this.mBitmaps;
        if (bitmaps == null) {
            return 0;
        }
        return bitmaps.get(0).getHeight();
    }
}
