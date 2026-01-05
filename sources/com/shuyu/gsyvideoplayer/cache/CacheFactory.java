package com.shuyu.gsyvideoplayer.cache;

/* loaded from: classes2.dex */
public class CacheFactory {
    public static final int CACHE_NULL = -1;
    public static final int EXO_CACHE_PROXY = 1;
    public static final int EXO_DEFAULT = 0;
    private static int sCacheMode = 0;

    public static ICacheManager getCacheManager(int videoType) {
        int i = sCacheMode;
        if (i == -1) {
            return null;
        }
        switch (videoType) {
            case 2:
                if (i == 0) {
                    return new ExoPlayerCacheManager();
                }
                break;
        }
        return new ProxyCacheManager();
    }

    public static void setCacheMode(int mode) {
        sCacheMode = mode;
    }
}
