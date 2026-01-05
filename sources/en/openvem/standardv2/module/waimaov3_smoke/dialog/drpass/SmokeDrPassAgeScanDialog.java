package en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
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
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrSuccessDialog;
import en.openvem.standardv2.utils.ViewUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import passport.tw.com.util.PassData;
import passport.tw.com.util.PassUtil;
import pl.droidsonroids.gif.GifImageView;

/* loaded from: classes.dex */
public class SmokeDrPassAgeScanDialog extends Dialog {
    private String TAG;
    private Bitmap bitmap;
    private long clickTime;
    String close_drpass_DefaultPass;
    String close_drpass_ShowPhoto;
    private Context context;
    private TextView dialog_age_cancel;
    private TextView dialog_age_enter;
    private TextView dialog_age_rescan;
    private TextView dialog_age_shoot;
    private TextView dialog_age_time;
    private TextView dialog_age_title;
    private TextView dialog_ldentifying;
    private SmokeOcrFailedDialog failedDialog;
    private byte[] imageData;
    private int pos;
    private ImageView qr_image_exit;
    private GifImageView qr_loading;
    private boolean rqResult;
    private SmokeOcrSuccessDialog successDialog;
    private ImageView surfaceView;
    private int time;
    private Timer timer;
    private View view;

    static /* synthetic */ int access$1510(SmokeDrPassAgeScanDialog x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public void setPos_View(int pos, View view) {
        this.pos = pos;
        this.view = view;
    }

    public SmokeDrPassAgeScanDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.time = R2.attr.flow_firstHorizontalBias;
        this.bitmap = null;
        this.imageData = null;
        this.clickTime = 0L;
        this.rqResult = true;
        this.close_drpass_ShowPhoto = "";
        this.close_drpass_DefaultPass = "";
        this.context = context;
        initView();
    }

    public SmokeDrPassAgeScanDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.time = R2.attr.flow_firstHorizontalBias;
        this.bitmap = null;
        this.imageData = null;
        this.clickTime = 0L;
        this.rqResult = true;
        this.close_drpass_ShowPhoto = "";
        this.close_drpass_DefaultPass = "";
        this.context = context;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        this.imageData = null;
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        try {
            Context context = this.context;
            if (context instanceof WaimaoV3Activity) {
                ((WaimaoV3Activity) context).waimaoHome.resetTime();
            } else if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoHome.resetTime();
            }
            this.surfaceView.setImageBitmap(null);
            if (EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().unregister(this);
            }
            PassUtil.getInstance().takeImage();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            setContentView(R.layout.smoke_dialog_ocr_age_scan);
        } else if (context instanceof WaimaoV3Activity) {
            setContentView(R.layout.dialog_ocr_age_scan);
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_age_title = (TextView) findViewById(R.id.dialog_age_title);
        this.dialog_age_time = (TextView) findViewById(R.id.dialog_age_time);
        this.dialog_age_shoot = (TextView) findViewById(R.id.dialog_age_shoot);
        this.qr_image_exit = (ImageView) findViewById(R.id.qr_image_exit);
        this.dialog_age_cancel = (TextView) findViewById(R.id.dialog_age_cancel);
        this.dialog_age_enter = (TextView) findViewById(R.id.dialog_age_enter);
        this.qr_loading = (GifImageView) findViewById(R.id.dialog_loading);
        this.dialog_age_rescan = (TextView) findViewById(R.id.dialog_age_rescan);
        this.surfaceView = (ImageView) findViewById(R.id.dialog_age_photo);
        this.dialog_ldentifying = (TextView) findViewById(R.id.dialog_ldentifying);
        this.dialog_age_enter.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws IllegalStateException, IOException, IllegalArgumentException {
                SmokeDrPassAgeScanDialog.this.hgOc();
            }
        });
        this.qr_image_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeDrPassAgeScanDialog.this.dismiss();
            }
        });
        this.dialog_age_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeDrPassAgeScanDialog.this.dialog_age_enter.setVisibility(0);
                SmokeDrPassAgeScanDialog.this.dialog_age_rescan.setVisibility(0);
                SmokeDrPassAgeScanDialog.this.dialog_age_cancel.setVisibility(8);
                SmokeDrPassAgeScanDialog.this.qr_loading.setVisibility(8);
                SmokeDrPassAgeScanDialog.this.dialog_ldentifying.setVisibility(8);
            }
        });
        this.dialog_age_rescan.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                PassUtil.getInstance().reScan();
                SmokeDrPassAgeScanDialog.this.dialog_age_shoot.setVisibility(0);
                SmokeDrPassAgeScanDialog.this.dialog_age_rescan.setVisibility(8);
                SmokeDrPassAgeScanDialog.this.dialog_age_enter.setVisibility(8);
                if (SmokeDrPassAgeScanDialog.this.surfaceView != null) {
                    SmokeDrPassAgeScanDialog.this.surfaceView.setVisibility(0);
                }
                SmokeDrPassAgeScanDialog.this.SystemSettings_surfaceView();
            }
        });
        this.dialog_age_shoot.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeDrPassAgeScanDialog.this.takePhoto();
            }
        });
        this.dialog_age_shoot.setVisibility(4);
        ViewUtil.setTextViewStyles(this.dialog_age_shoot);
    }

    public void SystemSettings_surfaceView() {
        ImageView imageView;
        if (this.close_drpass_ShowPhoto.equals(ConfigData.CONFIG_FALSE) && (imageView = this.surfaceView) != null) {
            imageView.setVisibility(8);
        }
    }

    public void initLanguageView() {
        DataSql dataSql = new DataSql(this.context);
        this.close_drpass_ShowPhoto = dataSql.getConfigValue(ConfigUtil.CLOSE_DRPASS_AGE_ShowPhoto, ConfigData.CONFIG_TRUE);
        this.close_drpass_DefaultPass = dataSql.getConfigValue(ConfigUtil.CLOSE_DRPASS_AGE_DefaultPass, ConfigData.CONFIG_FALSE);
        dataSql.Close();
        String ocr_scan_ = Language.getProperties_new("ocr_scan_" + ConfigUtil.select_Language);
        this.dialog_age_title.setText(ocr_scan_);
        String ocr_shoot_ = Language.getProperties_new("ocr_shoot_" + ConfigUtil.select_Language);
        this.dialog_age_shoot.setText(ocr_shoot_);
        String cancel = Language.getProperties_new("yedpay_pay_cancel_yes_" + ConfigUtil.select_Language);
        this.dialog_age_cancel.setText(cancel);
        String sure_ = Language.getProperties_new("sure_" + ConfigUtil.select_Language);
        String rappel_rescan_ = Language.getProperties_new("rappel_rescan_" + ConfigUtil.select_Language);
        this.dialog_age_rescan.setText(rappel_rescan_);
        this.dialog_age_enter.setText(sure_);
        startTimer();
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).playMusic("hg_card_scan.mp3");
        } else if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).playMusic("hg_card_scan.mp3");
        }
        this.surfaceView.setVisibility(0);
        initCamera();
        this.qr_loading.setVisibility(0);
        this.surfaceView.setVisibility(8);
        PassUtil.getInstance().reScan();
        PassUtil.getInstance().setImagePhoto(this.surfaceView);
        PassUtil.getInstance().setTakeImage(this.surfaceView);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(PassData data) {
        Log.i("test", "韩龄验证 SmokeDrPassAgeScanDialog  data.isSuccess():" + data.isSuccess());
        LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SmokeDrPassAgeScanDialog  data.isSuccess():" + data.isSuccess(), "M810");
        this.qr_loading.setVisibility(8);
        this.surfaceView.setVisibility(0);
        SystemSettings_surfaceView();
        if (data.isSuccess()) {
            Timer timer = this.timer;
            if (timer != null) {
                timer.cancel();
                this.timer = null;
            }
            Timer timer2 = new Timer();
            this.timer = timer2;
            timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.6
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    SmokeDrPassAgeScanDialog.this.dialog_age_title.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.6.1
                        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
                        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
                        /* JADX WARN: Removed duplicated region for block: B:11:0x005d  */
                        @Override // java.lang.Runnable
                        /*
                            Code decompiled incorrectly, please refer to instructions dump.
                            To view partially-correct add '--show-bad-code' argument
                        */
                        public void run() throws java.lang.IllegalStateException, java.io.IOException, java.lang.IllegalArgumentException {
                            /*
                                Method dump skipped, instructions count: 692
                                To view this dump add '--comments-level debug' option
                            */
                            throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.AnonymousClass6.AnonymousClass1.run():void");
                        }
                    });
                }
            }, 1500L);
            return;
        }
        this.dialog_age_title.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.7
            @Override // java.lang.Runnable
            public void run() throws IllegalStateException, IOException, IllegalArgumentException {
                String pass_age_err = Language.getProperties_new("pass_age_err_" + ConfigUtil.select_Language);
                SmokeDrPassAgeScanDialog.this.showFault(pass_age_err);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void curAge(int age, int cur_age, String msg) throws IllegalStateException, IOException, IllegalArgumentException {
        if (this.close_drpass_DefaultPass.equals(ConfigData.CONFIG_TRUE)) {
            showSuccess();
        } else if (age >= cur_age) {
            showSuccess();
        } else {
            showFault(msg);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:10:0x0032  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void hgOc() throws java.lang.IllegalStateException, java.io.IOException, java.lang.IllegalArgumentException {
        /*
            Method dump skipped, instructions count: 506
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.hgOc():void");
    }

    private void startTimer() {
        this.time = R2.attr.flow_firstHorizontalBias;
        this.dialog_ldentifying.setVisibility(8);
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).waimaoHome.stopTime();
        } else if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoHome.stopTime();
        }
        String time_msg = this.time + "s";
        this.dialog_age_time.setText(time_msg);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.8
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeDrPassAgeScanDialog.access$1510(SmokeDrPassAgeScanDialog.this);
                if (SmokeDrPassAgeScanDialog.this.time <= 0) {
                    SmokeDrPassAgeScanDialog.this.dialog_age_time.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.8.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SmokeDrPassAgeScanDialog.this.dismiss();
                        }
                    });
                }
                final String time_msg2 = SmokeDrPassAgeScanDialog.this.time + "s";
                SmokeDrPassAgeScanDialog.this.dialog_age_time.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.8.2
                    @Override // java.lang.Runnable
                    public void run() {
                        SmokeDrPassAgeScanDialog.this.dialog_age_time.setText(time_msg2);
                    }
                });
            }
        }, 1000L, 1000L);
    }

    private void initCamera() {
        this.surfaceView.setVisibility(0);
        SystemSettings_surfaceView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void takePhoto() {
        PassUtil.getInstance().takeImage();
        this.qr_loading.setVisibility(0);
        this.surfaceView.setVisibility(8);
    }

    private void showSuccess() throws IllegalStateException, IOException, IllegalArgumentException {
        dismiss();
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).playMusic("hg_success.mp3");
        } else if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).playMusic("hg_success.mp3");
        }
        SmokeOcrSuccessDialog smokeOcrSuccessDialog = this.successDialog;
        if (smokeOcrSuccessDialog != null) {
            smokeOcrSuccessDialog.dismiss();
            this.successDialog = null;
        }
        SmokeOcrSuccessDialog smokeOcrSuccessDialog2 = new SmokeOcrSuccessDialog(this.context);
        this.successDialog = smokeOcrSuccessDialog2;
        smokeOcrSuccessDialog2.setCancelable(false);
        this.successDialog.setPos_View(this.pos, this.view);
        if (!this.successDialog.isShowing()) {
            this.successDialog.show();
            this.successDialog.startTimer();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showFault(String error) throws IllegalStateException, IOException, IllegalArgumentException {
        if (this.close_drpass_DefaultPass.equals(ConfigData.CONFIG_TRUE)) {
            showSuccess();
            return;
        }
        SmokeOcrFailedDialog smokeOcrFailedDialog = this.failedDialog;
        if (smokeOcrFailedDialog != null) {
            smokeOcrFailedDialog.dismiss();
            this.failedDialog = null;
        }
        SmokeOcrFailedDialog smokeOcrFailedDialog2 = new SmokeOcrFailedDialog(this.context);
        this.failedDialog = smokeOcrFailedDialog2;
        smokeOcrFailedDialog2.setCancelable(false);
        this.failedDialog.setPos_View(this.pos, this.view);
        if (!this.failedDialog.isShowing()) {
            this.failedDialog.show();
            this.failedDialog.startTimer(error);
        }
        this.failedDialog.setOnExit(new SmokeOcrFailedDialog.exitInterface() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog.9
            @Override // en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.exitInterface
            public void OnExit(View var1) {
                SmokeDrPassAgeScanDialog.this.dismiss();
                if (SmokeDrPassAgeScanDialog.this.failedDialog != null) {
                    SmokeDrPassAgeScanDialog.this.failedDialog.dismiss();
                    SmokeDrPassAgeScanDialog.this.failedDialog = null;
                }
            }

            @Override // en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.exitInterface
            public void OnRescan(View var1) {
                if (SmokeDrPassAgeScanDialog.this.failedDialog != null) {
                    SmokeDrPassAgeScanDialog.this.failedDialog.dismiss();
                    SmokeDrPassAgeScanDialog.this.failedDialog = null;
                }
                SmokeDrPassAgeScanDialog.this.dialog_ldentifying.setVisibility(8);
                SmokeDrPassAgeScanDialog.this.dialog_age_shoot.setVisibility(0);
                SmokeDrPassAgeScanDialog.this.dialog_age_rescan.setVisibility(8);
                SmokeDrPassAgeScanDialog.this.dialog_age_enter.setVisibility(8);
                SmokeDrPassAgeScanDialog.this.dialog_age_cancel.setVisibility(8);
                if (SmokeDrPassAgeScanDialog.this.surfaceView != null) {
                    SmokeDrPassAgeScanDialog.this.surfaceView.setVisibility(0);
                }
                SmokeDrPassAgeScanDialog.this.SystemSettings_surfaceView();
            }
        });
    }
}
