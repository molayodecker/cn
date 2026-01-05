package com.google.android.exoplayer2.source.hls.playlist;

import com.google.android.exoplayer2.offline.FilterableManifest;
import java.util.Collections;
import java.util.List;

/* loaded from: classes2.dex */
public abstract class HlsPlaylist implements FilterableManifest<HlsPlaylist, RenditionKey> {
    public final String baseUri;
    public final List<String> tags;

    protected HlsPlaylist(String baseUri, List<String> tags) {
        this.baseUri = baseUri;
        this.tags = Collections.unmodifiableList(tags);
    }
}
