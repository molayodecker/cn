package com.jet.sweettips.toast;

import android.R;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.os.Build;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.jet.sweettips.util.ScreenUtil;
import en.openvem.standardv2.R2;

/* loaded from: classes2.dex */
public final class SweetToast {
    public static final int LENGTH_LONG = 1;
    public static final int LENGTH_SHORT = 0;
    public static final long LONG_DELAY = 3500;
    public static final long SHORT_DELAY = 2000;
    private static int mBackgroundColor = -397916088;
    private int windowAnimations = 0;
    private Animation animEnter = null;
    private Animation animExit = null;
    private View mRootView = null;
    private View mContentView = null;
    private SweetToastConfiguration mConfiguration = null;
    private WindowManager mWindowManager = null;
    private boolean showing = false;
    private boolean showEnabled = true;
    private boolean hideEnabled = true;
    private boolean stateChangeEnabled = true;
    Handler mHandler = new Handler();
    Runnable mHide = new Runnable() { // from class: com.jet.sweettips.toast.SweetToast.1
        @Override // java.lang.Runnable
        public void run() {
            SweetToast.this.handleHide();
        }
    };

    public enum SweetToastWindowAnimations {
        AnimationDialog(R.style.Animation.Dialog),
        AnimationToast(R.style.Animation.Toast),
        AnimationInputMethod(R.style.Animation.InputMethod),
        AnimationActivity(R.style.Animation.Activity),
        AnimationTranslucent(R.style.Animation.Translucent);

        private int windowAnimations;

        SweetToastWindowAnimations(int windowAnimations) {
            this.windowAnimations = R.style.Animation.Toast;
            this.windowAnimations = windowAnimations;
        }
    }

    public static SweetToast makeText(Context context, CharSequence text) {
        return makeText(context, text, 0);
    }

    public static SweetToast makeText(View mRootView) {
        return makeText(mRootView, 0);
    }

    public static SweetToast makeText(Context context, CharSequence text, int duration) {
        try {
            LayoutInflater inflate = (LayoutInflater) context.getSystemService("layout_inflater");
            View v = inflate.inflate(com.jet.sweettips.R.layout.transient_notification, (ViewGroup) null);
            TextView tv2 = (TextView) v.findViewById(com.jet.sweettips.R.id.message);
            tv2.setText(text);
            SweetToast sweetToast = new SweetToast();
            sweetToast.mRootView = v;
            View viewFindViewById = v.findViewById(com.jet.sweettips.R.id.ll_content);
            sweetToast.mContentView = viewFindViewById;
            viewFindViewById.setBackgroundDrawable(getBackgroundDrawable(sweetToast, mBackgroundColor));
            initConfiguration(sweetToast, duration);
            return sweetToast;
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
            return null;
        }
    }

