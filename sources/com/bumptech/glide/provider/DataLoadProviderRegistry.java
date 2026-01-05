package com.bumptech.glide.provider;

import com.bumptech.glide.util.MultiClassKey;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public class DataLoadProviderRegistry {
    private static final MultiClassKey GET_KEY = new MultiClassKey();
    private final Map<MultiClassKey, DataLoadProvider<?, ?>> providers = new HashMap();

    public <T, Z> void register(Class<T> dataClass, Class<Z> resourceClass, DataLoadProvider<T, Z> provider) {
        this.providers.put(new MultiClassKey(dataClass, resourceClass), provider);
    }

    public <T, Z> DataLoadProvider<T, Z> get(Class<T> dataClass, Class<Z> resourceClass) throws Throwable {
        MultiClassKey multiClassKey = GET_KEY;
        synchronized (multiClassKey) {
            try {
                try {
                    multiClassKey.set(dataClass, resourceClass);
                    DataLoadProvider<T, Z> dataLoadProvider = (DataLoadProvider) this.providers.get(multiClassKey);
                    return dataLoadProvider == null ? EmptyDataLoadProvider.get() : dataLoadProvider;
                } catch (Throwable th) {
                    th = th;
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        }
    }
}
