package com.transitionseverywhere.utils;

import android.graphics.PointF;
import android.util.Property;

/* loaded from: classes2.dex */
public abstract class PointFProperty<T> extends Property<T, PointF> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.util.Property
    public /* bridge */ /* synthetic */ PointF get(Object obj) {
        return get((PointFProperty<T>) obj);
    }

    public PointFProperty() {
        super(PointF.class, null);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // android.util.Property
    public PointF get(T object) {
        return null;
    }
}
