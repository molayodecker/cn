package tv.danmaku.ijk.media.exo2;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import com.google.android.exoplayer2.ext.rtmp.RtmpDataSourceFactory;
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory;
import com.google.android.exoplayer2.source.ExtractorMediaSource;
import com.google.android.exoplayer2.source.LoopingMediaSource;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.dash.DashMediaSource;
import com.google.android.exoplayer2.source.dash.DefaultDashChunkSource;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.source.smoothstreaming.DefaultSsChunkSource;
import com.google.android.exoplayer2.source.smoothstreaming.SsMediaSource;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter;
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSourceFactory;
import com.google.android.exoplayer2.upstream.TransferListener;
import com.google.android.exoplayer2.upstream.cache.Cache;
import com.google.android.exoplayer2.upstream.cache.CacheDataSourceFactory;
import com.google.android.exoplayer2.upstream.cache.CacheSpan;
import com.google.android.exoplayer2.upstream.cache.CacheUtil;
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor;
import com.google.android.exoplayer2.upstream.cache.SimpleCache;
import com.google.android.exoplayer2.util.Util;
import java.io.File;
import java.util.Map;
import java.util.NavigableSet;

/* loaded from: classes3.dex */
public class ExoSourceManager {
    private static final long DEFAULT_MAX_SIZE = 536870912;
    private static final String TAG = "ExoSourceManager";
    public static final int TYPE_RTMP = 4;
    protected static Cache mCache;
    private boolean isCached = false;
    protected Context mAppContext;
    protected String mDataSource;
    protected Map<String, String> mMapHeadData;

    public static ExoSourceManager newInstance(Context context, Map<String, String> mapHeadData) {
        return new ExoSourceManager(context, mapHeadData);
    }

    private ExoSourceManager(Context context, Map<String, String> mapHeadData) {
        this.mAppContext = context.getApplicationContext();
        this.mMapHeadData = mapHeadData;
    }

    public MediaSource getMediaSource(String dataSource, boolean preview, boolean cacheEnable, boolean isLooping, File cacheDir) {
        MediaSource mediaSource;
        this.mDataSource = dataSource;
        Uri contentUri = Uri.parse(dataSource);
        int contentType = inferContentType(dataSource);
        switch (contentType) {
            case 0:
                DefaultDashChunkSource.Factory factory = new DefaultDashChunkSource.Factory(getDataSourceFactoryCache(this.mAppContext, cacheEnable, preview, cacheDir));
                Context context = this.mAppContext;
                mediaSource = new DashMediaSource.Factory(factory, new DefaultDataSourceFactory(context, (TransferListener<? super DataSource>) null, getHttpDataSourceFactory(context, preview))).createMediaSource(contentUri);
                break;
            case 1:
                DefaultSsChunkSource.Factory factory2 = new DefaultSsChunkSource.Factory(getDataSourceFactoryCache(this.mAppContext, cacheEnable, preview, cacheDir));
                Context context2 = this.mAppContext;
                mediaSource = new SsMediaSource.Factory(factory2, new DefaultDataSourceFactory(context2, (TransferListener<? super DataSource>) null, getHttpDataSourceFactory(context2, preview))).createMediaSource(contentUri);
                break;
            case 2:
                mediaSource = new HlsMediaSource.Factory(getDataSourceFactoryCache(this.mAppContext, cacheEnable, preview, cacheDir)).createMediaSource(contentUri);
                break;
            case 3:
            default:
                mediaSource = new ExtractorMediaSource.Factory(getDataSourceFactoryCache(this.mAppContext, cacheEnable, preview, cacheDir)).setExtractorsFactory(new DefaultExtractorsFactory()).createMediaSource(contentUri);
                break;
            case 4:
                RtmpDataSourceFactory rtmpDataSourceFactory = new RtmpDataSourceFactory(null);
                mediaSource = new ExtractorMediaSource.Factory(rtmpDataSourceFactory).setExtractorsFactory(new DefaultExtractorsFactory()).createMediaSource(contentUri);
                break;
        }
        if (isLooping) {
            return new LoopingMediaSource(mediaSource);
        }
        return mediaSource;
    }

