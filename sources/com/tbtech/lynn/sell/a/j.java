package com.tbtech.lynn.sell.a;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

/* loaded from: classes2.dex */
final class j implements b {
    private /* synthetic */ d a;

    j(d dVar) {
        this.a = dVar;
    }

    @Override // com.tbtech.lynn.sell.a.b
    public final void a() throws IOException {
        com.tbtech.lynn.sell.c.c.a();
        this.a.k();
    }

    @Override // com.tbtech.lynn.sell.a.b
    public final void a(byte[] bArr) {
        if (bArr.length == 1 && bArr[0] == 0) {
            return;
        }
        try {
            d dVar = this.a;
            dVar.s = String.valueOf(dVar.s) + new String(bArr, "UTF-8");
            if (com.tbtech.lynn.sell.c.b.b(this.a.s)) {
                d dVar2 = this.a;
                d.f(dVar2, dVar2.s);
                this.a.s = "";
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    @Override // com.tbtech.lynn.sell.a.b
    public final void b() {
        d dVar;
        StringBuilder sb;
        String str;
        this.a.x = 0;
        if (d.c(this.a.g)) {
            dVar = this.a;
            sb = new StringBuilder("{\"mac\":\"");
            sb.append(this.a.f);
            str = "\"}";
        } else {
            dVar = this.a;
            sb = new StringBuilder("{\"request\":\"/device/uiddata/upload\",\"uid_data\":\"");
            sb.append(this.a.g);
            str = "\",\"key\":\"32767\",\"device\":\"vending\"}";
        }
        sb.append(str);
        d.g(dVar, sb.toString());
    }

    @Override // com.tbtech.lynn.sell.a.b
    public final void c() throws IOException {
        com.tbtech.lynn.sell.c.c.a();
        this.a.k();
    }
}
