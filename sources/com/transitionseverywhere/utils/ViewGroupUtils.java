package com.transitionseverywhere.utils;

import android.animation.LayoutTransition;
import android.os.Build;
import android.view.ViewGroup;
import com.transitionseverywhere.R;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/* loaded from: classes2.dex */
public class ViewGroupUtils {
    private static final BaseViewGroupUtils IMPL;

    static class BaseViewGroupUtils {
        private static final Method METHOD_LAYOUT_TRANSITION_CANCEL = ReflectionUtils.getPrivateMethod(LayoutTransition.class, "cancel", new Class[0]);
        private static LayoutTransition sEmptyLayoutTransition;
        private static Field sFieldLayoutSuppressed;

        BaseViewGroupUtils() {
        }

        public void suppressLayout(final ViewGroup group, boolean suppress) throws IllegalAccessException, IllegalArgumentException {
            if (sEmptyLayoutTransition == null) {
                LayoutTransition layoutTransition = new LayoutTransition() { // from class: com.transitionseverywhere.utils.ViewGroupUtils.BaseViewGroupUtils.1
                    @Override // android.animation.LayoutTransition
                    public boolean isChangingLayout() {
                        return true;
                    }
                };
                sEmptyLayoutTransition = layoutTransition;
                layoutTransition.setAnimator(2, null);
                sEmptyLayoutTransition.setAnimator(0, null);
                sEmptyLayoutTransition.setAnimator(1, null);
                sEmptyLayoutTransition.setAnimator(3, null);
                sEmptyLayoutTransition.setAnimator(4, null);
            }
            if (suppress) {
                cancelLayoutTransition(group);
                LayoutTransition layoutTransition2 = group.getLayoutTransition();
                if (layoutTransition2 != null && layoutTransition2 != sEmptyLayoutTransition) {
                    group.setTag(R.id.group_layouttransition_backup, group.getLayoutTransition());
                }
                group.setLayoutTransition(sEmptyLayoutTransition);
                return;
            }
            group.setLayoutTransition(null);
            if (sFieldLayoutSuppressed == null) {
                sFieldLayoutSuppressed = ReflectionUtils.getPrivateField(ViewGroup.class, "mLayoutSuppressed");
            }
            Boolean suppressed = (Boolean) ReflectionUtils.getFieldValue(group, Boolean.FALSE, sFieldLayoutSuppressed);
            if (!Boolean.FALSE.equals(suppressed)) {
                ReflectionUtils.setFieldValue(group, sFieldLayoutSuppressed, false);
                group.requestLayout();
            }
            final LayoutTransition layoutTransition3 = (LayoutTransition) group.getTag(R.id.group_layouttransition_backup);
            if (layoutTransition3 != null) {
                group.setTag(R.id.group_layouttransition_backup, null);
                group.post(new Runnable() { // from class: com.transitionseverywhere.utils.ViewGroupUtils.BaseViewGroupUtils.2
                    @Override // java.lang.Runnable
                    public void run() {
                        group.setLayoutTransition(layoutTransition3);
                    }
                });
            }
        }

        public boolean cancelLayoutTransition(ViewGroup group) {
            LayoutTransition layoutTransition;
            Method method;
            if (group != null && (layoutTransition = group.getLayoutTransition()) != null && layoutTransition.isRunning() && (method = METHOD_LAYOUT_TRANSITION_CANCEL) != null) {
                ReflectionUtils.invoke(group.getLayoutTransition(), null, method);
                return true;
            }
            return false;
        }
    }

    static class JellyBeanMr2ViewGroupUtils extends BaseViewGroupUtils {
        private static final Method METHOD_suppressLayout = ReflectionUtils.getMethod(ViewGroup.class, "suppressLayout", Boolean.TYPE);

        JellyBeanMr2ViewGroupUtils() {
        }

        @Override // com.transitionseverywhere.utils.ViewGroupUtils.BaseViewGroupUtils
        public void suppressLayout(ViewGroup group, boolean suppress) {
            ReflectionUtils.invoke(group, (Object) null, METHOD_suppressLayout, Boolean.valueOf(suppress));
        }
    }

    static {
        if (Build.VERSION.SDK_INT >= 18) {
            IMPL = new JellyBeanMr2ViewGroupUtils();
        } else {
            IMPL = new BaseViewGroupUtils();
        }
    }

    public static void suppressLayout(ViewGroup group, boolean suppress) throws IllegalAccessException, IllegalArgumentException {
        if (group != null) {
            IMPL.suppressLayout(group, suppress);
        }
    }

    public static boolean cancelLayoutTransition(ViewGroup group) {
        return IMPL.cancelLayoutTransition(group);
    }
}
