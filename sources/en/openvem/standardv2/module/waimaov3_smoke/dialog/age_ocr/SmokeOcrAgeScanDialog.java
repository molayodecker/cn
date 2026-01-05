package en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.drawable.ColorDrawable;
import android.hardware.Camera;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android_serialport_api.m801x.M810xSerialPortUtil;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv2.utils.ViewUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;
import pl.droidsonroids.gif.GifImageView;
import tv.danmaku.ijk.media.player.IjkMediaMeta;

/* loaded from: classes3.dex */
public class SmokeOcrAgeScanDialog extends Dialog {
    public static final int TYPE_CARD = 1;
    public static final int TYPE_LICENSE = 2;
    private String TAG;
    private Bitmap bitmap;
    private Camera camera;
    private long clickTime;
    private Context context;
    private TextView dialog_age_cancel;
    private TextView dialog_age_enter;
    private ImageView dialog_age_photo;
    private TextView dialog_age_rescan;
    private TextView dialog_age_shoot;
    private TextView dialog_age_time;
    private TextView dialog_age_title;
    private TextView dialog_ldentifying;
    private SmokeOcrFailedDialog failedDialog;
    private byte[] imageData;
    protected boolean isPreview;
    private int pos;
    private ImageView qr_image_exit;
    private GifImageView qr_loading;
    private boolean rqResult;
    private SmokeOcrSuccessDialog successDialog;
    private SurfaceHolder surfaceHolder;
    private SurfaceView surfaceView;
    private int time;
    private Timer timer;
    private int type;
    private View view;

