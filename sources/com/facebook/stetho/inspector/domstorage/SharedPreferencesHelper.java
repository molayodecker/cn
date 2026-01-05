package com.facebook.stetho.inspector.domstorage;

import android.content.Context;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import org.json.JSONArray;
import org.json.JSONException;

/* loaded from: classes2.dex */
public class SharedPreferencesHelper {
    private static final String PREFS_SUFFIX = ".xml";

    private SharedPreferencesHelper() {
    }

    public static List<String> getSharedPreferenceTags(Context context) {
        ArrayList<String> tags = new ArrayList<>();
        String rootPath = context.getApplicationInfo().dataDir + "/shared_prefs";
        File root = new File(rootPath);
        if (root.exists()) {
            for (File file : root.listFiles()) {
                String fileName = file.getName();
                if (fileName.endsWith(PREFS_SUFFIX)) {
                    tags.add(fileName.substring(0, fileName.length() - PREFS_SUFFIX.length()));
                }
            }
        }
        Collections.sort(tags);
        return tags;
    }

    public static String valueToString(Object value) {
        if (value != null) {
            if (value instanceof Set) {
                JSONArray array = new JSONArray();
                for (String entry : (Set) value) {
                    array.put(entry);
                }
                return array.toString();
            }
            return value.toString();
        }
        return null;
    }

    @Nullable
    public static Object valueFromString(String newValue, Object existingValue) throws IllegalArgumentException {
        if (existingValue instanceof Integer) {
            return Integer.valueOf(Integer.parseInt(newValue));
        }
        if (existingValue instanceof Long) {
            return Long.valueOf(Long.parseLong(newValue));
        }
        if (existingValue instanceof Float) {
            return Float.valueOf(Float.parseFloat(newValue));
        }
        if (existingValue instanceof Boolean) {
            return parseBoolean(newValue);
        }
        if (existingValue instanceof String) {
            return newValue;
        }
        if (existingValue instanceof Set) {
            try {
                JSONArray obj = new JSONArray(newValue);
                int objN = obj.length();
                HashSet<String> set = new HashSet<>(objN);
                for (int i = 0; i < objN; i++) {
                    set.add(obj.getString(i));
                }
                return set;
            } catch (JSONException e) {
                throw new IllegalArgumentException(e);
            }
        }
        throw new IllegalArgumentException("Unsupported type: " + existingValue.getClass().getName());
    }

    private static Boolean parseBoolean(String s) throws IllegalArgumentException {
        if (ConfigUtil.WX_FACE_YONG.equals(s) || ConfigData.CONFIG_TRUE.equalsIgnoreCase(s)) {
            return Boolean.TRUE;
        }
        if (ConfigUtil.WX_FACE_YONG_UNKNOW.equals(s) || ConfigData.CONFIG_FALSE.equalsIgnoreCase(s)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Expected boolean, got " + s);
    }
}
