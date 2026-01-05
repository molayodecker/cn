package com.qiniu.android.utils;

import android.util.Log;

/* loaded from: classes2.dex */
public class LogUtil {
    private static boolean showLog = true;
    private static int showLevel = 2;

    public static int v(String msg) {
        return println(2, null, msg, null);
    }

    public static int v(String tag, String msg) {
        return println(2, tag, msg, null);
    }

    public static int v(String tag, String msg, Throwable tr) {
        return println(2, tag, msg, tr);
    }

    public static int d(String msg) {
        return println(3, null, msg, null);
    }

    public static int d(String tag, String msg) {
        return println(3, tag, msg, null);
    }

    public static int d(String tag, String msg, Throwable tr) {
        return println(3, tag, msg, tr);
    }

    public static int i(String msg) {
        return println(4, null, msg, null);
    }

    public static int i(String tag, String msg) {
        return println(4, tag, msg, null);
    }

    public static int i(String tag, String msg, Throwable tr) {
        return println(4, tag, msg, tr);
    }

    public static int w(String msg) {
        return println(5, null, msg, null);
    }

    public static int w(String tag, String msg) {
        return println(5, tag, msg, null);
    }

    public static int w(String tag, String msg, Throwable tr) {
        return println(5, tag, msg, tr);
    }

    public static int w(String tag, Throwable tr) {
        return println(5, tag, null, tr);
    }

    public static int e(String msg) {
        return println(6, null, msg, null);
    }

    public static int e(String tag, String msg) {
        return println(6, tag, msg, null);
    }

    public static int e(String tag, String msg, Throwable tr) {
        return println(6, tag, msg, tr);
    }

    private static int println(int logLevel, String tag, String msg, Throwable tr) {
        if (!shouldLog(logLevel, tag, msg, tr)) {
            return -1;
        }
        switch (logLevel) {
            case 2:
                if (tr == null) {
                    return Log.v(recreateLogTag(tag), recreateLogMessage(msg));
                }
                return Log.v(recreateLogTag(tag), recreateLogMessage(msg), tr);
            case 3:
                if (tr == null) {
                    return Log.d(recreateLogTag(tag), recreateLogMessage(msg));
                }
                return Log.d(recreateLogTag(tag), recreateLogMessage(msg), tr);
            case 4:
                if (tr == null) {
                    return Log.i(recreateLogTag(tag), recreateLogMessage(msg));
                }
                return Log.i(recreateLogTag(tag), recreateLogMessage(msg), tr);
            case 5:
                if (tr == null) {
                    return Log.w(recreateLogTag(tag), recreateLogMessage(msg));
                }
                return Log.w(recreateLogTag(tag), recreateLogMessage(msg), tr);
            case 6:
                if (tr == null) {
                    return Log.e(recreateLogTag(tag), recreateLogMessage(msg));
                }
                return Log.e(recreateLogTag(tag), recreateLogMessage(msg), tr);
            default:
                return -1;
        }
    }

    private static boolean shouldLog(int logLevel, String tag, String msg, Throwable tr) {
        if (logLevel < showLevel) {
            return false;
        }
        if ((msg == null || msg.length() == 0) && tr == null) {
            return false;
        }
        return showLog;
    }

    private static String recreateLogTag(String tag) {
        String tagp;
        if (tag != null) {
            tagp = tag + ":";
        } else {
            tagp = "";
        }
        StackTraceElement[] elements = Thread.currentThread().getStackTrace();
        if (elements.length > 5 && elements[5] != null) {
            String fileName = elements[5].getFileName() != null ? elements[5].getFileName() : "?";
            int lineNumber = elements[5].getLineNumber();
            return "[QiNiu:" + tagp + fileName + ":" + lineNumber + "]";
        }
        return "[QiNiu:]" + tagp + "]";
    }

    private static String recreateLogMessage(String msg) {
        return msg != null ? msg : "";
    }
}
