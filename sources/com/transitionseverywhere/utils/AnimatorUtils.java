package com.transitionseverywhere.utils;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.TypeConverter;
import android.graphics.Path;
import android.os.Build;
import android.util.Property;
import android.view.View;
import com.transitionseverywhere.PathMotion;

/* loaded from: classes2.dex */
public class AnimatorUtils {
    private static final BaseAnimatorCompat IMPL;

    static class BaseAnimatorCompat {
        BaseAnimatorCompat() {
        }

        public void addPauseListener(Animator animator, Animator.AnimatorPauseListener listener) {
        }

        public void pause(Animator animator) {
        }

        public void resume(Animator animator) {
        }

        public <T> Animator ofPointF(T target, PointFProperty<T> property, float startLeft, float startTop, float endLeft, float endTop) {
            return null;
        }

        public <T> Animator ofPointF(T target, PointFProperty<T> property, Path path) {
            return null;
        }

        public boolean isAnimatorStarted(Animator anim) {
            return false;
        }

        public boolean hasOverlappingRendering(View view) {
            return true;
        }

        public ObjectAnimator ofFloat(View view, Property<View, Float> property, float startFraction, float endFraction) {
            return null;
        }

        public ObjectAnimator ofInt(View view, Property<View, Integer> property, float startFraction, float endFraction) {
            return null;
        }
    }

    static class IceCreamSandwichAnimatorCompat extends BaseAnimatorCompat {
        IceCreamSandwichAnimatorCompat() {
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public void pause(Animator animator) {
            animator.cancel();
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public <T> Animator ofPointF(T target, PointFProperty<T> property, float startLeft, float startTop, float endLeft, float endTop) {
            return PointFAnimator.ofPointF(target, property, startLeft, startTop, endLeft, endTop);
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public <T> Animator ofPointF(T target, PointFProperty<T> property, Path path) {
            return PathAnimatorCompat.ofPointF(target, property, path);
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public boolean isAnimatorStarted(Animator anim) {
            return anim.isStarted();
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public ObjectAnimator ofFloat(View view, Property<View, Float> property, float startFraction, float endFraction) {
            float start = property.get(view).floatValue() * startFraction;
            float end = property.get(view).floatValue() * endFraction;
            if (start == end) {
                return null;
            }
            property.set(view, Float.valueOf(start));
            return ObjectAnimator.ofFloat(view, property, end);
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public ObjectAnimator ofInt(View view, Property<View, Integer> property, float startFraction, float endFraction) {
            int start = (int) (property.get(view).intValue() * startFraction);
            int end = (int) (property.get(view).intValue() * endFraction);
            if (start == end) {
                return null;
            }
            property.set(view, Integer.valueOf(start));
            return ObjectAnimator.ofInt(view, property, end);
        }
    }

    static class JellyBeanCompat extends IceCreamSandwichAnimatorCompat {
        JellyBeanCompat() {
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public boolean hasOverlappingRendering(View view) {
            return view.hasOverlappingRendering();
        }
    }

    static class KitKatAnimatorCompat extends JellyBeanCompat {
        KitKatAnimatorCompat() {
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public void addPauseListener(Animator animator, Animator.AnimatorPauseListener listener) {
            animator.addPauseListener(listener);
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.IceCreamSandwichAnimatorCompat, com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public void pause(Animator animator) {
            animator.pause();
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public void resume(Animator animator) {
            animator.resume();
        }
    }

    static class LollipopAnimatorCompat extends KitKatAnimatorCompat {
        LollipopAnimatorCompat() {
        }

        @Override // com.transitionseverywhere.utils.AnimatorUtils.IceCreamSandwichAnimatorCompat, com.transitionseverywhere.utils.AnimatorUtils.BaseAnimatorCompat
        public <T> Animator ofPointF(T target, PointFProperty<T> property, Path path) {
            return ObjectAnimator.ofObject(target, property, (TypeConverter) null, path);
        }
    }

    static {
        int version = Build.VERSION.SDK_INT;
        if (version >= 21) {
            IMPL = new LollipopAnimatorCompat();
            return;
        }
        if (version >= 19) {
            IMPL = new KitKatAnimatorCompat();
            return;
        }
        if (version >= 16) {
            IMPL = new JellyBeanCompat();
        } else if (version >= 14) {
            IMPL = new IceCreamSandwichAnimatorCompat();
        } else {
            IMPL = new BaseAnimatorCompat();
        }
    }

    public static void addPauseListener(Animator animator, Animator.AnimatorPauseListener listener) {
        IMPL.addPauseListener(animator, listener);
    }

    public static void pause(Animator animator) {
        IMPL.pause(animator);
    }

    public static void resume(Animator animator) {
        IMPL.resume(animator);
    }

    public static <T> Animator ofPointF(T target, PointFProperty<T> property, float startLeft, float startTop, float endLeft, float endTop) {
        return IMPL.ofPointF(target, property, startLeft, startTop, endLeft, endTop);
    }

    public static <T> Animator ofPointF(T target, PointFProperty<T> property, Path path) {
        if (path != null) {
            return IMPL.ofPointF(target, property, path);
        }
        return null;
    }

    public static <T> Animator ofPointF(T target, PointFProperty<T> property, PathMotion pathMotion, float startLeft, float startTop, float endLeft, float endTop) {
        if (startLeft != endLeft || startTop != endTop) {
            if (pathMotion == null || pathMotion.equals(PathMotion.STRAIGHT_PATH_MOTION)) {
                return ofPointF(target, property, startLeft, startTop, endLeft, endTop);
            }
            return ofPointF(target, property, pathMotion.getPath(startLeft, startTop, endLeft, endTop));
        }
        return null;
    }

    public static boolean isAnimatorStarted(Animator anim) {
        return IMPL.isAnimatorStarted(anim);
    }

    public static boolean hasOverlappingRendering(View view) {
        return IMPL.hasOverlappingRendering(view);
    }

    public static ObjectAnimator ofFloat(View view, Property<View, Float> property, float startFraction, float endFraction) {
        return IMPL.ofFloat(view, property, startFraction, endFraction);
    }

    public static ObjectAnimator ofInt(View view, Property<View, Integer> property, float startFraction, float endFraction) {
        return IMPL.ofInt(view, property, startFraction, endFraction);
    }
}
