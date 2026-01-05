package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.airbnb.lottie.LottieAnimationView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.utils.KeypadFocus;
import en.openvem.standardv3.R;
import java.util.Map;

/* loaded from: classes3.dex */
public class QrDialog extends Dialog {
    private Context context;
    private Map<String, Object> data;
    private ImageView qr_image_exit;
    public TextView waimao_settlement_error;
    public ImageView waimao_settlement_image;
    public LottieAnimationView waimao_settlement_loading;
    public TextView waimao_settlement_payment_time_font;
    public TextView waimao_settlement_payment_wait;

    public QrDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.context = context;
        initView();
    }

    public QrDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.data = data;
        this.context = context;
        initView();
    }

    public void initView() {
        setContentView(R.layout.dialog_qr);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.waimao_settlement_image = (ImageView) findViewById(R.id.waimao_settlement_image);
        this.waimao_settlement_loading = (LottieAnimationView) findViewById(R.id.waimao_settlement_loading);
        this.waimao_settlement_error = (TextView) findViewById(R.id.waimao_settlement_error);
        this.waimao_settlement_payment_time_font = (TextView) findViewById(R.id.waimao_settlement_payment_time_font);
        this.waimao_settlement_payment_wait = (TextView) findViewById(R.id.waimao_settlement_payment_wait);
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.QrDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                QrDialog.this.dismiss();
            }
        });
    }

    public void updateLanguage() {
        String wait_ = Language.getProperties_new("wait_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_wait.setText(wait_);
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new KeypadFocus().NummericeKeypad(this.context, this.qr_image_exit);
        Log.e("CashDialog", "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        this.waimao_settlement_loading.cancelAnimation();
        Log.e("CashDialog", "dismiss");
    }
}
