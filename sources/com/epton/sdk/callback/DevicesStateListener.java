package com.epton.sdk.callback;

/* loaded from: classes.dex */
public interface DevicesStateListener {
    void onDisconnected(int i);

    void onModeChanged();

    void onStateChanged(int[] iArr, byte[] bArr);
}
