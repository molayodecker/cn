package com.shuyu.gsyvideoplayer.video.base;

import android.content.Context;
import android.view.Surface;
import com.shuyu.gsyvideoplayer.listener.GSYMediaPlayerListener;
import com.shuyu.gsyvideoplayer.player.IPlayerManager;
import java.io.File;
import java.util.Map;

/* loaded from: classes2.dex */
public interface GSYVideoViewBridge {
    boolean cachePreview(Context context, File cacheDir, String url);

    void clearCache(Context context, File cacheDir, String url);

    int getBufferedPercentage();

    long getCurrentPosition();

    int getCurrentVideoHeight();

    int getCurrentVideoWidth();

    long getDuration();

    int getLastState();

    long getNetSpeed();

    int getPlayPosition();

    String getPlayTag();

    IPlayerManager getPlayer();

    int getRotateInfoFlag();

    int getVideoHeight();

    int getVideoSarDen();

    int getVideoSarNum();

    int getVideoWidth();

    boolean isCacheFile();

    boolean isPlaying();

    boolean isSurfaceSupportLockCanvas();

    GSYMediaPlayerListener lastListener();

    GSYMediaPlayerListener listener();

    void pause();

    void prepare(final String url, final Map<String, String> mapHeadData, boolean loop, float speed, boolean cache, File cachePath);

    void releaseMediaPlayer();

    void releaseSurface(Surface surface);

    void seekTo(long time);

    void setCurrentVideoHeight(int currentVideoHeight);

    void setCurrentVideoWidth(int currentVideoWidth);

    void setDisplay(Surface holder);

    void setLastListener(GSYMediaPlayerListener lastListener);

    void setLastState(int lastState);

    void setListener(GSYMediaPlayerListener listener);

    void setPlayPosition(int playPosition);

    void setPlayTag(String playTag);

    void setSpeed(float speed, boolean soundTouch);

    void setSpeedPlaying(float speed, boolean soundTouch);

    void start();

    void stop();
}
