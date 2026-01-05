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
public class SmokeOcrSuccessDialog extends Dialog {
    private String TAG;
    private Context context;
    private TextView dialog_age_title;
    private ImageView pic_done;
    private TextView pic_done_tv;
    private int pos;
    private int time;
    private Timer timer;
    private View view;

    public void setPos_View(int pos, View view) {
        this.pos = pos;
        this.view = view;
    }

    public SmokeOcrSuccessDialog(Context context) throws IOException {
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
            setContentView(R.layout.smoke_dialog_ocr_success);
        } else if (context instanceof WaimaoV3Activity) {
            setContentView(R.layout.dialog_ocr_success);
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_age_title = (TextView) findViewById(R.id.dialog_age_title);
        this.pic_done_tv = (TextView) findViewById(R.id.pic_done_tv);
        this.pic_done = (ImageView) findViewById(R.id.pic_done);
    }

    public void initLanguageView() throws IOException {
        String ocr_success_ = Language.getProperties_new("ocr_success_" + ConfigUtil.select_Language);
        this.dialog_age_title.setText(ocr_success_);
        String ocr_success_msg_ = Language.getProperties_new("ocr_success_msg_" + ConfigUtil.select_Language);
        this.pic_done_tv.setText(ocr_success_msg_);
    }

    public void startTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.timer = new Timer();
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).waimaoHome.stopTime();
        } else if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoHome.stopTime();
        }
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrSuccessDialog.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeOcrSuccessDialog.this.pic_done.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrSuccessDialog.1.1
                    @Override // java.lang.Runnable
                    public void run() throws IllegalStateException, IOException, IllegalArgumentException {
                        SmokeOcrSuccessDialog.this.startCleanTimer();
                    }
                });
            }
        }, 3000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startCleanTimer() throws IllegalStateException, IOException, IllegalArgumentException {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.timer = new Timer();
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).playMusic("hg_card_pick_clear.mp3");
            this.pic_done.setImageResource(R.mipmap.pay_done_clean);
        } else if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).playMusic("hg_card_pick_clear.mp3");
            this.pic_done.setImageResource(R.mipmap.pic_done_clean);
        }
        String ocr_clean_ = Language.getProperties_new("ocr_clean_" + ConfigUtil.select_Language);
        this.dialog_age_title.setText(ocr_clean_);
        String ocr_clean_msg_ = Language.getProperties_new("ocr_clean_msg_" + ConfigUtil.select_Language);
        this.pic_done_tv.setText(ocr_clean_msg_);
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrSuccessDialog.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeOcrSuccessDialog.this.pic_done.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrSuccessDialog.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!(SmokeOcrSuccessDialog.this.context instanceof SmokeWaimaoV3Activity)) {
                            if (SmokeOcrSuccessDialog.this.context instanceof WaimaoV3Activity) {
                                SmokeOcrSuccessDialog.this.dismiss();
                                if (SmokeOcrSuccessDialog.this.timer != null) {
                                    SmokeOcrSuccessDialog.this.timer.cancel();
                                    SmokeOcrSuccessDialog.this.timer = null;
                                }
                                ((WaimaoV3Activity) SmokeOcrSuccessDialog.this.context).waimaoHome.goBuy(SmokeOcrSuccessDialog.this.pos, SmokeOcrSuccessDialog.this.view);
                                return;
                            }
                            return;
                        }
                        SmokeOcrSuccessDialog.this.dismiss();
                        if (SmokeOcrSuccessDialog.this.timer != null) {
                            SmokeOcrSuccessDialog.this.timer.cancel();
                            SmokeOcrSuccessDialog.this.timer = null;
                        }
                        ((SmokeWaimaoV3Activity) SmokeOcrSuccessDialog.this.context).waimaoHome.goBuy(SmokeOcrSuccessDialog.this.pos, SmokeOcrSuccessDialog.this.view);
                    }
                });
            }
        }, 3000L);
    }
}
