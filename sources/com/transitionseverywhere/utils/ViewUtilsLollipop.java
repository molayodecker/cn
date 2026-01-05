package com.transitionseverywhere.utils;

import android.graphics.Matrix;
import android.view.View;
import android.view.ViewGroup;
import com.transitionseverywhere.utils.ViewUtils;
import java.lang.reflect.Method;

/* loaded from: classes2.dex */
class ViewUtilsLollipop extends ViewUtils.ViewUtilsKitKat {
    private static final Class CLASS_GhostView;
    private static final Method METHOD_addGhost;
    private static final Method METHOD_removeGhost;
    private static final Method METHOD_setAnimationMatrix;
    private static final Method METHOD_transformMatrixToGlobal;
    private static final Method METHOD_transformMatrixToLocal;

    ViewUtilsLollipop() {
    }

    static {
        Class<?> cls = ReflectionUtils.getClass("android.view.GhostView");
        CLASS_GhostView = cls;
        METHOD_addGhost = ReflectionUtils.getMethod(cls, "addGhost", View.class, ViewGroup.class, Matrix.class);
        METHOD_removeGhost = ReflectionUtils.getMethod(cls, "removeGhost", View.class);
        METHOD_transformMatrixToGlobal = ReflectionUtils.getMethod(View.class, "transformMatrixToGlobal", Matrix.class);
        METHOD_transformMatrixToLocal = ReflectionUtils.getMethod(View.class, "transformMatrixToLocal", Matrix.class);
        METHOD_setAnimationMatrix = ReflectionUtils.getMethod(View.class, "setAnimationMatrix", Matrix.class);
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public void transformMatrixToGlobal(View view, Matrix matrix) {
        ReflectionUtils.invoke(view, (Object) null, METHOD_transformMatrixToGlobal, matrix);
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public void transformMatrixToLocal(View view, Matrix matrix) {
        ReflectionUtils.invoke(view, (Object) null, METHOD_transformMatrixToLocal, matrix);
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public void setAnimationMatrix(View view, Matrix matrix) {
        ReflectionUtils.invoke(view, (Object) null, METHOD_setAnimationMatrix, matrix);
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public View addGhostView(View view, ViewGroup viewGroup, Matrix matrix) {
        return (View) ReflectionUtils.invoke(null, null, METHOD_addGhost, view, viewGroup, matrix);
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public void removeGhostView(View view) {
        ReflectionUtils.invoke(view, (Object) null, METHOD_removeGhost, view);
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public void setTransitionName(View v, String name) {
        v.setTransitionName(name);
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public String getTransitionName(View v) {
        return v.getTransitionName();
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public float getTranslationZ(View view) {
        return view.getTranslationZ();
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public void setTranslationZ(View view, float z) {
        view.setTranslationZ(z);
    }
}
