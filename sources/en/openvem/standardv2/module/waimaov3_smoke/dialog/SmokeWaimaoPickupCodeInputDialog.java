package en.openvem.standardv2.module.waimaov3_smoke.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.module.CallBack.CashCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmokeWaimaoPickupCodeInputDialog extends Dialog implements View.OnClickListener {
    private String TAG;
    private Context context;
    private String order_no;
    private ImageView rappel_input_exit;
    private TextView rappel_input_ps_eight;
    private TextView rappel_input_ps_five;
    private TextView rappel_input_ps_four;
    private TextView rappel_input_ps_one;
    private TextView rappel_input_ps_seen;
    private TextView rappel_input_ps_six;
    private TextView rappel_input_ps_three;
    private TextView rappel_input_ps_two;
    private TextView rappel_input_title;
    private TextView rappel_input_title_notice;
    private String resultText;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f16tv;
    private int[] tvId;
    private int[] tvPsId;
    private TextView tv_pickgoods_0;
    private TextView tv_pickgoods_1;
    private TextView tv_pickgoods_2;
    private TextView tv_pickgoods_3;
    private TextView tv_pickgoods_4;
    private TextView tv_pickgoods_5;
    private TextView tv_pickgoods_6;
    private TextView tv_pickgoods_7;
    private TextView tv_pickgoods_8;
    private TextView tv_pickgoods_9;
    private ConstraintLayout tv_pickgoods_cancel;
    private TextView tv_pickgoods_sure;
    private TextView[] tv_ps;

    public SmokeWaimaoPickupCodeInputDialog(Context context) throws IOException {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.order_no = "";
        this.f16tv = new TextView[]{this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
        this.tv_ps = new TextView[]{this.rappel_input_ps_one, this.rappel_input_ps_two, this.rappel_input_ps_three, this.rappel_input_ps_four, this.rappel_input_ps_five, this.rappel_input_ps_six, this.rappel_input_ps_seen, this.rappel_input_ps_eight};
        this.tvId = new int[]{R.id.waimao_pick_up_goods_0, R.id.waimao_pick_up_goods_1, R.id.waimao_pick_up_goods_2, R.id.waimao_pick_up_goods_3, R.id.waimao_pick_up_goods_4, R.id.waimao_pick_up_goods_5, R.id.waimao_pick_up_goods_6, R.id.waimao_pick_up_goods_7, R.id.waimao_pick_up_goods_8, R.id.waimao_pick_up_goods_9, R.id.rappel_input_enter};
        this.tvPsId = new int[]{R.id.rappel_input_ps_one, R.id.rappel_input_ps_two, R.id.rappel_input_ps_three, R.id.rappel_input_ps_four, R.id.rappel_input_ps_five, R.id.rappel_input_ps_six, R.id.rappel_input_ps_seen, R.id.rappel_input_ps_eight};
        this.resultText = "";
        this.context = context;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e(this.TAG, "dismiss");
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public void initView() throws IOException {
        setContentView(R.layout.smoke_waimao_layout_pickupcode_input);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        ImageView imageView = (ImageView) findViewById(R.id.rappel_input_exit);
        this.rappel_input_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoPickupCodeInputDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeWaimaoPickupCodeInputDialog.this.dismiss();
            }
        });
        initId();
        initOnclick();
    }

    public void initId() throws IOException {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f16tv;
            if (i >= textViewArr.length) {
                break;
            }
            textViewArr[i] = (TextView) findViewById(this.tvId[i]);
            if (i == 10) {
                String sure = Language.getProperties_new("sure_" + ConfigUtil.select_Language);
                this.f16tv[i].setText(sure);
            }
            i++;
        }
        int i2 = 0;
        while (true) {
            TextView[] textViewArr2 = this.tv_ps;
            if (i2 < textViewArr2.length) {
                textViewArr2[i2] = (TextView) findViewById(this.tvPsId[i2]);
                i2++;
            } else {
                this.tv_pickgoods_cancel = (ConstraintLayout) findViewById(R.id.waimao_pick_up_goods_cancel);
                this.rappel_input_title = (TextView) findViewById(R.id.rappel_input_title);
                this.rappel_input_title_notice = (TextView) findViewById(R.id.rappel_input_title_notice);
                return;
            }
        }
    }

    public void initOnclick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f16tv;
            if (i < textViewArr.length) {
                textViewArr[i].setOnClickListener(this);
                i++;
            } else {
                this.tv_pickgoods_cancel.setOnClickListener(this);
                return;
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws JSONException, IOException {
        switch (view.getId()) {
            case R.id.rappel_input_enter /* 2131297229 */:
                rappel();
                break;
            case R.id.waimao_pick_up_goods_0 /* 2131297717 */:
                addNumber(0);
                break;
            case R.id.waimao_pick_up_goods_1 /* 2131297718 */:
                addNumber(1);
                break;
            case R.id.waimao_pick_up_goods_2 /* 2131297719 */:
                addNumber(2);
                break;
            case R.id.waimao_pick_up_goods_3 /* 2131297720 */:
                addNumber(3);
                break;
            case R.id.waimao_pick_up_goods_4 /* 2131297721 */:
                addNumber(4);
                break;
            case R.id.waimao_pick_up_goods_5 /* 2131297722 */:
                addNumber(5);
                break;
            case R.id.waimao_pick_up_goods_6 /* 2131297723 */:
                addNumber(6);
                break;
            case R.id.waimao_pick_up_goods_7 /* 2131297724 */:
                addNumber(7);
                break;
            case R.id.waimao_pick_up_goods_8 /* 2131297725 */:
                addNumber(8);
                break;
            case R.id.waimao_pick_up_goods_9 /* 2131297726 */:
                addNumber(9);
                break;
            case R.id.waimao_pick_up_goods_cancel /* 2131297727 */:
                backSpoace();
                break;
        }
    }

    public void addNumber(int num) {
        int len = this.resultText.length();
        if (len < 6) {
            this.resultText += num;
            switch (len) {
                case 0:
                    this.tv_ps[len].setText(num + "");
                    break;
                case 1:
                    this.tv_ps[len].setText(num + "");
                    break;
                case 2:
                    this.tv_ps[len].setText(num + "");
                    break;
                case 3:
                    this.tv_ps[len].setText(num + "");
                    break;
                case 4:
                    this.tv_ps[len].setText(num + "");
                    break;
                case 5:
                    this.tv_ps[len].setText(num + "");
                    break;
            }
        }
    }

    public void subNumber() {
        int len = this.resultText.length();
        switch (len) {
            case 1:
                this.tv_ps[0].setText("");
                break;
            case 2:
                this.tv_ps[1].setText("");
                break;
            case 3:
                this.tv_ps[2].setText("");
                break;
            case 4:
                this.tv_ps[3].setText("");
                break;
            case 5:
                this.tv_ps[4].setText("");
                break;
            case 6:
                this.tv_ps[5].setText("");
                break;
        }
    }

    public void backSpoace() {
        if (this.resultText.length() >= 1) {
            subNumber();
        }
        if (this.resultText.length() > 0) {
            String str = this.resultText;
            this.resultText = str.substring(0, str.length() - 1);
        }
    }

    public void initLanguageView() {
        try {
            String sure_ = Language.getProperties_new("sure_" + ConfigUtil.select_Language);
            String rappel_input_title_ = Language.getProperties_new("PickupCode_input_title_" + ConfigUtil.select_Language);
            String rappel_input_notice_ = Language.getProperties_new("PickupCode_input_notice_" + ConfigUtil.select_Language);
            this.rappel_input_title.setText(rappel_input_title_);
            this.rappel_input_title_notice.setText(rappel_input_notice_);
            this.f16tv[r3.length - 1].setText(sure_);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void rappel() throws JSONException, IOException {
        String code = this.resultText;
        Log.e("code", code);
        String msg = Language.getProperties_new("enter_code_" + ConfigUtil.select_Language);
        if (TextUtils.isEmpty(code)) {
            this.resultText = "";
            ToastUtil.showToast(this.context, msg);
            return;
        }
        if (code.length() < 6) {
            String msg_error = Language.getProperties_new("pick_error_less_6_" + ConfigUtil.select_Language);
            ToastUtil.showToast(this.context, msg_error);
            return;
        }
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            GetOrderModel getOrderModel = ((WaimaoV3Activity) context).waimaoSettlement.smallAccountPresentCmpl.getGetOrderModel();
            usePickupCode(code, getOrderModel);
        } else if (context instanceof SmokeWaimaoV3Activity) {
            GetOrderModel getOrderModel2 = ((SmokeWaimaoV3Activity) context).waimaoSettlement.smallAccountPresentCmpl.getGetOrderModel();
            usePickupCode(code, getOrderModel2);
        }
    }

    public void usePickupCode(final String order_code, GetOrderModel getOrderModel) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", getOrderModel.getOrder_no());
            boot.put("payment_code", order_code);
            boot.put("pay_code", "payment_code");
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String data = boot.toString();
        Log.e(this.TAG, "data:" + data);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, data);
        LogToFile.d(LogToFile.LOG_COM, "usePickupCode数据:" + data, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoPickupCodeInputDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(SmokeWaimaoPickupCodeInputDialog.this.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(SmokeWaimaoPickupCodeInputDialog.this.context, msg);
                    } else {
                        OrderNew.getInstance().stopOrderTimer();
                        CashCallBack.pay(ConfigUtil.PAY_payment_code);
                        if (SmokeWaimaoPickupCodeInputDialog.this.context instanceof WaimaoV3Activity) {
                            ((WaimaoV3Activity) SmokeWaimaoPickupCodeInputDialog.this.context).waimaoSettlement.dismissWaimaoPickupCodeInputDialog();
                        } else if (SmokeWaimaoPickupCodeInputDialog.this.context instanceof SmokeWaimaoV3Activity) {
                            ((SmokeWaimaoV3Activity) SmokeWaimaoPickupCodeInputDialog.this.context).waimaoSettlement.dismissWaimaoPickupCodeInputDialog();
                        }
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (SmokeWaimaoPickupCodeInputDialog.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) SmokeWaimaoPickupCodeInputDialog.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
                ToastUtil.showToast(SmokeWaimaoPickupCodeInputDialog.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }
}
