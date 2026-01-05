package com.shuyu.gsyvideoplayer.render.view.listener;

import android.view.Surface;

/* loaded from: classes2.dex */
public interface IGSYSurfaceListener {
    void onSurfaceAvailable(Surface surface);

    boolean onSurfaceDestroyed(Surface surface);

    void onSurfaceSizeChanged(Surface surface, int width, int height);

    void onSurfaceUpdated(Surface surface);
}
