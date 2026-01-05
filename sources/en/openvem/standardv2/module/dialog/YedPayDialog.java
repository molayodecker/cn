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
import en.openvem.standardv2.module.dialog.presenter.YedPayPresenter;
import en.openvem.standardv2.module.dialog.view.YedPayInterface;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;

/* loaded from: classes3.dex */
public class YedPayDialog extends Dialog implements View.OnClickListener, YedPayInterface {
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
    public int pay_pos;
    private ImageView qr_image_exit;
    private ImageView qr_image_exit1;
    private TextView[] textViews;
    private int[] tv_id;
    public YedPayPresenter yedPayPresenter;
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

    public YedPayDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.pay_pos = 0;
        this.tv_id = new int[]{R.id.yedpay_visa, R.id.yedpay_mastercard, R.id.yedpay_alipay, R.id.yedpay_wechat, R.id.yedpay_octopus, R.id.yedpay_unionpay, R.id.yedpay_unionpay_qr_code};
        this.textViews = new TextView[]{this.yedpay_visa, this.yedpay_mastercard, this.yedpay_alipay, this.yedpay_wechat, this.yedpay_octopus, this.yedpay_unionpay, this.yedpay_unionpay_qr_code};
        this.context = context;
        initView();
        initLanguageView();
    }

    public YedPayDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.pay_pos = 0;
        this.tv_id = new int[]{R.id.yedpay_visa, R.id.yedpay_mastercard, R.id.yedpay_alipay, R.id.yedpay_wechat, R.id.yedpay_octopus, R.id.yedpay_unionpay, R.id.yedpay_unionpay_qr_code};
        this.textViews = new TextView[]{this.yedpay_visa, this.yedpay_mastercard, this.yedpay_alipay, this.yedpay_wechat, this.yedpay_octopus, this.yedpay_unionpay, this.yedpay_unionpay_qr_code};
        this.context = context;
        initView();
        initLanguageView();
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

    @Override // android.app.Dialog, android.content.DialogInterface, en.openvem.standardv2.module.dialog.view.YedPayInterface
    public void dismiss() {
        super.dismiss();
        this.yedPayPresenter.getYedPayPaymentsCancel();
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        setContentView(R.layout.dialog_yedpay_select);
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
                this.yedPayPresenter = new YedPayPresenter(this.context, this);
                initLanguageView();
                return;
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws IOException {
        switch (view.getId()) {
            case R.id.qr_image_exit /* 2131297215 */:
            case R.id.qr_image_exit1 /* 2131297216 */:
            case R.id.yedpay_select_cancel /* 2131297849 */:
                dismiss();
                break;
            case R.id.yedpay_alipay /* 2131297841 */:
                this.pay_pos = 2;
                tvOnclick();
                break;
            case R.id.yedpay_cancel /* 2131297842 */:
                this.yedPayPresenter.getYedPayPaymentsCancel();
                dismiss();
                break;
            case R.id.yedpay_confirm /* 2131297846 */:
                this.yedPayPresenter.getYedPayHeath(this.amount, this.pay_pos);
                this.yedPayPresenter.startCancelTimer();
                break;
            case R.id.yedpay_mastercard /* 2131297847 */:
                this.pay_pos = 1;
                tvOnclick();
                break;
            case R.id.yedpay_octopus /* 2131297848 */:
                this.pay_pos = 4;
                tvOnclick();
                break;
            case R.id.yedpay_unionpay /* 2131297852 */:
                this.pay_pos = 5;
                tvOnclick();
                break;
            case R.id.yedpay_unionpay_qr_code /* 2131297853 */:
                this.pay_pos = 6;
                tvOnclick();
                break;
            case R.id.yedpay_visa /* 2131297854 */:
                this.pay_pos = 0;
                tvOnclick();
                break;
            case R.id.yedpay_wechat /* 2131297855 */:
                this.pay_pos = 3;
                tvOnclick();
                break;
        }
    }

    @Override // en.openvem.standardv2.module.dialog.view.YedPayInterface
    public void showSelectPay() {
        this.yedpay_select_payment.setVisibility(0);
        this.yedpay_cancel_payment.setVisibility(8);
        tvOnclick_first();
    }

    @Override // en.openvem.standardv2.module.dialog.view.YedPayInterface
    public void showCancelPay(String msg) {
        this.yedpay_select_payment.setVisibility(8);
        this.yedpay_cancel_payment.setVisibility(0);
        this.yedpay_cancel_msg.setText(msg);
    }

    private void tvOnclick() {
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
        for (int i = 0; i < this.tv_id.length; i++) {
            if (i == 0) {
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
    }

    @Override // en.openvem.standardv2.module.dialog.view.YedPayInterface
    public void cancelTextView(int v) {
        this.yedpay_cancel.setVisibility(v);
    }
}
