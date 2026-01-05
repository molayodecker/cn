package en.openvem.standardv2.module.main.activity_home_big;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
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
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.qiniu.android.utils.Constants;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import com.shuyu.gsyvideoplayer.utils.GSYVideoType;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import com.tencent.wxpayface.WxPayFace;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.NetWork.NetWorkHelper;
import en.openvem.standardv2.module.adapter.HomeGridViewAdapter;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv2.module.banner.GlideImageLoader;
import en.openvem.standardv2.module.banner.Transformer;
import en.openvem.standardv2.module.dialog.GiftHelpDialog;
import en.openvem.standardv2.module.dialog.GiftLuckyDialog;
import en.openvem.standardv2.module.dialog.GiftPickUpDialog;
import en.openvem.standardv2.module.dialog.GiftWxPayDialog;
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.dialog.LoginNewDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener;
import en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.screensaver.Screensaver;
import en.openvem.standardv2.presenter.HomeBigPresenter;
import en.openvem.standardv2.service.MQTTMessage;
import en.openvem.standardv2.service.MQTTService;
import en.openvem.standardv2.ui.HomeBigView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv3.R;
import java.io.File;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public class HomeBigActivity extends AppCompatActivity implements HomeBigView, AdapterView.OnItemClickListener, View.OnClickListener, Screensaver.OnTimeOutListener {

    @BindView(R.id.home_banner)
    Banner banner;

    @BindView(R.id.detail_player)
    ListGSYVideoPlayer detailPlayer;
    private GiftHelpDialog giftHelpDialog;
    private GiftPickUpDialog giftPickUpDialog;

    @BindView(R.id.gift_help)
    LinearLayout gift_help;

    @BindView(R.id.gift_lucky)
    LinearLayout gift_lucky;

    @BindView(R.id.gift_pickup_goods)
    LinearLayout gift_pickup_goods;
    private HomeBigPresenter homeBigPresenter;

    @BindView(R.id.home_big_hum)
    TextView home_big_hum;

    @BindView(R.id.home_big_internet)
    ImageView home_big_internet;

    @BindView(R.id.home_big_tem)
    TextView home_big_tem;

    @BindView(R.id.home_gridview)
    GridView home_gridview;
    private Intent intentMqtt;

    @BindView(R.id.linear1)
    LinearLayout linear1;
    public int mGsmSignalStrength;
    public PhoneStateListener mListener;
    private MyReceiver mMyReceiver;
    private Screensaver mScreensaver;
    public TelephonyManager mTelephonyManager;
    private Transition transition;
    private LoginNewDialog loginNewDialog = null;
    private LoadingDialog loadingDialog = null;
    private String TAG = getClass().getSimpleName();
    private HomeGridViewAdapter homeGridViewAdapter = null;
    private GiftWxPayDialog giftPayDialog = null;
    private GiftLuckyDialog giftLuckyDialog = null;
    private final String NETWORK_STATE_CHANGE = "android.net.conn.CONNECTIVITY_CHANGE";
    int[] wifiStateImgs = {R.mipmap.internet_one, R.mipmap.internet_two, R.mipmap.internet_three, R.mipmap.internet_four, R.mipmap.internet};

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_big);
        MyApplication.getInstance().addActivity(this);
        ButterKnife.bind(this);
        HomeBigPresenter homeBigPresenter = new HomeBigPresenter(this, this);
        this.homeBigPresenter = homeBigPresenter;
        homeBigPresenter.setGoodsCallBack(true);
        EventBus.getDefault().register(this);
        PostUtil.updateVersion(getVersion(), 4);
        Intent intent = new Intent(this, (Class<?>) MQTTService.class);
        this.intentMqtt = intent;
        startService(intent);
        CommandSendUtil.openSerial();
        initView();
        registReceiver();
        this.mTelephonyManager = (TelephonyManager) getSystemService(SystemData.SYSTEM_PHONE);
        this.mListener = new PhoneStatListener();
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        this.homeBigPresenter.startDetailPlayer();
        this.homeBigPresenter.notice();
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.resetTime();
        }
        this.mTelephonyManager.listen(this.mListener, 256);
        Log.i(this.TAG, "onResume");
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void setTem(String tem, String hum) {
        this.home_big_hum.setText(hum);
        this.home_big_tem.setText(tem);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        Log.i(this.TAG, "onPause");
        releaseGSYVideo();
        this.mTelephonyManager.listen(this.mListener, 0);
        GiftLuckyDialog giftLuckyDialog = this.giftLuckyDialog;
        if (giftLuckyDialog != null) {
            if (giftLuckyDialog.isShowing()) {
                this.giftLuckyDialog.dismiss();
            }
            this.giftLuckyDialog = null;
        }
        stop_standby();
    }

    public void stop_standby() {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
    }

    public void restart_standby() {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.resetTime();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        stopService(this.intentMqtt);
        this.homeBigPresenter.setGoodsCallBack(false);
        unregisterReceiver();
        dissmissDialog();
        try {
            WxPayFace.getInstance().releaseWxpayface(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.i(this.TAG, "onDestroy");
    }

    public void dissmissDialog() {
        GiftWxPayDialog giftWxPayDialog = this.giftPayDialog;
        if (giftWxPayDialog != null) {
            giftWxPayDialog.dismiss();
            this.giftPayDialog = null;
        }
        GiftLuckyDialog giftLuckyDialog = this.giftLuckyDialog;
        if (giftLuckyDialog != null) {
            giftLuckyDialog.dismiss();
            this.giftLuckyDialog = null;
        }
        GiftHelpDialog giftHelpDialog = this.giftHelpDialog;
        if (giftHelpDialog != null) {
            giftHelpDialog.dismiss();
            this.giftHelpDialog = null;
        }
        GiftPickUpDialog giftPickUpDialog = this.giftPickUpDialog;
        if (giftPickUpDialog != null) {
            giftPickUpDialog.dismiss();
            this.giftPickUpDialog = null;
        }
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void showPayDialog(List<GoodsDataModel> data, int pos) {
        if (this.giftPayDialog == null) {
            GiftWxPayDialog giftWxPayDialog = new GiftWxPayDialog(this);
            this.giftPayDialog = giftWxPayDialog;
            giftWxPayDialog.setCancelable(false);
        }
        this.giftPayDialog.initData(data, pos);
        if (!this.giftPayDialog.isShowing()) {
            this.giftPayDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void showLuckyDialog(List<String> data, List<GoodsDataModel> goods_data) {
        GiftLuckyDialog giftLuckyDialog = this.giftLuckyDialog;
        if (giftLuckyDialog != null) {
            giftLuckyDialog.dismiss();
            this.giftLuckyDialog = null;
        }
        GiftLuckyDialog giftLuckyDialog2 = new GiftLuckyDialog(this, data, goods_data);
        this.giftLuckyDialog = giftLuckyDialog2;
        giftLuckyDialog2.setCancelable(false);
        this.giftLuckyDialog.show();
    }

    public void initView() {
        this.homeBigPresenter.getBanner();
        TextView home_big_machine_no = (TextView) findViewById(R.id.home_big_machine_no);
        home_big_machine_no.setText(getResources().getString(R.string.produce_machine_no, ConfigUtil.api_machine_no));
        TextView tv_seting_login = (TextView) findViewById(R.id.tv_seting_login);
        tv_seting_login.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                HomeBigActivity.this.showLoginNewDialog();
                return false;
            }
        });
        this.gift_lucky.setOnClickListener(this);
        this.gift_help.setOnClickListener(this);
        this.gift_pickup_goods.setOnClickListener(this);
        this.homeBigPresenter.getSQLMachineNo(ConfigUtil.api_machine_no);
        Screensaver screensaver = new Screensaver(ConfigUtil.age_delay_time);
        this.mScreensaver = screensaver;
        screensaver.setOnTimeOutListener(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(MQTTMessage mqttMessage) {
        String msg = DataUtil.getBase64Data(mqttMessage.getMessage());
        this.homeBigPresenter.mqttUpdate(mqttMessage.getMyTopic(), msg);
        Log.e(MQTTService.TAG, "mqtt:" + msg);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.gift_help /* 2131296648 */:
                showHelpDialog();
                break;
            case R.id.gift_lucky /* 2131296650 */:
                this.homeBigPresenter.showLuckyDialog();
                break;
            case R.id.gift_pickup_goods /* 2131296678 */:
                showPickUpDialog();
                break;
        }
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

    private void showPickUpDialog() {
        GiftPickUpDialog giftPickUpDialog = this.giftPickUpDialog;
        if (giftPickUpDialog != null) {
            giftPickUpDialog.dismiss();
            this.giftPickUpDialog = null;
        }
        GiftPickUpDialog giftPickUpDialog2 = new GiftPickUpDialog(this);
        this.giftPickUpDialog = giftPickUpDialog2;
        giftPickUpDialog2.setCancelable(false);
        this.giftPickUpDialog.show();
    }

    private void showHelpDialog() {
        GiftHelpDialog giftHelpDialog = this.giftHelpDialog;
        if (giftHelpDialog != null) {
            giftHelpDialog.dismiss();
            this.giftHelpDialog = null;
        }
        GiftHelpDialog giftHelpDialog2 = new GiftHelpDialog(this);
        this.giftHelpDialog = giftHelpDialog2;
        giftHelpDialog2.setCancelable(false);
        this.giftHelpDialog.show();
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void hideGv() {
        this.home_gridview.setVisibility(4);
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void notifyChanged() {
        HomeGridViewAdapter homeGridViewAdapter = this.homeGridViewAdapter;
        if (homeGridViewAdapter != null) {
            homeGridViewAdapter.notifyDataSetChanged();
            this.home_gridview.setVisibility(0);
        }
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void initListData(final List<CategroyDataModel> data) {
        this.linear1.removeAllViews();
        int widthPixels = this.linear1.getMeasuredWidth();
        int width = widthPixels / 7;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, -1);
        for (int i = 0; i < data.size(); i++) {
            View inflate = View.inflate(this, R.layout.home_big_listview_item, null);
            TextView linear1_textView = (TextView) inflate.findViewById(R.id.home_all);
            linear1_textView.setText(data.get(i).getCategory_name());
            inflate.setLayoutParams(params);
            this.linear1.addView(inflate);
            if (i == 0) {
                linear1_textView.setTextColor(getResources().getColor(R.color.background));
                linear1_textView.setBackground(getResources().getDrawable(R.mipmap.home_press));
            }
            linear1_textView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    for (int j = 0; j < data.size(); j++) {
                        TextView textView = (TextView) HomeBigActivity.this.linear1.getChildAt(j).findViewById(R.id.home_all);
                        if (v == textView) {
                            HomeBigActivity.this.homeBigPresenter.onClick_Category(j);
                            textView.setTextColor(HomeBigActivity.this.getResources().getColor(R.color.background));
                            textView.setBackground(HomeBigActivity.this.getResources().getDrawable(R.mipmap.home_press));
                        } else {
                            textView.setTextColor(-1);
                            textView.setBackground(null);
                        }
                    }
                }
            });
        }
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void initData(List<GoodsDataModel> data) {
        if (this.homeGridViewAdapter != null) {
            this.homeGridViewAdapter = null;
        }
        HomeGridViewAdapter homeGridViewAdapter = new HomeGridViewAdapter(this, data);
        this.homeGridViewAdapter = homeGridViewAdapter;
        this.home_gridview.setAdapter((ListAdapter) homeGridViewAdapter);
        this.home_gridview.setOnItemClickListener(this);
        this.home_gridview.setVisibility(0);
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        this.homeBigPresenter.showPayDialog(position);
    }

    public void dismissDialogLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null) {
            loadingDialog.dismiss();
            this.loadingDialog = null;
        }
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

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void initBanner(List<?> images) {
        this.banner.setImages(images).setImageLoader(new GlideImageLoader()).setDelayTime(5000).setBannerAnimation(Transformer.DepthPage).start();
    }

    public void releaseGSYVideo() {
        this.detailPlayer.release();
    }

    private boolean addTransitionListener() {
        Transition sharedElementEnterTransition = getWindow().getSharedElementEnterTransition();
        this.transition = sharedElementEnterTransition;
        if (sharedElementEnterTransition != null) {
            sharedElementEnterTransition.addListener(new OnTransitionListener() { // from class: en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity.3
                @Override // en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    super.onTransitionEnd(transition);
                    HomeBigActivity.this.detailPlayer.startPlayLogic();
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

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void startDetailPlayer(List<GSYVideoModel> myvideoList, File appDir) {
        this.detailPlayer.setVisibility(0);
        this.detailPlayer.setUp(myvideoList, true, 0, appDir);
        initTransition();
        GSYVideoType.setShowType(-4);
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void hidePlayer() {
        this.detailPlayer.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void showFlipper() {
        this.detailPlayer.setVisibility(8);
        this.banner.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.HomeBigView
    public void dismissFlipper() {
        this.detailPlayer.setVisibility(0);
        this.banner.setVisibility(8);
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
            Log.d(HomeBigActivity.this.TAG, "action: " + action);
            if (action.equals("android.net.conn.CONNECTIVITY_CHANGE")) {
                boolean isNetOK = NetWorkHelper.isNetworkAvailable(HomeBigActivity.this);
                Log.d(HomeBigActivity.this.TAG, "网络状态发生变化,是否可用：" + isNetOK);
                if (isNetOK) {
                    HomeBigActivity.this.initWifiState();
                    return;
                } else {
                    HomeBigActivity.this.home_big_internet.setImageResource(R.mipmap.wifi_disconnect);
                    return;
                }
            }
            if (action.equals("android.net.wifi.WIFI_STATE_CHANGED")) {
                int wifistate = intent.getIntExtra("wifi_state", 1);
                if (wifistate == 1) {
                    HomeBigActivity.this.home_big_internet.setImageResource(R.mipmap.wifi_disconnect);
                    return;
                } else {
                    if (wifistate == 3) {
                        HomeBigActivity.this.updateWifiStrength();
                        return;
                    }
                    return;
                }
            }
            if (action.equals("android.net.wifi.RSSI_CHANGED")) {
                HomeBigActivity.this.initWifiState();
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
        if (activeNetworkInfo == null || !activeNetworkInfo.isConnected()) {
            this.home_big_internet.setImageResource(R.mipmap.wifi_disconnect);
            return;
        }
        if (activeNetworkInfo.getType() == 1) {
            NetworkInfo wifi_info = manager.getNetworkInfo(1);
            Log.d(this.TAG, "wifi_info.isConnected(): " + wifi_info.isConnected());
            if (!wifi_info.isConnected()) {
                this.home_big_internet.setImageResource(R.mipmap.wifi_disconnect);
                return;
            } else {
                updateWifiStrength();
                return;
            }
        }
        if (activeNetworkInfo.getType() == 0) {
            NetworkInfo mobile_info = manager.getNetworkInfo(0);
            if (!mobile_info.isConnected()) {
                this.home_big_internet.setImageResource(R.mipmap.wifi_disconnect);
            }
        }
    }

    public void updateWifiStrength() {
        int strength = getStrength(this);
        if (strength >= 0 && strength <= 4) {
            this.home_big_internet.setImageResource(this.wifiStateImgs[strength]);
        }
        Log.d(this.TAG, "wifi strength: " + strength);
    }

    /* loaded from: classes3.dex */
    private class PhoneStatListener extends PhoneStateListener {
        private PhoneStatListener() {
        }

        @Override // android.telephony.PhoneStateListener
        public void onSignalStrengthsChanged(SignalStrength signalStrength) {
            super.onSignalStrengthsChanged(signalStrength);
            HomeBigActivity.this.mGsmSignalStrength = signalStrength.getGsmSignalStrength();
            HomeBigActivity homeBigActivity = HomeBigActivity.this;
            homeBigActivity.getNetWorkInfo(homeBigActivity);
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
                    int i = this.mGsmSignalStrength;
                    if (i < -93) {
                        this.home_big_internet.setImageResource(R.mipmap.internet_one);
                    } else if (i < -73) {
                        this.home_big_internet.setImageResource(R.mipmap.internet_three);
                    } else {
                        this.home_big_internet.setImageResource(R.mipmap.internet);
                    }
                    Log.e(this.TAG, "当前为" + netWorkStatus + "，信号强度=" + this.mGsmSignalStrength);
                    break;
                case 1:
                    WifiManager manager = (WifiManager) context.getSystemService(Constants.NETWORK_WIFI);
                    WifiInfo connectionInfo = manager.getConnectionInfo();
                    connectionInfo.getRssi();
                    break;
            }
        }
        this.home_big_internet.setImageResource(R.mipmap.wifi_disconnect);
    }

    private boolean isFastMobileNetwork() {
        if (this.mTelephonyManager.getNetworkType() == 13) {
            return true;
        }
        return false;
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
        if (screensaver != null) {
            screensaver.resetTime();
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.core.app.ComponentActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent event) {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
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
}
