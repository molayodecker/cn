package com.tbtech.lynn.sell.c;

import android.os.Environment;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes2.dex */
public final class c {
    private static boolean a = false;
    private static StringBuffer b = new StringBuffer();
    private static final SimpleDateFormat c = new SimpleDateFormat("[yyyy-MM-dd hh:mm:ss.SSS]");

    public static void a() {
        try {
            File file = new File(Environment.getExternalStorageDirectory().getCanonicalFile() + "/TBLog.txt");
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void a(String str) throws IOException {
        File file;
        try {
            if (Environment.getExternalStorageState().equals("mounted")) {
                File externalStorageDirectory = Environment.getExternalStorageDirectory();
                if (new File(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt").exists()) {
                    file = new File(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt");
                    if (new FileInputStream(file).available() > 10485760) {
                        file.delete();
                    }
                    FileOutputStream fileOutputStream = new FileOutputStream(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt", true);
                    fileOutputStream.write(str.getBytes());
                    fileOutputStream.close();
                }
                file = new File(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt");
                file.createNewFile();
                FileOutputStream fileOutputStream2 = new FileOutputStream(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt", true);
                fileOutputStream2.write(str.getBytes());
                fileOutputStream2.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void a(String str, String str2) throws IOException {
        File file;
        String str3 = String.valueOf(c.format(new Date())) + " ~ " + str2;
        Log.i(str, str3);
        b.append(str);
        b.append(" --- ");
        b.append(str3);
        b.append("\r\n");
        StringBuffer stringBuffer = b;
        if (stringBuffer == null || stringBuffer.length() <= 512) {
            return;
        }
        String string = b.toString();
        try {
            if (Environment.getExternalStorageState().equals("mounted")) {
                File externalStorageDirectory = Environment.getExternalStorageDirectory();
                if (new File(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt").exists()) {
                    file = new File(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt");
                    if (new FileInputStream(file).available() > 10485760) {
                        file.delete();
                    }
                    FileOutputStream fileOutputStream = new FileOutputStream(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt", true);
                    fileOutputStream.write(string.getBytes());
                    fileOutputStream.close();
                } else {
                    file = new File(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt");
                }
                file.createNewFile();
                FileOutputStream fileOutputStream2 = new FileOutputStream(String.valueOf(externalStorageDirectory.getCanonicalPath()) + "/CustomerLog.txt", true);
                fileOutputStream2.write(string.getBytes());
                fileOutputStream2.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        b.setLength(0);
    }

    private static void b() {
        try {
            File file = new File(Environment.getExternalStorageDirectory().getCanonicalFile() + "/TBLog.txt");
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
