package com.tbtech.lynn.sell.a;

import androidx.core.app.NotificationCompat;
import org.json.JSONObject;

/* loaded from: classes2.dex */
final class i implements com.tbtech.lynn.sell.c.m {
    private /* synthetic */ d a;

    i(d dVar) {
        this.a = dVar;
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a() {
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a(String str) {
        String strA;
        com.tbtech.lynn.sell.c.c.a();
        JSONObject jSONObjectA = com.tbtech.lynn.sell.c.b.a(str);
        if (jSONObjectA == null || !jSONObjectA.has("device_id") || (strA = com.tbtech.lynn.sell.c.b.a(jSONObjectA, "device_id")) == null || strA.length() <= 0 || strA.contains(NotificationCompat.CATEGORY_ERROR)) {
            return;
        }
        this.a.h = strA;
        com.tbtech.lynn.sell.c.n.a("device_id_sdk", this.a.h);
        if (this.a.C != null) {
            this.a.C.a(this.a.h);
        }
    }
}
