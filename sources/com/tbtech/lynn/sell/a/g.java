package com.tbtech.lynn.sell.a;

import org.json.JSONObject;

/* loaded from: classes2.dex */
final class g implements com.tbtech.lynn.sell.c.m {
    private /* synthetic */ d a;

    g(d dVar) {
        this.a = dVar;
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a() {
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a(String str) {
        com.tbtech.lynn.sell.c.c.a();
        JSONObject jSONObjectA = com.tbtech.lynn.sell.c.b.a(str);
        if (jSONObjectA != null) {
            this.a.a(com.tbtech.lynn.sell.c.b.b(jSONObjectA, "enable"));
        }
        d.j(this.a);
    }
}
