package com.facebook.cache.disk;

import android.content.Context;
import android.content.SharedPreferences;
import com.facebook.binaryresource.BinaryResource;
import com.facebook.cache.common.CacheErrorLogger;
import com.facebook.cache.common.CacheEventListener;
import com.facebook.cache.common.CacheKey;
import com.facebook.cache.common.MultiCacheKey;
import com.facebook.cache.common.WriterCallback;
import com.facebook.cache.disk.DiskStorage;
import com.facebook.common.disk.DiskTrimmable;
import com.facebook.common.disk.DiskTrimmableRegistry;
import com.facebook.common.logging.FLog;
import com.facebook.common.statfs.StatFsHelper;
import com.facebook.common.time.Clock;
import com.facebook.common.time.SystemClock;
import com.facebook.common.util.SecureHashUtil;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;

/* loaded from: classes2.dex */
public class DiskStorageCache implements FileCache, DiskTrimmable {
    private static final String SHARED_PREFS_FILENAME_PREFIX = "disk_entries_list";
    public static final int START_OF_VERSIONING = 1;
    private static final double TRIMMING_LOWER_BOUND = 0.02d;
    private static final long UNINITIALIZED = -1;
    private final CacheErrorLogger mCacheErrorLogger;
    private final CacheEventListener mCacheEventListener;
    private long mCacheSizeLimit;
    private final long mCacheSizeLimitMinimum;
    private final Clock mClock;
    private final long mDefaultCacheSizeLimit;
    private final EntryEvictionComparatorSupplier mEntryEvictionComparatorSupplier;
    private final long mLowDiskSpaceCacheSizeLimit;
    final Set<String> mResourceIndex;
    private final SharedPreferences mSharedPreferences;
    private final DiskStorage mStorage;
    private static final Class<?> TAG = DiskStorageCache.class;
    private static final long FUTURE_TIMESTAMP_THRESHOLD_MS = TimeUnit.HOURS.toMillis(2);
    private static final long FILECACHE_SIZE_UPDATE_PERIOD_MS = TimeUnit.MINUTES.toMillis(30);
    private final CountDownLatch mCountDownLatch = new CountDownLatch(1);
    Map<Integer, String> mIndex = new HashMap();
    private final Object mLock = new Object();
    private final StatFsHelper mStatFsHelper = StatFsHelper.getInstance();
    private long mCacheSizeLastUpdateTime = -1;
    private final CacheStats mCacheStats = new CacheStats();

    static class CacheStats {
        private boolean mInitialized = false;
        private long mSize = -1;
        private long mCount = -1;

        CacheStats() {
        }

        public synchronized boolean isInitialized() {
            return this.mInitialized;
        }

        public synchronized void reset() {
            this.mInitialized = false;
            this.mCount = -1L;
            this.mSize = -1L;
        }

        public synchronized void set(long size, long count) {
            this.mCount = count;
            this.mSize = size;
            this.mInitialized = true;
        }

        public synchronized void increment(long sizeIncrement, long countIncrement) {
            if (this.mInitialized) {
                this.mSize += sizeIncrement;
                this.mCount += countIncrement;
            }
        }

        public synchronized long getSize() {
            return this.mSize;
        }

        public synchronized long getCount() {
            return this.mCount;
        }
    }

    public static class Params {
        public final long mCacheSizeLimitMinimum;
        public final long mDefaultCacheSizeLimit;
        public final long mLowDiskSpaceCacheSizeLimit;

        public Params(long cacheSizeLimitMinimum, long lowDiskSpaceCacheSizeLimit, long defaultCacheSizeLimit) {
            this.mCacheSizeLimitMinimum = cacheSizeLimitMinimum;
            this.mLowDiskSpaceCacheSizeLimit = lowDiskSpaceCacheSizeLimit;
            this.mDefaultCacheSizeLimit = defaultCacheSizeLimit;
        }
    }

