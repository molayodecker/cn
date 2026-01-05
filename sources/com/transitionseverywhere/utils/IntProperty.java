package com.transitionseverywhere.utils;

import android.os.Build;
import android.util.Property;

/* loaded from: classes2.dex */
public abstract class IntProperty<T> extends Property<T, Integer> {
    public abstract void setValue(T t, int i);

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.util.Property
    public /* bridge */ /* synthetic */ Integer get(Object obj) {
        return get((IntProperty<T>) obj);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.util.Property
    public /* bridge */ /* synthetic */ void set(Object obj, Integer num) {
        set2((IntProperty<T>) obj, num);
    }

    public IntProperty() {
        super(Integer.class, null);
    }

    /* renamed from: set, reason: avoid collision after fix types in other method */
    public final void set2(T object, Integer value) {
        setValue(object, value.intValue());
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // android.util.Property
    public Integer get(T object) {
        return null;
    }

    public Property<T, Integer> optimize() {
        if (Build.VERSION.SDK_INT > 18) {
            return new android.util.IntProperty<T>(null) { // from class: com.transitionseverywhere.utils.IntProperty.1
                @Override // android.util.Property
                public /* bridge */ /* synthetic */ Integer get(Object obj) {
                    return get((AnonymousClass1) obj);
                }

                @Override // android.util.IntProperty
                public void setValue(T object, int value) {
                    IntProperty.this.setValue(object, value);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // android.util.Property
                public Integer get(T object) {
                    return IntProperty.this.get((IntProperty) object);
                }
            };
        }
        return this;
    }
}
