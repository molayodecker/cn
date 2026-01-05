package com.tbtech.lynn.sell.c;

import java.io.IOException;
import java.util.Map;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes2.dex */
final class j implements Callback {
    private /* synthetic */ f a;
    private final /* synthetic */ String b;
    private final /* synthetic */ Map c;
    private final /* synthetic */ m d;

    j(f fVar, String str, Map map, m mVar) {
        this.a = fVar;
        this.b = str;
        this.c = map;
        this.d = mVar;
    }

    @Override // okhttp3.Callback
    public final void onFailure(Call call, IOException iOException) throws InterruptedException {
        if (this.a.d >= 5) {
            if (this.d != null) {
                this.a.d = 0;
                this.d.a();
                return;
            }
            return;
        }
        this.a.d++;
        try {
            Thread.sleep(3000L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        this.a.a(this.b, this.c, this.d);
    }

    @Override // okhttp3.Callback
    public final void onResponse(Call call, Response response) {
        f.a(this.a, response, this.d);
        this.a.d = 0;
    }
}