    public DiskStorageCache(DiskStorage diskStorage, EntryEvictionComparatorSupplier entryEvictionComparatorSupplier, Params params, CacheEventListener cacheEventListener, CacheErrorLogger cacheErrorLogger, @Nullable DiskTrimmableRegistry diskTrimmableRegistry, Context context) {
        this.mLowDiskSpaceCacheSizeLimit = params.mLowDiskSpaceCacheSizeLimit;
        this.mDefaultCacheSizeLimit = params.mDefaultCacheSizeLimit;
        this.mCacheSizeLimit = params.mDefaultCacheSizeLimit;
        this.mStorage = diskStorage;
        this.mEntryEvictionComparatorSupplier = entryEvictionComparatorSupplier;
        this.mCacheEventListener = cacheEventListener;
        this.mCacheSizeLimitMinimum = params.mCacheSizeLimitMinimum;
        this.mCacheErrorLogger = cacheErrorLogger;
        if (diskTrimmableRegistry != null) {
            diskTrimmableRegistry.registerDiskTrimmable(this);
        }
        this.mClock = SystemClock.get();
        this.mSharedPreferences = initializeSharedPreferences(context, diskStorage.getStorageName());
        this.mResourceIndex = new HashSet();
        Executors.newSingleThreadExecutor().execute(new Runnable() { // from class: com.facebook.cache.disk.DiskStorageCache.1
            @Override // java.lang.Runnable
            public void run() {
                synchronized (DiskStorageCache.this.mLock) {
                    DiskStorageCache.this.maybeUpdateFileCacheSize();
                }
                DiskStorageCache.this.mCountDownLatch.countDown();
            }
        });
    }

    @Override // com.facebook.cache.disk.FileCache
    public DiskStorage.DiskDumpInfo getDumpInfo() throws IOException {
        return this.mStorage.getDumpInfo();
    }

    @Override // com.facebook.cache.disk.FileCache
    public boolean isEnabled() {
        return this.mStorage.isEnabled();
    }

    protected void awaitIndex() throws InterruptedException {
        try {
            this.mCountDownLatch.await();
        } catch (InterruptedException e) {
            FLog.e(TAG, "Memory Index is not ready yet. ");
        }
    }

    @Override // com.facebook.cache.disk.FileCache
    public BinaryResource getResource(CacheKey key) {
        BinaryResource resource;
        String resourceId = null;
        SettableCacheEvent cacheEvent = new SettableCacheEvent().setCacheKey(key);
        Integer hashKey = Integer.valueOf(key.hashCode());
        try {
            synchronized (this.mLock) {
                resource = null;
                if (this.mIndex.containsKey(hashKey)) {
                    resourceId = this.mIndex.get(hashKey);
                    cacheEvent.setResourceId(resourceId);
                    resource = this.mStorage.getResource(resourceId, key);
                } else {
                    List<String> resourceIds = getResourceIds(key);
                    for (int i = 0; i < resourceIds.size(); i++) {
                        resourceId = resourceIds.get(i);
                        if (this.mResourceIndex.contains(resourceId)) {
                            cacheEvent.setResourceId(resourceId);
                            resource = this.mStorage.getResource(resourceId, key);
                            if (resource != null) {
                                break;
                            }
                        }
                    }
                }
                if (resource == null) {
                    this.mCacheEventListener.onMiss(cacheEvent);
                    removeKeyFromIndex(hashKey);
                } else {
                    this.mCacheEventListener.onHit(cacheEvent);
                    addKeyToIndex(hashKey, resourceId);
                }
            }
            return resource;
        } catch (IOException ioe) {
            this.mCacheErrorLogger.logError(CacheErrorLogger.CacheErrorCategory.GENERIC_IO, TAG, "getResource", ioe);
            cacheEvent.setException(ioe);
            this.mCacheEventListener.onReadException(cacheEvent);
            return null;
        }
    }

