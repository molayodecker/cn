package en.openvem.standardv2.module.waimaov3_smoke.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.airbnb.lottie.LottieAnimationView;
import com.qiniu.android.collect.ReportItem;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.AgeUtil;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmokeAgeVerDialog extends Dialog {
    private String TAG;
    private LottieAnimationView age_loading;
    private Bitmap bitmap;
    private Context context;
    private TextView dialog_age_error;
    private ImageView dialog_age_image;
    private TextView dialog_age_msg;
    private TextView dialog_age_msg2;
    private int pos;
    private ImageView qr_image_exit;
    private int time;
    private String time_front;
    private String time_scends;
    private Timer timer;
    private View view;

    static /* synthetic */ int access$510(SmokeAgeVerDialog x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public SmokeAgeVerDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.time = R2.attr.flow_firstHorizontalBias;
        this.time_front = "";
        this.time_scends = "";
        this.context = context;
        initView();
        initLanguageView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    public void setData(int pos, View view) {
        this.pos = pos;
        this.view = view;
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Bitmap bitmap = this.bitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.bitmap.recycle();
            this.bitmap = null;
        }
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).waimaoHome.resetTime();
        }
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        setContentView(R.layout.smoke_dialog_age_ver);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_age_image = (ImageView) findViewById(R.id.qr_image);
        this.qr_image_exit = (ImageView) findViewById(R.id.qr_image_exit);
        this.dialog_age_msg2 = (TextView) findViewById(R.id.dialog_age_msg2);
        this.dialog_age_msg = (TextView) findViewById(R.id.dialog_age_msg);
        this.dialog_age_error = (TextView) findViewById(R.id.dialog_age_error);
        this.age_loading = (LottieAnimationView) findViewById(R.id.age_loading);
        this.qr_image_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeVerDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SmokeAgeVerDialog.this.dismiss();
            }
        });
    }

    public void initLanguageView() {
        this.dialog_age_error.setText("");
        String yoti_msg1_ = Language.getProperties_new("yoti_msg1_" + ConfigUtil.select_Language);
        this.dialog_age_msg2.setText(yoti_msg1_);
        this.time_front = Language.getProperties_new("yoti_msg2_" + ConfigUtil.select_Language);
        this.time_scends = Language.getProperties_new("yoti_time_" + ConfigUtil.select_Language);
        this.time = R2.attr.flow_firstHorizontalBias;
        String time_msg = this.time_front + " " + this.time + this.time_scends;
        this.dialog_age_msg.setText(time_msg);
    }

    public void createUrl() {
        this.dialog_age_image.setVisibility(4);
        this.age_loading.setVisibility(0);
        this.dialog_age_error.setText("");
        String url = UrlConfig.PAY_URL + UrlConfig.GET_YOTI_URL;
        Log.e(this.TAG, "url:" + url);
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(url, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeVerDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (json_code != 1) {
                        SmokeAgeVerDialog.this.dialog_age_image.setVisibility(4);
                        SmokeAgeVerDialog.this.dialog_age_error.setText(msg);
                        SmokeAgeVerDialog.this.age_loading.setVisibility(8);
                        return;
                    }
                    String url2 = jsonObject.getJSONObject("data").getString("url");
                    String key = jsonObject.getJSONObject("data").getString(ConfigData.CONFIG_KEY);
                    if (SmokeAgeVerDialog.this.bitmap != null && !SmokeAgeVerDialog.this.bitmap.isRecycled()) {
                        SmokeAgeVerDialog.this.bitmap.recycle();
                        SmokeAgeVerDialog.this.bitmap = null;
                    }
                    SmokeAgeVerDialog.this.bitmap = BitUtil.generateBitmap(url2, 600, 600);
                    SmokeAgeVerDialog.this.dialog_age_image.setImageBitmap(SmokeAgeVerDialog.this.bitmap);
                    SmokeAgeVerDialog.this.dialog_age_image.setVisibility(0);
                    SmokeAgeVerDialog.this.age_loading.setVisibility(8);
                    SmokeAgeVerDialog.this.startTimer(key);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                SmokeAgeVerDialog.this.age_loading.setVisibility(8);
                SmokeAgeVerDialog.this.dialog_age_image.setVisibility(4);
                String net_error = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                SmokeAgeVerDialog.this.dialog_age_error.setText(net_error);
                LogToFile.d(LogToFile.LOG_COM, "创建yoti: net error", "uri");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTimer(final String key) {
        this.time = R2.attr.flow_firstHorizontalBias;
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeVerDialog.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeAgeVerDialog.this.getResult(key);
                SmokeAgeVerDialog.access$510(SmokeAgeVerDialog.this);
                if (SmokeAgeVerDialog.this.time <= 0 && (SmokeAgeVerDialog.this.context instanceof SmokeWaimaoV3Activity)) {
                    ((SmokeWaimaoV3Activity) SmokeAgeVerDialog.this.context).handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeVerDialog.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SmokeAgeVerDialog.this.dismiss();
                            if (SmokeAgeVerDialog.this.timer != null) {
                                SmokeAgeVerDialog.this.timer.cancel();
                                SmokeAgeVerDialog.this.timer = null;
                            }
                        }
                    });
                }
                final String time_msg = SmokeAgeVerDialog.this.time_front + " " + SmokeAgeVerDialog.this.time + SmokeAgeVerDialog.this.time_scends;
                if (SmokeAgeVerDialog.this.context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) SmokeAgeVerDialog.this.context).handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeVerDialog.3.2
                        @Override // java.lang.Runnable
                        public void run() {
                            SmokeAgeVerDialog.this.dialog_age_msg.setText(time_msg);
                        }
                    });
                }
            }
        }, 1000L, 1000L);
    }

    public void getResult(String key) {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.PAY_URL + UrlConfig.GET_YOTI_RESULT + key, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeVerDialog.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    if (json_code == 1) {
                        int result = jsonObject.getJSONObject("data").getInt(ReportItem.QualityKeyResult);
                        if (result == 2) {
                            if (SmokeAgeVerDialog.this.context instanceof SmokeWaimaoV3Activity) {
                                SmokeAgeVerDialog.this.dismiss();
                                if (SmokeAgeVerDialog.this.timer != null) {
                                    SmokeAgeVerDialog.this.timer.cancel();
                                    SmokeAgeVerDialog.this.timer = null;
                                }
                                ((SmokeWaimaoV3Activity) SmokeAgeVerDialog.this.context).waimaoHome.goBuy(SmokeAgeVerDialog.this.pos, SmokeAgeVerDialog.this.view);
                            }
                            AgeUtil.getInstance().yoti_age_time = System.currentTimeMillis();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }
}