    public static SweetToast makeText(View mRootView, int duration) {
        SweetToast sweetToast = new SweetToast();
        sweetToast.mRootView = mRootView;
        try {
            sweetToast.mContentView = ((ViewGroup) mRootView).getChildAt(0);
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
        initConfiguration(sweetToast, duration);
        return sweetToast;
    }

    private static void initConfiguration(SweetToast sweetToast, int duration) {
        try {
            if (duration < 0) {
                throw new RuntimeException("显示时长必须>=0!");
            }
            sweetToast.mWindowManager = (WindowManager) sweetToast.getContentView().getContext().getApplicationContext().getSystemService("window");
            SweetToastConfiguration mConfiguration = new SweetToastConfiguration();
            mConfiguration.setDuration(duration);
            WindowManager.LayoutParams params = new WindowManager.LayoutParams();
            sweetToast.getContentView().getContext().getResources().getConfiguration();
            params.gravity = 81;
            params.x = 0;
            params.y = sweetToast.getContentView().getContext().getResources().getDimensionPixelSize(com.jet.sweettips.R.dimen.toast_y_offset);
            params.verticalMargin = 0.0f;
            params.horizontalMargin = 0.0f;
            params.height = -2;
            params.width = -2;
            params.format = -3;
            params.type = R2.drawable.waimao_normal_pickup;
            params.setTitle("Toast");
            params.flags = R2.attr.boxStrokeColor;
            mConfiguration.setParams(params);
            sweetToast.setConfiguration(mConfiguration);
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    private static Drawable getBackgroundDrawable(SweetToast sweetToast, int backgroundColor) {
        try {
            ShapeDrawable shapeDrawable = new ShapeDrawable();
            int widthPixels = sweetToast.getContentView().getResources().getDisplayMetrics().widthPixels;
            int i = sweetToast.getContentView().getResources().getDisplayMetrics().heightPixels;
            float density = sweetToast.getContentView().getResources().getDisplayMetrics().density;
            if (widthPixels >= 1070) {
                shapeDrawable.setPadding((int) (density * 13.0f), (int) (density * 12.0f), (int) (13.0f * density), (int) (12.0f * density));
            } else {
                shapeDrawable.setPadding((int) (density * 14.0f), (int) (density * 13.0f), (int) (14.0f * density), (int) (13.0f * density));
            }
            float radius = 8.0f * density;
            float[] outerRadii = {radius, radius, radius, radius, radius, radius, radius, radius};
            int width = sweetToast.getContentView().getWidth();
            int height = sweetToast.getContentView().getHeight();
            RectF rectF = new RectF(1.0f, 1.0f, width - 1, height - 1);
            RoundRectShape roundRectShape = new RoundRectShape(outerRadii, rectF, null);
            shapeDrawable.setShape(roundRectShape);
            shapeDrawable.setColorFilter(backgroundColor, PorterDuff.Mode.SRC_ATOP);
            return shapeDrawable;
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
            return null;
        }
    }

    public SweetToast setWindowAnimations(SweetToastWindowAnimations animations) {
        if (animations != null) {
            this.windowAnimations = animations.windowAnimations;
            this.animEnter = null;
            this.animExit = null;
        }
        return this;
    }

    public SweetToast setAnimations(int animEnter, int animExit) throws Resources.NotFoundException {
        try {
            Animation enter = AnimationUtils.loadAnimation(this.mContentView.getContext(), animEnter);
            Animation exit = AnimationUtils.loadAnimation(this.mContentView.getContext(), animExit);
            return setAnimations(enter, exit);
        } catch (Exception e) {
            Log.e("幻海流心", "setAnimations ->  e:" + e.getLocalizedMessage());
            return this;
        }
    }

    public SweetToast setAnimations(Animation enter, Animation exit) {
        this.windowAnimations = 0;
        this.animEnter = null;
        this.animExit = null;
        enter.setDuration(500L);
        exit.setDuration(500L);
        this.animEnter = enter;
        this.animExit = exit;
        return this;
    }

    public SweetToast setGravity(int gravity, int xOffset, int yOffset) {
        this.mConfiguration.getParams().gravity = gravity;
        this.mConfiguration.getParams().x = xOffset;
        this.mConfiguration.getParams().y = yOffset;
        return this;
    }

    public SweetToast setMargin(float horizontalMargin, float verticalMargin) {
        this.mConfiguration.getParams().horizontalMargin = horizontalMargin;
        this.mConfiguration.getParams().verticalMargin = verticalMargin;
        return this;
    }

    public SweetToast addView(View view, int index) {
        View view2 = this.mContentView;
        if (view2 != null && (view2 instanceof ViewGroup)) {
            ((ViewGroup) view2).addView(view, index);
        }
        return this;
    }

    public SweetToast messageColor(int messageColor) {
        View view = this.mContentView;
        if (view != null && view.findViewById(com.jet.sweettips.R.id.message) != null && (this.mContentView.findViewById(com.jet.sweettips.R.id.message) instanceof TextView)) {
            TextView textView = (TextView) this.mContentView.findViewById(com.jet.sweettips.R.id.message);
            textView.setTextColor(messageColor);
        }
        return this;
    }

    public SweetToast backgroundColor(int backgroundColor) {
        View view = this.mContentView;
        if (view != null) {
            view.setBackgroundDrawable(getBackgroundDrawable(this, backgroundColor));
        }
        return this;
    }

    public SweetToast backgroundResource(int background) {
        View view = this.mContentView;
        if (view != null) {
            view.setBackgroundResource(background);
        }
        return this;
    }

    public SweetToast colors(int messageColor, int backgroundColor) {
        messageColor(messageColor);
        backgroundColor(backgroundColor);
        return this;
    }

    public SweetToast textColorAndBackground(int messageColor, int background) {
        messageColor(messageColor);
        backgroundResource(background);
        return this;
    }

    public SweetToast minSize(int width, int height) {
        View view = this.mContentView;
        if (view != null && (view instanceof LinearLayout)) {
            view.setMinimumWidth(width);
            this.mContentView.setMinimumHeight(height);
            ((LinearLayout) this.mContentView).setGravity(17);
            try {
                TextView textView = (TextView) this.mContentView.findViewById(com.jet.sweettips.R.id.message);
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) textView.getLayoutParams();
                params.width = -1;
                params.height = -1;
                textView.setLayoutParams(params);
                textView.setGravity(17);
            } catch (Exception e) {
                Log.e("幻海流心", "e:" + e.getLocalizedMessage());
            }
        }
        return this;
    }

    public SweetToast leftTop() {
        return setGravity(51, 0, 0);
    }

    public SweetToast rightTop() {
        return setGravity(53, 0, 0);
    }

    public SweetToast leftBottom() {
        return setGravity(83, 0, 0);
    }

    public SweetToast rightBottom() {
        return setGravity(85, 0, 0);
    }

    public SweetToast topCenter() {
        return setGravity(49, 0, 0);
    }

    public SweetToast bottomCenter() {
        return setGravity(81, 0, 0);
    }

    public SweetToast leftCenter() {
        return setGravity(19, 0, 0);
    }

    public SweetToast rightCenter() {
        return setGravity(21, 0, 0);
    }

    public SweetToast center() {
        return setGravity(17, 0, 0);
    }

    public SweetToast layoutAbove(View targetView, int statusHeight) {
        if (this.mContentView != null) {
            int[] locations = new int[2];
            targetView.getLocationOnScreen(locations);
            int screenHeight = ScreenUtil.getScreenHeight(this.mContentView.getContext());
            if (locations[1] > statusHeight && locations[1] < screenHeight) {
                setGravity(81, 0, screenHeight - locations[1]);
            }
        }
        return this;
    }

    public SweetToast layoutBellow(View targetView, int statusHeight) {
        if (this.mContentView != null) {
            int[] locations = new int[2];
            targetView.getLocationOnScreen(locations);
            int screenHeight = ScreenUtil.getScreenHeight(this.mContentView.getContext());
            if (locations[1] + targetView.getHeight() > statusHeight && locations[1] + targetView.getHeight() < screenHeight) {
                setGravity(49, 0, (locations[1] + targetView.getHeight()) - statusHeight);
            }
        }
        return this;
    }

    protected void handleHide() {
        if (this.mContentView != null && this.stateChangeEnabled && this.hideEnabled) {
            if (this.showing) {
                this.mWindowManager.removeView(this.mRootView);
            }
            this.showing = false;
            this.mRootView = null;
            this.mContentView = null;
        }
    }

    protected void handleShow() {
        if (this.mContentView != null && this.stateChangeEnabled && this.showEnabled) {
            try {
                long delay = (this.mConfiguration.getDuration() == 1 || this.mConfiguration.getDuration() == 1) ? LONG_DELAY : (this.mConfiguration.getDuration() == 0 || this.mConfiguration.getDuration() == 0) ? 2000L : this.mConfiguration.getDuration();
                if (this.animEnter == null || this.animExit == null) {
                    Log.e("幻海流心", "animEnter == null || animExit == null");
                    this.animEnter = null;
                    this.animExit = null;
                    if (this.windowAnimations == 0) {
                        this.mConfiguration.getParams().windowAnimations = R.style.Animation.Toast;
                    } else {
                        this.mConfiguration.getParams().windowAnimations = this.windowAnimations;
                    }
                    Log.e("幻海流心", "mConfiguration.getParams().windowAnimations:" + this.mConfiguration.getParams().windowAnimations);
                    this.mWindowManager.addView(this.mRootView, this.mConfiguration.getParams());
                    this.mHandler.postDelayed(this.mHide, delay);
                } else {
                    Log.e("幻海流心", "animEnter != null && animExit != null");
                    this.windowAnimations = 0;
                    this.mWindowManager.addView(this.mRootView, this.mConfiguration.getParams());
                    long j = 1000;
                    if (delay >= 1000) {
                        j = delay;
                    }
                    long delay2 = j;
                    this.mContentView.startAnimation(this.animEnter);
                    this.mHandler.postDelayed(new Runnable() { // from class: com.jet.sweettips.toast.SweetToast.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SweetToast.this.mContentView != null) {
                                SweetToast.this.mContentView.startAnimation(SweetToast.this.animExit);
                            }
                        }
                    }, delay2 - 500);
                    this.mHandler.postDelayed(this.mHide, delay2);
                }
                this.showing = true;
            } catch (Exception e) {
                Log.e("幻海流心", "e:" + e.getLocalizedMessage());
            }
        }
    }