    @Override // com.facebook.cache.disk.FileCache
    public boolean probe(CacheKey key) {
        boolean retval;
        String resourceId = null;
        try {
            synchronized (this.mLock) {
                retval = false;
                Integer hashKey = Integer.valueOf(key.hashCode());
                if (this.mIndex.containsKey(hashKey)) {
                    resourceId = this.mIndex.get(hashKey);
                    retval = this.mStorage.touch(resourceId, key);
                } else {
                    List<String> resourceIds = getResourceIds(key);
                    for (int i = 0; i < resourceIds.size(); i++) {
                        resourceId = resourceIds.get(i);
                        if (this.mResourceIndex.contains(resourceId) && (retval = this.mStorage.touch(resourceId, key))) {
                            break;
                        }
                    }
                }
                if (retval) {
                    addKeyToIndex(hashKey, resourceId);
                }
            }
            return retval;
        } catch (IOException e) {
            this.mCacheEventListener.onReadException(new SettableCacheEvent().setCacheKey(key).setResourceId(resourceId).setException(e));
            return false;
        }
    }

    private DiskStorage.Inserter startInsert(String resourceId, CacheKey key) throws IOException {
        maybeEvictFilesInCacheDir();
        return this.mStorage.insert(resourceId, key);
    }

    private BinaryResource endInsert(DiskStorage.Inserter inserter, CacheKey key, String resourceId) throws IOException {
        BinaryResource resource;
        synchronized (this.mLock) {
            resource = inserter.commit(key);
            addKeyToIndex(Integer.valueOf(key.hashCode()), resourceId);
            this.mCacheStats.increment(resource.size(), 1L);
        }
        return resource;
    }

    @Override // com.facebook.cache.disk.FileCache
    public BinaryResource insert(CacheKey key, WriterCallback callback) throws IOException {
        String resourceId;
        SettableCacheEvent cacheEvent = new SettableCacheEvent().setCacheKey(key);
        this.mCacheEventListener.onWriteAttempt(cacheEvent);
        synchronized (this.mLock) {
            Integer hashKey = Integer.valueOf(key.hashCode());
            if (this.mIndex.containsKey(hashKey)) {
                resourceId = this.mIndex.get(hashKey);
            } else {
                resourceId = getFirstResourceId(key);
            }
        }
        cacheEvent.setResourceId(resourceId);
        try {
            DiskStorage.Inserter inserter = startInsert(resourceId, key);
            try {
                inserter.writeData(callback, key);
                BinaryResource resource = endInsert(inserter, key, resourceId);
                cacheEvent.setItemSize(resource.size()).setCacheSize(this.mCacheStats.getSize());
                this.mCacheEventListener.onWriteSuccess(cacheEvent);
                return resource;
            } finally {
                if (!inserter.cleanUp()) {
                    FLog.e(TAG, "Failed to delete temp file");
                }
            }
        } catch (IOException ioe) {
            cacheEvent.setException(ioe);
            this.mCacheEventListener.onWriteException(cacheEvent);
            FLog.e(TAG, "Failed inserting a file into the cache", ioe);
            throw ioe;
        }
    }

    @Override // com.facebook.cache.disk.FileCache
    public void remove(CacheKey key) {
        synchronized (this.mLock) {
            try {
                Integer hashKey = Integer.valueOf(key.hashCode());
                if (this.mIndex.containsKey(hashKey)) {
                    String resourceId = this.mIndex.get(hashKey);
                    this.mStorage.remove(resourceId);
                } else {
                    List<String> resourceIds = getResourceIds(key);
                    for (int i = 0; i < resourceIds.size(); i++) {
                        String resourceId2 = resourceIds.get(i);
                        this.mStorage.remove(resourceId2);
                    }
                }
                removeKeyFromIndex(hashKey);
            } catch (IOException e) {
                this.mCacheErrorLogger.logError(CacheErrorLogger.CacheErrorCategory.DELETE_FILE, TAG, "delete: " + e.getMessage(), e);
            }
        }
    }

