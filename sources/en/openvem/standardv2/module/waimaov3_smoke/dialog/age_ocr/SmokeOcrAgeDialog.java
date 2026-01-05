package en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.utils.ViewUtil;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes3.dex */
public class SmokeOcrAgeDialog extends Dialog {
    private String TAG;
    private Context context;
    private TextView dialog_age_card;
    private TextView dialog_age_license;
    private TextView dialog_age_msg;
    private TextView dialog_age_time;
    private TextView dialog_age_title;
    private int pos;
    private ImageView qr_image_exit;
    private SmokeOcrAgeScanDialog scanDialog;
    private int time;
    private Timer timer;
    private View view;

    static /* synthetic */ int access$110(SmokeOcrAgeDialog x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public void setPos_View(int pos, View view) {
        this.pos = pos;
        this.view = view;
    }

    public SmokeOcrAgeDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.time = R2.attr.flow_firstHorizontalBias;
        this.context = context;
        initView();
        initLanguageView();
    }

    public SmokeOcrAgeDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.time = R2.attr.flow_firstHorizontalBias;
        this.context = context;
        initView();
        initLanguageView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoHome.resetTime();
        } else if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).waimaoHome.resetTime();
        }
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            setContentView(R.layout.smoke_dialog_ocr_age);
        } else if (context instanceof WaimaoV3Activity) {
            setContentView(R.layout.dialog_ocr_age);
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_age_license = (TextView) findViewById(R.id.dialog_age_license);
        this.dialog_age_card = (TextView) findViewById(R.id.dialog_age_card);
        this.dialog_age_title = (TextView) findViewById(R.id.dialog_age_title);
        this.dialog_age_msg = (TextView) findViewById(R.id.dialog_age_msg);
        this.dialog_age_time = (TextView) findViewById(R.id.dialog_age_time);
        this.dialog_age_license.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SmokeOcrAgeDialog.this.dismiss();
                SmokeOcrAgeDialog.this.showScanDialog(2);
            }
        });
        ImageView imageView = (ImageView) findViewById(R.id.qr_image_exit);
        this.qr_image_exit = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeOcrAgeDialog.this.dismiss();
            }
        });
        this.dialog_age_card.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SmokeOcrAgeDialog.this.dismiss();
                SmokeOcrAgeDialog.this.showScanDialog(1);
            }
        });
        ViewUtil.setTextViewStyles(this.dialog_age_card);
        ViewUtil.setTextViewStyles(this.dialog_age_license);
    }

    public void initLanguageView() {
        String ocr_title_ = Language.getProperties_new("ocr_title_" + ConfigUtil.select_Language);
        this.dialog_age_title.setText(ocr_title_);
        String ocr_scan_ = Language.getProperties_new("ocr_scan_" + ConfigUtil.select_Language);
        this.dialog_age_msg.setText(ocr_scan_);
        String ocr_license_ = Language.getProperties_new("ocr_license_" + ConfigUtil.select_Language);
        this.dialog_age_license.setText(ocr_license_);
        String ocr_card_ = Language.getProperties_new("ocr_card_" + ConfigUtil.select_Language);
        this.dialog_age_card.setText(ocr_card_);
        startTimer();
    }

    private void startTimer() {
        this.time = 60;
        String time_msg = this.time + "s";
        this.dialog_age_time.setText(time_msg);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeOcrAgeDialog.access$110(SmokeOcrAgeDialog.this);
                if (SmokeOcrAgeDialog.this.time <= 0) {
                    SmokeOcrAgeDialog.this.dialog_age_time.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SmokeOcrAgeDialog.this.dismiss();
                        }
                    });
                }
                final String time_msg2 = SmokeOcrAgeDialog.this.time + "s";
                SmokeOcrAgeDialog.this.dialog_age_time.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog.4.2
                    @Override // java.lang.Runnable
                    public void run() {
                        SmokeOcrAgeDialog.this.dialog_age_time.setText(time_msg2);
                    }
                });
            }
        }, 1000L, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showScanDialog(int type) {
        SmokeOcrAgeScanDialog smokeOcrAgeScanDialog = this.scanDialog;
        if (smokeOcrAgeScanDialog != null) {
            smokeOcrAgeScanDialog.dismiss();
            this.scanDialog = null;
        }
        SmokeOcrAgeScanDialog smokeOcrAgeScanDialog2 = new SmokeOcrAgeScanDialog(this.context);
        this.scanDialog = smokeOcrAgeScanDialog2;
        smokeOcrAgeScanDialog2.setCancelable(false);
        this.scanDialog.setType(type);
        this.scanDialog.setPos_View(this.pos, this.view);
        if (!this.scanDialog.isShowing()) {
            this.scanDialog.show();
            this.scanDialog.initLanguageView();
        }
    }
}
