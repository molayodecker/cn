package en.openvem.standardv2.module.waimaov3_smoke;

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
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.transition.Transition;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android_serialport_api.age.AgeSerialPortUtil;
import android_serialport_api.sg2038Model.SG2038SerialPortUtil;
import android_serialport_api.sg2038Model.sg2038Model;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import com.facebook.drawee.view.SimpleDraweeView;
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
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.dialog.LoginNewDialog;
import en.openvem.standardv2.module.dialog.ZProgressHUD;
import en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.model.InfoModel;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeCustomerTeleDialog;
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
import passport.tw.com.util.PassUtil;

/* loaded from: classes.dex */
public class SmokeWaimaoV3Activity extends AppCompatActivity implements HomeSmallView {
    public static SmokeWaimaoV3Activity instance;
    AssetManager am;

    @BindView(R.id.home_banner)
    Banner banner;
    private Unbinder butterKnife;

    @BindView(R.id.card_bind_input)
    EditText card_bind_input;
    private SmokeCustomerTeleDialog customerTeleDialog;

    @BindView(R.id.detail_player)
    ListGSYVideoPlayer detailPlayer;
    public Handler handler;
    public HomeSmallPresenter homeSmallPresenter;

    @BindView(R.id.include_home_small_video)
    RelativeLayout include_home_small_video;
    public LoadingDialog loadingDialog;
    public int mGsmSignalStrength;
    public PhoneStateListener mListener;
    private MyReceiver mMyReceiver;
    public TelephonyManager mTelephonyManager;

    @BindView(R.id.main_background)
    SimpleDraweeView main_background;
    MediaPlayer player;
    private int ressid;
    private Transition transition;
    public SmokeWaimaoV3Home waimaoHome;
    public SmokeWaimaoV3KeyCode waimaoPickUpGoods;
    public SmokeWaimaoSettlement waimaoSettlement;

    @BindView(R.id.waimao_home_content)
    ConstraintLayout waimao_home_content;

