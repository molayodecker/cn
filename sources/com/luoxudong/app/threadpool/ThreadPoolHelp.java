package com.luoxudong.app.threadpool;

import com.luoxudong.app.threadpool.builder.CachedBuilder;
import com.luoxudong.app.threadpool.builder.CustomBuilder;
import com.luoxudong.app.threadpool.builder.FixedBuilder;
import com.luoxudong.app.threadpool.builder.ScheduledBuilder;
import com.luoxudong.app.threadpool.builder.SingleBuilder;
import com.luoxudong.app.threadpool.builder.ThreadPoolBuilder;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/* loaded from: classes2.dex */
public class ThreadPoolHelp {

    public static class Builder {
        private int mCorePoolSize;
        private long mKeepAliveTime;
        private int mMaximumPoolSize;
        private String mName;
        private int mSize;
        private ThreadPoolBuilder<ExecutorService> mThreadPoolBuilder;
        private ThreadPoolType mType;
        private TimeUnit mUnit;
        private BlockingQueue<Runnable> mWorkQueue;

        public Builder(ThreadPoolType type) {
            this.mName = null;
            this.mType = null;
            this.mSize = 1;
            this.mCorePoolSize = 1;
            this.mMaximumPoolSize = Integer.MAX_VALUE;
            this.mKeepAliveTime = 60L;
            this.mUnit = TimeUnit.SECONDS;
            this.mWorkQueue = new SynchronousQueue();
            this.mThreadPoolBuilder = null;
            this.mType = type;
        }

        public Builder(ThreadPoolType type, int size) {
            this.mName = null;
            this.mType = null;
            this.mSize = 1;
            this.mCorePoolSize = 1;
            this.mMaximumPoolSize = Integer.MAX_VALUE;
            this.mKeepAliveTime = 60L;
            this.mUnit = TimeUnit.SECONDS;
            this.mWorkQueue = new SynchronousQueue();
            this.mThreadPoolBuilder = null;
            this.mType = type;
            this.mSize = size;
        }

        public Builder(ThreadPoolType type, int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue) {
            this.mName = null;
            this.mType = null;
            this.mSize = 1;
            this.mCorePoolSize = 1;
            this.mMaximumPoolSize = Integer.MAX_VALUE;
            this.mKeepAliveTime = 60L;
            this.mUnit = TimeUnit.SECONDS;
            this.mWorkQueue = new SynchronousQueue();
            this.mThreadPoolBuilder = null;
            this.mType = type;
            this.mCorePoolSize = corePoolSize;
            this.mMaximumPoolSize = maximumPoolSize;
            this.mKeepAliveTime = keepAliveTime;
            this.mUnit = unit;
            this.mWorkQueue = workQueue;
        }

        public static Builder cached() {
            return new Builder(ThreadPoolType.CACHED);
        }

        public static Builder fixed(int size) {
            return new Builder(ThreadPoolType.FIXED, size);
        }

        public static Builder single() {
            return new Builder(ThreadPoolType.SINGLE);
        }

        public static Builder schedule(int size) {
            return new Builder(ThreadPoolType.SCHEDULED, size);
        }

        public static Builder custom(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue) {
            return new Builder(ThreadPoolType.CUSTOM, corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue);
        }

        public Builder name(String name) {
            this.mName = name;
            return this;
        }

        public ExecutorService builder() {
            createThreadPoolBuilder();
            return this.mThreadPoolBuilder.builder();
        }

        public ScheduledExecutorService scheduleBuilder() {
            createThreadPoolBuilder();
            if (this.mThreadPoolBuilder.builder() instanceof ScheduledExecutorService) {
                return (ScheduledExecutorService) this.mThreadPoolBuilder.builder();
            }
            return null;
        }

        private void createThreadPoolBuilder() {
            if (this.mType == ThreadPoolType.CACHED) {
                this.mThreadPoolBuilder = new CachedBuilder().poolName(this.mName);
                return;
            }
            if (this.mType == ThreadPoolType.FIXED) {
                this.mThreadPoolBuilder = new FixedBuilder().setSize(this.mSize).poolName(this.mName);
                return;
            }
            if (this.mType == ThreadPoolType.SCHEDULED) {
                this.mThreadPoolBuilder = new ScheduledBuilder().poolName(this.mName);
            } else if (this.mType == ThreadPoolType.SINGLE) {
                this.mThreadPoolBuilder = new SingleBuilder().poolName(this.mName);
            } else if (this.mType == ThreadPoolType.CUSTOM) {
                this.mThreadPoolBuilder = new CustomBuilder().corePoolSize(this.mCorePoolSize).maximumPoolSize(this.mMaximumPoolSize).keepAliveTime(this.mKeepAliveTime).unit(this.mUnit).workQueue(this.mWorkQueue).poolName(this.mName);
            }
        }
    }
}
