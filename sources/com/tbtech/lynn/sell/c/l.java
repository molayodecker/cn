package com.tbtech.lynn.sell.c;

import java.io.IOException;
import java.util.Map;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/* loaded from: classes2.dex */
final class l implements Callback {
    private /* synthetic */ f a;
    private final /* synthetic */ String b;
    private final /* synthetic */ Map c;
    private final /* synthetic */ m d;

    l(f fVar, String str, Map map, m mVar) {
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
        f fVar = this.a;
        String str = this.b;
        Map map = this.c;
        m mVar = this.d;
        OkHttpClient okHttpClient = new OkHttpClient();
        FormBody.Builder builder = new FormBody.Builder();
        c.a();
        new StringBuilder("_OkPostParamKeyValue map = ").append(map.toString());
        c.a();
        for (Map.Entry entry : map.entrySet()) {
            builder.add((String) entry.getKey(), (String) entry.getValue());
        }
        okHttpClient.newCall(new Request.Builder().url(str).post(builder.build()).build()).enqueue(new l(fVar, str, map, mVar));
    }

    @Override // okhttp3.Callback
    public final void onResponse(Call call, Response response) {
        f.a(this.a, response, this.d);
        this.a.d = 0;
    }
}
