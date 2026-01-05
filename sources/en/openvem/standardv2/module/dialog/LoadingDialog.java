package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import en.openvem.standardv3.R;
import java.util.Map;
import pl.droidsonroids.gif.GifImageView;

/* loaded from: classes3.dex */
public class LoadingDialog extends Dialog {
    private String TAG;
    private Context context;
    private Map<String, Object> data;
    private GifImageView dialog_loading;
    private TextView dialog_text;
    private LoginNewDialog loginDialog;
    private String text;

    public LoadingDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
    }

    public LoadingDialog(Context context, String text) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        this.text = text;
        initView();
    }

    public LoadingDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.data = data;
        this.context = context;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    public void initView() {
        setContentView(R.layout.dialog_loading);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_text = (TextView) findViewById(R.id.dialog_text);
        this.dialog_loading = (GifImageView) findViewById(R.id.dialog_loading);
        TextView tv_lg = (TextView) findViewById(R.id.tv_lg);
        tv_lg.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.dialog.LoadingDialog.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                LoadingDialog.this.showLoginDialog();
                return false;
            }
        });
    }

    public void cancelPlay(boolean play) {
    }

    public void setText(String msg) {
        this.dialog_text.setText(msg);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        LoginNewDialog loginNewDialog = this.loginDialog;
        if (loginNewDialog != null) {
            loginNewDialog.dismiss();
            this.loginDialog = null;
        }
        Log.e(this.TAG, "dismiss");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLoginDialog() {
        LoginNewDialog loginNewDialog = this.loginDialog;
        if (loginNewDialog != null) {
            loginNewDialog.dismiss();
            this.loginDialog = null;
        }
        LoginNewDialog loginNewDialog2 = new LoginNewDialog(this.context);
        this.loginDialog = loginNewDialog2;
        loginNewDialog2.setCancelable(false);
        this.loginDialog.show();
    }
}
