package en.openvem.standardv2.module.main.activity_home_small;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.LayoutTransition;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.transition.Transition;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.google.android.exoplayer2.text.ttml.TtmlNode;
import com.qiniu.android.utils.Constants;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import com.shuyu.gsyvideoplayer.utils.GSYVideoType;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import com.tencent.wxpayface.WxPayFace;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.NetWork.NetWorkHelper;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv2.module.banner.GlideImageLoader;
import en.openvem.standardv2.module.banner.Transformer;
import en.openvem.standardv2.module.dialog.CustomerTeleDialog;
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.dialog.LoginNewDialog;
import en.openvem.standardv2.module.dialog.ZProgressHUD;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.screensaver.Screensaver;
import en.openvem.standardv2.presenter.HomeSmallPresenter;
import en.openvem.standardv2.service.ClientEntry;
import en.openvem.standardv2.service.MQTTMessage;
import en.openvem.standardv2.service.MQTTService;
import en.openvem.standardv2.ui.HomeSmallView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv3.R;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public class HomeSmallActivity extends AppCompatActivity implements View.OnClickListener, HomeSmallView, Screensaver.OnTimeOutListener {

    @BindView(R.id.home_banner)
    Banner banner;
    private CustomerTeleDialog customerTeleDialog;

    @BindView(R.id.detail_player)
    ListGSYVideoPlayer detailPlayer;
    public HomePageView homePageView;
    public HomeSmallPresenter homeSmallPresenter;

    @BindView(R.id.home_order_cancel)
    LinearLayout home_order_cancel;

    @BindView(R.id.home_small_content)
    ConstraintLayout home_small_content;

    @BindView(R.id.home_tab_content_pickup)
    LinearLayout home_tab_content_pickup;
    private ImageView home_tab_content_pickup_image;

    @BindView(R.id.home_tab_content_purchase)
    LinearLayout home_tab_content_purchase;
    private ImageView home_tab_content_purchase_image;

    @BindView(R.id.home_tab_content_vip)
    LinearLayout home_tab_content_vip;
    private ImageView home_tab_content_vip_image;
    public LoadingDialog loadingDialog;
    public int mGsmSignalStrength;
    public PhoneStateListener mListener;
    private MyReceiver mMyReceiver;
    private Screensaver mScreensaver;
    public TelephonyManager mTelephonyManager;

    @BindView(R.id.order_cancel_doing)
    TextView order_cancel_doing;

    @BindView(R.id.order_cancel_gone)
    TextView order_cancel_gone;
    private int ressid;
    public SmallAccountWxPay smallAccount;

    @BindView(R.id.tab_content)
    ConstraintLayout tab_content;
    private Transition transition;
    private TextView tv1;
    private TextView tv2;
    private TextView tv3;

    @BindView(R.id.tv_home_small_equipment_name)
    TextView tv_home_small_equipment_name;

    @BindView(R.id.tv_home_small_equipment_no)
    TextView tv_home_small_equipment_no;

    @BindView(R.id.tv_home_small_equipment_phone)
    TextView tv_home_small_equipment_phone;

    @BindView(R.id.tv_seting_login)
    TextView tv_seting_login;
    public SmallPickGoods smallPickGoods = null;
    public SmallVip smallVip = null;
    private LoginNewDialog loginNewDialog = null;
    private String TAG = getClass().getSimpleName();
    private boolean standBy = false;
    private final String NETWORK_STATE_CHANGE = "android.net.conn.CONNECTIVITY_CHANGE";

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) throws IOException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_small);
        ButterKnife.bind(this);
        EventBus.getDefault().register(this);
        this.homeSmallPresenter = new HomeSmallPresenter(this, this);
        initView();
        initTab();
        MyApplication.getInstance().addActivity(this);
        PostUtil.updateVersion(getVersion(), 5);
        CommandSendUtil.openSerial();
        this.homePageView.updateCallBack(true);
        this.homePageView.openShoppingCallBack(true);
        this.homeSmallPresenter.getScan2payConfig();
        this.mTelephonyManager = (TelephonyManager) getSystemService(SystemData.SYSTEM_PHONE);
        registReceiver();
        PhoneStatListener phoneStatListener = new PhoneStatListener();
        this.mListener = phoneStatListener;
        this.mTelephonyManager.listen(phoneStatListener, 0);
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ClientEntry.getInstance().main(HomeSmallActivity.this);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        }).start();
    }

    public String getVersion() throws PackageManager.NameNotFoundException {
        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(getPackageName(), 0);
            String version = info.versionName;
            return version;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(MQTTMessage mqttMessage) {
        String msg = DataUtil.getBase64Data(mqttMessage.getMessage());
        this.homePageView.mqttPush(mqttMessage.getMyTopic(), msg);
        Log.e(MQTTService.TAG, "mqtt:" + msg);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        this.standBy = false;
        Log.i(this.TAG, "onPause");
        releaseGSYVideo();
        CustomerTeleDialog customerTeleDialog = this.customerTeleDialog;
        if (customerTeleDialog != null) {
            customerTeleDialog.dismiss();
            this.customerTeleDialog = null;
        }
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        this.standBy = true;
        this.homePageView.notice();
        this.homeSmallPresenter.startDetailPlayer();
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.resetTime();
        }
        Log.i(this.TAG, "onResume");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.i(this.TAG, "onDestroy");
        EventBus.getDefault().unregister(this);
        unregisterReceiver();
        this.mTelephonyManager.listen(this.mListener, 256);
        MyApplication.getInstance().removeActivity(this);
        this.homePageView.updateCallBack(false);
        this.homePageView.openShoppingCallBack(false);
        this.homePageView.clearData();
        try {
            WxPayFace.getInstance().releaseWxpayface(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
        ClientEntry.getInstance().disConnect();
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void showLoading(String msg) {
        ZProgressHUD.getInstance(this).setMessage(msg);
        ZProgressHUD.getInstance(this).setSpinnerType(0);
        ZProgressHUD.getInstance(this).setCancelable(false);
        ZProgressHUD.getInstance(this).show();
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void dissLoading() {
        ZProgressHUD.getInstance(this).dismiss();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.home_tab_content_pickup /* 2131296720 */:
                this.homeSmallPresenter.navigation_dashboard_onClick();
                break;
            case R.id.home_tab_content_purchase /* 2131296721 */:
                this.homeSmallPresenter.navigation_home_onClick();
                break;
            case R.id.home_tab_content_vip /* 2131296722 */:
                this.homeSmallPresenter.navigation_notifications_onClick();
                break;
            case R.id.order_cancel_gone /* 2131297111 */:
                this.homeSmallPresenter.orderCancel();
                break;
            case R.id.tv_home_small_equipment_phone /* 2131297522 */:
                showCustomerDialog();
                break;
        }
    }

    public void orderCancel() {
        this.homeSmallPresenter.orderCancel();
    }

    public void showCustomerDialog() {
        if (this.customerTeleDialog == null) {
            this.customerTeleDialog = new CustomerTeleDialog(this);
        }
        if (!this.customerTeleDialog.isShowing()) {
            this.customerTeleDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void navigation_home_onClick() {
        addContentView(this.homePageView);
        tabPurOnclick();
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void navigation_dashboard_onClick() {
        addContentView(this.smallPickGoods);
        tabPickupOnclick();
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void navigation_notifications_onClick() {
        addContentView(this.smallVip);
        tabVipOnclick();
    }

    public void initView() throws IOException {
        this.homePageView = new HomePageView(this);
        this.smallVip = new SmallVip(this);
        this.smallPickGoods = new SmallPickGoods(this);
        this.smallAccount = new SmallAccountWxPay(this);
        addHomePageView();
        this.home_tab_content_purchase.setOnClickListener(this);
        this.home_tab_content_pickup.setOnClickListener(this);
        this.home_tab_content_vip.setOnClickListener(this);
        this.order_cancel_gone.setOnClickListener(this);
        this.tv_seting_login.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                HomeSmallActivity.this.showLoginNewDialog();
                return false;
            }
        });
        this.homeSmallPresenter.getBanner();
        String contact = Language.getProperties_3("customer_" + ConfigUtil.select_Language);
        StringBuilder sb = new StringBuilder();
        sb.append(Language.getProperties_3("equipment_no_" + ConfigUtil.select_Language));
        sb.append(":");
        sb.append(ConfigUtil.api_machine_no);
        String machine_no = sb.toString();
        String order_cancel = Language.getProperties_3("order_cancel_" + ConfigUtil.select_Language);
        this.tv_home_small_equipment_no.setText(machine_no);
        this.tv_home_small_equipment_name.setText(ConfigUtil.machine_total_name);
        this.tv_home_small_equipment_phone.setText(contact);
        this.order_cancel_gone.setText(order_cancel);
        this.tv_home_small_equipment_phone.setOnClickListener(this);
        Screensaver screensaver = new Screensaver(ConfigUtil.age_delay_time);
        this.mScreensaver = screensaver;
        screensaver.setOnTimeOutListener(this);
        LayoutTransition mLayoutTransition = new LayoutTransition();
        mLayoutTransition.setAnimator(2, getAppearingAnimation());
        mLayoutTransition.setDuration(2, 400L);
        mLayoutTransition.setStartDelay(2, 0L);
        mLayoutTransition.setAnimator(3, getDisappearingAnimation());
        mLayoutTransition.setDuration(3, 400L);
        mLayoutTransition.setAnimator(0, getAppearingChangeAnimation());
        mLayoutTransition.setDuration(400L);
        mLayoutTransition.setAnimator(1, getDisappearingChangeAnimation());
        mLayoutTransition.setDuration(400L);
        mLayoutTransition.enableTransitionType(1);
        mLayoutTransition.setStartDelay(1, 0L);
        mLayoutTransition.addTransitionListener(new LayoutTransition.TransitionListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity.3
            @Override // android.animation.LayoutTransition.TransitionListener
            public void startTransition(LayoutTransition transition, ViewGroup container, View view, int transitionType) {
                Log.i("zyq", "LayoutTransition:startTransition");
            }

            @Override // android.animation.LayoutTransition.TransitionListener
            public void endTransition(LayoutTransition transition, ViewGroup container, View view, int transitionType) {
                Log.i("zyq", "LayoutTransition:endTransition");
            }
        });
        this.home_small_content.setLayoutTransition(mLayoutTransition);
    }

    public void showLoginNewDialog() {
        LoginNewDialog loginNewDialog = this.loginNewDialog;
        if (loginNewDialog != null) {
            loginNewDialog.dismiss();
            this.loginNewDialog = null;
        }
        LoginNewDialog loginNewDialog2 = new LoginNewDialog(this);
        this.loginNewDialog = loginNewDialog2;
        loginNewDialog2.setCancelable(false);
        this.loginNewDialog.show();
    }

    public void initTab() throws IOException {
        ImageView imageView = (ImageView) this.home_tab_content_purchase.findViewById(R.id.tab_content_image);
        this.home_tab_content_purchase_image = imageView;
        imageView.setImageResource(R.mipmap.select_per);
        TextView textView = (TextView) this.home_tab_content_purchase.findViewById(R.id.tab_content_text);
        this.tv1 = textView;
        textView.setText(Language.getProperties_3("buy_" + ConfigUtil.select_Language));
        this.tv1.setTextColor(Color.parseColor("#FA513A"));
        ImageView imageView2 = (ImageView) this.home_tab_content_pickup.findViewById(R.id.tab_content_image);
        this.home_tab_content_pickup_image = imageView2;
        imageView2.setImageResource(R.mipmap.unselect_pick);
        this.tv2 = (TextView) this.home_tab_content_pickup.findViewById(R.id.tab_content_text);
        String key = "pick_" + ConfigUtil.select_Language;
        String msg = Language.getProperties_3(key);
        Log.e(this.TAG, "key:" + key + ",msg:" + msg);
        this.tv2.setText(msg);
        ImageView imageView3 = (ImageView) this.home_tab_content_vip.findViewById(R.id.tab_content_image);
        this.home_tab_content_vip_image = imageView3;
        imageView3.setImageResource(R.mipmap.unselect_vip);
        TextView textView2 = (TextView) this.home_tab_content_vip.findViewById(R.id.tab_content_text);
        this.tv3 = textView2;
        textView2.setText("VIP");
    }

    public void tabPurOnclick() {
        this.home_tab_content_purchase_image.setImageResource(R.mipmap.select_per);
        this.home_tab_content_pickup_image.setImageResource(R.mipmap.unselect_pick);
        this.home_tab_content_vip_image.setImageResource(R.mipmap.unselect_vip);
        this.tv1.setTextColor(Color.parseColor("#FA513A"));
        this.tv2.setTextColor(Color.parseColor("#999999"));
        this.tv3.setTextColor(Color.parseColor("#999999"));
    }

    public void tabPickupOnclick() {
        this.home_tab_content_purchase_image.setImageResource(R.mipmap.unselect_per);
        this.home_tab_content_pickup_image.setImageResource(R.mipmap.select_pick);
        this.home_tab_content_vip_image.setImageResource(R.mipmap.unselect_vip);
        this.tv1.setTextColor(Color.parseColor("#999999"));
        this.tv2.setTextColor(Color.parseColor("#FA513A"));
        this.tv3.setTextColor(Color.parseColor("#999999"));
    }

    public void tabVipOnclick() {
        this.home_tab_content_purchase_image.setImageResource(R.mipmap.unselect_per);
        this.home_tab_content_pickup_image.setImageResource(R.mipmap.unselect_pick);
        this.home_tab_content_vip_image.setImageResource(R.mipmap.select_vip);
        this.tv1.setTextColor(Color.parseColor("#999999"));
        this.tv2.setTextColor(Color.parseColor("#999999"));
        this.tv3.setTextColor(Color.parseColor("#FA513A"));
    }

    public void addHomePageView() {
        addContentView(this.homePageView);
    }

    public void addSmallAccount() {
        addContentView(this.smallAccount);
    }

    public void showOrderCancelView(List<GoodsDataModel> data, int num, String price, int is_cart) {
        this.smallAccount.initData(data, is_cart);
        this.smallAccount.setTotalPriceAndNumber(num + "", price);
        this.home_order_cancel.setVisibility(0);
        this.tab_content.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void addContentView(View view) {
        if (view == null) {
            return;
        }
        if (view instanceof HomePageView) {
            this.standBy = true;
            Screensaver screensaver = this.mScreensaver;
            if (screensaver != null) {
                screensaver.resetTime();
            }
        } else if (view instanceof SmallPickGoods) {
            this.standBy = true;
            Screensaver screensaver2 = this.mScreensaver;
            if (screensaver2 != null) {
                screensaver2.resetTime();
            }
        } else if (view instanceof SmallVip) {
            this.standBy = true;
            Screensaver screensaver3 = this.mScreensaver;
            if (screensaver3 != null) {
                screensaver3.resetTime();
            }
        } else {
            this.standBy = false;
            Screensaver screensaver4 = this.mScreensaver;
            if (screensaver4 != null) {
                screensaver4.stop();
            }
        }
        this.home_small_content.removeAllViews();
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        this.home_small_content.addView(view);
    }

    public void showOrderCancelView(String msg) {
        this.home_order_cancel.setVisibility(0);
        this.order_cancel_gone.setText(msg);
        this.tab_content.setVisibility(8);
    }

    public void resetTime() {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.resetTime();
        }
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void hideOrderCancelView() {
        this.home_order_cancel.setVisibility(8);
        this.tab_content.setVisibility(0);
        this.order_cancel_doing.setText("");
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void hideButtomView() {
        this.home_order_cancel.setVisibility(4);
        this.tab_content.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void setOrderCancel(boolean status) {
        this.order_cancel_gone.setClickable(status);
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void setCancelDoing() throws IOException {
        String msg = Language.getProperties_3("order_canceling_" + ConfigUtil.select_Language);
        this.order_cancel_doing.setText(msg);
    }

    public void releaseGSYVideo() {
        this.detailPlayer.release();
    }

    private boolean addTransitionListener() {
        Transition sharedElementEnterTransition = getWindow().getSharedElementEnterTransition();
        this.transition = sharedElementEnterTransition;
        if (sharedElementEnterTransition != null) {
            sharedElementEnterTransition.addListener(new OnTransitionListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity.4
                @Override // en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    super.onTransitionEnd(transition);
                    HomeSmallActivity.this.detailPlayer.startPlayLogic();
                    transition.removeListener(this);
                }
            });
            return true;
        }
        return false;
    }

    private void initTransition() {
        this.detailPlayer.startPlayLogic();
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void startDetailPlayer(List<GSYVideoModel> myvideoList, File appDir) {
        this.detailPlayer.setVisibility(0);
        this.detailPlayer.setUp(myvideoList, true, 0, appDir);
        initTransition();
        GSYVideoType.setShowType(-4);
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void hidePlayer() {
        this.detailPlayer.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void showFlipper() {
        this.detailPlayer.setVisibility(8);
        this.banner.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void dismissFlipper() {
        this.detailPlayer.setVisibility(0);
        this.banner.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void initBanner(List<?> images) {
        this.banner.setImages(images).setImageLoader(new GlideImageLoader()).setDelayTime(5000).setBannerAnimation(Transformer.DepthPage).start();
    }

    public void showDialogLoading(String text) {
        if (this.loadingDialog == null) {
            LoadingDialog loadingDialog = new LoadingDialog(this);
            this.loadingDialog = loadingDialog;
            loadingDialog.setCancelable(false);
        }
        this.loadingDialog.setText(text);
        if (!this.loadingDialog.isShowing()) {
            this.loadingDialog.show();
        }
    }

    public void dismissDialogLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null) {
            loadingDialog.dismiss();
            this.loadingDialog = null;
        }
    }

    private Animator getAppearingAnimation() {
        AnimatorSet mSet = new AnimatorSet();
        mSet.playTogether(ObjectAnimator.ofFloat((Object) null, "ScaleX", 2.0f, 1.0f), ObjectAnimator.ofFloat((Object) null, "ScaleY", 2.0f, 1.0f), ObjectAnimator.ofFloat((Object) null, "Alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat((Object) null, "translationX", -400.0f, 0.0f));
        return mSet;
    }

    private Animator getDisappearingAnimation() {
        AnimatorSet mSet = new AnimatorSet();
        mSet.playTogether(ObjectAnimator.ofFloat((Object) null, "ScaleX", 2.0f, 0.0f), ObjectAnimator.ofFloat((Object) null, "ScaleY", 2.0f, 0.0f), ObjectAnimator.ofFloat((Object) null, "Alpha", 1.0f, 0.0f), ObjectAnimator.ofFloat((Object) null, "translationX", 0.0f, 400.0f));
        return mSet;
    }

    private Animator getDisappearingChangeAnimation() {
        PropertyValuesHolder pvhLeft = PropertyValuesHolder.ofInt(TtmlNode.LEFT, 0, 0);
        PropertyValuesHolder pvhTop = PropertyValuesHolder.ofInt("top", 0, 0);
        PropertyValuesHolder pvhRight = PropertyValuesHolder.ofInt(TtmlNode.RIGHT, 0, 0);
        PropertyValuesHolder pvhBottom = PropertyValuesHolder.ofInt("bottom", 0, 0);
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", 2.0f, 0.0f, 2.0f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", 2.0f, 0.0f, 2.0f);
        PropertyValuesHolder rotate = PropertyValuesHolder.ofFloat("rotation", 0.0f, 0.0f, 0.0f);
        return ObjectAnimator.ofPropertyValuesHolder(null, pvhLeft, pvhTop, pvhRight, pvhBottom, scaleX, scaleY, rotate);
    }

    private Animator getAppearingChangeAnimation() {
        PropertyValuesHolder pvhLeft = PropertyValuesHolder.ofInt(TtmlNode.LEFT, 0, 0);
        PropertyValuesHolder pvhTop = PropertyValuesHolder.ofInt("top", 0, 0);
        PropertyValuesHolder pvhRight = PropertyValuesHolder.ofInt(TtmlNode.RIGHT, 0, 0);
        PropertyValuesHolder pvhBottom = PropertyValuesHolder.ofInt("bottom", 0, 0);
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", 2.0f, 3.0f, 2.0f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", 2.0f, 3.0f, 2.0f);
        return ObjectAnimator.ofPropertyValuesHolder(null, pvhLeft, pvhTop, pvhRight, pvhBottom, scaleX, scaleY);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 4) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent ev) {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null && this.standBy) {
            screensaver.resetTime();
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.core.app.ComponentActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent event) {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null && this.standBy) {
            screensaver.resetTime();
        }
        return super.dispatchKeyEvent(event);
    }

    @Override // en.openvem.standardv2.module.screensaver.Screensaver.OnTimeOutListener
    public void onTimeOut(Screensaver screensaver) {
        Log.e(this.TAG, "时间到了");
        Intent intent = new Intent(this, (Class<?>) StandbyActivity.class);
        startActivity(intent);
    }

    public int getRessid() {
        return this.ressid;
    }

    private void registReceiver() {
        if (this.mMyReceiver != null) {
            return;
        }
        this.mMyReceiver = new MyReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        filter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
        filter.addAction("android.net.wifi.RSSI_CHANGED");
        registerReceiver(this.mMyReceiver, filter);
    }

    private void unregisterReceiver() {
        MyReceiver myReceiver = this.mMyReceiver;
        if (myReceiver == null) {
            return;
        }
        unregisterReceiver(myReceiver);
        this.mMyReceiver = null;
    }

    /* loaded from: classes3.dex */
    private class MyReceiver extends BroadcastReceiver {
        private MyReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.d(HomeSmallActivity.this.TAG, "action: " + action);
            if (action == null) {
                return;
            }
            if (action.equals("android.net.conn.CONNECTIVITY_CHANGE")) {
                boolean isNetOK = NetWorkHelper.isNetworkAvailable(HomeSmallActivity.this);
                Log.d(HomeSmallActivity.this.TAG, "网络状态发生变化,是否可用：" + isNetOK);
                if (isNetOK) {
                    HomeSmallActivity.this.initWifiState();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.WIFI_STATE_CHANGED")) {
                int wifistate = intent.getIntExtra("wifi_state", 1);
                if (wifistate != 1 && wifistate == 3) {
                    HomeSmallActivity.this.updateWifiStrength();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.RSSI_CHANGED")) {
                HomeSmallActivity.this.initWifiState();
            }
        }
    }

    public int getStrength(Context context) {
        WifiManager wifiManager = (WifiManager) context.getSystemService(Constants.NETWORK_WIFI);
        WifiInfo info = wifiManager.getConnectionInfo();
        if (info.getBSSID() != null) {
            int strength = WifiManager.calculateSignalLevel(info.getRssi(), 5);
            return strength;
        }
        return 0;
    }

    public void initWifiState() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService("connectivity");
        NetworkInfo activeNetworkInfo = manager.getActiveNetworkInfo();
        if (activeNetworkInfo != null && activeNetworkInfo.isConnected()) {
            if (activeNetworkInfo.getType() == 1) {
                NetworkInfo wifi_info = manager.getNetworkInfo(1);
                Log.d(this.TAG, "wifi_info.isConnected(): " + wifi_info.isConnected());
                if (wifi_info.isConnected()) {
                    updateWifiStrength();
                    return;
                }
                return;
            }
            if (activeNetworkInfo.getType() == 0) {
                NetworkInfo mobile_info = manager.getNetworkInfo(0);
                mobile_info.isConnected();
            }
        }
    }

    public void updateWifiStrength() {
        int strength = getStrength(this);
        this.ressid = strength;
        if (strength >= 0 && strength <= 4) {
            Log.d(this.TAG, "wifi strength: " + strength);
        }
    }

    /* loaded from: classes3.dex */
    private class PhoneStatListener extends PhoneStateListener {
        private PhoneStatListener() {
        }

        @Override // android.telephony.PhoneStateListener
        public void onSignalStrengthsChanged(SignalStrength signalStrength) {
            super.onSignalStrengthsChanged(signalStrength);
            HomeSmallActivity.this.mGsmSignalStrength = signalStrength.getGsmSignalStrength();
            HomeSmallActivity homeSmallActivity = HomeSmallActivity.this;
            homeSmallActivity.getNetWorkInfo(homeSmallActivity);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getNetWorkInfo(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService("connectivity");
        NetworkInfo info = connectivityManager.getActiveNetworkInfo();
        if (info != null && info.isAvailable()) {
            switch (info.getType()) {
                case 0:
                    String netWorkStatus = isFastMobileNetwork() ? "4G网络" : "2G网络";
                    this.ressid = this.mGsmSignalStrength;
                    Log.e(this.TAG, "当前为" + netWorkStatus + "，信号强度=" + this.mGsmSignalStrength);
                    break;
                case 1:
                    WifiManager manager = (WifiManager) context.getSystemService(Constants.NETWORK_WIFI);
                    WifiInfo connectionInfo = manager.getConnectionInfo();
                    connectionInfo.getRssi();
                    break;
            }
        }
    }

    private boolean isFastMobileNetwork() {
        if (this.mTelephonyManager.getNetworkType() == 13) {
            return true;
        }
        return false;
    }
}
