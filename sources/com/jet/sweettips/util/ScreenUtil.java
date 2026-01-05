package com.jet.sweettips.util;

import android.app.Activity;
import android.app.ActivityGroup;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import androidx.appcompat.R;
import androidx.appcompat.app.AppCompatActivity;

/* loaded from: classes2.dex */
public class ScreenUtil {
    private static int mStatusHeight = -1;

    private ScreenUtil() {
        throw new UnsupportedOperationException("cannot be instantiated");
    }

    public static int dp2px(Context ctx, float dpValue) {
        float density = ctx.getResources().getDisplayMetrics().density;
        return (int) ((dpValue * density) + 0.5f);
    }

    public static int sp2px(Context ctx, float spValue) {
        float scaledDensity = ctx.getResources().getDisplayMetrics().scaledDensity;
        return (int) ((spValue * scaledDensity) + 0.5f);
    }

    public static int getScreenWidth(Context context) {
        WindowManager manager = (WindowManager) context.getSystemService("window");
        Display display = manager.getDefaultDisplay();
        return display.getWidth();
    }

    public static int getScreenHeight(Context context) {
        WindowManager manager = (WindowManager) context.getSystemService("window");
        Display display = manager.getDefaultDisplay();
        return display.getHeight();
    }

    public static int getStatusHeight(Context context) {
        int i = mStatusHeight;
        if (i != -1) {
            return i;
        }
        try {
            int resourceId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resourceId > 0) {
                mStatusHeight = context.getResources().getDimensionPixelSize(resourceId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mStatusHeight;
    }

    public static Bitmap snapShotWithoutStatusBar(Activity activity) {
        View view = activity.getWindow().getDecorView();
        view.setDrawingCacheEnabled(true);
        view.buildDrawingCache();
        Bitmap bmp = view.getDrawingCache();
        if (bmp == null) {
            return null;
        }
        Rect frame = new Rect();
        activity.getWindow().getDecorView().getWindowVisibleDisplayFrame(frame);
        int statusBarHeight = frame.top;
        Bitmap bp = Bitmap.createBitmap(bmp, 0, statusBarHeight, bmp.getWidth(), bmp.getHeight() - statusBarHeight);
        view.destroyDrawingCache();
        view.setDrawingCacheEnabled(false);
        return bp;
    }

    public static int getActionBarHeight(Context context) {
        int actionBarHeight = 0;
        if ((context instanceof AppCompatActivity) && ((AppCompatActivity) context).getSupportActionBar() != null) {
            Log.d("isAppCompatActivity", "==AppCompatActivity");
            actionBarHeight = ((AppCompatActivity) context).getSupportActionBar().getHeight();
        } else if ((context instanceof Activity) && ((Activity) context).getActionBar() != null) {
            Log.d("isActivity", "==Activity");
            actionBarHeight = ((Activity) context).getActionBar().getHeight();
        } else if (context instanceof ActivityGroup) {
            Log.d("ActivityGroup", "==ActivityGroup");
            if ((((ActivityGroup) context).getCurrentActivity() instanceof AppCompatActivity) && ((AppCompatActivity) ((ActivityGroup) context).getCurrentActivity()).getSupportActionBar() != null) {
                actionBarHeight = ((AppCompatActivity) ((ActivityGroup) context).getCurrentActivity()).getSupportActionBar().getHeight();
            } else if ((((ActivityGroup) context).getCurrentActivity() instanceof Activity) && ((ActivityGroup) context).getCurrentActivity().getActionBar() != null) {
                actionBarHeight = ((ActivityGroup) context).getCurrentActivity().getActionBar().getHeight();
            }
        }
        if (actionBarHeight != 0) {
            return actionBarHeight;
        }
        TypedValue tv2 = new TypedValue();
        if (context.getTheme().resolveAttribute(R.attr.actionBarSize, tv2, true)) {
            if (context.getTheme().resolveAttribute(R.attr.actionBarSize, tv2, true)) {
                actionBarHeight = TypedValue.complexToDimensionPixelSize(tv2.data, context.getResources().getDisplayMetrics());
            }
        } else if (Build.VERSION.SDK_INT >= 11) {
            if (context.getTheme().resolveAttribute(android.R.attr.actionBarSize, tv2, true)) {
                actionBarHeight = TypedValue.complexToDimensionPixelSize(tv2.data, context.getResources().getDisplayMetrics());
            }
        } else if (context.getTheme().resolveAttribute(R.attr.actionBarSize, tv2, true)) {
            actionBarHeight = TypedValue.complexToDimensionPixelSize(tv2.data, context.getResources().getDisplayMetrics());
        }
        Log.d("actionBarHeight", "====" + actionBarHeight);
        return actionBarHeight;
    }

    public static void setMargins(View v, int l, int t, int r, int b) {
        if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            p.setMargins(l, t, r, b);
            v.requestLayout();
        }
    }
}
