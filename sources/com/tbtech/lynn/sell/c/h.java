package com.tbtech.lynn.sell.c;

import com.google.android.exoplayer2.DefaultRenderersFactory;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes2.dex */
final class h implements Callback {
    private /* synthetic */ f a;
    private final /* synthetic */ String b;
    private final /* synthetic */ m c;

    h(f fVar, String str, m mVar) {
        this.a = fVar;
        this.b = str;
        this.c = mVar;
    }

    @Override // okhttp3.Callback
    public final void onFailure(Call call, IOException iOException) throws InterruptedException {
        if (this.a.d >= 5) {
            if (this.c != null) {
                this.a.d = 0;
                this.c.a();
                return;
            }
            return;
        }
        this.a.d++;
        try {
            Thread.sleep(DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        this.a.a(this.b, this.c);
    }

    @Override // okhttp3.Callback
    public final void onResponse(Call call, Response response) {
        f.a(this.a, response, this.c);
        this.a.d = 0;
    }
}
