package com.tbtech.lynn.sell.a;

import java.io.IOException;

/* loaded from: classes2.dex */
final class e implements com.tbtech.lynn.sell.broadcast.a {
    private /* synthetic */ d a;

    e(d dVar) {
        this.a = dVar;
    }

    @Override // com.tbtech.lynn.sell.broadcast.a
    public final void a() throws IOException {
        this.a.f = com.tbtech.lynn.sell.c.d.a();
        if (!this.a.e) {
            d.b(this.a);
        }
        if (d.c(this.a.o)) {
            d.e(this.a);
        } else {
            d.d(this.a);
        }
        if (d.c(this.a.h)) {
            d dVar = this.a;
            com.tbtech.lynn.sell.c.f.a().a("http://data.tb-tech.cn/device/id?uiddata=" + dVar.g, new i(dVar));
        }
    }

    @Override // com.tbtech.lynn.sell.broadcast.a
    public final void b() {
    }
}
