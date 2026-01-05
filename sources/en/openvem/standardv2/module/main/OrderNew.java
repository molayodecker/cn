package en.openvem.standardv2.module.main;

import android.util.Log;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.config.WxPayUtil;
import en.openvem.standardv2.config.XMCommandUtil;
import en.openvem.standardv2.module.CallBack.OrderPayCallBack;
import en.openvem.standardv2.module.CallBack.PosPayCallBack;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class OrderNew {
    static OrderNew instance;
    private int time;
    private Timer timer = null;
    private TimerTask timerTask = null;
    private String TAG = "OrderNew";
    public int qur_num = 0;

    static /* synthetic */ int access$110(OrderNew x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public static OrderNew getInstance() {
        if (instance == null) {
            instance = new OrderNew();
        }
        return instance;
    }

    public void startOrderTimer(final int order_id, final String url) {
        stopOrderTimer();
        this.timer = new Timer();
        this.time = 180;
        TimerTask timerTask = new TimerTask() { // from class: en.openvem.standardv2.module.main.OrderNew.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                Log.i(OrderNew.this.TAG, OrderNew.this.time + "s");
                if (OrderNew.this.time <= 0) {
                    OrderNew.this.stopOrderTimer();
                    return;
                }
                OrderNew.this.qur_num++;
                String query_url = UrlConfig.URL + url + order_id + "&query_num=" + OrderNew.this.qur_num;
                Log.d(OrderNew.this.TAG, "query_url:" + query_url);
                OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(query_url, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.OrderNew.1.1
                    @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                    public void onResponse(JSONObject jsonObject) throws JSONException {
                        try {
                            int code = jsonObject.getInt("code");
                            jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                            if (code == 1) {
                                int pay_status = jsonObject.getJSONObject("data").getInt("pay_status");
                                int order_id2 = jsonObject.getJSONObject("data").getInt("order_id");
                                String order_no = jsonObject.getJSONObject("data").getString("order_no");
                                String pay_name = jsonObject.getJSONObject("data").getString("pay_name");
                                if (pay_name.equals("微信")) {
                                    String mch_id = jsonObject.getJSONObject("data").getString("mch_id");
                                    String sub_mch_id = jsonObject.getJSONObject("data").getString("sub_mch_id");
                                    String out_trade_no = jsonObject.getJSONObject("data").getString("out_trade_no");
                                    WxPayUtil.reportOrder(mch_id, sub_mch_id, out_trade_no);
                                }
                                if (pay_status == 1) {
                                    OrderPayCallBack.orderPaySuccess(order_id2, order_no);
                                    OrderNew.this.stopOrderTimer();
                                    OrderNew.this.time = 0;
                                } else if (pay_status == 2) {
                                    PosPayCallBack.onPosPayFailed();
                                } else if (ConfigUtil.order_satus == ConfigUtil.pay_Fiserv) {
                                    String transaction_status = jsonObject.getJSONObject("data").getString("transaction_status");
                                    if (transaction_status.equals(XMCommandUtil.delive_success_new)) {
                                        if (WaimaoV3Activity.instance != null) {
                                            WaimaoV3Activity.instance.waimaoSettlement.smallAccountPresentCmpl.startOrderTime(R2.attr.buffered_color);
                                            WaimaoV3Activity.instance.waimaoSettlement.fiservDilaog.setShowTip_Processing_In_progress();
                                        } else if (SmokeWaimaoV3Activity.instance != null) {
                                            SmokeWaimaoV3Activity.instance.waimaoSettlement.smallAccountPresentCmpl.startOrderTime(R2.attr.buffered_color);
                                            SmokeWaimaoV3Activity.instance.waimaoSettlement.fiservDilaog.setShowTip_Processing_In_progress();
                                        }
                                        OrderNew.this.startOrderTimer(order_id2, url, R2.attr.boxCornerRadiusTopEnd);
                                    }
                                }
                            }
                            Log.e(OrderNew.this.TAG, jsonObject.toString());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                    public void onError() {
                        Log.e(OrderNew.this.TAG, "监听支付结果网络超时");
                    }
                });
                OrderNew.access$110(OrderNew.this);
            }
        };
        this.timerTask = timerTask;
        this.timer.schedule(timerTask, 1000L, 1000L);
    }

    public void onPosPayFailed() {
        TimerTask timerTask = this.timerTask;
        if (timerTask != null) {
            timerTask.cancel();
            this.timerTask = null;
        }
        if (ConfigUtil.order_satus == ConfigUtil.pay_Fiserv) {
            if (WaimaoV3Activity.instance != null) {
                WaimaoV3Activity.instance.waimaoSettlement.smallAccountPresentCmpl.startOrderTime(5);
                WaimaoV3Activity.instance.waimaoSettlement.fiservDilaog.posPayFailed();
                return;
            } else {
                if (SmokeWaimaoV3Activity.instance != null) {
                    SmokeWaimaoV3Activity.instance.waimaoSettlement.smallAccountPresentCmpl.startOrderTime(5);
                    SmokeWaimaoV3Activity.instance.waimaoSettlement.fiservDilaog.posPayFailed();
                    return;
                }
                return;
            }
        }
        PosPayCallBack.onPosPayFailed();
    }

    public void startOrderTimer(final int order_id, final String url, int time_) {
        stopOrderTimer();
        this.timer = new Timer();
        this.time = time_;
        TimerTask timerTask = new TimerTask() { // from class: en.openvem.standardv2.module.main.OrderNew.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                Log.i(OrderNew.this.TAG, OrderNew.this.time + "s");
                if (OrderNew.this.time <= 0) {
                    OrderNew.this.stopOrderTimer();
                    OrderNew.this.onPosPayFailed();
                    return;
                }
                OrderNew.this.qur_num++;
                String query_url = UrlConfig.URL + url + order_id + "&query_num=" + OrderNew.this.qur_num;
                Log.d(OrderNew.this.TAG, "query_url:" + query_url);
                OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(query_url, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.OrderNew.2.1
                    @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                    public void onResponse(JSONObject jsonObject) throws JSONException {
                        try {
                            int code = jsonObject.getInt("code");
                            jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                            if (code == 1) {
                                int pay_status = jsonObject.getJSONObject("data").getInt("pay_status");
                                int order_id2 = jsonObject.getJSONObject("data").getInt("order_id");
                                String order_no = jsonObject.getJSONObject("data").getString("order_no");
                                String pay_name = jsonObject.getJSONObject("data").getString("pay_name");
                                if (pay_name.equals("微信")) {
                                    String mch_id = jsonObject.getJSONObject("data").getString("mch_id");
                                    String sub_mch_id = jsonObject.getJSONObject("data").getString("sub_mch_id");
                                    String out_trade_no = jsonObject.getJSONObject("data").getString("out_trade_no");
                                    WxPayUtil.reportOrder(mch_id, sub_mch_id, out_trade_no);
                                }
                                if (pay_status == 1) {
                                    OrderPayCallBack.orderPaySuccess(order_id2, order_no);
                                    OrderNew.this.stopOrderTimer();
                                    OrderNew.this.time = 0;
                                } else if (pay_status == 2) {
                                    OrderNew.this.onPosPayFailed();
                                } else if (ConfigUtil.order_satus == ConfigUtil.pay_Fiserv) {
                                    String transaction_status = jsonObject.getJSONObject("data").getString("transaction_status");
                                    if (transaction_status.equals("11")) {
                                        OrderNew.this.onPosPayFailed();
                                    }
                                }
                            }
                            Log.e(OrderNew.this.TAG, jsonObject.toString());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                    public void onError() {
                        Log.e(OrderNew.this.TAG, "监听支付结果网络超时");
                    }
                });
                OrderNew.access$110(OrderNew.this);
            }
        };
        this.timerTask = timerTask;
        this.timer.schedule(timerTask, 1000L, 1000L);
    }

    public void stopOrderTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer.purge();
            this.timer = null;
        }
        TimerTask timerTask = this.timerTask;
        if (timerTask != null) {
            timerTask.cancel();
            this.timerTask = null;
        }
        this.time = 0;
    }
}
