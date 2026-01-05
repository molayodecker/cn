package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.airbnb.lottie.LottieAnimationView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv2.utils.QRCodeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Map;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class QrFlbDialog extends Dialog {
    public String TAG;
    Bitmap bitmap;
    private Context context;
    private Map<String, Object> data;
    private ImageView qr_image_exit;
    private boolean showLogoBit;
    public TextView waimao_settlement_error;
    public ImageView waimao_settlement_image;
    public LottieAnimationView waimao_settlement_loading;
    public TextView waimao_settlement_payment_time_font;
    public TextView waimao_settlement_payment_wait;

    public QrFlbDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.bitmap = null;
        this.showLogoBit = false;
        this.context = context;
        initView();
    }

    public void setShowLogoBit(boolean showLogoBit) {
        this.showLogoBit = showLogoBit;
    }

    public QrFlbDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.bitmap = null;
        this.showLogoBit = false;
        this.data = data;
        this.context = context;
        initView();
    }

    public void initView() {
        if (this.context instanceof SmokeWaimaoV3Activity) {
            setContentView(R.layout.smoke_dialog_qr);
        } else {
            setContentView(R.layout.dialog_qr);
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_image = (ImageView) findViewById(R.id.waimao_settlement_image);
        this.waimao_settlement_loading = (LottieAnimationView) findViewById(R.id.waimao_settlement_loading);
        this.waimao_settlement_error = (TextView) findViewById(R.id.waimao_settlement_error);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.QrFlbDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                QrFlbDialog.this.dismiss();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showError(String error) {
        this.waimao_settlement_image.setVisibility(4);
        this.waimao_settlement_error.setText(error);
        this.waimao_settlement_error.setVisibility(0);
        this.waimao_settlement_loading.setVisibility(8);
    }

    private void showQrLoading() {
        this.waimao_settlement_image.setVisibility(4);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showQr(Bitmap b) {
        this.waimao_settlement_image.setVisibility(0);
        this.waimao_settlement_image.setImageBitmap(b);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(8);
    }

    public void doKhqrPay(String order_no, final String pay_code) {
        showQrLoading();
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", order_no);
            boot.put("pay_code", pay_code);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("pay_way", pay_code);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String boot_data = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot_data);
        String url = UrlConfig.PAY_URL + "/payment/doPay";
        Log.e(this.TAG, "url:" + url + "post:" + boot_data);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(url, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.QrFlbDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(QrFlbDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        QrFlbDialog.this.showError(msg);
                    } else {
                        String qrcode = jsonObject.getJSONObject("data").getString("qrcode");
                        QrFlbDialog.this.showQr(pay_code, qrcode);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(QrFlbDialog.this.context, msg);
            }
        });
    }

    public void doAbaPay(String order_no, final String pay_code) {
        showQrLoading();
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", order_no);
            boot.put("pay_code", pay_code);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("pay_way", pay_code);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String boot_data = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot_data);
        String url = UrlConfig.PAY_URL + "/payment/doPay";
        Log.e(this.TAG, "url:" + url + "post:" + boot_data);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(url, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.QrFlbDialog.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(QrFlbDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        QrFlbDialog.this.showError(msg);
                    } else {
                        String qrcode = jsonObject.getJSONObject("data").getString("qrcode");
                        QrFlbDialog.this.showQr(pay_code, qrcode);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(QrFlbDialog.this.context, msg);
            }
        });
    }

    public void doFlbPay(String order_no, final String pay_way) {
        showQrLoading();
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", order_no);
            boot.put("pay_code", ConfigUtil.pay_code_bananapay);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("pay_way", pay_way);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String boot_data = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot_data);
        String url = UrlConfig.PAY_URL + "/payment/doPay";
        Log.e(this.TAG, "url:" + url + "post:" + boot_data);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(url, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.QrFlbDialog.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(QrFlbDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        QrFlbDialog.this.showError(msg);
                    } else {
                        String qrcode = jsonObject.getJSONObject("data").getString("qrcode");
                        QrFlbDialog.this.showQr(pay_way, qrcode);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(QrFlbDialog.this.context, msg);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showQr(final String pay_way, final String qrcode) {
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.dialog.QrFlbDialog.5
            @Override // java.lang.Runnable
            public void run() {
                if (!pay_way.equals("gcashpay")) {
                    if (pay_way.equals(ConfigUtil.pay_khqr)) {
                        QrFlbDialog qrFlbDialog = QrFlbDialog.this;
                        qrFlbDialog.bitmap = QRCodeUtil.createQRImage(qrcode, 800, 800, BitmapFactory.decodeResource(qrFlbDialog.context.getResources(), R.drawable.qrlogo_khqr));
                    } else if (pay_way.equals(ConfigUtil.pay_aba)) {
                        QrFlbDialog qrFlbDialog2 = QrFlbDialog.this;
                        qrFlbDialog2.bitmap = QRCodeUtil.createQRImage(qrcode, 800, 800, BitmapFactory.decodeResource(qrFlbDialog2.context.getResources(), R.drawable.qrlogo_khqr));
                    } else {
                        QrFlbDialog.this.bitmap = BitUtil.generateBitmap(qrcode, 600, 600);
                    }
                } else {
                    QrFlbDialog qrFlbDialog3 = QrFlbDialog.this;
                    qrFlbDialog3.bitmap = QRCodeUtil.createQRImage(qrcode, 800, 800, BitmapFactory.decodeResource(qrFlbDialog3.context.getResources(), R.drawable.qrlogo));
                }
                if (QrFlbDialog.this.bitmap != null) {
                    QrFlbDialog.this.waimao_settlement_payment_wait.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.QrFlbDialog.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            QrFlbDialog.this.showQr(QrFlbDialog.this.bitmap);
                        }
                    });
                } else {
                    QrFlbDialog.this.waimao_settlement_payment_wait.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.QrFlbDialog.5.2
                        @Override // java.lang.Runnable
                        public void run() {
                            QrFlbDialog.this.showError("bitmap null");
                        }
                    });
                }
            }
        }).start();
    }

    public void updateLanguage() throws IOException {
        String wait_ = Language.getProperties_new("wait_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(wait_);
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new KeypadFocus().NummericeKeypad(this.context, this.qr_image_exit);
        Log.e("CashDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        this.waimao_settlement_loading.cancelAnimation();
        Log.e("CashDialog", "dismiss");
    }
}
