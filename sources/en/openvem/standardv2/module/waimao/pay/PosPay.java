package en.openvem.standardv2.module.waimao.pay;

import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android_serialport_api.YanLongMDBUtil;
import android_serialport_api.m801x.CallBack.MdbPosCallBack;
import android_serialport_api.m801x.CallBack.MdbPosInterFace;
import android_serialport_api.m801x.M801PayModel;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.cls.CvDrvBoard;
import en.openvem.standardv2.cls.clsMdbCashlessDeviceEnterSessionPara;
import en.openvem.standardv2.cls.clsMdbCashlessDeviceExitSessionPara;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CashCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.dialog.WxPaySmallScanDialog;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.WaimaoSettlement;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.pos.PosMsg;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import okhttp3.RequestBody;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PosPay implements MdbPosInterFace {
    private Context context;
    private Handler handler;
    private double totPrice;
    private WaimaoSettlement waimaoSettlement;
    private String TAG = getClass().getSimpleName();
    private double minPos = -1.0d;
    private int order_id = 0;
    private String order_no = "";
    private String m = "";
    private String code = ConfigUtil.WX_FACE_YONG_UNKNOW;
    public boolean isReturn = false;
    private int consecutiveNoNewCoinCount = 0;

    public PosPay(Context context, WaimaoSettlement waimaoSettlement, Handler handler) {
        this.context = context;
        this.waimaoSettlement = waimaoSettlement;
        this.handler = handler;
    }

    @Override // android_serialport_api.m801x.CallBack.MdbPosInterFace
    public void posMin(int p, double m) throws NumberFormatException {
        if (p == -1) {
            this.minPos = m;
            LogToFile.d(LogToFile.LOG_COM, "发起收款:" + this.minPos + ",总金额:" + this.totPrice + ",code:" + this.code, "M810");
            String code_801x = DataUtil.intTo4ByteHex(this.code);
            StringBuilder sb = new StringBuilder();
            sb.append(M810xSerialPortUtil.com_pay_post);
            sb.append(code_801x);
            sb.toString();
            double n_f = this.totPrice / this.minPos;
            Log.i("posMin", "计算的金额：" + n_f);
            int n = (int) Math.round(n_f);
            YanLongMDBUtil.getInstance().price = n;
            YanLongMDBUtil.getInstance().channel = this.code;
            YanLongMDBUtil.getInstance().send_ENABLE_DISABLE_FUNCTION(true, true, true, true);
            YanLongMDBUtil.getInstance().first_code = 0;
            YanLongMDBUtil.getInstance().pay_post_status = true;
            YanLongMDBUtil.getInstance().pay_cion = 0.0d;
            YanLongMDBUtil.getInstance().pay_cion_Cashjl = 0;
            YanLongMDBUtil.getInstance().cash_pay_mode = new ArrayList();
            YanLongMDBUtil.getInstance().retryCount = 0;
            YanLongMDBUtil.getInstance().statusResponseReceived = false;
            YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.PAYMENT_STATUS);
            YanLongMDBUtil.getInstance().isNoReturn = false;
            this.consecutiveNoNewCoinCount = 0;
            Log.i("posMin", "发起收款:最小面额" + this.minPos + ",总金额:" + this.totPrice + ",倍数:" + n);
            LogToFile.d(LogToFile.LOG_COM, "发起收款:最小面额" + this.minPos + ",总金额:" + this.totPrice + ",倍数:" + n, "M810");
            return;
        }
        if (p == 0) {
            try {
                if (m == 0.0d) {
                    this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.pay.PosPay.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ToastUtil.showToast(PosPay.this.context, Language.getProperties_new("err_device_not_connected_" + ConfigUtil.select_Language));
                        }
                    });
                    return;
                }
                if (!this.m.equals("Credit Card")) {
                    DataSql dataSql = new DataSql(this.context);
                    String close_cash = dataSql.getConfigValue(ConfigUtil.CLOSE_CASH, ConfigData.CONFIG_TRUE);
                    String close_vip = dataSql.getConfigValue(ConfigUtil.CLOSE_VIP, ConfigData.CONFIG_TRUE);
                    dataSql.Close();
                    if (!close_cash.equals(ConfigData.CONFIG_TRUE) && !close_vip.equals(ConfigData.CONFIG_TRUE)) {
                        return;
                    }
                    YanLongMDBUtil.getInstance().send_QUERY_RESOLUTION();
                    Log.i("posMin", "接受到的最小金额2:" + this.minPos);
                    LogToFile.d(LogToFile.LOG_COM, "MDB接收到最小收款面额2:" + this.minPos, "M810");
                    return;
                }
                if (m == 2.0d) {
                    this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.pay.PosPay.2
                        @Override // java.lang.Runnable
                        public void run() {
                            ToastUtil.showToast(PosPay.this.context, Language.getProperties_new("err_device_not_connected_" + ConfigUtil.select_Language));
                        }
                    });
                    return;
                }
                DataSql dataSql2 = new DataSql(this.context);
                String close_cash2 = dataSql2.getConfigValue(ConfigUtil.CLOSE_CASH, ConfigData.CONFIG_TRUE);
                String close_vip2 = dataSql2.getConfigValue(ConfigUtil.CLOSE_VIP, ConfigData.CONFIG_TRUE);
                dataSql2.Close();
                if (!close_cash2.equals(ConfigData.CONFIG_TRUE) && !close_vip2.equals(ConfigData.CONFIG_TRUE)) {
                    return;
                }
                YanLongMDBUtil.getInstance().send_QUERY_RESOLUTION();
                Log.i("posMin", "接受到的最小金额:" + this.minPos);
                LogToFile.d(LogToFile.LOG_COM, "MDB接收到最小收款面额:" + this.minPos, "M810");
            } catch (Exception e) {
                e.printStackTrace();
                Log.i("posMin", "发起收款:最小面额" + e.toString());
                LogToFile.d(LogToFile.LOG_COM, "发起收款:最小面额" + e.toString(), "M810");
            }
        }
    }

    @Override // android_serialport_api.m801x.CallBack.MdbPosInterFace
    public void posSuccess(M801PayModel m801PayModel) throws JSONException {
        doPosPay(m801PayModel);
    }

    public void initData(String totalPrice) {
        MdbPosCallBack.setCallBack(this);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        this.totPrice = Double.parseDouble(totalPrice);
    }

    public void setPos_msg(String text) {
    }

    public void CashlessEnterSession(int price, int itemid) throws InterruptedException {
        clsMdbCashlessDeviceEnterSessionPara para = new clsMdbCashlessDeviceEnterSessionPara();
        para.setPrice(price);
        para.setItemid((byte) itemid);
        para.setAddr(0);
        CvDrvBoard.getInstance().EF_CashlessEnterSession(para);
        Log.i(this.TAG, "进入非现金交易状态");
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPosEvent(PosMsg posMsg) {
        if (posMsg != null) {
            if (posMsg.getPay_cion() >= this.totPrice) {
                YanLongMDBUtil.getInstance().isNoReturn = true;
                this.waimaoSettlement.cashDialog.set_NoExit();
            }
            if (posMsg.getPay_code().equals("pos")) {
                this.isReturn = true;
            } else {
                this.isReturn = false;
                if ((this.context instanceof WaimaoV3Activity) && posMsg.getIsNewPay()) {
                    WaimaoSettlement waimaoSettlement = ((WaimaoV3Activity) this.context).waimaoSettlement;
                    if (!waimaoSettlement.cashDialog.isShowing()) {
                        waimaoSettlement.onPayCashClick(true);
                    }
                }
                if (this.context instanceof WaimaoV3Activity) {
                    if (posMsg.getIsNewPay()) {
                        this.consecutiveNoNewCoinCount = 0;
                    } else if (posMsg.getPay_cion() >= this.totPrice) {
                        this.consecutiveNoNewCoinCount++;
                        this.waimaoSettlement.cashDialog.set_NoExit();
                    }
                    if (posMsg.getPay_cion() < this.totPrice || this.consecutiveNoNewCoinCount < 2) {
                        YanLongMDBUtil.getInstance().retryCount = 0;
                        YanLongMDBUtil.getInstance().statusResponseReceived = false;
                        YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.PAYMENT_STATUS);
                        return;
                    }
                }
            }
            if (posMsg.getPay_cion() < this.totPrice) {
                YanLongMDBUtil.getInstance().retryCount = 0;
                YanLongMDBUtil.getInstance().statusResponseReceived = false;
                YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.PAYMENT_STATUS);
            } else {
                YanLongMDBUtil.getInstance().send_ENABLE_DISABLE_FUNCTION(false, false, false, false);
                M801PayModel m = new M801PayModel();
                m.setCash_amount(posMsg.getPay_cion());
                m.setPay_code(posMsg.getPay_code());
                MdbPosCallBack.doPosSuccess(m);
            }
        }
    }

    public void dismiss() {
        WxPaySmallScanDialog.wxpay_retime_tv = null;
        clsMdbCashlessDeviceExitSessionPara para = new clsMdbCashlessDeviceExitSessionPara();
        para.setAddr(0);
        CvDrvBoard.getInstance().EF_CashlessExitSession(para);
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        MdbPosCallBack.setCallBack(null);
        Log.e(this.TAG, "dismiss");
    }

    public void getOrderAlipay(final boolean isClick, final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, String m) {
        this.m = m;
        if (getOrderModel.getOrder_id() > 0) {
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            if (data.size() > 0) {
                this.code = data.get(0).getCode();
            }
            String uri = DataUtil.getOrder(getOrderModel.getPay_host(), this.order_no, ConfigUtil.alipay_order_type);
            Log.e(this.TAG, uri);
            OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
            if (!YanLongMDBUtil.getInstance().isCpm_Pay_Post) {
                DataSql dataSql = new DataSql(this.context);
                String close_disCode = dataSql.getConfigValue(ConfigUtil.CLOSE_DISCOUNT_CODE, ConfigData.CONFIG_FALSE);
                String close_cash = dataSql.getConfigValue(ConfigUtil.CLOSE_CASH, ConfigData.CONFIG_TRUE);
                String close_vip = dataSql.getConfigValue(ConfigUtil.CLOSE_VIP, ConfigData.CONFIG_TRUE);
                dataSql.Close();
                if (!close_disCode.equals(ConfigData.CONFIG_TRUE) && (close_vip.equals(ConfigData.CONFIG_TRUE) || close_cash.equals(ConfigData.CONFIG_TRUE))) {
                    YanLongMDBUtil.getInstance().retryCount = 0;
                    YanLongMDBUtil.getInstance().statusResponseReceived = false;
                    YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.HARDWARE_CONFIGURATION);
                    YanLongMDBUtil.getInstance().isCpm_Pay_Post = true;
                }
                if (isClick && !YanLongMDBUtil.getInstance().isCpm_Pay_Post) {
                    YanLongMDBUtil.getInstance().retryCount = 0;
                    YanLongMDBUtil.getInstance().statusResponseReceived = false;
                    YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.HARDWARE_CONFIGURATION);
                    YanLongMDBUtil.getInstance().isCpm_Pay_Post = true;
                }
            }
            LogToFile.d(LogToFile.LOG_COM, "pos 已经创建过订单了:", "uri");
            return;
        }
        this.order_id = 0;
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                this.code = data.get(i).getCode();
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
        if (WaimaoV3Activity.instance != null) {
            WaimaoV3Activity.instance.showDialogLoading("");
        } else if (SmokeWaimaoV3Activity.instance != null) {
            SmokeWaimaoV3Activity.instance.showDialogLoading("");
        }
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.pay.PosPay.3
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
                    String rec_msg = jsonObject.toString();
                    Log.e(PosPay.this.TAG, rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:" + rec_msg, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(PosPay.this.context, msg);
                        return;
                    }
                    OrderNew.getInstance().qur_num = 0;
                    PosPay.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                    String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                    PosPay.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                    String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                    String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                    String uri2 = DataUtil.getOrder(pay_host, PosPay.this.order_no, ConfigUtil.alipay_order_type);
                    getOrderModel.setPay_url(pay_url);
                    getOrderModel.setOrder_id(PosPay.this.order_id);
                    getOrderModel.setOrder_no(PosPay.this.order_no);
                    getOrderModel.setOrder_amount(order_amount);
                    getOrderModel.setPay_host(pay_host);
                    Log.e(PosPay.this.TAG, uri2);
                    OrderNew.getInstance().startOrderTimer(PosPay.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                    if (!YanLongMDBUtil.getInstance().isCpm_Pay_Post) {
                        DataSql dataSql2 = new DataSql(PosPay.this.context);
                        String close_disCode2 = dataSql2.getConfigValue(ConfigUtil.CLOSE_DISCOUNT_CODE, ConfigData.CONFIG_FALSE);
                        String close_cash2 = dataSql2.getConfigValue(ConfigUtil.CLOSE_CASH, ConfigData.CONFIG_TRUE);
                        String close_vip2 = dataSql2.getConfigValue(ConfigUtil.CLOSE_VIP, ConfigData.CONFIG_TRUE);
                        dataSql2.Close();
                        if (!close_disCode2.equals(ConfigData.CONFIG_TRUE) && (close_vip2.equals(ConfigData.CONFIG_TRUE) || close_cash2.equals(ConfigData.CONFIG_TRUE))) {
                            YanLongMDBUtil.getInstance().retryCount = 0;
                            YanLongMDBUtil.getInstance().statusResponseReceived = false;
                            YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.HARDWARE_CONFIGURATION);
                            YanLongMDBUtil.getInstance().isCpm_Pay_Post = true;
                        }
                        if (isClick && !YanLongMDBUtil.getInstance().isCpm_Pay_Post) {
                            YanLongMDBUtil.getInstance().retryCount = 0;
                            YanLongMDBUtil.getInstance().statusResponseReceived = false;
                            YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.HARDWARE_CONFIGURATION);
                            YanLongMDBUtil.getInstance().isCpm_Pay_Post = true;
                        }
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
                LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:network error", "uri");
                ToastUtil.showToast(PosPay.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    public void yedPayAlipay(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, String m) {
        this.m = m;
        if (getOrderModel.getOrder_id() > 0) {
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            if (data.size() > 0) {
                this.code = data.get(0).getCode();
            }
            String uri = DataUtil.getOrder(getOrderModel.getPay_host(), this.order_no, ConfigUtil.alipay_order_type);
            Log.e(this.TAG, uri);
            OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
            Context context = this.context;
            if (context instanceof WaimaoV3Activity) {
                ((WaimaoV3Activity) context).waimaoSettlement.showYedPayDialog();
            }
            Log.e(this.TAG, "yedPayAlipay 已经创建过订单了:");
            LogToFile.d(LogToFile.LOG_COM, "yedPayAlipay 已经创建过订单了:", "uri");
            return;
        }
        String uri2 = this.TAG;
        Log.e(uri2, "yedPayAlipay 开始创建订单:");
        this.order_id = 0;
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                this.code = data.get(i).getCode();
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.pay.PosPay.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    Log.e(PosPay.this.TAG, "yedPayAlipay:" + rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "yedPayAlipay 创建订单:" + rec_msg, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(PosPay.this.context, msg);
                        return;
                    }
                    OrderNew.getInstance().qur_num = 0;
                    PosPay.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                    String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                    PosPay.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                    String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                    String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                    String uri3 = DataUtil.getOrder(pay_host, PosPay.this.order_no, ConfigUtil.alipay_order_type);
                    getOrderModel.setPay_url(pay_url);
                    getOrderModel.setOrder_id(PosPay.this.order_id);
                    getOrderModel.setOrder_no(PosPay.this.order_no);
                    getOrderModel.setOrder_amount(order_amount);
                    getOrderModel.setPay_host(pay_host);
                    if (PosPay.this.context instanceof WaimaoV3Activity) {
                        ((WaimaoV3Activity) PosPay.this.context).waimaoSettlement.showYedPayDialog();
                    }
                    Log.e(PosPay.this.TAG, uri3);
                    OrderNew.getInstance().startOrderTimer(PosPay.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:network error", "uri");
                ToastUtil.showToast(PosPay.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    public void flbPayAlipay(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, String m) {
        this.m = m;
        if (getOrderModel.getOrder_id() > 0) {
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            if (data.size() > 0) {
                this.code = data.get(0).getCode();
            }
            String uri = DataUtil.getOrder(getOrderModel.getPay_host(), this.order_no, ConfigUtil.alipay_order_type);
            Log.e(this.TAG, uri);
            OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
            Context context = this.context;
            if (context instanceof WaimaoV3Activity) {
                ((WaimaoV3Activity) context).waimaoSettlement.showFlbPayDialog();
            }
            Log.e(this.TAG, "yedPayAlipay 已经创建过订单了:");
            LogToFile.d(LogToFile.LOG_COM, "yedPayAlipay 已经创建过订单了:", "uri");
            return;
        }
        String uri2 = this.TAG;
        Log.e(uri2, "yedPayAlipay 开始创建订单:");
        this.order_id = 0;
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                this.code = data.get(i).getCode();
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.pay.PosPay.5
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    Log.e(PosPay.this.TAG, "yedPayAlipay:" + rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "yedPayAlipay 创建订单:" + rec_msg, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(PosPay.this.context, msg);
                        return;
                    }
                    OrderNew.getInstance().qur_num = 0;
                    PosPay.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                    String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                    PosPay.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                    String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                    String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                    String uri3 = DataUtil.getOrder(pay_host, PosPay.this.order_no, ConfigUtil.alipay_order_type);
                    getOrderModel.setPay_url(pay_url);
                    getOrderModel.setOrder_id(PosPay.this.order_id);
                    getOrderModel.setOrder_no(PosPay.this.order_no);
                    getOrderModel.setOrder_amount(order_amount);
                    getOrderModel.setPay_host(pay_host);
                    if (PosPay.this.context instanceof WaimaoV3Activity) {
                        ((WaimaoV3Activity) PosPay.this.context).waimaoSettlement.showFlbPayDialog();
                    }
                    Log.e(PosPay.this.TAG, uri3);
                    OrderNew.getInstance().startOrderTimer(PosPay.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:network error", "uri");
                ToastUtil.showToast(PosPay.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    private void doPosPay(final M801PayModel m801PayModel) throws JSONException {
        try {
            BigDecimal b3 = new BigDecimal(Double.toString(m801PayModel.getCash_amount()));
            BigDecimal b4 = new BigDecimal(Double.toString(this.totPrice));
            YanLongMDBUtil.getInstance().zero = b3.subtract(b4).doubleValue();
            YanLongMDBUtil.getInstance().zero_all = m801PayModel.getCash_amount();
            YanLongMDBUtil.getInstance().totPrice = this.totPrice;
        } catch (Exception e) {
            e.printStackTrace();
        }
        LogToFile.d(LogToFile.LOG_COM, "发起doCashPay,金额:" + YanLongMDBUtil.getInstance().zero + ",all:" + YanLongMDBUtil.getInstance().zero_all, "uri");
        if (TextUtils.isEmpty(this.order_no)) {
            ToastUtil.showToast(this.context, "Failed to create order");
            return;
        }
        int cash = (int) (m801PayModel.getCash_amount() * 100.0d);
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.order_no);
            boot.put("pay_code", m801PayModel.getPay_code());
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            boot.put("cash_amount", cash);
            Context context = this.context;
            if (context instanceof WaimaoV3Activity) {
                ((WaimaoV3Activity) context).waimaoSettlement.payBean.setOrder_no(this.order_no);
                ((WaimaoV3Activity) this.context).waimaoSettlement.payBean.setPay_code(m801PayModel.getPay_code());
                ((WaimaoV3Activity) this.context).waimaoSettlement.payBean.setCash_amount(cash);
                ((WaimaoV3Activity) this.context).waimaoSettlement.payBean.setCard_no("");
                ((WaimaoV3Activity) this.context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
            }
        } catch (JSONException e2) {
            e2.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(this.TAG, body_msg);
        Log.i("net test", "doPosPay body_msg:" + body_msg);
        Log.i("net test", "doPosPay url:" + UrlConfig.PAY_URL + "/payment/doPay");
        StringBuilder sb = new StringBuilder();
        sb.append("doCashPay数据:");
        sb.append(body_msg);
        LogToFile.d(LogToFile.LOG_COM, sb.toString(), "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.pay.PosPay.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                Log.i("net test", "doPosPay onResponse");
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(PosPay.this.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(PosPay.this.context, msg);
                    } else {
                        OrderNew.getInstance().stopOrderTimer();
                        CashCallBack.pay(m801PayModel.getPay_code());
                    }
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (PosPay.this.context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) PosPay.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
            }
        });
    }
}
