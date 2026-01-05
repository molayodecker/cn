package com.luoxudong.app.threadpool;

/* loaded from: classes2.dex */
public enum ThreadPoolType {
    CACHED,
    FIXED,
    SCHEDULED,
    SINGLE,
    CUSTOM;

    /* renamed from: values, reason: to resolve conflict with enum method */
    public static ThreadPoolType[] valuesCustom() {
        ThreadPoolType[] threadPoolTypeArrValuesCustom = values();
        int length = threadPoolTypeArrValuesCustom.length;
        ThreadPoolType[] threadPoolTypeArr = new ThreadPoolType[length];
        System.arraycopy(threadPoolTypeArrValuesCustom, 0, threadPoolTypeArr, 0, length);
        return threadPoolTypeArr;
    }
}
