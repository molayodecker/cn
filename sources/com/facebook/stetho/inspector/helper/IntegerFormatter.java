package com.facebook.stetho.inspector.helper;

import android.os.Build;
import android.view.ViewDebug;

/* loaded from: classes2.dex */
public class IntegerFormatter {
    private static IntegerFormatter cachedFormatter;

    public static IntegerFormatter getInstance() {
        if (cachedFormatter == null) {
            synchronized (IntegerFormatter.class) {
                if (cachedFormatter == null) {
                    if (Build.VERSION.SDK_INT >= 21) {
                        cachedFormatter = new IntegerFormatterWithHex();
                    } else {
                        cachedFormatter = new IntegerFormatter();
                    }
                }
            }
        }
        return cachedFormatter;
    }

    private IntegerFormatter() {
    }

    public String format(Integer integer, ViewDebug.ExportedProperty annotation) {
        return String.valueOf(integer);
    }

    private static class IntegerFormatterWithHex extends IntegerFormatter {
        private IntegerFormatterWithHex() {
            super();
        }

        @Override // com.facebook.stetho.inspector.helper.IntegerFormatter
        public String format(Integer integer, ViewDebug.ExportedProperty annotation) {
            if (annotation != null && annotation.formatToHexString()) {
                return "0x" + Integer.toHexString(integer.intValue());
            }
            return super.format(integer, annotation);
        }
    }
}
