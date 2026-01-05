package com.tbtech.lynn.sell.serial;

import com.tbtech.lynn.sell.a.n;

/* loaded from: classes2.dex */
final class h implements n {
    private /* synthetic */ SerialOperation a;

    h(SerialOperation serialOperation) {
        this.a = serialOperation;
    }

    @Override // com.tbtech.lynn.sell.a.n
    public final void a() {
        this.a.H = true;
        com.tbtech.lynn.sell.c.n.a("machine_lock_status", this.a.H);
    }

    @Override // com.tbtech.lynn.sell.a.n
    public final void b() {
        this.a.H = false;
        com.tbtech.lynn.sell.c.n.a("machine_lock_status", this.a.H);
    }
}
