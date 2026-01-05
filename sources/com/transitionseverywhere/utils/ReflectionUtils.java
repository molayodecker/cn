package com.transitionseverywhere.utils;

import android.text.TextUtils;
import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/* loaded from: classes2.dex */
public class ReflectionUtils {
    private static final String TAG = ReflectionUtils.class.getSimpleName();
    private static final Object[] EMPTY_ARRAY = new Object[0];
    private static final Object[] ONE_OBJECT_ARRAY = new Object[1];
    private static final Object[] TWO_OBJECTS_ARRAY = new Object[2];
    private static final Object[] THREE_OBJECTS_ARRAY = new Object[3];
    private static final Object[] FOUR_OBJECTS_ARRAY = new Object[4];

    private ReflectionUtils() {
    }

    public static Class<?> getClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    public static Method getMethod(Class<?> targetClass, String name, Class<?>... parameterTypes) {
        if (targetClass == null || TextUtils.isEmpty(name)) {
            return null;
        }
        try {
            return targetClass.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException | SecurityException e) {
            return null;
        }
    }

    public static Method getPrivateMethod(Class<?> targetClass, String name, Class<?>... parameterTypes) throws NoSuchMethodException, SecurityException {
        if (targetClass == null || TextUtils.isEmpty(name)) {
            return null;
        }
        try {
            Method method = targetClass.getDeclaredMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException | SecurityException e) {
            return null;
        }
    }

    public static Object invoke(Object receiver, Object defaultValue, Method method, Object... args) {
        if (method == null) {
            return defaultValue;
        }
        try {
            return method.invoke(receiver, args);
        } catch (Exception e) {
            Log.e(TAG, "Exception in invoke", e);
            return defaultValue;
        }
    }

    public static Field getPrivateField(Class<?> targetClass, String name) throws NoSuchFieldException {
        if (targetClass == null || TextUtils.isEmpty(name)) {
            return null;
        }
        try {
            Field field = targetClass.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
            return null;
        } catch (SecurityException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static void setFieldValue(Object receiver, Field field, Object value) throws IllegalAccessException, IllegalArgumentException {
        if (field == null) {
            return;
        }
        try {
            field.set(receiver, value);
        } catch (Exception e) {
            Log.e(TAG, "Exception in setFieldValue", e);
        }
    }

    public static Object getFieldValue(Object receiver, Object defaultValue, Field field) {
        if (field == null) {
            return defaultValue;
        }
        try {
            return field.get(receiver);
        } catch (Exception e) {
            Log.e(TAG, "Exception in getFieldValue", e);
            return defaultValue;
        }
    }

    public static Object invoke(Object receiver, Object defaultValue, Method method) {
        return invoke(receiver, defaultValue, method, EMPTY_ARRAY);
    }

    public static Object invoke(Object receiver, Object defaultValue, Method method, Object firstArg) {
        Object[] objArr = ONE_OBJECT_ARRAY;
        objArr[0] = firstArg;
        Object result = invoke(receiver, defaultValue, method, objArr);
        objArr[0] = null;
        return result;
    }

    public static Object invoke(Object receiver, Object defaultValue, Method method, Object firstArg, Object secondArg) {
        Object[] objArr = TWO_OBJECTS_ARRAY;
        objArr[0] = firstArg;
        objArr[1] = secondArg;
        Object result = invoke(receiver, defaultValue, method, objArr);
        objArr[0] = null;
        objArr[1] = null;
        return result;
    }

    public static Object invoke(Object receiver, Object defaultValue, Method method, Object firstArg, Object secondArg, Object thirdArg) {
        Object[] objArr = THREE_OBJECTS_ARRAY;
        objArr[0] = firstArg;
        objArr[1] = secondArg;
        objArr[2] = thirdArg;
        Object result = invoke(receiver, defaultValue, method, objArr);
        objArr[0] = null;
        objArr[1] = null;
        objArr[2] = null;
        return result;
    }

    public static Object invoke(Object receiver, Object defaultValue, Method method, Object firstArg, Object secondArg, Object thirdArg, Object fourthArg) {
        Object[] objArr = FOUR_OBJECTS_ARRAY;
        objArr[0] = firstArg;
        objArr[1] = secondArg;
        objArr[2] = thirdArg;
        objArr[3] = fourthArg;
        Object result = invoke(receiver, defaultValue, method, objArr);
        objArr[0] = null;
        objArr[1] = null;
        objArr[2] = null;
        objArr[3] = null;
        return result;
    }
}
