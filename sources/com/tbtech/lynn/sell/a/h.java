package com.tbtech.lynn.sell.a;

import java.io.IOException;
import org.json.JSONObject;
import tv.danmaku.ijk.media.player.IjkMediaPlayer;

/* loaded from: classes2.dex */
final class h implements com.tbtech.lynn.sell.c.m {
    private /* synthetic */ d a;

    h(d dVar) {
        this.a = dVar;
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a() {
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a(String str) throws IOException {
        com.tbtech.lynn.sell.c.c.a();
        JSONObject jSONObjectA = com.tbtech.lynn.sell.c.b.a(str);
        if (jSONObjectA != null) {
            int iB = com.tbtech.lynn.sell.c.b.b(jSONObjectA, "port");
            if (iB > 0) {
                this.a.p = iB;
                com.tbtech.lynn.sell.c.n.a("port", iB);
            }
            String strA = com.tbtech.lynn.sell.c.b.a(jSONObjectA, IjkMediaPlayer.OnNativeInvokeListener.ARG_IP);
            d dVar = this.a;
            if (d.c(strA)) {
                return;
            }
            this.a.o = strA;
            com.tbtech.lynn.sell.c.n.a(IjkMediaPlayer.OnNativeInvokeListener.ARG_IP, strA);
            this.a.x = 0;
            d.d(this.a);
        }
    }
}
