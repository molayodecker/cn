package en.openvem.standardv2.module.waimaov3;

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
import android_serialport_api.YanLongMDBUtil;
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
import en.openvem.standardv2.module.dialog.ChangeRefundDialog;
import en.openvem.standardv2.module.dialog.CustomerTeleDialog;
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.dialog.LoginNewDialog;
import en.openvem.standardv2.module.dialog.NummericeKeypadDialog;
import en.openvem.standardv2.module.dialog.ZProgressHUD;
import en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener;
import en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.WaimaoSettlement;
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
import passport.tw.com.util.PassUtil;

/* loaded from: classes.dex */
public class WaimaoV3Activity extends AppCompatActivity implements HomeSmallView {
    public static WaimaoV3Activity instance;
    AssetManager am;

    @BindView(R.id.home_banner)
    Banner banner;
    private Unbinder butterKnife;

    @BindView(R.id.card_bind_input)
    EditText card_bind_input;
    ChangeRefundDialog changeRefundDialog;
    private View currentContentView;
    private CustomerTeleDialog customerTeleDialog;

    @BindView(R.id.detail_player)
    ListGSYVideoPlayer detailPlayer;
    public Handler handler;
    public HomeSmallPresenter homeSmallPresenter;

    @BindView(R.id.include_home_small_video)
    RelativeLayout include_home_small_video;
    private Boolean isInitScanner;
    public LoadingDialog loadingDialog;
    public int mGsmSignalStrength;
    public PhoneStateListener mListener;
    private MyReceiver mMyReceiver;
    public TelephonyManager mTelephonyManager;

