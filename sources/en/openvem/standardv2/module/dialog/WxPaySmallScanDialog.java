package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.core.app.NotificationCompat;
import co.intella.scan2pay.Utility;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.zxing.MultiFormatWriter;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.IntellaConfig;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CashCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv2.widget.SWImageView;
import en.openvem.standardv3.R;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class WxPaySmallScanDialog extends Dialog implements View.OnClickListener {
    public static TextView wxpay_retime_tv;
    private final int QRCODE_EXPIRE_TIME;
    private String TAG;
    private final int TIMEOUT_OLPAY_WAITING;
    private Bitmap bitmap;
    private String body;
    private Context context;
    private Handler handler;
    private boolean intella_select;
    private int order_id;
    private String order_no;
    private ImageView scan2pay;
    private SWImageView small_account_alipay;
    private TextView small_account_error;
    private View small_account_loading;
    private ImageView weixin;
    private ImageView zhifubao;

    public WxPaySmallScanDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.body = "";
        this.intella_select = false;
        this.QRCODE_EXPIRE_TIME = 90;
        this.TIMEOUT_OLPAY_WAITING = 120;
        this.context = context;
        initView();
    }

    public void initData(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, String total_price) throws JSONException, UnsupportedEncodingException {
        wxpay_retime_tv = (TextView) findViewById(R.id.wxpay_retime_tv);
        showProgressSpinner();
        if (data.size() > 0) {
            this.body = data.get(0).getGoods_name();
        }
        if (getOrderModel.getOrder_id() > 0) {
            if (getOrderModel.getCreate_way().equals(ConfigUtil.PAY_INTELLA_OLPAY)) {
                this.weixin.setVisibility(8);
                this.zhifubao.setVisibility(8);
                this.scan2pay.setVisibility(0);
                if (TextUtils.isEmpty(getOrderModel.getOlay_url())) {
                    createOrderInterall(getOrderModel, total_price);
                    return;
                }
                ShowQRCode(getOrderModel, getOrderModel.getOlay_url());
                new Thread(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.1
                    @Override // java.lang.Runnable
                    public void run() throws InterruptedException {
                        try {
                            WxPaySmallScanDialog.this.intella_select = false;
                            int timeoutCounter = 0;
                            int resultCode = -1;
                            while (!WxPaySmallScanDialog.this.intella_select) {
                                int iGetOrderStatus = WxPaySmallScanDialog.this.GetOrderStatus(getOrderModel.getOrder_no());
                                resultCode = iGetOrderStatus;
                                if (-1 != iGetOrderStatus) {
                                    break;
                                }
                                Thread.sleep(1000L);
                                timeoutCounter++;
                                if (timeoutCounter > 120) {
                                    break;
                                }
                                final String remindingSecs = String.format("Countdown: %d secs", Integer.valueOf(120 - timeoutCounter));
                                WxPaySmallScanDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        Log.e(WxPaySmallScanDialog.this.TAG, remindingSecs);
                                    }
                                });
                            }
                            if (resultCode == 0) {
                                OrderNew.getInstance().stopOrderTimer();
                                CashCallBack.pay();
                                ConfigUtil.order_satus = ConfigUtil.PAY_INTELLA_OLPAY;
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();
                Log.e(this.TAG, "PAY_INTELLA_OLPAY");
                return;
            }
            this.weixin.setVisibility(0);
            this.zhifubao.setVisibility(0);
            this.scan2pay.setVisibility(8);
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            Bitmap bitmap = this.bitmap;
            if (bitmap != null && !bitmap.isRecycled()) {
                this.bitmap.recycle();
                this.bitmap = null;
            }
            Bitmap bitmapGenerateBitmap = BitUtil.generateBitmap(getOrderModel.getPay_url(), 600, 600);
            this.bitmap = bitmapGenerateBitmap;
            setAlipayBitmap(bitmapGenerateBitmap);
            OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
            LogToFile.d(LogToFile.LOG_COM, "qr 已经创建过订单了:", "uri");
            Log.e(this.TAG, "ORDER_PAY_STATUS");
            return;
        }
        getOrderAlipay(getOrderModel, data, is_cart, total_price);
        if (getOrderModel.getCreate_way().equals(ConfigUtil.PAY_INTELLA_OLPAY)) {
            this.weixin.setVisibility(8);
            this.zhifubao.setVisibility(8);
            this.scan2pay.setVisibility(0);
        } else {
            this.weixin.setVisibility(0);
            this.zhifubao.setVisibility(0);
            this.scan2pay.setVisibility(8);
        }
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    private void initView() {
        setContentView(R.layout.dialog_wxpay_scan);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        ImageView wxpay_close_image = (ImageView) findViewById(R.id.wxpay_close_image);
        wxpay_close_image.setOnClickListener(this);
        TextView wxpay_retime_left = (TextView) findViewById(R.id.wxpay_retime_left);
        wxpay_retime_left.setText(Language.getProperties_3("please_pay_" + ConfigUtil.select_Language));
        TextView wxpay_retime_right = (TextView) findViewById(R.id.wxpay_retime_right);
        wxpay_retime_right.setText(Language.getProperties_3("pay_second_" + ConfigUtil.select_Language));
        TextView account_scan_pay = (TextView) findViewById(R.id.account_scan_pay);
        account_scan_pay.setText(Language.getProperties_3("scan_pay_" + ConfigUtil.select_Language));
        this.small_account_loading = findViewById(R.id.small_account_loading);
        this.small_account_error = (TextView) findViewById(R.id.small_account_error);
        this.small_account_alipay = (SWImageView) findViewById(R.id.small_account_alipay);
        this.zhifubao = (ImageView) findViewById(R.id.zhifubao);
        this.weixin = (ImageView) findViewById(R.id.weixin);
        this.scan2pay = (ImageView) findViewById(R.id.scan2pay);
        this.handler = new Handler(Looper.getMainLooper());
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.wxpay_close_image /* 2131297831 */:
                dismiss();
                this.intella_select = true;
                break;
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Bitmap bitmap = this.bitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.bitmap.recycle();
            this.bitmap = null;
        }
        this.intella_select = true;
        wxpay_retime_tv = null;
        Log.e(this.TAG, "dismiss");
    }

    private void getOrderAlipay(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, final String total_price) throws JSONException {
        if (data == null) {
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
        Log.d(this.TAG, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    Log.e(WxPaySmallScanDialog.this.TAG, rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "qr 创建过订单:" + rec_msg, "uri");
                    if (code != 1) {
                        WxPaySmallScanDialog.this.setAlipayError(msg);
                        return;
                    }
                    OrderNew.getInstance().qur_num = 0;
                    WxPaySmallScanDialog.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                    String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                    WxPaySmallScanDialog.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                    String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                    String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                    getOrderModel.setPay_url(pay_url);
                    getOrderModel.setOrder_id(WxPaySmallScanDialog.this.order_id);
                    getOrderModel.setOrder_no(WxPaySmallScanDialog.this.order_no);
                    getOrderModel.setOrder_amount(order_amount);
                    getOrderModel.setPay_host(pay_host);
                    Log.e(WxPaySmallScanDialog.this.TAG, pay_url);
                    if (getOrderModel.getCreate_way().equals(ConfigUtil.PAY_INTELLA_OLPAY)) {
                        WxPaySmallScanDialog.this.createOrderInterall(getOrderModel, total_price);
                    } else {
                        if (WxPaySmallScanDialog.this.bitmap != null && !WxPaySmallScanDialog.this.bitmap.isRecycled()) {
                            WxPaySmallScanDialog.this.bitmap.recycle();
                            WxPaySmallScanDialog.this.bitmap = null;
                        }
                        WxPaySmallScanDialog.this.bitmap = BitUtil.generateBitmap(pay_url, 600, 600);
                        WxPaySmallScanDialog wxPaySmallScanDialog = WxPaySmallScanDialog.this;
                        wxPaySmallScanDialog.setAlipayBitmap(wxPaySmallScanDialog.bitmap);
                        OrderNew.getInstance().startOrderTimer(WxPaySmallScanDialog.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "qr 创建过订单:network error", "uri");
                WxPaySmallScanDialog.this.setAlipayError(Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createOrderInterall(final GetOrderModel getOrderModel, String total_price) {
        TestOLPay myTask = new TestOLPay(getOrderModel, total_price);
        myTask.start();
    }

    private void cancelOrder() throws JSONException {
        if (this.order_id <= 0) {
            return;
        }
        JSONObject boot = new JSONObject();
        Log.e(this.TAG, "cancelOrder");
        try {
            boot.put("order_id", this.order_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.e(this.TAG, boot.toString());
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CANCEL_ORDER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(WxPaySmallScanDialog.this.TAG, jsonObject.toString());
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAlipayBitmap(Bitmap bitmap) {
        this.small_account_loading.setVisibility(8);
        this.small_account_error.setVisibility(8);
        this.small_account_alipay.setVisibility(0);
        this.small_account_alipay.setImageBitmap(bitmap);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAlipayError(String msg) {
        this.small_account_loading.setVisibility(8);
        this.small_account_error.setVisibility(0);
        this.small_account_error.setText(msg);
        this.small_account_alipay.setVisibility(8);
    }

    private void showProgressSpinner() {
        this.small_account_loading.setVisibility(0);
        this.small_account_alipay.setVisibility(8);
        this.small_account_error.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:8:0x00bf  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public int GetOrderStatus(java.lang.String r17) throws android.content.res.Resources.NotFoundException, java.security.NoSuchAlgorithmException, java.io.IOException {
        /*
            r16 = this;
            r1 = r16
            java.util.HashMap r0 = new java.util.HashMap
            r0.<init>()
            r2 = r0
            java.util.Date r0 = new java.util.Date
            r0.<init>()
            java.lang.String r3 = "yyyyMMddhhmmss"
            java.lang.CharSequence r0 = android.text.format.DateFormat.format(r3, r0)
            java.lang.String r3 = r0.toString()
            java.lang.String r0 = "Method"
            java.lang.String r4 = "00000"
            r2.put(r0, r4)
            java.lang.String r0 = "ServiceType"
            java.lang.String r4 = "SingleOrderQuery"
            r2.put(r0, r4)
            en.openvem.standardv2.module.mysqlite.installdata.DataSql r0 = new en.openvem.standardv2.module.mysqlite.installdata.DataSql
            android.content.Context r4 = r1.context
            r0.<init>(r4)
            r4 = r0
            java.lang.String r0 = "intella_account"
            java.lang.String r5 = "S2PT90000"
            java.lang.String r5 = r4.getConfigValue(r0, r5)
            java.lang.String r0 = "intella_deal_password"
            java.lang.String r6 = "9000"
            java.lang.String r6 = r4.getConfigValue(r0, r6)
            r4.Close()
            java.lang.String r7 = en.openvem.standardv2.config.IntellaConfig.getSHA256(r6)
            java.lang.String r0 = "MchId"
            r2.put(r0, r5)
            java.lang.String r0 = "TradeKey"
            r2.put(r0, r7)
            java.lang.String r0 = "DeviceInfo"
            java.lang.String r8 = "skb0001"
            r2.put(r0, r8)
            java.lang.String r0 = "CreateTime"
            r2.put(r0, r3)
            java.lang.String r0 = "StoreOrderNo"
            r8 = r17
            r2.put(r0, r8)
            java.lang.String r0 = r1.TAG
            java.lang.StringBuilder r9 = new java.lang.StringBuilder
            r9.<init>()
            java.lang.String r10 = "GetOrderStatus:"
            r9.append(r10)
            java.lang.String r11 = r2.toString()
            r9.append(r11)
            java.lang.String r9 = r9.toString()
            android.util.Log.e(r0, r9)
            r9 = -1
            android.content.Context r0 = r1.context     // Catch: java.lang.Exception -> Ldf
            android.content.res.Resources r0 = r0.getResources()     // Catch: java.lang.Exception -> Ldf
            r11 = 2131623936(0x7f0e0000, float:1.8875038E38)
            java.io.InputStream r0 = r0.openRawResource(r11)     // Catch: java.lang.Exception -> Ldf
            r11 = r0
            java.lang.String r0 = "https://a.intella.co/allpaypass/api/general"
            java.lang.String r0 = co.intella.scan2pay.Utility.doRequest(r0, r11, r2)     // Catch: java.lang.Throwable -> Ld1
            java.lang.String r12 = r1.TAG     // Catch: java.lang.Throwable -> Ld1
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> Ld1
            r13.<init>()     // Catch: java.lang.Throwable -> Ld1
            r13.append(r10)     // Catch: java.lang.Throwable -> Ld1
            r13.append(r0)     // Catch: java.lang.Throwable -> Ld1
            java.lang.String r10 = r13.toString()     // Catch: java.lang.Throwable -> Ld1
            android.util.Log.e(r12, r10)     // Catch: java.lang.Throwable -> Ld1
            com.google.gson.GsonBuilder r10 = new com.google.gson.GsonBuilder     // Catch: java.lang.Throwable -> Ld1
            r10.<init>()     // Catch: java.lang.Throwable -> Ld1
            com.google.gson.Gson r10 = r10.create()     // Catch: java.lang.Throwable -> Ld1
            java.lang.Class<en.openvem.standardv2.module.dialog.WxPaySmallScanDialog$TestOLPay$SingleOrderQueryResponse> r12 = en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.TestOLPay.SingleOrderQueryResponse.class
            java.lang.Object r12 = r10.fromJson(r0, r12)     // Catch: java.lang.Throwable -> Ld1
            en.openvem.standardv2.module.dialog.WxPaySmallScanDialog$TestOLPay$SingleOrderQueryResponse r12 = (en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.TestOLPay.SingleOrderQueryResponse) r12     // Catch: java.lang.Throwable -> Ld1
            en.openvem.standardv2.module.dialog.WxPaySmallScanDialog$TestOLPay$SingleOrderQueryData r13 = r12.Data     // Catch: java.lang.Throwable -> Ld1
            java.lang.String r13 = r13.OrderStatus     // Catch: java.lang.Throwable -> Ld1
            int r13 = java.lang.Integer.parseInt(r13)     // Catch: java.lang.Throwable -> Ld1
            r15 = 1
            if (r13 != r15) goto Lc1
        Lbf:
            r14 = 0
            goto Lcb
        Lc1:
            r14 = 2
            if (r13 != r14) goto Lc6
            r14 = 1
            goto Lcb
        Lc6:
            r14 = 3
            if (r13 != r14) goto Lca
            goto Lbf
        Lca:
            r14 = -1
        Lcb:
            if (r11 == 0) goto Ld0
            r11.close()     // Catch: java.lang.Exception -> Ldf
        Ld0:
            return r14
        Ld1:
            r0 = move-exception
            r10 = r0
            if (r11 == 0) goto Lde
            r11.close()     // Catch: java.lang.Throwable -> Ld9
            goto Lde
        Ld9:
            r0 = move-exception
            r12 = r0
            r10.addSuppressed(r12)     // Catch: java.lang.Exception -> Ldf
        Lde:
            throw r10     // Catch: java.lang.Exception -> Ldf
        Ldf:
            r0 = move-exception
            return r9
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.GetOrderStatus(java.lang.String):int");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ShowQRCode(GetOrderModel getOrderModel, final String url) {
        getOrderModel.setOlay_url(url);
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.4
            @Override // java.lang.Runnable
            public void run() {
                new MultiFormatWriter();
                try {
                    if (WxPaySmallScanDialog.this.bitmap != null && !WxPaySmallScanDialog.this.bitmap.isRecycled()) {
                        WxPaySmallScanDialog.this.bitmap.recycle();
                        WxPaySmallScanDialog.this.bitmap = null;
                    }
                    WxPaySmallScanDialog.this.bitmap = BitUtil.generateBitmap(url, 600, 600);
                    WxPaySmallScanDialog wxPaySmallScanDialog = WxPaySmallScanDialog.this;
                    wxPaySmallScanDialog.setAlipayBitmap(wxPaySmallScanDialog.bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private class TestOLPay extends Thread {
        private GetOrderModel getOrderModel;
        private String total_price;

        public TestOLPay(GetOrderModel getOrderModel, String total_price) {
            this.getOrderModel = getOrderModel;
            this.total_price = total_price;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws Throwable {
            Throwable th;
            Map<String, String> requestMap = new HashMap<>();
            Calendar calendar = Calendar.getInstance();
            String dateString = DateFormat.format("yyyyMMddHHmmss", calendar.getTime()).toString();
            DataSql dataSql = new DataSql(WxPaySmallScanDialog.this.context);
            String account = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, IntellaConfig.INTELLA_ACCOUNT);
            String password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, IntellaConfig.INTELLA_DEAL_PASSWORD);
            dataSql.Close();
            String trade_key = IntellaConfig.getSHA256(password);
            requestMap.put("Method", "00000");
            requestMap.put("ServiceType", ConfigUtil.PAY_INTELLA_OLPAY);
            requestMap.put("MchId", account);
            requestMap.put("TradeKey", trade_key);
            requestMap.put("DeviceInfo", "skb0001");
            requestMap.put("CreateTime", dateString);
            requestMap.put("StoreOrderNo", this.getOrderModel.getOrder_no());
            requestMap.put("Body", WxPaySmallScanDialog.this.body);
            requestMap.put("TotalFee", this.total_price);
            calendar.add(13, 90);
            String expireDateString = DateFormat.format("yyyyMMddHHmmss", calendar.getTime()).toString();
            requestMap.put("TimeExpire", expireDateString);
            try {
                InputStream rsaPubKeyStream = WxPaySmallScanDialog.this.context.getResources().openRawResource(R.raw.stage_pub);
                try {
                    try {
                        String response = Utility.doRequest(IntellaConfig.INTELLA_URL, rsaPubKeyStream, requestMap);
                        Log.e(WxPaySmallScanDialog.this.TAG, "TestOLPay:" + response);
                        Gson gson = new GsonBuilder().create();
                        final OLPayResponse olpayRsp = (OLPayResponse) gson.fromJson(response, OLPayResponse.class);
                        if (olpayRsp.Header.StatusCode.equals("0000")) {
                            WxPaySmallScanDialog.this.ShowQRCode(this.getOrderModel, olpayRsp.Data.urlToken);
                            Thread.sleep(DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS);
                            int resultCode = -1;
                            int timeoutCounter = 0;
                            WxPaySmallScanDialog.this.intella_select = false;
                            while (!WxPaySmallScanDialog.this.intella_select) {
                                int iGetOrderStatus = WxPaySmallScanDialog.this.GetOrderStatus(this.getOrderModel.getOrder_no());
                                resultCode = iGetOrderStatus;
                                if (-1 != iGetOrderStatus) {
                                    break;
                                }
                                Thread.sleep(1000L);
                                int timeoutCounter2 = timeoutCounter + 1;
                                if (timeoutCounter2 > 120) {
                                    break;
                                }
                                Map<String, String> requestMap2 = requestMap;
                                try {
                                    final String remindingSecs = String.format("Countdown: %d secs", Integer.valueOf(120 - timeoutCounter2));
                                    timeoutCounter = timeoutCounter2;
                                    WxPaySmallScanDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.TestOLPay.2
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            Log.e(WxPaySmallScanDialog.this.TAG, remindingSecs);
                                        }
                                    });
                                    requestMap = requestMap2;
                                } catch (Throwable th2) {
                                    th = th2;
                                }
                            }
                            if (resultCode == 0) {
                                OrderNew.getInstance().stopOrderTimer();
                                CashCallBack.pay();
                                WxPaySmallScanDialog.this.doPosPay(this.total_price);
                                ConfigUtil.order_satus = ConfigUtil.PAY_INTELLA_OLPAY;
                            }
                            olpayRsp.Header.StatusDesc = resultCode == 0 ? "Trade Succeeded" : resultCode == 1 ? "Trade Failed" : "Trade TimeOut";
                            WxPaySmallScanDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.TestOLPay.3
                                @Override // java.lang.Runnable
                                public void run() {
                                    WxPaySmallScanDialog.this.setAlipayError(olpayRsp.Header.StatusDesc);
                                }
                            });
                            if (rsaPubKeyStream != null) {
                                rsaPubKeyStream.close();
                                return;
                            }
                            return;
                        }
                        try {
                            WxPaySmallScanDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.TestOLPay.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    WxPaySmallScanDialog.this.setAlipayError(olpayRsp.Header.StatusDesc);
                                }
                            });
                            if (rsaPubKeyStream != null) {
                                try {
                                    rsaPubKeyStream.close();
                                    return;
                                } catch (Exception e) {
                                    e = e;
                                    WxPaySmallScanDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.TestOLPay.4
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            WxPaySmallScanDialog.this.setAlipayError(e.getMessage());
                                        }
                                    });
                                    return;
                                }
                            }
                            return;
                        } catch (Throwable th3) {
                            th = th3;
                        }
                    } catch (Exception e2) {
                        e = e2;
                    }
                } catch (Throwable th4) {
                    th = th4;
                }
                if (rsaPubKeyStream == null) {
                    throw th;
                }
                try {
                    rsaPubKeyStream.close();
                    throw th;
                } catch (Throwable th5) {
                    th.addSuppressed(th5);
                    throw th;
                }
            } catch (Exception e3) {
                e = e3;
            }
        }

        class Scan2PayResponseHeader {
            String MchId;
            String ResponseTime;
            String ServiceType;
            String StatusCode;
            String StatusDesc;

            Scan2PayResponseHeader() {
            }
        }

        class OLPayData {
            String urlToken;

            OLPayData() {
            }
        }

        class OLPayResponse {
            OLPayData Data;
            Scan2PayResponseHeader Header;

            OLPayResponse() {
            }
        }

        class SingleOrderQueryData {
            String Body;
            String Detail;
            String DeviceInfo;
            String FeeType;
            String OrderStatus;
            String StoreInfo;
            String StoreOrderNo;
            String SysOrderNo;

            SingleOrderQueryData() {
            }
        }

        class SingleOrderQueryResponse {
            SingleOrderQueryData Data;
            Scan2PayResponseHeader Header;

            SingleOrderQueryResponse() {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doPosPay(String totPrice) throws JSONException, NumberFormatException {
        LogToFile.d(LogToFile.LOG_COM, "发起doCashPay:", "uri");
        if (TextUtils.isEmpty(this.order_no)) {
            ToastUtil.showToast(this.context, "Failed to create order");
            return;
        }
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.order_no);
            boot.put("pay_code", ConfigUtil.pay_code_scan2pay);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            double tot_Price = Double.parseDouble(totPrice);
            int cash = (int) (100.0d * tot_Price);
            boot.put("cash_amount", cash);
            Context context = this.context;
            if (context instanceof WaimaoMainActivity) {
                ((WaimaoMainActivity) context).waimaoSettlement.payBean.setOrder_no(this.order_no);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setPay_code(ConfigUtil.pay_code_scan2pay);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setCard_no("");
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setCash_amount(cash);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(this.TAG, body_msg);
        LogToFile.d(LogToFile.LOG_COM, "doCashPay数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.WxPaySmallScanDialog.5
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(WxPaySmallScanDialog.this.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (WxPaySmallScanDialog.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) WxPaySmallScanDialog.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
                Log.e(WxPaySmallScanDialog.this.TAG, "network_error_" + ConfigUtil.select_Language);
            }
        });
    }
}
