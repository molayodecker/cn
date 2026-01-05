package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import com.tuyenmonkey.mkloader.MKLoader;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class CleanDialog extends Dialog {
    private String TAG;
    private ImageView clean_image;
    private MKLoader clean_loading;
    private TextView clean_text;
    private Context context;

    public CleanDialog(Context context) {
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

    public void setShowMsg(String msg) {
        this.clean_loading.setVisibility(0);
        this.clean_image.setVisibility(8);
        this.clean_text.setText(msg);
    }

    public void setDismissMsg(String msg) {
        this.clean_loading.setVisibility(4);
        this.clean_image.setVisibility(0);
        this.clean_text.setText(msg);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        setContentView(R.layout.dialog_clean);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.clean_image = (ImageView) findViewById(R.id.clean_image);
        this.clean_loading = (MKLoader) findViewById(R.id.clean_loading);
        this.clean_text = (TextView) findViewById(R.id.clean_text);
    }
}
