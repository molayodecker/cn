package en.openvem.standardv2.module.waimaov3_smoke.dialog;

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
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Map;

/* loaded from: classes3.dex */
public class SmokeCashDialog extends Dialog {
    private Context context;
    private Map<String, Object> data;
    public String type;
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

    public SmokeCashDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.type = "";
        this.context = context;
        initView();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:11:0x001e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void setType(java.lang.String r3) {
        /*
            r2 = this;
            r2.type = r3
            int r0 = r3.hashCode()
            switch(r0) {
                case 116765: goto L14;
                case 1428640201: goto La;
                default: goto L9;
            }
        L9:
            goto L1e
        La:
            java.lang.String r0 = "CreditCard"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 1
            goto L1f
        L14:
            java.lang.String r0 = "vip"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 0
            goto L1f
        L1e:
            r0 = -1
        L1f:
            switch(r0) {
                case 0: goto L34;
                case 1: goto L2b;
                default: goto L22;
            }
        L22:
            android.widget.ImageView r0 = r2.waimao_cash_icon_cash
            r1 = 2131558496(0x7f0d0060, float:1.874231E38)
            r0.setImageResource(r1)
            goto L3d
        L2b:
            android.widget.ImageView r0 = r2.waimao_cash_icon_cash
            r1 = 2131558497(0x7f0d0061, float:1.8742311E38)
            r0.setImageResource(r1)
            goto L3d
        L34:
            android.widget.ImageView r0 = r2.waimao_cash_icon_cash
            r1 = 2131558498(0x7f0d0062, float:1.8742314E38)
            r0.setImageResource(r1)
        L3d:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeCashDialog.setType(java.lang.String):void");
    }

    public SmokeCashDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.type = "";
        this.data = data;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.smoke_dialog_cash);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_cash_error = (TextView) findViewById(R.id.waimao_cash_error);
        this.waimao_cash_icon_cash = (ImageView) findViewById(R.id.waimao_cash_icon_cash);
        this.waimao_settlement_payment_cash_ = (TextView) findViewById(R.id.waimao_settlement_payment_cash_s);
        this.waimao_settlement_payment_cash_total = (TextView) findViewById(R.id.waimao_settlement_payment_cash_total);
        this.waimao_settlement_payment_cash_total_he = (TextView) findViewById(R.id.waimao_settlement_payment_cash_total_he);
        this.waimao_settlement_payment_cash_s_he = (TextView) findViewById(R.id.waimao_settlement_payment_cash_s_he);
        this.waimao_settlement_payment_price_total_he = (TextView) findViewById(R.id.waimao_settlement_payment_price_total_he);
        this.waimao_settlement_payment_price_he = (TextView) findViewById(R.id.waimao_settlement_payment_price_he);
        this.waimao_settlement_payment_price_ = (TextView) findViewById(R.id.waimao_settlement_payment_price_);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        this.waimao_settlement_payment_price_total = (TextView) findViewById(R.id.waimao_settlement_payment_price_total);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        ImageView qr_image_exit = (ImageView) findViewById(R.id.qr_image_exit);
        qr_image_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeCashDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SmokeCashDialog.this.dismiss();
            }
        });
    }

    public void updateLanguage() throws IOException {
        String wait_ = Language.getProperties_new("wait_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(wait_);
        if (ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_HE)) {
            this.waimao_settlement_payment_cash_total.setVisibility(8);
            this.waimao_settlement_payment_cash_total_he.setVisibility(0);
            this.waimao_settlement_payment_cash_.setVisibility(8);
            this.waimao_settlement_payment_price_.setVisibility(8);
            this.waimao_settlement_payment_cash_s_he.setVisibility(0);
            this.waimao_settlement_payment_price_he.setVisibility(0);
            this.waimao_settlement_payment_price_total.setVisibility(8);
            this.waimao_settlement_payment_price_total_he.setVisibility(0);
            return;
        }
        this.waimao_settlement_payment_cash_total.setVisibility(0);
        this.waimao_settlement_payment_cash_total_he.setVisibility(8);
        this.waimao_settlement_payment_cash_.setVisibility(0);
        this.waimao_settlement_payment_price_.setVisibility(0);
        this.waimao_settlement_payment_price_he.setVisibility(8);
        this.waimao_settlement_payment_price_total.setVisibility(0);
        this.waimao_settlement_payment_price_total_he.setVisibility(8);
        this.waimao_settlement_payment_cash_s_he.setVisibility(8);
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e("CashDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e("CashDialog", "dismiss");
    }
}
