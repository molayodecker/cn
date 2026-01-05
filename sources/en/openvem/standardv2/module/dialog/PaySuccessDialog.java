package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Map;

/* loaded from: classes3.dex */
public class PaySuccessDialog extends Dialog {
    private Context context;
    private Map<String, Object> data;
    public TextView pay_preis;
    public TextView pay_preis_he;
    public TextView pay_preis_price;
    public TextView pay_preis_price_he;
    public TextView payment_success;
    public TextView payment_success_tv;
    private ImageView qr_image_exit;

    public PaySuccessDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.context = context;
        initView();
    }

    public PaySuccessDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.data = data;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.dialog_pay_success);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.pay_preis = (TextView) findViewById(R.id.pay_preis);
        this.pay_preis_price = (TextView) findViewById(R.id.pay_preis_price);
        this.payment_success = (TextView) findViewById(R.id.payment_success);
        this.pay_preis_price_he = (TextView) findViewById(R.id.pay_preis_price_he);
        this.pay_preis_he = (TextView) findViewById(R.id.pay_preis_he);
        this.payment_success_tv = (TextView) findViewById(R.id.payment_success_tv);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.PaySuccessDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PaySuccessDialog.this.dismiss();
            }
        });
    }

    public void updateLanguage() throws IOException {
        String pay_preis_ = Language.getProperties_new("pay_preis_" + ConfigUtil.select_Language);
        this.pay_preis.setText(pay_preis_);
        this.pay_preis_he.setText(pay_preis_);
        String pay_success_ = Language.getProperties_new("pay_success_msg_" + ConfigUtil.select_Language);
        this.payment_success.setText(pay_success_);
        String pay_success_text_ = Language.getProperties_new("pay_success_text_" + ConfigUtil.select_Language);
        this.payment_success_tv.setText(pay_success_text_);
        try {
            if (ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_HE)) {
                this.pay_preis_price_he.setVisibility(0);
                this.pay_preis_price.setVisibility(8);
                this.pay_preis_he.setVisibility(0);
                this.pay_preis.setVisibility(8);
            } else {
                this.pay_preis_price_he.setVisibility(8);
                this.pay_preis_price.setVisibility(0);
                this.pay_preis_he.setVisibility(8);
                this.pay_preis.setVisibility(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setTotalMsg(String price) {
        this.pay_preis_price.setText(price);
        this.pay_preis_price_he.setText(price);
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
        Log.e("CashDialog", "dismiss");
    }
}
