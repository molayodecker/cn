package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.Map;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class CouponsDialog extends Dialog implements View.OnClickListener {
    private String TAG;
    private Context context;
    private Map<String, Object> data;
    private String order_no;
    private String resultText;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f5tv;
    private int[] tvId;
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
    private LinearLayout tv_pickgoods_cancel;
    private TextView tv_pickgoods_show;
    private TextView tv_pickgoods_sure;

    public CouponsDialog(Context context, String order_no) {
        super(context, R.style.loadingDialogStyle);
        this.resultText = "";
        this.TAG = "CouponsDialog";
        this.f5tv = new TextView[]{this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
        this.tvId = new int[]{R.id.tv_pickgoods_0, R.id.tv_pickgoods_1, R.id.tv_pickgoods_2, R.id.tv_pickgoods_3, R.id.tv_pickgoods_4, R.id.tv_pickgoods_5, R.id.tv_pickgoods_6, R.id.tv_pickgoods_7, R.id.tv_pickgoods_8, R.id.tv_pickgoods_9, R.id.tv_pickgoods_sure};
        this.context = context;
        this.order_no = order_no;
    }

    public CouponsDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.resultText = "";
        this.TAG = "CouponsDialog";
        this.f5tv = new TextView[]{this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
        this.tvId = new int[]{R.id.tv_pickgoods_0, R.id.tv_pickgoods_1, R.id.tv_pickgoods_2, R.id.tv_pickgoods_3, R.id.tv_pickgoods_4, R.id.tv_pickgoods_5, R.id.tv_pickgoods_6, R.id.tv_pickgoods_7, R.id.tv_pickgoods_8, R.id.tv_pickgoods_9, R.id.tv_pickgoods_sure};
        this.data = data;
        this.context = context;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pickup_dialog);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        TextView pickup_back = (TextView) findViewById(R.id.pickup_back);
        pickup_back.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.CouponsDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CouponsDialog.this.dismiss();
            }
        });
        initId();
        initOnclick();
        Log.e("CouponsDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e("CouponsDialog", "dismiss");
    }

    public void initId() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f5tv;
            if (i < textViewArr.length) {
                textViewArr[i] = (TextView) findViewById(this.tvId[i]);
                i++;
            } else {
                this.tv_pickgoods_cancel = (LinearLayout) findViewById(R.id.tv_pickgoods_cancel);
                TextView textView = (TextView) findViewById(R.id.tv_pickgoods_show);
                this.tv_pickgoods_show = textView;
                textView.setText(this.context.getResources().getText(R.string.pickgoods_couponcode_goodscode));
                return;
            }
        }
    }

    private void initOnclick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f5tv;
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
    public void onClick(View v) throws JSONException {
        switch (v.getId()) {
            case R.id.tv_pickgoods_0 /* 2131297544 */:
                addNumber(0);
                break;
            case R.id.tv_pickgoods_1 /* 2131297545 */:
                addNumber(1);
                break;
            case R.id.tv_pickgoods_2 /* 2131297546 */:
                addNumber(2);
                break;
            case R.id.tv_pickgoods_3 /* 2131297547 */:
                addNumber(3);
                break;
            case R.id.tv_pickgoods_4 /* 2131297548 */:
                addNumber(4);
                break;
            case R.id.tv_pickgoods_5 /* 2131297549 */:
                addNumber(5);
                break;
            case R.id.tv_pickgoods_6 /* 2131297550 */:
                addNumber(6);
                break;
            case R.id.tv_pickgoods_7 /* 2131297551 */:
                addNumber(7);
                break;
            case R.id.tv_pickgoods_8 /* 2131297552 */:
                addNumber(8);
                break;
            case R.id.tv_pickgoods_9 /* 2131297553 */:
                addNumber(9);
                break;
            case R.id.tv_pickgoods_cancel /* 2131297554 */:
                backSpoace();
                break;
            case R.id.tv_pickgoods_sure /* 2131297556 */:
                String code = this.tv_pickgoods_show.getText().toString();
                Log.e("code", code);
                if (code.equals("") || code.equals("请输入优惠码")) {
                    this.tv_pickgoods_show.setText("请输入优惠码");
                    this.resultText = "";
                    ToastUtil.showToast(this.context, "请输入优惠码");
                    break;
                } else {
                    doPay(this.order_no, code);
                    break;
                }
                break;
        }
    }

    private void backSpoace() {
        if (this.resultText.length() > 0) {
            String str = this.resultText;
            this.resultText = str.substring(0, str.length() - 1);
        }
        if (this.resultText.length() >= 1) {
            this.tv_pickgoods_show.setText(this.resultText);
        } else {
            this.tv_pickgoods_show.setText(this.context.getResources().getText(R.string.pickgoods_couponcode_goodscode));
        }
    }

    private void addNumber(int num) {
        if (this.resultText.length() < 20) {
            String str = this.resultText + num;
            this.resultText = str;
            this.tv_pickgoods_show.setText(str);
            return;
        }
        ToastUtil.showToast(this.context, "优惠码不能超过20位");
    }

    private void doPay(String order_no, String voucher_code) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", order_no);
            boot.put("pay_code", "voucher");
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            boot.put("voucher_code", voucher_code);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.e(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.CouponsDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(CouponsDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(CouponsDialog.this.context, msg);
                    } else {
                        OrderNew.getInstance().stopOrderTimer();
                        ConfigUtil.order_satus = "voucher";
                        CouponsDialog.this.dismiss();
                        PayCallBack.success();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(CouponsDialog.this.context, "请在网络状态良好下兑换");
            }
        });
    }
}
