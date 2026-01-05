package en.openvem.standardv2.module.waimaov3_smoke.dialog;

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
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import com.airbnb.lottie.LottieAnimationView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.interfase.PosPayInterface;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class FiservDilaog extends Dialog implements PosPayInterface {
    public String TAG;
    Bitmap bitmap;
    private Context context;
    public ImageView qr_image_exit;
    public TextView waimao_fiserv_name;
    public TextView waimao_fiserv_price;
    public TextView waimao_fiserv_price_end;
    public TextView waimao_settlement_error;
    public ImageView waimao_settlement_image;
    public LottieAnimationView waimao_settlement_loading;
    public TextView waimao_settlement_payment_cash_;
    public TextView waimao_settlement_payment_price_;
    public TextView waimao_settlement_payment_price_total;
    public TextView waimao_settlement_payment_price_total_he;
    public TextView waimao_settlement_payment_time_font;
    private TextView waimao_settlement_payment_wait;

    public FiservDilaog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.bitmap = null;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.dialog_fiserv);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_image = (ImageView) findViewById(R.id.waimao_settlement_image);
        this.waimao_settlement_loading = (LottieAnimationView) findViewById(R.id.waimao_settlement_loading);
        this.waimao_settlement_error = (TextView) findViewById(R.id.waimao_settlement_error);
        this.waimao_fiserv_name = (TextView) findViewById(R.id.waimao_fiserv_name);
        this.waimao_fiserv_price = (TextView) findViewById(R.id.waimao_fiserv_price);
        this.waimao_fiserv_price_end = (TextView) findViewById(R.id.waimao_fiserv_price_end);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        this.waimao_settlement_payment_price_total = (TextView) findViewById(R.id.waimao_settlement_payment_price_total);
        this.waimao_settlement_payment_price_total_he = (TextView) findViewById(R.id.waimao_settlement_payment_price_total_he);
        this.waimao_settlement_payment_cash_ = (TextView) findViewById(R.id.waimao_settlement_payment_cash_s);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.FiservDilaog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FiservDilaog.this.dismiss();
            }
        });
        ImageView waimao_cash_icon_cash = (ImageView) findViewById(R.id.waimao_cash_icon_cash);
        waimao_cash_icon_cash.setImageResource(R.mipmap.icon_creditcard);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showError(String error) {
        this.waimao_settlement_error.setText(error);
        this.waimao_settlement_error.setVisibility(0);
        this.waimao_settlement_loading.setVisibility(8);
        this.waimao_settlement_payment_wait.setTextColor(SupportMenu.CATEGORY_MASK);
        this.waimao_settlement_payment_wait.setText(error);
    }

    private void showQrLoading() {
        this.waimao_settlement_loading.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showQr(Bitmap b) {
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(8);
    }

    public void setPrice(String totalPrice) {
        this.waimao_settlement_payment_price_total.setText(ConfigUtil.currency + totalPrice);
    }

    public void doFiservPay(String order_no, String pay_code) {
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(url, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.FiservDilaog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(FiservDilaog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        FiservDilaog.this.showError(msg);
                        ToastUtil.showToast(FiservDilaog.this.context, msg);
                        LogToFile.d(LogToFile.LOG_COM, "DO_PAY 返回msg：" + msg, FiservDilaog.this.TAG);
                        return;
                    }
                    LogToFile.d(LogToFile.LOG_COM, "DO_PAY 返回msg：" + msg, FiservDilaog.this.TAG);
                    int order_id = 0;
                    if (FiservDilaog.this.context instanceof WaimaoV3Activity) {
                        order_id = ((WaimaoV3Activity) FiservDilaog.this.context).waimaoSettlement.smallAccountPresentCmpl.getGetOrderModel().getOrder_id();
                    }
                    if (FiservDilaog.this.context instanceof SmokeWaimaoV3Activity) {
                        order_id = ((SmokeWaimaoV3Activity) FiservDilaog.this.context).waimaoSettlement.smallAccountPresentCmpl.getGetOrderModel().getOrder_id();
                    }
                    FiservDilaog.this.showQr(null);
                    OrderNew.getInstance().startOrderTimer(order_id, UrlConfig.ORDER_PAY_STATUS);
                    ConfigUtil.order_satus = ConfigUtil.pay_Fiserv;
                    String Please_swipe_card_ = Language.getProperties_new("Please_swipe_card_" + ConfigUtil.select_Language);
                    FiservDilaog.this.waimao_settlement_payment_wait.setText(Please_swipe_card_);
                    FiservDilaog.this.waimao_settlement_payment_wait.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(FiservDilaog.this.context, msg);
            }
        });
    }

    public void updateLanguage() {
        String Connecting_ = Language.getProperties_new("Connecting_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(Connecting_);
        this.waimao_settlement_payment_wait.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        this.waimao_settlement_payment_price_total_he.setVisibility(8);
        this.waimao_settlement_payment_cash_.setVisibility(8);
    }

    public void setShowTip_Processing_In_progress() {
        String Processing_in_progress_ = Language.getProperties_new("Processing_in_progress_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(Processing_in_progress_);
        this.waimao_settlement_payment_wait.setTextColor(-16776961);
    }

    @Override // en.openvem.standardv2.module.interfase.PosPayInterface
    public void posPayFailed() {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.FiservDilaog.3
            @Override // java.lang.Runnable
            public void run() throws IOException {
                String pay_error_ = Language.getProperties_new("pay_error_" + ConfigUtil.select_Language);
                FiservDilaog.this.waimao_settlement_payment_wait.setText(pay_error_);
                FiservDilaog.this.waimao_settlement_payment_wait.setTextColor(SupportMenu.CATEGORY_MASK);
            }
        });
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
