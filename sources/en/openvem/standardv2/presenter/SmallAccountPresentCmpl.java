package en.openvem.standardv2.presenter;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android_serialport_api.YanLongMDBUtil;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.core.app.NotificationCompat;
import com.tencent.wxpayface.IWxPayfaceCallback;
import com.tencent.wxpayface.WxPayFace;
import com.tencent.wxpayface.WxfacePayCommonCode;
import en.openvem.standardv2.cls.CvDrvBoard;
import en.openvem.standardv2.cls.clsMdbCashlessDeviceEnterSessionPara;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.config.WxPayUtil;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CashCallBack;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.module.waimao.pay.PayBean;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.pay.SmokePayBean;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.SmallAccountView;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv2.utils.ToastUtil;
import java.io.IOException;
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
public class SmallAccountPresentCmpl {
    private Context context;
    private SmallAccountView smallAccountView;
    private int time;
    private Timer timer;
    private String TAG = "SmallAccountPresentCmpl";
    private Bitmap bitmap = null;
    private Handler handler = new Handler();
    private GetOrderModel getOrderModel = new GetOrderModel();

    static /* synthetic */ int access$1010(SmallAccountPresentCmpl x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public SmallAccountPresentCmpl(SmallAccountView smallAccountView, Context context) {
        this.smallAccountView = smallAccountView;
        this.context = context;
    }

    public GetOrderModel getGetOrderModel() {
        return this.getOrderModel;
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
        if (code != null && code.equals(WxfacePayCommonCode.VAL_RSP_PARAMS_SCAN_PAYMENT)) {
            this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.1
                @Override // java.lang.Runnable
                public void run() {
                    SmallAccountPresentCmpl.this.smallAccountView.showWxPayScanDialog(SmallAccountPresentCmpl.this.getOrderModel);
                }
            });
            return false;
        }
        if (code == null || !code.equals("SUCCESS")) {
            new RuntimeException("调用返回非成功信息: " + msg).printStackTrace();
            return false;
        }
        Log.d(this.TAG, "调用返回成功");
        return true;
    }

    public void showWxPayScanDialog(String create_way) {
        this.getOrderModel.setCreate_way(create_way);
        this.smallAccountView.showWxPayScanDialog(this.getOrderModel);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initWxpayface(final String order_amount) {
        WxPayFace.getInstance().getWxpayfaceRawdata(new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.2
            @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
            public void response(Map info) throws RemoteException {
                if (SmallAccountPresentCmpl.this.isSuccessInfo(info)) {
                    Log.d(SmallAccountPresentCmpl.this.TAG, "response | getWxpayfaceRawdata:" + info.toString());
                    String rawdata = info.get("rawdata").toString();
                    Log.e(SmallAccountPresentCmpl.this.TAG, "rawdata:" + rawdata);
                    try {
                        SmallAccountPresentCmpl.this.getAuthInfo(order_amount, rawdata);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    public void getOrderAlipay(List<GoodsDataModel> data, int is_cart) throws JSONException {
        this.smallAccountView.setCoupos(false);
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                jObj.put("code", data.get(i).getCode());
                jObj.put(GoodsData.BOX_ID, data.get(i).getBox_id());
                jObj.put("goods_num", data.get(i).getGoods_num());
                jsonArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        jSONObject.put("goods_list", jsonArray);
        jSONObject.put("is_cart", is_cart);
        if (!TextUtils.isEmpty(M810xSerialPortUtil.getInstance().isHgOrc)) {
            jSONObject.put("hgorc", M810xSerialPortUtil.getInstance().isHgOrc);
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        SmallAccountPresentCmpl.this.smallAccountView.stopProgressSpinner();
                        OrderNew.getInstance().qur_num = 0;
                        int order_id = jsonObject.getJSONObject("data").getInt("order_id");
                        String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                        String order_no = jsonObject.getJSONObject("data").getString("order_no");
                        String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                        String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                        SmallAccountPresentCmpl.this.getOrderModel.setPay_url(pay_url);
                        SmallAccountPresentCmpl.this.getOrderModel.setOrder_id(order_id);
                        SmallAccountPresentCmpl.this.getOrderModel.setOrder_no(order_no);
                        SmallAccountPresentCmpl.this.getOrderModel.setOrder_amount(order_amount);
                        SmallAccountPresentCmpl.this.getOrderModel.setPay_host(pay_host);
                        String uri = DataUtil.getOrder(pay_host, order_no, ConfigUtil.alipay_order_type);
                        Log.e(SmallAccountPresentCmpl.this.TAG, uri);
                        SmallAccountPresentCmpl.this.bitmap = BitUtil.generateBitmap(uri, 600, 600);
                        SmallAccountPresentCmpl.this.smallAccountView.setAlipayBitmap(SmallAccountPresentCmpl.this.bitmap);
                        SmallAccountPresentCmpl.this.smallAccountView.startServie(order_id, UrlConfig.ORDER_PAY_STATUS);
                        SmallAccountPresentCmpl.this.smallAccountView.setCoupos(true);
                    } else {
                        SmallAccountPresentCmpl.this.smallAccountView.setAlipayError(msg);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                SmallAccountPresentCmpl.this.smallAccountView.setAlipayError("网络异常，请检查网络是否连接");
            }
        });
    }

    public void getOrderWxPayAlipay(List<GoodsDataModel> data, int is_cart) throws JSONException {
        if (this.getOrderModel.getOrder_id() > 0) {
            initWxpayface(this.getOrderModel.getOrder_amount());
            return;
        }
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                jObj.put("code", data.get(i).getCode());
                jObj.put(GoodsData.BOX_ID, data.get(i).getBox_id());
                jObj.put("goods_num", data.get(i).getGoods_num());
                jsonArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        jSONObject.put("goods_list", jsonArray);
        jSONObject.put("is_cart", is_cart);
        if (!TextUtils.isEmpty(M810xSerialPortUtil.getInstance().isHgOrc)) {
            jSONObject.put("hgorc", M810xSerialPortUtil.getInstance().isHgOrc);
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        OrderNew.getInstance().qur_num = 0;
                        int order_id = jsonObject.getJSONObject("data").getInt("order_id");
                        String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                        String order_no = jsonObject.getJSONObject("data").getString("order_no");
                        String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                        SmallAccountPresentCmpl.this.getOrderModel.setOrder_id(order_id);
                        SmallAccountPresentCmpl.this.getOrderModel.setOrder_no(order_no);
                        SmallAccountPresentCmpl.this.getOrderModel.setOrder_amount(order_amount);
                        SmallAccountPresentCmpl.this.getOrderModel.setPay_host(pay_host);
                        SmallAccountPresentCmpl.this.initWxpayface(order_amount);
                    } else {
                        SmallAccountPresentCmpl.this.showMsg(msg);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                SmallAccountPresentCmpl.this.showMsg("请在有网的情况下使用");
            }
        });
    }

    public void createOfflineOrder(String text, boolean isClick) {
        this.smallAccountView.showPosDialog(this.getOrderModel, text, isClick);
    }

    public void createSmokePos(String text, boolean isClick) {
        this.smallAccountView.showSmokePosDialog(this.getOrderModel, text, isClick);
    }

    public void showPayMentDialog() {
        this.smallAccountView.showPayMentDialog(this.getOrderModel);
    }

    public void createYedPayOrder(String text) {
        this.smallAccountView.showYedPayDialog(this.getOrderModel, text);
    }

    public void CashlessEnterSession(int price, int itemid) throws InterruptedException {
        clsMdbCashlessDeviceEnterSessionPara para = new clsMdbCashlessDeviceEnterSessionPara();
        para.setPrice(price);
        para.setItemid((byte) itemid);
        para.setAddr(0);
        CvDrvBoard.getInstance().EF_CashlessEnterSession(para);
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + UrlConfig.WX_PAY_FACE, body, new AnonymousClass5(order_amount));
    }

    /* renamed from: en.openvem.standardv2.presenter.SmallAccountPresentCmpl$5, reason: invalid class name */
    class AnonymousClass5 implements OkHttpManager.Fun4 {
        final /* synthetic */ String val$order_amount;

        AnonymousClass5(final String val$order_amount) {
            this.val$order_amount = val$order_amount;
        }

        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
        public void onResponse(JSONObject jsonObject) throws JSONException {
            try {
                Log.e(SmallAccountPresentCmpl.this.TAG, "WX_PAY_FACE:" + jsonObject.toString());
                int code = jsonObject.getInt("code");
                String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                if (code != 1) {
                    ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
                } else {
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
                    params.put("mch_id", mch_id);
                    params.put(WxPayUtil.PARAMS_STORE_ID, ConfigUtil.api_machine_no);
                    params.put("out_trade_no", SmallAccountPresentCmpl.this.getOrderModel.getOrder_no());
                    int total_fee = (int) (Double.parseDouble(this.val$order_amount) * 100.0d);
                    params.put(WxPayUtil.PARAMS_TOTAL_FEE, total_fee + "");
                    params.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                    params.put("face_code_type", ConfigUtil.WX_FACE_YONG);
                    params.put("ask_face_permit", ConfigUtil.WX_FACE_YONG_UNKNOW);
                    Log.d(SmallAccountPresentCmpl.this.TAG, "response=params " + params.toString());
                    WxPayFace.getInstance().getWxpayfaceCode(params, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.5.1
                        @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                        public void response(Map info) throws JSONException, RemoteException {
                            Log.d(SmallAccountPresentCmpl.this.TAG, "response | getWxpayfaceCode " + info.toString());
                            if (SmallAccountPresentCmpl.this.isSuccessInfo(info)) {
                                String face_code = (String) info.get("face_code");
                                String openid = (String) info.get("openid");
                                String underage_state = String.valueOf(info.get("underage_state"));
                                SharedPreferences userSettings = SmallAccountPresentCmpl.this.context.getSharedPreferences("setting", 0);
                                boolean face_state = userSettings.getBoolean("face_state", false);
                                if (!face_state) {
                                    SmallAccountPresentCmpl.this.doWxPay(store_id, appid, mch_id, sub_mch_id, face_code, openid, authinfo);
                                    return;
                                }
                                if (underage_state.equals(ConfigUtil.WX_FACE_YONG)) {
                                    SmallAccountPresentCmpl.this.doWxPay(store_id, appid, mch_id, sub_mch_id, face_code, openid, authinfo);
                                    return;
                                }
                                if (underage_state.equals(ConfigUtil.WX_FACE_YONG_NOT)) {
                                    SmallAccountPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.5.1.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            ToastUtil.showOldToast(SmallAccountPresentCmpl.this.context, "未成人禁止购买");
                                        }
                                    });
                                } else if (underage_state.equals(ConfigUtil.WX_FACE_YONG_UNKNOW)) {
                                    SmallAccountPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.5.1.2
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            ToastUtil.showOldToast(SmallAccountPresentCmpl.this.context, "年龄状态不明确或权限未开通");
                                        }
                                    });
                                } else {
                                    SmallAccountPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.5.1.3
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            ToastUtil.showOldToast(SmallAccountPresentCmpl.this.context, "年龄返回不明确");
                                        }
                                    });
                                }
                            }
                        }
                    });
                }
                Log.e(SmallAccountPresentCmpl.this.TAG, "getAuthInfo:" + jsonObject.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
        public void onError() {
        }
    }

    public void disConnectICCard() {
    }

    public void showCashDialog(final double msg) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.6
            @Override // java.lang.Runnable
            public void run() {
                SmallAccountPresentCmpl.this.smallAccountView.showCashDialog(msg);
            }
        });
    }

    public void deliver(final int order_id) {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer.purge();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.7
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmallAccountPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SmallAccountPresentCmpl.this.smallAccountView.deliver(order_id, SmallAccountPresentCmpl.this.getOrderModel.getOrder_no());
                    }
                });
            }
        }, 1000L);
    }

    public void clearOrder() {
        this.getOrderModel.setOrder_id(0);
        this.getOrderModel.setOrder_no("");
        this.getOrderModel.setCreate_way("");
        this.getOrderModel.setOlay_url("");
    }

    public void cancelOrder() {
        if (ConfigUtil.order_satus == ConfigUtil.pay_Fiserv) {
            fiserv_cancelOrder(false);
        }
        if (this.getOrderModel.getOrder_id() <= 0) {
            return;
        }
        JSONObject boot = new JSONObject();
        Log.e(this.TAG, "cancelOrder");
        try {
            boot.put("order_id", this.getOrderModel.getOrder_id());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.e(this.TAG, boot.toString());
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CANCEL_ORDER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.8
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void fiserv_cancelOrder(boolean is_refund_) throws JSONException {
        if (this.getOrderModel.getOrder_id() <= 0) {
            return;
        }
        JSONObject boot = new JSONObject();
        Log.e(this.TAG, "cancelOrder");
        try {
            boot.put("order_id", this.getOrderModel.getOrder_id());
            boot.put("pay_code", ConfigUtil.pay_Fiserv);
            boot.put("is_refund", is_refund_);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.e(this.TAG, boot.toString());
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CANCEL_ORDER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.9
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void recycle() {
        Bitmap bitmap = this.bitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.bitmap.recycle();
            this.bitmap = null;
            Log.e(this.TAG, "recycle()");
        }
    }

    public void startOrderTime(int time_) {
        cancelTimer();
        this.time = time_;
        this.timer = new Timer();
        this.smallAccountView.setOrderTime(" " + this.time + " ");
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.10
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws JSONException {
                LogToFile.d(LogToFile.LOG_COM, "支付倒计时:" + SmallAccountPresentCmpl.this.time, SmallAccountPresentCmpl.this.TAG);
                if (SmallAccountPresentCmpl.this.time > 1) {
                    if (WaimaoV3Activity.instance != null) {
                        boolean isPayFiled_ = WaimaoV3Activity.instance.waimaoSettlement.isPayFiled;
                        if (isPayFiled_ && !((WaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.payBean.getPay_code().equals("")) {
                            WaimaoV3Activity.instance.waimaoSettlement.isPayFiled = false;
                            SmallAccountPresentCmpl.this.doResPosPay();
                        }
                    } else if (SmokeWaimaoV3Activity.instance != null) {
                        boolean isPayFiled_2 = SmokeWaimaoV3Activity.instance.waimaoSettlement.isPayFiled;
                        if (isPayFiled_2 && !((SmokeWaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.payBean.getPay_code().equals("")) {
                            SmokeWaimaoV3Activity.instance.waimaoSettlement.isPayFiled = false;
                            SmallAccountPresentCmpl.this.doResPosPay();
                        }
                    }
                }
                SmallAccountPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SmallAccountPresentCmpl.this.time <= 0) {
                            if (SmallAccountPresentCmpl.this.time <= 0) {
                                LogToFile.d(LogToFile.LOG_COM, "支付倒计时结束:" + SmallAccountPresentCmpl.this.time, SmallAccountPresentCmpl.this.TAG);
                                SmallAccountPresentCmpl.this.smallAccountView.back();
                                if (!SmallAccountPresentCmpl.this.get_isPayFiled()) {
                                    M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_pay_cancel);
                                    M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_pay_cancel)));
                                }
                                if (WaimaoV3Activity.instance != null) {
                                    WaimaoV3Activity.instance.dismissDialogLoading();
                                    return;
                                } else {
                                    if (SmokeWaimaoV3Activity.instance != null) {
                                        SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                                        return;
                                    }
                                    return;
                                }
                            }
                            return;
                        }
                        SmallAccountPresentCmpl.access$1010(SmallAccountPresentCmpl.this);
                        SmallAccountPresentCmpl.this.smallAccountView.readICButtonListener();
                        SmallAccountPresentCmpl.this.smallAccountView.setOrderTime(" " + SmallAccountPresentCmpl.this.time + " ");
                    }
                });
            }
        }, 1000L, 1000L);
    }

    public int get_OrderTime() {
        return this.time;
    }

    public void startOrderTime() {
        cancelTimer();
        this.time = 180;
        this.timer = new Timer();
        this.smallAccountView.setOrderTime(" " + this.time + " ");
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.11
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws JSONException {
                LogToFile.d(LogToFile.LOG_COM, "支付倒计时:" + SmallAccountPresentCmpl.this.time, SmallAccountPresentCmpl.this.TAG);
                if (SmallAccountPresentCmpl.this.time > 1) {
                    if (WaimaoV3Activity.instance != null) {
                        boolean isPayFiled_ = WaimaoV3Activity.instance.waimaoSettlement.isPayFiled;
                        if (isPayFiled_ && !((WaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.payBean.getPay_code().equals("")) {
                            WaimaoV3Activity.instance.waimaoSettlement.isPayFiled = false;
                            SmallAccountPresentCmpl.this.doResPosPay();
                        }
                    } else if (SmokeWaimaoV3Activity.instance != null) {
                        boolean isPayFiled_2 = SmokeWaimaoV3Activity.instance.waimaoSettlement.isPayFiled;
                        if (isPayFiled_2 && !((SmokeWaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.payBean.getPay_code().equals("")) {
                            SmokeWaimaoV3Activity.instance.waimaoSettlement.isPayFiled = false;
                            SmallAccountPresentCmpl.this.doResPosPay();
                        }
                    }
                }
                SmallAccountPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.11.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SmallAccountPresentCmpl.this.time == 3) {
                            YanLongMDBUtil.getInstance().send_DISABLE_ALL_FUNCTION();
                        }
                        if (SmallAccountPresentCmpl.this.time <= 0) {
                            if (SmallAccountPresentCmpl.this.time <= 0 && !YanLongMDBUtil.getInstance().isNoReturn) {
                                LogToFile.d(LogToFile.LOG_COM, "支付倒计时结束:" + SmallAccountPresentCmpl.this.time, SmallAccountPresentCmpl.this.TAG);
                                SmallAccountPresentCmpl.this.smallAccountView.back();
                                if (!SmallAccountPresentCmpl.this.get_isPayFiled()) {
                                    YanLongMDBUtil.getInstance().pay_cancel();
                                }
                                if (WaimaoV3Activity.instance != null) {
                                    WaimaoV3Activity.instance.dismissDialogLoading();
                                    return;
                                } else {
                                    if (SmokeWaimaoV3Activity.instance != null) {
                                        SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                                        return;
                                    }
                                    return;
                                }
                            }
                            return;
                        }
                        SmallAccountPresentCmpl.access$1010(SmallAccountPresentCmpl.this);
                        SmallAccountPresentCmpl.this.smallAccountView.readICButtonListener();
                        SmallAccountPresentCmpl.this.smallAccountView.setOrderTime(" " + SmallAccountPresentCmpl.this.time + " ");
                    }
                });
            }
        }, 1000L, 1000L);
    }

    public boolean get_isPayFiled() {
        if (WaimaoV3Activity.instance != null) {
            boolean isPayFiled_ = WaimaoV3Activity.instance.waimaoSettlement.isPayFiled;
            return isPayFiled_;
        }
        if (SmokeWaimaoV3Activity.instance == null) {
            return false;
        }
        boolean isPayFiled_2 = SmokeWaimaoV3Activity.instance.waimaoSettlement.isPayFiled;
        return isPayFiled_2;
    }

    public void cancelTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
    }

    public void showCouponsDialog() {
        this.smallAccountView.showCouponsDialog(this.getOrderModel.getOrder_no());
    }

    public void paySuccess() {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.12
            @Override // java.lang.Runnable
            public void run() {
                SmallAccountPresentCmpl.this.smallAccountView.paySuccess(SmallAccountPresentCmpl.this.getOrderModel.getOrder_id(), SmallAccountPresentCmpl.this.getOrderModel.getOrder_no());
            }
        });
    }

    public void showMsg(final String msg) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.13
            @Override // java.lang.Runnable
            public void run() {
                ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doWxPay(final String store_id, final String appid, final String mch_id, final String sub_mch_id, String face_code, final String openid, final String authinfo) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.getOrderModel.getOrder_no());
            boot.put("pay_code", ConfigUtil.pay_code_wx_pay);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("face_code", face_code);
            boot.put("openid", openid);
            Context context = this.context;
            if (context instanceof WaimaoMainActivity) {
                ((WaimaoMainActivity) context).waimaoSettlement.payBean.setOrder_no(this.getOrderModel.getOrder_no());
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setPay_code(ConfigUtil.pay_code_wx_pay);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setCard_no("");
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setFace_code(face_code);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setOpenid(openid);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, "doWxPay:" + boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.14
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        WxPayUtil.reportOrder(mch_id, sub_mch_id, SmallAccountPresentCmpl.this.getOrderModel.getOrder_no());
                        ConfigUtil.order_satus = ConfigUtil.pay_code_wx_pay;
                        HashMap wxFaceResult = new HashMap();
                        wxFaceResult.put(WxPayUtil.PARAMS_APPID, appid);
                        wxFaceResult.put("mch_id", mch_id);
                        wxFaceResult.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                        wxFaceResult.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                        wxFaceResult.put("payresult", "SUCCESS");
                        WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.14.1
                            @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                            public void response(Map info) throws RemoteException {
                                if (SmallAccountPresentCmpl.this.isSuccessInfo(info)) {
                                    PayCallBack.success();
                                }
                                Log.d(SmallAccountPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                            }
                        });
                        Log.d(SmallAccountPresentCmpl.this.TAG, msg);
                    } else {
                        HashMap wxFaceResult2 = new HashMap();
                        wxFaceResult2.put(WxPayUtil.PARAMS_APPID, appid);
                        wxFaceResult2.put("mch_id", mch_id);
                        wxFaceResult2.put(WxPayUtil.PARAMS_STORE_ID, store_id);
                        wxFaceResult2.put(WxPayUtil.PARAMS_AUTHINFO, authinfo);
                        wxFaceResult2.put("payresult", "ERROR");
                        WxPayFace.getInstance().updateWxpayfacePayResult(wxFaceResult2, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.14.2
                            @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                            public void response(Map info) throws RemoteException {
                                Log.d(SmallAccountPresentCmpl.this.TAG, "updateWxpayfacePayResult " + info.toString());
                            }
                        });
                        ToastUtil.showOldToast(SmallAccountPresentCmpl.this.context, msg);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (SmallAccountPresentCmpl.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoSettlement.isPayFiled = true;
                }
                ToastUtil.showOldToast(SmallAccountPresentCmpl.this.context, "请在网络状态良好下支付");
            }
        });
    }

    public void doPay(String card_no) {
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.getOrderModel.getOrder_no());
            boot.put("pay_code", "balance");
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", card_no);
            boot.put("voucher_code", "");
            PostUtil.setPayBean(this.context, "balance", 0, this.getOrderModel);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.15
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
                    } else {
                        ConfigUtil.order_satus = "balance";
                        OrderNew.getInstance().stopOrderTimer();
                        PayCallBack.success();
                        Log.d(SmallAccountPresentCmpl.this.TAG, msg);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                if (SmallAccountPresentCmpl.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoSettlement.isPayFiled = true;
                }
                String vip_pay_good_ = Language.getProperties_new("vip_pay_good_" + ConfigUtil.select_Language);
                ToastUtil.showToast(SmallAccountPresentCmpl.this.context, vip_pay_good_);
            }
        });
    }

    public void doPosPay() {
        OrderNew.getInstance().stopOrderTimer();
        PayCallBack.success();
    }

    public void doCashPay(double cash_amount) {
        Double D1 = Double.valueOf(cash_amount);
        int cash = D1.intValue();
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.getOrderModel.getOrder_no());
            boot.put("pay_code", "cash");
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            boot.put("cash_amount", cash);
            PostUtil.setPayBean(this.context, "cash", cash, this.getOrderModel);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.16
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
                    } else {
                        OrderNew.getInstance().stopOrderTimer();
                        PayCallBack.success();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                if (SmallAccountPresentCmpl.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoSettlement.isPayFiled = true;
                }
                String vip_pay_good_ = Language.getProperties_new("vip_pay_good_" + ConfigUtil.select_Language);
                ToastUtil.showToast(SmallAccountPresentCmpl.this.context, vip_pay_good_);
            }
        });
    }

    public void doYedPay(String type, final double cash_amount) {
        Double D1 = Double.valueOf(Double.valueOf(cash_amount).doubleValue() * 100.0d);
        int cash = D1.intValue();
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.getOrderModel.getOrder_no());
            boot.put("pay_code", type);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            boot.put("cash_amount", cash);
            PostUtil.setPayBean(this.context, type, cash, this.getOrderModel);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.17
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
                        if ((SmallAccountPresentCmpl.this.context instanceof WaimaoMainActivity) && !TextUtils.isEmpty(((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoHome.yedPayId)) {
                            PostUtil.RefundYedPay(SmallAccountPresentCmpl.this.context, cash_amount, msg, ((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoHome.yedPayId);
                        }
                    } else {
                        OrderNew.getInstance().stopOrderTimer();
                        PayCallBack.success();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws JSONException, IOException {
                if (SmallAccountPresentCmpl.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoSettlement.isPayFiled = true;
                }
                String vip_pay_good_ = Language.getProperties_new("vip_pay_good_" + ConfigUtil.select_Language);
                ToastUtil.showToast(SmallAccountPresentCmpl.this.context, vip_pay_good_);
                if ((SmallAccountPresentCmpl.this.context instanceof WaimaoMainActivity) && !TextUtils.isEmpty(((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoHome.yedPayId)) {
                    PostUtil.RefundYedPay(SmallAccountPresentCmpl.this.context, cash_amount, vip_pay_good_, ((WaimaoMainActivity) SmallAccountPresentCmpl.this.context).waimaoHome.yedPayId);
                }
                LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
            }
        });
    }

    public void getWxFaceIcon() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_WX_PAY_FACE_ICON, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.18
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        String icon = jsonObject.getJSONObject("data").getString("icon");
                        SmallAccountPresentCmpl.this.smallAccountView.setSimpleDraweeView(icon);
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

    public void useCouponCode(final String order_code) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("coupon_code", order_code);
            boot.put("order_no", this.getOrderModel.getOrder_no());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String data = boot.toString();
        Log.e(this.TAG, "data:" + data);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, data);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.USE_COUPON_CODE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.19
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException, NumberFormatException {
                try {
                    int code = jsonObject.getInt("code");
                    Log.e(SmallAccountPresentCmpl.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        JSONObject msg = jsonObject.getJSONObject(NotificationCompat.CATEGORY_MESSAGE);
                        String order_amount = msg.getString("order_amount");
                        String discount_amount = msg.getString("discount_amount");
                        String discount = msg.getString("discount");
                        String amount = msg.getString("amount");
                        Double.parseDouble(order_amount);
                        Double.parseDouble(discount_amount);
                        String rappel_code = discount + "% off";
                        SmallAccountPresentCmpl.this.smallAccountView.setTotalPrice(rappel_code, amount, discount_amount);
                        if (SmallAccountPresentCmpl.this.context instanceof WaimaoV3Activity) {
                            ((WaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.dismissWaimaoRappelInputDialog();
                        } else if (SmallAccountPresentCmpl.this.context instanceof SmokeWaimaoV3Activity) {
                            ((SmokeWaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.dismissWaimaoRappelInputDialog();
                        }
                        return;
                    }
                    ToastUtil.showToast(SmallAccountPresentCmpl.this.context, jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE));
                } catch (Exception e2) {
                    e2.printStackTrace();
                    ToastUtil.showToast(SmallAccountPresentCmpl.this.context, e2.getMessage());
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
            }
        });
    }

    public void useFreeReceive(GetOrderModel getOrderModel) {
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", getOrderModel.getOrder_no());
            boot.put("pay_code", "free_receive");
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String data = boot.toString();
        Log.e(this.TAG, "data:" + data);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, data);
        LogToFile.d(LogToFile.LOG_COM, "useFreeReceive:" + data, "uri");
        if (WaimaoV3Activity.instance != null) {
            WaimaoV3Activity.instance.showDialogLoading("");
        } else if (SmokeWaimaoV3Activity.instance != null) {
            SmokeWaimaoV3Activity.instance.showDialogLoading("");
        }
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.20
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                if (WaimaoV3Activity.instance != null) {
                    WaimaoV3Activity.instance.dismissDialogLoading();
                } else if (SmokeWaimaoV3Activity.instance != null) {
                    SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                }
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(SmallAccountPresentCmpl.this.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
                    } else {
                        OrderNew.getInstance().stopOrderTimer();
                        CashCallBack.pay(ConfigUtil.PAY_free_receive);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (WaimaoV3Activity.instance != null) {
                    WaimaoV3Activity.instance.dismissDialogLoading();
                } else if (SmokeWaimaoV3Activity.instance != null) {
                    SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                }
                LogToFile.d(LogToFile.LOG_COM, "useFreeReceive:network error", "uri");
                ToastUtil.showToast(SmallAccountPresentCmpl.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    public void usePickupCode(final String order_code) throws JSONException, IOException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("coupon_code", order_code);
            boot.put("order_no", this.getOrderModel.getOrder_no());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String data = boot.toString();
        Log.e(this.TAG, "data:" + data);
        RequestBody.create(ConfigUtil.JSON, data);
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoSettlement.deliver(this.getOrderModel.getOrder_id(), this.getOrderModel.getOrder_no());
            ((WaimaoV3Activity) this.context).waimaoSettlement.dismissWaimaoPickupCodeInputDialog();
        } else {
            boolean z = context instanceof SmokeWaimaoV3Activity;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doResPosPay() throws JSONException {
        SmokePayBean smokePayBean;
        PayBean payBean;
        Context context = this.context;
        if (context instanceof WaimaoMainActivity) {
            PayBean payBean2 = ((WaimaoMainActivity) context).waimaoSettlement.payBean;
            smokePayBean = null;
            payBean = payBean2;
        } else if (context instanceof WaimaoV3Activity) {
            PayBean payBean3 = ((WaimaoV3Activity) context).waimaoSettlement.payBean;
            smokePayBean = null;
            payBean = payBean3;
        } else if (!(context instanceof SmokeWaimaoV3Activity)) {
            smokePayBean = null;
            payBean = null;
        } else {
            SmokePayBean smokePayBean2 = ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean;
            smokePayBean = smokePayBean2;
            payBean = null;
        }
        final PayBean payBean_ = payBean;
        final SmokePayBean smokePayBean_ = smokePayBean;
        JSONObject boot = new JSONObject();
        try {
            if (payBean != null) {
                if (!payBean.getPay_code().equals("coin") && !payBean.getPay_code().equals("cash") && !payBean.getPay_code().equals(ConfigUtil.pay_code_paper) && !payBean.getPay_code().equals(ConfigUtil.pay_code_coin_paper) && !payBean.getPay_code().equals(ConfigUtil.pay_code_pos) && !payBean.getPay_code().equals("pos")) {
                    return;
                }
                boot.put("order_no", payBean.getOrder_no());
                boot.put("pay_code", payBean.getPay_code());
                boot.put("order_type", payBean.getOrder_type());
                boot.put("card_no", payBean.getCard_no());
                boot.put("cash_amount", payBean.getCash_amount());
                boot.put("face_code", payBean.getFace_code());
                boot.put("openid", payBean.getOpenid());
            } else {
                SmokePayBean smokePayBean3 = smokePayBean;
                if (smokePayBean3 != null) {
                    if (!smokePayBean3.getPay_code().equals("coin") && !smokePayBean3.getPay_code().equals("cash") && !smokePayBean3.getPay_code().equals(ConfigUtil.pay_code_paper) && !smokePayBean3.getPay_code().equals(ConfigUtil.pay_code_coin_paper) && !smokePayBean3.getPay_code().equals(ConfigUtil.pay_code_pos) && !smokePayBean3.getPay_code().equals("pos")) {
                        return;
                    }
                    boot.put("order_no", smokePayBean3.getOrder_no());
                    boot.put("pay_code", smokePayBean3.getPay_code());
                    boot.put("order_type", smokePayBean3.getOrder_type());
                    boot.put("card_no", smokePayBean3.getCard_no());
                    boot.put("cash_amount", smokePayBean3.getCash_amount());
                    boot.put("face_code", smokePayBean3.getFace_code());
                    boot.put("openid", smokePayBean3.getOpenid());
                }
            }
            String body_msg = boot.toString();
            RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
            Log.e(this.TAG, body_msg);
            LogToFile.d(LogToFile.LOG_COM, "失败重新->doCashPay数据:" + body_msg, "uri");
            Handler mainHandler = new Handler(Looper.getMainLooper());
            mainHandler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.21
                @Override // java.lang.Runnable
                public void run() throws IOException {
                    if (WaimaoV3Activity.instance != null) {
                        if (WaimaoV3Activity.instance.loadingDialog == null || !WaimaoV3Activity.instance.loadingDialog.isShowing()) {
                            String Connecting_ = Language.getProperties_3("Connecting_" + ConfigUtil.select_Language);
                            WaimaoV3Activity.instance.showDialogLoading(Connecting_);
                            return;
                        }
                        return;
                    }
                    if (SmokeWaimaoV3Activity.instance != null) {
                        if (SmokeWaimaoV3Activity.instance.loadingDialog == null || !SmokeWaimaoV3Activity.instance.loadingDialog.isShowing()) {
                            String Connecting_2 = Language.getProperties_3("Connecting_" + ConfigUtil.select_Language);
                            SmokeWaimaoV3Activity.instance.showDialogLoading(Connecting_2);
                        }
                    }
                }
            });
            OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallAccountPresentCmpl.22
                @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                public void onResponse(JSONObject jsonObject) throws JSONException {
                    if (WaimaoV3Activity.instance != null) {
                        WaimaoV3Activity.instance.dismissDialogLoading();
                    } else if (SmokeWaimaoV3Activity.instance != null) {
                        SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                    }
                    try {
                        int code = jsonObject.getInt("code");
                        String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                        String str = jsonObject.toString();
                        Log.e(SmallAccountPresentCmpl.this.TAG, str);
                        LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                        if (code != 1) {
                            ToastUtil.showToast(SmallAccountPresentCmpl.this.context, msg);
                            return;
                        }
                        OrderNew.getInstance().stopOrderTimer();
                        PayBean payBean4 = payBean_;
                        if (payBean4 != null) {
                            ConfigUtil.order_satus = payBean4.getPay_code();
                            CashCallBack.pay(payBean_.getPay_code());
                            return;
                        }
                        SmokePayBean smokePayBean4 = smokePayBean_;
                        if (smokePayBean4 != null) {
                            ConfigUtil.order_satus = smokePayBean4.getPay_code();
                            CashCallBack.pay(smokePayBean_.getPay_code());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                public void onError() {
                    if (SmallAccountPresentCmpl.this.context instanceof WaimaoV3Activity) {
                        ((WaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.isPayFiled = true;
                    } else if (SmallAccountPresentCmpl.this.context instanceof SmokeWaimaoV3Activity) {
                        ((SmokeWaimaoV3Activity) SmallAccountPresentCmpl.this.context).waimaoSettlement.isPayFiled = true;
                    }
                    LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
