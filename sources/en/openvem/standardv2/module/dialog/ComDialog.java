package en.openvem.standardv2.module.dialog;

import android.app.AlarmManager;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.main.activity_set.ItemSetAgeComActivity;
import en.openvem.standardv2.module.main.activity_set.ItemSetCardSetActivity;
import en.openvem.standardv2.module.main.activity_set.ItemSetDriverSerialActivity;
import en.openvem.standardv2.module.main.activity_set.ItemSetScreenActivity;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import org.eclipse.paho.client.mqttv3.internal.ClientDefaults;

/* loaded from: classes3.dex */
public class ComDialog extends Dialog {
    private String TAG;
    private String com_name;
    private Context context;
    private TextView reboot_msg;
    private int style;

    public ComDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
    }

    public ComDialog(Context context, int style, String com_name) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        this.style = style;
        this.com_name = com_name;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    public void setReboot_msg(String msg) {
        this.reboot_msg.setText(msg);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        setContentView(R.layout.dialog_reboot);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        TextView dialog_reboot_cancel = (TextView) findViewById(R.id.dialog_reboot_cancel);
        this.reboot_msg = (TextView) findViewById(R.id.reboot_msg);
        dialog_reboot_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.ComDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ComDialog.this.dismiss();
            }
        });
        TextView dialog_reboot_sure = (TextView) findViewById(R.id.dialog_reboot_sure);
        dialog_reboot_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.ComDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws NumberFormatException {
                if (ComDialog.this.context instanceof ItemSetDriverSerialActivity) {
                    ((ItemSetDriverSerialActivity) ComDialog.this.context).select(ComDialog.this.style, ComDialog.this.com_name);
                    return;
                }
                if (ComDialog.this.context instanceof ItemSetCardSetActivity) {
                    ((ItemSetCardSetActivity) ComDialog.this.context).select(ComDialog.this.style, ComDialog.this.com_name);
                    return;
                }
                if (ComDialog.this.context instanceof ItemSetAgeComActivity) {
                    ((ItemSetAgeComActivity) ComDialog.this.context).select(ComDialog.this.style, ComDialog.this.com_name);
                    return;
                }
                if (ComDialog.this.context instanceof ItemSetScreenActivity) {
                    try {
                        int status_screen = Integer.parseInt(ComDialog.this.com_name);
                        ((ItemSetScreenActivity) ComDialog.this.context).select(ComDialog.this.style, status_screen);
                        ComDialog.this.restartApplication();
                    } catch (Exception e) {
                        e.printStackTrace();
                        ToastUtil.showToast(ComDialog.this.context, e.toString());
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restartApplication() {
        MyApplication.getInstance().exit();
        Intent mStartActivity = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        PendingIntent restartIntent = PendingIntent.getActivity(this.context.getApplicationContext(), 123456, mStartActivity, ClientDefaults.MAX_MSG_SIZE);
        AlarmManager mgr = (AlarmManager) this.context.getSystemService(NotificationCompat.CATEGORY_ALARM);
        mgr.set(1, System.currentTimeMillis() + 1000, restartIntent);
        System.exit(0);
    }
}
