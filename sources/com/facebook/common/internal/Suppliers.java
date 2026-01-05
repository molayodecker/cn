package com.facebook.common.internal;

/* loaded from: classes2.dex */
public class Suppliers {
    public static <T> Supplier<T> of(final T instance) {
        return new Supplier<T>() { // from class: com.facebook.common.internal.Suppliers.1
            @Override // com.facebook.common.internal.Supplier
            public T get() {
                return (T) instance;
            }
        };
    }
}
