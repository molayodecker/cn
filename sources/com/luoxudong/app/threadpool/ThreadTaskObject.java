package com.luoxudong.app.threadpool;

import com.luoxudong.app.threadpool.ThreadPoolHelp;
import java.util.concurrent.ExecutorService;

/* loaded from: classes2.dex */
public abstract class ThreadTaskObject implements Runnable {
    private ExecutorService mExecutorService;
    private String mPoolName;

    public ThreadTaskObject() {
        this.mExecutorService = null;
        this.mPoolName = null;
        init();
    }

    public ThreadTaskObject(String poolName) {
        this.mExecutorService = null;
        this.mPoolName = null;
        this.mPoolName = poolName;
        init();
    }

    private void init() {
        this.mExecutorService = ThreadPoolHelp.Builder.cached().name(this.mPoolName).builder();
    }

    public void start() {
        this.mExecutorService.execute(this);
    }
}
