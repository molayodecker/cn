package en.openvem.standardv2.module.waimaov3_smoke.dialog.aba;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.airbnb.lottie.LottieAnimationView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class AbaDilaog extends Dialog {
    public String TAG;
    Bitmap bitmap;
    private Context context;
    private ImageView qr_image_exit;
    public TextView waimao_aba_name;
    public TextView waimao_aba_price;
    public TextView waimao_aba_price_end;
    public TextView waimao_settlement_error;
    public ImageView waimao_settlement_image;
    public LottieAnimationView waimao_settlement_loading;
    public ImageView waimao_settlement_logo;
    public TextView waimao_settlement_payment_time_font;

    public AbaDilaog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.bitmap = null;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.dialog_aba);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_image = (ImageView) findViewById(R.id.waimao_settlement_image);
        this.waimao_settlement_logo = (ImageView) findViewById(R.id.waimao_settlement_logo);
        this.waimao_settlement_loading = (LottieAnimationView) findViewById(R.id.waimao_settlement_loading);
        this.waimao_settlement_error = (TextView) findViewById(R.id.waimao_settlement_error);
        this.waimao_aba_name = (TextView) findViewById(R.id.waimao_aba_name);
        this.waimao_aba_price = (TextView) findViewById(R.id.waimao_aba_price);
        TextView textView = (TextView) findViewById(R.id.waimao_aba_price_end);
        this.waimao_aba_price_end = textView;
        textView.setVisibility(8);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.aba.AbaDilaog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AbaDilaog.this.dismiss();
            }
        });
        this.waimao_settlement_logo.setVisibility(4);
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
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.aba.AbaDilaog.2
            @Override // java.lang.Runnable
            public void run() {
                AbaDilaog.this.waimao_settlement_logo.setVisibility(0);
            }
        }, 500L);
    }

    public void setPrice(String price) {
        this.waimao_aba_price_end.setVisibility(8);
        this.waimao_aba_price.setText(price + " " + ConfigUtil.currency);
        if (ConfigUtil.currency.equals("$") || ConfigUtil.currency.equals("$ ") || ConfigUtil.currency.equals("USD") || ConfigUtil.currency.equals("USD ")) {
            this.waimao_settlement_logo.setImageResource(R.drawable.zidingyilogo_my);
        } else {
            this.waimao_settlement_logo.setImageResource(R.drawable.zidingyilogo);
        }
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(url, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.aba.AbaDilaog.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(AbaDilaog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        AbaDilaog.this.showError(msg);
                        return;
                    }
                    String qrcode = jsonObject.getJSONObject("data").getString("qrcode");
                    AbaDilaog.this.showQr(pay_code, qrcode);
                    String shop_name = jsonObject.getJSONObject("data").getString("shop_name");
                    if (shop_name != null && !shop_name.equals("")) {
                        AbaDilaog.this.waimao_aba_name.setText(shop_name);
                    }
                    String amount = jsonObject.getJSONObject("data").getString("amount");
                    AbaDilaog.this.setPrice(amount);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(AbaDilaog.this.context, msg);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showQr(String pay_way, final String qrcode) {
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.aba.AbaDilaog.4
            @Override // java.lang.Runnable
            public void run() {
                AbaDilaog.this.bitmap = DataUtil.base64ToBitmap(qrcode);
                if (AbaDilaog.this.bitmap != null) {
                    AbaDilaog.this.waimao_aba_name.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.aba.AbaDilaog.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AbaDilaog.this.showQr(AbaDilaog.this.bitmap);
                        }
                    });
                } else {
                    AbaDilaog.this.waimao_aba_name.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.aba.AbaDilaog.4.2
                        @Override // java.lang.Runnable
                        public void run() {
                            AbaDilaog.this.showError("bitmap null");
                        }
                    });
                }
            }
        }).start();
    }

    private void showLogo(String logoUrl) {
    }

    public void updateLanguage() {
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
        this.waimao_settlement_logo.setVisibility(4);
    }
}
