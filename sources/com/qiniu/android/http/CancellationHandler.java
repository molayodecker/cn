package com.qiniu.android.http;

import java.io.IOException;

/* loaded from: classes2.dex */
public interface CancellationHandler {

    public static class CancellationException extends IOException {
    }

    boolean isCancelled();
}
