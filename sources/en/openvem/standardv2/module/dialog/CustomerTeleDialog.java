package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.screensaver.Screensaver;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class CustomerTeleDialog extends Dialog implements Screensaver.OnTimeOutListener {
    private String TAG;
    private Context context;
    private SimpleDraweeView customer_img;
    private TextView customer_img_error;
    private TextView customer_msg;
    private String customer_phone;
    private TextView customer_tel;
    private Map<String, Object> data;
    private Screensaver mScreensaver;

    public CustomerTeleDialog(Context context) throws IOException {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
    }

    public CustomerTeleDialog(Context context, Map<String, Object> data) throws IOException {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.data = data;
        this.context = context;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    public void initView() throws IOException {
        setContentView(R.layout.dialog_customer_telephone);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.customer_tel = (TextView) findViewById(R.id.customer_tel);
        this.customer_img_error = (TextView) findViewById(R.id.customer_img_error);
        this.customer_img = (SimpleDraweeView) findViewById(R.id.customer_img);
        this.customer_msg = (TextView) findViewById(R.id.customer_msg);
        this.customer_phone = Language.getProperties_new("customer_phone_" + ConfigUtil.select_Language);
        this.customer_tel.setText(this.customer_phone + "\n" + ConfigUtil.system_phone);
        ImageView customer_back = (ImageView) findViewById(R.id.customer_back);
        TextView customer_title = (TextView) findViewById(R.id.customer_title);
        String qr_add = Language.getProperties_new("qr_add_" + ConfigUtil.select_Language);
        customer_title.setText(qr_add);
        customer_back.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.CustomerTeleDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CustomerTeleDialog.this.dismiss();
            }
        });
        Screensaver screensaver = new Screensaver(30000);
        this.mScreensaver = screensaver;
        screensaver.setOnTimeOutListener(this);
        Screensaver screensaver2 = this.mScreensaver;
        if (screensaver2 != null) {
            screensaver2.resetTime();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCash_Dialog_Error_Msg(String msg) {
        this.customer_img_error.setText(msg);
        this.customer_img.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCash_Image(Uri uri) {
        this.customer_img_error.setText("");
        this.customer_img.setImageURI(uri);
        this.customer_img.setVisibility(0);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
        Log.e(this.TAG, "dismiss");
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        getMsg();
    }

    private void getMsg() {
        setCash_Dialog_Error_Msg("");
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_CUSTOMER_SERVICE_INFO, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.CustomerTeleDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(CustomerTeleDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        CustomerTeleDialog.this.customer_msg.setText("");
                        CustomerTeleDialog.this.setCash_Dialog_Error_Msg(msg);
                    } else {
                        String customer_service_qrcode = jsonObject.getJSONObject("data").getString("customer_service_qrcode");
                        String customer_service_text = jsonObject.getJSONObject("data").getString("customer_service_text");
                        String phone = jsonObject.getJSONObject("data").getString(SystemData.SYSTEM_PHONE);
                        Uri uri = Uri.parse(customer_service_qrcode);
                        CustomerTeleDialog.this.setCash_Image(uri);
                        CustomerTeleDialog.this.customer_tel.setText(CustomerTeleDialog.this.customer_phone + "\n" + phone);
                        CustomerTeleDialog.this.customer_msg.setText(customer_service_text);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                CustomerTeleDialog.this.customer_msg.setText("");
                CustomerTeleDialog.this.setCash_Dialog_Error_Msg(Language.getProperties_new("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    @Override // android.app.Dialog, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent event) {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.resetTime();
        }
        return super.dispatchKeyEvent(event);
    }

    @Override // en.openvem.standardv2.module.screensaver.Screensaver.OnTimeOutListener
    public void onTimeOut(Screensaver screensaver) {
        dismiss();
        Log.e(this.TAG, "时间到了");
    }
}
