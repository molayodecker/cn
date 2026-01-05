package com.tbtech.lynn.sell.c;

import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes2.dex */
final class g implements Callback {
    private /* synthetic */ f a;
    private final /* synthetic */ m b;

    g(f fVar, m mVar) {
        this.a = fVar;
        this.b = mVar;
    }

    @Override // okhttp3.Callback
    public final void onFailure(Call call, IOException iOException) {
        m mVar = this.b;
        if (mVar != null) {
            mVar.a();
        }
    }

    @Override // okhttp3.Callback
    public final void onResponse(Call call, Response response) {
        f.a(this.a, response, this.b);
    }
}
