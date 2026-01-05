package com.google.android.exoplayer2.video;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.opengl.EGL14;
import android.opengl.EGLDisplay;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.Surface;
import com.google.android.exoplayer2.util.Assertions;
import com.google.android.exoplayer2.util.EGLSurfaceTexture;
import com.google.android.exoplayer2.util.Util;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

/* loaded from: classes2.dex */
public final class DummySurface extends Surface {
    private static final String EXTENSION_PROTECTED_CONTENT = "EGL_EXT_protected_content";
    private static final String EXTENSION_SURFACELESS_CONTEXT = "EGL_KHR_surfaceless_context";
    private static final String TAG = "DummySurface";
    private static int secureMode;
    private static boolean secureModeInitialized;
    public final boolean secure;
    private final DummySurfaceThread thread;
    private boolean threadReleased;

    public static synchronized boolean isSecureSupported(Context context) {
        if (!secureModeInitialized) {
            secureMode = Util.SDK_INT < 24 ? 0 : getSecureModeV24(context);
            secureModeInitialized = true;
        }
        return secureMode != 0;
    }

    public static DummySurface newInstanceV17(Context context, boolean secure) {
        assertApiLevel17OrHigher();
        Assertions.checkState(!secure || isSecureSupported(context));
        DummySurfaceThread thread = new DummySurfaceThread();
        return thread.init(secure ? secureMode : 0);
    }

    private DummySurface(DummySurfaceThread thread, SurfaceTexture surfaceTexture, boolean secure) {
        super(surfaceTexture);
        this.thread = thread;
        this.secure = secure;
    }

    @Override // android.view.Surface
    public void release() {
        super.release();
        synchronized (this.thread) {
            if (!this.threadReleased) {
                this.thread.release();
                this.threadReleased = true;
            }
        }
    }

    private static void assertApiLevel17OrHigher() {
        if (Util.SDK_INT < 17) {
            throw new UnsupportedOperationException("Unsupported prior to API level 17");
        }
    }

    private static int getSecureModeV24(Context context) {
        if (Util.SDK_INT < 26 && ("samsung".equals(Util.MANUFACTURER) || "XT1650".equals(Util.MODEL))) {
            return 0;
        }
        if (Util.SDK_INT < 26 && !context.getPackageManager().hasSystemFeature("android.hardware.vr.high_performance")) {
            return 0;
        }
        EGLDisplay display = EGL14.eglGetDisplay(0);
        String eglExtensions = EGL14.eglQueryString(display, 12373);
        if (eglExtensions != null && eglExtensions.contains(EXTENSION_PROTECTED_CONTENT)) {
            return eglExtensions.contains(EXTENSION_SURFACELESS_CONTEXT) ? 1 : 2;
        }
        return 0;
    }

    /* loaded from: classes.dex */
    private static class DummySurfaceThread extends HandlerThread implements Handler.Callback {
        private static final int MSG_INIT = 1;
        private static final int MSG_RELEASE = 2;

        @MonotonicNonNull
        private EGLSurfaceTexture eglSurfaceTexture;

        @MonotonicNonNull
        private Handler handler;
        private Error initError;
        private RuntimeException initException;
        private DummySurface surface;

        public DummySurfaceThread() {
            super("dummySurface");
        }

        public DummySurface init(int secureMode) {
            start();
            this.handler = new Handler(getLooper(), this);
            this.eglSurfaceTexture = new EGLSurfaceTexture(this.handler);
            boolean wasInterrupted = false;
            synchronized (this) {
                this.handler.obtainMessage(1, secureMode, 0).sendToTarget();
                while (this.surface == null && this.initException == null && this.initError == null) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        wasInterrupted = true;
                    }
                }
            }
            if (wasInterrupted) {
                Thread.currentThread().interrupt();
            }
            RuntimeException runtimeException = this.initException;
            if (runtimeException != null) {
                throw runtimeException;
            }
            Error error = this.initError;
            if (error != null) {
                throw error;
            }
            return (DummySurface) Assertions.checkNotNull(this.surface);
        }

        public void release() {
            Assertions.checkNotNull(this.handler);
            this.handler.sendEmptyMessage(2);
        }

        /* JADX WARN: Removed duplicated region for block: B:58:0x0057 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        @Override // android.os.Handler.Callback
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public boolean handleMessage(android.os.Message r5) {
            /*
                r4 = this;
                int r0 = r5.what
                r1 = 1
                switch(r0) {
                    case 1: goto L1f;
                    case 2: goto L7;
                    default: goto L6;
                }
            L6:
                return r1
            L7:
                r4.releaseInternal()     // Catch: java.lang.Throwable -> Lf
            Lb:
                r4.quit()
                goto L19
            Lf:
                r0 = move-exception
                java.lang.String r2 = "DummySurface"
                java.lang.String r3 = "Failed to release dummy surface"
                android.util.Log.e(r2, r3, r0)     // Catch: java.lang.Throwable -> L1a
                goto Lb
            L19:
                return r1
            L1a:
                r0 = move-exception
                r4.quit()
                throw r0
            L1f:
                int r0 = r5.arg1     // Catch: java.lang.Throwable -> L2d java.lang.Error -> L2f java.lang.RuntimeException -> L42
                r4.initInternal(r0)     // Catch: java.lang.Throwable -> L2d java.lang.Error -> L2f java.lang.RuntimeException -> L42
                monitor-enter(r4)
                r4.notify()     // Catch: java.lang.Throwable -> L2a
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L2a
            L29:
                goto L52
            L2a:
                r0 = move-exception
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L2a
                throw r0
            L2d:
                r0 = move-exception
                goto L56
            L2f:
                r0 = move-exception
                java.lang.String r2 = "DummySurface"
                java.lang.String r3 = "Failed to initialize dummy surface"
                android.util.Log.e(r2, r3, r0)     // Catch: java.lang.Throwable -> L2d
                r4.initError = r0     // Catch: java.lang.Throwable -> L2d
                monitor-enter(r4)
                r4.notify()     // Catch: java.lang.Throwable -> L3f
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L3f
                goto L29
            L3f:
                r0 = move-exception
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L3f
                throw r0
            L42:
                r0 = move-exception
                java.lang.String r2 = "DummySurface"
                java.lang.String r3 = "Failed to initialize dummy surface"
                android.util.Log.e(r2, r3, r0)     // Catch: java.lang.Throwable -> L2d
                r4.initException = r0     // Catch: java.lang.Throwable -> L2d
                monitor-enter(r4)
                r4.notify()     // Catch: java.lang.Throwable -> L53
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L53
                goto L29
            L52:
                return r1
            L53:
                r0 = move-exception
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L53
                throw r0
            L56:
                monitor-enter(r4)
                r4.notify()     // Catch: java.lang.Throwable -> L5c
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L5c
                throw r0
            L5c:
                r0 = move-exception
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L5c
                goto L60
            L5f:
                throw r0
            L60:
                goto L5f
            */
            throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.video.DummySurface.DummySurfaceThread.handleMessage(android.os.Message):boolean");
        }

        private void initInternal(int secureMode) {
            Assertions.checkNotNull(this.eglSurfaceTexture);
            this.eglSurfaceTexture.init(secureMode);
            this.surface = new DummySurface(this, this.eglSurfaceTexture.getSurfaceTexture(), secureMode != 0);
        }

        private void releaseInternal() {
            Assertions.checkNotNull(this.eglSurfaceTexture);
            this.eglSurfaceTexture.release();
        }
    }
}
