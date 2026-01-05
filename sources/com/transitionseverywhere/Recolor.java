package com.transitionseverywhere;

import android.animation.Animator;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Property;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.transitionseverywhere.utils.IntProperty;

/* loaded from: classes2.dex */
public class Recolor extends Transition {
    public static final Property<ColorDrawable, Integer> COLORDRAWABLE_COLOR;
    private static final String PROPNAME_BACKGROUND = "android:recolor:background";
    private static final String PROPNAME_TEXT_COLOR = "android:recolor:textColor";
    public static final Property<TextView, Integer> TEXTVIEW_TEXT_COLOR;

    static {
        if (Build.VERSION.SDK_INT >= 14) {
            TEXTVIEW_TEXT_COLOR = new IntProperty<TextView>() { // from class: com.transitionseverywhere.Recolor.1
                @Override // com.transitionseverywhere.utils.IntProperty
                public void setValue(TextView object, int value) {
                    object.setTextColor(value);
                }

                @Override // com.transitionseverywhere.utils.IntProperty, android.util.Property
                public Integer get(TextView object) {
                    return 0;
                }
            }.optimize();
            COLORDRAWABLE_COLOR = new IntProperty<ColorDrawable>() { // from class: com.transitionseverywhere.Recolor.2
                @Override // com.transitionseverywhere.utils.IntProperty
                public void setValue(ColorDrawable object, int value) {
                    object.setColor(value);
                }

                @Override // com.transitionseverywhere.utils.IntProperty, android.util.Property
                public Integer get(ColorDrawable object) {
                    return Integer.valueOf(object.getColor());
                }
            }.optimize();
        } else {
            TEXTVIEW_TEXT_COLOR = null;
            COLORDRAWABLE_COLOR = null;
        }
    }

    public Recolor() {
    }

    public Recolor(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    private void captureValues(TransitionValues transitionValues) {
        transitionValues.values.put(PROPNAME_BACKGROUND, transitionValues.view.getBackground());
        if (transitionValues.view instanceof TextView) {
            transitionValues.values.put(PROPNAME_TEXT_COLOR, Integer.valueOf(((TextView) transitionValues.view).getCurrentTextColor()));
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
        if (startValues == null || endValues == null) {
            return null;
        }
        View view = endValues.view;
        Drawable startBackground = (Drawable) startValues.values.get(PROPNAME_BACKGROUND);
        Drawable endBackground = (Drawable) endValues.values.get(PROPNAME_BACKGROUND);
        ObjectAnimator bgAnimator = null;
        if ((startBackground instanceof ColorDrawable) && (endBackground instanceof ColorDrawable)) {
            ColorDrawable startColor = (ColorDrawable) startBackground;
            ColorDrawable endColor = (ColorDrawable) endBackground;
            if (startColor.getColor() != endColor.getColor()) {
                int finalColor = endColor.getColor();
                endColor.setColor(startColor.getColor());
                bgAnimator = ObjectAnimator.ofInt(endColor, COLORDRAWABLE_COLOR, startColor.getColor(), finalColor);
                bgAnimator.setEvaluator(new ArgbEvaluator());
            }
        }
        ObjectAnimator textColorAnimator = null;
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            int start = ((Integer) startValues.values.get(PROPNAME_TEXT_COLOR)).intValue();
            int end = ((Integer) endValues.values.get(PROPNAME_TEXT_COLOR)).intValue();
            if (start != end) {
                textView.setTextColor(end);
                textColorAnimator = ObjectAnimator.ofInt(textView, TEXTVIEW_TEXT_COLOR, start, end);
                textColorAnimator.setEvaluator(new ArgbEvaluator());
            }
        }
        return TransitionUtils.mergeAnimators(bgAnimator, textColorAnimator);
    }
}
