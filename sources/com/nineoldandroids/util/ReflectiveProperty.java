package com.nineoldandroids.util;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes2.dex */
class ReflectiveProperty<T, V> extends Property<T, V> {
    private static final String PREFIX_GET = "get";
    private static final String PREFIX_IS = "is";
    private static final String PREFIX_SET = "set";
    private Field mField;
    private Method mGetter;
    private Method mSetter;

    public ReflectiveProperty(Class<T> propertyHolder, Class<V> valueType, String name) throws NoSuchFieldException, NoSuchMethodException, SecurityException {
        super(valueType, name);
        char firstLetter = Character.toUpperCase(name.charAt(0));
        String theRest = name.substring(1);
        String capitalizedName = firstLetter + theRest;
        String getterName = PREFIX_GET + capitalizedName;
        try {
            this.mGetter = propertyHolder.getMethod(getterName, (Class[]) null);
        } catch (NoSuchMethodException e) {
            try {
                Method declaredMethod = propertyHolder.getDeclaredMethod(getterName, (Class[]) null);
                this.mGetter = declaredMethod;
                declaredMethod.setAccessible(true);
            } catch (NoSuchMethodException e2) {
                String getterName2 = PREFIX_IS + capitalizedName;
                try {
                    this.mGetter = propertyHolder.getMethod(getterName2, (Class[]) null);
                } catch (NoSuchMethodException e3) {
                    try {
                        Method declaredMethod2 = propertyHolder.getDeclaredMethod(getterName2, (Class[]) null);
                        this.mGetter = declaredMethod2;
                        declaredMethod2.setAccessible(true);
                    } catch (NoSuchMethodException e4) {
                        try {
                            Field field = propertyHolder.getField(name);
                            this.mField = field;
                            Class fieldType = field.getType();
                            if (!typesMatch(valueType, fieldType)) {
                                throw new NoSuchPropertyException("Underlying type (" + fieldType + ") does not match Property type (" + valueType + ")");
                            }
                            return;
                        } catch (NoSuchFieldException e5) {
                            throw new NoSuchPropertyException("No accessor method or field found for property with name " + name);
                        }
                    }
                }
            }
        }
        Class getterType = this.mGetter.getReturnType();
        if (!typesMatch(valueType, getterType)) {
            throw new NoSuchPropertyException("Underlying type (" + getterType + ") does not match Property type (" + valueType + ")");
        }
        String setterName = PREFIX_SET + capitalizedName;
        try {
            Method declaredMethod3 = propertyHolder.getDeclaredMethod(setterName, getterType);
            this.mSetter = declaredMethod3;
            declaredMethod3.setAccessible(true);
        } catch (NoSuchMethodException e6) {
        }
    }

    private boolean typesMatch(Class<V> valueType, Class getterType) {
        if (getterType == valueType) {
            return true;
        }
        if (!getterType.isPrimitive()) {
            return false;
        }
        if (getterType == Float.TYPE && valueType == Float.class) {
            return true;
        }
        if (getterType == Integer.TYPE && valueType == Integer.class) {
            return true;
        }
        if (getterType == Boolean.TYPE && valueType == Boolean.class) {
            return true;
        }
        if (getterType == Long.TYPE && valueType == Long.class) {
            return true;
        }
        if (getterType == Double.TYPE && valueType == Double.class) {
            return true;
        }
        if (getterType == Short.TYPE && valueType == Short.class) {
            return true;
        }
        if (getterType == Byte.TYPE && valueType == Byte.class) {
            return true;
        }
        return getterType == Character.TYPE && valueType == Character.class;
    }

    @Override // com.nineoldandroids.util.Property
    public void set(T object, V value) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Method method = this.mSetter;
        if (method != null) {
            try {
                method.invoke(object, value);
                return;
            } catch (IllegalAccessException e) {
                throw new AssertionError();
            } catch (InvocationTargetException e2) {
                throw new RuntimeException(e2.getCause());
            }
        }
        Field field = this.mField;
        if (field != null) {
            try {
                field.set(object, value);
            } catch (IllegalAccessException e3) {
                throw new AssertionError();
            }
        } else {
            throw new UnsupportedOperationException("Property " + getName() + " is read-only");
        }
    }

    @Override // com.nineoldandroids.util.Property
    public V get(T t) {
        Method method = this.mGetter;
        if (method != null) {
            try {
                return (V) method.invoke(t, (Object[]) null);
            } catch (IllegalAccessException e) {
                throw new AssertionError();
            } catch (InvocationTargetException e2) {
                throw new RuntimeException(e2.getCause());
            }
        }
        Field field = this.mField;
        if (field != null) {
            try {
                return (V) field.get(t);
            } catch (IllegalAccessException e3) {
                throw new AssertionError();
            }
        }
        throw new AssertionError();
    }

    @Override // com.nineoldandroids.util.Property
    public boolean isReadOnly() {
        return this.mSetter == null && this.mField == null;
    }
}