    @BindView(R.id.main_background)
    SimpleDraweeView main_background;
    private NummericeKeypadDialog nummericeKeypadDialog;
    MediaPlayer player;
    private int ressid;
    private Transition transition;
    public WaimaoV3Home waimaoHome;
    public WaimaoV3KeyCode waimaoPickUpGoods;
    public WaimaoSettlement waimaoSettlement;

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
        this.waimao_main_id.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Activity.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                WaimaoV3Activity.this.showLoginNewDialog();
                return false;
            }
        });
        new Thread(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Activity.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ClientEntry.getInstance().main(WaimaoV3Activity.this);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        }).start();
        PassUtil.getInstance().start(this.waimao_main_id);
        PassUtil.getInstance().init();
        this.waimao_main_name.setText(ConfigUtil.machine_total_name);
        initScanner();
        this.nummericeKeypadDialog = new NummericeKeypadDialog(this);
        SharedPreferences userSettings = getApplication().getSharedPreferences("setting", 0);
        this.isInitScanner = Boolean.valueOf(userSettings.getBoolean("numeric_keypad_status", true));
        if (this.changeRefundDialog == null) {
            this.changeRefundDialog = new ChangeRefundDialog(this);
        }
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "==onCreate", "uri");
    }

    public void show_changeRefundDialog() throws IOException {
        this.changeRefundDialog.setCancelable(false);
        if (!this.changeRefundDialog.isShowing()) {
            this.changeRefundDialog.show();
            double d = YanLongMDBUtil.getInstance().minPos;
            double d2 = YanLongMDBUtil.getInstance().pay_cion_Cashjl;
            Double.isNaN(d2);
            double changeRefund_Num = d * d2;
            this.changeRefundDialog.show_changeRefund_Num(DataUtil.DoubleAccurateRounding(changeRefund_Num) + "");
            ChangeRefundDialog changeRefundDialog = this.changeRefundDialog;
            changeRefundDialog.setType(changeRefundDialog.type_Refund);
            this.changeRefundDialog.onStart_EventBus();
        }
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
        WaimaoV3Home waimaoV3Home = this.waimaoHome;
        if (waimaoV3Home != null) {
            if (waimaoV3Home.ageDialog != null) {
                this.waimaoHome.ageDialog.dismiss();
            }
            if (this.waimaoHome.ageReminderDialog != null) {
                this.waimaoHome.ageReminderDialog.dismiss();
            }
            this.waimaoHome.dismissWaimaoRappelDialog();
            this.waimaoHome.stopTime();
            this.waimaoHome.stopScroll();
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
            ConfigUtil.currency = currency;
            ConfigUtil.machine_logo = logo;
            this.waimao_home_logo.setImageURI(Uri.parse(logo));
        } catch (Exception e) {
            e.printStackTrace();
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
            this.card_bind_input.setOnKeyListener(new View.OnKeyListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Activity.3
                @Override // android.view.View.OnKeyListener
                public boolean onKey(View view, int keyCode, KeyEvent event) {
                    String content = WaimaoV3Activity.this.card_bind_input.getText().toString();
                    Log.d("Keyboard", "Action: " + event.getAction() + ", KeyCode: " + KeyEvent.keyCodeToString(keyCode));
                    String str = WaimaoV3Activity.this.TAG;
                    StringBuilder sb = new StringBuilder();
                    sb.append("context_msg:");
                    sb.append(content);
                    Log.e(str, sb.toString());
                    if (WaimaoV3Activity.this.isInitScanner.booleanValue()) {
                        if (Build.VERSION.SDK_INT < 30) {
                            WaimaoV3Activity.this.KeyPad(event);
                        }
                        return true;
                    }
                    if (keyCode == 66 && !TextUtils.isEmpty(content)) {
                        try {
                            WaimaoV3Activity.this.hideSoftKeyboard();
                            String context_msg = content.replaceAll(" ", "");
                            if (WaimaoV3Activity.this.waimaoPickUpGoods.tv_pickgoods_show != null) {
                                WaimaoV3Activity.this.waimaoPickUpGoods.tv_pickgoods_show.setText(context_msg);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        WaimaoV3Activity.this.card_bind_input.setText("");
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
            this.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Activity.4
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mediaPlayer) throws IllegalStateException {
                    WaimaoV3Activity.this.stopMusic();
                    Log.d(WaimaoV3Activity.this.TAG, "-playMusic onCompletion");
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
            this.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Activity.5
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mediaPlayer) throws IllegalStateException, IOException, IllegalArgumentException {
                    WaimaoV3Activity.this.playMusic(music2);
                    Log.d(WaimaoV3Activity.this.TAG, "-playMusic1 onCompletion");
                }
            });
            this.player.prepare();
            this.player.start();
            Log.d(this.TAG, "-playMusic1");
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
        this.waimaoHome = new WaimaoV3Home(this);
        this.waimaoSettlement = new WaimaoSettlement(this);
        this.waimaoPickUpGoods = new WaimaoV3KeyCode(this);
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
        WaimaoV3Home waimaoV3Home = this.waimaoHome;
        if (waimaoV3Home != null) {
            waimaoV3Home.updateLanguageView();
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
        this.currentContentView = view;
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
            sharedElementEnterTransition.addListener(new OnTransitionListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Activity.6
                @Override // en.openvem.standardv2.module.main.activity_home_small.OnTransitionListener, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    super.onTransitionEnd(transition);
                    WaimaoV3Activity.this.detailPlayer.startPlayLogic();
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
        Log.i("WaimaoV3Activity", "键盘点击了 ： " + event.getKeyCode());
        if (keyCode == 4) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            KeyPad(event);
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
            Log.d(WaimaoV3Activity.this.TAG, "action: " + action);
            if (action == null) {
                return;
            }
            if (action.equals("android.net.conn.CONNECTIVITY_CHANGE")) {
                boolean isNetOK = NetWorkHelper.isNetworkAvailable(WaimaoV3Activity.this);
                Log.d(WaimaoV3Activity.this.TAG, "网络状态发生变化,是否可用：" + isNetOK);
                if (isNetOK) {
                    WaimaoV3Activity.this.initWifiState();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.WIFI_STATE_CHANGED")) {
                int wifistate = intent.getIntExtra("wifi_state", 1);
                if (wifistate != 1 && wifistate == 3) {
                    WaimaoV3Activity.this.updateWifiStrength();
                    return;
                }
                return;
            }
            if (action.equals("android.net.wifi.RSSI_CHANGED")) {
                WaimaoV3Activity.this.initWifiState();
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
            WaimaoV3Activity.this.mGsmSignalStrength = signalStrength.getGsmSignalStrength();
            WaimaoV3Activity waimaoV3Activity = WaimaoV3Activity.this;
            waimaoV3Activity.getNetWorkInfo(waimaoV3Activity);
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

    public void requestCardBindFocus() {
        EditText editText = this.card_bind_input;
        if (editText != null) {
            editText.setFocusable(true);
            this.card_bind_input.setFocusableInTouchMode(true);
            this.card_bind_input.requestFocus();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean KeyPad(KeyEvent event) {
        if (!this.isInitScanner.booleanValue()) {
            return false;
        }
        if (this.currentContentView == this.waimaoSettlement) {
            this.card_bind_input.clearFocus();
            return true;
        }
        if (event.getKeyCode() == 111 && event.getAction() == 0) {
            View view = this.currentContentView;
            WaimaoSettlement waimaoSettlement = this.waimaoSettlement;
            if (view == waimaoSettlement && waimaoSettlement.waimao_settlement_exit != null) {
                this.waimaoSettlement.waimao_settlement_exit.performClick();
                return true;
            }
        }
        if ((StandbyActivity.isAlive && event.getKeyCode() == 111) || this.currentContentView != this.waimaoHome || event.getKeyCode() < 7 || event.getKeyCode() > 16) {
            return true;
        }
        InputMethodManager imm = (InputMethodManager) getSystemService("input_method");
        if (imm != null) {
            imm.hideSoftInputFromWindow(this.card_bind_input.getWindowToken(), 0);
        }
        this.nummericeKeypadDialog.show();
        char inputChar = (char) ((event.getKeyCode() - 7) + 48);
        this.nummericeKeypadDialog.appendNumber(inputChar);
        this.nummericeKeypadDialog.inputTextView.setFocusable(true);
        this.nummericeKeypadDialog.inputTextView.setFocusableInTouchMode(true);
        this.nummericeKeypadDialog.inputTextView.requestFocus();
        this.nummericeKeypadDialog.getWindow().setSoftInputMode(3);
        return true;
    }
}
