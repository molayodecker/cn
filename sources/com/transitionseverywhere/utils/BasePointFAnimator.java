package com.transitionseverywhere.utils;

import android.animation.ValueAnimator;
import android.graphics.PointF;
import java.lang.ref.WeakReference;

/* loaded from: classes2.dex */
public abstract class BasePointFAnimator extends ValueAnimator implements ValueAnimator.AnimatorUpdateListener {
    private PointFProperty mPointFProperty;
    private WeakReference mTarget;
    private PointF mTempPointF = new PointF();

    protected abstract void applyAnimatedFraction(PointF pointF, float f);

    protected BasePointFAnimator(Object target, PointFProperty pointFProperty) {
        this.mTarget = new WeakReference(target);
        this.mPointFProperty = pointFProperty;
        setFloatValues(0.0f, 1.0f);
        addUpdateListener(this);
    }

    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
    public void onAnimationUpdate(ValueAnimator animation) {
        Object target = this.mTarget.get();
        if (target == null) {
            cancel();
        } else {
            applyAnimatedFraction(this.mTempPointF, animation.getAnimatedFraction());
            this.mPointFProperty.set(target, this.mTempPointF);
        }
    }
}
