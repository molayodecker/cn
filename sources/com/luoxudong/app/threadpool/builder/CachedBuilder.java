package com.luoxudong.app.threadpool.builder;

import com.luoxudong.app.threadpool.ThreadPoolType;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* loaded from: classes2.dex */
public class CachedBuilder extends ThreadPoolBuilder<ExecutorService> {
    @Override // com.luoxudong.app.threadpool.builder.ThreadPoolBuilder
    protected ExecutorService create() {
        return Executors.newCachedThreadPool();
    }

    @Override // com.luoxudong.app.threadpool.builder.ThreadPoolBuilder
    protected ThreadPoolType getType() {
        return ThreadPoolType.CACHED;
    }
}
