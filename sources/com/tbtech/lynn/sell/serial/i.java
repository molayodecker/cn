package com.tbtech.lynn.sell.serial;

/* loaded from: classes2.dex */
final class i implements com.tbtech.lynn.sell.a.m {
    private /* synthetic */ SerialOperation a;

    i(SerialOperation serialOperation) {
        this.a = serialOperation;
    }

    @Override // com.tbtech.lynn.sell.a.m
    public final void a(String str) {
        if (this.a.af == null || this.a.H) {
            return;
        }
        this.a.af.onDeviceIDListener(str);
    }
}
