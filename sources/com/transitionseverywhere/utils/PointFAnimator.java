package com.transitionseverywhere.utils;

import android.graphics.PointF;

/* loaded from: classes2.dex */
public class PointFAnimator extends BasePointFAnimator {
    private float mEndLeft;
    private float mEndTop;
    private float mStartLeft;
    private float mStartTop;

    protected PointFAnimator(Object target, PointFProperty pointFProperty) {
        super(target, pointFProperty);
    }

    public static <T> PointFAnimator ofPointF(T target, PointFProperty<T> property, float startLeft, float startTop, float endLeft, float endTop) {
        if (target == null || property == null) {
            return null;
        }
        PointFAnimator animator = new PointFAnimator(target, property);
        animator.mStartLeft = startLeft;
        animator.mStartTop = startTop;
        animator.mEndLeft = endLeft;
        animator.mEndTop = endTop;
        return animator;
    }

    @Override // com.transitionseverywhere.utils.BasePointFAnimator
    protected void applyAnimatedFraction(PointF holder, float fraction) {
        holder.x = interpolate(fraction, this.mStartLeft, this.mEndLeft);
        holder.y = interpolate(fraction, this.mStartTop, this.mEndTop);
    }

    protected static float interpolate(float fraction, float startValue, float endValue) {
        float diff = endValue - startValue;
        return (diff * fraction) + startValue;
    }
}
