package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class MobileDialog extends Dialog {
    private String TAG;
    public List<GoodsDataModel> account_data;
    private Context context;
    private EditText dialog_mail_edit;
    private TextView dialog_mail_text;
    private TextView dialog_mobile_cancel;
    private EditText dialog_mobile_edit;
    private ImageView dialog_mobile_mobileTopImage;
    private TextView dialog_mobile_send;
    private TextView dialog_mobile_text;
    private TextView dialog_mobile_time;
    private TextView dialog_mobile_title;
    private Handler handler;
    private int time;
    private Timer timer;

    static /* synthetic */ int access$410(MobileDialog x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public void setAccount_data(List<GoodsDataModel> account_data) {
        this.account_data = account_data;
        this.dialog_mobile_edit.setText("");
        this.dialog_mail_edit.setText("");
    }

    public MobileDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.time = 80;
        this.context = context;
        initView();
        initLanguageView();
    }

    public MobileDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.time = 80;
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
        Log.e(this.TAG, "dismiss");
        Handler handler_r = new Handler(Looper.getMainLooper());
        handler_r.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.1
            @Override // java.lang.Runnable
            public void run() {
                if (((WaimaoV3Activity) MobileDialog.this.context).waimaoHome != null) {
                    ((WaimaoV3Activity) MobileDialog.this.context).waimaoHome.notifyChanged();
                }
            }
        }, 500L);
    }

    public void initView() {
        setContentView(R.layout.dialog_mobile);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_mobile_title = (TextView) findViewById(R.id.dialog_mobile_title);
        this.dialog_mobile_text = (TextView) findViewById(R.id.dialog_mobile_text);
        this.dialog_mail_text = (TextView) findViewById(R.id.dialog_mail_text);
        this.dialog_mobile_send = (TextView) findViewById(R.id.dialog_mobile_send);
        this.dialog_mobile_edit = (EditText) findViewById(R.id.dialog_mobile_edit);
        this.dialog_mail_edit = (EditText) findViewById(R.id.dialog_mail_edit);
        this.dialog_mobile_cancel = (TextView) findViewById(R.id.dialog_mobile_cancel);
        this.dialog_mobile_time = (TextView) findViewById(R.id.dialog_mobile_time);
        ImageView buy_exit = (ImageView) findViewById(R.id.buy_exit);
        this.dialog_mobile_mobileTopImage = (ImageView) findViewById(R.id.dialog_mobile_mobileTopImage);
        this.handler = new Handler(Looper.getMainLooper());
        this.dialog_mobile_send.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws JSONException, IOException {
                String mobile = MobileDialog.this.dialog_mobile_edit.getText().toString();
                String mail = MobileDialog.this.dialog_mail_edit.getText().toString();
                MobileDialog.this.member(mobile, mail);
            }
        });
        this.dialog_mobile_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                try {
                    MobileDialog.this.dismiss();
                    Handler handler = new Handler(Looper.getMainLooper());
                    handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            DataSql dataSql = new DataSql(MobileDialog.this.context);
                            dataSql.saveConfigValue(ConfigUtil.MEMBER_DISCOUNT, "100");
                            dataSql.Close();
                            if (MobileDialog.this.context instanceof WaimaoV3Activity) {
                                ((WaimaoV3Activity) MobileDialog.this.context).addContentView(((WaimaoV3Activity) MobileDialog.this.context).waimaoSettlement);
                                ((WaimaoV3Activity) MobileDialog.this.context).waimaoSettlement.initData(MobileDialog.this.account_data, 0);
                            }
                        }
                    }, 1000L);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        buy_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MobileDialog.this.dismiss();
            }
        });
    }

    public void initLanguageView() {
        String mobile_notice_ = Language.getProperties_new("mobile_notice_" + ConfigUtil.select_Language);
        this.dialog_mobile_title.setText(mobile_notice_);
        String mobile_ = Language.getProperties_new("mobile_" + ConfigUtil.select_Language);
        this.dialog_mobile_text.setText(mobile_);
        String mobile_mail_ = Language.getProperties_new("mobile_mail_" + ConfigUtil.select_Language);
        this.dialog_mail_text.setText(mobile_mail_);
        String send_mail_ = Language.getProperties_new("send_mail_" + ConfigUtil.select_Language);
        this.dialog_mobile_send.setText(send_mail_);
        String cancel_mail_ = Language.getProperties_new("cancel_mail_" + ConfigUtil.select_Language);
        this.dialog_mobile_cancel.setText(cancel_mail_);
    }

    public void startTime() {
        this.time = 80;
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.timer = new Timer();
        String time_str = this.time + "s";
        this.dialog_mobile_time.setText(time_str);
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.5
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                MobileDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        String time_str2 = MobileDialog.this.time + "s";
                        MobileDialog.this.dialog_mobile_time.setText(time_str2);
                        if (MobileDialog.this.time < 0) {
                            MobileDialog.this.dismiss();
                            if (MobileDialog.this.timer != null) {
                                MobileDialog.this.timer.cancel();
                                MobileDialog.this.timer = null;
                            }
                        }
                    }
                });
                MobileDialog.access$410(MobileDialog.this);
            }
        }, 1000L, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void member(final String phone, final String email) throws JSONException, IOException {
        if (TextUtils.isEmpty(phone) || TextUtils.isEmpty(email)) {
            String error_mobile_ = Language.getProperties_new("error_mobile_" + ConfigUtil.select_Language);
            ToastUtil.showToast(this.context, error_mobile_);
            return;
        }
        JSONObject post_data = new JSONObject();
        try {
            post_data.put(SystemData.SYSTEM_PHONE, phone);
            post_data.put(NotificationCompat.CATEGORY_EMAIL, email);
        } catch (Exception e) {
            e.printStackTrace();
        }
        String data = post_data.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, data);
        Log.e(this.TAG, "上报会员信息:" + data);
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.MEMBER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    if (code == 1) {
                        int discount = jsonObject.getJSONObject("data").getInt("discount");
                        int is_new = jsonObject.getJSONObject("data").getInt("is_new");
                        if (is_new != 1 || discount == 0) {
                            discount = 100;
                        }
                        try {
                            DataSql dataSql = new DataSql(MobileDialog.this.context);
                            dataSql.saveConfigValue(ConfigUtil.MEMBER_DISCOUNT, discount + "");
                            dataSql.Close();
                        } catch (Exception e2) {
                            e2.printStackTrace();
                        }
                        MobileDialog.this.dismiss();
                        Handler handler = new Handler(Looper.getMainLooper());
                        handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.dialog.MobileDialog.6.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (MobileDialog.this.context instanceof WaimaoV3Activity) {
                                    ((WaimaoV3Activity) MobileDialog.this.context).addContentView(((WaimaoV3Activity) MobileDialog.this.context).waimaoSettlement);
                                    ((WaimaoV3Activity) MobileDialog.this.context).waimaoSettlement.initData(MobileDialog.this.account_data, 0);
                                }
                            }
                        }, 1000L);
                    } else {
                        String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                        ToastUtil.showToast(MobileDialog.this.context, msg);
                    }
                    Log.e(MobileDialog.this.TAG, "上报会员信息:" + jsonObject.toString());
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String network_error_ = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                ToastUtil.showToast(MobileDialog.this.context, network_error_);
                Log.e(MobileDialog.this.TAG, "updateTemperature ->网络错误");
            }
        });
    }

    @Override // android.app.Dialog, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent ev) {
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoHome.resetTime();
        }
        return super.dispatchTouchEvent(ev);
    }
}
