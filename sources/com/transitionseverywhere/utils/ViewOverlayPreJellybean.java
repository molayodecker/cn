package com.transitionseverywhere.utils;

import android.animation.LayoutTransition;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.transitionseverywhere.R;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
class ViewOverlayPreJellybean extends FrameLayout {
    private static final Field FIELD_VIEW_PARENT = ReflectionUtils.getPrivateField(View.class, "mParent");
    private List<Drawable> mDrawableOverlays;

    public ViewOverlayPreJellybean(Context context) {
        super(context);
        init();
    }

    public ViewOverlayPreJellybean(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ViewOverlayPreJellybean(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        this.mDrawableOverlays = new ArrayList();
    }

    @Override // android.view.ViewGroup
    public void addView(View child, int left, int top) throws IllegalAccessException, IllegalArgumentException {
        Field field;
        if (child.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) child.getParent();
            LayoutTransition layoutTransition = null;
            if (parent.getLayoutTransition() != null) {
                layoutTransition = parent.getLayoutTransition();
                parent.setLayoutTransition(null);
            }
            parent.removeView(child);
            if (layoutTransition != null) {
                parent.setLayoutTransition(layoutTransition);
            }
            if (child.getParent() != null) {
                ViewGroupUtils.cancelLayoutTransition(parent);
                if (child.getParent() != null && (field = FIELD_VIEW_PARENT) != null) {
                    ReflectionUtils.setFieldValue(child, field, null);
                }
            }
            if (child.getParent() != null) {
                return;
            }
        }
        child.setTag(R.id.overlay_layout_params_backup, child.getLayoutParams());
        addView(child, initParams(child, left, top));
        invalidate();
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent ev) {
        return false;
    }

    @Override // android.view.ViewGroup, android.view.ViewManager
    public void removeView(View view) throws IllegalAccessException, IllegalArgumentException {
        super.removeView(view);
        ViewUtils.setLayoutParamsSilently(view, (ViewGroup.LayoutParams) view.getTag(R.id.overlay_layout_params_backup));
        view.setTag(R.id.overlay_layout_params_backup, null);
    }

    public void moveView(View view, int left, int top) {
        if (view.getParent() == this) {
            view.setLayoutParams(initParams(view, left, top));
        }
    }

    private FrameLayout.LayoutParams initParams(View view, int left, int top) {
        int[] loc = new int[2];
        getLocationOnScreen(loc);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        int left2 = left - loc[0];
        int top2 = top - loc[1];
        layoutParams.leftMargin = left2;
        layoutParams.topMargin = top2;
        view.setLeft(left2);
        view.setTop(top2);
        if (view.getMeasuredWidth() != 0) {
            layoutParams.width = view.getMeasuredWidth();
            view.setRight(layoutParams.width + left2);
        }
        if (view.getMeasuredHeight() != 0) {
            layoutParams.height = view.getMeasuredHeight();
            view.setBottom(layoutParams.height + top2);
        }
        return layoutParams;
    }

    public synchronized void addDrawable(Drawable drawable) {
        if (drawable != null) {
            this.mDrawableOverlays.add(drawable);
            invalidate();
        }
    }

    public synchronized void removeDrawable(Drawable drawable) {
        this.mDrawableOverlays.remove(drawable);
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Drawable drawable : this.mDrawableOverlays) {
            drawable.draw(canvas);
        }
    }

    public static ViewOverlayPreJellybean getOverlay(ViewGroup sceneRoot) {
        if (sceneRoot != null) {
            ViewGroup group = sceneRoot;
            while (group.getId() != 16908290 && group.getParent() != null && (group.getParent() instanceof ViewGroup)) {
                group = (ViewGroup) group.getParent();
            }
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof ViewOverlayPreJellybean) {
                    return (ViewOverlayPreJellybean) child;
                }
            }
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -1);
            params.gravity = 119;
            ViewOverlayPreJellybean viewOverlay = new ViewOverlayPreJellybean(sceneRoot.getContext());
            group.addView(viewOverlay, params);
            return viewOverlay;
        }
        return null;
    }
}
