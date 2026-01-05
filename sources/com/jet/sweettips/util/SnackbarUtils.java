package com.jet.sweettips.util;

import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.legacy.widget.Space;
import com.jet.sweettips.R;
import com.jet.sweettips.snackbar.SweetSnackbar;
import java.lang.ref.WeakReference;

/* loaded from: classes2.dex */
public class SnackbarUtils {
    private static final int color_confirm = -11751346;
    private static final int color_danger = -769226;
    private static final int color_info = -14641933;
    private static final int color_warning = -81915;
    private static WeakReference<SweetSnackbar> snackbarWeakReference;

    private SnackbarUtils() {
        throw new RuntimeException("禁止无参创建实例");
    }

    private SnackbarUtils(WeakReference<SweetSnackbar> snackbarWeakReference2) {
        snackbarWeakReference = snackbarWeakReference2;
    }

    public SweetSnackbar getSnackbar() {
        WeakReference<SweetSnackbar> weakReference = snackbarWeakReference;
        if (weakReference != null && weakReference.get() != null) {
            return snackbarWeakReference.get();
        }
        return null;
    }

    public static SnackbarUtils Short(View view, String message) {
        return new SnackbarUtils(new WeakReference(SweetSnackbar.make(view, message, -1))).backColor(-13487566);
    }

    public static SnackbarUtils Long(View view, String message) {
        return new SnackbarUtils(new WeakReference(SweetSnackbar.make(view, message, 0))).backColor(-13487566);
    }

    public static SnackbarUtils Indefinite(View view, String message) {
        return new SnackbarUtils(new WeakReference(SweetSnackbar.make(view, message, -2))).backColor(-13487566);
    }

    public static SnackbarUtils Custom(View view, String message, int duration) {
        return new SnackbarUtils(new WeakReference(SweetSnackbar.make(view, message, -1).setDuration(duration))).backColor(-13487566);
    }

    public SnackbarUtils info() {
        if (getSnackbar() != null) {
            getSnackbar().getView().setBackgroundColor(-14641933);
        }
        return this;
    }

    public SnackbarUtils confirm() {
        if (getSnackbar() != null) {
            getSnackbar().getView().setBackgroundColor(-11751346);
        }
        return this;
    }

    public SnackbarUtils warning() {
        if (getSnackbar() != null) {
            getSnackbar().getView().setBackgroundColor(-81915);
        }
        return this;
    }

    public SnackbarUtils danger() {
        if (getSnackbar() != null) {
            getSnackbar().getView().setBackgroundColor(-769226);
        }
        return this;
    }

    public SnackbarUtils backColor(int backgroundColor) {
        if (getSnackbar() != null) {
            getSnackbar().getView().setBackgroundColor(backgroundColor);
        }
        return this;
    }

    public SnackbarUtils messageColor(int messageColor) {
        if (getSnackbar() != null) {
            ((TextView) getSnackbar().getView().findViewById(R.id.snackbar_text)).setTextColor(messageColor);
        }
        return this;
    }

    public SnackbarUtils actionColor(int actionTextColor) {
        if (getSnackbar() != null) {
            ((Button) getSnackbar().getView().findViewById(R.id.snackbar_action)).setTextColor(actionTextColor);
        }
        return this;
    }

    public SnackbarUtils colors(int backgroundColor, int messageColor, int actionTextColor) {
        if (getSnackbar() != null) {
            getSnackbar().getView().setBackgroundColor(backgroundColor);
            ((TextView) getSnackbar().getView().findViewById(R.id.snackbar_text)).setTextColor(messageColor);
            ((Button) getSnackbar().getView().findViewById(R.id.snackbar_action)).setTextColor(actionTextColor);
        }
        return this;
    }

    public SnackbarUtils alpha(float alpha) {
        if (getSnackbar() != null) {
            float alpha2 = 0.0f;
            if (alpha >= 1.0f) {
                alpha2 = 1.0f;
            } else if (alpha > 0.0f) {
                alpha2 = alpha;
            }
            getSnackbar().getView().setAlpha(alpha2);
        }
        return this;
    }

    public SnackbarUtils gravityFrameLayout(int gravity) {
        if (getSnackbar() != null) {
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(getSnackbar().getView().getLayoutParams().width, getSnackbar().getView().getLayoutParams().height);
            params.gravity = gravity;
            getSnackbar().getView().setLayoutParams(params);
        }
        return this;
    }

