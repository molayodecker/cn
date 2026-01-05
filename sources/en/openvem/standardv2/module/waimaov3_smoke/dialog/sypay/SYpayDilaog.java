package en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.google.android.flexbox.FlexboxLayout;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SYpayDilaog extends Dialog {
    public String TAG;
    Bitmap bitmap;
    private Context context;
    private ImageView qr_image_exit;
    public TextView waimao_khqr_name;
    public TextView waimao_khqr_price;
    public TextView waimao_khqr_price_end;
    public TextView waimao_settlement_error;
    public ImageView waimao_settlement_image;
    public LottieAnimationView waimao_settlement_loading;
    public TextView waimao_settlement_payment_time_font;

    public SYpayDilaog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.bitmap = null;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.dialog_sypay);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_image = (ImageView) findViewById(R.id.waimao_settlement_image);
        this.waimao_settlement_loading = (LottieAnimationView) findViewById(R.id.waimao_settlement_loading);
        this.waimao_settlement_error = (TextView) findViewById(R.id.waimao_settlement_error);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay.SYpayDilaog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SYpayDilaog.this.dismiss();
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

    public void setPrice(String price) {
    }

    public void doSYpay(String order_no, final String pay_code) {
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(url, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay.SYpayDilaog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SYpayDilaog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        SYpayDilaog.this.showError(msg);
                    } else {
                        String qrcode = jsonObject.getJSONObject("data").getString("qrcode");
                        JSONArray icons = jsonObject.getJSONObject("data").getJSONArray("icons");
                        SYpayDilaog.this.showQr(pay_code, qrcode);
                        SYpayDilaog.this.show_icons(icons);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(SYpayDilaog.this.context, msg);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void show_icons(JSONArray iconsJSONArray) {
        final FlexboxLayout flexboxLayout = (FlexboxLayout) findViewById(R.id.flexboxLayout_icons);
        flexboxLayout.removeAllViews();
        final String[] icons = new String[iconsJSONArray.length()];
        for (int i = 0; i < iconsJSONArray.length(); i++) {
            try {
                icons[i] = iconsJSONArray.getString(i);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        flexboxLayout.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay.SYpayDilaog.3
            @Override // java.lang.Runnable
            public void run() {
                int flexboxWidth = flexboxLayout.getWidth();
                double d = flexboxWidth / 5;
                Double.isNaN(d);
                int margin = (int) (d * 0.1d);
                double d2 = flexboxWidth / 5;
                Double.isNaN(d2);
                int iconWidth = (int) (d2 * 0.7d);
                for (String iconUrl : icons) {
                    ImageView iconImageView = new ImageView(SYpayDilaog.this.context);
                    FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(iconWidth, -2);
                    params.setMargins(margin, margin, margin, margin);
                    iconImageView.setLayoutParams(params);
                    Glide.with(SYpayDilaog.this.context).load(iconUrl).into(iconImageView);
                    flexboxLayout.addView(iconImageView);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showQr(String pay_way, final String qrcode) {
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay.SYpayDilaog.4
            @Override // java.lang.Runnable
            public void run() {
                SYpayDilaog.this.bitmap = BitUtil.generateBitmap(qrcode, 600, 600);
                if (SYpayDilaog.this.bitmap != null) {
                    SYpayDilaog.this.waimao_settlement_payment_time_font.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay.SYpayDilaog.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SYpayDilaog.this.showQr(SYpayDilaog.this.bitmap);
                        }
                    });
                } else {
                    SYpayDilaog.this.waimao_settlement_payment_time_font.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay.SYpayDilaog.4.2
                        @Override // java.lang.Runnable
                        public void run() {
                            SYpayDilaog.this.showError("bitmap null");
                        }
                    });
                }
            }
        }).start();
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
    }
}