    public static int inferContentType(String fileName) {
        String fileName2 = Util.toLowerInvariant(fileName);
        if (fileName2.endsWith(".mpd")) {
            return 0;
        }
        if (fileName2.endsWith(".m3u8")) {
            return 2;
        }
        if (fileName2.endsWith(".ism") || fileName2.endsWith(".isml") || fileName2.endsWith(".ism/manifest") || fileName2.endsWith(".isml/manifest")) {
            return 1;
        }
        if (fileName2.startsWith("rtmp:")) {
            return 4;
        }
        return 3;
    }

    public static synchronized Cache getCacheSingleInstance(Context context, File cacheDir) {
        String dirs = context.getCacheDir().getAbsolutePath();
        if (cacheDir != null) {
            dirs = cacheDir.getAbsolutePath();
        }
        if (mCache == null) {
            String path = dirs + File.separator + "exo";
            boolean isLocked = SimpleCache.isCacheFolderLocked(new File(path));
            if (!isLocked) {
                mCache = new SimpleCache(new File(path), new LeastRecentlyUsedCacheEvictor(536870912L));
            }
        }
        return mCache;
    }

    public void release() {
        this.isCached = false;
        Cache cache = mCache;
        if (cache != null) {
            try {
                cache.release();
                mCache = null;
            } catch (Cache.CacheException e) {
                e.printStackTrace();
            }
        }
    }

    public static void clearCache(Context context, File cacheDir, String url) {
        try {
            Cache cache = getCacheSingleInstance(context, cacheDir);
            if (!TextUtils.isEmpty(url)) {
                if (cache != null) {
                    CacheUtil.remove(cache, CacheUtil.generateKey(Uri.parse(url)));
                }
            } else if (cache != null) {
                for (String key : cache.getKeys()) {
                    CacheUtil.remove(cache, key);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean cachePreView(Context context, File cacheDir, String url) {
        return resolveCacheState(getCacheSingleInstance(context, cacheDir), url);
    }

    public boolean hadCached() {
        return this.isCached;
    }

    private DataSource.Factory getDataSourceFactoryCache(Context context, boolean cacheEnable, boolean preview, File cacheDir) {
        Cache cache;
        if (cacheEnable && (cache = getCacheSingleInstance(context, cacheDir)) != null) {
            this.isCached = resolveCacheState(cache, this.mDataSource);
            return new CacheDataSourceFactory(cache, getDataSourceFactory(context, preview), 2);
        }
        return getDataSourceFactory(context, preview);
    }

    private DataSource.Factory getDataSourceFactory(Context context, boolean preview) {
        return new DefaultDataSourceFactory(context, preview ? null : new DefaultBandwidthMeter(), getHttpDataSourceFactory(context, preview));
    }

    private DataSource.Factory getHttpDataSourceFactory(Context context, boolean preview) {
        DefaultHttpDataSourceFactory dataSourceFactory = new DefaultHttpDataSourceFactory(Util.getUserAgent(context, TAG), preview ? null : new DefaultBandwidthMeter());
        Map<String, String> map = this.mMapHeadData;
        if (map != null && map.size() > 0) {
            for (Map.Entry<String, String> header : this.mMapHeadData.entrySet()) {
                dataSourceFactory.getDefaultRequestProperties().set(header.getKey(), header.getValue());
            }
        }
        return dataSourceFactory;
    }

    private static boolean resolveCacheState(Cache cache, String url) {
        if (TextUtils.isEmpty(url)) {
            return true;
        }
        String key = CacheUtil.generateKey(Uri.parse(url));
        if (!TextUtils.isEmpty(key)) {
            NavigableSet<CacheSpan> cachedSpans = cache.getCachedSpans(key);
            if (cachedSpans.size() == 0) {
                return false;
            }
            long contentLength = cache.getContentLength(key);
            long currentLength = 0;
            for (CacheSpan cachedSpan : cachedSpans) {
                currentLength += cache.getCachedLength(key, cachedSpan.position, cachedSpan.length);
            }
            boolean isCache = currentLength >= contentLength;
            return isCache;
        }
        return false;
    }
}