    public SnackbarUtils gravityCoordinatorLayout(int gravity) {
        if (getSnackbar() != null) {
            CoordinatorLayout.LayoutParams params = new CoordinatorLayout.LayoutParams(getSnackbar().getView().getLayoutParams().width, getSnackbar().getView().getLayoutParams().height);
            params.gravity = gravity;
            getSnackbar().getView().setLayoutParams(params);
        }
        return this;
    }

    public SnackbarUtils setAction(int resId, View.OnClickListener listener) {
        if (getSnackbar() != null) {
            return setAction(getSnackbar().getView().getResources().getText(resId), listener);
        }
        return this;
    }

    public SnackbarUtils setAction(CharSequence text, View.OnClickListener listener) {
        if (getSnackbar() != null) {
            getSnackbar().setAction(text, listener);
        }
        return this;
    }

    public SnackbarUtils setCallback(SweetSnackbar.Callback setCallback) {
        if (getSnackbar() != null) {
            getSnackbar().setCallback(setCallback);
        }
        return this;
    }

    public SnackbarUtils leftAndRightDrawable(Integer leftDrawable, Integer rightDrawable) throws Resources.NotFoundException {
        if (getSnackbar() != null) {
            Drawable drawableLeft = null;
            Drawable drawableRight = null;
            if (leftDrawable != null) {
                try {
                    drawableLeft = getSnackbar().getView().getResources().getDrawable(leftDrawable.intValue());
                } catch (Exception e) {
                }
            }
            if (rightDrawable != null) {
                try {
                    drawableRight = getSnackbar().getView().getResources().getDrawable(rightDrawable.intValue());
                } catch (Exception e2) {
                }
            }
            return leftAndRightDrawable(drawableLeft, drawableRight);
        }
        return this;
    }

    public SnackbarUtils leftAndRightDrawable(Drawable leftDrawable, Drawable rightDrawable) {
        if (getSnackbar() != null) {
            TextView message = (TextView) getSnackbar().getView().findViewById(R.id.snackbar_text);
            LinearLayout.LayoutParams paramsMessage = (LinearLayout.LayoutParams) message.getLayoutParams();
            message.setLayoutParams(new LinearLayout.LayoutParams(paramsMessage.width, paramsMessage.height, 0.0f));
            message.setCompoundDrawablePadding(message.getPaddingLeft());
            int textSize = (int) message.getTextSize();
            Log.e("Jet", "textSize:" + textSize);
            if (leftDrawable != null) {
                leftDrawable.setBounds(0, 0, textSize, textSize);
            }
            if (rightDrawable != null) {
                rightDrawable.setBounds(0, 0, textSize, textSize);
            }
            message.setCompoundDrawables(leftDrawable, null, rightDrawable, null);
            LinearLayout.LayoutParams paramsSpace = new LinearLayout.LayoutParams(-2, -2, 1.0f);
            ((SweetSnackbar.SnackbarLayout) getSnackbar().getView()).addView(new Space(getSnackbar().getView().getContext()), 1, paramsSpace);
        }
        return this;
    }

    public SnackbarUtils messageCenter() {
        if (Build.VERSION.SDK_INT >= 17 && getSnackbar() != null) {
            TextView message = (TextView) getSnackbar().getView().findViewById(R.id.snackbar_text);
            message.setTextAlignment(1);
            message.setGravity(17);
        }
        return this;
    }

    public SnackbarUtils messageRight() {
        if (Build.VERSION.SDK_INT >= 17 && getSnackbar() != null) {
            TextView message = (TextView) getSnackbar().getView().findViewById(R.id.snackbar_text);
            message.setTextAlignment(1);
            message.setGravity(21);
        }
        return this;
    }

    public SnackbarUtils addView(int layoutId, int index) {
        if (getSnackbar() != null) {
            View addView = LayoutInflater.from(getSnackbar().getView().getContext()).inflate(layoutId, (ViewGroup) null);
            return addView(addView, index);
        }
        return this;
    }

    public SnackbarUtils addView(View addView, int index) {
        if (getSnackbar() != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.gravity = 16;
            addView.setLayoutParams(params);
            ((SweetSnackbar.SnackbarLayout) getSnackbar().getView()).addView(addView, index);
        }
        return this;
    }

    public SnackbarUtils margins(int margin) {
        if (getSnackbar() != null) {
            return margins(margin, margin, margin, margin);
        }
        return this;
    }

