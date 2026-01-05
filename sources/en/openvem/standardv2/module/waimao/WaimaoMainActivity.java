package en.openvem.standardv2.module.waimao;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.transition.Transition;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android_serialport_api.age.AgeSerialPortUtil;
import android_serialport_api.sg2038Model.SG2038SerialPortUtil;
import android_serialport_api.sg2038Model.sg2038Model;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import com.qiniu.android.utils.Constants;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import com.shuyu.gsyvideoplayer.utils.GSYVideoType;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import com.tencent.wxpayface.WxPayFace;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.module.NetWork.NetWorkHelper;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv2.module.banner.GlideImageLoader;
import en.openvem.standardv2.module.banner.Transformer;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.dialog.CustomerTeleDialog;
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.dialog.LoginNewDialog;
import en.openvem.standardv2.module.dialog.ZProgressHUD;
import en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.waimao.model.InfoModel;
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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public class WaimaoMainActivity extends AppCompatActivity implements HomeSmallView {
    AssetManager am;

    @BindView(R.id.home_banner)
    Banner banner;
    private Unbinder butterKnife;
    private CustomerTeleDialog customerTeleDialog;

    @BindView(R.id.detail_player)
    ListGSYVideoPlayer detailPlayer;
    public Handler handler;
    public HomeSmallPresenter homeSmallPresenter;
    public LoadingDialog loadingDialog;
    public int mGsmSignalStrength;
    public PhoneStateListener mListener;
    private MyReceiver mMyReceiver;
    public TelephonyManager mTelephonyManager;
    MediaPlayer player;
    private int ressid;
    private Transition transition;
    public WaimaoHome waimaoHome;
    public WaimaoPickUpGoods waimaoPickUpGoods;
    public WaimaoSettlement waimaoSettlement;

    @BindView(R.id.waimao_home_content)
    ConstraintLayout waimao_home_content;

    @BindView(R.id.waimao_main_contact)
    TextView waimao_main_contact;

    @BindView(R.id.waimao_main_id)
    TextView waimao_main_id;

    @BindView(R.id.waimao_main_name)
    TextView waimao_main_name;
    private String TAG = getClass().getSimpleName();
    private LoginNewDialog loginNewDialog = null;
    public boolean isStanby = false;
    private final String NETWORK_STATE_CHANGE = "android.net.conn.CONNECTIVITY_CHANGE";

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) throws IOException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waimao_main);
        registReceiver();
        this.handler = new Handler(Looper.getMainLooper());
        this.mTelephonyManager = (TelephonyManager) getSystemService(SystemData.SYSTEM_PHONE);
        PhoneStatListener phoneStatListener = new PhoneStatListener();
        this.mListener = phoneStatListener;
        this.mTelephonyManager.listen(phoneStatListener, 256);
        Log.e(this.TAG, "onCreate");
        this.butterKnife = ButterKnife.bind(this);
        initView();
        this.am = getAssets();
        EventBus.getDefault().register(this);
        PostUtil.updateVersion(getVersion(), 5);
        CommandSendUtil.openSerial();
        AgeSerialPortUtil.getInstance().openSerialPort();
        SG2038SerialPortUtil.getInstance().openSerialPort();
        this.waimaoHome.updateCallBack(true);
        this.homeSmallPresenter = new HomeSmallPresenter(this, this);
        this.waimaoHome.openShoppingCallBack(true);
        this.homeSmallPresenter.getScan2payConfig();
        this.homeSmallPresenter.getYedPayConfig();
        this.homeSmallPresenter.getBanner();
        this.waimao_main_id.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.waimao.WaimaoMainActivity.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                WaimaoMainActivity.this.showLoginNewDialog();
                return false;
            }
        });
        this.waimao_main_contact.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimao.WaimaoMainActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WaimaoMainActivity.this.showCustomerDialog();
            }
        });
        this.waimao_main_name.setText(ConfigUtil.machine_total_name);
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.waimao.WaimaoMainActivity.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ClientEntry.getInstance().main(WaimaoMainActivity.this);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        }).start();
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "==onCreate", "uri");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        Log.i(this.TAG, "onPause");
        releaseGSYVideo();
        this.waimaoHome.dismissShoppingDialog();
        this.waimaoHome.waimaoHomePresenter.clearAccountData();
        CustomerTeleDialog customerTeleDialog = this.customerTeleDialog;
        if (customerTeleDialog != null) {
            customerTeleDialog.dismiss();
            this.customerTeleDialog = null;
        }
        WaimaoHome waimaoHome = this.waimaoHome;
        if (waimaoHome != null) {
            if (waimaoHome.ageDialog != null) {
                this.waimaoHome.ageDialog.dismiss();
            }
            this.waimaoHome.dismissWaimaoRappelDialog();
            this.waimaoHome.stopTime();
        }
        this.isStanby = true;
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        this.homeSmallPresenter.startDetailPlayer();
        this.waimaoHome.notice();
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        this.waimaoHome.cart_status = userSettings.getBoolean("cart_status", false);
        String pkgName = getPackageName();
        Log.e(this.TAG, ",pkgName:" + pkgName);
        this.waimaoHome.updateView();
        this.waimaoHome.resetTime();
        this.waimaoHome.showCart();
        this.isStanby = false;
        Log.i(this.TAG, "onResume");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.e(this.TAG, "onDestroy");
        Unbinder unbinder = this.butterKnife;
        if (unbinder != null) {
            unbinder.unbind();
        }
        EventBus.getDefault().unregister(this);
        this.waimaoHome.updateCallBack(false);
        this.waimaoHome.openShoppingCallBack(false);
        this.waimaoHome.clearData();
        try {
            WxPayFace.getInstance().releaseWxpayface(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
        ClientEntry.getInstance().disConnect();
        unregisterReceiver();
        this.mTelephonyManager.listen(this.mListener, 0);
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "==onDestroy", "uri");
    }

    public void showInput(final EditText et) {
        et.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService("input_method");
        imm.showSoftInput(et, 1);
    }

    public void hideSoftKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService("input_method");
            inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 2);
        }
    }

    public void setEdit(EditText edit) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (Build.VERSION.SDK_INT <= 10) {
            edit.setInputType(0);
            return;
        }
        getWindow().setSoftInputMode(3);
        try {
            Method setSoftInputShownOnFocus = EditText.class.getMethod("setShowSoftInputOnFocus", Boolean.TYPE);
            setSoftInputShownOnFocus.setAccessible(true);
            setSoftInputShownOnFocus.invoke(edit, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playMusic(String music) throws IllegalStateException, IOException, IllegalArgumentException {
        try {
            stopMusic();
            this.player = new MediaPlayer();
            AssetFileDescriptor afd = this.am.openFd(music);
            this.player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            this.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: en.openvem.standardv2.module.waimao.WaimaoMainActivity.4
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mediaPlayer) throws IllegalStateException {
                    WaimaoMainActivity.this.stopMusic();
                    Log.d(WaimaoMainActivity.this.TAG, "-playMusic onCompletion");
                }
            });
            this.player.prepare();
            this.player.start();
            Log.d(this.TAG, "-playMusic");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopMusic() throws IllegalStateException {
        MediaPlayer mediaPlayer = this.player;
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            this.player.release();
            this.player = null;
        }
    }

    public void setMachineName(InfoModel infoModel) {
        this.waimao_main_name.setText(infoModel.getMachine_name());
        this.waimaoHome.setWaimaoHomeLogo(infoModel.getLogo());
        this.waimaoSettlement.updateInfo();
    }

    private void initView() throws IOException {
        this.waimaoHome = new WaimaoHome(this);
        this.waimaoSettlement = new WaimaoSettlement(this);
        this.waimaoPickUpGoods = new WaimaoPickUpGoods(this);
        addContentView(this.waimaoHome);
        String ste_id = Language.getProperties_new("id_" + ConfigUtil.select_Language);
        String machine_no = ste_id + ConfigUtil.api_machine_no;
        this.waimao_main_id.setText(machine_no);
        String contact = Language.getProperties_new("contact_" + ConfigUtil.select_Language);
        this.waimao_main_contact.setText(contact);
    }

    public void updateLanguageView(int pos) {
        switch (pos) {
            case 0:
                ConfigUtil.select_Language = "en";
                break;
            case 1:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_FONT;
                break;
            case 2:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_ES;
                break;
            case 3:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_JP;
                break;
            case 4:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_FR;
                break;
            case 5:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_DE;
                break;
            case 6:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_CAM;
                break;
            case 7:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_BP;
                break;
            case 8:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_EL;
                break;
            case 9:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_PL;
                break;
            case 10:
                ConfigUtil.select_Language = ConfigUtil.LANGUAGE_HY;
                break;
        }
        String ste_id = Language.getProperties_new("id_" + ConfigUtil.select_Language);
        String machine_no = ste_id + ConfigUtil.api_machine_no;
        this.waimao_main_id.setText(machine_no);
        String contact = Language.getProperties_new("contact_" + ConfigUtil.select_Language);
        this.waimao_main_contact.setText(contact);
        WaimaoHome waimaoHome = this.waimaoHome;
        if (waimaoHome != null) {
            waimaoHome.updateLanguageView();
        }
        WaimaoSettlement waimaoSettlement = this.waimaoSettlement;
        if (waimaoSettlement != null) {
            waimaoSettlement.updateLanguageView();
        }
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void addContentView(View view) {
        if (view == null) {
            return;
        }
        this.waimao_home_content.removeAllViews();
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        this.waimao_home_content.addView(view);
    }

    public void showDialogLoading(String text) {
        try {
            if (this.loadingDialog == null) {
                LoadingDialog loadingDialog = new LoadingDialog(this);
                this.loadingDialog = loadingDialog;
                loadingDialog.setCancelable(false);
            }
            this.loadingDialog.setText(text);
            if (!this.loadingDialog.isShowing()) {
                this.loadingDialog.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void dismissDialogLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null) {
            loadingDialog.dismiss();
            this.loadingDialog = null;
        }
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

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void initBanner(List<?> images) {
        this.banner.setImages(images).setImageLoader(new GlideImageLoader()).setDelayTime(5000).setBannerAnimation(Transformer.DepthPage).start();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(MQTTMessage mqttMessage) {
        String msg = DataUtil.getBase64Data(mqttMessage.getMessage());
        this.waimaoHome.mqttPush(mqttMessage.getMyTopic(), msg);
        Log.e(MQTTService.TAG, "mqtt:" + msg);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(sg2038Model data) {
        if (data == null) {
            return;
        }
        if (this.waimaoPickUpGoods.tv_pickgoods_show != null) {
            this.waimaoPickUpGoods.tv_pickgoods_show.setText(data.getSg2038Data());
        }
        this.waimaoPickUpGoods.pick();
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void navigation_home_onClick() {
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void navigation_dashboard_onClick() {
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void navigation_notifications_onClick() {
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void hideOrderCancelView() {
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void hideButtomView() {
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void setOrderCancel(boolean status) {
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void setCancelDoing() {
    }

    public void releaseGSYVideo() {
        this.detailPlayer.release();
    }

    private boolean addTransitionListener() {
        Transition sharedElementEnterTransition = getWindow().getSharedElementEnterTransition();
        this.transition = sharedElementEnterTransition;
        if (sharedElementEnterTransition != null) {
            sharedElementEnterTransition.addListener(new OnTransitionListener() { // from class: en.openvem.standardv2.module.waimao.WaimaoMainActivity.5
                @Override // en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    super.onTransitionEnd(transition);
                    WaimaoMainActivity.this.detailPlayer.startPlayLogic();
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

    public void showCustomerDialog() {
        CustomerTeleDialog customerTeleDialog = this.customerTeleDialog;
        if (customerTeleDialog != null) {
            customerTeleDialog.dismiss();
            this.customerTeleDialog = null;
        }
        CustomerTeleDialog customerTeleDialog2 = new CustomerTeleDialog(this);
        this.customerTeleDialog = customerTeleDialog2;
        if (!customerTeleDialog2.isShowing()) {
            this.customerTeleDialog.show();
        }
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
        this.waimaoHome.resetTime();
        return super.dispatchTouchEvent(ev);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.core.app.ComponentActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent event) {
        this.waimaoHome.resetTime();
        return super.dispatchKeyEvent(event);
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
            Log.d(WaimaoMainActivity.this.TAG, "action: " + action);
            if (action == null) {
                return;
            }
            if (action.equals("android.net.conn.CONNECTIVITY_CHANGE")) {
                boolean isNetOK = NetWorkHelper.isNetworkAvailable(WaimaoMainActivity.this);
                Log.d(WaimaoMainActivity.this.TAG, "网络状态发生变化,是否可用：" + isNetOK);
                if (isNetOK) {
                    WaimaoMainActivity.this.initWifiState();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.WIFI_STATE_CHANGED")) {
                int wifistate = intent.getIntExtra("wifi_state", 1);
                if (wifistate != 1 && wifistate == 3) {
                    WaimaoMainActivity.this.updateWifiStrength();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.RSSI_CHANGED")) {
                WaimaoMainActivity.this.initWifiState();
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
            WaimaoMainActivity.this.mGsmSignalStrength = signalStrength.getGsmSignalStrength();
            WaimaoMainActivity waimaoMainActivity = WaimaoMainActivity.this;
            waimaoMainActivity.getNetWorkInfo(waimaoMainActivity);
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
