package en.openvem.standardv2.module.main.activity_pickup;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import com.facebook.common.util.UriUtil;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.dialog.LoginNewDialog;
import en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.OrderSqlUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import tv.danmaku.ijk.media.player.IjkMediaMeta;

/* loaded from: classes3.dex */
public class PickUpGoodsActivity extends AppCompatActivity implements View.OnClickListener {
    private Handler handler;
    private LoginNewDialog loginNewDialog;
    private LinearLayout pick_up_goods_content;
    private SimpleDraweeView pick_up_image;
    private TextView pick_up_seting_login;
    private SmallRechangeDoingStatus smallRechangeDoingStatus;
    private int time;
    private Timer timer;
    private LinearLayout tv_pickgoods_cancel;
    private TextView tv_pickgoods_show;
    private TextView tv_pickgoods_0;
    private TextView tv_pickgoods_1;
    private TextView tv_pickgoods_2;
    private TextView tv_pickgoods_3;
    private TextView tv_pickgoods_4;
    private TextView tv_pickgoods_5;
    private TextView tv_pickgoods_6;
    private TextView tv_pickgoods_7;
    private TextView tv_pickgoods_8;
    private TextView tv_pickgoods_9;
    private TextView tv_pickgoods_sure;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f12tv = {this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
    private int[] tvId = {R.id.pick_up_goods_0, R.id.pick_up_goods_1, R.id.pick_up_goods_2, R.id.pick_up_goods_3, R.id.pick_up_goods_4, R.id.pick_up_goods_5, R.id.pick_up_goods_6, R.id.pick_up_goods_7, R.id.pick_up_goods_8, R.id.pick_up_goods_9, R.id.pick_up_goods_sure};
    private String resultText = "";
    private String goods_code = "";
    private String TAG = getClass().getSimpleName();
    List<GoodsDataModel> list = null;
    private String pick_up_ui = "pick_up_ui";

    static /* synthetic */ int access$010(PickUpGoodsActivity x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pick_up_goods);
        initId();
        initOnclick();
        this.smallRechangeDoingStatus = new SmallRechangeDoingStatus(this);
        this.handler = new Handler(Looper.myLooper());
        startTimer();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        getPickupImage();
        Log.i(this.TAG, "onResume");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws Resources.NotFoundException {
        switch (v.getId()) {
            case R.id.pick_up_goods_0 /* 2131297141 */:
                addNumber(0);
                break;
            case R.id.pick_up_goods_1 /* 2131297142 */:
                addNumber(1);
                break;
            case R.id.pick_up_goods_2 /* 2131297143 */:
                addNumber(2);
                break;
            case R.id.pick_up_goods_3 /* 2131297144 */:
                addNumber(3);
                break;
            case R.id.pick_up_goods_4 /* 2131297145 */:
                addNumber(4);
                break;
            case R.id.pick_up_goods_5 /* 2131297146 */:
                addNumber(5);
                break;
            case R.id.pick_up_goods_6 /* 2131297147 */:
                addNumber(6);
                break;
            case R.id.pick_up_goods_7 /* 2131297148 */:
                addNumber(7);
                break;
            case R.id.pick_up_goods_8 /* 2131297149 */:
                addNumber(8);
                break;
            case R.id.pick_up_goods_9 /* 2131297150 */:
                addNumber(9);
                break;
            case R.id.pick_up_goods_cancel /* 2131297151 */:
                backSpoace();
                break;
            case R.id.pick_up_goods_sure /* 2131297154 */:
                String code = this.tv_pickgoods_show.getText().toString();
                Log.e("code", code);
                String o_code = getResources().getString(R.string.pick_up_input);
                if (code.equals("") || code.equals(o_code)) {
                    this.tv_pickgoods_show.setText(o_code);
                    this.resultText = "";
                    ToastUtil.showOldToast(this, o_code);
                    break;
                } else if (code.length() < 6) {
                    ToastUtil.showOldToast(this, "The exchange code cannot be less than 6 digits");
                    break;
                } else {
                    getPickupData(code);
                    break;
                }
                break;
        }
    }

    private void startTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.time = 30;
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                PickUpGoodsActivity.access$010(PickUpGoodsActivity.this);
                if (PickUpGoodsActivity.this.time < 0) {
                    PickUpGoodsActivity.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            PickUpGoodsActivity.this.finish();
                        }
                    });
                }
            }
        }, 1000L, 1000L);
    }

    public void addNumber(int num) {
        if (this.resultText.length() < 13) {
            String str = this.resultText + num;
            this.resultText = str;
            this.tv_pickgoods_show.setText(str);
            return;
        }
        ToastUtil.showOldToast(this, "The exchange code cannot be less than 6 digits");
    }

    public void backSpoace() {
        if (this.resultText.length() > 0) {
            String str = this.resultText;
            this.resultText = str.substring(0, str.length() - 1);
        }
        if (this.resultText.length() >= 1) {
            this.tv_pickgoods_show.setText(this.resultText);
        } else {
            this.tv_pickgoods_show.setText(getResources().getText(R.string.pick_up_input));
        }
    }

    public void initId() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f12tv;
            if (i < textViewArr.length) {
                textViewArr[i] = (TextView) findViewById(this.tvId[i]);
                i++;
            } else {
                this.tv_pickgoods_cancel = (LinearLayout) findViewById(R.id.pick_up_goods_cancel);
                this.tv_pickgoods_show = (TextView) findViewById(R.id.pick_up_goods_input);
                this.pick_up_goods_content = (LinearLayout) findViewById(R.id.pick_up_goods_content);
                this.pick_up_image = (SimpleDraweeView) findViewById(R.id.pick_up_image);
                TextView textView = (TextView) findViewById(R.id.pick_up_seting_login);
                this.pick_up_seting_login = textView;
                textView.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity.2
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View v) {
                        PickUpGoodsActivity.this.showLoginNewDialog();
                        return false;
                    }
                });
                return;
            }
        }
    }

    public void showLoginNewDialog() {
        LoginNewDialog loginNewDialog = this.loginNewDialog;
        if (loginNewDialog != null) {
            loginNewDialog.dismiss();
            this.loginNewDialog = null;
        }
        LoginNewDialog loginNewDialog2 = new LoginNewDialog(this);
        this.loginNewDialog = loginNewDialog2;
        loginNewDialog2.setCancelable(false);
        this.loginNewDialog.show();
    }

    public void initOnclick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f12tv;
            if (i < textViewArr.length) {
                textViewArr[i].setOnClickListener(this);
                i++;
            } else {
                this.tv_pickgoods_cancel.setOnClickListener(this);
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickUpGoods(String pickup_code, int order_id, String order_no) throws JSONException, IOException {
        this.smallRechangeDoingStatus.getData(this.list);
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, null);
        addContentView(this.smallRechangeDoingStatus);
        String ship = Language.getProperties_3("shipmenting_" + ConfigUtil.select_Language);
        this.smallRechangeDoingStatus.initData(R.mipmap.small_pay_shipment, ship);
        this.smallRechangeDoingStatus.startTimer();
        this.smallRechangeDoingStatus.pickUpOrder();
        PostUtil.postPickup(pickup_code);
    }

    public void addContentView(View view) {
        if (view == null) {
            return;
        }
        this.pick_up_goods_content.removeAllViews();
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        this.pick_up_goods_content.addView(view);
    }

    public void getPickupData(final String pickup_code) {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.PICKUP_CODE + pickup_code, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PickUpGoodsActivity.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        if (PickUpGoodsActivity.this.list == null) {
                            PickUpGoodsActivity.this.list = new ArrayList();
                        } else {
                            PickUpGoodsActivity.this.listClear(false);
                        }
                        int order_id = jsonObject.getJSONObject("data").getJSONObject(ConfigUtil.alipay_order_type).getInt("order_id");
                        JSONArray goods_list = jsonObject.getJSONObject("data").getJSONArray("goods_list");
                        for (int i = 0; i < goods_list.length(); i++) {
                            JSONObject temp = (JSONObject) goods_list.get(i);
                            String goodscode = temp.getString("code");
                            int goods_num = temp.getInt("goods_num");
                            int box_id = temp.getInt(GoodsData.BOX_ID);
                            PickUpGoodsActivity pickUpGoodsActivity = PickUpGoodsActivity.this;
                            pickUpGoodsActivity.selectGoods(goodscode, box_id, goods_num, pickUpGoodsActivity.list);
                        }
                        Log.e(PickUpGoodsActivity.this.TAG, "list:" + PickUpGoodsActivity.this.list.toString());
                        if (PickUpGoodsActivity.this.timer != null) {
                            PickUpGoodsActivity.this.timer.cancel();
                            PickUpGoodsActivity.this.timer = null;
                        }
                        PickUpGoodsActivity.this.pickUpGoods(pickup_code, order_id, "");
                        return;
                    }
                    ToastUtil.showOldToast(PickUpGoodsActivity.this, msg);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showOldToast(PickUpGoodsActivity.this, "网络超时");
            }
        });
    }

    public void getPickupImage() {
        try {
            DataSql dataSql = new DataSql(this);
            String url = dataSql.getConfigValue(this.pick_up_ui, "");
            dataSql.Close();
            if (!TextUtils.isEmpty(url)) {
                Uri uri = Uri.parse(url);
                this.pick_up_image.setImageURI(uri);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_BACKGROUND, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PickUpGoodsActivity.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        JSONArray data = jsonObject.getJSONArray("data");
                        for (int i = 0; i < data.length(); i++) {
                            JSONObject temp = (JSONObject) data.get(i);
                            String type = temp.getString(IjkMediaMeta.IJKM_KEY_TYPE);
                            String image_url = temp.getString(GoodsData.IMAGEURL);
                            if (type.equals("pickup")) {
                                Uri uri2 = Uri.parse(image_url);
                                PickUpGoodsActivity.this.pick_up_image.setImageURI(uri2);
                                DataSql dataSql2 = new DataSql(PickUpGoodsActivity.this);
                                dataSql2.saveConfigValue(PickUpGoodsActivity.this.pick_up_ui, image_url);
                                dataSql2.Close();
                            }
                        }
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void listClear(boolean status) {
        if (this.list != null) {
            for (int i = 0; i < this.list.size(); i++) {
                Bitmap delBitmap = this.list.get(i).getBitmap();
                if (delBitmap != null && !delBitmap.isRecycled()) {
                    delBitmap.recycle();
                    Log.e(this.TAG, "recycle()");
                }
            }
            this.list.clear();
            if (status) {
                this.list = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<GoodsDataModel> selectGoods(String code, int box_id, int goods_num, List<GoodsDataModel> list) {
        DataSql installDataSql = new DataSql(this);
        List<GoodsDataModel> list2 = installDataSql.getPickUpDat(code, box_id, goods_num, list);
        installDataSql.Close();
        return list2;
    }

    public void updateOrderDeliver(int order_id, final List<Map<String, Object>> data) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                jObj.put("code", (String) data.get(i).get("code"));
                jObj.put("deliver_status", ((Integer) data.get(i).get("deliver_status")).intValue());
                jObj.put("floor_status", ((Integer) data.get(i).get("floor_status")).intValue());
                jObj.put(UriUtil.LOCAL_CONTENT_SCHEME, (String) data.get(i).get(UriUtil.LOCAL_CONTENT_SCHEME));
                jsonArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        jSONObject.put("code_list", jsonArray);
        jSONObject.put("order_id", order_id);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        Log.e(this.TAG, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_ORDER_DELIVER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity.5
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PickUpGoodsActivity.this.TAG, jsonObject.toString());
                    if (json_code == 1) {
                        Log.e(PickUpGoodsActivity.this.TAG, "出货成功");
                        OrderSqlUtil.updateSql(PickUpGoodsActivity.this, ConfigUtil.order_tag, "update_status", 2);
                        OrderSqlUtil.updateSql(PickUpGoodsActivity.this, ConfigUtil.order_tag, "update_time", TimeUtil.getTimeString());
                        JSONArray data2 = jsonObject.getJSONArray("data");
                        GoodsDataUpdataCallBack.updateStock(data2);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }
}
