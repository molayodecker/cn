package com.epton.sdk.callback;

/* loaded from: classes2.dex */
public interface ADH812StateListener {
    void on812CoordinateReturned(int[] iArr);

    void on812StateReturned(int i);

    void onADH812Disconnected();

    void onVersionReturn(boolean z, String str);
}
