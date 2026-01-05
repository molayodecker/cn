package com.tbtech.lynn.sell.c;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes2.dex */
public final class n {
    private static SharedPreferences a = null;
    private static SharedPreferences.Editor b = null;
    private static final String c = "SAVE_DATA_UTIL";
    private static final int d = -102030;

    public static String a(String str) {
        SharedPreferences sharedPreferences = a;
        return sharedPreferences != null ? q.b(sharedPreferences.getString(q.a(str), "")) : "";
    }

    public static void a(Context context) {
        if (context == null || a != null) {
            return;
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences(q.a(c), 0);
        a = sharedPreferences;
        b = sharedPreferences.edit();
    }

    public static void a(String str, int i) {
        SharedPreferences.Editor editor = b;
        if (editor != null) {
            editor.putInt(q.a(str), i);
            b.commit();
        }
    }

    public static void a(String str, String str2) {
        SharedPreferences.Editor editor = b;
        if (editor != null) {
            editor.putString(q.a(str), q.a(str2));
            b.commit();
        }
    }

    public static void a(String str, boolean z) {
        SharedPreferences.Editor editor = b;
        if (editor != null) {
            editor.putBoolean(q.a(str), z);
            b.commit();
        }
    }

    private static int b(String str) {
        SharedPreferences sharedPreferences = a;
        return sharedPreferences != null ? sharedPreferences.getInt(q.a(str), d) : d;
    }

    public static int b(String str, int i) {
        SharedPreferences sharedPreferences = a;
        return sharedPreferences != null ? sharedPreferences.getInt(q.a(str), i) : i;
    }

    public static String b(String str, String str2) {
        SharedPreferences sharedPreferences = a;
        return sharedPreferences != null ? q.b(sharedPreferences.getString(q.a(str), str2)) : "";
    }

    public static boolean b(String str, boolean z) {
        SharedPreferences sharedPreferences = a;
        return sharedPreferences != null ? sharedPreferences.getBoolean(q.a(str), z) : z;
    }

    private static boolean c(String str) {
        SharedPreferences sharedPreferences = a;
        if (sharedPreferences != null) {
            return sharedPreferences.getBoolean(q.a(str), false);
        }
        return false;
    }
}
