package com.jude.utils;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLConnection;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;
import org.apache.http.protocol.HTTP;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes2.dex */
public class JUtils {
    public static boolean DEBUG = false;
    public static String TAG;
    private static Application mApplicationContent;

    public static void initialize(Application app) {
        mApplicationContent = app;
    }

    public static void setDebug(boolean isDebug, String TAG2) {
        TAG = TAG2;
        DEBUG = isDebug;
    }

    public static Application getApplication() {
        return mApplicationContent;
    }

    public static void Log(String TAG2, String text) {
        if (DEBUG) {
            Log.i(TAG2, text);
        }
    }

    public static void Log(String text) {
        if (DEBUG) {
            Log.i(TAG, text);
        }
    }

    public static void Toast(String text) {
        Toast.makeText(mApplicationContent, text, 0).show();
    }

    public static void ToastLong(String text) {
        Toast.makeText(mApplicationContent, text, 1).show();
    }

    public static int dip2px(float dpValue) {
        float scale = mApplicationContent.getResources().getDisplayMetrics().density;
        return (int) ((dpValue * scale) + 0.5f);
    }

    public static int px2dip(float pxValue) {
        float scale = mApplicationContent.getResources().getDisplayMetrics().density;
        return (int) ((pxValue / scale) + 0.5f);
    }

    public static int getScreenWidth() {
        DisplayMetrics dm = mApplicationContent.getResources().getDisplayMetrics();
        return dm.widthPixels;
    }

    public static int getScreenHeight() {
        DisplayMetrics dm = mApplicationContent.getResources().getDisplayMetrics();
        return dm.heightPixels - getStatusBarHeight();
    }

    public static int getScreenHeightWithStatusBar() {
        DisplayMetrics dm = mApplicationContent.getResources().getDisplayMetrics();
        return dm.heightPixels;
    }

    public static int getNavigationBarHeight() throws Resources.NotFoundException {
        int resourceId = mApplicationContent.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        if (resourceId <= 0) {
            return 0;
        }
        int result = mApplicationContent.getResources().getDimensionPixelSize(resourceId);
        return result;
    }

