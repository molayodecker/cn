package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.CallBack.OrderPayCallBack;
import en.openvem.standardv2.module.interfase.OrderPayInterface;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.SmallAccountVipView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmallAccountVip extends LinearLayout implements View.OnClickListener, SmallAccountVipView, OrderPayInterface {
    private String TAG;
    LinearLayout account_vip;
    Context context;
    private Handler handler;
    private String phone;
    ImageView small_account_alipay_image;
    LinearLayout small_account_vip_buttom;
    LinearLayout small_account_vip_success;
    TextView small_vip_balance;
    TextView small_vip_card_no;
    TextView small_vip_phone;
    TextView small_vip_recharge;
    private int time;
    private Timer timer;
    private TextView vip_time;

    static /* synthetic */ int access$010(SmallAccountVip x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public SmallAccountVip(Context context) {
        this(context, null);
        this.context = context;
        initView();
    }

    public SmallAccountVip(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallAccountVip(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = "SmallAccountVip";
        this.timer = null;
    }

    public void initView() {
        LayoutInflater.from(this.context).inflate(R.layout.account_vip, this);
        this.small_account_alipay_image = (ImageView) findViewById(R.id.small_account_alipay_image);
        this.small_vip_phone = (TextView) findViewById(R.id.small_vip_phone);
        this.small_vip_balance = (TextView) findViewById(R.id.small_vip_balance);
        this.small_vip_card_no = (TextView) findViewById(R.id.small_vip_card_no);
        this.small_vip_recharge = (TextView) findViewById(R.id.small_vip_recharge);
        this.small_account_vip_buttom = (LinearLayout) findViewById(R.id.small_account_vip_buttom);
        this.small_account_vip_success = (LinearLayout) findViewById(R.id.small_account_vip_success);
        this.account_vip = (LinearLayout) findViewById(R.id.account_vip);
        this.vip_time = (TextView) findViewById(R.id.vip_time);
        this.handler = new Handler(Looper.myLooper());
    }

    @Override // en.openvem.standardv2.ui.SmallAccountVipView
    public void setImageView(Bitmap bitmap, String phone, String balance, String recgarge, String card_no_str) {
        this.small_account_alipay_image.setImageBitmap(bitmap);
        String phone_number = this.context.getString(R.string.phone_test, phone);
        String balance_number = this.context.getString(R.string.money_test, balance);
        String recharge_number = this.context.getString(R.string.recharge_test, recgarge);
        String card_no = this.context.getString(R.string.card_no, card_no_str);
        this.small_vip_phone.setText(phone_number);
        this.small_vip_card_no.setText(card_no);
        this.small_vip_balance.setText(balance_number);
        this.small_vip_recharge.setText(recharge_number);
        this.phone = phone;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
    }

    public void showAccountVipSuccess() {
        this.account_vip.setBackgroundColor(this.context.getResources().getColor(R.color.line_background));
        this.small_account_vip_buttom.setVisibility(8);
        this.small_account_vip_success.setVisibility(0);
        this.small_vip_recharge.setVisibility(8);
        ((HomeSmallActivity) this.context).showOrderCancelView("back");
    }

    public void showAccountVip() {
        this.account_vip.setBackgroundColor(this.context.getResources().getColor(R.color.white));
        this.small_account_vip_buttom.setVisibility(0);
        this.small_account_vip_success.setVisibility(8);
        this.small_vip_recharge.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountVipView
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        showAccountVip();
        OrderPayCallBack.setCallBack(this);
        startTimer();
        ConfigUtil.ORDERCANCEL = 2;
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        OrderNew.getInstance().stopOrderTimer();
        OrderPayCallBack.setCallBack(null);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    public void startServie(int order_id, String url) {
        OrderNew.getInstance().startOrderTimer(order_id, url);
    }

    private void startTimer() {
        this.time = 120;
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallAccountVip.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (SmallAccountVip.this.time > 0) {
                    SmallAccountVip.access$010(SmallAccountVip.this);
                }
                SmallAccountVip.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallAccountVip.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SmallAccountVip.this.time == 0) {
                            ((HomeSmallActivity) SmallAccountVip.this.context).hideOrderCancelView();
                            ((HomeSmallActivity) SmallAccountVip.this.context).addContentView(((HomeSmallActivity) SmallAccountVip.this.context).smallVip);
                        }
                        SmallAccountVip.this.vip_time.setText(SmallAccountVip.this.time + "");
                    }
                });
            }
        }, 1000L, 1000L);
    }

    private void successTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallAccountVip.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmallAccountVip.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallAccountVip.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ((HomeSmallActivity) SmallAccountVip.this.context).hideOrderCancelView();
                        ((HomeSmallActivity) SmallAccountVip.this.context).addContentView(((HomeSmallActivity) SmallAccountVip.this.context).smallVip);
                    }
                });
            }
        }, 3000L);
    }

    @Override // en.openvem.standardv2.module.interfase.OrderPayInterface
    public void orderPaySuccess(int order_id, String order_no) {
        Log.e(this.TAG, "paySuccess: " + order_id);
        getBalance();
        showAccountVipSuccess();
        successTimer();
    }

    public void getBalance() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_BALANCE + this.phone, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallAccountVip.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    JSONObject data = jsonObject.getJSONObject("data");
                    Log.e(SmallAccountVip.this.TAG, jsonObject.toString());
                    if (json_code == 1) {
                        String balance = data.getString("balance");
                        String phone_balance = SmallAccountVip.this.context.getString(R.string.money_test, balance);
                        SmallAccountVip.this.small_vip_balance.setText(phone_balance);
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
