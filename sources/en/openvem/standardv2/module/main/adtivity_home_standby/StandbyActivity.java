package en.openvem.standardv2.module.main.adtivity_home_standby;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.transition.Transition;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack;
import com.shuyu.gsyvideoplayer.utils.CommonUtil;
import com.shuyu.gsyvideoplayer.utils.GSYVideoHelper;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.AdDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.adapter.AdDataAdapter;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.adapter.StandbyAdapter;
import en.openvem.standardv2.presenter.StandbyPresentCmpl;
import en.openvem.standardv2.service.MQTTMessage;
import en.openvem.standardv2.service.MQTTService;
import en.openvem.standardv2.ui.StandbyView;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.NetUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;

/* loaded from: classes.dex */
public class StandbyActivity extends AppCompatActivity implements StandbyView {
    public static boolean isAlive = false;
    ConstraintLayout activityListVideo;
    ConstraintLayout activity_list_content;
    StandbyAdapter adapter;
    int firstVisibleItem;
    GSYVideoHelper.GSYVideoHelperBuilder gsySmallVideoHelperBuilder;
    int lastVisibleItem;
    GridLayoutManager layoutManager;
    AdDataAdapter listVideoAdapter;
    GSYVideoHelper smallVideoHelper;
    private StandbyPresentCmpl standbyPresentCmpl;
    RecyclerView standby_list;
    ImageView standby_purchase;
    private TextView standby_start;
    private Transition transition;
    ListView videoList;
    private String TAG = getClass().getSimpleName();
    private MyReceiver mMyReceiver = null;
    boolean isBack = false;
    private int oldItem = 0;
    private final Handler mHandler = new Handler();
    int time = 0;
    Runnable scrollRunnable = new Runnable() { // from class: en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity.4
        @Override // java.lang.Runnable
        public void run() {
            if (StandbyActivity.this.layoutManager != null && StandbyActivity.this.standby_list.getVisibility() == 0) {
                int firstItem = StandbyActivity.this.layoutManager.findFirstVisibleItemPosition();
                StandbyActivity.this.layoutManager.findLastVisibleItemPosition();
                StandbyActivity.this.layoutManager.getItemCount();
                if (1000 < StandbyActivity.this.time) {
                    StandbyActivity.this.isBack = true;
                } else if (firstItem == 0) {
                    StandbyActivity.this.isBack = false;
                }
                if (!StandbyActivity.this.isBack) {
                    StandbyActivity.this.standby_list.scrollBy(1, 0);
                } else {
                    StandbyActivity.this.standby_list.scrollBy(-1, 0);
                }
                if (firstItem != StandbyActivity.this.oldItem && firstItem != 0) {
                    StandbyActivity.this.oldItem = firstItem;
                    StandbyActivity.this.time = 0;
                } else {
                    StandbyActivity.this.time++;
                }
            }
            StandbyActivity.this.mHandler.postDelayed(StandbyActivity.this.scrollRunnable, 8L);
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) throws IOException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_standby);
        isAlive = true;
        StandbyPresentCmpl standbyPresentCmpl = new StandbyPresentCmpl(this, this);
        this.standbyPresentCmpl = standbyPresentCmpl;
        standbyPresentCmpl.initBanner();
        this.standbyPresentCmpl.get_V2_Ad();
        initView();
        EventBus.getDefault().register(this);
        registReceiver();
        try {
            DataSql dataSql = new DataSql(this);
            String standby = dataSql.getConfigValue(ConfigUtil.CLOSE_STANDBY, ConfigData.CONFIG_TRUE);
            String close_buy = dataSql.getConfigValue(ConfigUtil.CLOSE_BUY, ConfigData.CONFIG_TRUE);
            dataSql.Close();
            if (!standby.equals(ConfigData.CONFIG_TRUE)) {
                this.activity_list_content.setVisibility(8);
                if (!close_buy.equals(ConfigData.CONFIG_TRUE)) {
                    this.standby_purchase.setVisibility(8);
                    return;
                } else {
                    this.standby_purchase.setVisibility(0);
                    return;
                }
            }
            this.activity_list_content.setVisibility(0);
            if (this.standby_list.getVisibility() == 0) {
                this.standbyPresentCmpl.getDataList();
                this.mHandler.postDelayed(this.scrollRunnable, 2000L);
                this.standby_purchase.setVisibility(8);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void initView() throws IOException {
        this.standby_purchase = (ImageView) findViewById(R.id.standby_v2_purchase);
        this.standby_start = (TextView) findViewById(R.id.standby_start);
        this.activity_list_content = (ConstraintLayout) findViewById(R.id.activity_list_content);
        String _start = Language.getProperties_new("start_" + ConfigUtil.select_Language);
        this.standby_start.setText(_start);
    }

    @Override // en.openvem.standardv2.ui.StandbyView
    public void initView(List<AdDataModel> adData) {
        isAlive = true;
        this.videoList = (ListView) findViewById(R.id.lv_standby_v2);
        this.activityListVideo = (ConstraintLayout) findViewById(R.id.activity_list_video);
        this.standby_list = (RecyclerView) findViewById(R.id.standby_list);
        this.smallVideoHelper = new GSYVideoHelper(this);
        GSYVideoHelper.GSYVideoHelperBuilder gSYVideoHelperBuilder = new GSYVideoHelper.GSYVideoHelperBuilder();
        this.gsySmallVideoHelperBuilder = gSYVideoHelperBuilder;
        gSYVideoHelperBuilder.setNeedLockFull(true).setCacheWithPlay(true).setShowFullAnimation(false).setRotateViewAuto(false).setLockLand(true).setVideoAllCallBack(new GSYSampleCallBack() { // from class: en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity.1
            @Override // com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack, com.shuyu.gsyvideoplayer.listener.VideoAllCallBack
            public void onQuitSmallWidget(String url, Object... objects) {
                super.onQuitSmallWidget(url, objects);
                if (StandbyActivity.this.smallVideoHelper.getPlayPosition() >= 0 && StandbyActivity.this.smallVideoHelper.getPlayTAG().equals(AdDataAdapter.TAG)) {
                    int position = StandbyActivity.this.smallVideoHelper.getPlayPosition();
                    if (position < StandbyActivity.this.firstVisibleItem || position > StandbyActivity.this.lastVisibleItem) {
                        StandbyActivity.this.smallVideoHelper.releaseVideoPlayer();
                        if (StandbyActivity.this.listVideoAdapter != null) {
                            StandbyActivity.this.listVideoAdapter.notifyDataSetChanged();
                        }
                    }
                }
            }

            @Override // com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack, com.shuyu.gsyvideoplayer.listener.VideoAllCallBack
            public void onStartPrepared(String url, Object... objects) {
                super.onStartPrepared(url, objects);
                Log.e(StandbyActivity.this.TAG, "开始播放:" + url);
            }

            @Override // com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack, com.shuyu.gsyvideoplayer.listener.VideoAllCallBack
            public void onAutoComplete(String url, Object... objects) throws JSONException {
                super.onAutoComplete(url, objects);
                Log.e(StandbyActivity.this.TAG, "播放完成:" + url);
                StandbyActivity.this.standbyPresentCmpl.startPlay();
            }
        });
        this.smallVideoHelper.setGsyVideoOptionBuilder(this.gsySmallVideoHelperBuilder);
        AdDataAdapter adDataAdapter = new AdDataAdapter(this, adData, this.smallVideoHelper, this.gsySmallVideoHelperBuilder);
        this.listVideoAdapter = adDataAdapter;
        adDataAdapter.setRootView(this.activityListVideo);
        this.videoList.setAdapter((ListAdapter) this.listVideoAdapter);
        this.videoList.setOnScrollListener(new AbsListView.OnScrollListener() { // from class: en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity.2
            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                StandbyActivity.this.firstVisibleItem = firstVisibleItem;
                StandbyActivity.this.lastVisibleItem = firstVisibleItem + visibleItemCount;
                if (StandbyActivity.this.smallVideoHelper.getPlayPosition() >= 0 && StandbyActivity.this.smallVideoHelper.getPlayTAG().equals(AdDataAdapter.TAG)) {
                    int position = StandbyActivity.this.smallVideoHelper.getPlayPosition();
                    if (position < firstVisibleItem || position > StandbyActivity.this.lastVisibleItem) {
                        if (!StandbyActivity.this.smallVideoHelper.isSmall()) {
                            int size = CommonUtil.dip2px(StandbyActivity.this, 150.0f);
                            StandbyActivity.this.smallVideoHelper.showSmallVideo(new Point(size, size), false, true);
                            return;
                        }
                        return;
                    }
                    if (StandbyActivity.this.smallVideoHelper.isSmall()) {
                        StandbyActivity.this.smallVideoHelper.smallVideoToNormal();
                    }
                }
            }
        });
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        Boolean isInitScanner = Boolean.valueOf(userSettings.getBoolean("numeric_keypad_status", true));
        if (isInitScanner.booleanValue()) {
            numericKeypad();
        }
    }

    @Override // en.openvem.standardv2.ui.StandbyView
    public void initData(List<GoodsDataModel> data) {
        if (this.adapter == null) {
            this.adapter = new StandbyAdapter(this, data);
            GridLayoutManager gridLayoutManager = new GridLayoutManager((Context) this, 1, 0, false);
            this.layoutManager = gridLayoutManager;
            this.standby_list.setLayoutManager(gridLayoutManager);
            this.standby_list.setAdapter(this.adapter);
            this.adapter.setOnItemClickListener(new StandbyAdapter.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity.3
                @Override // en.openvem.standardv2.module.waimaov3.adapter.StandbyAdapter.OnItemClickListener
                public void onItemClick(View view, int tag) {
                }
            });
        }
    }