    static /* synthetic */ int access$1510(SmokeOcrAgeScanDialog x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setPos_View(int pos, View view) {
        this.pos = pos;
        this.view = view;
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).playMusic("hg_card_scan.mp3");
        } else if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).playMusic("hg_card_scan.mp3");
        }
    }

    public SmokeOcrAgeScanDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.isPreview = false;
        this.time = R2.attr.flow_firstHorizontalBias;
        this.bitmap = null;
        this.imageData = null;
        this.clickTime = 0L;
        this.rqResult = true;
        this.context = context;
        initView();
        initLanguageView();
    }

    public SmokeOcrAgeScanDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.isPreview = false;
        this.time = R2.attr.flow_firstHorizontalBias;
        this.bitmap = null;
        this.imageData = null;
        this.clickTime = 0L;
        this.rqResult = true;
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
        this.imageData = null;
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
        M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf("010600010200")));
        releaseCamera();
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
        this.surfaceView = (SurfaceView) findViewById(R.id.camera_surfaceview);
        this.dialog_age_photo = (ImageView) findViewById(R.id.dialog_age_photo);
        this.dialog_ldentifying = (TextView) findViewById(R.id.dialog_ldentifying);
        this.dialog_age_enter.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws JSONException, IOException {
                if (SmokeOcrAgeScanDialog.this.imageData == null) {
                    Log.e(SmokeOcrAgeScanDialog.this.TAG, "imageData == null");
                    return;
                }
                if (!SmokeOcrAgeScanDialog.this.rqResult && System.currentTimeMillis() - SmokeOcrAgeScanDialog.this.clickTime < DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS) {
                    Log.e(SmokeOcrAgeScanDialog.this.TAG, "click to");
                    return;
                }
                SmokeOcrAgeScanDialog smokeOcrAgeScanDialog = SmokeOcrAgeScanDialog.this;
                smokeOcrAgeScanDialog.hgOrc(smokeOcrAgeScanDialog.type, DataUtil.getEncode64Data(SmokeOcrAgeScanDialog.this.imageData));
                SmokeOcrAgeScanDialog.this.dialog_age_enter.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_age_cancel.setVisibility(0);
                SmokeOcrAgeScanDialog.this.dialog_age_rescan.setVisibility(8);
            }
        });
        this.qr_image_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeOcrAgeScanDialog.this.dismiss();
            }
        });
        this.dialog_age_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeOcrAgeScanDialog.this.dialog_age_enter.setVisibility(0);
                SmokeOcrAgeScanDialog.this.dialog_age_rescan.setVisibility(0);
                SmokeOcrAgeScanDialog.this.dialog_age_cancel.setVisibility(8);
                SmokeOcrAgeScanDialog.this.qr_loading.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_ldentifying.setVisibility(8);
            }
        });
        this.dialog_age_rescan.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeOcrAgeScanDialog.this.dialog_age_photo.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_age_shoot.setVisibility(0);
                SmokeOcrAgeScanDialog.this.dialog_age_rescan.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_age_enter.setVisibility(8);
                if (SmokeOcrAgeScanDialog.this.surfaceView != null) {
                    SmokeOcrAgeScanDialog.this.surfaceView.setVisibility(0);
                }
            }
        });
        this.dialog_age_shoot.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeOcrAgeScanDialog.this.takePhoto();
            }
        });
        ViewUtil.setTextViewStyles(this.dialog_age_shoot);
    }

    public void initLanguageView() {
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
        this.dialog_age_photo.setVisibility(8);
        this.surfaceView.setVisibility(0);
        M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_relay);
        M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf("010600010201")));
        initCamera();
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
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.6
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeOcrAgeScanDialog.access$1510(SmokeOcrAgeScanDialog.this);
                if (SmokeOcrAgeScanDialog.this.time <= 0) {
                    SmokeOcrAgeScanDialog.this.dialog_age_time.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SmokeOcrAgeScanDialog.this.dismiss();
                        }
                    });
                }
                final String time_msg2 = SmokeOcrAgeScanDialog.this.time + "s";
                SmokeOcrAgeScanDialog.this.dialog_age_time.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.6.2
                    @Override // java.lang.Runnable
                    public void run() {
                        SmokeOcrAgeScanDialog.this.dialog_age_time.setText(time_msg2);
                    }
                });
            }
        }, 1000L, 1000L);
    }

    private void initCamera() {
        if (this.surfaceView == null) {
            this.surfaceView = (SurfaceView) findViewById(R.id.camera_surfaceview);
        }
        this.surfaceView.setVisibility(0);
        SurfaceHolder cameraSurfaceHolder = this.surfaceView.getHolder();
        cameraSurfaceHolder.addCallback(new SurfaceHolder.Callback() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.7
            @Override // android.view.SurfaceHolder.Callback
            public void surfaceCreated(SurfaceHolder holder) throws IOException {
                try {
                    SmokeOcrAgeScanDialog.this.camera = Camera.open();
                    SmokeOcrAgeScanDialog.this.camera.setDisplayOrientation(0);
                    Camera.Parameters parameters = SmokeOcrAgeScanDialog.this.camera.getParameters();
                    parameters.setPreviewFrameRate(5);
                    parameters.setPictureFormat(256);
                    parameters.set("jpeg-quality", 85);
                    SmokeOcrAgeScanDialog.this.camera.setParameters(parameters);
                    SmokeOcrAgeScanDialog.this.camera.setPreviewDisplay(holder);
                    SmokeOcrAgeScanDialog.this.isPreview = true;
                    SmokeOcrAgeScanDialog.this.camera.startPreview();
                } catch (Exception e) {
                    ToastUtil.showToast(SmokeOcrAgeScanDialog.this.context, "camera open failed");
                    e.printStackTrace();
                }
                SmokeOcrAgeScanDialog.this.surfaceHolder = holder;
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
                SmokeOcrAgeScanDialog.this.surfaceHolder = holder;
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceDestroyed(SurfaceHolder holder) {
            }
        });
        cameraSurfaceHolder.setType(3);
    }

    private void releaseCamera() {
        Camera camera = this.camera;
        if (camera != null) {
            if (this.isPreview) {
                camera.stopPreview();
                this.isPreview = false;
            }
            this.camera.release();
            this.camera = null;
        }
        this.surfaceView = null;
        this.surfaceHolder = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void takePhoto() {
        Camera camera = this.camera;
        if (camera != null && this.isPreview) {
            camera.autoFocus(null);
            this.camera.takePicture(null, null, new Camera.PictureCallback() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.8
                @Override // android.hardware.Camera.PictureCallback
                public void onPictureTaken(byte[] data, Camera camera2) {
                    new SavePictureTask().execute(data);
                    camera2.startPreview();
                    Log.e(SmokeOcrAgeScanDialog.this.TAG, "=====拍照成功=====");
                }
            });
            this.qr_loading.setVisibility(0);
            this.surfaceView.setVisibility(8);
        }
    }

    private class SavePictureTask extends AsyncTask<byte[], String, String> {
        private SavePictureTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(byte[]... params) {
            try {
                SmokeOcrAgeScanDialog.this.imageData = params[0];
                SmokeOcrAgeScanDialog smokeOcrAgeScanDialog = SmokeOcrAgeScanDialog.this;
                smokeOcrAgeScanDialog.hgOrc2(smokeOcrAgeScanDialog.type, DataUtil.getEncode64Data(SmokeOcrAgeScanDialog.this.imageData));
                return null;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    private static Bitmap rotateImage(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(0.0f);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hgOrc(int type, String image) throws JSONException, IOException {
        this.clickTime = System.currentTimeMillis();
        JSONObject boot = new JSONObject();
        try {
            boot.put(IjkMediaMeta.IJKM_KEY_TYPE, type);
            boot.put("image", image);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String sendData = boot.toString();
        this.rqResult = false;
        Log.d(this.TAG, "hgOrc:" + sendData);
        String ocr_ldentify_ = Language.getProperties_new("ocr_ldentify_" + ConfigUtil.select_Language);
        this.dialog_ldentifying.setText(ocr_ldentify_);
        this.dialog_ldentifying.setVisibility(0);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, sendData);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.HG_ORC, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.9
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
            /* JADX WARN: Removed duplicated region for block: B:9:0x0054  */
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void onResponse(org.json.JSONObject r8) throws org.json.JSONException {
                /*
                    Method dump skipped, instructions count: 648
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.AnonymousClass9.onResponse(org.json.JSONObject):void");
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                SmokeOcrAgeScanDialog.this.rqResult = true;
                SmokeOcrAgeScanDialog.this.qr_loading.setVisibility(8);
                String net_error = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                SmokeOcrAgeScanDialog.this.showFault(net_error);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void curAge(int age, int cur_age, String msg) throws IllegalStateException, IOException, IllegalArgumentException {
        if (age >= cur_age) {
            showSuccess();
        } else {
            showFault(msg);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hgOrc2(int type, String image) throws JSONException {
        if (this.imageData == null) {
            Log.e(this.TAG, "imageData == null");
            return;
        }
        if (!this.rqResult && System.currentTimeMillis() - this.clickTime < DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS) {
            Log.e(this.TAG, "click to");
            return;
        }
        this.clickTime = System.currentTimeMillis();
        JSONObject boot = new JSONObject();
        try {
            boot.put(IjkMediaMeta.IJKM_KEY_TYPE, type);
            boot.put("image", image);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String sendData = boot.toString();
        this.rqResult = false;
        Log.d(this.TAG, "hgOrc:" + sendData);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, sendData);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.HG_ORC, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.10
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
            /* JADX WARN: Removed duplicated region for block: B:9:0x0054  */
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void onResponse(org.json.JSONObject r8) throws org.json.JSONException {
                /*
                    Method dump skipped, instructions count: 648
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.AnonymousClass10.onResponse(org.json.JSONObject):void");
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                SmokeOcrAgeScanDialog.this.rqResult = true;
                SmokeOcrAgeScanDialog.this.qr_loading.setVisibility(8);
                String net_error = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                SmokeOcrAgeScanDialog.this.showFault(net_error);
            }
        });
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
    public void showFault(String error) {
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
        this.failedDialog.setOnExit(new SmokeOcrFailedDialog.exitInterface() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeScanDialog.11
            @Override // en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.exitInterface
            public void OnExit(View var1) {
                SmokeOcrAgeScanDialog.this.dismiss();
                if (SmokeOcrAgeScanDialog.this.failedDialog != null) {
                    SmokeOcrAgeScanDialog.this.failedDialog.dismiss();
                    SmokeOcrAgeScanDialog.this.failedDialog = null;
                }
            }

            @Override // en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrFailedDialog.exitInterface
            public void OnRescan(View var1) {
                if (SmokeOcrAgeScanDialog.this.failedDialog != null) {
                    SmokeOcrAgeScanDialog.this.failedDialog.dismiss();
                    SmokeOcrAgeScanDialog.this.failedDialog = null;
                }
                SmokeOcrAgeScanDialog.this.dialog_ldentifying.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_age_photo.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_age_shoot.setVisibility(0);
                SmokeOcrAgeScanDialog.this.dialog_age_rescan.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_age_enter.setVisibility(8);
                SmokeOcrAgeScanDialog.this.dialog_age_cancel.setVisibility(8);
                if (SmokeOcrAgeScanDialog.this.surfaceView != null) {
                    SmokeOcrAgeScanDialog.this.surfaceView.setVisibility(0);
                }
            }
        });
    }
}
