package en.openvem.standardv2.service;

import android.content.Context;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.PublishMqttData;
import en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.utils.AppUpdateUtil;
import en.openvem.standardv2.utils.DataUtil;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.apache.http.cookie.ClientCookie;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ClientEntry {
    private static String TAG = "ClientEntry";
    private static volatile ClientEntry manager;
    private MqOldClient mqOldClient;

    private ClientEntry() {
        this.mqOldClient = null;
        if (0 == 0) {
            this.mqOldClient = new MqOldClient();
        }
    }

    public static ClientEntry getInstance() {
        if (manager == null) {
            synchronized (ClientEntry.class) {
                if (manager == null) {
                    manager = new ClientEntry();
                }
            }
        }
        return manager;
    }

    public synchronized void main(Context context) throws Throwable {
        while (!CommonUtil.isNetworkConnected(context)) {
            Log.e(TAG, "-----没有网络失败！");
            Thread.sleep(1000L);
        }
        Log.e(TAG, "-----有网了！");
        while (!this.mqOldClient.connect(context)) {
            Thread.sleep(DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS);
        }
        startUpload(context);
        try {
            DataSql dataSql = new DataSql(context);
            String data_str = dataSql.getConfigValue("appUpdate");
            dataSql.Close();
            Log.d(TAG, "更新的数据:" + data_str);
            if (!TextUtils.isEmpty(data_str)) {
                JSONObject data = new JSONObject(data_str);
                data.getString("url");
                String number = data.getString("number");
                String version = data.getString(ClientCookie.VERSION_ATTR);
                data.getString("md5");
                String require_version = data.getString("require_version");
                if (version.equals(AppUpdateUtil.getInstance().getVersion(context))) {
                    String msg = PublishMqttData.createAppUpload(context, number, require_version, version, "3", "100", "安装成功");
                    publish(msg);
                } else {
                    String msg2 = PublishMqttData.createAppUpload(context, number, require_version, version, "4", ConfigUtil.WX_FACE_YONG_UNKNOW, "安装失败");
                    publish(msg2);
                }
                DataSql dataSql2 = new DataSql(context);
                dataSql2.saveConfigValue("appUpdate", "");
                dataSql2.Close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void disConnect() {
        try {
            MqOldClient mqOldClient = this.mqOldClient;
            if (mqOldClient == null) {
                return;
            }
            mqOldClient.disConnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startUpload(final Context context) {
        ScheduledExecutorService scheduledThreadPool = Executors.newSingleThreadScheduledExecutor();
        scheduledThreadPool.scheduleAtFixedRate(new Runnable() { // from class: en.openvem.standardv2.service.ClientEntry.1
            @Override // java.lang.Runnable
            public void run() {
                Log.e(ClientEntry.TAG, "startUpload");
                Context context2 = context;
                if (context2 instanceof HomeSmallActivity) {
                    try {
                        String msg = PublishMqttData.createRssiUpload(context, ((HomeSmallActivity) context).getRessid() + "");
                        ClientEntry.this.publish(msg);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (context2 instanceof WaimaoMainActivity) {
                    try {
                        String msg2 = PublishMqttData.createRssiUpload(context, ((WaimaoMainActivity) context).getRessid() + "");
                        ClientEntry.this.publish(msg2);
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                } else if (context2 instanceof SmokeWaimaoV3Activity) {
                    try {
                        String msg3 = PublishMqttData.createRssiUpload(context, ((SmokeWaimaoV3Activity) context).getRessid() + "");
                        ClientEntry.this.publish(msg3);
                    } catch (Exception e3) {
                        e3.printStackTrace();
                    }
                } else if (context2 instanceof WaimaoV3Activity) {
                    try {
                        String msg4 = PublishMqttData.createRssiUpload(context, ((WaimaoV3Activity) context).getRessid() + "");
                        ClientEntry.this.publish(msg4);
                    } catch (Exception e4) {
                        e4.printStackTrace();
                    }
                }
                try {
                    String rssi = ClientEntry.getICCID(context);
                    Log.e(ClientEntry.TAG, "rssi:" + rssi);
                    String msg5 = PublishMqttData.createCardUpload(context, TextUtils.isEmpty(rssi) ? "000000000" : rssi);
                    ClientEntry.this.publish(msg5);
                } catch (Exception e5) {
                    e5.printStackTrace();
                }
                Log.e(ClientEntry.TAG, "endUpload");
            }
        }, 0L, 5L, TimeUnit.MINUTES);
    }

    public synchronized void publish(String msg) {
        MqOldClient mqOldClient = this.mqOldClient;
        if (mqOldClient != null) {
            mqOldClient.publish(DataUtil.getBase64encodeData(msg));
        }
    }

    public static String getICCID(Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE);
        return tm.getSimSerialNumber();
    }
}
