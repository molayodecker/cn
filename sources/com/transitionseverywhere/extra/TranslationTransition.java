package com.transitionseverywhere.extra;

import android.animation.Animator;
import android.content.Context;
import android.graphics.PointF;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import com.transitionseverywhere.Transition;
import com.transitionseverywhere.TransitionValues;
import com.transitionseverywhere.utils.AnimatorUtils;
import com.transitionseverywhere.utils.PointFProperty;

/* loaded from: classes2.dex */
public class TranslationTransition extends Transition {
    private static final PointFProperty<View> TRANSLATION_PROPERTY;
    private static final String TRANSLATION_X = "TranslationTransition:translationX";
    private static final String TRANSLATION_Y = "TranslationTransition:translationY";

    static {
        if (Build.VERSION.SDK_INT >= 14) {
            TRANSLATION_PROPERTY = new PointFProperty<View>() { // from class: com.transitionseverywhere.extra.TranslationTransition.1
                @Override // android.util.Property
                public void set(View object, PointF value) {
                    object.setTranslationX(value.x);
                    object.setTranslationY(value.y);
                }

                @Override // com.transitionseverywhere.utils.PointFProperty, android.util.Property
                public PointF get(View object) {
                    return new PointF(object.getTranslationX(), object.getTranslationY());
                }
            };
        } else {
            TRANSLATION_PROPERTY = null;
        }
    }

    public TranslationTransition() {
    }

    public TranslationTransition(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    private void captureValues(TransitionValues transitionValues) {
        if (transitionValues.view != null) {
            transitionValues.values.put(TRANSLATION_X, Float.valueOf(transitionValues.view.getTranslationX()));
            transitionValues.values.put(TRANSLATION_Y, Float.valueOf(transitionValues.view.getTranslationY()));
        }
    }

    @Override // com.transitionseverywhere.Transition
    public void captureStartValues(TransitionValues transitionValues) {
        captureValues(transitionValues);
    }

    @Override // com.transitionseverywhere.Transition
    public void captureEndValues(TransitionValues transitionValues) {
        captureValues(transitionValues);
    }

    @Override // com.transitionseverywhere.Transition
    public Animator createAnimator(ViewGroup sceneRoot, TransitionValues startValues, TransitionValues endValues) {
        PointFProperty<View> pointFProperty;
        if (startValues != null && endValues != null && (pointFProperty = TRANSLATION_PROPERTY) != null) {
            return AnimatorUtils.ofPointF(endValues.view, pointFProperty, getPathMotion(), ((Float) startValues.values.get(TRANSLATION_X)).floatValue(), ((Float) startValues.values.get(TRANSLATION_Y)).floatValue(), ((Float) endValues.values.get(TRANSLATION_X)).floatValue(), ((Float) endValues.values.get(TRANSLATION_Y)).floatValue());
        }
        return null;
    }
}
