package com.tbtech.lynn.sell.serial;

import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes2.dex */
final class j implements androidex.serialport.a {
    private /* synthetic */ SerialOperation a;
    private final /* synthetic */ int b;

    j(SerialOperation serialOperation, int i) {
        this.a = serialOperation;
        this.b = i;
    }

    @Override // androidex.serialport.a
    public final void a(InputStream inputStream, OutputStream outputStream) {
        String unused = this.a.a;
        com.tbtech.lynn.sell.c.c.a();
        this.a.f = new a(inputStream);
        this.a.g = new d(outputStream, this.b);
    }
}
