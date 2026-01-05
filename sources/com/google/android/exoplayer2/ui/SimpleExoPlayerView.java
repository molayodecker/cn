package com.google.android.exoplayer2.ui;

import android.content.Context;
import android.util.AttributeSet;
import com.google.android.exoplayer2.SimpleExoPlayer;

@Deprecated
/* loaded from: classes2.dex */
public final class SimpleExoPlayerView extends PlayerView {
    public SimpleExoPlayerView(Context context) {
        super(context);
    }

    public SimpleExoPlayerView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SimpleExoPlayerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public static void switchTargetView(SimpleExoPlayer player, SimpleExoPlayerView oldPlayerView, SimpleExoPlayerView newPlayerView) {
        PlayerView.switchTargetView(player, oldPlayerView, newPlayerView);
    }
}
