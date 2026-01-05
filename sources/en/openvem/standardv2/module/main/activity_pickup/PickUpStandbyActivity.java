package en.openvem.standardv2.module.main.activity_pickup;

import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.SQLException;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import com.facebook.drawee.view.SimpleDraweeView;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.storage.UpCompletionHandler;
import com.qiniu.android.storage.UploadManager;
import com.qiniu.android.storage.UploadOptions;
import com.tencent.wxpayface.WxPayFace;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.service.ClientEntry;
import en.openvem.standardv2.service.MQTTMessage;
import en.openvem.standardv2.service.MQTTService;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv3.R;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import tv.danmaku.ijk.media.player.IjkMediaMeta;

/* loaded from: classes.dex */
public class PickUpStandbyActivity extends AppCompatActivity {
    private ImageView pick_up_next;
    private SimpleDraweeView pick_up_scan;
    private SimpleDraweeView pick_up_standby_image;
    private String TAG = getClass().getSimpleName();
    ScheduledExecutorService scheduledThreadPoolExecutor = Executors.newSingleThreadScheduledExecutor();

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pick_up_standby);
        initView();
        EventBus.getDefault().register(this);
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ClientEntry.getInstance().main(PickUpStandbyActivity.this);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        }).start();
        getGoodsData();
        getImage();
        CommandSendUtil.openSerial();
        PostUtil.updateVersion(getVersion(), 7);
    }

    public String getVersion() throws PackageManager.NameNotFoundException {
        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(getPackageName(), 0);
            String version = info.versionName;
            return version;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        getPickupImage();
        Log.i(this.TAG, "onResume");
    }

    public void getPickupImage() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_BACKGROUND, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PickUpStandbyActivity.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        JSONArray data = jsonObject.getJSONArray("data");
                        for (int i = 0; i < data.length(); i++) {
                            JSONObject temp = (JSONObject) data.get(i);
                            String type = temp.getString(IjkMediaMeta.IJKM_KEY_TYPE);
                            String image_url = temp.getString(GoodsData.IMAGEURL);
                            if (type.equals("home")) {
                                Uri uri = Uri.parse(image_url);
                                PickUpStandbyActivity.this.pick_up_standby_image.setImageURI(uri);
                            }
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

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        try {
            WxPayFace.getInstance().releaseWxpayface(this);
            ClientEntry.getInstance().disConnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void initView() {
        this.pick_up_next = (ImageView) findViewById(R.id.pick_up_next);
        this.pick_up_scan = (SimpleDraweeView) findViewById(R.id.pick_up_scan);
        this.pick_up_standby_image = (SimpleDraweeView) findViewById(R.id.pick_up_standby_image);
        this.pick_up_next.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setClass(PickUpStandbyActivity.this, PickUpGoodsActivity.class);
                PickUpStandbyActivity.this.startActivity(intent);
            }
        });
    }

    public void getGoodsData() {
        OkHttpManager.getInstance().asyncJsonObjectThreadHeaderByUrl(UrlConfig.URL + UrlConfig.GET_GOODS_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws Throwable {
                DataSql dataSql;
                JSONObject temp;
                int id;
                int goods_id;
                int status;
                String original_price;
                int stock;
                int volume;
                String code;
                String display_code;
                String goods_name;
                String market_price;
                String image_name;
                JSONArray jsonArray;
                String str;
                int category_id;
                int i;
                String str2;
                String goods_unit_name;
                DataSql dataSql2;
                String str3;
                String str4 = GoodsData.IMAGENAME;
                String str5 = GoodsData.BOX_ID;
                String str6 = GoodsData.STOCK;
                String str7 = GoodsData.FLOOR_TYPE;
                String str8 = GoodsData.Yn;
                String str9 = GoodsData.Xn;
                String str10 = GoodsData.SECKILL_PRICE;
                String str11 = GoodsData.IS_SECKILL;
                try {
                    int json_code = jsonObject.getInt("code");
                    String str12 = GoodsData.GOODSUNITNAME;
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str13 = PickUpStandbyActivity.this.TAG;
                    String str14 = GoodsData.CATEGORYID;
                    Log.e(str13, jsonObject.toString());
                    String sqlname = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.IMAGE_PATH;
                    DataUtil.deleteDir(sqlname);
                    if (json_code == 1) {
                        JSONArray jsonArray2 = jsonObject.getJSONArray("data");
                        PickUpStandbyActivity.this.clearSql();
                        DataSql dataSql3 = new DataSql(PickUpStandbyActivity.this);
                        int i2 = 0;
                        while (i2 < jsonArray2.length()) {
                            try {
                                temp = (JSONObject) jsonArray2.get(i2);
                                id = temp.getInt("id");
                                goods_id = temp.getInt("goods_id");
                                status = temp.getInt("status");
                                original_price = temp.getString(GoodsData.ORIGINAL_PRICE);
                                stock = temp.getInt(str6);
                                volume = temp.getInt(GoodsData.VOLUME);
                                code = temp.getString("code");
                                display_code = temp.getString("display_code");
                                goods_name = temp.getString("goods_name");
                                market_price = temp.getString(GoodsData.MARKETPRICE);
                                temp.getString(GoodsData.IMAGEURL);
                                image_name = temp.getString(str4);
                                jsonArray = jsonArray2;
                                str = str14;
                                try {
                                    category_id = temp.getInt(str);
                                    i = i2;
                                    str2 = str12;
                                    goods_unit_name = temp.getString(str2);
                                    dataSql2 = dataSql3;
                                    str3 = str11;
                                } catch (Exception e) {
                                    e = e;
                                    dataSql = dataSql3;
                                } catch (Throwable th) {
                                    th = th;
                                    dataSql = dataSql3;
                                }
                            } catch (Exception e2) {
                                e = e2;
                                dataSql = dataSql3;
                            } catch (Throwable th2) {
                                th = th2;
                                dataSql = dataSql3;
                            }
                            try {
                                int is_seckill = temp.getInt(str3);
                                String str15 = str10;
                                String seckill_price = temp.getString(str15);
                                String str16 = str9;
                                int xn = temp.getInt(str16);
                                String str17 = str8;
                                int yn = temp.getInt(str17);
                                String str18 = str7;
                                int floor_type = temp.getInt(str18);
                                String str19 = str5;
                                int box_id = temp.getInt(str19);
                                String code2 = str4;
                                String sell_price = is_seckill == 1 ? seckill_price : temp.getString(GoodsData.SHELLPRICE);
                                String http_image_url = temp.getString("http_image_url");
                                ContentValues values = new ContentValues();
                                values.put("id", Integer.valueOf(id));
                                values.put("goods_id", Integer.valueOf(goods_id));
                                values.put(str18, Integer.valueOf(floor_type));
                                values.put("status", Integer.valueOf(status));
                                values.put(GoodsData.SHELLPRICE, sell_price);
                                values.put(GoodsData.ORIGINAL_PRICE, original_price);
                                values.put(str6, Integer.valueOf(stock));
                                values.put(GoodsData.VOLUME, Integer.valueOf(volume));
                                values.put("code", code);
                                String str20 = str6;
                                values.put("display_code", display_code);
                                values.put("goods_name", goods_name);
                                values.put(GoodsData.MARKETPRICE, market_price);
                                values.put(GoodsData.IMAGEURL, http_image_url);
                                values.put(code2, image_name);
                                values.put(str, Integer.valueOf(category_id));
                                values.put(str2, goods_unit_name);
                                values.put(str3, Integer.valueOf(is_seckill));
                                str11 = str3;
                                values.put(str19, Integer.valueOf(box_id));
                                values.put(str15, seckill_price);
                                values.put(str16, Integer.valueOf(xn));
                                values.put(str17, Integer.valueOf(yn));
                                dataSql = dataSql2;
                                try {
                                    try {
                                        dataSql.insertGoodsSql(values);
                                        i2 = i + 1;
                                        str7 = str18;
                                        str6 = str20;
                                        jsonArray2 = jsonArray;
                                        str10 = str15;
                                        str9 = str16;
                                        str8 = str17;
                                        str12 = str2;
                                        str5 = str19;
                                        str14 = str;
                                        str4 = code2;
                                        dataSql3 = dataSql;
                                    } catch (Throwable th3) {
                                        th = th3;
                                        dataSql.Close();
                                        throw th;
                                    }
                                } catch (Exception e3) {
                                    e = e3;
                                    e.printStackTrace();
                                    dataSql.Close();
                                }
                            } catch (Exception e4) {
                                e = e4;
                                dataSql = dataSql2;
                            } catch (Throwable th4) {
                                th = th4;
                                dataSql = dataSql2;
                                dataSql.Close();
                                throw th;
                            }
                        }
                        dataSql3.Close();
                    }
                } catch (Exception e5) {
                    PickUpStandbyActivity.this.scheduledThreadPoolExecutor.schedule(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            PickUpStandbyActivity.this.getGoodsData();
                        }
                    }, 5L, TimeUnit.SECONDS);
                    e5.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void getImage() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.WE_CHAT_QRCODE, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.5
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PickUpStandbyActivity.this.TAG, jsonObject.toString());
                    if (json_code == 1) {
                        String qrcode = jsonObject.getJSONObject("data").getString("qrcode");
                        Uri uri_qrcode = Uri.parse(qrcode);
                        PickUpStandbyActivity.this.pick_up_scan.setImageURI(uri_qrcode);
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

    private void insertSql(ContentValues values) {
        DataSql dataSql = new DataSql(this);
        dataSql.insertGoodsSql(values);
        dataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearSql() throws SQLException {
        DataSql dataSql = new DataSql(this);
        dataSql.clearGoodsSql();
        dataSql.Close();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(MQTTMessage mqttMessage) throws JSONException {
        String msg = DataUtil.getBase64Data(mqttMessage.getMessage());
        mqttUpdate(mqttMessage.getMyTopic(), msg);
        Log.e(MQTTService.TAG, "mqtt:" + msg);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:5:0x0016  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void mqttUpdate(java.lang.String r7, java.lang.String r8) throws org.json.JSONException {
        /*
            r6 = this;
            java.lang.String r0 = "content"
            org.json.JSONObject r1 = new org.json.JSONObject     // Catch: java.lang.Exception -> La4
            r1.<init>(r8)     // Catch: java.lang.Exception -> La4
            java.lang.String r2 = "method"
            java.lang.String r2 = r1.getString(r2)     // Catch: java.lang.Exception -> La4
            r3 = -1
            int r4 = r2.hashCode()     // Catch: java.lang.Exception -> La4
            r5 = 1
            switch(r4) {
                case -1809675934: goto L53;
                case 49799869: goto L49;
                case 238151622: goto L3f;
                case 931939735: goto L35;
                case 945580857: goto L2b;
                case 1498173484: goto L21;
                case 1890743078: goto L17;
                default: goto L16;
            }     // Catch: java.lang.Exception -> La4
        L16:
            goto L5c
        L17:
            java.lang.String r4 = "device.goods.get"
            boolean r4 = r2.equals(r4)     // Catch: java.lang.Exception -> La4
            if (r4 == 0) goto L16
            r3 = 5
            goto L5c
        L21:
            java.lang.String r4 = "device.banner.get"
            boolean r4 = r2.equals(r4)     // Catch: java.lang.Exception -> La4
            if (r4 == 0) goto L16
            r3 = 2
            goto L5c
        L2b:
            java.lang.String r4 = "device.stock.update"
            boolean r4 = r2.equals(r4)     // Catch: java.lang.Exception -> La4
            if (r4 == 0) goto L16
            r3 = 1
            goto L5c
        L35:
            java.lang.String r4 = "device.machine.get"
            boolean r4 = r2.equals(r4)     // Catch: java.lang.Exception -> La4
            if (r4 == 0) goto L16
            r3 = 3
            goto L5c
        L3f:
            java.lang.String r4 = "shop.goods.get"
            boolean r4 = r2.equals(r4)     // Catch: java.lang.Exception -> La4
            if (r4 == 0) goto L16
            r3 = 4
            goto L5c
        L49:
            java.lang.String r4 = "server.machine.restart"
            boolean r4 = r2.equals(r4)     // Catch: java.lang.Exception -> La4
            if (r4 == 0) goto L16
            r3 = 0
            goto L5c
        L53:
            java.lang.String r4 = "server.upload.log"
            boolean r4 = r2.equals(r4)     // Catch: java.lang.Exception -> La4
            if (r4 == 0) goto L16
            r3 = 6
        L5c:
            switch(r3) {
                case 0: goto L9b;
                case 1: goto L9a;
                case 2: goto L99;
                case 3: goto L95;
                case 4: goto L94;
                case 5: goto L90;
                case 6: goto L60;
                default: goto L5f;
            }     // Catch: java.lang.Exception -> La4
        L5f:
            goto La3
        L60:
            java.lang.String r3 = r1.getString(r0)     // Catch: java.lang.Exception -> La4
            java.lang.String r0 = r1.getString(r0)     // Catch: java.lang.Exception -> La4
            java.lang.String r3 = r6.TAG     // Catch: java.lang.Exception -> La4
            java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> La4
            r4.<init>()     // Catch: java.lang.Exception -> La4
            java.lang.String r5 = "content:"
            r4.append(r5)     // Catch: java.lang.Exception -> La4
            r4.append(r0)     // Catch: java.lang.Exception -> La4
            java.lang.String r4 = r4.toString()     // Catch: java.lang.Exception -> La4
            android.util.Log.e(r3, r4)     // Catch: java.lang.Exception -> La4
            if (r0 != 0) goto L81
            return
        L81:
            org.json.JSONObject r3 = new org.json.JSONObject     // Catch: java.lang.Exception -> La4
            r3.<init>(r0)     // Catch: java.lang.Exception -> La4
            java.lang.String r4 = "token"
            java.lang.String r4 = r3.getString(r4)     // Catch: java.lang.Exception -> La4
            r6.uploadQinniuFile(r4)     // Catch: java.lang.Exception -> La4
            goto La3
        L90:
            r6.getGoodsData()     // Catch: java.lang.Exception -> La4
            goto La3
        L94:
            goto La3
        L95:
            r6.getGoodsData()     // Catch: java.lang.Exception -> La4
            goto La3
        L99:
            goto La3
        L9a:
            goto La3
        L9b:
            ZtlApi.ZtlManager r0 = ZtlApi.ZtlManager.GetInstance()     // Catch: java.lang.Exception -> La4
            r0.reboot(r5)     // Catch: java.lang.Exception -> La4
        La3:
            goto La8
        La4:
            r0 = move-exception
            r0.printStackTrace()
        La8:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.mqttUpdate(java.lang.String, java.lang.String):void");
    }

    private void uploadQinniuFile(String token) {
        if (TextUtils.isEmpty(token)) {
            return;
        }
        UploadManager uploadManager = new UploadManager();
        String data = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.ERROR + "android.log";
        String key = TimeUtil.getYear() + MqttTopic.TOPIC_LEVEL_SEPARATOR + TimeUtil.getMonth() + MqttTopic.TOPIC_LEVEL_SEPARATOR + TimeUtil.getDate() + "/log_android_" + TimeUtil.getTimeString() + "_" + ConfigUtil.api_machine_no + ".log";
        uploadManager.put(data, key, token, new UpCompletionHandler() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity.6
            @Override // com.qiniu.android.storage.UpCompletionHandler
            public void complete(String key2, ResponseInfo info, JSONObject res) {
                if (info.isOK()) {
                    Log.i("qiniu", "Upload Success");
                } else {
                    Log.i("qiniu", "Upload Fail");
                }
                Log.i("qiniu", key2 + ",\r\n " + info + ",\r\n " + res);
            }
        }, (UploadOptions) null);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent ev) {
        Intent intent = new Intent();
        intent.setClass(this, PickUpGoodsActivity.class);
        startActivity(intent);
        return super.dispatchTouchEvent(ev);
    }
}
