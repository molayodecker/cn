package com.qiniu.android.utils;

import android.app.Application;
import android.content.Context;

/* loaded from: classes2.dex */
public final class ContextGetter {
    public static Context applicationContext() {
        try {
            Application app = getApplicationUsingReflection();
            return app.getApplicationContext();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Application getApplicationUsingReflection() throws Exception {
        return (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, (Object[]) null);
    }
}