    @Override // en.openvem.standardv2.ui.StandbyView
    public void startPlay(int pos, String url) {
        if (this.listVideoAdapter != null) {
            Log.i(this.TAG, url);
            this.listVideoAdapter.startPlay(pos, url);
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.core.app.ComponentActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == 111 && event.getAction() == 0) {
            Log.d(this.TAG, "ESC ignored in StandbyActivity");
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent ev) {
        isAlive = false;
        ListView listView = this.videoList;
        if (listView != null) {
            listView.clearFocus();
        }
        finish();
        return super.dispatchTouchEvent(ev);
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        GSYVideoHelper gSYVideoHelper = this.smallVideoHelper;
        if (gSYVideoHelper != null && gSYVideoHelper.backFromFull()) {
            return;
        }
        super.onBackPressed();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        Log.i(this.TAG, "onResume");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        Log.i(this.TAG, "onPause");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        isAlive = false;
        ListView listView = this.videoList;
        if (listView != null) {
            listView.clearFocus();
        }
        GSYVideoHelper gSYVideoHelper = this.smallVideoHelper;
        if (gSYVideoHelper != null) {
            gSYVideoHelper.releaseVideoPlayer();
        }
        if (this.listVideoAdapter != null) {
            this.listVideoAdapter = null;
        }
        this.standbyPresentCmpl.clearData();
        EventBus.getDefault().unregister(this);
        unregisterReceiver();
        Log.i(this.TAG, "onDestroy");
        this.mHandler.removeCallbacks(this.scrollRunnable);
        super.onDestroy();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(MQTTMessage mqttMessage) throws JSONException {
        String msg = DataUtil.getBase64Data(mqttMessage.getMessage());
        this.standbyPresentCmpl.mqttUpdate(mqttMessage.getMyTopic(), msg);
        Log.e(MQTTService.TAG, "mqtt:" + msg);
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
            intent.getAction();
            if (intent.getAction().equals("android.net.conn.CONNECTIVITY_CHANGE")) {
                int netWorkState = NetUtil.getNetWorkState(context);
                Log.d(StandbyActivity.this.TAG, "网络状态发生变化,是否可用：" + netWorkState);
                if (netWorkState == -1) {
                    StandbyActivity.this.standbyPresentCmpl.startTimeGetAd();
                }
            }
        }
    }

    public void numericKeypad() {
        ListView listView = this.videoList;
        if (listView == null) {
            return;
        }
        listView.setOnKeyListener(new View.OnKeyListener() { // from class: en.openvem.standardv2.module.main.adtivity_home_standby.-$$Lambda$StandbyActivity$hvwzZPrK4FaxoEaYitB84Kp3a-U
            @Override // android.view.View.OnKeyListener
            public final boolean onKey(View view, int i, KeyEvent keyEvent) {
                return this.f$0.lambda$numericKeypad$0$StandbyActivity(view, i, keyEvent);
            }
        });
    }

    public /* synthetic */ boolean lambda$numericKeypad$0$StandbyActivity(View v, int keyCode, KeyEvent event) {
        if (keyCode == 22) {
            this.videoList.clearFocus();
            finish();
            return true;
        }
        if (Build.VERSION.SDK_INT < 30) {
            if (event.getAction() == 111) {
                return true;
            }
            return false;
        }
        if (keyCode == 4) {
            return true;
        }
        return false;
    }
}
