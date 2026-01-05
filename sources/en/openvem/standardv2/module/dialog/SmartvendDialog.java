package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.airbnb.lottie.LottieAnimationView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.module.crash.CrashHandler;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmartvendDialog extends Dialog {
    private Context context;
    private GetOrderModel getOrderModel;
    private String orderId;
    private String order_no;
    private ImageView qr_image_exit;
    private WebView waimao_settlement_Web;
    public TextView waimao_settlement_error;
    private LottieAnimationView waimao_settlement_loading;
    public TextView waimao_settlement_payment_time_font;
    public TextView waimao_settlement_payment_wait;

    public SmartvendDialog(Context context, GetOrderModel getOrderModel) throws JSONException {
        super(context, R.style.loadingDialogStyle);
        this.context = context;
        this.getOrderModel = getOrderModel;
        initView();
    }

    public void initView() throws JSONException {
        setContentView(R.layout.dialog_smartvend);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_loading = (LottieAnimationView) findViewById(R.id.waimao_settlement_loading);
        this.waimao_settlement_error = (TextView) findViewById(R.id.waimao_settlement_error);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        WebView webView = (WebView) findViewById(R.id.waimao_settlement_Web);
        this.waimao_settlement_Web = webView;
        webView.getSettings().setJavaScriptEnabled(true);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.-$$Lambda$SmartvendDialog$py9LKwmrYzk103zfgQs3wP2mzjI
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initView$0$SmartvendDialog(view);
            }
        });
        getQRcodeWeb();
    }

    public /* synthetic */ void lambda$initView$0$SmartvendDialog(View v) {
        dismiss();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e("ScanReceiveDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e("ScanReceiveDialog", "dismiss");
        cancelPayment();
    }

    @Override // android.app.Dialog
    protected void onStart() throws JSONException {
        super.onStart();
        getQRcodeWeb();
    }

    public void updateLanguage() {
        String wait_ = Language.getProperties_new("wait_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(wait_);
    }

    private void getQRcodeWeb() throws JSONException {
        showQrLoading();
        LogToFile.d(LogToFile.LOG_COM, "发起Smartvend:", "uri");
        if (this.getOrderModel.getOrder_no().isEmpty()) {
            ToastUtil.showToast(this.context, "Failed to create order");
            return;
        }
        JSONObject boot = new JSONObject();
        String order_no = this.getOrderModel.getOrder_no();
        this.order_no = order_no;
        try {
            boot.put("order_no", order_no);
            boot.put("pay_code", "smartvend");
            boot.put("order_type", ConfigUtil.alipay_order_type);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(CrashHandler.TAG, "Smartvend请求体为 ： " + body_msg);
        LogToFile.d(LogToFile.LOG_COM, "Smartvend请求数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.SmartvendDialog.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    JSONObject data = jsonObject.getJSONObject("data");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(CrashHandler.TAG, "Smartven支付请求获取的值:" + str);
                    if (code != 1) {
                        SmartvendDialog.this.showError(msg);
                    } else {
                        String payUrl = data.optString("pay_url", "");
                        JSONObject extend = data.getJSONObject("extend");
                        SmartvendDialog.this.orderId = extend.optString("order_id", "");
                        if (TextUtils.isEmpty(payUrl)) {
                            ToastUtil.showToast(SmartvendDialog.this.context, "支付链接为空");
                        } else {
                            Log.e(CrashHandler.TAG, "加载支付链接: " + payUrl);
                            SmartvendDialog.this.waimao_settlement_Web.loadUrl(payUrl);
                            SmartvendDialog.this.showQr();
                        }
                    }
                    LogToFile.d(LogToFile.LOG_SERVICE, "Smartven支付请求获取的值:" + str, "uri");
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (SmartvendDialog.this.context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) SmartvendDialog.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "Smartvend:network error", "uri");
                Log.e(CrashHandler.TAG, "network_error_" + ConfigUtil.select_Language);
            }
        });
    }

    private void cancelPayment() throws JSONException {
        LogToFile.d(LogToFile.LOG_COM, "Smartvend支付取消", "uri");
        if (this.getOrderModel.getOrder_id() == 0) {
            return;
        }
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_id", this.orderId);
            boot.put("pay_code", "smartvend");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(CrashHandler.TAG, "取消Smartvend支付请求体为 ： " + body_msg + "取消Smartvend支付请求地址为 ：" + UrlConfig.URL + UrlConfig.CANCEL_ORDER);
        StringBuilder sb = new StringBuilder();
        sb.append("app_key : ");
        sb.append(ConfigUtil.api_key);
        Log.i(CrashHandler.TAG, sb.toString());
        LogToFile.d(LogToFile.LOG_COM, "取消Smartvend支付的请求数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CANCEL_ORDER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.SmartvendDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(CrashHandler.TAG, "取消Smartven支付请求");
                LogToFile.d(LogToFile.LOG_SERVICE, "取消Smartven支付请求", "uri");
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (SmartvendDialog.this.context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) SmartvendDialog.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "取消Smartvend:network error", "uri");
                Log.e(CrashHandler.TAG, "network_error_" + ConfigUtil.select_Language);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showError(String error) {
        this.waimao_settlement_Web.setVisibility(4);
        this.waimao_settlement_error.setText(error);
        this.waimao_settlement_error.setVisibility(0);
        this.waimao_settlement_loading.setVisibility(8);
    }

    private void showQrLoading() {
        this.waimao_settlement_Web.setVisibility(4);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showQr() {
        this.waimao_settlement_Web.setVisibility(0);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(8);
    }
}
