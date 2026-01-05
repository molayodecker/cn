package en.openvem.standardv2.module.waimaov3_smoke.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnTouch;
import co.intella.scan2pay.Utility;
import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.IntellaConfig;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.dialog.WxPaySmallScanDialog;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.io.InputStream;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmokePayMentDialog extends Dialog implements View.OnClickListener {
    private String TAG;
    private String body;
    private Context context;
    private TextView credit_price;
    private TextView credit_price_he;
    private Handler handler;
    private double minPos;
    private int order_id;
    private String order_no;
    private boolean payComplete;

    @BindView(R.id.pay_loading)
    LottieAnimationView pay_loading;
    private ConstraintLayout pos_pay_loading;
    private TextView pos_price;
    private TextView pos_price_he;
    private TextView pos_tv_msg;
    private boolean signOn;
    private double totPrice;

    @BindView(R.id.youyoucard_confirm)
    TextView youyoucard_confirm;

    public SmokePayMentDialog(Context context) throws IOException {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.minPos = -1.0d;
        this.order_id = 0;
        this.order_no = "";
        this.body = "";
        this.payComplete = false;
        this.context = context;
        initView();
    }

    public void initData(String totalPrice) {
        WxPaySmallScanDialog.wxpay_retime_tv = (TextView) findViewById(R.id.pos_retime_tv);
        this.totPrice = Double.parseDouble(totalPrice);
        this.pos_price.setText(ConfigUtil.currency + totalPrice);
        this.pos_price_he.setText(ConfigUtil.currency + totalPrice);
        this.pos_tv_msg.setText(this.context.getResources().getString(R.string.pos_wait));
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    private void initView() throws IOException {
        setContentView(R.layout.smoke_dialog_pos_pay);
        ButterKnife.bind(this);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        ImageView pos_close_image = (ImageView) findViewById(R.id.pos_close_image);
        pos_close_image.setOnClickListener(this);
        TextView textView = (TextView) findViewById(R.id.pos_tv_msg);
        this.pos_tv_msg = textView;
        textView.setText(Language.getProperties_3("pos_wait_" + ConfigUtil.select_Language));
        this.pos_tv_msg.setOnClickListener(this);
        TextView pos_retime_left = (TextView) findViewById(R.id.pos_retime_left);
        pos_retime_left.setText(Language.getProperties_3("please_pay_" + ConfigUtil.select_Language));
        TextView pos_retime_right = (TextView) findViewById(R.id.pos_retime_right);
        pos_retime_right.setText(Language.getProperties_3("pay_second_" + ConfigUtil.select_Language));
        TextView credit_msg = (TextView) findViewById(R.id.credit_msg);
        StringBuilder sb = new StringBuilder();
        sb.append(Language.getProperties_3("cash_" + ConfigUtil.select_Language));
        sb.append(":");
        String cr_m = sb.toString();
        TextView credit_msg_he = (TextView) findViewById(R.id.credit_msg_he);
        this.credit_price_he = (TextView) findViewById(R.id.credit_price_he);
        TextView pos_msg = (TextView) findViewById(R.id.pos_msg);
        String ps_m = Language.getProperties_3("price_" + ConfigUtil.select_Language);
        TextView pos_msg_he = (TextView) findViewById(R.id.pos_msg_he);
        TextView pos_pay_loading_tv = (TextView) findViewById(R.id.pos_pay_loading_tv);
        pos_pay_loading_tv.setText(Language.getProperties_3("pay_payment_" + ConfigUtil.select_Language));
        this.pos_price = (TextView) findViewById(R.id.pos_price);
        this.pos_price_he = (TextView) findViewById(R.id.pos_price_he);
        this.credit_price = (TextView) findViewById(R.id.credit_price);
        this.pos_pay_loading = (ConstraintLayout) findViewById(R.id.pos_pay_loading);
        if (ConfigUtil.select_Language != null && ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_HE)) {
            credit_msg_he.setText(cr_m);
            credit_msg.setText("");
            this.credit_price.setText("");
            this.credit_price_he.setText(ConfigUtil.currency + "0.0");
            pos_msg.setText("");
            pos_msg_he.setText(ps_m);
            this.pos_price.setVisibility(4);
            this.pos_price_he.setVisibility(0);
        } else {
            credit_msg.setText(cr_m);
            this.credit_price.setText(ConfigUtil.currency + "0.0");
            this.credit_price_he.setText("");
            credit_msg_he.setText("");
            pos_msg.setText(ps_m);
            pos_msg_he.setText("");
            this.pos_price.setVisibility(0);
            this.pos_price_he.setVisibility(4);
        }
        this.handler = new Handler(Looper.getMainLooper());
        this.youyoucard_confirm.setOnClickListener(this);
        this.youyoucard_confirm.setText(Language.getProperties_3("pay_confirm_" + ConfigUtil.select_Language));
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.pos_close_image /* 2131297165 */:
                dismiss();
                break;
            case R.id.youyoucard_confirm /* 2131297856 */:
                new TestEZCPayment().start();
                break;
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        this.pay_loading.cancelAnimation();
        WxPaySmallScanDialog.wxpay_retime_tv = null;
        Log.e(this.TAG, "dismiss");
    }

    private void showLoading() {
        this.youyoucard_confirm.setVisibility(8);
        this.pos_pay_loading.setVisibility(0);
        this.pos_tv_msg.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideLoading() {
        this.pos_pay_loading.setVisibility(4);
        this.pos_tv_msg.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showConfirm() {
        this.youyoucard_confirm.setVisibility(0);
    }

    public void getOrderAlipay(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart) {
        this.signOn = false;
        this.payComplete = false;
        showLoading();
        if (data.size() > 0) {
            this.body = data.get(0).getGoods_name();
        }
        if (getOrderModel.getOrder_id() > 0) {
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            new TestEZCSignOn().start();
            Log.d(this.TAG, "PayMent 已经创建过订单了uri,order_id:" + this.order_id + ",order_no:" + this.order_no);
            LogToFile.d(LogToFile.LOG_COM, "PayMent 已经创建过订单了:", "uri");
            return;
        }
        this.order_id = 0;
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePayMentDialog.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    Log.e(SmokePayMentDialog.this.TAG, rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "PayMent 创建订单:" + rec_msg, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(SmokePayMentDialog.this.context, msg);
                    } else {
                        OrderNew.getInstance().qur_num = 0;
                        SmokePayMentDialog.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                        String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                        SmokePayMentDialog.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                        String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                        String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                        String uri = DataUtil.getOrder(pay_host, SmokePayMentDialog.this.order_no, ConfigUtil.alipay_order_type);
                        getOrderModel.setPay_url(pay_url);
                        getOrderModel.setOrder_id(SmokePayMentDialog.this.order_id);
                        getOrderModel.setOrder_no(SmokePayMentDialog.this.order_no);
                        getOrderModel.setOrder_amount(order_amount);
                        getOrderModel.setPay_host(pay_host);
                        Log.e(SmokePayMentDialog.this.TAG, uri);
                        new TestEZCSignOn().start();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:network error", "uri");
                ToastUtil.showToast(SmokePayMentDialog.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    private class TestEZCSignOn extends Thread {

        class Scan2PayResponseHeader {
            String MchId;
            String ResponseTime;
            String ServiceType;
            String StatusCode;
            String StatusDesc;

            Scan2PayResponseHeader() {
            }
        }

        private TestEZCSignOn() {
        }

        class OLPayData {
            String urlToken;

            OLPayData() {
            }
        }

        class OLPayResponse {
            TestEZCPayment.OLPayData Data;
            TestEZCPayment.Scan2PayResponseHeader Header;

            OLPayResponse() {
            }
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws Resources.NotFoundException, NoSuchAlgorithmException, IOException {
            String data;
            Log.e(SmokePayMentDialog.this.TAG, "requesMap: start");
            DataSql dataSql = new DataSql(SmokePayMentDialog.this.context);
            String DeviceId = IntellaConfig.INTELLA_DEVICE_ID;
            String DeviceId2 = dataSql.getConfigValue(ConfigUtil.SQL_INTELLA_MACHINE_NO, IntellaConfig.INTELLA_DEVICE_ID);
            String account = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, IntellaConfig.INTELLA_ACCOUNT);
            String password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, IntellaConfig.INTELLA_DEAL_PASSWORD);
            dataSql.Close();
            String trade_key = IntellaConfig.getSHA256(password);
            String dateString = DateFormat.format("yyyyMMddhhmmss", new Date()).toString();
            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("Method", "31800");
            requestMap.put("ServiceType", "SignOn");
            requestMap.put("MchId", account);
            requestMap.put("TradeKey", trade_key);
            requestMap.put("CreateTime", dateString);
            if (!TextUtils.isEmpty(DeviceId2)) {
                DeviceId = DeviceId2;
            }
            requestMap.put("DeviceId", DeviceId);
            requestMap.put("Retry", ConfigUtil.WX_FACE_YONG_UNKNOW);
            Log.e(SmokePayMentDialog.this.TAG, "requesMap:" + requestMap.toString());
            LogToFile.d(LogToFile.LOG_COM, "TestEZCSignOn:" + requestMap.toString(), "uri");
            try {
                InputStream rsaPubKeyStream = SmokePayMentDialog.this.context.getResources().openRawResource(R.raw.stage_pub);
                try {
                    data = Utility.doRequest(IntellaConfig.INTELLA_URL, rsaPubKeyStream, requestMap);
                    if (rsaPubKeyStream != null) {
                        rsaPubKeyStream.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                data = "";
            }
            Log.e(SmokePayMentDialog.this.TAG, "TestEZCSignOn:" + data);
            LogToFile.d(LogToFile.LOG_COM, "TestEZCSignOn 返回:" + data, "uri");
            Gson gson = new GsonBuilder().create();
            final TestEZCPayment.OLPayResponse olpayRsp = (TestEZCPayment.OLPayResponse) gson.fromJson(data, TestEZCPayment.OLPayResponse.class);
            if (!olpayRsp.Header.StatusCode.equals("0000")) {
                SmokePayMentDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePayMentDialog.TestEZCSignOn.3
                    @Override // java.lang.Runnable
                    public void run() {
                        SmokePayMentDialog.this.pos_tv_msg.setText(olpayRsp.Header.StatusDesc);
                        SmokePayMentDialog.this.hideLoading();
                    }
                });
            } else if (olpayRsp.Data.ErrorCode.equals("000000")) {
                SmokePayMentDialog.this.signOn = true;
                SmokePayMentDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePayMentDialog.TestEZCSignOn.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SmokePayMentDialog.this.pos_tv_msg.setText(olpayRsp.Data.Message);
                        SmokePayMentDialog.this.hideLoading();
                        SmokePayMentDialog.this.showConfirm();
                    }
                });
            } else {
                SmokePayMentDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePayMentDialog.TestEZCSignOn.2
                    @Override // java.lang.Runnable
                    public void run() {
                        SmokePayMentDialog.this.pos_tv_msg.setText(olpayRsp.Data.Message);
                        SmokePayMentDialog.this.hideLoading();
                    }
                });
            }
        }
    }

    private class TestEZCPayment extends Thread {

        class Scan2PayResponseHeader {
            String MchId;
            String ResponseTime;
            String ServiceType;
            String StatusCode;
            String StatusDesc;

            Scan2PayResponseHeader() {
            }
        }

        private TestEZCPayment() {
        }

        class OLPayData {
            String ErrorCode;
            String Message;

            OLPayData() {
            }
        }

        class OLPayResponse {
            OLPayData Data;
            Scan2PayResponseHeader Header;

            OLPayResponse() {
            }
        }

        /* JADX WARN: Removed duplicated region for block: B:39:0x01a5 A[Catch: Exception -> 0x01c6, TryCatch #4 {Exception -> 0x01c6, blocks: (B:6:0x0040, B:10:0x009f, B:37:0x015a, B:39:0x01a5, B:40:0x01b7, B:36:0x0152), top: B:53:0x0040 }] */
        /* JADX WARN: Removed duplicated region for block: B:40:0x01b7 A[Catch: Exception -> 0x01c6, TRY_LEAVE, TryCatch #4 {Exception -> 0x01c6, blocks: (B:6:0x0040, B:10:0x009f, B:37:0x015a, B:39:0x01a5, B:40:0x01b7, B:36:0x0152), top: B:53:0x0040 }] */
        @Override // java.lang.Thread, java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public void run() throws android.content.res.Resources.NotFoundException, java.io.IOException {
            /*
                Method dump skipped, instructions count: 465
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePayMentDialog.TestEZCPayment.run():void");
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @OnTouch({R.id.youyoucard_confirm})
    public boolean onTouch(View v, MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                scaleView(true, 1.3f, v);
                return false;
            case 1:
                scaleView(true, 1.0f, v);
                return false;
            case 2:
            default:
                return false;
        }
    }

    public static void scaleView(boolean zoomOut, float ratio, View... views) {
        for (View view : views) {
            if (zoomOut) {
                view.setScaleX(ratio);
                view.setScaleY(ratio);
            } else {
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doPosPay() throws JSONException {
        LogToFile.d(LogToFile.LOG_COM, "发起doCashPay:", "uri");
        if (TextUtils.isEmpty(this.order_no)) {
            ToastUtil.showToast(this.context, "Failed to create order");
            return;
        }
        int cash = (int) (this.totPrice * 100.0d);
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.order_no);
            boot.put("pay_code", ConfigUtil.pay_code_scan2pay);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            boot.put("cash_amount", cash);
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean.setOrder_no(this.order_no);
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setPay_code(ConfigUtil.pay_code_scan2pay);
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setCash_amount(cash);
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setCard_no("");
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(this.TAG, body_msg);
        LogToFile.d(LogToFile.LOG_COM, "doCashPay数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePayMentDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(SmokePayMentDialog.this.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (SmokePayMentDialog.this.context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) SmokePayMentDialog.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
                Log.e(SmokePayMentDialog.this.TAG, "network_error_" + ConfigUtil.select_Language);
            }
        });
    }
}
