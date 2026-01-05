package en.openvem.standardv2.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;
import en.openvem.standardv2.model.YotiModel;
import en.openvem.standardv2.module.main.MyApplication;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public class SpUtils {
    public static final String BIND = "sp_bind_";
    public static final String FILE_NAME = "ma_object";
    public static final String SETTING = "SharedPrefsStrList";

    public SpUtils() {
        throw new UnsupportedOperationException("cannot be instantiated");
    }

    public static String put(String key, Object object) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        SharedPreferences sp = MyApplication.getInstance().getApplicationContext().getSharedPreferences(FILE_NAME, 0);
        SharedPreferences.Editor editor = sp.edit();
        if (object instanceof String) {
            editor.putString(key, (String) object);
        } else if (object instanceof Integer) {
            editor.putInt(key, ((Integer) object).intValue());
        } else if (object instanceof Boolean) {
            editor.putBoolean(key, ((Boolean) object).booleanValue());
        } else if (object instanceof Float) {
            editor.putFloat(key, ((Float) object).floatValue());
        } else if (object instanceof Long) {
            editor.putLong(key, ((Long) object).longValue());
        } else {
            editor.putString(key, object.toString());
        }
        SharedPreferencesCompat.apply(editor);
        return key;
    }

    public static String put(Context context, String key, Object object) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
        SharedPreferences.Editor editor = sp.edit();
        if (object instanceof String) {
            editor.putString(key, (String) object);
        } else if (object instanceof Integer) {
            editor.putInt(key, ((Integer) object).intValue());
        } else if (object instanceof Boolean) {
            editor.putBoolean(key, ((Boolean) object).booleanValue());
        } else if (object instanceof Float) {
            editor.putFloat(key, ((Float) object).floatValue());
        } else if (object instanceof Long) {
            editor.putLong(key, ((Long) object).longValue());
        } else {
            editor.putString(key, object.toString());
        }
        SharedPreferencesCompat.apply(editor);
        return key;
    }

    public static Object get(String key, Object defaultObject) {
        SharedPreferences sp = MyApplication.getInstance().getApplicationContext().getSharedPreferences(FILE_NAME, 0);
        if (defaultObject instanceof String) {
            return sp.getString(key, (String) defaultObject);
        }
        if (defaultObject instanceof Integer) {
            return Integer.valueOf(sp.getInt(key, ((Integer) defaultObject).intValue()));
        }
        if (defaultObject instanceof Boolean) {
            return Boolean.valueOf(sp.getBoolean(key, ((Boolean) defaultObject).booleanValue()));
        }
        if (defaultObject instanceof Float) {
            return Float.valueOf(sp.getFloat(key, ((Float) defaultObject).floatValue()));
        }
        if (defaultObject instanceof Long) {
            return Long.valueOf(sp.getLong(key, ((Long) defaultObject).longValue()));
        }
        return null;
    }

    public static Object get(Context context, String key, Object defaultObject) {
        SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
        if (defaultObject instanceof String) {
            return sp.getString(key, (String) defaultObject);
        }
        if (defaultObject instanceof Integer) {
            return Integer.valueOf(sp.getInt(key, ((Integer) defaultObject).intValue()));
        }
        if (defaultObject instanceof Boolean) {
            return Boolean.valueOf(sp.getBoolean(key, ((Boolean) defaultObject).booleanValue()));
        }
        if (defaultObject instanceof Float) {
            return Float.valueOf(sp.getFloat(key, ((Float) defaultObject).floatValue()));
        }
        if (defaultObject instanceof Long) {
            return Long.valueOf(sp.getLong(key, ((Long) defaultObject).longValue()));
        }
        return null;
    }

    public static void remove(Context context, String key) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
        SharedPreferences.Editor editor = sp.edit();
        editor.remove(key);
        SharedPreferencesCompat.apply(editor);
    }

    public static void clear(Context context) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
        SharedPreferences.Editor editor = sp.edit();
        editor.clear();
        SharedPreferencesCompat.apply(editor);
    }

    public static boolean contains(Context context, String key) {
        SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
        return sp.contains(key);
    }

    public static Map<String, ?> getAll(Context context) {
        SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
        return sp.getAll();
    }

    private static class SharedPreferencesCompat {
        private static final Method sApplyMethod = findApplyMethod();

        private SharedPreferencesCompat() {
        }

        private static Method findApplyMethod() {
            try {
                return SharedPreferences.Editor.class.getMethod("apply", new Class[0]);
            } catch (NoSuchMethodException e) {
                return null;
            }
        }

        public static void apply(SharedPreferences.Editor editor) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            try {
                Method method = sApplyMethod;
                if (method != null) {
                    method.invoke(editor, new Object[0]);
                    return;
                }
            } catch (IllegalAccessException e) {
            } catch (IllegalArgumentException e2) {
            } catch (InvocationTargetException e3) {
            }
            editor.commit();
        }
    }

    public static void putBean(String key, Object obj) throws IOException {
        putBean(MyApplication.getInstance().getApplicationContext(), key, obj);
    }

    public static void putBean(Context context, String key, Object obj) throws IOException {
        if (obj instanceof Serializable) {
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(baos);
                oos.writeObject(obj);
                String string64 = new String(Base64.encode(baos.toByteArray(), 0));
                SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
                SharedPreferences.Editor editor = sp.edit();
                editor.putString(key, string64).commit();
                return;
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }
        throw new IllegalArgumentException("the obj must implement Serializble");
    }

    public static Object getBean(String key) {
        return getBean(MyApplication.getInstance().getApplicationContext(), key);
    }

    public static Object getBean(Context context, String key) throws ClassNotFoundException, IOException {
        SharedPreferences sp = context.getSharedPreferences(FILE_NAME, 0);
        try {
            String base64 = sp.getString(key, "");
            if (base64.equals("")) {
                return null;
            }
            byte[] base64Bytes = Base64.decode(base64.getBytes(), 1);
            ByteArrayInputStream bais = new ByteArrayInputStream(base64Bytes);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Object obj = ois.readObject();
            return obj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void putStrListValue(Context context, String key, List<String> strList) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (strList == null) {
            return;
        }
        removeStrList(context, key);
        int size = strList.size();
        putIntValue(context, key + "size", size);
        for (int i = 0; i < size; i++) {
            putStringValue(context, key + i, strList.get(i));
        }
    }

    private static void putStringValue(Context context, String key, String value) {
        SharedPreferences.Editor sp = context.getSharedPreferences(SETTING, 0).edit();
        sp.putString(key, value);
        sp.commit();
    }

    private static int getIntValue(Context context, String key, int defValue) {
        SharedPreferences sp = context.getSharedPreferences(SETTING, 0);
        int value = sp.getInt(key, defValue);
        return value;
    }

    private static String getStringValue(Context context, String key, String defValue) {
        SharedPreferences sp = context.getSharedPreferences(SETTING, 0);
        String value = sp.getString(key, defValue);
        return value;
    }

    public static List<String> getStrListValue(Context context, String key) {
        List<String> strList = new ArrayList<>();
        int size = getIntValue(context, key + "size", 0);
        for (int i = 0; i < size; i++) {
            strList.add(getStringValue(context, key + i, null));
        }
        return strList;
    }

    public static List<YotiModel> getYotiListValue(Context context, String key) {
        List<YotiModel> strList = new ArrayList<>();
        int size = getIntValue(context, key + "size", 0);
        for (int i = 0; i < size; i++) {
            YotiModel yotiModel = new YotiModel();
            int code = getIntValue(context, key + i, 0);
            int lay = getIntValue(context, key + "lay" + i, 1);
            yotiModel.setCurCode(code);
            yotiModel.setLay(lay);
            strList.add(yotiModel);
            Log.d("getYotiListValue", "初始盲盒数据,code:" + code + ",lay:" + lay);
        }
        return strList;
    }

    public static void putYotiListValue(Context context, String key, List<YotiModel> strList) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (strList == null) {
            return;
        }
        removeYotiList(context, key);
        int size = strList.size();
        putIntValue(context, key + "size", size);
        for (int i = 0; i < size; i++) {
            putIntValue(context, key + i, strList.get(i).getCurCode());
            putIntValue(context, key + "lay" + i, strList.get(i).getLay());
        }
    }

    public static void removeYotiList(Context context, String key) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        int size = getIntValue(context, key + "size", 0);
        if (size == 0) {
            return;
        }
        remove(context, key + "size");
        for (int i = 0; i < size; i++) {
            remove(context, key + i);
            remove(context, key + "lay" + i);
        }
    }

    public static void removeStrList(Context context, String key) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        int size = getIntValue(context, key + "size", 0);
        if (size == 0) {
            return;
        }
        remove(context, key + "size");
        for (int i = 0; i < size; i++) {
            remove(context, key + i);
        }
    }

    public static void removeStrListItem(Context context, String key, String str) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        int size = getIntValue(context, key + "size", 0);
        if (size == 0) {
            return;
        }
        List<String> strList = getStrListValue(context, key);
        List<String> removeList = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            if (str.equals(strList.get(i)) && i >= 0 && i < size) {
                removeList.add(strList.get(i));
                remove(context, key + i);
                putIntValue(context, key + "size", size - 1);
            }
        }
        strList.removeAll(removeList);
        putStrListValue(context, key, strList);
    }

    private static void putIntValue(Context context, String key, int value) {
        SharedPreferences.Editor sp = context.getSharedPreferences(SETTING, 0).edit();
        sp.putInt(key, value);
        sp.commit();
    }
}
