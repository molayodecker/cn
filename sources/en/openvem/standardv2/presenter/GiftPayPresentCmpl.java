package en.openvem.standardv2.presenter;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.core.app.NotificationCompat;
import com.facebook.common.util.UriUtil;
import com.tencent.wxpayface.IWxPayfaceCallback;
import com.tencent.wxpayface.WxPayFace;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.config.WxPayUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CommandCallBack;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.CallBack.VenCodeStatusCallBack;
import en.openvem.standardv2.module.interfase.CommandInterfase;
import en.openvem.standardv2.module.interfase.PayInterfase;
import en.openvem.standardv2.module.interfase.VenCodeStatusInterfase;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.GiftPayView;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.OrderSqlUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class GiftPayPresentCmpl implements CommandInterfase, PayInterfase, VenCodeStatusInterfase {
    private Context context;
    private GiftPayView giftPayView;
    private int order_id;
    private Timer payTimer;
    private int time;
    private Timer timer;
    private TimerTask timerTask;
    private String TAG = getClass().getSimpleName();
    private Bitmap bitmap = null;
    private boolean order_cancel = false;
    private String order_no = "";
    private int deliverstatus = 2;
    private boolean select_status = false;
    private String order_amount = "";
    private Handler handler = new Handler(Looper.myLooper());

    static /* synthetic */ int access$810(GiftPayPresentCmpl x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public GiftPayPresentCmpl(GiftPayView giftPayView, Context context) {
        this.giftPayView = giftPayView;
        this.context = context;
    }

    @Override // en.openvem.standardv2.module.interfase.VenCodeStatusInterfase
    public void code_status(int status, final String msg) {
        VenCodeStatusCallBack.setCallBack(null);
        if (status == 0) {
            this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.1
                @Override // java.lang.Runnable
                public void run() {
                    GiftPayPresentCmpl.this.giftPayView.getOrderAlipay();
                }
            });
        } else {
            this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.2
                @Override // java.lang.Runnable
                public void run() {
                    GiftPayPresentCmpl.this.giftPayView.showError(msg);
                }
            });
        }
    }

    public void getOrderAlipay(int pos, List<GoodsDataModel> data) {
        this.order_cancel = false;
        this.order_no = "";
        this.giftPayView.showLoading();
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        Log.e(this.TAG, "getOrderAlipay");
        try {
            JSONObject jObj = new JSONObject();
            jObj.put("code", data.get(pos).getCode());
            jObj.put("goods_num", 1);
            jsonArray.put(jObj);
            jSONObject.put("goods_list", jsonArray);
            jSONObject.put("is_cart", 0);
            if (!TextUtils.isEmpty(M810xSerialPortUtil.getInstance().isHgOrc)) {
                jSONObject.put("hgorc", M810xSerialPortUtil.getInstance().isHgOrc);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.e(this.TAG, jSONObject.toString());
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        GiftPayPresentCmpl.this.giftPayView.showError(msg);
                        return;
                    }
                    OrderNew.getInstance().qur_num = 0;
                    GiftPayPresentCmpl.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                    String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                    GiftPayPresentCmpl.this.order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                    GiftPayPresentCmpl.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                    String uri = pay_host + "?order_no=" + GiftPayPresentCmpl.this.order_no + "&pay_code=alipay_wechat&order_type=order";
                    ConfigUtil.order_satus = "alipay_wechat";
                    Log.e(GiftPayPresentCmpl.this.TAG, uri);
                    if (GiftPayPresentCmpl.this.bitmap != null && !GiftPayPresentCmpl.this.bitmap.isRecycled()) {
                        GiftPayPresentCmpl.this.bitmap.recycle();
                        GiftPayPresentCmpl.this.bitmap = null;
                        Log.e(GiftPayPresentCmpl.this.TAG, "recycle()");
                    }
                    GiftPayPresentCmpl.this.bitmap = BitUtil.generateBitmap(uri, 600, 600);
                    GiftPayPresentCmpl.this.order_cancel = true;
                    GiftPayPresentCmpl.this.setPayCallBack(true);
                    if (GiftPayPresentCmpl.this.bitmap != null && !GiftPayPresentCmpl.this.bitmap.isRecycled()) {
                        GiftPayPresentCmpl.this.giftPayView.showQrCode(GiftPayPresentCmpl.this.bitmap);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                GiftPayPresentCmpl.this.giftPayView.showError("network timeout");
            }
        });
    }

    public void setCommandCallBack() {
        CommandCallBack.setCallBack(this);
        VenCodeStatusCallBack.setCallBack(this);
    }

    public void setCommandCallBackNull() {
        CommandCallBack.setCallBack(null);
        setPayCallBack(false);
        this.order_no = "";
    }

    public void startBackTimer() {
        this.time = 180;
        this.giftPayView.setGiftTimeText(180);
        Timer timer = this.payTimer;
        if (timer != null) {
            timer.cancel();
            this.payTimer.purge();
            this.payTimer = null;
        }
        Timer timer2 = new Timer();
        this.payTimer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (GiftPayPresentCmpl.this.order_cancel) {
                    GiftPayPresentCmpl.this.getPayResult();
                }
                GiftPayPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Log.i(GiftPayPresentCmpl.this.TAG, "startBackTimer");
                        if (GiftPayPresentCmpl.this.time < 0) {
                            GiftPayPresentCmpl.this.giftPayView.dissmissDialog();
                            GiftPayPresentCmpl.this.stopTimer();
                        }
                        GiftPayPresentCmpl.this.giftPayView.setGiftTimeText(GiftPayPresentCmpl.this.time);
                        GiftPayPresentCmpl.access$810(GiftPayPresentCmpl.this);
                    }
                });
            }
        }, 1000L, 1000L);
    }

    public void recycle() {
        this.order_id = 0;
        Bitmap bitmap = this.bitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.bitmap.recycle();
            this.bitmap = null;
            Log.e(this.TAG, "recycle()");
        }
        stopTimer();
    }

    public void cancelOrder() throws JSONException {
        if (this.order_cancel) {
            JSONObject boot = new JSONObject();
            Log.e(this.TAG, "cancelOrder");
            try {
                boot.put("order_id", this.order_id);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e(this.TAG, boot.toString());
            RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
            OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CANCEL_ORDER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.5
                @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                public void onResponse(JSONObject jsonObject) throws JSONException {
                    Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                    try {
                        int code = jsonObject.getInt("code");
                        if (code == 1) {
                            GiftPayPresentCmpl.this.order_cancel = false;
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

    /* JADX INFO: Access modifiers changed from: private */
    public void getPayResult() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.ORDER_PAY_STATUS + this.order_id, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (code == 1) {
                        int pay_status = jsonObject.getJSONObject("data").getInt("pay_status");
                        jsonObject.getJSONObject("data").getInt("order_id");
                        String order_no = jsonObject.getJSONObject("data").getString("order_no");
                        if (pay_status == 1) {
                            GiftPayPresentCmpl.this.order_cancel = false;
                            GiftPayPresentCmpl.this.stopTimer();
                            GiftPayPresentCmpl.this.giftPayView.paySuccess(order_no);
                        }
                    }
                    Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(GiftPayPresentCmpl.this.TAG, "监听支付结果网络超时");
            }
        });
    }

    public void deliverStatusShipment(final int pos, final List<GoodsDataModel> data) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.7
            @Override // java.lang.Runnable
            public void run() {
                GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_success, "pay success");
            }
        });
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.8
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                GiftPayPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.8.1
                    @Override // java.lang.Runnable
                    public void run() {
                        GiftPayPresentCmpl.this.giftPayView.showMsg("shipmenting");
                        GiftPayPresentCmpl.this.startTimeOut(pos, data);
                        String code = ((GoodsDataModel) data.get(pos)).getCode();
                        ((GoodsDataModel) data.get(pos)).getFloor_type();
                        if (SystemData.delivery_way == 1) {
                            GiftPayPresentCmpl.this.select_status = true;
                            CommandSendUtil.selectDeliver(code);
                        } else {
                            GiftPayPresentCmpl.this.select_status = false;
                            CommandSendUtil.sendDeliver(GiftPayPresentCmpl.this.context, 2, code);
                        }
                    }
                });
            }
        }, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTimeOut(final int pos, final List<GoodsDataModel> order_data) {
        this.time = 120;
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.9
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws JSONException {
                GiftPayPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.9.1
                    @Override // java.lang.Runnable
                    public void run() {
                        int timeout = GiftPayPresentCmpl.this.time + 1;
                        GiftPayPresentCmpl.this.giftPayView.showMsg("It is being shipped.The remaining time is " + timeout + " s");
                    }
                });
                if (GiftPayPresentCmpl.this.time == 0) {
                    if (pos < order_data.size()) {
                        String code = ((GoodsDataModel) order_data.get(pos)).getCode();
                        int status_code = DataUtil.getCodeStatus(GiftPayPresentCmpl.this.context, code);
                        GiftPayPresentCmpl.this.updateOrderDeliver(status_code, pos, (List<GoodsDataModel>) order_data);
                    }
                    GiftPayPresentCmpl.this.startDeliverTimer();
                }
                GiftPayPresentCmpl.access$810(GiftPayPresentCmpl.this);
            }
        }, 1000L, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startDeliverTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.10
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                GiftPayPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        GiftPayPresentCmpl.this.giftPayView.dissmissDialog();
                    }
                });
            }
        }, 2000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateOrderDeliver(int floor_status, final int pos, final List<GoodsDataModel> data) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        try {
            JSONObject jObj = new JSONObject();
            jObj.put("code", data.get(pos).getCode());
            jObj.put("deliver_status", this.deliverstatus);
            jObj.put("floor_status", floor_status);
            jObj.put(UriUtil.LOCAL_CONTENT_SCHEME, "出货超时");
            jsonArray.put(jObj);
            jSONObject.put("code_list", jsonArray);
            jSONObject.put("order_id", this.order_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        Log.e(this.TAG, "updateOrderDeliver:" + jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_ORDER_DELIVER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.11
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (json_code == 1) {
                        OrderSqlUtil.updateSql(GiftPayPresentCmpl.this.context, ConfigUtil.order_tag, "update_status", 2);
                        OrderSqlUtil.updateSql(GiftPayPresentCmpl.this.context, ConfigUtil.order_tag, "update_time", TimeUtil.getTimeString());
                        JSONArray data2 = jsonObject.getJSONArray("data");
                        GoodsDataUpdataCallBack.updateStock(data2);
                    }
                    Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopTimer() {
        TimerTask timerTask = this.timerTask;
        if (timerTask != null) {
            timerTask.cancel();
            this.timerTask = null;
        }
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer.purge();
            this.timer = null;
        }
        Timer timer2 = this.payTimer;
        if (timer2 != null) {
            timer2.cancel();
            this.payTimer = null;
        }
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void aisle_State(final int status, final String code) {
        Log.e(this.TAG, "aisle_State:" + status + "code:" + code);
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.12
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                int i = status;
                if (i == 1) {
                    GiftPayPresentCmpl.this.stopTimer();
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing, "正在出货");
                    GiftPayPresentCmpl.this.select_status = false;
                    CommandSendUtil.sendDeliver(GiftPayPresentCmpl.this.context, 2, code);
                    return;
                }
                if (i == 2) {
                    GiftPayPresentCmpl.this.stopTimer();
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing, "正在出货");
                    GiftPayPresentCmpl.this.select_status = false;
                    CommandSendUtil.sendDeliver(GiftPayPresentCmpl.this.context, 2, code);
                    return;
                }
                if (i == 5) {
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_failed, "取货口有物品");
                    GiftPayPresentCmpl.this.updateOrderDeliver(5, code, "取货口有物品");
                    DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code, 5);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 5);
                    GiftPayPresentCmpl.this.startDeliverTimer();
                    return;
                }
                if (i == 6) {
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_failed, "取货口没关");
                    GiftPayPresentCmpl.this.updateOrderDeliver(6, code, "取货口没关");
                    DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code, 6);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 6);
                    GiftPayPresentCmpl.this.startDeliverTimer();
                    return;
                }
                if (i == 3) {
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_failed, "货道不存在");
                    GiftPayPresentCmpl.this.updateOrderDeliver(0, code, "货道不存在");
                    DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code, 0);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 0);
                    GiftPayPresentCmpl.this.startDeliverTimer();
                    return;
                }
                if (i == 7) {
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_failed, "升降机故障");
                    GiftPayPresentCmpl.this.updateOrderDeliver(7, code, "升降机故障");
                    DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code, 7);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 7);
                    GiftPayPresentCmpl.this.startDeliverTimer();
                    return;
                }
                if (i == 8) {
                    GiftPayPresentCmpl.this.updateOrderDeliver(8, code, "升降机自检错误");
                    DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code, 8);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 8);
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_failed, "升降机自检错误");
                    GiftPayPresentCmpl.this.startDeliverTimer();
                    return;
                }
                GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_failed, "货道暂停使用");
                GiftPayPresentCmpl.this.updateOrderDeliver(2, code, "货道暂停使用");
                DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code, 2);
                GoodsDataUpdataCallBack.doCallBackMethod(code, 2);
                GiftPayPresentCmpl.this.startDeliverTimer();
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void delvier(final int status, final int code, final String error) {
        if (this.select_status) {
            if (status == 51) {
                aisle_State(5, code + "");
                return;
            }
            if (status == 1) {
                aisle_State(1, code + "");
                return;
            }
            aisle_State(4, code + "");
            return;
        }
        stopTimer();
        Log.e(this.TAG, "delvier:" + status + "code:" + code);
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.13
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                if (status == 1) {
                    OrderSqlEnUtil.getInstance().updateDeliverSuccess(GiftPayPresentCmpl.this.context, GiftPayPresentCmpl.this.order_no, ConfigUtil.WX_FACE_YONG, 1);
                    GiftPayPresentCmpl.this.deliverstatus = 1;
                    GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_success, "出货成功");
                    String code_3len = DataUtil.intTo3String(code);
                    String content = TextUtils.isEmpty(error) ? "出货成功" : error;
                    GiftPayPresentCmpl.this.updateOrderDeliver(1, code_3len, content);
                    DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code_3len, 1);
                    GoodsDataUpdataCallBack.doCallBackMethod(code_3len, 1);
                    GiftPayPresentCmpl.this.startDeliverTimer();
                    return;
                }
                GiftPayPresentCmpl.this.deliverstatus = 2;
                GiftPayPresentCmpl.this.giftPayView.showDeliverMsg(R.mipmap.deliver_doing_failed, "出货失败");
                String code_3len2 = DataUtil.intTo3String(code);
                String content2 = TextUtils.isEmpty(error) ? "出货失败" : error;
                GiftPayPresentCmpl.this.updateOrderDeliver(2, code_3len2, content2);
                DataUtil.updateCode(GiftPayPresentCmpl.this.context, 1, code_3len2, 2);
                GoodsDataUpdataCallBack.doCallBackMethod(code_3len2, 2);
                GiftPayPresentCmpl.this.startDeliverTimer();
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void postCard(String card_no) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateOrderDeliver(int floor_status, String code, String msg) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        try {
            JSONObject jObj = new JSONObject();
            jObj.put("code", code);
            jObj.put("deliver_status", this.deliverstatus);
            jObj.put("floor_status", floor_status);
            jObj.put(UriUtil.LOCAL_CONTENT_SCHEME, msg);
            jsonArray.put(jObj);
            jSONObject.put("code_list", jsonArray);
            jSONObject.put("order_id", this.order_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_ORDER_DELIVER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.14
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (json_code == 1) {
                        OrderSqlUtil.updateSql(GiftPayPresentCmpl.this.context, ConfigUtil.order_tag, "update_status", 2);
                        OrderSqlUtil.updateSql(GiftPayPresentCmpl.this.context, ConfigUtil.order_tag, "update_time", TimeUtil.getTimeString());
                        JSONArray data = jsonObject.getJSONArray("data");
                        GoodsDataUpdataCallBack.updateStock(data);
                    }
                    Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void success() {
        this.order_cancel = false;
        stopTimer();
        this.giftPayView.paySuccess(this.order_no);
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void doPay(String car_no) throws JSONException {
        if (this.order_cancel) {
            doPayPost(car_no);
        } else {
            ToastUtil.showToast(this.context, "创建订单成功之后才能刷卡支付");
        }
    }

    private void doPayPost(String card_no) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.order_no);
            boot.put("pay_code", "balance");
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", card_no);
            boot.put("voucher_code", "");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.15
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(GiftPayPresentCmpl.this.context, msg);
                    } else {
                        ConfigUtil.order_satus = "balance";
                        PayCallBack.success();
                        Log.d(GiftPayPresentCmpl.this.TAG, msg);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(GiftPayPresentCmpl.this.context, "请在网络状态良好下刷卡支付");
            }
        });
    }

    public void setPayCallBack(boolean status) {
        if (status) {
            PayCallBack.setCallBack(this);
        } else {
            PayCallBack.setCallBack(null);
        }
    }

    private void initWxpayface(final String order_amount) {
        WxPayFace.getInstance().getWxpayfaceRawdata(new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.16
            @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
            public void response(Map info) throws RemoteException {
                if (GiftPayPresentCmpl.this.isSuccessInfo(info)) {
                    Log.d(GiftPayPresentCmpl.this.TAG, "response | getWxpayfaceRawdata");
                    String rawdata = info.get("rawdata").toString();
                    Log.e(GiftPayPresentCmpl.this.TAG, "rawdata:" + rawdata);
                    try {
                        GiftPayPresentCmpl.this.getAuthInfo(order_amount, rawdata);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    public void wxpayfaceClick() {
        if (TextUtils.isEmpty(this.order_no)) {
            ToastUtil.showToast(this.context, "订单创建失败");
        } else {
            initWxpayface(this.order_amount);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getAuthInfo(final String order_amount, String rawdata) throws JSONException {
        JSONObject boot = new JSONObject();
        Log.e(this.TAG, "getAuthInfo");
        try {
            boot.put("rawdata", rawdata);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.e(this.TAG, boot.toString());
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + UrlConfig.WX_PAY_FACE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.17
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    JSONObject data = jsonObject.getJSONObject("data");
                    final String authinfo = data.getString(WxPayUtil.PARAMS_AUTHINFO);
                    final String appid = data.getString(WxPayUtil.PARAMS_APPID);
                    final String mch_id = data.getString("mch_id");
                    String sub_appid = data.getString(WxPayUtil.PARAMS_SUB_APPID);
                    final String store_id = data.getString(WxPayUtil.PARAMS_STORE_ID);
                    final String sub_mch_id = data.getString("sub_mch_id");
                    HashMap params = new HashMap();
                    params.put(WxPayUtil.PARAMS_FACE_AUTHTYPE, "FACEPAY");
                    params.put(WxPayUtil.PARAMS_APPID, appid);
                    params.put("mch_id", mch_id);
                    params.put(WxPayUtil.PARAMS_SUB_APPID, sub_appid);
                    params.put("sub_mch_id", sub_mch_id);
                    params.put(WxPayUtil.PARAMS_STORE_ID, ConfigUtil.api_machine_no);
                    params.put("out_trade_no", GiftPayPresentCmpl.this.order_no);
                    int total_fee = (int) (Double.parseDouble(order_amount) * 100.0d);
                    params.put(WxPayUtil.PARAMS_TOTAL_FEE, total_fee + "");
                    params.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                    params.put("ask_face_permit", ConfigUtil.WX_FACE_YONG_UNKNOW);
                    Log.d(GiftPayPresentCmpl.this.TAG, "response=params " + params.toString());
                    WxPayFace.getInstance().getWxpayfaceCode(params, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.17.1
                        @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                        public void response(Map info) throws JSONException, RemoteException {
                            Log.d(GiftPayPresentCmpl.this.TAG, "response | getWxpayfaceCode " + info.toString());
                            if (GiftPayPresentCmpl.this.isSuccessInfo(info)) {
                                String face_code = (String) info.get("face_code");
                                String openid = (String) info.get("openid");
                                GiftPayPresentCmpl.this.doWxPay(store_id, authinfo, appid, mch_id, sub_mch_id, face_code, openid);
                            }
                        }
                    });
                    Log.e(GiftPayPresentCmpl.this.TAG, "getAuthInfo:" + jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSuccessInfo(Map info) {
        if (info == null) {
            new RuntimeException("调用返回为空").printStackTrace();
            return false;
        }
        String code = (String) info.get("return_code");
        String msg = (String) info.get("return_msg");
        Log.d(this.TAG, "response | getWxpayfaceRawdata " + code + " | " + msg);
        if (code == null || !code.equals("SUCCESS")) {
            new RuntimeException("调用返回非成功信息: " + msg).printStackTrace();
            return false;
        }
        Log.d(this.TAG, "调用返回成功");
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doWxPay(final String store_id, final String authinfo, final String appid, final String mch_id, final String sub_mch_id, String face_code, String openid) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.order_no);
            boot.put("pay_code", ConfigUtil.pay_code_wx_pay);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            try {
                boot.put("face_code", face_code);
                try {
                    boot.put("openid", openid);
                } catch (JSONException e) {
                    e = e;
                    e.printStackTrace();
                    RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
                    Log.e(this.TAG, "doWxPay:" + boot.toString());
                    OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18
                        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                        public void onResponse(JSONObject jsonObject) throws JSONException {
                            try {
                                int code = jsonObject.getInt("code");
                                String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                                Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                                if (code == 1) {
                                    WxPayUtil.reportOrder(mch_id, sub_mch_id, GiftPayPresentCmpl.this.order_no);
                                    ConfigUtil.order_satus = ConfigUtil.pay_code_wx_pay;
                                    HashMap wxFaceResult = new HashMap();
                                    wxFaceResult.put(WxPayUtil.PARAMS_APPID, appid);
                                    wxFaceResult.put("mch_id", mch_id);
                                    wxFaceResult.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                                    wxFaceResult.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                                    wxFaceResult.put("payresult", "SUCCESS");
                                    PayCallBack.success();
                                    WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18.1
                                        @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                                        public void response(Map info) throws RemoteException {
                                            Log.d(GiftPayPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                                        }
                                    });
                                    Log.d(GiftPayPresentCmpl.this.TAG, msg);
                                } else {
                                    HashMap wxFaceResult2 = new HashMap();
                                    wxFaceResult2.put(WxPayUtil.PARAMS_APPID, appid);
                                    wxFaceResult2.put("mch_id", mch_id);
                                    wxFaceResult2.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                                    wxFaceResult2.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                                    wxFaceResult2.put("payresult", "ERROR");
                                    WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult2, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18.2
                                        @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                                        public void response(Map info) throws RemoteException {
                                            Log.d(GiftPayPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                                        }
                                    });
                                    ToastUtil.showOldToast(GiftPayPresentCmpl.this.context, msg);
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                        public void onError() {
                            ToastUtil.showOldToast(GiftPayPresentCmpl.this.context, "请在网络状态良好下支付");
                        }
                    });
                }
            } catch (JSONException e2) {
                e = e2;
                e.printStackTrace();
                RequestBody body2 = RequestBody.create(ConfigUtil.JSON, boot.toString());
                Log.e(this.TAG, "doWxPay:" + boot.toString());
                OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body2, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18
                    @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                    public void onResponse(JSONObject jsonObject) throws JSONException {
                        try {
                            int code = jsonObject.getInt("code");
                            String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                            Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                            if (code == 1) {
                                WxPayUtil.reportOrder(mch_id, sub_mch_id, GiftPayPresentCmpl.this.order_no);
                                ConfigUtil.order_satus = ConfigUtil.pay_code_wx_pay;
                                HashMap wxFaceResult = new HashMap();
                                wxFaceResult.put(WxPayUtil.PARAMS_APPID, appid);
                                wxFaceResult.put("mch_id", mch_id);
                                wxFaceResult.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                                wxFaceResult.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                                wxFaceResult.put("payresult", "SUCCESS");
                                PayCallBack.success();
                                WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18.1
                                    @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                                    public void response(Map info) throws RemoteException {
                                        Log.d(GiftPayPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                                    }
                                });
                                Log.d(GiftPayPresentCmpl.this.TAG, msg);
                            } else {
                                HashMap wxFaceResult2 = new HashMap();
                                wxFaceResult2.put(WxPayUtil.PARAMS_APPID, appid);
                                wxFaceResult2.put("mch_id", mch_id);
                                wxFaceResult2.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                                wxFaceResult2.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                                wxFaceResult2.put("payresult", "ERROR");
                                WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult2, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18.2
                                    @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                                    public void response(Map info) throws RemoteException {
                                        Log.d(GiftPayPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                                    }
                                });
                                ToastUtil.showOldToast(GiftPayPresentCmpl.this.context, msg);
                            }
                        } catch (Exception e22) {
                            e22.printStackTrace();
                        }
                    }

                    @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                    public void onError() {
                        ToastUtil.showOldToast(GiftPayPresentCmpl.this.context, "请在网络状态良好下支付");
                    }
                });
            }
        } catch (JSONException e3) {
            e = e3;
        }
        RequestBody body22 = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, "doWxPay:" + boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body22, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(GiftPayPresentCmpl.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        WxPayUtil.reportOrder(mch_id, sub_mch_id, GiftPayPresentCmpl.this.order_no);
                        ConfigUtil.order_satus = ConfigUtil.pay_code_wx_pay;
                        HashMap wxFaceResult = new HashMap();
                        wxFaceResult.put(WxPayUtil.PARAMS_APPID, appid);
                        wxFaceResult.put("mch_id", mch_id);
                        wxFaceResult.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                        wxFaceResult.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                        wxFaceResult.put("payresult", "SUCCESS");
                        PayCallBack.success();
                        WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18.1
                            @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                            public void response(Map info) throws RemoteException {
                                Log.d(GiftPayPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                            }
                        });
                        Log.d(GiftPayPresentCmpl.this.TAG, msg);
                    } else {
                        HashMap wxFaceResult2 = new HashMap();
                        wxFaceResult2.put(WxPayUtil.PARAMS_APPID, appid);
                        wxFaceResult2.put("mch_id", mch_id);
                        wxFaceResult2.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                        wxFaceResult2.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                        wxFaceResult2.put("payresult", "ERROR");
                        WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult2, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.GiftPayPresentCmpl.18.2
                            @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                            public void response(Map info) throws RemoteException {
                                Log.d(GiftPayPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                            }
                        });
                        ToastUtil.showOldToast(GiftPayPresentCmpl.this.context, msg);
                    }
                } catch (Exception e22) {
                    e22.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showOldToast(GiftPayPresentCmpl.this.context, "请在网络状态良好下支付");
            }
        });
    }
}
