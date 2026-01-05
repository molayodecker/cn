package en.openvem.standardv2.module.waimaov3_smoke.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.PosPayCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.interfase.PosPayInterface;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmokePosDialog extends Dialog implements PosPayInterface {
    private String TAG;
    private String code;
    private Context context;
    private Map<String, Object> data;
    private GetOrderModel getOrderModel;
    private String m;
    private int order_id;
    private String order_no;
    public TextView smoke_repay;
    public TextView waimao_cash_error;
    public ImageView waimao_cash_icon_cash;
    public TextView waimao_settlement_payment_cash_;
    public TextView waimao_settlement_payment_cash_s_he;
    public TextView waimao_settlement_payment_cash_total;
    public TextView waimao_settlement_payment_cash_total_he;
    public TextView waimao_settlement_payment_price_;
    public TextView waimao_settlement_payment_price_he;
    public TextView waimao_settlement_payment_price_total;
    public TextView waimao_settlement_payment_price_total_he;
    public TextView waimao_settlement_payment_time_font;
    private TextView waimao_settlement_payment_wait;

    public SmokePosDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
    }

    public SmokePosDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.data = data;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.smoke_dialog_pos);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_cash_error = (TextView) findViewById(R.id.waimao_cash_error);
        this.smoke_repay = (TextView) findViewById(R.id.smoke_repay);
        this.waimao_cash_icon_cash = (ImageView) findViewById(R.id.waimao_cash_icon_cash);
        this.waimao_settlement_payment_cash_ = (TextView) findViewById(R.id.waimao_settlement_payment_cash_s);
        this.waimao_settlement_payment_cash_total_he = (TextView) findViewById(R.id.waimao_settlement_payment_cash_total_he);
        this.waimao_settlement_payment_cash_s_he = (TextView) findViewById(R.id.waimao_settlement_payment_cash_s_he);
        this.waimao_settlement_payment_cash_total = (TextView) findViewById(R.id.waimao_settlement_payment_cash_total);
        this.waimao_settlement_payment_price_total_he = (TextView) findViewById(R.id.waimao_settlement_payment_price_total_he);
        this.waimao_settlement_payment_price_he = (TextView) findViewById(R.id.waimao_settlement_payment_price_he);
        this.waimao_settlement_payment_price_ = (TextView) findViewById(R.id.waimao_settlement_payment_price_);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        this.waimao_settlement_payment_price_total = (TextView) findViewById(R.id.waimao_settlement_payment_price_total);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        ImageView qr_image_exit = (ImageView) findViewById(R.id.qr_image_exit);
        qr_image_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePosDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SmokePosDialog.this.dismiss();
            }
        });
        this.smoke_repay.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePosDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws JSONException {
                SmokePosDialog.this.waimao_cash_error.setText("");
                if (SmokePosDialog.this.smoke_repay.getVisibility() != 8) {
                    SmokePosDialog.this.smoke_repay.setVisibility(8);
                }
                SmokePosDialog.this.doPosPay();
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.PosPayInterface
    public void posPayFailed() throws IOException {
        String pay_error_ = Language.getProperties_new("pay_error_" + ConfigUtil.select_Language);
        this.waimao_cash_error.setText(pay_error_);
        if (this.smoke_repay.getVisibility() != 0) {
            this.smoke_repay.setVisibility(0);
        }
    }

    public void updateLanguage() {
        this.waimao_cash_error.setText("");
        PosPayCallBack.setCallBack(this);
        String wait_ = Language.getProperties_new("wait_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(wait_);
        String repay_ = Language.getProperties_new("repay_" + ConfigUtil.select_Language);
        this.smoke_repay.setText(repay_);
        if (this.smoke_repay.getVisibility() != 8) {
            this.smoke_repay.setVisibility(8);
        }
        if (ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_HE)) {
            this.waimao_settlement_payment_price_.setVisibility(8);
            this.waimao_settlement_payment_price_he.setVisibility(0);
            this.waimao_settlement_payment_price_total.setVisibility(8);
            this.waimao_settlement_payment_price_total_he.setVisibility(0);
            return;
        }
        this.waimao_settlement_payment_price_.setVisibility(0);
        this.waimao_settlement_payment_price_he.setVisibility(8);
        this.waimao_settlement_payment_price_total.setVisibility(0);
        this.waimao_settlement_payment_price_total_he.setVisibility(8);
    }

    public void setTotalPrice(String totalPrice) {
        this.waimao_settlement_payment_price_total.setText(ConfigUtil.currency + totalPrice);
        this.waimao_settlement_payment_price_total_he.setText(ConfigUtil.currency + totalPrice);
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e("CashDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        PosPayCallBack.setCallBack(null);
        Log.e("CashDialog", "dismiss");
    }

    public void getOrderAlipay(final boolean isClick, final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, String m) {
        this.m = m;
        this.getOrderModel = getOrderModel;
        if (getOrderModel.getOrder_id() > 0) {
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            if (data.size() > 0) {
                this.code = data.get(0).getCode();
            }
            String uri = DataUtil.getOrder(getOrderModel.getPay_host(), this.order_no, ConfigUtil.alipay_order_type);
            Log.e(this.TAG, uri);
            OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
            doPosPay();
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePosDialog.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    Log.e(SmokePosDialog.this.TAG, rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:" + rec_msg, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(SmokePosDialog.this.context, msg);
                    } else {
                        OrderNew.getInstance().qur_num = 0;
                        SmokePosDialog.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                        String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                        SmokePosDialog.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                        String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                        String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                        String uri2 = DataUtil.getOrder(pay_host, SmokePosDialog.this.order_no, ConfigUtil.alipay_order_type);
                        getOrderModel.setPay_url(pay_url);
                        getOrderModel.setOrder_id(SmokePosDialog.this.order_id);
                        getOrderModel.setOrder_no(SmokePosDialog.this.order_no);
                        getOrderModel.setOrder_amount(order_amount);
                        getOrderModel.setPay_host(pay_host);
                        Log.e(SmokePosDialog.this.TAG, uri2);
                        OrderNew.getInstance().startOrderTimer(SmokePosDialog.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                        SmokePosDialog.this.doPosPay();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:network error", "uri");
                ToastUtil.showToast(SmokePosDialog.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    public void doPosPay() throws JSONException {
        if (M810xSerialPortUtil.getInstance().isSendPos) {
            return;
        }
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.getOrderModel.getOrder_no());
            boot.put("pay_code", ConfigUtil.pay_code_valarpick);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            boot.put("voucher_code", "");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePosDialog.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmokePosDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(SmokePosDialog.this.context, msg);
                        SmokePosDialog.this.waimao_cash_error.setText(msg);
                        if (SmokePosDialog.this.smoke_repay.getVisibility() != 0) {
                            SmokePosDialog.this.smoke_repay.setVisibility(0);
                        }
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String vip_pay_good_ = Language.getProperties_new("vip_pay_good_" + ConfigUtil.select_Language);
                ToastUtil.showToast(SmokePosDialog.this.context, vip_pay_good_);
                SmokePosDialog.this.waimao_cash_error.setText(vip_pay_good_);
                if (SmokePosDialog.this.smoke_repay.getVisibility() != 0) {
                    SmokePosDialog.this.smoke_repay.setVisibility(0);
                }
            }
        });
    }
}
