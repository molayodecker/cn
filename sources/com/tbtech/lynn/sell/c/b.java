package com.tbtech.lynn.sell.c;

import java.io.IOException;
import java.util.Map;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class b {
    public static String a(Map map) {
        if (map == null) {
            return "";
        }
        String str = "{";
        for (Map.Entry entry : map.entrySet()) {
            String str2 = (String) entry.getKey();
            Object value = entry.getValue();
            if (str.length() > 1) {
                str = String.valueOf(str) + ",";
            }
            String str3 = String.valueOf(str) + "\"" + str2 + "\":";
            str = value instanceof String ? String.valueOf(str3) + "\"" + String.valueOf(value) + "\"" : String.valueOf(str3) + String.valueOf(value);
        }
        return String.valueOf(str) + "}";
    }

    public static String a(Response response) {
        if (response == null) {
            return "";
        }
        try {
            try {
                return response.body().string();
            } catch (IOException e) {
                e.printStackTrace();
                return "";
            }
        } catch (Throwable th) {
            return "";
        }
    }

    public static String a(JSONObject jSONObject, String str) {
        if (jSONObject != null && jSONObject.has(str)) {
            try {
                return jSONObject.getString(str);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return "";
    }

    public static JSONObject a(String str) {
        if (b(str)) {
            try {
                return new JSONObject(str);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static int b(JSONObject jSONObject, String str) {
        if (jSONObject != null && jSONObject.has(str)) {
            try {
                return jSONObject.getInt(str);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return -1;
    }

    public static boolean b(String str) {
        return str != null && str.startsWith("{") && str.endsWith("}");
    }

    private static float c(JSONObject jSONObject, String str) {
        if (jSONObject != null && jSONObject.has(str) && str != null) {
            try {
                return (float) jSONObject.getDouble(str);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return 0.0f;
    }

    private static double d(JSONObject jSONObject, String str) {
        if (jSONObject != null && str != null && jSONObject.has(str)) {
            try {
                return (float) jSONObject.getDouble(str);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return 0.0d;
    }

    private static boolean e(JSONObject jSONObject, String str) {
        if (jSONObject != null && str != null && jSONObject.has(str)) {
            try {
                return jSONObject.getBoolean(str);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}
