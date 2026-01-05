package com.danikula.videocache.sourcestorage;

import com.danikula.videocache.SourceInfo;

/* loaded from: classes2.dex */
public interface SourceInfoStorage {
    SourceInfo get(String url);

    void put(String url, SourceInfo sourceInfo);

    void release();
}
