package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.interfase.PayInterfase;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class VipScanDialog extends Dialog implements View.OnClickListener, PayInterfase {
    private String TAG;
    private Context context;
    private Map<String, Object> data;
    private Handler handler;
    private String mobile;
    private String sms_code;
    private Timer timer;
    private ImageView vip_imageview;
    private TextView vip_msg;

    public VipScanDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.timer = null;
        this.mobile = "";
        this.sms_code = "";
        this.TAG = "VipScanDialog";
        this.handler = null;
        this.context = context;
        this.handler = new Handler(Looper.myLooper());
    }

    public VipScanDialog(Context context, String mobile, String sms_code) {
        super(context, R.style.loadingDialogStyle);
        this.timer = null;
        this.mobile = "";
        this.sms_code = "";
        this.TAG = "VipScanDialog";
        this.handler = null;
        this.context = context;
        this.mobile = mobile;
        this.sms_code = sms_code;
        this.handler = new Handler(Looper.myLooper());
    }

    public VipScanDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.timer = null;
        this.mobile = "";
        this.sms_code = "";
        this.TAG = "VipScanDialog";
        this.handler = null;
        this.data = data;
        this.context = context;
        this.handler = new Handler(Looper.myLooper());
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vip_scan);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        Log.e("VipScanDialog", "onCreate");
        TextView vip_scan_back = (TextView) findViewById(R.id.vip_scan_back);
        this.vip_imageview = (ImageView) findViewById(R.id.vip_imageview);
        this.vip_msg = (TextView) findViewById(R.id.vip_msg);
        vip_scan_back.setOnClickListener(this);
        PayCallBack.setCallBack(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.vip_scan_back /* 2131297634 */:
                dismiss();
                break;
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        PayCallBack.setCallBack(null);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.handler.removeCallbacksAndMessages(null);
        Log.e("VipScanDialog", "dismiss");
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void success() {
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void doPay(String card_no) throws JSONException {
        register(this.mobile, this.sms_code, card_no);
    }

    private void register(String mobile, String sms_code, String card_no) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("mobile", mobile);
            boot.put("sms_code", sms_code);
            boot.put("card_no", card_no);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.REGISTER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.VipScanDialog.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(VipScanDialog.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        if (VipScanDialog.this.timer != null) {
                            VipScanDialog.this.timer.cancel();
                            VipScanDialog.this.timer = null;
                        }
                        VipScanDialog.this.vip_imageview.setImageResource(R.mipmap.small_pay_success);
                        VipScanDialog.this.vip_msg.setText("会员卡注册成功");
                        PayCallBack.setCallBack(null);
                        VipScanDialog.this.disMissTimer();
                        return;
                    }
                    ToastUtil.showToast(VipScanDialog.this.context, msg);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(VipScanDialog.this.context, "请求网络超时");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disMissTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.VipScanDialog.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                VipScanDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.VipScanDialog.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        VipScanDialog.this.dismiss();
                    }
                });
            }
        }, 1000L);
    }
}
