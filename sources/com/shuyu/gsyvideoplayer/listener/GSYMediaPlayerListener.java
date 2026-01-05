package com.shuyu.gsyvideoplayer.listener;

/* loaded from: classes2.dex */
public interface GSYMediaPlayerListener {
    void onAutoCompletion();

    void onBackFullscreen();

    void onBufferingUpdate(int percent);

    void onCompletion();

    void onError(int what, int extra);

    void onInfo(int what, int extra);

    void onPrepared();

    void onSeekComplete();

    void onVideoPause();

    void onVideoResume();

    void onVideoResume(boolean seek);

    void onVideoSizeChanged();
}
