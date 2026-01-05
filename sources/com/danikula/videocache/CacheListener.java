package com.danikula.videocache;

import java.io.File;

/* loaded from: classes2.dex */
public interface CacheListener {
    void onCacheAvailable(File cacheFile, String url, int percentsAvailable);
}
