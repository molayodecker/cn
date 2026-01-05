package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.adapter.VipRechageAdapter;
import en.openvem.standardv2.module.interfase.PayInterfase;
import en.openvem.standardv2.presenter.SmallVipRechargePresentCmpl;
import en.openvem.standardv2.ui.SmallVipRechargeView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class SmallVipRechage extends LinearLayout implements View.OnClickListener, SmallVipRechargeView, PayInterfase {
    private String TAG;
    Context context;
    private EditText edit_vip_recharged_phonenumber;
    private Handler handler;
    private SmallAccountVip smallAccountVip;
    private SmallVipRechargePresentCmpl smallVipRechargePresentCmpl;
    private VipRechageAdapter vipRechageAdapter;

    public SmallVipRechage(Context context) {
        this(context, null);
        this.context = context;
        SmallVipRechargePresentCmpl smallVipRechargePresentCmpl = new SmallVipRechargePresentCmpl(this, context);
        this.smallVipRechargePresentCmpl = smallVipRechargePresentCmpl;
        smallVipRechargePresentCmpl.init();
        this.handler = new Handler(Looper.myLooper());
    }

    public SmallVipRechage(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallVipRechage(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.vipRechageAdapter = null;
        this.smallAccountVip = null;
        this.TAG = getClass().getSimpleName();
        this.handler = null;
    }

    @Override // en.openvem.standardv2.ui.SmallVipRechargeView
    public void initView(List<Map<String, Object>> data) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        LayoutInflater.from(this.context).inflate(R.layout.vip_content_recharge, this);
        this.smallAccountVip = new SmallAccountVip(this.context);
        EditText editText = (EditText) findViewById(R.id.edit_vip_recharged_phonenumber);
        this.edit_vip_recharged_phonenumber = editText;
        setEdit(editText);
        TextView vip_content_racharge_rechargeview = (TextView) findViewById(R.id.vip_content_racharge_rechargeview);
        vip_content_racharge_rechargeview.setOnClickListener(this);
        GridView vip_content_racharge_gridview = (GridView) findViewById(R.id.vip_content_racharge_gridview);
        VipRechageAdapter vipRechageAdapter = new VipRechageAdapter(this.context, data);
        this.vipRechageAdapter = vipRechageAdapter;
        vip_content_racharge_gridview.setAdapter((ListAdapter) vipRechageAdapter);
        vip_content_racharge_gridview.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallVipRechage.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SmallVipRechage.this.smallVipRechargePresentCmpl.onItemClick(position, parent, view);
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void success() {
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void doPay(final String card_no) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallVipRechage.2
            @Override // java.lang.Runnable
            public void run() {
                SmallVipRechage.this.edit_vip_recharged_phonenumber.setText(card_no);
            }
        });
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

    @Override // en.openvem.standardv2.ui.SmallVipRechargeView
    public void onItemClick(int position, AdapterView<?> parent, View view, int lastPosition) {
        TextView textView = (TextView) parent.getChildAt(lastPosition).findViewById(R.id.rechage_number);
        textView.setBackgroundResource(R.drawable.vip_full_white);
        textView.setTextColor(this.context.getResources().getColor(R.color.background));
        TextView textViewselect = (TextView) view.findViewById(R.id.rechage_number);
        textViewselect.setBackgroundResource(R.drawable.roundcorner_2);
        textViewselect.setTextColor(-1);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws JSONException {
        switch (v.getId()) {
            case R.id.vip_content_racharge_rechargeview /* 2131297629 */:
                String account = this.edit_vip_recharged_phonenumber.getText().toString();
                this.smallVipRechargePresentCmpl.createRecharge(account);
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.SmallVipRechargeView
    public void notifyData() {
        VipRechageAdapter vipRechageAdapter = this.vipRechageAdapter;
        if (vipRechageAdapter != null) {
            vipRechageAdapter.notifyDataSetChanged();
        }
    }

    public void getRecharge() {
        this.smallVipRechargePresentCmpl.getRecharge();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        PayCallBack.setCallBack(this);
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        PayCallBack.setCallBack(null);
        this.edit_vip_recharged_phonenumber.setText("");
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    @Override // en.openvem.standardv2.ui.SmallVipRechargeView
    public void gtToSmallAccountVip(Bitmap bitmap, String phone, String balance, String recgarge, int order_id, String card_on) {
        ((HomeSmallActivity) this.context).addContentView(this.smallAccountVip);
        this.smallAccountVip.setImageView(bitmap, phone, balance, recgarge, card_on);
        ((HomeSmallActivity) this.context).showOrderCancelView("Cancel the deal");
        this.smallAccountVip.startServie(order_id, UrlConfig.RECHARGE_PAY_STATUS);
    }

    @Override // en.openvem.standardv2.ui.SmallVipRechargeView
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }
}