    public static int getStatusBarHeight() throws Resources.NotFoundException {
        int resourceId = mApplicationContent.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId <= 0) {
            return 0;
        }
        int result = mApplicationContent.getResources().getDimensionPixelSize(resourceId);
        return result;
    }

    public static int getActionBarHeight() {
        TypedValue tv2 = new TypedValue();
        if (!mApplicationContent.getTheme().resolveAttribute(android.R.attr.actionBarSize, tv2, true)) {
            return 0;
        }
        int actionBarHeight = TypedValue.complexToDimensionPixelSize(tv2.data, mApplicationContent.getResources().getDisplayMetrics());
        return actionBarHeight;
    }

    public static void closeInputMethod(Activity act) {
        View view = act.getCurrentFocus();
        if (view != null) {
            ((InputMethodManager) mApplicationContent.getSystemService("input_method")).hideSoftInputFromWindow(view.getWindowToken(), 2);
        }
    }

    public static boolean isBackground() throws SecurityException {
        ActivityManager am = (ActivityManager) mApplicationContent.getSystemService("activity");
        List<ActivityManager.RunningTaskInfo> tasks = am.getRunningTasks(1);
        if (!tasks.isEmpty()) {
            ComponentName topActivity = tasks.get(0).topActivity;
            if (!topActivity.getPackageName().equals(mApplicationContent.getPackageName())) {
                return true;
            }
        }
        return false;
    }

    public static void copyToClipboard(String text) {
        if (Build.VERSION.SDK_INT >= 11) {
            ClipboardManager cbm = (ClipboardManager) mApplicationContent.getSystemService("clipboard");
            cbm.setPrimaryClip(ClipData.newPlainText(mApplicationContent.getPackageName(), text));
        } else {
            android.text.ClipboardManager cbm2 = (android.text.ClipboardManager) mApplicationContent.getSystemService("clipboard");
            cbm2.setText(text);
        }
    }

    public static SharedPreferences getSharedPreference() {
        Application application = mApplicationContent;
        return application.getSharedPreferences(application.getPackageName(), 0);
    }

    public static SharedPreferences getSharedPreference(String name) {
        return mApplicationContent.getSharedPreferences(name, 0);
    }

    public static SharedPreferences getSharedPreference(String name, int mode) {
        return mApplicationContent.getSharedPreferences(name, mode);
    }

    public static double distance(double jingdu1, double weidu1, double jingdu2, double weidu2) {
        double weidu12 = (weidu1 * 3.141592653589793d) / 180.0d;
        double weidu22 = (weidu2 * 3.141592653589793d) / 180.0d;
        double a = weidu12 - weidu22;
        double b = ((jingdu1 - jingdu2) * 3.141592653589793d) / 180.0d;
        double sa2 = Math.sin(a / 2.0d);
        double sb2 = Math.sin(b / 2.0d);
        double d = 2.0d * 6378137.0d * Math.asin(Math.sqrt((sa2 * sa2) + (Math.cos(weidu12) * Math.cos(weidu22) * sb2 * sb2)));
        return d;
    }

    public static boolean isNetWorkAvilable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) mApplicationContent.getSystemService("connectivity");
        NetworkInfo activeNetInfo = connectivityManager.getActiveNetworkInfo();
        if (activeNetInfo == null || !activeNetInfo.isAvailable()) {
            return false;
        }
        return true;
    }

    public static int getAppVersionCode() throws PackageManager.NameNotFoundException {
        try {
            PackageManager mPackageManager = mApplicationContent.getPackageManager();
            PackageInfo _info = mPackageManager.getPackageInfo(mApplicationContent.getPackageName(), 0);
            return _info.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }

    public static String getAppVersionName() throws PackageManager.NameNotFoundException {
        try {
            PackageManager mPackageManager = mApplicationContent.getPackageManager();
            PackageInfo _info = mPackageManager.getPackageInfo(mApplicationContent.getPackageName(), 0);
            return _info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    public static Bitmap BitmapZoom(Bitmap b, float x, float y) {
        int w = b.getWidth();
        int h = b.getHeight();
        float sx = x / w;
        float sy = y / h;
        Matrix matrix = new Matrix();
        matrix.postScale(sx, sy);
        Bitmap resizeBmp = Bitmap.createBitmap(b, 0, 0, w, h, matrix, true);
        return resizeBmp;
    }

    public static String MD5(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md5 = null;
        try {
            md5 = MessageDigest.getInstance(MessageDigestAlgorithms.MD5);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        md5.update(data);
        byte[] m = md5.digest();
        return Base64.encodeToString(m, 0);
    }

    public static String getStringFromAssets(String fileName) throws IOException {
        try {
            InputStreamReader inputReader = new InputStreamReader(mApplicationContent.getResources().getAssets().open(fileName));
            BufferedReader bufReader = new BufferedReader(inputReader);
            String Result = "";
            while (true) {
                String line = bufReader.readLine();
                if (line != null) {
                    Result = Result + line;
                } else {
                    return Result;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static Uri getUriFromRes(int id) {
        return Uri.parse("android.resource://" + mApplicationContent.getResources().getResourcePackageName(id) + MqttTopic.TOPIC_LEVEL_SEPARATOR + mApplicationContent.getResources().getResourceTypeName(id) + MqttTopic.TOPIC_LEVEL_SEPARATOR + mApplicationContent.getResources().getResourceEntryName(id));
    }

    public static String sendPost(String url, String param) throws IOException {
        PrintWriter out = null;
        BufferedReader in = null;
        String result = "";
        try {
            try {
                try {
                    URL realUrl = new URL(url);
                    URLConnection conn = realUrl.openConnection();
                    conn.setRequestProperty("accept", "*/*");
                    conn.setRequestProperty("connection", HTTP.CONN_KEEP_ALIVE);
                    conn.setDoOutput(true);
                    conn.setDoInput(true);
                    out = new PrintWriter(conn.getOutputStream());
                    out.print(param);
                    out.flush();
                    in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    while (true) {
                        String line = in.readLine();
                        if (line == null) {
                            break;
                        }
                        result = result + line;
                    }
                    out.close();
                    in.close();
                } catch (Exception e) {
                    e.printStackTrace();
                    if (out != null) {
                        out.close();
                    }
                    if (in != null) {
                        in.close();
                    }
                }
            } catch (Throwable th) {
                if (out != null) {
                    try {
                        out.close();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        throw th;
                    }
                }
                if (in != null) {
                    in.close();
                }
                throw th;
            }
        } catch (IOException ex2) {
            ex2.printStackTrace();
        }
        return result;
    }
}
