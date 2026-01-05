package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.TextView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes3.dex */
public class MyToastDialog extends Dialog {
    private String TAG;
    private TextView cash_dialog_msg;
    private Context context;
    private Handler handler;
    private Timer timer;

    public MyToastDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    public void initView() {
        setContentView(R.layout.eplay_toast);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.cash_dialog_msg = (TextView) findViewById(R.id.tv_toast);
        this.handler = new Handler(Looper.myLooper());
    }

    public void setCash_dialog_msg(String msg) {
        this.cash_dialog_msg.setText(msg);
        dismissTimer();
    }

    private void dismissTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer.purge();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.MyToastDialog.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                MyToastDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.MyToastDialog.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MyToastDialog.this.dismiss();
                    }
                });
            }
        }, 3000L);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer.purge();
            this.timer = null;
        }
        this.handler.removeCallbacksAndMessages(null);
        ToastUtil.getInstance().dismissDialog();
        Log.e(this.TAG, "dismiss");
    }
}
