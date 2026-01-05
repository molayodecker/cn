package com.epton.sdk.a;

import android.content.Context;
import android.util.Log;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes2.dex */
public class c {
    private static final String a = "Loggers";
    private static String b = null;
    private static SimpleDateFormat c = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
    private static Date d = new Date();
    private static String e;

    public static void a(Context context) {
        b(context);
    }

    public static void a(String str) throws Throwable {
        b(str);
    }

    private static void b(Context context) {
        b = context.getExternalFilesDir(null).getPath() + File.separator + "log";
        e = b + File.separator + "log_" + c.format(new Date()) + ".log";
        File file = new File(b);
        if (file.exists()) {
            return;
        }
        file.mkdirs();
    }

    private static void b(String str) throws Throwable {
        BufferedWriter bufferedWriter;
        if (b == null) {
            Log.e(a, "logPath == null ，未初始化");
            return;
        }
        c.applyPattern("yyyy-MM-dd HH:mm:ss:SSS");
        String str2 = c.format(new Date()) + " " + str + "\n";
        BufferedWriter bufferedWriter2 = null;
        try {
            try {
                try {
                    bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(e, true)));
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
                try {
                    bufferedWriter.write(str2);
                    bufferedWriter.close();
                } catch (FileNotFoundException e3) {
                    e = e3;
                    bufferedWriter2 = bufferedWriter;
                    e.printStackTrace();
                    if (bufferedWriter2 != null) {
                        bufferedWriter2.close();
                    }
                } catch (IOException e4) {
                    e = e4;
                    bufferedWriter2 = bufferedWriter;
                    e.printStackTrace();
                    if (bufferedWriter2 != null) {
                        bufferedWriter2.close();
                    }
                } catch (Throwable th) {
                    th = th;
                    bufferedWriter2 = bufferedWriter;
                    if (bufferedWriter2 != null) {
                        try {
                            bufferedWriter2.close();
                        } catch (IOException e5) {
                            e5.printStackTrace();
                        }
                    }
                    throw th;
                }
            } catch (FileNotFoundException e6) {
                e = e6;
            } catch (IOException e7) {
                e = e7;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }
}
