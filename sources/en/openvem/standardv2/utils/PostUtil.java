package en.openvem.standardv2.utils;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.facebook.common.util.UriUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.okhttp.YedPayOkHttpManager;
import okhttp3.RequestBody;
import org.apache.http.cookie.ClientCookie;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PostUtil {
    private static String TAG = "PostUtil";

    public static void changeFloor(int template_id) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put(SystemData.template_Id, template_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CHANGE_FLOOR, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(PostUtil.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PostUtil.TAG, "changeFloor ->网络错误");
            }
        });
    }

    public static void setPayBean(Context context, String type, int cash, GetOrderModel getOrderModel) {
        if (context instanceof WaimaoMainActivity) {
            ((WaimaoMainActivity) context).waimaoSettlement.payBean.setOrder_no(getOrderModel.getOrder_no());
            ((WaimaoMainActivity) context).waimaoSettlement.payBean.setPay_code(type);
            ((WaimaoMainActivity) context).waimaoSettlement.payBean.setCard_no("");
            ((WaimaoMainActivity) context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
            ((WaimaoMainActivity) context).waimaoSettlement.payBean.setCash_amount(cash);
            return;
        }
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoSettlement.payBean.setOrder_no(getOrderModel.getOrder_no());
            ((WaimaoV3Activity) context).waimaoSettlement.payBean.setPay_code(type);
            ((WaimaoV3Activity) context).waimaoSettlement.payBean.setCard_no("");
            ((WaimaoV3Activity) context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
            ((WaimaoV3Activity) context).waimaoSettlement.payBean.setCash_amount(cash);
            return;
        }
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean.setOrder_no(getOrderModel.getOrder_no());
            ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean.setPay_code(type);
            ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean.setCard_no("");
            ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
            ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean.setCash_amount(cash);
        }
    }

    public static void updateVersion(String version, int ui_type) {
        JSONObject boot = new JSONObject();
        try {
            boot.put(ClientCookie.VERSION_ATTR, version);
            boot.put("ui_type", ui_type);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.APP_VERSION, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(PostUtil.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PostUtil.TAG, "updateVersion ->网络错误");
            }
        });
    }

    public static void updateTemperature(String current_temperature, String current_humidity) {
        JSONObject boot = new JSONObject();
        try {
            boot.put("current_temperature", current_temperature);
            boot.put("current_humidity", current_humidity);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_TEMPERATURE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(PostUtil.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PostUtil.TAG, "updateTemperature ->网络错误");
            }
        });
    }

    public static void clearFloorFault() {
        JSONObject boot = new JSONObject();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CLEAR_FLOOR_FAULT, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(PostUtil.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PostUtil.TAG, "clearFloorFault ->网络错误");
            }
        });
    }

    public static void postAppExceptionLog(String content) {
        JSONObject boot = new JSONObject();
        try {
            boot.put(UriUtil.LOCAL_CONTENT_SCHEME, content);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.APP_EXCEPTION_LOG, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.5
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(PostUtil.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PostUtil.TAG, "updateTemperature ->网络错误");
            }
        });
    }

    public static void playCount(int ad_id) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("ad_id", ad_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.PLAY_COUNT, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(PostUtil.TAG, "playCount:" + jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PostUtil.TAG, "playCount ->网络错误");
            }
        });
    }

    public static void updateOrderDeliver(int status, String code) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("code", code);
            boot.put("status", status);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_FLOOR_STATUS, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.7
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PostUtil.TAG, jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public static void postPickup(String pickup_code) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("pickup_code", pickup_code);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.PICK_UP, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.8
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PostUtil.TAG, jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public static void postOrderEn(final Context context, final JSONArray post_data) {
        final int len = post_data.length();
        if (len < 1) {
            return;
        }
        String data = post_data.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, data);
        Log.e(TAG, "上传英文离线订单:" + data);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.BATCH_ORDER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.9
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (json_code == 1) {
                        for (int i = 0; i < len; i++) {
                            JSONObject d = (JSONObject) post_data.get(i);
                            String order_no = d.getString("order_no");
                            OrderSqlEnUtil.getInstance().updateOrderMainTimeAndStatus(context, order_no, TimeUtil.getTimeString(), 2);
                        }
                    }
                    Log.e(PostUtil.TAG, "上传英文离线订单:" + jsonObject.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PostUtil.TAG, "updateTemperature ->网络错误");
            }
        });
    }

    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    public static void cash_return(String order_no, double totalCash_amount, double cash_amount, double returnCash_amount) throws JSONException {
        LogToFile.d(LogToFile.LOG_COM, "找零:", "uri");
        LogToFile.d(LogToFile.LOG_COM, "cash_return  totalCash_amount:" + totalCash_amount + "   totalCash_amount:" + totalCash_amount + "   returnCash_amount:" + returnCash_amount, "uri");
        int cash = (int) DataUtil.DoubleAccurateRounding(cash_amount * 100.0d);
        int return_cash_amount = (int) DataUtil.DoubleAccurateRounding(returnCash_amount * 100.0d);
        int total_cash_amount = (int) DataUtil.DoubleAccurateRounding(100.0d * totalCash_amount);
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", order_no);
            boot.put("cash_amount", cash);
            boot.put("total_cash_amount", total_cash_amount);
            boot.put("return_cash_amount", return_cash_amount);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(TAG, body_msg);
        LogToFile.d(LogToFile.LOG_COM, "找零数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + UrlConfig.CASH_RETURN, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.10
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                try {
                    String str = jsonObject.toString();
                    Log.e(PostUtil.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "找零:" + str, "uri");
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "找零:network error", "uri");
            }
        });
    }

    public static void machineError(String error_code, String error_desc) {
        LogToFile.d(LogToFile.LOG_COM, "设备故障:", "uri");
        JSONObject boot = new JSONObject();
        try {
            boot.put("error_code", error_code);
            boot.put("error_desc", error_desc);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(TAG, body_msg);
        LogToFile.d(LogToFile.LOG_COM, "设备故障:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.MACHINE_ERROR, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.11
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                try {
                    String str = jsonObject.toString();
                    Log.e(PostUtil.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "设备故障:" + str, "uri");
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "设备故障:network error", "uri");
            }
        });
    }

    public static void RefundYedPay(final Context context, double amount, String refund_reason, String custom_id) throws JSONException {
        if (TextUtils.isEmpty(custom_id)) {
            Log.e(TAG, "RefundYedPay:custom_id 为空");
            LogToFile.d(LogToFile.LOG_COM, "RefundYedPay:custom_id 为空", "uri");
            return;
        }
        DataSql dataSql = new DataSql(context);
        String YdePay_IP = "http://" + dataSql.getConfigValue(ConfigUtil.SQL_IYEDPAY_IP, "null");
        dataSql.Close();
        JSONObject boot = new JSONObject();
        try {
            boot.put("amount", amount);
            boot.put("refund_reason", refund_reason);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        YedPayOkHttpManager.getInstance().postYedPay(context, YdePay_IP + UrlConfig.YEDPAY_URL_TRANSACTIONS + MqttTopic.TOPIC_LEVEL_SEPARATOR + custom_id + UrlConfig.YEDPAY_URL_refund, body, new YedPayOkHttpManager.Fun4() { // from class: en.openvem.standardv2.utils.PostUtil.12
            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                try {
                    Log.e(PostUtil.TAG, "RefundYedPay:" + jsonObject.toString());
                    LogToFile.d(LogToFile.LOG_COM, "RefundYedPay:" + jsonObject.toString(), "uri");
                    Context context2 = context;
                    if (context2 instanceof WaimaoMainActivity) {
                        ((WaimaoMainActivity) context2).waimaoHome.yedPayId = "";
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onError() {
            }
        });
    }
}
