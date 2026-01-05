package com.qiniu.android.bigdata.pipeline;

import com.qiniu.android.utils.FastDatePrinter;
import com.qiniu.android.utils.Json;
import java.lang.reflect.Field;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes2.dex */
public final class Points {
    private static String buildString(Object v) {
        if (v == null) {
            return null;
        }
        if ((v instanceof Integer) || (v instanceof Long) || (v instanceof Float) || (v instanceof Double) || (v instanceof Boolean)) {
            String str = v.toString();
            return str;
        }
        if (v instanceof String) {
            String str2 = ((String) v).replace("\n", "\\n").replace("\t", "\\t");
            return str2;
        }
        if (v instanceof Collection) {
            String str3 = Json.encodeList((Collection) v);
            return str3;
        }
        if (v instanceof Map) {
            String str4 = Json.encodeMap((Map) v);
            return str4;
        }
        if (!(v instanceof Date)) {
            String str5 = v.toString();
            return str5;
        }
        String str6 = LazyHolder.INSTANCE.format((Date) v);
        return str6;
    }

    public static <V> StringBuilder formatPoint(Map<String, V> data, StringBuilder builder) {
        for (Map.Entry<String, V> it : data.entrySet()) {
            builder.append(it.getKey());
            builder.append("=");
            builder.append(buildString(it.getValue()));
            builder.append("\t");
        }
        builder.replace(builder.length() - 1, builder.length(), "\n");
        return builder;
    }

    public static StringBuilder formatPoint(Object obj, StringBuilder builder) throws IllegalAccessException, IllegalArgumentException {
        Class cls = obj.getClass();
        Field[] fields = cls.getDeclaredFields();
        new Points();
        Map<String, Object> map = new HashMap<>();
        for (Field f : fields) {
            try {
                Object v = f.get(obj);
                map.put(f.getName(), v);
            } catch (IllegalAccessException e) {
            }
        }
        return formatPoint((Map) map, builder);
    }

    public static <V> StringBuilder formatPoints(Map<String, V>[] data) {
        StringBuilder builder = new StringBuilder();
        for (Map<String, V> aData : data) {
            formatPoint((Map) aData, builder);
        }
        return builder;
    }

    public static StringBuilder formatPoints(Object[] data) throws IllegalAccessException, IllegalArgumentException {
        StringBuilder builder = new StringBuilder();
        for (Object aData : data) {
            formatPoint(aData, builder);
        }
        return builder;
    }

    public static <V> StringBuilder formatPoints(List<Map<String, V>> data) {
        StringBuilder builder = new StringBuilder();
        for (Map<String, V> aData : data) {
            formatPoint((Map) aData, builder);
        }
        return builder;
    }

    public static <V> StringBuilder formatPointsObjects(List<V> data) throws IllegalAccessException, IllegalArgumentException {
        StringBuilder builder = new StringBuilder();
        for (Object aData : data) {
            formatPoint(aData, builder);
        }
        return builder;
    }

    private static class LazyHolder {
        private static final FastDatePrinter INSTANCE = new FastDatePrinter("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Calendar.getInstance().getTimeZone(), Locale.getDefault());

        private LazyHolder() {
        }
    }
}
