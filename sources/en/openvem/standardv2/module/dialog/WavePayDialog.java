package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import androidx.core.view.ViewCompat;
import com.airbnb.lottie.LottieAnimationView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.qiniu.android.common.Constants;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.module.crash.CrashHandler;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.FormatFloat;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.Hashtable;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class WavePayDialog extends Dialog {
    private Context context;
    private GetOrderModel getOrderModel;
    private String orderId;
    private String order_no;
    public TextView page_text;
    private ImageView qr_image_exit;
    private ImageView waimao_settlement_Web;
    public TextView waimao_settlement_error;
    private LottieAnimationView waimao_settlement_loading;
    public TextView waimao_settlement_payment_time_font;
    public TextView waimao_settlement_payment_wait;

    public WavePayDialog(Context context, GetOrderModel getOrderModel) throws JSONException {
        super(context, R.style.loadingDialogStyle);
        this.context = context;
        this.getOrderModel = getOrderModel;
        initView();
    }

    public void initView() throws JSONException {
        setContentView(R.layout.dialog_wave);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_loading = (LottieAnimationView) findViewById(R.id.waimao_settlement_loading);
        this.waimao_settlement_error = (TextView) findViewById(R.id.waimao_settlement_error);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        this.waimao_settlement_Web = (ImageView) findViewById(R.id.waimao_settlement_Web);
        this.page_text = (TextView) findViewById(R.id.page_text);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.-$$Lambda$WavePayDialog$R5UmNa7qEvVgDJkwSGi9GhlsDZk
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initView$0$WavePayDialog(view);
            }
        });
        getQRcodeWeb();
    }

    public /* synthetic */ void lambda$initView$0$WavePayDialog(View v) {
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
        this.orderId = "";
        this.page_text.setText("");
        updateLanguage();
        getQRcodeWeb();
    }

    public void updateLanguage() {
        String wait_ = Language.getProperties_new("wait_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(wait_);
    }

    private void getQRcodeWeb() throws JSONException {
        showQrLoading();
        LogToFile.d(LogToFile.LOG_COM, "发起wave:", "uri");
        if (this.getOrderModel.getOrder_no().isEmpty()) {
            ToastUtil.showToast(this.context, "Failed to create order");
            return;
        }
        JSONObject boot = new JSONObject();
        String order_no = this.getOrderModel.getOrder_no();
        this.order_no = order_no;
        try {
            boot.put("order_no", order_no);
            boot.put("pay_code", "wave");
            boot.put("order_type", ConfigUtil.alipay_order_type);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(CrashHandler.TAG, "wave请求体为 ： " + body_msg);
        LogToFile.d(LogToFile.LOG_COM, "wave请求数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new AnonymousClass1());
    }

    /* renamed from: en.openvem.standardv2.module.dialog.WavePayDialog$1, reason: invalid class name */
    class AnonymousClass1 implements OkHttpManager.Fun4 {
        AnonymousClass1() {
        }

        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
        public void onResponse(JSONObject jsonObject) throws JSONException {
            try {
                int code = jsonObject.getInt("code");
                JSONObject data = jsonObject.getJSONObject("data");
                String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                String str = jsonObject.toString();
                Log.e(CrashHandler.TAG, "wave支付请求获取的值:" + str);
                if (code != 1) {
                    WavePayDialog.this.showError(msg);
                } else {
                    final String payUrl = data.optString("pay_url", "");
                    JSONObject extend = data.getJSONObject("extend");
                    WavePayDialog.this.orderId = extend.optString("id", "");
                    final String price = extend.optString("amount", "");
                    if (TextUtils.isEmpty(payUrl)) {
                        ToastUtil.showToast(WavePayDialog.this.context, "支付链接为空");
                    } else {
                        Log.e(CrashHandler.TAG, "加载支付链接: " + payUrl);
                        WavePayDialog.this.waimao_settlement_Web.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.-$$Lambda$WavePayDialog$1$g6ewjq4w_SMxczO-_BEwO1Chpm0
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$onResponse$0$WavePayDialog$1(payUrl, price);
                            }
                        });
                        WavePayDialog.this.showQr();
                    }
                }
                LogToFile.d(LogToFile.LOG_SERVICE, "wave支付请求获取的值:" + str, "uri");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public /* synthetic */ void lambda$onResponse$0$WavePayDialog$1(String payUrl, String price) {
            int width = WavePayDialog.this.waimao_settlement_Web.getWidth();
            int height = WavePayDialog.this.waimao_settlement_Web.getHeight();
            Bitmap qrBitmap = WavePayDialog.this.createQRCode(payUrl, width, height);
            if (qrBitmap != null) {
                WavePayDialog.this.waimao_settlement_Web.setImageBitmap(qrBitmap);
                WavePayDialog.this.page_text.setText(FormatFloat.formatStringNoBoolean(price, WavePayDialog.this.context) + ConfigUtil.currency);
                return;
            }
            WavePayDialog.this.waimao_settlement_error.setText("二维码生成失败");
            WavePayDialog.this.waimao_settlement_error.setVisibility(0);
        }

        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
        public void onError() {
            if (WavePayDialog.this.context instanceof WaimaoV3Activity) {
                ((WaimaoV3Activity) WavePayDialog.this.context).waimaoSettlement.isPayFiled = true;
            }
            LogToFile.d(LogToFile.LOG_COM, "wave:network error", "uri");
            Log.e(CrashHandler.TAG, "network_error_" + ConfigUtil.select_Language);
        }
    }

    private void cancelPayment() throws JSONException {
        String str;
        LogToFile.d(LogToFile.LOG_COM, "wave支付取消" + this.orderId, "uri");
        Log.i(CrashHandler.TAG, "wave支付取消" + this.orderId);
        if (this.getOrderModel.getOrder_id() == 0 || (str = this.orderId) == null || str.isEmpty()) {
            return;
        }
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_id", this.orderId);
            boot.put("pay_code", "wave");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(CrashHandler.TAG, "取消wave支付请求体为 ： " + body_msg + "取消wave支付请求地址为 ：" + UrlConfig.URL + UrlConfig.CANCEL_ORDER);
        StringBuilder sb = new StringBuilder();
        sb.append("app_key : ");
        sb.append(ConfigUtil.api_key);
        Log.i(CrashHandler.TAG, sb.toString());
        LogToFile.d(LogToFile.LOG_COM, "取消wave支付的请求数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CANCEL_ORDER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.WavePayDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                Log.e(CrashHandler.TAG, "取消wave支付请求" + jsonObject.toString());
                LogToFile.d(LogToFile.LOG_SERVICE, "取消wave支付请求", "uri");
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (WavePayDialog.this.context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) WavePayDialog.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "取消wave:network error", "uri");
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

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap createQRCode(String url, int width, int height) {
        try {
            Hashtable<EncodeHintType, String> hints = new Hashtable<>();
            hints.put(EncodeHintType.CHARACTER_SET, Constants.UTF_8);
            BitMatrix bitMatrix = new MultiFormatWriter().encode(url, BarcodeFormat.QR_CODE, width, height, hints);
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    pixels[(y * width) + x] = bitMatrix.get(x, y) ? ViewCompat.MEASURED_STATE_MASK : -1;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
