package com.airbnb.lottie.network;

import android.util.Pair;
import com.airbnb.lottie.LottieComposition;
import com.airbnb.lottie.LottieCompositionFactory;
import com.airbnb.lottie.LottieResult;
import com.airbnb.lottie.utils.Logger;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipInputStream;

/* loaded from: classes2.dex */
public class NetworkFetcher {
    private final LottieNetworkFetcher fetcher;
    private final NetworkCache networkCache;

    public NetworkFetcher(NetworkCache networkCache, LottieNetworkFetcher fetcher) {
        this.networkCache = networkCache;
        this.fetcher = fetcher;
    }

    public LottieResult<LottieComposition> fetchSync(String url, String cacheKey) {
        LottieComposition result = fetchFromCache(url, cacheKey);
        if (result != null) {
            return new LottieResult<>(result);
        }
        Logger.debug("Animation for " + url + " not found in cache. Fetching from network.");
        return fetchFromNetwork(url, cacheKey);
    }

    private LottieComposition fetchFromCache(String url, String cacheKey) {
        Pair<FileExtension, InputStream> cacheResult;
        LottieResult<LottieComposition> result;
        if (cacheKey == null || (cacheResult = this.networkCache.fetch(url)) == null) {
            return null;
        }
        FileExtension extension = (FileExtension) cacheResult.first;
        InputStream inputStream = (InputStream) cacheResult.second;
        if (extension == FileExtension.ZIP) {
            result = LottieCompositionFactory.fromZipStreamSync(new ZipInputStream(inputStream), url);
        } else {
            result = LottieCompositionFactory.fromJsonInputStreamSync(inputStream, url);
        }
        if (result.getValue() == null) {
            return null;
        }
        return result.getValue();
    }

    private LottieResult<LottieComposition> fetchFromNetwork(String url, String cacheKey) {
        Logger.debug("Fetching " + url);
        LottieFetchResult fetchResult = null;
        try {
            try {
                LottieFetchResult fetchResult2 = this.fetcher.fetchSync(url);
                if (!fetchResult2.isSuccessful()) {
                    LottieResult<LottieComposition> lottieResult = new LottieResult<>(new IllegalArgumentException(fetchResult2.error()));
                    if (fetchResult2 != null) {
                        try {
                            fetchResult2.close();
                        } catch (IOException e) {
                            Logger.warning("LottieFetchResult close failed ", e);
                        }
                    }
                    return lottieResult;
                }
                InputStream inputStream = fetchResult2.bodyByteStream();
                String contentType = fetchResult2.contentType();
                LottieResult<LottieComposition> result = fromInputStream(url, inputStream, contentType, cacheKey);
                StringBuilder sb = new StringBuilder();
                sb.append("Completed fetch from network. Success: ");
                sb.append(result.getValue() != null);
                Logger.debug(sb.toString());
                if (fetchResult2 != null) {
                    try {
                        fetchResult2.close();
                    } catch (IOException e2) {
                        Logger.warning("LottieFetchResult close failed ", e2);
                    }
                }
                return result;
            } catch (Throwable th) {
                if (0 != 0) {
                    try {
                        fetchResult.close();
                    } catch (IOException e3) {
                        Logger.warning("LottieFetchResult close failed ", e3);
                    }
                }
                throw th;
            }
        } catch (Exception e4) {
            LottieResult<LottieComposition> lottieResult2 = new LottieResult<>(e4);
            if (0 != 0) {
                try {
                    fetchResult.close();
                } catch (IOException e5) {
                    Logger.warning("LottieFetchResult close failed ", e5);
                }
            }
            return lottieResult2;
        }
    }

    private LottieResult<LottieComposition> fromInputStream(String url, InputStream inputStream, String contentType, String cacheKey) throws IOException {
        FileExtension extension;
        LottieResult<LottieComposition> result;
        if (contentType == null) {
            contentType = "application/json";
        }
        if (contentType.contains("application/zip") || contentType.contains("application/x-zip") || contentType.contains("application/x-zip-compressed") || url.split("\\?")[0].endsWith(".lottie")) {
            Logger.debug("Handling zip response.");
            extension = FileExtension.ZIP;
            result = fromZipStream(url, inputStream, cacheKey);
        } else {
            Logger.debug("Received json response.");
            extension = FileExtension.JSON;
            result = fromJsonStream(url, inputStream, cacheKey);
        }
        if (cacheKey != null && result.getValue() != null) {
            this.networkCache.renameTempFile(url, extension);
        }
        return result;
    }

    private LottieResult<LottieComposition> fromZipStream(String url, InputStream inputStream, String cacheKey) throws IOException {
        if (cacheKey == null) {
            return LottieCompositionFactory.fromZipStreamSync(new ZipInputStream(inputStream), null);
        }
        File file = this.networkCache.writeTempCacheFile(url, inputStream, FileExtension.ZIP);
        return LottieCompositionFactory.fromZipStreamSync(new ZipInputStream(new FileInputStream(file)), url);
    }

    private LottieResult<LottieComposition> fromJsonStream(String url, InputStream inputStream, String cacheKey) throws IOException {
        if (cacheKey == null) {
            return LottieCompositionFactory.fromJsonInputStreamSync(inputStream, null);
        }
        File file = this.networkCache.writeTempCacheFile(url, inputStream, FileExtension.JSON);
        return LottieCompositionFactory.fromJsonInputStreamSync(new FileInputStream(file.getAbsolutePath()), url);
    }
}
