package com.shuyu.gsyvideoplayer.cache;

import android.content.Context;
import java.io.File;
import java.util.Map;
import tv.danmaku.ijk.media.player.IMediaPlayer;

/* loaded from: classes2.dex */
public interface ICacheManager {

    public interface ICacheAvailableListener {
        void onCacheAvailable(File cacheFile, String url, int percentsAvailable);
    }

    boolean cachePreview(Context context, File cacheDir, String url);

    void clearCache(Context context, File cachePath, String url);

    void doCacheLogic(Context context, IMediaPlayer mediaPlayer, String url, Map<String, String> header, File cachePath);

    boolean hadCached();

    void release();

    void setCacheAvailableListener(ICacheAvailableListener cacheAvailableListener);
}
