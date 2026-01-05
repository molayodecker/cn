package com.shuyu.gsyvideoplayer.listener;

import java.io.File;

/* loaded from: classes2.dex */
public interface GSYVideoGifSaveListener {
    void process(int curPosition, int total);

    void result(boolean success, File file);
}
