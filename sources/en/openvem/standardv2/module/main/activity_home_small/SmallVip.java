package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import en.openvem.standardv2.presenter.SmallVipPresentCmpl;
import en.openvem.standardv2.ui.SmallVipView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class SmallVip extends LinearLayout implements View.OnClickListener, View.OnTouchListener, SmallVipView {
    private String TAG;
    Context context;
    private EditText edit_vip_recharged_phonenumber;
    private EditText edit_vip_registered_phonenumber;
    private EditText edit_vip_registered_verification_code;
    private String resultText;
    private SmallVipPresentCmpl smallVipPresentCmpl;
    SmallVipRechage smallVipRechage;
    SmallVipRegistere smallVipRegistere;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f11tv;
    private int[] tvId;
    private TextView vip_0;
    private TextView vip_1;
    private TextView vip_2;
    private TextView vip_3;
    private TextView vip_4;
    private TextView vip_5;
    private TextView vip_6;
    private TextView vip_7;
    private TextView vip_8;
    private TextView vip_9;
    private TextView vip_clear;
    LinearLayout vip_content;
    TextView vip_recharged_select;
    TextView vip_registered_select;

    public SmallVip(Context context) {
        this(context, null);
        this.context = context;
        initView();
        initId();
        initOnclick();
    }

    public SmallVip(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallVip(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = "SmallVip";
        this.smallVipRechage = null;
        this.smallVipRegistere = null;
        this.f11tv = new TextView[]{this.vip_0, this.vip_1, this.vip_2, this.vip_3, this.vip_4, this.vip_5, this.vip_6, this.vip_7, this.vip_8, this.vip_9, this.vip_clear};
        this.tvId = new int[]{R.id.vip_0, R.id.vip_1, R.id.vip_2, R.id.vip_3, R.id.vip_4, R.id.vip_5, R.id.vip_6, R.id.vip_7, R.id.vip_8, R.id.vip_9, R.id.vip_clear};
        this.resultText = "";
        this.smallVipPresentCmpl = null;
    }

    public void initView() {
        LayoutInflater.from(this.context).inflate(R.layout.small_content_vip, this);
        this.smallVipPresentCmpl = new SmallVipPresentCmpl(this);
        this.vip_content = (LinearLayout) findViewById(R.id.vip_content);
        this.smallVipRechage = new SmallVipRechage(this.context);
        this.smallVipRegistere = new SmallVipRegistere(this.context);
        addContentView(this.smallVipRechage);
        TextView textView = (TextView) findViewById(R.id.vip_registered_select);
        this.vip_registered_select = textView;
        textView.setOnClickListener(this);
        TextView textView2 = (TextView) findViewById(R.id.vip_recharged_select);
        this.vip_recharged_select = textView2;
        textView2.setOnClickListener(this);
        EditText editText = (EditText) this.smallVipRechage.findViewById(R.id.edit_vip_recharged_phonenumber);
        this.edit_vip_recharged_phonenumber = editText;
        editText.setOnTouchListener(this);
        EditText editText2 = (EditText) this.smallVipRegistere.findViewById(R.id.edit_vip_registered_phonenumber);
        this.edit_vip_registered_phonenumber = editText2;
        editText2.setOnTouchListener(this);
        EditText editText3 = (EditText) this.smallVipRegistere.findViewById(R.id.edit_vip_registered_verification_code);
        this.edit_vip_registered_verification_code = editText3;
        editText3.setOnTouchListener(this);
        show_Edit_Vip_Recharged_Phonenumber();
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View v, MotionEvent event) {
        switch (v.getId()) {
            case R.id.edit_vip_registered_phonenumber /* 2131296576 */:
                this.smallVipPresentCmpl.vip_Registered_Phonenumber_OnTouch(this.edit_vip_registered_phonenumber.getText().toString());
                break;
            case R.id.edit_vip_registered_verification_code /* 2131296577 */:
                this.smallVipPresentCmpl.vip_Registered_Code_OnTouch(this.edit_vip_registered_verification_code.getText().toString());
                break;
        }
        return false;
    }

    public void getRecharge() {
        this.smallVipRechage.getRecharge();
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void show_Edit_Vip_Registered_Verification_Code() {
        this.edit_vip_registered_verification_code.requestFocus();
        this.edit_vip_registered_verification_code.setCursorVisible(true);
        this.edit_vip_registered_phonenumber.clearFocus();
        this.edit_vip_registered_phonenumber.setCursorVisible(false);
        this.edit_vip_recharged_phonenumber.clearFocus();
        this.edit_vip_recharged_phonenumber.setCursorVisible(false);
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void show_Edit_Vip_Recharged_Phonenumber() {
        this.edit_vip_recharged_phonenumber.requestFocus();
        this.edit_vip_recharged_phonenumber.setCursorVisible(true);
        this.edit_vip_registered_phonenumber.clearFocus();
        this.edit_vip_registered_phonenumber.setCursorVisible(false);
        this.edit_vip_registered_verification_code.clearFocus();
        this.edit_vip_registered_verification_code.setCursorVisible(false);
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void setEdit_Vip_Recharged_Phonenumber(String msg) {
        this.edit_vip_recharged_phonenumber.setText(msg);
        int length = msg.length();
        if (length <= 10) {
            this.edit_vip_recharged_phonenumber.setSelection(length);
        }
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void setEdit_Vip_Registered_Phonenumber(String msg) {
        this.edit_vip_registered_phonenumber.setText(msg);
        int length = msg.length();
        if (length <= 10) {
            this.edit_vip_registered_phonenumber.setSelection(length);
        }
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void setEdit_Vip_Registered_Verification_Code(String msg) {
        this.edit_vip_registered_verification_code.setText(msg);
        int length = msg.length();
        if (length <= 10) {
            this.edit_vip_registered_verification_code.setSelection(length);
        }
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void show_Edit_Vip_Registered_Phonenumber() {
        this.edit_vip_registered_phonenumber.requestFocus();
        this.edit_vip_registered_phonenumber.setCursorVisible(true);
        this.edit_vip_registered_verification_code.clearFocus();
        this.edit_vip_registered_verification_code.setCursorVisible(false);
        this.edit_vip_recharged_phonenumber.clearFocus();
        this.edit_vip_recharged_phonenumber.setCursorVisible(false);
    }

    public void addContentView(View view) {
        this.vip_content.removeAllViews();
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        this.vip_content.addView(view);
    }

    public void initId() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f11tv;
            if (i < textViewArr.length) {
                textViewArr[i] = (TextView) findViewById(this.tvId[i]);
                i++;
            } else {
                return;
            }
        }
    }

    public void initOnclick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f11tv;
            if (i < textViewArr.length) {
                textViewArr[i].setOnClickListener(this);
                i++;
            } else {
                return;
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws Resources.NotFoundException {
        switch (v.getId()) {
            case R.id.vip_0 /* 2131297616 */:
                this.smallVipPresentCmpl.addNumber(0);
                break;
            case R.id.vip_1 /* 2131297617 */:
                this.smallVipPresentCmpl.addNumber(1);
                break;
            case R.id.vip_2 /* 2131297618 */:
                this.smallVipPresentCmpl.addNumber(2);
                break;
            case R.id.vip_3 /* 2131297619 */:
                this.smallVipPresentCmpl.addNumber(3);
                break;
            case R.id.vip_4 /* 2131297620 */:
                this.smallVipPresentCmpl.addNumber(4);
                break;
            case R.id.vip_5 /* 2131297621 */:
                this.smallVipPresentCmpl.addNumber(5);
                break;
            case R.id.vip_6 /* 2131297622 */:
                this.smallVipPresentCmpl.addNumber(6);
                break;
            case R.id.vip_7 /* 2131297623 */:
                this.smallVipPresentCmpl.addNumber(7);
                break;
            case R.id.vip_8 /* 2131297624 */:
                this.smallVipPresentCmpl.addNumber(8);
                break;
            case R.id.vip_9 /* 2131297625 */:
                this.smallVipPresentCmpl.addNumber(9);
                break;
            case R.id.vip_clear /* 2131297626 */:
                this.smallVipPresentCmpl.backSpoace(this.context);
                break;
            case R.id.vip_recharged_select /* 2131297632 */:
                addContentView(this.smallVipRechage);
                rechargedOnClick();
                this.smallVipPresentCmpl.vip_Recharged_Phonenumber_OnTouch(this.edit_vip_recharged_phonenumber.getText().toString());
                break;
            case R.id.vip_registered_select /* 2131297633 */:
                addContentView(this.smallVipRegistere);
                registeredOnClick();
                this.smallVipPresentCmpl.vip_Registered_Phonenumber_OnTouch(this.edit_vip_registered_phonenumber.getText().toString());
                break;
        }
    }

    public void rechargedOnClick() {
        this.vip_registered_select.setBackgroundResource(R.drawable.vip_recharge_shape);
        this.vip_registered_select.setTextColor(Color.parseColor("#ee7b38"));
        this.vip_recharged_select.setBackgroundResource(R.drawable.vip_registered_shape);
        this.vip_recharged_select.setTextColor(-1);
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void registeredOnClick() {
        this.vip_registered_select.setBackgroundResource(R.drawable.vip_recharge_shape_2);
        this.vip_registered_select.setTextColor(-1);
        this.vip_recharged_select.setBackgroundResource(R.drawable.vip_registered_shape_2);
        this.vip_recharged_select.setTextColor(Color.parseColor("#ee7b38"));
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        getRecharge();
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.smallVipPresentCmpl.clearTextData();
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    @Override // en.openvem.standardv2.ui.SmallVipView
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }
}
