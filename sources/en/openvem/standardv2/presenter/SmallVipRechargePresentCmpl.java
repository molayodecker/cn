package en.openvem.standardv2.presenter;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.SmallVipRechargeView;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.DataUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmallVipRechargePresentCmpl {
    private Map<String, Object> map;
    private SmallVipRechargeView smallVipRechargeView;
    private List<Map<String, Object>> data = new ArrayList();
    private String TAG = "SmallVipRechargePresentCmpl";
    private Bitmap bitmap = null;
    private int currentPosition = 0;

    public SmallVipRechargePresentCmpl(SmallVipRechargeView view, Context context) {
        this.smallVipRechargeView = view;
    }

    public void init() {
        if (this.data == null) {
            this.data = new ArrayList();
        }
        this.smallVipRechargeView.initView(this.data);
    }

    public void getRecharge() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_RECHARGE, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallVipRechargePresentCmpl.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (code == 1) {
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (SmallVipRechargePresentCmpl.this.data != null) {
                            SmallVipRechargePresentCmpl.this.data.clear();
                        }
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject temp = (JSONObject) jsonArray.get(i);
                            SmallVipRechargePresentCmpl.this.map = new HashMap();
                            SmallVipRechargePresentCmpl.this.map.put("id", Integer.valueOf(temp.getInt("id")));
                            SmallVipRechargePresentCmpl.this.map.put("amount", temp.getString("amount"));
                            SmallVipRechargePresentCmpl.this.map.put("give_amount", temp.getString("give_amount"));
                            SmallVipRechargePresentCmpl.this.data.add(SmallVipRechargePresentCmpl.this.map);
                        }
                        SmallVipRechargePresentCmpl.this.smallVipRechargeView.notifyData();
                    }
                    Log.e(SmallVipRechargePresentCmpl.this.TAG, jsonObject.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void createRecharge(String account) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("recharge_id", this.data.get(this.currentPosition).get("id"));
            boot.put("account", account);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.d(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CREATE_RECHARGE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallVipRechargePresentCmpl.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallVipRechargePresentCmpl.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        SmallVipRechargePresentCmpl.this.smallVipRechargeView.showToast(msg);
                    } else {
                        SmallVipRechargePresentCmpl.this.recycle();
                        int order_id = jsonObject.getJSONObject("data").getInt("order_id");
                        String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                        String order_no = jsonObject.getJSONObject("data").getString("order_no");
                        String balance = jsonObject.getJSONObject("data").getString("balance");
                        String phone = jsonObject.getJSONObject("data").getString("mobile");
                        String card_on = jsonObject.getJSONObject("data").getString("card_no");
                        String uri = DataUtil.getOrder(pay_host, order_no, ConfigUtil.alipay_rechange_type);
                        Log.e(SmallVipRechargePresentCmpl.this.TAG, uri);
                        SmallVipRechargePresentCmpl.this.bitmap = BitUtil.generateBitmap(uri, 600, 600);
                        String amount = (String) ((Map) SmallVipRechargePresentCmpl.this.data.get(SmallVipRechargePresentCmpl.this.currentPosition)).get("amount");
                        SmallVipRechargePresentCmpl.this.smallVipRechargeView.gtToSmallAccountVip(SmallVipRechargePresentCmpl.this.bitmap, phone, balance, amount, order_id, card_on);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                SmallVipRechargePresentCmpl.this.smallVipRechargeView.showToast("Network timeout, failed to create recharge order");
            }
        });
    }

    public void onItemClick(int position, AdapterView<?> parent, View view) {
        int lastPosition = this.currentPosition;
        this.currentPosition = position;
        this.smallVipRechargeView.onItemClick(position, parent, view, lastPosition);
    }

    public void recycle() {
        Bitmap bitmap = this.bitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.bitmap.recycle();
            this.bitmap = null;
            Log.e(this.TAG, "recycle()");
        }
    }
}
