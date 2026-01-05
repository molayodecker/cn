package tv.danmaku.ijk.media.player.misc;

import java.io.IOException;

/* loaded from: classes3.dex */
public interface IMediaDataSource {
    void close() throws IOException;

    long getSize() throws IOException;

    int readAt(long position, byte[] buffer, int offset, int size) throws IOException;
}
