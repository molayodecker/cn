package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class GiftHelpDialog extends Dialog {
    private String TAG;
    private Context context;

    public GiftHelpDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gift_help);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        TextView textView = (TextView) findViewById(R.id.gift_know);
        TextView gift_phone = (TextView) findViewById(R.id.gift_phone);
        Log.i(this.TAG, "ConfigUtil.system_phone:" + ConfigUtil.system_phone);
        gift_phone.setText(ConfigUtil.system_phone);
        textView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.GiftHelpDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GiftHelpDialog.this.dismiss();
            }
        });
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e(this.TAG, "dismiss");
    }
}
