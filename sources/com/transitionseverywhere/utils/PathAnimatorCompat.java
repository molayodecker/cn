package com.transitionseverywhere.utils;

import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PointF;

/* loaded from: classes2.dex */
public class PathAnimatorCompat extends BasePointFAnimator {
    private float mPathLength;
    private PathMeasure mPathMeasure;
    private float[] mTempArray;

    private PathAnimatorCompat(Object target, PointFProperty pointFProperty) {
        super(target, pointFProperty);
        this.mTempArray = new float[2];
    }

    public static <T> PathAnimatorCompat ofPointF(T target, PointFProperty<T> property, Path path) {
        if (target == null || property == null || path == null) {
            return null;
        }
        PathAnimatorCompat animator = new PathAnimatorCompat(target, property);
        PathMeasure pathMeasure = new PathMeasure(path, false);
        animator.mPathMeasure = pathMeasure;
        animator.mPathLength = pathMeasure.getLength();
        return animator;
    }

    @Override // com.transitionseverywhere.utils.BasePointFAnimator
    protected void applyAnimatedFraction(PointF holder, float fraction) {
        if (fraction < 0.0f) {
            fraction = 0.0f;
        }
        if (fraction > 1.0f) {
            fraction = 1.0f;
        }
        this.mPathMeasure.getPosTan(this.mPathLength * fraction, this.mTempArray, null);
        float[] fArr = this.mTempArray;
        holder.set(fArr[0], fArr[1]);
    }
}
