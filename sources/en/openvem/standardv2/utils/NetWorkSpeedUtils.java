package en.openvem.standardv2.utils;

import android.content.Context;
import android.net.TrafficStats;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.okhttp.OkHttpManager;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class NetWorkSpeedUtils {
    private Context context;
    private Handler mHandler;
    private long lastTotalRxBytes = 0;
    private long lastTimeStamp = 0;
    private String TAG = getClass().getSimpleName();
    public boolean netTestStatus = false;
    private Timer timer = null;

    public NetWorkSpeedUtils(Context context, Handler mHandler) {
        this.context = context;
        this.mHandler = mHandler;
    }

    public void startSpeedTest() {
        if (this.netTestStatus) {
            stopShowNetSpeed();
        } else {
            startShowNetSpeed();
        }
    }

    public void startShowNetSpeed() {
        if (this.timer == null) {
            this.lastTotalRxBytes = getTotalRxBytes();
            this.lastTimeStamp = System.currentTimeMillis();
            this.timer = new Timer();
            getSpeed();
            this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.utils.NetWorkSpeedUtils.1
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    NetWorkSpeedUtils.this.showNetSpeed();
                }
            }, 1000L, 1000L);
            this.netTestStatus = true;
        }
    }

    public void stopShowNetSpeed() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.netTestStatus = false;
    }

    private long getTotalRxBytes() {
        if (TrafficStats.getUidRxBytes(this.context.getApplicationInfo().uid) == -1) {
            return 0L;
        }
        return TrafficStats.getTotalRxBytes() / 1024;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNetSpeed() {
        long nowTotalRxBytes = getTotalRxBytes();
        long nowTimeStamp = System.currentTimeMillis();
        long j = this.lastTotalRxBytes;
        long j2 = this.lastTimeStamp;
        long speed = ((nowTotalRxBytes - j) * 1000) / (nowTimeStamp - j2);
        long j3 = ((nowTotalRxBytes - j) * 1000) % (nowTimeStamp - j2);
        this.lastTimeStamp = nowTimeStamp;
        this.lastTotalRxBytes = nowTotalRxBytes;
        Message msg = this.mHandler.obtainMessage();
        msg.what = 100;
        msg.obj = Long.valueOf(speed);
        this.mHandler.sendMessage(msg);
    }

    private void getSpeed() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_NETWORK_SPEED_FILE, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.NetWorkSpeedUtils.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(NetWorkSpeedUtils.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        jsonObject.getJSONObject("data").getString("file_name");
                        String full_file_url = jsonObject.getJSONObject("data").getString("full_file_url");
                        if (!TextUtils.isEmpty(full_file_url)) {
                            OkHttpManager.getInstance().asyncGetByteByUrl(full_file_url, new OkHttpManager.Fun2() { // from class: en.openvem.standardv2.utils.NetWorkSpeedUtils.2.1
                                @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun2
                                public void onResponse(byte[] result) {
                                }
                            });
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
