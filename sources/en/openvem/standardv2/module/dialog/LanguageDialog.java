package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class LanguageDialog extends Dialog {
    private String TAG;
    private Context context;
    private EditText language_msg;

    public LanguageDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_language);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        TextView dialog_reboot_cancel = (TextView) findViewById(R.id.dialog_language_cancel);
        dialog_reboot_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.LanguageDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                LanguageDialog.this.dismiss();
            }
        });
        this.language_msg = (EditText) findViewById(R.id.language_msg);
        TextView dialog_reboot_sure = (TextView) findViewById(R.id.dialog_language_sure);
        dialog_reboot_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.LanguageDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                String language = LanguageDialog.this.language_msg.getText().toString();
                if (TextUtils.isEmpty(language)) {
                    ToastUtil.showToast(LanguageDialog.this.context, "The language setting cannot be empty");
                    return;
                }
                DataSql dataSql = new DataSql(LanguageDialog.this.context);
                dataSql.saveConfigValue("language", language);
                dataSql.Close();
                LanguageDialog.this.dismiss();
            }
        });
        Log.e("LanguageDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e("LanguageDialog", "dismiss");
    }
}
