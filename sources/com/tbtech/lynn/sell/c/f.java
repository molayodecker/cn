package com.tbtech.lynn.sell.c;

import java.util.Map;
import okhttp3.Call;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class f {
    private static final f b = new f();
    private static final int c = 5;
    private String a = "OkHttpRequestUtil";
    private int d = 0;
    private MediaType e = MediaType.parse("application/json; charset=utf-8");

    private f() {
    }

    public static f a() {
        return b;
    }

    private static Call a(String str) {
        return new OkHttpClient().newCall(new Request.Builder().url(str).build());
    }

    private Request a(String str, String str2) {
        return new Request.Builder().url(str).post(RequestBody.create(this.e, str2)).addHeader("content-type", "application/json; charset=utf-8").build();
    }

    private Request a(String str, Map map) {
        JSONObject jSONObject;
        try {
            jSONObject = new JSONObject(b.a(map));
        } catch (JSONException e) {
            e.printStackTrace();
            jSONObject = null;
        }
        c.a();
        new StringBuilder("getRequestPostJson: parameter.toString() = ").append(jSONObject.toString());
        c.a();
        return new Request.Builder().url(str).post(RequestBody.create(this.e, jSONObject.toString())).addHeader("content-type", "application/json; charset=utf-8").build();
    }

    static /* synthetic */ void a(f fVar, Response response, m mVar) {
        if (mVar == null || response == null) {
            return;
        }
        mVar.a(b.a(response));
    }

    private static void a(Response response, m mVar) {
        if (mVar == null || response == null) {
            return;
        }
        mVar.a(b.a(response));
    }

    private void b(String str, m mVar) {
        Call callA = a(str);
        c.a();
        callA.enqueue(new g(this, mVar));
    }

    private void c(String str, Map map, m mVar) {
        new OkHttpClient().newCall(a(str, map)).enqueue(new i(this, mVar));
    }

    public final void a(String str, m mVar) {
        Call callA = a(str);
        c.a();
        callA.enqueue(new h(this, str, mVar));
    }

    public final void a(String str, String str2, m mVar) {
        OkHttpClient okHttpClient = new OkHttpClient();
        StringBuilder sb = new StringBuilder("url = ");
        sb.append(str);
        sb.append(" string = ");
        sb.append(str2);
        c.a();
        okHttpClient.newCall(new Request.Builder().url(str).post(RequestBody.create(this.e, str2)).addHeader("content-type", "application/json; charset=utf-8").build()).enqueue(new k(this, str, str2, mVar));
    }

    public final void a(String str, Map map, m mVar) {
        new OkHttpClient().newCall(a(str, map)).enqueue(new j(this, str, map, mVar));
    }

    public final void b(String str, Map map, m mVar) {
        OkHttpClient okHttpClient = new OkHttpClient();
        FormBody.Builder builder = new FormBody.Builder();
        c.a();
        new StringBuilder("_OkPostParamKeyValue map = ").append(map.toString());
        c.a();
        for (Map.Entry entry : map.entrySet()) {
            builder.add((String) entry.getKey(), (String) entry.getValue());
        }
        okHttpClient.newCall(new Request.Builder().url(str).post(builder.build()).build()).enqueue(new l(this, str, map, mVar));
    }
}
