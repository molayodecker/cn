package com.facebook.cache.disk;

import android.content.SharedPreferences;
import com.facebook.common.logging.FLog;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

/* loaded from: classes2.dex */
public final class DiskStorageCacheUtil {
    private static final String TAG = DiskStorageCacheUtil.class.getSimpleName();

    private DiskStorageCacheUtil() {
    }

    protected static void addDiskCacheEntry(Integer hashKey, String resourceId, SharedPreferences sharedPreferences) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(String.valueOf(hashKey), resourceId);
        editor.apply();
    }

    protected static void deleteDiskCacheEntry(Integer hashKey, SharedPreferences sharedPreferences) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(String.valueOf(hashKey));
        editor.apply();
    }

    protected static synchronized Map<Integer, String> readStoredIndex(@Nullable SharedPreferences sharedPreferences, Set<String> resourceIndex) {
        Map<Integer, String> index = new HashMap<>();
        if (sharedPreferences == null) {
            return index;
        }
        Map<String, ?> allEntries = sharedPreferences.getAll();
        SharedPreferences.Editor editor = sharedPreferences.edit();
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            if (entry.getValue() instanceof String) {
                Integer key = Integer.valueOf(Integer.parseInt(entry.getKey()));
                if (resourceIndex.contains(entry.getValue())) {
                    index.put(key, (String) entry.getValue());
                } else {
                    editor.remove(String.valueOf(entry.getKey()));
                }
            } else {
                FLog.e(TAG, "SharedPreference doesn't store right data type");
            }
        }
        editor.apply();
        return index;
    }

    protected static void clearDiskEntries(SharedPreferences sharedPreferences) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}
