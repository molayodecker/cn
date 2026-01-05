package com.bumptech.glide.load.engine.cache;

import com.bumptech.glide.load.Key;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/* loaded from: classes2.dex */
final class DiskCacheWriteLocker {
    private final Map<Key, WriteLock> locks = new HashMap();
    private final WriteLockPool writeLockPool = new WriteLockPool();

    DiskCacheWriteLocker() {
    }

    void acquire(Key key) throws Throwable {
        synchronized (this) {
            try {
                try {
                    WriteLock writeLock = this.locks.get(key);
                    if (writeLock == null) {
                        writeLock = this.writeLockPool.obtain();
                        this.locks.put(key, writeLock);
                    }
                    writeLock.interestedThreads++;
                    writeLock.lock.lock();
                } catch (Throwable th) {
                    th = th;
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        }
    }

    void release(Key key) throws Throwable {
        synchronized (this) {
            try {
                try {
                    WriteLock writeLock = this.locks.get(key);
                    if (writeLock != null && writeLock.interestedThreads > 0) {
                        int i = writeLock.interestedThreads - 1;
                        writeLock.interestedThreads = i;
                        if (i == 0) {
                            WriteLock removed = this.locks.remove(key);
                            if (!removed.equals(writeLock)) {
                                throw new IllegalStateException("Removed the wrong lock, expected to remove: " + writeLock + ", but actually removed: " + removed + ", key: " + key);
                            }
                            this.writeLockPool.offer(removed);
                        }
                        writeLock.lock.unlock();
                        return;
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append("Cannot release a lock that is not held, key: ");
                    sb.append(key);
                    sb.append(", interestedThreads: ");
                    sb.append(writeLock == null ? 0 : writeLock.interestedThreads);
                    throw new IllegalArgumentException(sb.toString());
                } catch (Throwable th) {
                    th = th;
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        }
    }

    private static class WriteLock {
        int interestedThreads;
        final Lock lock;

        private WriteLock() {
            this.lock = new ReentrantLock();
        }
    }

    private static class WriteLockPool {
        private static final int MAX_POOL_SIZE = 10;
        private final Queue<WriteLock> pool;

        private WriteLockPool() {
            this.pool = new ArrayDeque();
        }

        WriteLock obtain() throws Throwable {
            synchronized (this.pool) {
                try {
                    try {
                        WriteLock result = this.pool.poll();
                        if (result == null) {
                            return new WriteLock();
                        }
                        return result;
                    } catch (Throwable th) {
                        th = th;
                        throw th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            }
        }

        void offer(WriteLock writeLock) {
            synchronized (this.pool) {
                if (this.pool.size() < 10) {
                    this.pool.offer(writeLock);
                }
            }
        }
    }
}
