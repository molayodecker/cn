package en.openvem.standardv2.module.main.activity_home_gift;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.transition.Transition;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import com.shuyu.gsyvideoplayer.GSYVideoManager;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import com.shuyu.gsyvideoplayer.utils.GSYVideoType;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import com.tencent.wxpayface.WxPayFace;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.adapter.GiftGridItemAdapter;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv2.module.banner.GlideImageLoader;
import en.openvem.standardv2.module.banner.Transformer;
import en.openvem.standardv2.module.dialog.GiftHelpDialog;
import en.openvem.standardv2.module.dialog.GiftLuckyDialog;
import en.openvem.standardv2.module.dialog.GiftPickUpDialog;
import en.openvem.standardv2.module.dialog.GiftWxPayDialog;
import en.openvem.standardv2.module.dialog.LoginNewDialog;
import en.openvem.standardv2.module.dialog.ZProgressHUD;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.GiftPresentCmpl;
import en.openvem.standardv2.service.MQTTMessage;
import en.openvem.standardv2.service.MQTTService;
import en.openvem.standardv2.ui.GiftView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv3.R;
import java.util.List;
import org.eclipse.paho.client.mqttv3.internal.ClientDefaults;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public class GiftActivity extends AppCompatActivity implements GiftView, View.OnClickListener {
    private Banner banner;
    private ListGSYVideoPlayer detail_player;
    private GiftHelpDialog giftHelpDialog;
    private GiftLuckyDialog giftLuckyDialog;
    private GiftWxPayDialog giftPayDialog;
    private GiftPickUpDialog giftPickUpDialog;
    GridView gift_gridView;
    private Intent intentMqtt;
    private LoginNewDialog loginDialog;
    private Transition transition;
    private GiftGridItemAdapter giftGridItemAdapter = null;
    private GiftPresentCmpl giftPresentCmpl = null;
    private String TAG = getClass().getSimpleName();

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gift_activity);
        initView();
        PostUtil.updateVersion(getVersion(), 3);
        CommandSendUtil.openSerial();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        ZProgressHUD.getInstance(this).dismiss();
        EventBus.getDefault().unregister(this);
        stopService(this.intentMqtt);
        try {
            WxPayFace.getInstance().releaseWxpayface(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onDestroy();
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void restartApplication() {
        MyApplication.getInstance().exit();
        Intent mStartActivity = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent restartIntent = PendingIntent.getActivity(getApplicationContext(), 123456, mStartActivity, ClientDefaults.MAX_MSG_SIZE);
        AlarmManager mgr = (AlarmManager) getSystemService(NotificationCompat.CATEGORY_ALARM);
        mgr.set(1, System.currentTimeMillis() + 1000, restartIntent);
        System.exit(0);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        this.giftPresentCmpl.updateGoodsData();
        this.giftPresentCmpl.startDetailPlayer();
        super.onResume();
        Log.i(this.TAG, "onResume");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        releaseGSYVideo();
        Log.i(this.TAG, "onPause");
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
        this.giftPresentCmpl.upDataGoods(mqttMessage.getMyTopic(), msg);
        Log.e(MQTTService.TAG, "mqtt:" + msg);
    }

    public void initView() {
        EventBus.getDefault().register(this);
        Intent intent = new Intent(this, (Class<?>) MQTTService.class);
        this.intentMqtt = intent;
        startService(intent);
        this.giftPresentCmpl = new GiftPresentCmpl(this, this);
        this.gift_gridView = (GridView) findViewById(R.id.gift_gridView);
        this.banner = (Banner) findViewById(R.id.home_banner);
        this.detail_player = (ListGSYVideoPlayer) findViewById(R.id.detail_player);
        this.giftPresentCmpl.getSQLMachineNo(ConfigUtil.api_machine_no);
        LinearLayout gift_help = (LinearLayout) findViewById(R.id.gift_help);
        LinearLayout gift_pickup_goods = (LinearLayout) findViewById(R.id.gift_pickup_goods);
        LinearLayout gift_lucky = (LinearLayout) findViewById(R.id.gift_lucky);
        TextView gift_top = (TextView) findViewById(R.id.gift_top);
        gift_top.setText("machine number:" + ConfigUtil.api_machine_no);
        gift_help.setOnClickListener(this);
        gift_lucky.setOnClickListener(this);
        gift_pickup_goods.setOnClickListener(this);
        this.gift_gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_gift.GiftActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                GiftActivity.this.giftPresentCmpl.showPayDialog(position);
            }
        });
        TextView tv_seting_login = (TextView) findViewById(R.id.tv_seting_login);
        tv_seting_login.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_gift.GiftActivity.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                GiftActivity.this.showLoginDialog();
                return true;
            }
        });
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.gift_help /* 2131296648 */:
                showHelpDialog();
                break;
            case R.id.gift_lucky /* 2131296650 */:
                this.giftPresentCmpl.showLuckyDialog();
                break;
            case R.id.gift_pickup_goods /* 2131296678 */:
                showPickUpDialog();
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void initGridViewData(List<GoodsDataModel> data) {
        if (this.giftGridItemAdapter != null) {
            this.giftGridItemAdapter = null;
        }
        GiftGridItemAdapter giftGridItemAdapter = new GiftGridItemAdapter(this, data);
        this.giftGridItemAdapter = giftGridItemAdapter;
        this.gift_gridView.setAdapter((ListAdapter) giftGridItemAdapter);
        this.gift_gridView.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void hideGridView() {
        this.gift_gridView.setVisibility(4);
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

    @Override // en.openvem.standardv2.ui.GiftView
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

    public void showLoginDialog() {
        LoginNewDialog loginNewDialog = this.loginDialog;
        if (loginNewDialog != null) {
            loginNewDialog.dismiss();
            this.loginDialog = null;
        }
        LoginNewDialog loginNewDialog2 = new LoginNewDialog(this);
        this.loginDialog = loginNewDialog2;
        loginNewDialog2.setCancelable(false);
        this.loginDialog.show();
    }

    @Override // en.openvem.standardv2.ui.GiftView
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

    @Override // en.openvem.standardv2.ui.GiftView
    public void initBanner(List<?> images) {
        this.banner.setImages(images).setImageLoader(new GlideImageLoader()).setDelayTime(5000).setBannerAnimation(Transformer.DepthPage).start();
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void hidePlayer() {
        ListGSYVideoPlayer listGSYVideoPlayer = this.detail_player;
        if (listGSYVideoPlayer != null) {
            listGSYVideoPlayer.setVisibility(8);
        }
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void notifyGridViewData() {
        GiftGridItemAdapter giftGridItemAdapter = this.giftGridItemAdapter;
        if (giftGridItemAdapter != null) {
            giftGridItemAdapter.notifyDataSetChanged();
        }
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void startDetailPlayer(List<GSYVideoModel> myvideoList) {
        this.detail_player.setVisibility(0);
        this.detail_player.setUp(myvideoList, true, 0);
        initTransition();
        GSYVideoType.setShowType(-4);
    }

    public void releaseGSYVideo() {
        ListGSYVideoPlayer listGSYVideoPlayer = this.detail_player;
        if (listGSYVideoPlayer != null) {
            listGSYVideoPlayer.release();
        }
        GSYVideoManager.instance().clearAllDefaultCache(this);
    }

    private boolean addTransitionListener() {
        Transition sharedElementEnterTransition = getWindow().getSharedElementEnterTransition();
        this.transition = sharedElementEnterTransition;
        if (sharedElementEnterTransition != null) {
            sharedElementEnterTransition.addListener(new OnTransitionListener() { // from class: en.openvem.standardv2.module.main.activity_home_gift.GiftActivity.3
                @Override // en.openvem.standardv2.module.main.activity_home_gift.OnTransitionListener, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    super.onTransitionEnd(transition);
                    GiftActivity.this.detail_player.startPlayLogic();
                    transition.removeListener(this);
                }
            });
            return true;
        }
        return false;
    }

    private void initTransition() {
        this.detail_player.startPlayLogic();
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void showFlipper() {
        this.detail_player.setVisibility(8);
        this.banner.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.GiftView
    public void dismissFlipper() {
        this.detail_player.setVisibility(0);
        this.banner.setVisibility(8);
    }
}