    protected void removeCallbacks() {
        this.stateChangeEnabled = false;
    }

    public void setShowEnabled(boolean showEnabled) {
        this.showEnabled = showEnabled;
    }

    public void setHideEnabled(boolean hideEnabled) {
        this.hideEnabled = hideEnabled;
    }

    public void setStateChangeEnabled(boolean stateChangeEnabled) {
        this.stateChangeEnabled = stateChangeEnabled;
    }

    public void show() {
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                View view = this.mContentView;
                if (view != null && !Settings.canDrawOverlays(view.getContext().getApplicationContext())) {
                    Intent intent = new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION");
                    this.mContentView.getContext().startActivity(intent);
                    return;
                } else {
                    if (this.mContentView != null) {
                        SweetToastManager.show(this);
                        return;
                    }
                    return;
                }
            }
            if (this.mContentView != null) {
                SweetToastManager.show(this);
            }
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    public void showByPrevious() {
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                View view = this.mContentView;
                if (view != null && !Settings.canDrawOverlays(view.getContext().getApplicationContext())) {
                    Intent intent = new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION");
                    this.mContentView.getContext().startActivity(intent);
                    return;
                } else {
                    if (this.mContentView != null) {
                        SweetToastManager.showByPrevious(this);
                        return;
                    }
                    return;
                }
            }
            if (this.mContentView != null) {
                SweetToastManager.showByPrevious(this);
            }
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    public void showImmediate() {
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                View view = this.mContentView;
                if (view != null && !Settings.canDrawOverlays(view.getContext().getApplicationContext())) {
                    Intent intent = new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION");
                    this.mContentView.getContext().startActivity(intent);
                    return;
                } else {
                    if (this.mContentView != null) {
                        SweetToastManager.showImmediate(this);
                        return;
                    }
                    return;
                }
            }
            if (this.mContentView != null) {
                SweetToastManager.showImmediate(this);
            }
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    public void hide() {
        this.mHandler.post(this.mHide);
    }

    public View getContentView() {
        return this.mContentView;
    }

    public void setContentView(View mContentView) {
        this.mContentView = mContentView;
    }

    public SweetToastConfiguration getConfiguration() {
        return this.mConfiguration;
    }

    public void setConfiguration(SweetToastConfiguration mConfiguration) {
        this.mConfiguration = mConfiguration;
    }

    public WindowManager getWindowManager() {
        return this.mWindowManager;
    }

    public void setWindowManager(WindowManager mWindowManager) {
        this.mWindowManager = mWindowManager;
    }

    public boolean isShowing() {
        return this.showing;
    }

    public void setShowing(boolean showing) {
        this.showing = showing;
    }
}
