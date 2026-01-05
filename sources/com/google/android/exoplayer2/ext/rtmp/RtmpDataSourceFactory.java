package com.google.android.exoplayer2.ext.rtmp;

import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.TransferListener;

/* loaded from: classes2.dex */
public final class RtmpDataSourceFactory implements DataSource.Factory {
    private final TransferListener<? super RtmpDataSource> listener;

    public RtmpDataSourceFactory() {
        this(null);
    }

    public RtmpDataSourceFactory(TransferListener<? super RtmpDataSource> listener) {
        this.listener = listener;
    }

    @Override // com.google.android.exoplayer2.upstream.DataSource.Factory
    public DataSource createDataSource() {
        return new RtmpDataSource(this.listener);
    }
}