    public SnackbarUtils margins(int left, int top, int right, int bottom) {
        if (getSnackbar() != null) {
            ViewGroup.LayoutParams params = getSnackbar().getView().getLayoutParams();
            ((ViewGroup.MarginLayoutParams) params).setMargins(left, top, right, bottom);
            getSnackbar().getView().setLayoutParams(params);
        }
        return this;
    }

    private GradientDrawable getRadiusDrawable(Drawable backgroundOri) {
        if (backgroundOri instanceof GradientDrawable) {
            return (GradientDrawable) backgroundOri;
        }
        if (!(backgroundOri instanceof ColorDrawable)) {
            return null;
        }
        int backgroundColor = ((ColorDrawable) backgroundOri).getColor();
        GradientDrawable background = new GradientDrawable();
        background.setColor(backgroundColor);
        return background;
    }

    public SnackbarUtils radius(float radius) {
        GradientDrawable background;
        if (getSnackbar() != null && (background = getRadiusDrawable(getSnackbar().getView().getBackground())) != null) {
            background.setCornerRadius(radius <= 0.0f ? 12.0f : radius);
            getSnackbar().getView().setBackgroundDrawable(background);
        }
        return this;
    }

    public SnackbarUtils radius(int radius, int strokeWidth, int strokeColor) {
        GradientDrawable background;
        if (getSnackbar() != null && (background = getRadiusDrawable(getSnackbar().getView().getBackground())) != null) {
            int radius2 = radius <= 0 ? 12 : radius;
            int strokeWidth2 = strokeWidth <= 0 ? 1 : strokeWidth >= getSnackbar().getView().findViewById(R.id.snackbar_text).getPaddingTop() ? 2 : strokeWidth;
            background.setCornerRadius(radius2);
            background.setStroke(strokeWidth2, strokeColor);
            getSnackbar().getView().setBackgroundDrawable(background);
        }
        return this;
    }

    private int calculateSnackBarHeight() {
        int SnackbarHeight = ScreenUtil.dp2px(getSnackbar().getView().getContext(), 28.0f) + ScreenUtil.sp2px(getSnackbar().getView().getContext(), 14.0f);
        Log.e("Jet", "直接获取MessageView高度:" + getSnackbar().getView().findViewById(R.id.snackbar_text).getHeight());
        return SnackbarHeight;
    }

    public SnackbarUtils above(View targetView, int contentViewTop, int marginLeft, int marginRight) {
        if (getSnackbar() != null) {
            int marginLeft2 = marginLeft <= 0 ? 0 : marginLeft;
            int marginRight2 = marginRight <= 0 ? 0 : marginRight;
            int[] locations = new int[2];
            targetView.getLocationOnScreen(locations);
            Log.e("Jet", "距离屏幕左侧:" + locations[0] + "==距离屏幕顶部:" + locations[1]);
            int snackbarHeight = calculateSnackBarHeight();
            StringBuilder sb = new StringBuilder();
            sb.append("SweetSnackbar高度:");
            sb.append(snackbarHeight);
            Log.e("Jet", sb.toString());
            if (locations[1] >= contentViewTop + snackbarHeight) {
                gravityFrameLayout(80);
                ViewGroup.LayoutParams params = getSnackbar().getView().getLayoutParams();
                ((ViewGroup.MarginLayoutParams) params).setMargins(marginLeft2, 0, marginRight2, getSnackbar().getView().getResources().getDisplayMetrics().heightPixels - locations[1]);
                getSnackbar().getView().setLayoutParams(params);
            }
        }
        return this;
    }

    public SnackbarUtils aboveCoordinatorLayout(View targetView, int contentViewTop, int marginLeft, int marginRight) {
        if (getSnackbar() != null) {
            int marginLeft2 = marginLeft <= 0 ? 0 : marginLeft;
            int marginRight2 = marginRight <= 0 ? 0 : marginRight;
            int[] locations = new int[2];
            targetView.getLocationOnScreen(locations);
            Log.e("Jet", "距离屏幕左侧:" + locations[0] + "==距离屏幕顶部:" + locations[1]);
            int snackbarHeight = calculateSnackBarHeight();
            StringBuilder sb = new StringBuilder();
            sb.append("SweetSnackbar高度:");
            sb.append(snackbarHeight);
            Log.e("Jet", sb.toString());
            if (locations[1] >= contentViewTop + snackbarHeight) {
                gravityCoordinatorLayout(80);
                ViewGroup.LayoutParams params = getSnackbar().getView().getLayoutParams();
                ((ViewGroup.MarginLayoutParams) params).setMargins(marginLeft2, 0, marginRight2, getSnackbar().getView().getResources().getDisplayMetrics().heightPixels - locations[1]);
                getSnackbar().getView().setLayoutParams(params);
            }
        }
        return this;
    }

