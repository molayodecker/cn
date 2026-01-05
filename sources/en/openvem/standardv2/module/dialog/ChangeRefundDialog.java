package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.TextView;
import android_serialport_api.m801x.CallBack.MdbZero;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Map;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public class ChangeRefundDialog extends Dialog {
    public String changeRefund_Num;
    private Runnable checkStatusTask;
    private Context context;
    private Map<String, Object> data;
    private Handler handler;
    public boolean isNeedShow;
    public String type;
    public String type_Change;
    public String type_Refund;
    public TextView waimao_error;
    public TextView waimao_settlement_Change_num;
    private TextView waimao_settlement_payment_wait;

    public ChangeRefundDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.type = "";
        this.changeRefund_Num = "";
        this.handler = new Handler(Looper.getMainLooper());
        this.type_Refund = "type_Refund";
        this.type_Change = "type_Change";
        this.isNeedShow = false;
        this.context = context;
        initView();
    }

    public void setType(String type) {
        this.type = type;
    }

    public void onStart_EventBus() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    public void onStop_EventBus() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    public void show_changeRefund_Num(String changeRefund_Num) throws IOException {
        String change_or_refund_in_progress_ = Language.getProperties_new("change_or_refund_in_progress_" + ConfigUtil.select_Language);
        this.waimao_settlement_Change_num.setText(change_or_refund_in_progress_ + ConfigUtil.currency + changeRefund_Num);
        StringBuilder sb = new StringBuilder();
        sb.append("wait_");
        sb.append(ConfigUtil.select_Language);
        String wait_ = Language.getProperties_new(sb.toString());
        this.waimao_settlement_payment_wait.setText(wait_);
        this.waimao_error.setText("");
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MdbZero m) {
        try {
            String please_contact_service_ = Language.getProperties_new("please_contact_service_" + ConfigUtil.select_Language);
            String Completed_ = Language.getProperties_new("Completed_" + ConfigUtil.select_Language);
            String error_insufficient_change_ = Language.getProperties_new("error_insufficient_change_" + ConfigUtil.select_Language);
            this.waimao_settlement_payment_wait.setText(Completed_);
            if (m.getCashNotRefunded_amount() > 0.0d) {
                String errMsg = error_insufficient_change_ + ConfigUtil.currency + m.getCashNotRefunded_amount() + "\n" + please_contact_service_;
                this.waimao_error.setText(errMsg);
            }
            String errMsg2 = this.type;
            if (errMsg2.equals(this.type_Refund)) {
                delay_dismiss(3);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delay_dismiss(int time) {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.dialog.ChangeRefundDialog.1
            @Override // java.lang.Runnable
            public void run() {
                ChangeRefundDialog.this.dismiss();
            }
        }, time * 1000);
    }

    public ChangeRefundDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.type = "";
        this.changeRefund_Num = "";
        this.handler = new Handler(Looper.getMainLooper());
        this.type_Refund = "type_Refund";
        this.type_Change = "type_Change";
        this.isNeedShow = false;
        this.data = data;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.dialog_change_refund);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        this.waimao_settlement_Change_num = (TextView) findViewById(R.id.waimao_settlement_Change_num);
        this.waimao_error = (TextView) findViewById(R.id.waimao_error);
    }

    public void updateLanguage() {
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e("ChangeRefundDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        onStop_EventBus();
        Log.e("ChangeRefundDialog", "dismiss");
    }
}
