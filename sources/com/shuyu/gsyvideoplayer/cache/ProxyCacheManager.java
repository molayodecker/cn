package com.shuyu.gsyvideoplayer.cache;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import com.danikula.videocache.CacheListener;
import com.danikula.videocache.HttpProxyCacheServer;
import com.danikula.videocache.file.Md5FileNameGenerator;
import com.danikula.videocache.headers.HeaderInjector;
import com.shuyu.gsyvideoplayer.cache.ICacheManager;
import com.shuyu.gsyvideoplayer.utils.CommonUtil;
import com.shuyu.gsyvideoplayer.utils.FileUtils;
import com.shuyu.gsyvideoplayer.utils.StorageUtils;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import tv.danmaku.ijk.media.player.IMediaPlayer;

/* loaded from: classes2.dex */
public class ProxyCacheManager implements ICacheManager, CacheListener {
    private static ProxyCacheManager proxyCacheManager;
    private ICacheManager.ICacheAvailableListener cacheAvailableListener;
    protected File mCacheDir;
    protected boolean mCacheFile;
    protected Map<String, String> mMapHeadData;
    protected HttpProxyCacheServer proxy;

    public static synchronized ProxyCacheManager instance() {
        if (proxyCacheManager == null) {
            proxyCacheManager = new ProxyCacheManager();
        }
        return proxyCacheManager;
    }

    @Override // com.danikula.videocache.CacheListener
    public void onCacheAvailable(File cacheFile, String url, int percentsAvailable) {
        ICacheManager.ICacheAvailableListener iCacheAvailableListener = this.cacheAvailableListener;
        if (iCacheAvailableListener != null) {
            iCacheAvailableListener.onCacheAvailable(cacheFile, url, percentsAvailable);
        }
    }

