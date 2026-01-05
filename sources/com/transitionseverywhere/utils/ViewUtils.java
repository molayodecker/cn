package com.transitionseverywhere.utils;

import android.graphics.Matrix;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import com.transitionseverywhere.R;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/* loaded from: classes2.dex */
public class ViewUtils {
    private static final BaseViewUtils IMPL;

    static class BaseViewUtils {
        private static final int VIEW_VISIBILITY_MASK = 12;
        private static final Field FIELD_VIEW_FLAGS = ReflectionUtils.getPrivateField(View.class, "mViewFlags");
        private static final Field FIELD_LAYOUT_PARAMS = ReflectionUtils.getPrivateField(View.class, "mLayoutParams");
        private static final Method METHOD_SET_FRAME = ReflectionUtils.getPrivateMethod(View.class, "setFrame", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);

        BaseViewUtils() {
        }

        public float getTransitionAlpha(View v) {
            return v.getAlpha();
        }

        public boolean isLaidOut(View v, boolean defaultValue) {
            return defaultValue;
        }

        public void setClipBounds(View v, Rect clipBounds) {
        }

        public Rect getClipBounds(View v) {
            return null;
        }

        public void setTransitionName(View v, String name) {
            v.setTag(R.id.transitionName, name);
        }

        public String getTransitionName(View v) {
            return (String) v.getTag(R.id.transitionName);
        }

        public void setTranslationZ(View view, float z) {
        }

        public float getTranslationZ(View view) {
            return 0.0f;
        }

        public View addGhostView(View view, ViewGroup viewGroup, Matrix matrix) {
            return null;
        }

        public void removeGhostView(View view) {
        }

        public void transformMatrixToGlobal(View view, Matrix matrix) {
        }

        public void transformMatrixToLocal(View v, Matrix matrix) {
        }

        public void setAnimationMatrix(View view, Matrix matrix) {
        }

        public Object getWindowId(View view) {
            return null;
        }

        public boolean isRtl(View view) {
            return false;
        }

        public void setHasTransientState(View view, boolean hasTransientState) {
        }

        public boolean hasTransientState(View view) {
            return false;
        }

        public void setTransitionVisibility(View v, int visibility) throws IllegalAccessException, IllegalArgumentException {
            Field field = FIELD_VIEW_FLAGS;
            int value = ((Integer) ReflectionUtils.getFieldValue(v, 0, field)).intValue();
            ReflectionUtils.setFieldValue(v, field, Integer.valueOf((value & (-13)) | visibility));
        }

        public void setLeftTopRightBottom(View v, int left, int top, int right, int bottom) {
            ReflectionUtils.invoke(v, null, METHOD_SET_FRAME, Integer.valueOf(left), Integer.valueOf(top), Integer.valueOf(right), Integer.valueOf(bottom));
        }

        public void setLayoutParamsSilently(View view, ViewGroup.LayoutParams layoutParams) throws IllegalAccessException, IllegalArgumentException {
            ReflectionUtils.setFieldValue(view, FIELD_LAYOUT_PARAMS, layoutParams);
        }
    }

    static class ViewUtilsJellyBean extends BaseViewUtils {
        ViewUtilsJellyBean() {
        }

        @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
        public void setHasTransientState(View view, boolean hasTransientState) {
            view.setHasTransientState(hasTransientState);
        }

        @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
        public boolean hasTransientState(View view) {
            return view.hasTransientState();
        }
    }

    static class ViewUtilsJellyBeanMR1 extends ViewUtilsJellyBean {
        ViewUtilsJellyBeanMR1() {
        }

        @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
        public boolean isRtl(View view) {
            return view != null && view.getLayoutDirection() == 1;
        }
    }

    static class ViewUtilsJellyBeanMR2 extends ViewUtilsJellyBeanMR1 {
        ViewUtilsJellyBeanMR2() {
        }

        @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
        public void setClipBounds(View v, Rect clipBounds) {
            v.setClipBounds(clipBounds);
        }

        @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
        public Rect getClipBounds(View v) {
            return v.getClipBounds();
        }

        @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
        public Object getWindowId(View view) {
            return view.getWindowId();
        }
    }

    static class ViewUtilsKitKat extends ViewUtilsJellyBeanMR2 {
        ViewUtilsKitKat() {
        }

        @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
        public boolean isLaidOut(View v, boolean defaultValue) {
            return v.isLaidOut();
        }
    }

    static {
        int version = Build.VERSION.SDK_INT;
        if (version >= 22) {
            IMPL = new ViewUtilsLollipopMr1();
            return;
        }
        if (version >= 21) {
            IMPL = new ViewUtilsLollipop();
            return;
        }
        if (version >= 19) {
            IMPL = new ViewUtilsKitKat();
            return;
        }
        if (version >= 18) {
            IMPL = new ViewUtilsJellyBeanMR2();
            return;
        }
        if (version >= 17) {
            IMPL = new ViewUtilsJellyBeanMR1();
        } else if (version >= 16) {
            IMPL = new ViewUtilsJellyBean();
        } else {
            IMPL = new BaseViewUtils();
        }
    }

    public static float getTransitionAlpha(View v) {
        return IMPL.getTransitionAlpha(v);
    }

    public static boolean isLaidOut(View v, boolean defaultValue) {
        return IMPL.isLaidOut(v, defaultValue);
    }

    public static void setClipBounds(View v, Rect clipBounds) {
        IMPL.setClipBounds(v, clipBounds);
    }

    public static Rect getClipBounds(View v) {
        return IMPL.getClipBounds(v);
    }

    public static void setTransitionName(View v, String name) {
        IMPL.setTransitionName(v, name);
    }

    public static String getTransitionName(View v) {
        return IMPL.getTransitionName(v);
    }

    public static float getTranslationZ(View view) {
        return IMPL.getTranslationZ(view);
    }

    public static void setTranslationZ(View view, float z) {
        IMPL.setTranslationZ(view, z);
    }

    public static void transformMatrixToGlobal(View view, Matrix matrix) {
        IMPL.transformMatrixToGlobal(view, matrix);
    }

    public static void transformMatrixToLocal(View view, Matrix matrix) {
        IMPL.transformMatrixToLocal(view, matrix);
    }

    public static void setAnimationMatrix(View view, Matrix matrix) {
        IMPL.setAnimationMatrix(view, matrix);
    }

    public static View addGhostView(View view, ViewGroup viewGroup, Matrix matrix) {
        return IMPL.addGhostView(view, viewGroup, matrix);
    }

    public static void removeGhostView(View view) {
        IMPL.removeGhostView(view);
    }

    public static Object getWindowId(View view) {
        return IMPL.getWindowId(view);
    }

    public static boolean isRtl(View view) {
        return IMPL.isRtl(view);
    }

    public static boolean hasTransientState(View view) {
        return IMPL.hasTransientState(view);
    }

    public static void setHasTransientState(View view, boolean hasTransientState) {
        IMPL.setHasTransientState(view, hasTransientState);
    }

    public static void setTransitionVisibility(View view, int visibility) throws IllegalAccessException, IllegalArgumentException {
        IMPL.setTransitionVisibility(view, visibility);
    }

    public static void setLeftTopRightBottom(View view, int left, int top, int right, int bottom) {
        if (view != null) {
            IMPL.setLeftTopRightBottom(view, left, top, right, bottom);
        }
    }

    public static void setLayoutParamsSilently(View view, ViewGroup.LayoutParams layoutParams) throws IllegalAccessException, IllegalArgumentException {
        IMPL.setLayoutParamsSilently(view, layoutParams);
    }
}
