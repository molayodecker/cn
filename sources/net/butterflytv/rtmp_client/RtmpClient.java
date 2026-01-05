package net.butterflytv.rtmp_client;

import java.io.IOException;

/* loaded from: classes3.dex */
public class RtmpClient {
    public static final int OPEN_SUCCESS = 1;
    private long rtmpPointer = 0;

    private native long nativeAlloc();

    private native void nativeClose(long j);

    private native boolean nativeIsConnected(long j);

    private native int nativeOpen(String str, boolean z, long j);

    private native boolean nativePause(boolean z, long j);

    private native int nativeRead(byte[] bArr, int i, int i2, long j) throws IOException;

    private native int nativeWrite(byte[] bArr, long j) throws IOException;

    static {
        System.loadLibrary("rtmp-jni");
    }

    public static class RtmpIOException extends IOException {
        public static final int OPEN_ALLOC = -1;
        public static final int OPEN_CONNECT = -3;
        public static final int OPEN_CONNECT_STREAM = -4;
        public static final int OPEN_SETUP_URL = -2;
        public final int errorCode;

        public RtmpIOException(int errorCode) {
            this.errorCode = errorCode;
        }
    }

    public void open(String url, boolean isPublishMode) throws RtmpIOException {
        long jNativeAlloc = nativeAlloc();
        this.rtmpPointer = jNativeAlloc;
        int result = nativeOpen(url, isPublishMode, jNativeAlloc);
        if (result != 1) {
            this.rtmpPointer = 0L;
            throw new RtmpIOException(result);
        }
    }

    public int read(byte[] data, int offset, int size) throws IOException {
        return nativeRead(data, offset, size, this.rtmpPointer);
    }

    public int write(byte[] data) throws IOException {
        return nativeWrite(data, this.rtmpPointer);
    }

    public boolean pause(boolean pause) {
        return nativePause(pause, this.rtmpPointer);
    }

    public boolean isConnected() {
        return nativeIsConnected(this.rtmpPointer);
    }

    public void close() {
        nativeClose(this.rtmpPointer);
    }
}