    @Override // com.facebook.cache.disk.FileCache
    public long clearOldEntries(long cacheExpirationMs) {
        int itemsRemovedCount;
        long itemsRemovedSize;
        Collection<DiskStorage.Entry> allEntries;
        Iterator<DiskStorage.Entry> it;
        long oldestRemainingEntryAgeMs = 0;
        synchronized (this.mLock) {
            try {
                long entryAgeMs = this.mClock.now();
                Collection<DiskStorage.Entry> allEntries2 = this.mStorage.getEntries();
                long cacheSizeBeforeClearance = this.mCacheStats.getSize();
                itemsRemovedCount = 0;
                itemsRemovedSize = 0;
                for (Iterator<DiskStorage.Entry> it2 = allEntries2.iterator(); it2.hasNext(); it2 = it) {
                    DiskStorage.Entry entry = it2.next();
                    long now = entryAgeMs;
                    long entryAgeMs2 = Math.max(1L, Math.abs(entryAgeMs - entry.getTimestamp()));
                    if (entryAgeMs2 >= cacheExpirationMs) {
                        long entryRemovedSize = this.mStorage.remove(entry);
                        allEntries = allEntries2;
                        removeValueFromIndex(entry.getId());
                        if (entryRemovedSize <= 0) {
                            it = it2;
                        } else {
                            itemsRemovedSize += entryRemovedSize;
                            it = it2;
                            this.mCacheEventListener.onEviction(new SettableCacheEvent().setResourceId(entry.getId()).setEvictionReason(CacheEventListener.EvictionReason.CONTENT_STALE).setItemSize(entryRemovedSize).setCacheSize(cacheSizeBeforeClearance - itemsRemovedSize));
                            itemsRemovedCount++;
                        }
                    } else {
                        allEntries = allEntries2;
                        it = it2;
                        oldestRemainingEntryAgeMs = Math.max(oldestRemainingEntryAgeMs, entryAgeMs2);
                    }
                    entryAgeMs = now;
                    allEntries2 = allEntries;
                }
                this.mStorage.purgeUnexpectedResources();
            } catch (IOException ioe) {
                this.mCacheErrorLogger.logError(CacheErrorLogger.CacheErrorCategory.EVICTION, TAG, "clearOldEntries: " + ioe.getMessage(), ioe);
            }
            if (itemsRemovedCount > 0) {
                maybeUpdateFileCacheSize();
                this.mCacheStats.increment(-itemsRemovedSize, -itemsRemovedCount);
            }
        }
        return oldestRemainingEntryAgeMs;
    }

    private void maybeEvictFilesInCacheDir() throws IOException {
        synchronized (this.mLock) {
            boolean calculatedRightNow = maybeUpdateFileCacheSize();
            updateFileCacheSizeLimit();
            long cacheSize = this.mCacheStats.getSize();
            if (cacheSize > this.mCacheSizeLimit && !calculatedRightNow) {
                this.mCacheStats.reset();
                maybeUpdateFileCacheSize();
            }
            long j = this.mCacheSizeLimit;
            if (cacheSize > j) {
                evictAboveSize((j * 9) / 10, CacheEventListener.EvictionReason.CACHE_FULL);
            }
        }
    }

    private void evictAboveSize(long desiredSize, CacheEventListener.EvictionReason reason) throws IOException {
        Collection<DiskStorage.Entry> entries;
        long deleteSize;
        try {
            Collection<DiskStorage.Entry> entries2 = getSortedEntries(this.mStorage.getEntries());
            long cacheSizeBeforeClearance = this.mCacheStats.getSize();
            long deleteSize2 = cacheSizeBeforeClearance - desiredSize;
            int itemCount = 0;
            long sumItemSizes = 0;
            for (DiskStorage.Entry entry : entries2) {
                if (sumItemSizes > deleteSize2) {
                    break;
                }
                long deletedSize = this.mStorage.remove(entry);
                removeValueFromIndex(entry.getId());
                if (deletedSize <= 0) {
                    entries = entries2;
                    deleteSize = deleteSize2;
                } else {
                    itemCount++;
                    sumItemSizes += deletedSize;
                    entries = entries2;
                    deleteSize = deleteSize2;
                    this.mCacheEventListener.onEviction(new SettableCacheEvent().setResourceId(entry.getId()).setEvictionReason(reason).setItemSize(deletedSize).setCacheSize(cacheSizeBeforeClearance - sumItemSizes).setCacheLimit(desiredSize));
                }
                entries2 = entries;
                deleteSize2 = deleteSize;
            }
            this.mCacheStats.increment(-sumItemSizes, -itemCount);
            this.mStorage.purgeUnexpectedResources();
        } catch (IOException ioe) {
            this.mCacheErrorLogger.logError(CacheErrorLogger.CacheErrorCategory.EVICTION, TAG, "evictAboveSize: " + ioe.getMessage(), ioe);
            throw ioe;
        }
    }

