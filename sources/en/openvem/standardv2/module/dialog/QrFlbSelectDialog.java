package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class QrFlbSelectDialog extends Dialog implements View.OnClickListener {
    public static final int PAY_ALIPAY = 2;
    public static final int PAY_MASTERCARD = 1;
    public static final int PAY_OCTOPUS = 4;
    public static final int PAY_UNIONPAY = 5;
    public static final int PAY_UNIONPAY_QR = 6;
    public static final int PAY_VISA = 0;
    public static final int PAY_WECHAT = 3;
    private String TAG;
    private double amount;
    private Context context;
    private final String pay_alipay;
    private final String pay_alipayaps;
    private final String pay_gcashpay;
    private final String pay_grabpay;
    public int pay_pos;
    private final String pay_unionpay;
    private String pay_way;
    private final String pay_weixin;
    private ImageView qr_image_exit;
    private ImageView qr_image_exit1;
    private TextView[] textViews;
    private int[] tv_id;
    private TextView yedpay_alipay;
    private TextView yedpay_cancel;
    private TextView yedpay_cancel_msg;
    private ConstraintLayout yedpay_cancel_payment;
    private TextView yedpay_cancel_title;
    private TextView yedpay_confirm;
    private TextView yedpay_mastercard;
    private TextView yedpay_octopus;
    private TextView yedpay_select_cancel;
    private ConstraintLayout yedpay_select_payment;
    private TextView yedpay_title;
    private TextView yedpay_unionpay;
    private TextView yedpay_unionpay_qr_code;
    private TextView yedpay_visa;
    private TextView yedpay_wechat;

    public QrFlbSelectDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.pay_weixin = "weixin";
        this.pay_alipay = "alipay";
        this.pay_unionpay = "unionpay";
        this.pay_gcashpay = "gcashpay";
        this.pay_alipayaps = "alipayaps";
        this.pay_grabpay = "grabpay";
        this.pay_way = "gcashpay";
        this.pay_pos = 0;
        this.tv_id = new int[]{R.id.yedpay_visa, R.id.yedpay_mastercard, R.id.yedpay_alipay, R.id.yedpay_wechat, R.id.yedpay_octopus, R.id.yedpay_unionpay, R.id.yedpay_unionpay_qr_code};
        this.textViews = new TextView[]{this.yedpay_visa, this.yedpay_mastercard, this.yedpay_alipay, this.yedpay_wechat, this.yedpay_octopus, this.yedpay_unionpay, this.yedpay_unionpay_qr_code};
        this.context = context;
        initView();
    }

    public QrFlbSelectDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.pay_weixin = "weixin";
        this.pay_alipay = "alipay";
        this.pay_unionpay = "unionpay";
        this.pay_gcashpay = "gcashpay";
        this.pay_alipayaps = "alipayaps";
        this.pay_grabpay = "grabpay";
        this.pay_way = "gcashpay";
        this.pay_pos = 0;
        this.tv_id = new int[]{R.id.yedpay_visa, R.id.yedpay_mastercard, R.id.yedpay_alipay, R.id.yedpay_wechat, R.id.yedpay_octopus, R.id.yedpay_unionpay, R.id.yedpay_unionpay_qr_code};
        this.textViews = new TextView[]{this.yedpay_visa, this.yedpay_mastercard, this.yedpay_alipay, this.yedpay_wechat, this.yedpay_octopus, this.yedpay_unionpay, this.yedpay_unionpay_qr_code};
        this.context = context;
        initView();
    }

    public int getPay_pos() {
        return this.pay_pos;
    }

    public void setPay_pos(int pay_pos) {
        this.pay_pos = pay_pos;
    }

    public double getAmount() {
        return this.amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new KeypadFocus().NummericeKeypad(this.context, this.qr_image_exit);
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        if (this.context instanceof SmokeWaimaoV3Activity) {
            setContentView(R.layout.smoke_dialog_flb_select);
        } else {
            setContentView(R.layout.dialog_flb_select);
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        int i = 0;
        while (true) {
            int[] iArr = this.tv_id;
            if (i < iArr.length) {
                this.textViews[i] = (TextView) findViewById(iArr[i]);
                this.textViews[i].setOnClickListener(this);
                i++;
            } else {
                this.yedpay_select_payment = (ConstraintLayout) findViewById(R.id.yedpay_select_payment);
                this.yedpay_cancel_payment = (ConstraintLayout) findViewById(R.id.yedpay_cancel_payment);
                this.yedpay_cancel_msg = (TextView) findViewById(R.id.yedpay_cancel_msg);
                TextView textView = (TextView) findViewById(R.id.yedpay_confirm);
                this.yedpay_confirm = textView;
                textView.setOnClickListener(this);
                TextView textView2 = (TextView) findViewById(R.id.yedpay_cancel);
                this.yedpay_cancel = textView2;
                textView2.setOnClickListener(this);
                TextView textView3 = (TextView) findViewById(R.id.yedpay_select_cancel);
                this.yedpay_select_cancel = textView3;
                textView3.setOnClickListener(this);
                this.yedpay_cancel_title = (TextView) findViewById(R.id.yedpay_cancel_title);
                this.yedpay_title = (TextView) findViewById(R.id.yedpay_title);
                this.qr_image_exit1 = (ImageView) findViewById(R.id.qr_image_exit1);
                this.qr_image_exit = (ImageView) findViewById(R.id.qr_image_exit);
                this.qr_image_exit1.setOnClickListener(this);
                this.qr_image_exit.setOnClickListener(this);
                return;
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.qr_image_exit /* 2131297215 */:
            case R.id.qr_image_exit1 /* 2131297216 */:
            case R.id.yedpay_cancel /* 2131297842 */:
            case R.id.yedpay_select_cancel /* 2131297849 */:
                dismiss();
                break;
            case R.id.yedpay_alipay /* 2131297841 */:
                this.pay_pos = 2;
                this.pay_way = "alipayaps";
                tvOnclick();
                break;
            case R.id.yedpay_confirm /* 2131297846 */:
                Context context = this.context;
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).waimaoSettlement.showFlbQrDialog(this.pay_way);
                } else if (context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) context).waimaoSettlement.showFlbQrDialog(this.pay_way);
                }
                dismiss();
                break;
            case R.id.yedpay_mastercard /* 2131297847 */:
                this.pay_pos = 1;
                this.pay_way = "weixin";
                tvOnclick();
                break;
            case R.id.yedpay_octopus /* 2131297848 */:
                this.pay_way = "alipay";
                this.pay_pos = 4;
                tvOnclick();
                break;
            case R.id.yedpay_unionpay /* 2131297852 */:
                this.pay_pos = 5;
                tvOnclick();
                break;
            case R.id.yedpay_unionpay_qr_code /* 2131297853 */:
                this.pay_way = "gcashpay";
                this.pay_pos = 6;
                tvOnclick();
                break;
            case R.id.yedpay_visa /* 2131297854 */:
                this.pay_pos = 0;
                this.pay_way = "unionpay";
                tvOnclick();
                break;
            case R.id.yedpay_wechat /* 2131297855 */:
                this.pay_pos = 3;
                this.pay_way = "grabpay";
                tvOnclick();
                break;
        }
    }

    public void showSelectPay() {
        this.yedpay_select_payment.setVisibility(0);
        this.yedpay_cancel_payment.setVisibility(8);
        tvOnclick_first();
    }

    public void showCancelPay(String msg) {
        this.yedpay_select_payment.setVisibility(8);
        this.yedpay_cancel_payment.setVisibility(0);
        this.yedpay_cancel_msg.setText(msg);
    }

    private void tvSmokeOnclick() {
        for (int i = 0; i < this.tv_id.length; i++) {
            if (i == this.pay_pos) {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.smoke_bg_yedpay_p));
                this.textViews[i].setTextColor(Color.parseColor("#FF19B2FE"));
            } else {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.bg_yedpay_u));
                this.textViews[i].setTextColor(Color.parseColor("#A6FFFFFF"));
            }
        }
    }

    private void tvSmokeOnclick_first() {
        for (int i = 0; i < this.tv_id.length; i++) {
            if (i == 6) {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.smoke_bg_yedpay_p));
                this.textViews[i].setTextColor(Color.parseColor("#FF19B2FE"));
            } else {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.bg_yedpay_u));
                this.textViews[i].setTextColor(Color.parseColor("#A6FFFFFF"));
            }
        }
    }

    private void tvOnclick() {
        if (this.context instanceof SmokeWaimaoV3Activity) {
            tvSmokeOnclick();
            return;
        }
        for (int i = 0; i < this.tv_id.length; i++) {
            if (i == this.pay_pos) {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.bg_yedpay_p));
                this.textViews[i].setTextColor(-1);
            } else {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.bg_yedpay_u));
                this.textViews[i].setTextColor(Color.parseColor("#a6000000"));
            }
        }
    }

    private void tvOnclick_first() {
        if (this.context instanceof SmokeWaimaoV3Activity) {
            tvSmokeOnclick_first();
            return;
        }
        for (int i = 0; i < this.tv_id.length; i++) {
            if (i == 6) {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.bg_yedpay_p));
                this.textViews[i].setTextColor(-1);
            } else {
                this.textViews[i].setBackground(this.context.getResources().getDrawable(R.drawable.bg_yedpay_u));
                this.textViews[i].setTextColor(Color.parseColor("#a6000000"));
            }
        }
    }

    public void initLanguageView() {
        String yedpay_pay_method_select_ = Language.getProperties_new("yedpay_pay_method_select_" + ConfigUtil.select_Language);
        String yedpay_pay_method_complete_ = Language.getProperties_new("yedpay_pay_method_complete_" + ConfigUtil.select_Language);
        String yedpay_pay_cancel_ = Language.getProperties_new("yedpay_pay_cancel_" + ConfigUtil.select_Language);
        String yedpay_pay_cancel_yes_ = Language.getProperties_new("yedpay_pay_cancel_yes_" + ConfigUtil.select_Language);
        String yedpay_pay_confirm_ = Language.getProperties_new("yedpay_pay_confirm_" + ConfigUtil.select_Language);
        this.yedpay_cancel_title.setText(yedpay_pay_method_complete_);
        this.yedpay_title.setText(yedpay_pay_method_select_);
        this.yedpay_cancel.setText(yedpay_pay_cancel_);
        this.yedpay_confirm.setText(yedpay_pay_confirm_);
        this.yedpay_select_cancel.setText(yedpay_pay_cancel_yes_);
        String flb_gcashpay_ = Language.getProperties_new("flb_gcashpay_" + ConfigUtil.select_Language);
        String flb_unionpay_ = Language.getProperties_new("flb_unionpay_" + ConfigUtil.select_Language);
        String flb_weixinpay_ = Language.getProperties_new("flb_weixinpay_" + ConfigUtil.select_Language);
        String flb_alipayaps_ = Language.getProperties_new("flb_alipayaps_" + ConfigUtil.select_Language);
        String flb_grabpay_ = Language.getProperties_new("flb_grabpay_" + ConfigUtil.select_Language);
        String flb_Alipay_ = Language.getProperties_new("flb_Alipay_" + ConfigUtil.select_Language);
        try {
            if (this.yedpay_unionpay_qr_code == null) {
                this.yedpay_unionpay_qr_code = (TextView) findViewById(R.id.yedpay_unionpay_qr_code);
                this.yedpay_visa = (TextView) findViewById(R.id.yedpay_visa);
                this.yedpay_mastercard = (TextView) findViewById(R.id.yedpay_mastercard);
                this.yedpay_alipay = (TextView) findViewById(R.id.yedpay_alipay);
                this.yedpay_wechat = (TextView) findViewById(R.id.yedpay_wechat);
                this.yedpay_octopus = (TextView) findViewById(R.id.yedpay_octopus);
            }
            this.yedpay_unionpay_qr_code.setText(flb_gcashpay_);
            this.yedpay_visa.setText(flb_unionpay_);
            this.yedpay_mastercard.setText(flb_weixinpay_);
            this.yedpay_alipay.setText(flb_alipayaps_);
            this.yedpay_wechat.setText(flb_grabpay_);
            this.yedpay_octopus.setText(flb_Alipay_);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cancelTextView(int v) {
        this.yedpay_cancel.setVisibility(v);
    }
}
