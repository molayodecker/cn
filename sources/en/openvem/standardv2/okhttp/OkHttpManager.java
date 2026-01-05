package en.openvem.standardv2.okhttp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.crash.LogToFile;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import lisense.ron.lisense.ApiOption;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class OkHttpManager {
    private static final long DEFAULT_CONNECT_TIMEOUT_MILLIS = 15;
    private static final long DEFAULT_READ_TIMEOUT_MILLIS = 15;
    private static final long DEFAULT_WRITE_TIMEOUT_MILLIS = 15;
    private static final String LAN = "en";
    private static volatile OkHttpManager manager;
    private final String TAG = OkHttpManager.class.getSimpleName();
    private OkHttpClient client = new OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).writeTimeout(15, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).connectionPool(new ConnectionPool(5, 5, TimeUnit.MINUTES)).dispatcher(new Dispatcher(new ThreadPoolExecutor(0, Integer.MAX_VALUE, 60, TimeUnit.SECONDS, new SynchronousQueue()))).build();
    private Handler handler = new Handler(Looper.getMainLooper());
    private static final MediaType JSON = MediaType.parse("application/json;charset=utf-8");
    private static final MediaType MEDIA_TYPE_MARKDOWN = MediaType.parse("text/x-markdown;charset=utf-8");

    public interface Fun1 {
        void onResponse(String result);
    }

    public interface Fun2 {
        void onResponse(byte[] result);
    }

    public interface Fun3 {
        void onError(IOException e);

        void onResponse(Bitmap bitmap);
    }

    public interface Fun4 {
        void onError();

        void onResponse(JSONObject jsonObject);
    }

    public interface Fun5 {
        void onError();

        void onResponse(Response response);
    }

    private OkHttpManager() {
        ConfigUtil.api_key = ApiOption.getApiKey(ConfigUtil.api_machine_no + ConfigUtil.API_KEY);
    }

    public static OkHttpManager getInstance() {
        if (manager == null) {
            synchronized (OkHttpManager.class) {
                if (manager == null) {
                    manager = new OkHttpManager();
                }
            }
        }
        return manager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSuccessJsonStringMethod(final String jsonValue, final Fun1 callBack) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.1
            @Override // java.lang.Runnable
            public void run() {
                Fun1 fun1 = callBack;
                if (fun1 != null) {
                    try {
                        fun1.onResponse(jsonValue);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSuccessJsonObjectMethod(final String jsonValue, final Fun4 callBack) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.2
            @Override // java.lang.Runnable
            public void run() {
                if (callBack != null) {
                    try {
                        String json_str = jsonValue;
                        callBack.onResponse(new JSONObject(OkHttpManager.this.JSONTokener(json_str)));
                        Log.e(LogToFile.LOG_COM, "返回数据：" + jsonValue);
                        LogToFile.d(LogToFile.LOG_COM, "返回数据：" + jsonValue, "M810");
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String JSONTokener(String in) {
        if (in != null && in.startsWith("\ufeff")) {
            return in.substring(1);
        }
        return in;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSuccessByteMethod(final byte[] data, final Fun2 callBack) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.3
            @Override // java.lang.Runnable
            public void run() {
                Fun2 fun2 = callBack;
                if (fun2 != null) {
                    try {
                        fun2.onResponse(data);
                    } catch (Exception e) {
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSuccessImgMethod(final Bitmap bitmap, final Fun3 callBack) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.4
            @Override // java.lang.Runnable
            public void run() {
                Fun3 fun3 = callBack;
                if (fun3 != null) {
                    try {
                        fun3.onResponse(bitmap);
                    } catch (Exception e) {
                    }
                }
            }
        });
    }

    public String synaGetByUrl(String url) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("api-machine-no", ConfigUtil.api_machine_no).addHeader("lang", "en").build();
        try {
            Response response = this.client.newCall(request).execute();
            if (response.isSuccessful()) {
                return response.body().string();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    public void synaGetBitmapUrl(String url, final Fun2 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("api-machine-no", ConfigUtil.api_machine_no).addHeader("lang", "en").build();
        try {
            Response response2 = this.client.newCall(request).execute();
            if (response2.isSuccessful()) {
                Log.e(this.TAG, url);
                onSuccessByteMethod(response2.body().bytes(), callback);
            }
        } catch (Exception e) {
            Log.e(this.TAG, e.toString());
        }
    }

    public void asyncJsonStringByURL(String url, final Fun1 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("lang", "en").addHeader("api-machine-no", ConfigUtil.api_machine_no).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.5
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessJsonStringMethod(response.body().string(), callback);
                }
            }
        });
    }

    public void asyncJsonObjectByUrl(String url, RequestBody body, final Fun4 callback) {
        Request request = new Request.Builder().url(url).post(body).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.6
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.6.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessJsonObjectMethod(response.body().string(), callback);
                }
            }
        });
    }

    public void asyncGetJsonObjectByUrl_Header(String url, final Fun4 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("api-machine-no", ConfigUtil.api_machine_no).addHeader("lang", "en").build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.7
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessJsonObjectMethod(response.body().string(), callback);
                }
            }
        });
    }

    public void asyncGetJsonObjectByUrl(String url, final Fun4 callback) {
        Request request = new Request.Builder().url(url).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.8
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.8.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessJsonObjectMethod(response.body().string(), callback);
                }
            }
        });
    }

    public void asyncPostJsonObjectByUrl(final String url, RequestBody body, final Fun4 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("api-machine-no", ConfigUtil.api_machine_no).addHeader("lang", "en").post(body).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.9
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.9.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                Log.d("net test", "ThreadPoolState Active threads: " + OkHttpManager.this.client.dispatcher().runningCalls().size());
                if (response != null && response.isSuccessful()) {
                    try {
                        OkHttpManager.this.onSuccessJsonObjectMethod(response.body().string(), callback);
                    } finally {
                        response.body().close();
                    }
                } else if (response != null) {
                }
            }
        });
    }

    public void asyncJsonObjectHeaderByUrl(String url, final Fun4 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("lang", "en").addHeader("api-machine-no", ConfigUtil.api_machine_no).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.10
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e2) {
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, final Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessJsonObjectMethod(response.body().string(), callback);
                }
            }
        });
    }

    public void downloadFile(String url, final Fun5 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("lang", "en").addHeader("api-machine-no", ConfigUtil.api_machine_no).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.11
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.11.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, final Response response) throws IOException {
                Fun5 fun5 = callback;
                if (fun5 != null) {
                    try {
                        fun5.onResponse(response);
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
            }
        });
    }

    public void asyncJsonObjectThreadHeaderByUrl(String url, RequestBody body, final Fun4 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("lang", "en").addHeader("api-machine-no", ConfigUtil.api_machine_no).post(body).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.12
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.12.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, final Response response) throws IOException {
                Fun4 fun4;
                if (response != null && response.isSuccessful() && (fun4 = callback) != null) {
                    try {
                        fun4.onResponse(new JSONObject(response.body().string()));
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
            }
        });
    }

    public void asyncJsonObjectThreadHeaderByUrl(String url, final Fun4 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("lang", "en").addHeader("api-machine-no", ConfigUtil.api_machine_no).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.13
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.13.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError();
                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, final Response response) throws IOException {
                Fun4 fun4;
                if (response != null && response.isSuccessful() && (fun4 = callback) != null) {
                    try {
                        fun4.onResponse(new JSONObject(response.body().string()));
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
            }
        });
    }

    public void asyncGetByteByUrl(String url, final Fun2 callback) {
        Request request = new Request.Builder().url(url).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.14
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessByteMethod(response.body().bytes(), callback);
                }
            }
        });
    }

    public void asyncDownLoadImgtByUrl(String url, final Fun3 callback) {
        ConfigUtil.api_machine_no = TextUtils.isEmpty(ConfigUtil.api_machine_no) ? "" : ConfigUtil.api_machine_no;
        ConfigUtil.api_key = TextUtils.isEmpty(ConfigUtil.api_key) ? "" : ConfigUtil.api_key;
        Request request = new Request.Builder().url(url).addHeader("api-key", ConfigUtil.api_key).addHeader("lang", "en").addHeader("api-machine-no", ConfigUtil.api_machine_no).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.15
            @Override // okhttp3.Callback
            public void onFailure(Call call, final IOException e) {
                OkHttpManager.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.15.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (callback != null) {
                            try {
                                callback.onError(e);
                            } catch (Exception e2) {
                            }
                        }
                    }
                });
                e.printStackTrace();
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    byte[] data = response.body().bytes();
                    Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                    OkHttpManager.this.onSuccessImgMethod(bitmap, callback);
                    System.out.println(data.length);
                }
            }
        });
    }

    public void sendComplexForm(String url, Map<String, String> param, final Fun4 callback) {
        FormBody.Builder form_builder = new FormBody.Builder();
        if (param != null && !param.isEmpty()) {
            for (Map.Entry<String, String> entry : param.entrySet()) {
                form_builder.add(entry.getKey(), entry.getValue());
            }
        }
        RequestBody request_body = form_builder.build();
        Request request = new Request.Builder().url(url).post(request_body).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.16
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessJsonObjectMethod(response.body().string(), callback);
                }
            }
        });
    }

    public void sendStringByPost(String url, String content, final Fun4 callback) {
        Request request = new Request.Builder().url(url).post(RequestBody.create(MEDIA_TYPE_MARKDOWN, content)).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.OkHttpManager.17
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                if (response != null && response.isSuccessful()) {
                    OkHttpManager.this.onSuccessJsonObjectMethod(response.body().string(), callback);
                }
            }
        });
    }
}