    @BindView(R.id.waimao_home_logo)
    SimpleDraweeView waimao_home_logo;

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
        setContentView(R.layout.activity_waimao_v3);
        registReceiver();
        instance = this;
        this.handler = new Handler(Looper.getMainLooper());
        this.mTelephonyManager = (TelephonyManager) getSystemService(SystemData.SYSTEM_PHONE);
        PhoneStatListener phoneStatListener = new PhoneStatListener();
        this.mListener = phoneStatListener;
        this.mTelephonyManager.listen(phoneStatListener, 256);
        Log.e(this.TAG, "onCreate");
        this.butterKnife = ButterKnife.bind(this);
        this.homeSmallPresenter = new HomeSmallPresenter(this, this);
        initView();
        this.am = getAssets();
        EventBus.getDefault().register(this);
        PostUtil.updateVersion(getVersion(), 5);
        CommandSendUtil.openSerial();
        AgeSerialPortUtil.getInstance().openSerialPort();
        SG2038SerialPortUtil.getInstance().openSerialPort();
        this.waimaoHome.updateCallBack(true);
        this.waimaoHome.openShoppingCallBack(true);
        this.homeSmallPresenter.getScan2payConfig();
        this.homeSmallPresenter.getYedPayConfig();
        this.homeSmallPresenter.getBanner();
        this.waimao_main_id.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                SmokeWaimaoV3Activity.this.showLoginNewDialog();
                return false;
            }
        });
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ClientEntry.getInstance().main(SmokeWaimaoV3Activity.this);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        }).start();
        PassUtil.getInstance().start(this.waimao_main_id);
        PassUtil.getInstance().init();
        this.waimao_main_name.setText(ConfigUtil.machine_total_name);
        initScanner();
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "==onCreate", "uri");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        Log.i(this.TAG, "onPause");
        releaseGSYVideo();
        this.waimaoHome.dismissShoppingDialog();
        this.waimaoHome.waimaoHomePresenter.clearAccountData();
        SmokeCustomerTeleDialog smokeCustomerTeleDialog = this.customerTeleDialog;
        if (smokeCustomerTeleDialog != null) {
            smokeCustomerTeleDialog.dismiss();
            this.customerTeleDialog = null;
        }
        SmokeWaimaoV3Home smokeWaimaoV3Home = this.waimaoHome;
        if (smokeWaimaoV3Home != null) {
            if (smokeWaimaoV3Home.ageDialog != null) {
                this.waimaoHome.ageDialog.dismiss();
            }
            if (this.waimaoHome.ageReminderDialog != null) {
                this.waimaoHome.ageReminderDialog.dismiss();
            }
            this.waimaoHome.dismissWaimaoRappelDialog();
            this.waimaoHome.stopTime();
            this.waimaoHome.stopScroll();
        }
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null && loadingDialog.isShowing()) {
            this.loadingDialog.cancelPlay(true);
        }
        this.isStanby = true;
    }

    public void setMain_background(Uri uri) {
        SimpleDraweeView simpleDraweeView = this.main_background;
        if (simpleDraweeView != null) {
            simpleDraweeView.setImageURI(uri);
        }
    }

    public void setLog(Uri uri) {
        this.waimao_home_logo.setImageURI(uri);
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
        this.waimaoHome.startScroll();
        this.isStanby = false;
        try {
            DataSql d = new DataSql(this);
            String logo = d.getConfigValue(ConfigUtil.SQL_LOGO, "");
            String currency = d.getConfigValue("currency", "");
            d.Close();
            ConfigUtil.machine_logo = logo;
            ConfigUtil.currency = currency;
            this.waimao_home_logo.setImageURI(Uri.parse(logo));
        } catch (Exception e) {
            e.printStackTrace();
        }
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null && loadingDialog.isShowing()) {
            this.loadingDialog.cancelPlay(false);
        }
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
        PassUtil.getInstance().onExit();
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

    private void initScanner() {
        try {
            EditText editText = this.card_bind_input;
            if (editText == null) {
                return;
            }
            editText.setFocusable(true);
            this.card_bind_input.requestFocus();
            setEdit(this.card_bind_input);
            this.card_bind_input.setOnKeyListener(new View.OnKeyListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity.3
                @Override // android.view.View.OnKeyListener
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    String content = SmokeWaimaoV3Activity.this.card_bind_input.getText().toString();
                    Log.e(SmokeWaimaoV3Activity.this.TAG, "context_msg:" + content);
                    if (keyCode == 66 && !TextUtils.isEmpty(content)) {
                        try {
                            SmokeWaimaoV3Activity.this.hideSoftKeyboard();
                            String context_msg = content.replaceAll(" ", "");
                            if (SmokeWaimaoV3Activity.this.waimaoPickUpGoods.tv_pickgoods_show != null) {
                                SmokeWaimaoV3Activity.this.waimaoPickUpGoods.tv_pickgoods_show.setText(context_msg);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        SmokeWaimaoV3Activity.this.card_bind_input.setText("");
                        return true;
                    }
                    return false;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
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
            this.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity.4
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mediaPlayer) throws IllegalStateException {
                    SmokeWaimaoV3Activity.this.stopMusic();
                    Log.d(SmokeWaimaoV3Activity.this.TAG, "-playMusic onCompletion");
                }
            });
            this.player.prepare();
            this.player.start();
            Log.d(this.TAG, "-playMusic");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playMusic(String music, final String music2) throws IllegalStateException, IOException, IllegalArgumentException {
        try {
            stopMusic();
            this.player = new MediaPlayer();
            AssetFileDescriptor afd = this.am.openFd(music);
            this.player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            this.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity.5
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mediaPlayer) throws IllegalStateException, IOException, IllegalArgumentException {
                    SmokeWaimaoV3Activity.this.playMusic(music2);
                    Log.d(SmokeWaimaoV3Activity.this.TAG, "-playMusic onCompletion");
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
        this.waimaoHome = new SmokeWaimaoV3Home(this);
        this.waimaoSettlement = new SmokeWaimaoSettlement(this);
        this.waimaoPickUpGoods = new SmokeWaimaoV3KeyCode(this);
        addContentView(this.waimaoHome);
        String ste_id = Language.getProperties_new("id_" + ConfigUtil.select_Language);
        String machine_no = ste_id + ConfigUtil.api_machine_no;
        try {
            this.waimao_main_id.setText(machine_no);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateLanguageView(String language) throws IOException {
        ConfigUtil.select_Language = language;
        String ste_id = Language.getProperties_new("id_" + ConfigUtil.select_Language);
        String machine_no = ste_id + ConfigUtil.api_machine_no;
        if (!TextUtils.isEmpty(machine_no)) {
            this.waimao_main_id.setText(machine_no);
        }
        SmokeWaimaoV3Home smokeWaimaoV3Home = this.waimaoHome;
        if (smokeWaimaoV3Home != null) {
            smokeWaimaoV3Home.updateLanguageView();
        }
        SmokeWaimaoSettlement smokeWaimaoSettlement = this.waimaoSettlement;
        if (smokeWaimaoSettlement != null) {
            smokeWaimaoSettlement.updateLanguageView();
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
        Banner banner = this.banner;
        if (banner == null) {
            return;
        }
        banner.setImages(images).setImageLoader(new GlideImageLoader()).setDelayTime(5000).setBannerAnimation(Transformer.DepthPage).start();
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
            sharedElementEnterTransition.addListener(new OnTransitionListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity.6
                @Override // en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    super.onTransitionEnd(transition);
                    SmokeWaimaoV3Activity.this.detailPlayer.startPlayLogic();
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
        ListGSYVideoPlayer listGSYVideoPlayer = this.detailPlayer;
        if (listGSYVideoPlayer != null) {
            listGSYVideoPlayer.setVisibility(8);
        }
        Banner banner = this.banner;
        if (banner != null) {
            banner.setVisibility(0);
        }
    }

    @Override // en.openvem.standardv2.ui.HomeSmallView
    public void dismissFlipper() {
        ListGSYVideoPlayer listGSYVideoPlayer = this.detailPlayer;
        if (listGSYVideoPlayer != null) {
            listGSYVideoPlayer.setVisibility(0);
        }
        Banner banner = this.banner;
        if (banner != null) {
            banner.setVisibility(8);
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

    public void showCustomerDialog() {
        SmokeCustomerTeleDialog smokeCustomerTeleDialog = this.customerTeleDialog;
        if (smokeCustomerTeleDialog != null) {
            smokeCustomerTeleDialog.dismiss();
            this.customerTeleDialog = null;
        }
        SmokeCustomerTeleDialog smokeCustomerTeleDialog2 = new SmokeCustomerTeleDialog(this);
        this.customerTeleDialog = smokeCustomerTeleDialog2;
        if (!smokeCustomerTeleDialog2.isShowing()) {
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
        this.waimaoHome.startTimer();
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
            Log.d(SmokeWaimaoV3Activity.this.TAG, "action: " + action);
            if (action == null) {
                return;
            }
            if (action.equals("android.net.conn.CONNECTIVITY_CHANGE")) {
                boolean isNetOK = NetWorkHelper.isNetworkAvailable(SmokeWaimaoV3Activity.this);
                Log.d(SmokeWaimaoV3Activity.this.TAG, "网络状态发生变化,是否可用：" + isNetOK);
                if (isNetOK) {
                    SmokeWaimaoV3Activity.this.initWifiState();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.WIFI_STATE_CHANGED")) {
                int wifistate = intent.getIntExtra("wifi_state", 1);
                if (wifistate != 1 && wifistate == 3) {
                    SmokeWaimaoV3Activity.this.updateWifiStrength();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.RSSI_CHANGED")) {
                SmokeWaimaoV3Activity.this.initWifiState();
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
            SmokeWaimaoV3Activity.this.mGsmSignalStrength = signalStrength.getGsmSignalStrength();
            SmokeWaimaoV3Activity smokeWaimaoV3Activity = SmokeWaimaoV3Activity.this;
            smokeWaimaoV3Activity.getNetWorkInfo(smokeWaimaoV3Activity);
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
