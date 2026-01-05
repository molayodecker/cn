package com.qiniu.android.utils;

import java.util.Collection;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class Json {
    public static String encodeMap(Map map) {
        JSONObject obj = new JSONObject(map);
        return obj.toString();
    }

    public static String encodeList(Collection collection) {
        JSONArray array = new JSONArray(collection);
        return array.toString();
    }
}
