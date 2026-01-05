package en.openvem.standardv2.presenter;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.DeviceInitializationView;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.SqlUtil;
import java.io.UnsupportedEncodingException;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class DeviceInitializationPresenter {
    private String TAG = getClass().getSimpleName();
    private boolean activate_status = false;
    private Bitmap bitmap;
    private Context context;
    private DeviceInitializationView deviceInitializationView;
    private Timer timer;

    public DeviceInitializationPresenter(DeviceInitializationView deviceInitializationView, Context context) {
        this.deviceInitializationView = deviceInitializationView;
        this.context = context;
    }

    public void showBit(String uri) throws UnsupportedEncodingException {
        Bitmap bitmapGenerateBitmap = BitUtil.generateBitmap(uri, 600, 600);
        this.bitmap = bitmapGenerateBitmap;
        if (bitmapGenerateBitmap != null && !bitmapGenerateBitmap.isRecycled()) {
            this.deviceInitializationView.initBit(this.bitmap);
            startTimer();
        }
    }

    public void startTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.DeviceInitializationPresenter.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                DeviceInitializationPresenter.this.select_activate();
            }
        }, 1000L, 1000L);
    }

    public void clear() {
        Bitmap bitmap = this.bitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.bitmap.isRecycled();
            this.bitmap = null;
        }
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void select_activate() {
        if (this.activate_status) {
            return;
        }
        String header = ConfigUtil.api_machine_no + "&meid=" + ConfigUtil.clientId;
        OkHttpManager.getInstance().asyncGetJsonObjectByUrl(UrlConfig.URL + UrlConfig.ACTIVATE_V2 + header, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.DeviceInitializationPresenter.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(DeviceInitializationPresenter.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        int is_activate = jsonObject.getJSONObject("data").getInt("is_activate");
                        if (is_activate == 1) {
                            DeviceInitializationPresenter.this.activate_status = true;
                            if (DeviceInitializationPresenter.this.timer != null) {
                                DeviceInitializationPresenter.this.timer.cancel();
                                DeviceInitializationPresenter.this.timer = null;
                            }
                            ContentValues values = new ContentValues();
                            values.put(InstallData.INSTALLSTATUS, (Integer) 3);
                            SqlUtil.getInstance().sql_Install_Status_Update(DeviceInitializationPresenter.this.context, values);
                            DeviceInitializationPresenter.this.deviceInitializationView.into_DeviceInitializationTwo();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }
}
