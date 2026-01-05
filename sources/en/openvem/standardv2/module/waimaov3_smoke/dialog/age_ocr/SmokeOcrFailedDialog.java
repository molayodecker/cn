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
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes3.dex */
public class SmokeOcrFailedDialog extends Dialog {
    private String TAG;
    private exitInterface anInterface;
    private Context context;
    private TextView dialog_age_exit;
    private TextView dialog_age_rescan;
    private TextView dialog_age_title;
    private ImageView pic_done;
    private TextView pic_done_tv;
    private int pos;
    private int time;
    private Timer timer;
    private View view;

    public interface exitInterface {
        void OnExit(View var1);

        void OnRescan(View var1);
    }

    public void setPos_View(int pos, View view) {
        this.pos = pos;
        this.view = view;
    }

    public SmokeOcrFailedDialog(Context context) throws IOException {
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
            setContentView(R.layout.smoke_dialog_ocr_fault);
        } else if (context instanceof WaimaoV3Activity) {
            setContentView(R.layout.dialog_ocr_fault);
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_age_title = (TextView) findViewById(R.id.dialog_age_title);
        this.pic_done_tv = (TextView) findViewById(R.id.pic_done_tv);
        this.pic_done = (ImageView) findViewById(R.id.pic_done);
        this.dialog_age_rescan = (TextView) findViewById(R.id.dialog_age_rescan);
        this.dialog_age_exit = (TextView) findViewById(R.id.dialog_age_exit);
        this.dialog_age_rescan.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SmokeOcrFailedDialog.this.anInterface != null) {
                    SmokeOcrFailedDialog.this.anInterface.OnRescan(view);
                }
            }
        });
        this.dialog_age_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (SmokeOcrFailedDialog.this.anInterface != null) {
                    SmokeOcrFailedDialog.this.anInterface.OnExit(view);
                }
            }
        });
    }

    public void initLanguageView() throws IOException {
        String ocr_fault_ = Language.getProperties_new("ocr_fault_" + ConfigUtil.select_Language);
        this.dialog_age_title.setText(ocr_fault_);
        String ocr_age_rescan_ = Language.getProperties_new("ocr_age_rescan_" + ConfigUtil.select_Language);
        String ocr_age_exit_ = Language.getProperties_new("ocr_age_exit_" + ConfigUtil.select_Language);
        this.dialog_age_rescan.setText(ocr_age_rescan_);
        this.dialog_age_exit.setText(ocr_age_exit_);
    }

    public void startTimer(String error) {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.timer = new Timer();
        this.pic_done_tv.setText(error);
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).waimaoHome.stopTime();
        } else if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoHome.stopTime();
        }
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeOcrFailedDialog.this.pic_done.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SmokeOcrFailedDialog.this.anInterface != null) {
                            SmokeOcrFailedDialog.this.anInterface.OnExit(SmokeOcrFailedDialog.this.view);
                        }
                    }
                });
            }
        }, 10000L);
    }

    public void setOnExit(exitInterface onExit) {
        this.anInterface = onExit;
    }
}