    @Override // com.shuyu.gsyvideoplayer.cache.ICacheManager
    public void doCacheLogic(Context context, IMediaPlayer mediaPlayer, String originUrl, Map<String, String> header, File cachePath) throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        String url = originUrl;
        if (!url.startsWith("http") || url.contains("127.0.0.1") || url.contains(".m3u8")) {
            if (!url.startsWith("http") && !url.startsWith("rtmp") && !url.startsWith("rtsp") && !url.contains(".m3u8")) {
                this.mCacheFile = true;
            }
        } else {
            HttpProxyCacheServer proxy = getProxy(context.getApplicationContext(), cachePath);
            if (proxy != null) {
                url = proxy.getProxyUrl(url);
                boolean z = !url.startsWith("http");
                this.mCacheFile = z;
                if (!z) {
                    proxy.registerCacheListener(this, originUrl);
                }
            }
        }
        try {
            mediaPlayer.setDataSource(context, Uri.parse(url), header);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.shuyu.gsyvideoplayer.cache.ICacheManager
    public void clearCache(Context context, File cachePath, String url) throws NoSuchAlgorithmException {
        if (TextUtils.isEmpty(url)) {
            String path = StorageUtils.getIndividualCacheDirectory(context.getApplicationContext()).getAbsolutePath();
            FileUtils.deleteFiles(new File(path));
            return;
        }
        Md5FileNameGenerator md5FileNameGenerator = new Md5FileNameGenerator();
        String name = md5FileNameGenerator.generate(url);
        if (cachePath != null) {
            String tmpPath = cachePath.getAbsolutePath() + File.separator + name + ".download";
            String path2 = cachePath.getAbsolutePath() + File.separator + name;
            CommonUtil.deleteFile(tmpPath);
            CommonUtil.deleteFile(path2);
            return;
        }
        String pathTmp = StorageUtils.getIndividualCacheDirectory(context.getApplicationContext()).getAbsolutePath() + File.separator + name + ".download";
        String path3 = StorageUtils.getIndividualCacheDirectory(context.getApplicationContext()).getAbsolutePath() + File.separator + name;
        CommonUtil.deleteFile(pathTmp);
        CommonUtil.deleteFile(path3);
    }

    @Override // com.shuyu.gsyvideoplayer.cache.ICacheManager
    public void release() {
        HttpProxyCacheServer httpProxyCacheServer = this.proxy;
        if (httpProxyCacheServer != null) {
            try {
                httpProxyCacheServer.unregisterCacheListener(this);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override // com.shuyu.gsyvideoplayer.cache.ICacheManager
    public boolean cachePreview(Context context, File cacheDir, String url) throws IOException {
        HttpProxyCacheServer proxy = getProxy(context.getApplicationContext(), cacheDir);
        if (proxy != null) {
            url = proxy.getProxyUrl(url);
        }
        return !url.startsWith("http");
    }

    @Override // com.shuyu.gsyvideoplayer.cache.ICacheManager
    public boolean hadCached() {
        return this.mCacheFile;
    }

    @Override // com.shuyu.gsyvideoplayer.cache.ICacheManager
    public void setCacheAvailableListener(ICacheManager.ICacheAvailableListener cacheAvailableListener) {
        this.cacheAvailableListener = cacheAvailableListener;
    }

    public HttpProxyCacheServer newProxy(Context context, File file) {
        if (!file.exists()) {
            file.mkdirs();
        }
        HttpProxyCacheServer.Builder builder = new HttpProxyCacheServer.Builder(context);
        builder.cacheDirectory(file);
        builder.headerInjector(new UserAgentHeadersInjector());
        this.mCacheDir = file;
        return builder.build();
    }

    public void setProxy(HttpProxyCacheServer proxy) {
        this.proxy = proxy;
    }

    public HttpProxyCacheServer newProxy(Context context) {
        return new HttpProxyCacheServer.Builder(context.getApplicationContext()).headerInjector(new UserAgentHeadersInjector()).build();
    }

    private class UserAgentHeadersInjector implements HeaderInjector {
        private UserAgentHeadersInjector() {
        }

        @Override // com.danikula.videocache.headers.HeaderInjector
        public Map<String, String> addHeaders(String url) {
            return ProxyCacheManager.this.mMapHeadData == null ? new HashMap() : ProxyCacheManager.this.mMapHeadData;
        }
    }

    protected static HttpProxyCacheServer getProxy(Context context) {
        HttpProxyCacheServer proxy = instance().proxy;
        if (proxy != null) {
            return proxy;
        }
        ProxyCacheManager proxyCacheManagerInstance = instance();
        HttpProxyCacheServer httpProxyCacheServerNewProxy = instance().newProxy(context);
        proxyCacheManagerInstance.proxy = httpProxyCacheServerNewProxy;
        return httpProxyCacheServerNewProxy;
    }

    public static HttpProxyCacheServer getProxy(Context context, File file) throws IOException {
        if (file == null) {
            return getProxy(context);
        }
        if (instance().mCacheDir != null && !instance().mCacheDir.getAbsolutePath().equals(file.getAbsolutePath())) {
            HttpProxyCacheServer proxy = instance().proxy;
            if (proxy != null) {
                proxy.shutdown();
            }
            ProxyCacheManager proxyCacheManagerInstance = instance();
            HttpProxyCacheServer httpProxyCacheServerNewProxy = instance().newProxy(context, file);
            proxyCacheManagerInstance.proxy = httpProxyCacheServerNewProxy;
            return httpProxyCacheServerNewProxy;
        }
        HttpProxyCacheServer proxy2 = instance().proxy;
        if (proxy2 != null) {
            return proxy2;
        }
        ProxyCacheManager proxyCacheManagerInstance2 = instance();
        HttpProxyCacheServer httpProxyCacheServerNewProxy2 = instance().newProxy(context, file);
        proxyCacheManagerInstance2.proxy = httpProxyCacheServerNewProxy2;
        return httpProxyCacheServerNewProxy2;
    }
}