    private Collection<DiskStorage.Entry> getSortedEntries(Collection<DiskStorage.Entry> allEntries) {
        long threshold = this.mClock.now() + FUTURE_TIMESTAMP_THRESHOLD_MS;
        ArrayList<DiskStorage.Entry> sortedList = new ArrayList<>(allEntries.size());
        ArrayList<DiskStorage.Entry> listToSort = new ArrayList<>(allEntries.size());
        for (DiskStorage.Entry entry : allEntries) {
            if (entry.getTimestamp() > threshold) {
                sortedList.add(entry);
            } else {
                listToSort.add(entry);
            }
        }
        Collections.sort(listToSort, this.mEntryEvictionComparatorSupplier.get());
        sortedList.addAll(listToSort);
        return sortedList;
    }

    private void updateFileCacheSizeLimit() {
        boolean isAvailableSpaceLowerThanHighLimit = this.mStatFsHelper.testLowDiskSpace(StatFsHelper.StorageType.INTERNAL, this.mDefaultCacheSizeLimit - this.mCacheStats.getSize());
        if (isAvailableSpaceLowerThanHighLimit) {
            this.mCacheSizeLimit = this.mLowDiskSpaceCacheSizeLimit;
        } else {
            this.mCacheSizeLimit = this.mDefaultCacheSizeLimit;
        }
    }

    @Override // com.facebook.cache.disk.FileCache
    public long getSize() {
        return this.mCacheStats.getSize();
    }

    @Override // com.facebook.cache.disk.FileCache
    public void clearAll() {
        synchronized (this.mLock) {
            try {
                this.mStorage.clearAll();
                this.mResourceIndex.clear();
                this.mIndex.clear();
            } catch (IOException ioe) {
                this.mCacheErrorLogger.logError(CacheErrorLogger.CacheErrorCategory.EVICTION, TAG, "clearAll: " + ioe.getMessage(), ioe);
            }
            DiskStorageCacheUtil.clearDiskEntries(this.mSharedPreferences);
            this.mCacheStats.reset();
        }
    }

    @Override // com.facebook.cache.disk.FileCache
    public boolean hasKeySync(CacheKey key) {
        synchronized (this.mLock) {
            int hashKey = key.hashCode();
            if (this.mIndex.containsKey(Integer.valueOf(hashKey))) {
                return true;
            }
            List<String> resourceIds = getResourceIds(key);
            for (int i = 0; i < resourceIds.size(); i++) {
                String resourceId = resourceIds.get(i);
                if (this.mResourceIndex.contains(resourceId)) {
                    this.mIndex.put(Integer.valueOf(hashKey), resourceId);
                    return true;
                }
            }
            return false;
        }
    }

    @Override // com.facebook.cache.disk.FileCache
    public boolean hasKey(CacheKey key) {
        synchronized (this.mLock) {
            if (hasKeySync(key)) {
                return true;
            }
            String resourceId = null;
            boolean retval = false;
            try {
                List<String> resourceIds = getResourceIds(key);
                for (int i = 0; i < resourceIds.size() && !(retval = this.mStorage.contains((resourceId = resourceIds.get(i)), key)); i++) {
                }
                if (retval) {
                    addKeyToIndex(Integer.valueOf(key.hashCode()), resourceId);
                }
                return retval;
            } catch (IOException e) {
                return false;
            }
        }
    }

    @Override // com.facebook.common.disk.DiskTrimmable
    public void trimToMinimum() {
        synchronized (this.mLock) {
            maybeUpdateFileCacheSize();
            long cacheSize = this.mCacheStats.getSize();
            long j = this.mCacheSizeLimitMinimum;
            if (j <= 0 || cacheSize <= 0 || cacheSize < j) {
                return;
            }
            double d = j;
            double d2 = cacheSize;
            Double.isNaN(d);
            Double.isNaN(d2);
            double trimRatio = 1.0d - (d / d2);
            if (trimRatio > TRIMMING_LOWER_BOUND) {
                trimBy(trimRatio);
            }
        }
    }

