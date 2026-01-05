package com.transitionseverywhere;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.util.Property;
import android.view.View;
import android.view.ViewGroup;
import com.transitionseverywhere.Transition;
import com.transitionseverywhere.utils.AnimatorUtils;

/* loaded from: classes2.dex */
public class Fade extends Visibility {
    public static final int IN = 1;
    public static final int OUT = 2;
    static final String PROPNAME_ALPHA = "fade:alpha";

    public Fade() {
    }

    public Fade(int fadingMode) {
        setMode(fadingMode);
    }

    public Fade(Context context, AttributeSet attrs) {
        super(context, attrs);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.Fade);
        int fadingMode = a.getInt(R.styleable.Fade_fadingMode, getMode());
        a.recycle();
        setMode(fadingMode);
    }

    @Override // com.transitionseverywhere.Visibility, com.transitionseverywhere.Transition
    public void captureStartValues(TransitionValues transitionValues) {
        super.captureStartValues(transitionValues);
        if (transitionValues.view != null) {
            transitionValues.values.put(PROPNAME_ALPHA, Float.valueOf(transitionValues.view.getAlpha()));
        }
    }

    private Animator createAnimation(final View view, float startAlpha, float endAlpha, TransitionValues values) {
        final float curAlpha = view.getAlpha();
        float startAlpha2 = startAlpha * curAlpha;
        float endAlpha2 = endAlpha * curAlpha;
        if (values != null && values.values.containsKey(PROPNAME_ALPHA)) {
            float savedAlpha = ((Float) values.values.get(PROPNAME_ALPHA)).floatValue();
            if (savedAlpha != curAlpha) {
                startAlpha2 = savedAlpha;
            }
        }
        view.setAlpha(startAlpha2);
        ObjectAnimator anim = ObjectAnimator.ofFloat(view, (Property<View, Float>) View.ALPHA, endAlpha2);
        FadeAnimatorListener listener = new FadeAnimatorListener(view, curAlpha);
        anim.addListener(listener);
        addListener(new Transition.TransitionListenerAdapter() { // from class: com.transitionseverywhere.Fade.1
            @Override // com.transitionseverywhere.Transition.TransitionListenerAdapter, com.transitionseverywhere.Transition.TransitionListener
            public void onTransitionEnd(Transition transition) {
                view.setAlpha(curAlpha);
            }
        });
        return anim;
    }

    @Override // com.transitionseverywhere.Visibility
    public Animator onAppear(ViewGroup sceneRoot, View view, TransitionValues startValues, TransitionValues endValues) {
        return createAnimation(view, 0.0f, 1.0f, startValues);
    }

    @Override // com.transitionseverywhere.Visibility
    public Animator onDisappear(ViewGroup sceneRoot, View view, TransitionValues startValues, TransitionValues endValues) {
        return createAnimation(view, 1.0f, 0.0f, startValues);
    }

    private static class FadeAnimatorListener extends AnimatorListenerAdapter {
        private float mEndListenerAlpha;
        private boolean mLayerTypeChanged = false;
        private final View mView;

        public FadeAnimatorListener(View view, float endListenerAlpha) {
            this.mView = view;
            this.mEndListenerAlpha = endListenerAlpha;
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationStart(Animator animator) {
            if (AnimatorUtils.hasOverlappingRendering(this.mView) && this.mView.getLayerType() == 0) {
                this.mLayerTypeChanged = true;
                this.mView.setLayerType(2, null);
            }
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            this.mView.setAlpha(this.mEndListenerAlpha);
            if (this.mLayerTypeChanged) {
                this.mView.setLayerType(0, null);
            }
        }
    }
}
