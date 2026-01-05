package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import en.openvem.standardv2.module.main.activity_set.ItemSetShippingWayActivity;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ShoppingWayDialog extends Dialog {
    private String TAG;
    private Context context;
    private TextView reboot_msg;
    private int style;
    private int template_id;

    public ShoppingWayDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
    }

    public ShoppingWayDialog(Context context, int style, int template_id) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        this.style = style;
        this.template_id = template_id;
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
        dialog_reboot_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.ShoppingWayDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ShoppingWayDialog.this.dismiss();
            }
        });
        TextView dialog_reboot_sure = (TextView) findViewById(R.id.dialog_reboot_sure);
        dialog_reboot_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.ShoppingWayDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (ShoppingWayDialog.this.context instanceof ItemSetShippingWayActivity) {
                    ((ItemSetShippingWayActivity) ShoppingWayDialog.this.context).changeFloor(ShoppingWayDialog.this.style, ShoppingWayDialog.this.template_id);
                }
            }
        });
    }
}