    @Override // com.facebook.common.disk.DiskTrimmable
    public void trimToNothing() {
        clearAll();
    }

    private void trimBy(double trimRatio) {
        synchronized (this.mLock) {
            try {
                this.mCacheStats.reset();
                maybeUpdateFileCacheSize();
                long cacheSize = this.mCacheStats.getSize();
                double d = cacheSize;
                Double.isNaN(d);
                long newMaxBytesInFiles = cacheSize - ((long) (d * trimRatio));
                evictAboveSize(newMaxBytesInFiles, CacheEventListener.EvictionReason.CACHE_MANAGER_TRIMMED);
            } catch (IOException ioe) {
                this.mCacheErrorLogger.logError(CacheErrorLogger.CacheErrorCategory.EVICTION, TAG, "trimBy: " + ioe.getMessage(), ioe);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean maybeUpdateFileCacheSize() {
        long now = this.mClock.now();
        if (this.mCacheStats.isInitialized()) {
            long j = this.mCacheSizeLastUpdateTime;
            if (j != -1 && now - j <= FILECACHE_SIZE_UPDATE_PERIOD_MS) {
                return false;
            }
        }
        maybeUpdateFileCacheSizeAndIndex();
        this.mCacheSizeLastUpdateTime = now;
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:40:0x00dc A[Catch: IOException -> 0x00fa, TRY_LEAVE, TryCatch #0 {IOException -> 0x00fa, blocks: (B:38:0x00d2, B:40:0x00dc), top: B:52:0x00d2 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void maybeUpdateFileCacheSizeAndIndex() {
        /*
            Method dump skipped, instructions count: 305
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.facebook.cache.disk.DiskStorageCache.maybeUpdateFileCacheSizeAndIndex():void");
    }

    private static List<String> getResourceIds(CacheKey key) {
        try {
            if (key instanceof MultiCacheKey) {
                List<CacheKey> keys = ((MultiCacheKey) key).getCacheKeys();
                List<String> ids = new ArrayList<>(keys.size());
                for (int i = 0; i < keys.size(); i++) {
                    ids.add(secureHashKey(keys.get(i)));
                }
                return ids;
            }
            List<String> ids2 = new ArrayList<>(1);
            ids2.add(secureHashKey(key));
            return ids2;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    static String getFirstResourceId(CacheKey key) {
        try {
            if (key instanceof MultiCacheKey) {
                List<CacheKey> keys = ((MultiCacheKey) key).getCacheKeys();
                return secureHashKey(keys.get(0));
            }
            return secureHashKey(key);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    private static String secureHashKey(CacheKey key) throws UnsupportedEncodingException {
        return SecureHashUtil.makeSHA1HashBase64(key.toString().getBytes("UTF-8"));
    }

    private static SharedPreferences initializeSharedPreferences(Context context, String directoryName) {
        Context applicationContext = context.getApplicationContext();
        return applicationContext.getSharedPreferences(SHARED_PREFS_FILENAME_PREFIX + directoryName, 0);
    }

    private void addKeyToIndex(Integer hashKey, String resourceId) {
        this.mIndex.put(hashKey, resourceId);
        this.mResourceIndex.add(resourceId);
        DiskStorageCacheUtil.addDiskCacheEntry(hashKey, resourceId, this.mSharedPreferences);
    }

    private void removeKeyFromIndex(Integer hashKey) {
        String resourceId = this.mIndex.remove(hashKey);
        if (resourceId != null) {
            this.mResourceIndex.remove(resourceId);
            DiskStorageCacheUtil.deleteDiskCacheEntry(hashKey, this.mSharedPreferences);
        }
    }

    private void removeValueFromIndex(String resourceId) {
        Integer hashKey = removeKeyByValue(this.mIndex, resourceId);
        removeKeyFromIndex(hashKey);
    }

    private static Integer removeKeyByValue(Map<Integer, String> index, String value) {
        for (Map.Entry entry : index.entrySet()) {
            if (entry.getValue().equals(value)) {
                return entry.getKey();
            }
        }
        return 0;
    }
}
