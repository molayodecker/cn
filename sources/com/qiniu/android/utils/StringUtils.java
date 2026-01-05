package com.qiniu.android.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UnsupportedEncodingException;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class StringUtils {
    public static String join(String[] array, String sep) {
        if (array == null) {
            return null;
        }
        int arraySize = array.length;
        int sepSize = 0;
        if (sep != null && !sep.equals("")) {
            sepSize = sep.length();
        }
        int bufSize = 0;
        if (arraySize != 0) {
            bufSize = ((array[0] == null ? 16 : array[0].length()) + sepSize) * arraySize;
        }
        StringBuilder buf = new StringBuilder(bufSize);
        for (int i = 0; i < arraySize; i++) {
            if (i > 0) {
                buf.append(sep);
            }
            if (array[i] != null) {
                buf.append(array[i]);
            }
        }
        return buf.toString();
    }

    public static String jsonJoin(String[] array) {
        int arraySize = array.length;
        if (array[0] == null) {
            array[0] = "";
        }
        int bufSize = (array[0].length() + 3) * arraySize;
        StringBuilder buf = new StringBuilder(bufSize);
        for (int i = 0; i < arraySize; i++) {
            if (i > 0) {
                buf.append(',');
            }
            buf.append('\"');
            buf.append(array[i]);
            buf.append('\"');
        }
        return buf.toString();
    }

    public static String jsonJoin(Long[] array) {
        return jsonJoin(longToString(array));
    }

    public static String[] longToString(Long[] longArray) {
        String[] stringArray = new String[longArray.length];
        for (int i = 0; i < stringArray.length; i++) {
            try {
                stringArray[i] = String.valueOf(longArray[i]);
            } catch (NumberFormatException e) {
                stringArray[i] = "null";
            }
        }
        return stringArray;
    }

    public static byte[] utf8Bytes(String data) {
        try {
            return data.getBytes(com.qiniu.android.common.Constants.UTF_8);
        } catch (UnsupportedEncodingException e) {
            throw new AssertionError(e);
        }
    }

    public static boolean isNullOrEmpty(String s) {
        return s == null || "".equals(s);
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().equals("");
    }

    public static String strip(String s) {
        StringBuilder b = new StringBuilder();
        int length = s.length();
        for (int i = 0; i < length; i++) {
            char c = s.charAt(i);
            if (c > 31 && c < 127) {
                b.append(c);
            }
        }
        return b.toString();
    }

    public static byte[] toByteArray(Object obj) throws IOException {
        ByteArrayOutputStream bos;
        ObjectOutputStream oos;
        byte[] bytes = null;
        try {
            bos = new ByteArrayOutputStream();
            try {
                oos = new ObjectOutputStream(bos);
            } finally {
                bos.close();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        try {
            oos.writeObject(obj);
            oos.flush();
            bytes = bos.toByteArray();
            return bytes;
        } finally {
            oos.close();
        }
    }

    public static Object toObject(byte[] bytes) throws IOException {
        Object obj = null;
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
            try {
                ObjectInputStream ois = new ObjectInputStream(bis);
                obj = ois.readObject();
                ois.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                bis.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public static String getAkAndScope(String token) throws JSONException {
        String[] strings = token.split(":");
        String ak = strings[0];
        try {
            String policy = new String(UrlSafeBase64.decode(strings[2]), com.qiniu.android.common.Constants.UTF_8);
            JSONObject obj = new JSONObject(policy);
            String scope = obj.getString("scope");
            String bkt = scope.split(":")[0];
            return ak + bkt;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getBucket(String token) throws JSONException {
        String[] strings = token.split(":");
        try {
            String policy = new String(UrlSafeBase64.decode(strings[2]), com.qiniu.android.common.Constants.UTF_8);
            JSONObject obj = new JSONObject(policy);
            String scope = obj.getString("scope");
            String bkt = scope.split(":")[0];
            return bkt;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String upperCase(String str) {
        if (str.length() <= 0 || str == null) {
            return "";
        }
        char[] ch = str.toCharArray();
        if (ch[0] >= 'a' && ch[0] <= 'z') {
            ch[0] = (char) (ch[0] - ' ');
        }
        return new String(ch);
    }
}
