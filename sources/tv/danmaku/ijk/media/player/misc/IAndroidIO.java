package tv.danmaku.ijk.media.player.misc;

import java.io.IOException;

/* loaded from: classes3.dex */
public interface IAndroidIO {
    int close() throws IOException;

    int open(String url) throws IOException;

    int read(byte[] buffer, int size) throws IOException;

    long seek(long offset, int whence) throws IOException;
}
