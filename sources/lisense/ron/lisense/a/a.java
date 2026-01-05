package lisense.ron.lisense.a;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/* loaded from: classes3.dex */
public class a {
    private static volatile a b = null;
    private static final long e = 10000;
    private static final long f = 15000;
    private static final long g = 15000;
    private static final MediaType h = MediaType.parse("application/json;charset=utf-8");
    private static final MediaType i = MediaType.parse("text/x-markdown;charset=utf-8");
    private final String c = a.class.getSimpleName();
    private OkHttpClient a = new OkHttpClient.Builder().connectTimeout(15000, TimeUnit.SECONDS).writeTimeout(15000, TimeUnit.SECONDS).readTimeout(e, TimeUnit.SECONDS).build();
    private Handler d = new Handler(Looper.getMainLooper());

    private a() {
    }

    public static a a() {
        if (b == null) {
            synchronized (a.class) {
                if (b == null) {
                    b = new a();
                }
            }
        }
        return b;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a(Bitmap bitmap, x xVar) {
        this.d.post(new l(this, xVar, bitmap));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a(byte[] bArr, w wVar) {
        this.d.post(new k(this, wVar, bArr));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void b(String str, v vVar) {
        this.d.post(new b(this, vVar, str));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void d(String str, y yVar) {
        this.d.post(new j(this, yVar, str));
    }

    public String a(String str) {
        try {
            Response responseExecute = this.a.newCall(new Request.Builder().url(str).build()).execute();
            if (responseExecute.isSuccessful()) {
                return responseExecute.body().string();
            }
            return null;
        } catch (Exception e2) {
            return null;
        }
    }

    public void a(String str, String str2, y yVar) {
        this.a.newCall(new Request.Builder().url(str).post(RequestBody.create(i, str2)).build()).enqueue(new i(this, yVar));
    }

    public void a(String str, Map<String, String> map, y yVar) {
        FormBody.Builder builder = new FormBody.Builder();
        if (map != null && !map.isEmpty()) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                builder.add(entry.getKey(), entry.getValue());
            }
        }
        this.a.newCall(new Request.Builder().url(str).post(builder.build()).build()).enqueue(new h(this, yVar));
    }

    public void a(String str, v vVar) {
        this.a.newCall(new Request.Builder().url(str).build()).enqueue(new m(this, vVar));
    }

    public void a(String str, w wVar) {
        try {
            Response responseExecute = this.a.newCall(new Request.Builder().url(str).build()).execute();
            if (responseExecute.isSuccessful()) {
                Log.e(this.c, str);
                a(responseExecute.body().bytes(), wVar);
            }
        } catch (Exception e2) {
            Log.e(this.c, e2.toString());
        }
    }

    public void a(String str, x xVar) {
        this.a.newCall(new Request.Builder().url(str).build()).enqueue(new f(this, xVar));
    }

    public void a(String str, y yVar) {
        this.a.newCall(new Request.Builder().url(str).build()).enqueue(new p(this, yVar));
    }

    public void a(String str, RequestBody requestBody, y yVar) {
        this.a.newCall(new Request.Builder().url(str).post(requestBody).build()).enqueue(new n(this, yVar));
    }

    public void b(String str, w wVar) {
        this.a.newCall(new Request.Builder().url(str).build()).enqueue(new e(this, wVar));
    }

    public void b(String str, y yVar) {
        this.a.newCall(new Request.Builder().url(str).build()).enqueue(new t(this, yVar));
    }

    public void b(String str, RequestBody requestBody, y yVar) {
        this.a.newCall(new Request.Builder().url(str).post(requestBody).build()).enqueue(new r(this, yVar));
    }

    public void c(String str, y yVar) {
        this.a.newCall(new Request.Builder().url(str).build()).enqueue(new c(this, yVar));
    }
}
