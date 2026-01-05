package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.exoplayer2.source.chunk.ChunkedTrackBlacklistUtil;
import en.openvem.standardv2.module.dialog.VipScanDialog;
import en.openvem.standardv2.presenter.SmallVipRegisterePresentCmpl;
import en.openvem.standardv2.ui.SmallVipRegistereView;
import en.openvem.standardv2.utils.CountDownTimerUtils;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class SmallVipRegistere extends LinearLayout implements View.OnClickListener, SmallVipRegistereView {
    private String TAG;
    Context context;
    private CountDownTimerUtils countDownTimerUtils;
    private EditText edit_vip_registered_phonenumber;
    private EditText edit_vip_registered_verification_code;
    private SmallVipRegisterePresentCmpl smallVipRegisterePresentCmpl;
    private VipScanDialog vipScanDialog;

    public SmallVipRegistere(Context context) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        this(context, null);
        this.context = context;
        initView();
    }

    public SmallVipRegistere(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallVipRegistere(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.vipScanDialog = null;
        this.smallVipRegisterePresentCmpl = null;
    }

    public void initView() throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        LayoutInflater.from(this.context).inflate(R.layout.vip_content_registered, this);
        this.smallVipRegisterePresentCmpl = new SmallVipRegisterePresentCmpl(this);
        TextView small_vip_resgister_zhuce = (TextView) findViewById(R.id.small_vip_resgister_zhuce);
        TextView tv_vip_getData = (TextView) findViewById(R.id.tv_vip_getData);
        this.edit_vip_registered_phonenumber = (EditText) findViewById(R.id.edit_vip_registered_phonenumber);
        this.edit_vip_registered_verification_code = (EditText) findViewById(R.id.edit_vip_registered_verification_code);
        this.countDownTimerUtils = new CountDownTimerUtils(tv_vip_getData, ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS, 1000L);
        tv_vip_getData.setOnClickListener(this);
        small_vip_resgister_zhuce.setOnClickListener(this);
        setEdit(this.edit_vip_registered_phonenumber);
        setEdit(this.edit_vip_registered_verification_code);
    }

    private void setEdit(EditText edit) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (Build.VERSION.SDK_INT <= 10) {
            edit.setInputType(0);
            return;
        }
        ((HomeSmallActivity) this.context).getWindow().setSoftInputMode(3);
        try {
            Method setSoftInputShownOnFocus = EditText.class.getMethod("setShowSoftInputOnFocus", Boolean.TYPE);
            setSoftInputShownOnFocus.setAccessible(true);
            setSoftInputShownOnFocus.invoke(edit, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws JSONException {
        switch (v.getId()) {
            case R.id.small_vip_resgister_zhuce /* 2131297380 */:
                String phoneedit = this.edit_vip_registered_phonenumber.getText().toString();
                String verification_code = this.edit_vip_registered_verification_code.getText().toString();
                this.smallVipRegisterePresentCmpl.showVipScanDialog(phoneedit, verification_code);
                this.edit_vip_registered_phonenumber.setText("");
                this.edit_vip_registered_verification_code.setText("");
                break;
            case R.id.tv_vip_getData /* 2131297584 */:
                String edit = this.edit_vip_registered_phonenumber.getText().toString();
                if (DataUtil.isMobileNO(edit)) {
                    this.countDownTimerUtils.start();
                    this.smallVipRegisterePresentCmpl.sendMs(edit);
                    break;
                } else {
                    ToastUtil.showToast(this.context, "Wrong phone number format");
                    break;
                }
        }
    }

    @Override // en.openvem.standardv2.ui.SmallVipRegistereView
    public void showVipScanDialog(String mobile, String sms_code) {
        VipScanDialog vipScanDialog = this.vipScanDialog;
        if (vipScanDialog != null) {
            vipScanDialog.dismiss();
            this.vipScanDialog = null;
        }
        VipScanDialog vipScanDialog2 = new VipScanDialog(this.context, mobile, sms_code);
        this.vipScanDialog = vipScanDialog2;
        vipScanDialog2.setCancelable(false);
        this.vipScanDialog.show();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.edit_vip_registered_phonenumber.setText("");
        this.edit_vip_registered_verification_code.setText("");
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    @Override // en.openvem.standardv2.ui.SmallVipRegistereView
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }
}
