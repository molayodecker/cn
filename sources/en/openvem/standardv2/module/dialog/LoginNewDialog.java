package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity;
import en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity;
import en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity;
import en.openvem.standardv2.module.main.activity_set.SetingActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsList;
import en.openvem.standardv2.module.screensaver.Screensaver;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class LoginNewDialog extends Dialog implements View.OnClickListener, Screensaver.OnTimeOutListener {
    private String TAG;
    private Context context;
    private Map<String, Object> data;
    private TextView dialog_login_new_0;
    private TextView dialog_login_new_1;
    private TextView dialog_login_new_2;
    private TextView dialog_login_new_3;
    private TextView dialog_login_new_4;
    private TextView dialog_login_new_5;
    private TextView dialog_login_new_6;
    private TextView dialog_login_new_7;
    private TextView dialog_login_new_8;
    private TextView dialog_login_new_9;
    private EditText lonin_edit;
    private Screensaver mScreensaver;
    private String resultText;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f7tv;
    private int[] tvId;

    public LoginNewDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = "LoginDialog";
        this.resultText = "";
        this.f7tv = new TextView[]{this.dialog_login_new_0, this.dialog_login_new_1, this.dialog_login_new_2, this.dialog_login_new_3, this.dialog_login_new_4, this.dialog_login_new_5, this.dialog_login_new_6, this.dialog_login_new_7, this.dialog_login_new_8, this.dialog_login_new_9};
        this.tvId = new int[]{R.id.dialog_login_new_0, R.id.dialog_login_new_1, R.id.dialog_login_new_2, R.id.dialog_login_new_3, R.id.dialog_login_new_4, R.id.dialog_login_new_5, R.id.dialog_login_new_6, R.id.dialog_login_new_7, R.id.dialog_login_new_8, R.id.dialog_login_new_9};
        this.context = context;
    }

    public LoginNewDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = "LoginDialog";
        this.resultText = "";
        this.f7tv = new TextView[]{this.dialog_login_new_0, this.dialog_login_new_1, this.dialog_login_new_2, this.dialog_login_new_3, this.dialog_login_new_4, this.dialog_login_new_5, this.dialog_login_new_6, this.dialog_login_new_7, this.dialog_login_new_8, this.dialog_login_new_9};
        this.tvId = new int[]{R.id.dialog_login_new_0, R.id.dialog_login_new_1, R.id.dialog_login_new_2, R.id.dialog_login_new_3, R.id.dialog_login_new_4, R.id.dialog_login_new_5, R.id.dialog_login_new_6, R.id.dialog_login_new_7, R.id.dialog_login_new_8, R.id.dialog_login_new_9};
        this.data = data;
        this.context = context;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) throws IllegalAccessException, NoSuchMethodException, IOException, SecurityException, IllegalArgumentException, InvocationTargetException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_login_new);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f7tv;
            if (i >= textViewArr.length) {
                break;
            }
            textViewArr[i] = (TextView) findViewById(this.tvId[i]);
            this.f7tv[i].setOnClickListener(this);
            i++;
        }
        ImageView dialog_new_exit = (ImageView) findViewById(R.id.dialog_new_exit);
        TextView dialog_login_new_sure = (TextView) findViewById(R.id.dialog_login_new_sure);
        this.lonin_edit = (EditText) findViewById(R.id.dialog_login_new_edit);
        String login_input_ = Language.getProperties_3("login_input_" + ConfigUtil.select_Language);
        this.lonin_edit.setHint(login_input_);
        setEdit(this.lonin_edit);
        String sure = Language.getProperties_3("sure_" + ConfigUtil.select_Language);
        dialog_login_new_sure.setText(sure);
        dialog_login_new_sure.setOnClickListener(this);
        dialog_new_exit.setOnClickListener(this);
        TextView dialog_login_new_delete = (TextView) findViewById(R.id.dialog_login_new_delete);
        String delete = Language.getProperties_3("delete_" + ConfigUtil.select_Language);
        dialog_login_new_delete.setText(delete);
        dialog_login_new_delete.setOnClickListener(this);
        TextView dialog_password = (TextView) findViewById(R.id.dialog_password);
        String password = Language.getProperties_3("password_" + ConfigUtil.select_Language);
        dialog_password.setText(password);
        TextView login = (TextView) findViewById(R.id.login);
        String login_ = Language.getProperties_3("login_" + ConfigUtil.select_Language);
        login.setText(login_);
        Log.e("LoginNewDialog", "onCreate");
        Screensaver screensaver = new Screensaver(30000);
        this.mScreensaver = screensaver;
        screensaver.setOnTimeOutListener(this);
        Screensaver screensaver2 = this.mScreensaver;
        if (screensaver2 != null) {
            screensaver2.resetTime();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws JSONException, IOException {
        switch (view.getId()) {
            case R.id.dialog_login_new_0 /* 2131296528 */:
                addNumber(0);
                break;
            case R.id.dialog_login_new_1 /* 2131296529 */:
                addNumber(1);
                break;
            case R.id.dialog_login_new_2 /* 2131296530 */:
                addNumber(2);
                break;
            case R.id.dialog_login_new_3 /* 2131296531 */:
                addNumber(3);
                break;
            case R.id.dialog_login_new_4 /* 2131296532 */:
                addNumber(4);
                break;
            case R.id.dialog_login_new_5 /* 2131296533 */:
                addNumber(5);
                break;
            case R.id.dialog_login_new_6 /* 2131296534 */:
                addNumber(6);
                break;
            case R.id.dialog_login_new_7 /* 2131296535 */:
                addNumber(7);
                break;
            case R.id.dialog_login_new_8 /* 2131296536 */:
                addNumber(8);
                break;
            case R.id.dialog_login_new_9 /* 2131296537 */:
                addNumber(9);
                break;
            case R.id.dialog_login_new_delete /* 2131296538 */:
                backSpoace();
                break;
            case R.id.dialog_login_new_sure /* 2131296540 */:
                login(this.lonin_edit.getText().toString());
                break;
            case R.id.dialog_new_exit /* 2131296553 */:
                dismiss();
                break;
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
        Log.e("LoginDialog", "dismiss");
    }

    private void setEdit(EditText edit) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (Build.VERSION.SDK_INT <= 10) {
            edit.setInputType(0);
            return;
        }
        Context context = this.context;
        if (context instanceof HomeSmallActivity) {
            ((HomeSmallActivity) context).getWindow().setSoftInputMode(3);
        } else if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).getWindow().setSoftInputMode(3);
        } else if (context instanceof PickUpStandbyActivity) {
            ((PickUpStandbyActivity) context).getWindow().setSoftInputMode(3);
        }
        try {
            Method setSoftInputShownOnFocus = EditText.class.getMethod("setShowSoftInputOnFocus", Boolean.TYPE);
            setSoftInputShownOnFocus.setAccessible(true);
            setSoftInputShownOnFocus.invoke(edit, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void intent_To_Activity(Class activity) {
        Intent intent = new Intent();
        intent.setClass(this.context, activity);
        this.context.startActivity(intent);
        dismiss();
    }

    private void login(final String password) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put(GoodsList.PASSWORD, password);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.LOGIN, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.LoginNewDialog.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(LoginNewDialog.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        LoginNewDialog.this.intent_To_Activity(SetingActivity.class);
                    } else {
                        ToastUtil.showToast(LoginNewDialog.this.context, msg);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                String pass = ConfigUtil.api_machine_no;
                int len = pass.length();
                if (len > 5) {
                    String num = pass.substring(len - 6, len);
                    if (password.equals(num + "86")) {
                        LoginNewDialog.this.intent_To_Activity(SetingActivity.class);
                        return;
                    }
                    String login_error_one_ = Language.getProperties_3("login_error_one_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(LoginNewDialog.this.context, login_error_one_);
                    return;
                }
                String login_error_three_ = Language.getProperties_3("login_error_three_" + ConfigUtil.select_Language);
                ToastUtil.showToast(LoginNewDialog.this.context, login_error_three_);
            }
        });
    }

    private void backSpoace() {
        if (this.resultText.length() > 0) {
            String str = this.resultText;
            this.resultText = str.substring(0, str.length() - 1);
        }
        if (this.resultText.length() >= 1) {
            this.lonin_edit.setText(this.resultText);
        } else {
            this.lonin_edit.setText("");
        }
    }

    private void addNumber(int num) throws IOException {
        if (this.resultText.length() < 13) {
            String str = this.resultText + num;
            this.resultText = str;
            this.lonin_edit.setText(str);
            return;
        }
        String login_error_two_ = Language.getProperties_3("login_error_two_" + ConfigUtil.select_Language);
        ToastUtil.showToast(this.context, login_error_two_);
    }

    @Override // android.app.Dialog, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent ev) {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.resetTime();
        }
        return super.dispatchTouchEvent(ev);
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