    public SnackbarUtils bellow(View targetView, int contentViewTop, int marginLeft, int marginRight) {
        if (getSnackbar() != null) {
            int marginLeft2 = marginLeft <= 0 ? 0 : marginLeft;
            int marginRight2 = marginRight <= 0 ? 0 : marginRight;
            int[] locations = new int[2];
            targetView.getLocationOnScreen(locations);
            int snackbarHeight = calculateSnackBarHeight();
            int screenHeight = ScreenUtil.getScreenHeight(getSnackbar().getView().getContext());
            if (Build.VERSION.SDK_INT >= 21) {
                if (locations[1] + targetView.getHeight() >= contentViewTop && locations[1] + targetView.getHeight() + snackbarHeight + 2 <= screenHeight) {
                    gravityFrameLayout(80);
                    ViewGroup.LayoutParams params = getSnackbar().getView().getLayoutParams();
                    ((ViewGroup.MarginLayoutParams) params).setMargins(marginLeft2, 0, marginRight2, screenHeight - (((locations[1] + targetView.getHeight()) + snackbarHeight) + 2));
                    getSnackbar().getView().setLayoutParams(params);
                }
            } else if (locations[1] + targetView.getHeight() >= contentViewTop && locations[1] + targetView.getHeight() + snackbarHeight <= screenHeight) {
                gravityFrameLayout(80);
                ViewGroup.LayoutParams params2 = getSnackbar().getView().getLayoutParams();
                ((ViewGroup.MarginLayoutParams) params2).setMargins(marginLeft2, 0, marginRight2, screenHeight - ((locations[1] + targetView.getHeight()) + snackbarHeight));
                getSnackbar().getView().setLayoutParams(params2);
            }
        }
        return this;
    }

    public SnackbarUtils bellowCoordinatorLayout(View targetView, int contentViewTop, int marginLeft, int marginRight) {
        if (getSnackbar() != null) {
            int marginLeft2 = marginLeft <= 0 ? 0 : marginLeft;
            int marginRight2 = marginRight <= 0 ? 0 : marginRight;
            int[] locations = new int[2];
            targetView.getLocationOnScreen(locations);
            int snackbarHeight = calculateSnackBarHeight();
            int screenHeight = ScreenUtil.getScreenHeight(getSnackbar().getView().getContext());
            if (Build.VERSION.SDK_INT >= 21) {
                if (locations[1] + targetView.getHeight() >= contentViewTop && locations[1] + targetView.getHeight() + snackbarHeight + 2 <= screenHeight) {
                    gravityCoordinatorLayout(80);
                    ViewGroup.LayoutParams params = getSnackbar().getView().getLayoutParams();
                    ((ViewGroup.MarginLayoutParams) params).setMargins(marginLeft2, 0, marginRight2, screenHeight - (((locations[1] + targetView.getHeight()) + snackbarHeight) + 2));
                    getSnackbar().getView().setLayoutParams(params);
                }
            } else if (locations[1] + targetView.getHeight() >= contentViewTop && locations[1] + targetView.getHeight() + snackbarHeight <= screenHeight) {
                gravityCoordinatorLayout(80);
                ViewGroup.LayoutParams params2 = getSnackbar().getView().getLayoutParams();
                ((ViewGroup.MarginLayoutParams) params2).setMargins(marginLeft2, 0, marginRight2, screenHeight - ((locations[1] + targetView.getHeight()) + snackbarHeight));
                getSnackbar().getView().setLayoutParams(params2);
            }
        }
        return this;
    }

    public SnackbarUtils anim(int animateIn, int animateOut) {
        if (getSnackbar() != null) {
            getSnackbar().setAnimations(animateIn, animateOut);
        }
        return this;
    }

    public void show() {
        Log.e("Jet", "show()");
        if (getSnackbar() != null) {
            Log.e("Jet", "show");
            getSnackbar().show();
        } else {
            Log.e("Jet", "已经被回收");
        }
    }
}
