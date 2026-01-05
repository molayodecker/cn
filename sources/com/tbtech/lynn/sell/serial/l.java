package com.tbtech.lynn.sell.serial;

/* loaded from: classes2.dex */
final class l implements f {
    private /* synthetic */ SerialOperation a;

    l(SerialOperation serialOperation) {
        this.a = serialOperation;
    }

    @Override // com.tbtech.lynn.sell.serial.f
    public final void a(byte[] bArr) {
        if (this.a.ag != null) {
            this.a.ag.onSendBuffer(bArr);
        }
    }
}
