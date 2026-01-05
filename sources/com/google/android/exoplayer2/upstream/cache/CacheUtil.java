package com.google.android.exoplayer2.upstream.cache;

import android.net.Uri;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.upstream.cache.Cache;
import com.google.android.exoplayer2.util.Assertions;
import com.google.android.exoplayer2.util.PriorityTaskManager;
import com.google.android.exoplayer2.util.Util;
import java.io.EOFException;
import java.io.IOException;
import java.util.NavigableSet;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: classes2.dex */
public final class CacheUtil {
    public static final int DEFAULT_BUFFER_SIZE_BYTES = 131072;

    public static class CachingCounters {
        public volatile long alreadyCachedBytes;
        public volatile long contentLength = -1;
        public volatile long newlyCachedBytes;

        public long totalCachedBytes() {
            return this.alreadyCachedBytes + this.newlyCachedBytes;
        }
    }

    public static String generateKey(Uri uri) {
        return uri.toString();
    }

    public static String getKey(DataSpec dataSpec) {
        return dataSpec.key != null ? dataSpec.key : generateKey(dataSpec.uri);
    }

    public static void getCached(DataSpec dataSpec, Cache cache, CachingCounters counters) {
        String key = getKey(dataSpec);
        long start = dataSpec.absoluteStreamPosition;
        long left = dataSpec.length != -1 ? dataSpec.length : cache.getContentLength(key);
        counters.contentLength = left;
        counters.alreadyCachedBytes = 0L;
        counters.newlyCachedBytes = 0L;
        long start2 = start;
        long left2 = left;
        while (left2 != 0) {
            long blockLength = cache.getCachedLength(key, start2, left2 != -1 ? left2 : Long.MAX_VALUE);
            if (blockLength > 0) {
                counters.alreadyCachedBytes += blockLength;
            } else {
                blockLength = -blockLength;
                if (blockLength == Long.MAX_VALUE) {
                    return;
                }
            }
            start2 += blockLength;
            left2 -= left2 == -1 ? 0L : blockLength;
        }
    }

    public static void cache(DataSpec dataSpec, Cache cache, DataSource upstream, CachingCounters counters, AtomicBoolean isCanceled) throws InterruptedException, IOException {
        cache(dataSpec, cache, new CacheDataSource(cache, upstream), new byte[131072], null, 0, counters, isCanceled, false);
    }

    public static void cache(DataSpec dataSpec, Cache cache, CacheDataSource dataSource, byte[] buffer, PriorityTaskManager priorityTaskManager, int priority, CachingCounters counters, AtomicBoolean isCanceled, boolean enableEOFException) throws InterruptedException, IOException {
        CachingCounters counters2;
        Assertions.checkNotNull(dataSource);
        Assertions.checkNotNull(buffer);
        if (counters != null) {
            getCached(dataSpec, cache, counters);
            counters2 = counters;
        } else {
            counters2 = new CachingCounters();
        }
        String key = getKey(dataSpec);
        long start = dataSpec.absoluteStreamPosition;
        long start2 = start;
        long left = dataSpec.length != -1 ? dataSpec.length : cache.getContentLength(key);
        while (true) {
            long j = 0;
            if (left != 0) {
                if (isCanceled != null && isCanceled.get()) {
                    throw new InterruptedException();
                }
                long read = cache.getCachedLength(key, start2, left != -1 ? left : Long.MAX_VALUE);
                if (read <= 0) {
                    long blockLength = -read;
                    if (readAndDiscard(dataSpec, start2, blockLength, dataSource, buffer, priorityTaskManager, priority, counters2) >= blockLength) {
                        read = blockLength;
                    } else {
                        if (enableEOFException && left != -1) {
                            throw new EOFException();
                        }
                        return;
                    }
                }
                start2 += read;
                if (left != -1) {
                    j = read;
                }
                left -= j;
            } else {
                return;
            }
        }
    }

    private static long readAndDiscard(DataSpec dataSpec, long absoluteStreamPosition, long length, DataSource dataSource, byte[] buffer, PriorityTaskManager priorityTaskManager, int priority, CachingCounters counters) throws InterruptedException, IOException {
        while (true) {
            if (priorityTaskManager != null) {
                priorityTaskManager.proceed(priority);
            }
            try {
                break;
            } catch (PriorityTaskManager.PriorityTooLowException e) {
            } finally {
                Util.closeQuietly(dataSource);
            }
        }
        if (Thread.interrupted()) {
            throw new InterruptedException();
        }
        DataSpec dataSpec2 = new DataSpec(dataSpec.uri, dataSpec.postBody, absoluteStreamPosition, (dataSpec.position + absoluteStreamPosition) - dataSpec.absoluteStreamPosition, -1L, dataSpec.key, dataSpec.flags | 2);
        long resolvedLength = dataSource.open(dataSpec2);
        if (counters.contentLength == -1 && resolvedLength != -1) {
            counters.contentLength = dataSpec2.absoluteStreamPosition + resolvedLength;
        }
        long totalRead = 0;
        while (true) {
            if (totalRead == length) {
                break;
            }
            if (Thread.interrupted()) {
                throw new InterruptedException();
            }
            int read = dataSource.read(buffer, 0, length != -1 ? (int) Math.min(buffer.length, length - totalRead) : buffer.length);
            if (read != -1) {
                totalRead += read;
                counters.newlyCachedBytes += read;
            } else if (counters.contentLength == -1) {
                counters.contentLength = dataSpec2.absoluteStreamPosition + totalRead;
            }
        }
        return totalRead;
    }

    public static void remove(Cache cache, String key) {
        NavigableSet<CacheSpan> cachedSpans = cache.getCachedSpans(key);
        for (CacheSpan cachedSpan : cachedSpans) {
            try {
                cache.removeSpan(cachedSpan);
            } catch (Cache.CacheException e) {
            }
        }
    }

    private CacheUtil() {
    }
}
