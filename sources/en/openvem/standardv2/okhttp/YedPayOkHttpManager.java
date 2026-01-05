package en.openvem.standardv2.okhttp;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import en.openvem.standardv2.config.YedPayConfig;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class YedPayOkHttpManager {
    private static final long DEFAULT_CONNECT_TIMEOUT_MILLIS = 60;
    private static final long DEFAULT_READ_TIMEOUT_MILLIS = 60;
    private static final long DEFAULT_WRITE_TIMEOUT_MILLIS = 60;
    private static volatile YedPayOkHttpManager manager;
    private final String TAG = YedPayOkHttpManager.class.getSimpleName();
    private OkHttpClient client = new OkHttpClient.Builder().connectTimeout(60, TimeUnit.SECONDS).writeTimeout(60, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build();
    private Handler handler = new Handler(Looper.getMainLooper());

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

    private YedPayOkHttpManager() {
    }

    public static YedPayOkHttpManager getInstance() {
        if (manager == null) {
            synchronized (YedPayOkHttpManager.class) {
                if (manager == null) {
                    manager = new YedPayOkHttpManager();
                }
            }
        }
        return manager;
    }

    public void getYedPay(String url, final Fun4 callback) {
        Request request = new Request.Builder().url(url).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.YedPayOkHttpManager.1
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                Fun4 fun4 = callback;
                if (fun4 != null) {
                    try {
                        fun4.onError();
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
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

    public void getYedPay_ApiKey(Context context, String url, final Fun4 callback) {
        DataSql dataSql = new DataSql(context);
        String api_key = dataSql.getConfigValue(YedPayConfig.SQL_YedPay_Api_Key, "");
        dataSql.Close();
        Request request = new Request.Builder().url(url).addHeader("Authorization", TextUtils.isEmpty(api_key) ? "" : api_key).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.YedPayOkHttpManager.2
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                Fun4 fun4 = callback;
                if (fun4 != null) {
                    try {
                        fun4.onError();
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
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

    public void postYedPay(Context context, String url, RequestBody body, final Fun4 callback) {
        DataSql dataSql = new DataSql(context);
        String api_key = dataSql.getConfigValue(YedPayConfig.SQL_YedPay_Api_Key, "");
        dataSql.Close();
        Request request = new Request.Builder().url(url).post(body).addHeader("Authorization", TextUtils.isEmpty(api_key) ? "" : api_key).build();
        this.client.newCall(request).enqueue(new Callback() { // from class: en.openvem.standardv2.okhttp.YedPayOkHttpManager.3
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                Fun4 fun4 = callback;
                if (fun4 != null) {
                    try {
                        fun4.onError();
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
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
}
