package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android_serialport_api.YanLongMDBUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Map;

/* loaded from: classes3.dex */
public class CashDialog extends Dialog {
    ChangeRefundDialog changeRefundDialog;
    private Runnable checkStatusTask;
    private Context context;
    private Map<String, Object> data;
    private Handler handler;
    private ImageView qr_image_exit;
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

    public CashDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.type = "";
        this.handler = new Handler(Looper.getMainLooper());
        this.context = context;
        initView();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:11:0x001e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void setType(java.lang.String r5) {
        /*
            r4 = this;
            r4.type = r5
            int r0 = r5.hashCode()
            switch(r0) {
                case 116765: goto L14;
                case 1428640201: goto La;
                default: goto L9;
            }
        L9:
            goto L1e
        La:
            java.lang.String r0 = "CreditCard"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto L9
            r0 = 1
            goto L1f
        L14:
            java.lang.String r0 = "vip"
            boolean r0 = r5.equals(r0)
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
            android.widget.ImageView r0 = r4.waimao_cash_icon_cash
            r1 = 2131558496(0x7f0d0060, float:1.874231E38)
            r0.setImageResource(r1)
            goto L3d
        L2b:
            android.widget.ImageView r0 = r4.waimao_cash_icon_cash
            r1 = 2131558497(0x7f0d0061, float:1.8742311E38)
            r0.setImageResource(r1)
            goto L3d
        L34:
            android.widget.ImageView r0 = r4.waimao_cash_icon_cash
            r1 = 2131558498(0x7f0d0062, float:1.8742314E38)
            r0.setImageResource(r1)
        L3d:
            r0 = 2131297215(0x7f0903bf, float:1.8212369E38)
            android.view.View r0 = r4.findViewById(r0)
            r1 = 4
            r0.setVisibility(r1)
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            boolean r0 = r0.isNoReturn
            if (r0 != 0) goto L66
            android.os.Handler r0 = new android.os.Handler
            android.os.Looper r1 = android.os.Looper.getMainLooper()
            r0.<init>(r1)
            en.openvem.standardv2.module.dialog.CashDialog$1 r1 = new en.openvem.standardv2.module.dialog.CashDialog$1
            r1.<init>()
            r2 = 2000(0x7d0, double:9.88E-321)
            r0.postDelayed(r1, r2)
            r4.startPay()
        L66:
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r0 = r4.changeRefundDialog
            if (r0 != 0) goto L73
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r0 = new en.openvem.standardv2.module.dialog.ChangeRefundDialog
            android.content.Context r1 = r4.context
            r0.<init>(r1)
            r4.changeRefundDialog = r0
        L73:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.dialog.CashDialog.setType(java.lang.String):void");
    }

    public void set_NoExit() {
        View exitView = findViewById(R.id.qr_image_exit);
        if (exitView != null && exitView.getVisibility() != 4) {
            exitView.setVisibility(4);
        }
    }

    public void startPay() {
        if (!YanLongMDBUtil.getInstance().pay_post_status) {
            Runnable runnable = this.checkStatusTask;
            if (runnable != null) {
                this.handler.removeCallbacks(runnable);
            }
            Runnable runnable2 = new Runnable() { // from class: en.openvem.standardv2.module.dialog.CashDialog.2
                @Override // java.lang.Runnable
                public void run() {
                    CashDialog.this.startPay();
                }
            };
            this.checkStatusTask = runnable2;
            this.handler.postDelayed(runnable2, 1000L);
        }
        switch (this.type) {
            case "CreditCard":
                YanLongMDBUtil.getInstance().send_ENABLE_DISABLE_FUNCTION(false, false, true, false);
                YanLongMDBUtil.getInstance().retryCount = 0;
                YanLongMDBUtil.getInstance().statusResponseReceived = false;
                YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.PAYMENT_STATUS);
                break;
            case "Cash":
                YanLongMDBUtil.getInstance().retryCount = 0;
                YanLongMDBUtil.getInstance().statusResponseReceived = false;
                YanLongMDBUtil.getInstance().send_ENABLE_DISABLE_FUNCTION(true, true, false, true);
                YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.PAYMENT_STATUS);
                YanLongMDBUtil.getInstance().send_SHIPMENT_STATUS(false);
                break;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:11:0x001f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void cancelPay() throws java.io.IOException {
        /*
            r6 = this;
            java.lang.String r0 = r6.type
            int r1 = r0.hashCode()
            r2 = 0
            switch(r1) {
                case 2092883: goto L15;
                case 1428640201: goto Lb;
                default: goto La;
            }
        La:
            goto L1f
        Lb:
            java.lang.String r1 = "CreditCard"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto La
            r0 = 0
            goto L20
        L15:
            java.lang.String r1 = "Cash"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto La
            r0 = 1
            goto L20
        L1f:
            r0 = -1
        L20:
            switch(r0) {
                case 0: goto L8b;
                case 1: goto L24;
                default: goto L23;
            }
        L23:
            goto L9a
        L24:
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            r0.send_ENABLE_DISABLE_FUNCTION(r2, r2, r2, r2)
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            int r0 = r0.pay_cion_Cashjl
            if (r0 <= 0) goto L9a
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            android_serialport_api.YanLongMDBUtil r1 = android_serialport_api.YanLongMDBUtil.getInstance()
            int r1 = r1.pay_cion_Cashjl
            r0.send_REFUND_COIN(r1)
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r0 = r6.changeRefundDialog
            r0.setCancelable(r2)
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r0 = r6.changeRefundDialog
            boolean r0 = r0.isShowing()
            if (r0 != 0) goto L9a
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r0 = r6.changeRefundDialog
            r0.show()
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            double r0 = r0.minPos
            android_serialport_api.YanLongMDBUtil r2 = android_serialport_api.YanLongMDBUtil.getInstance()
            int r2 = r2.pay_cion_Cashjl
            double r2 = (double) r2
            java.lang.Double.isNaN(r2)
            double r0 = r0 * r2
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r2 = r6.changeRefundDialog
            java.lang.StringBuilder r3 = new java.lang.StringBuilder
            r3.<init>()
            double r4 = en.openvem.standardv2.utils.DataUtil.DoubleAccurateRounding(r0)
            r3.append(r4)
            java.lang.String r4 = ""
            r3.append(r4)
            java.lang.String r3 = r3.toString()
            r2.show_changeRefund_Num(r3)
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r2 = r6.changeRefundDialog
            java.lang.String r3 = r2.type_Refund
            r2.setType(r3)
            en.openvem.standardv2.module.dialog.ChangeRefundDialog r2 = r6.changeRefundDialog
            r2.onStart_EventBus()
            goto L9a
        L8b:
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            r0.send_ENABLE_DISABLE_FUNCTION(r2, r2, r2, r2)
            android_serialport_api.YanLongMDBUtil r0 = android_serialport_api.YanLongMDBUtil.getInstance()
            r0.send_SHIPMENT_STATUS(r2)
        L9a:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.dialog.CashDialog.cancelPay():void");
    }

    public CashDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.type = "";
        this.handler = new Handler(Looper.getMainLooper());
        this.data = data;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.dialog_cash);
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
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.CashDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws IOException {
                if (YanLongMDBUtil.getInstance().isNoReturn) {
                    return;
                }
                if (WaimaoV3Activity.instance != null) {
                    WaimaoV3Activity.instance.showDialogLoading("");
                }
                CashDialog.this.cancelPay();
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.dialog.CashDialog.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (WaimaoV3Activity.instance != null) {
                            WaimaoV3Activity.instance.dismissDialogLoading();
                        }
                        CashDialog.this.dismiss();
                    }
                }, 1000L);
            }
        });
    }

    public void updateLanguage() {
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
        new KeypadFocus().NummericeKeypad(this.context, this.qr_image_exit);
        Log.e("CashDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Runnable runnable = this.checkStatusTask;
        if (runnable != null) {
            this.handler.removeCallbacks(runnable);
        }
        Log.e("CashDialog", "dismiss");
    }
}
