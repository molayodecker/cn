package en.openvem.standardv2.module.waimaov3_smoke;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.transition.Transition;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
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
import en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeStandbyAdapter;
import en.openvem.standardv2.presenter.StandbyPresentCmpl;
import en.openvem.standardv2.service.MQTTMessage;
import en.openvem.standardv2.service.MQTTService;
import en.openvem.standardv2.ui.StandbyView;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.NetUtil;
import en.openvem.standardv2.widget.AutoRecyclerView;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;

/* loaded from: classes.dex */
public class SmokeStandbyActivity extends AppCompatActivity implements StandbyView {
    ConstraintLayout activityListVideo;
    ConstraintLayout activity_list_content;
    SmokeStandbyAdapter adapter;
    int firstVisibleItem;
    GSYVideoHelper.GSYVideoHelperBuilder gsySmallVideoHelperBuilder;
    int lastVisibleItem;
    ScrollSpeedLinearLayoutManger layoutManager;
    AdDataAdapter listVideoAdapter;
    GSYVideoHelper smallVideoHelper;
    private StandbyPresentCmpl standbyPresentCmpl;
    AutoRecyclerView standby_list;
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
    Runnable scrollRunnable = new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeStandbyActivity.3
        @Override // java.lang.Runnable
        public void run() {
            if (SmokeStandbyActivity.this.layoutManager != null && SmokeStandbyActivity.this.standby_list.getVisibility() == 0) {
                int firstItem = SmokeStandbyActivity.this.layoutManager.findFirstVisibleItemPosition();
                SmokeStandbyActivity.this.layoutManager.findLastVisibleItemPosition();
                SmokeStandbyActivity.this.layoutManager.getItemCount();
                if (1000 < SmokeStandbyActivity.this.time) {
                    SmokeStandbyActivity.this.isBack = true;
                } else if (firstItem == 0) {
                    SmokeStandbyActivity.this.isBack = false;
                }
                if (!SmokeStandbyActivity.this.isBack) {
                    SmokeStandbyActivity.this.standby_list.scrollBy(2, 0);
                } else {
                    SmokeStandbyActivity.this.standby_list.scrollBy(-2, 0);
                }
                if (firstItem != SmokeStandbyActivity.this.oldItem && firstItem != 0) {
                    SmokeStandbyActivity.this.oldItem = firstItem;
                    SmokeStandbyActivity.this.time = 0;
                } else {
                    SmokeStandbyActivity.this.time++;
                }
            }
            SmokeStandbyActivity.this.mHandler.postDelayed(SmokeStandbyActivity.this.scrollRunnable, 16L);
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) throws IOException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.smoke_activity_standby);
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
        this.videoList = (ListView) findViewById(R.id.lv_standby_v2);
        this.activityListVideo = (ConstraintLayout) findViewById(R.id.activity_list_video);
        this.standby_list = (AutoRecyclerView) findViewById(R.id.standby_list);
        this.smallVideoHelper = new GSYVideoHelper(this);
        GSYVideoHelper.GSYVideoHelperBuilder gSYVideoHelperBuilder = new GSYVideoHelper.GSYVideoHelperBuilder();
        this.gsySmallVideoHelperBuilder = gSYVideoHelperBuilder;
        gSYVideoHelperBuilder.setNeedLockFull(true).setCacheWithPlay(true).setShowFullAnimation(false).setRotateViewAuto(false).setLockLand(true).setVideoAllCallBack(new GSYSampleCallBack() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeStandbyActivity.1
            @Override // com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack, com.shuyu.gsyvideoplayer.listener.VideoAllCallBack
            public void onQuitSmallWidget(String url, Object... objects) {
                super.onQuitSmallWidget(url, objects);
                if (SmokeStandbyActivity.this.smallVideoHelper.getPlayPosition() >= 0 && SmokeStandbyActivity.this.smallVideoHelper.getPlayTAG().equals(AdDataAdapter.TAG)) {
                    int position = SmokeStandbyActivity.this.smallVideoHelper.getPlayPosition();
                    if (position < SmokeStandbyActivity.this.firstVisibleItem || position > SmokeStandbyActivity.this.lastVisibleItem) {
                        SmokeStandbyActivity.this.smallVideoHelper.releaseVideoPlayer();
                        if (SmokeStandbyActivity.this.listVideoAdapter != null) {
                            SmokeStandbyActivity.this.listVideoAdapter.notifyDataSetChanged();
                        }
                    }
                }
            }

            @Override // com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack, com.shuyu.gsyvideoplayer.listener.VideoAllCallBack
            public void onStartPrepared(String url, Object... objects) {
                super.onStartPrepared(url, objects);
                Log.e(SmokeStandbyActivity.this.TAG, "开始播放:" + url);
            }

            @Override // com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack, com.shuyu.gsyvideoplayer.listener.VideoAllCallBack
            public void onAutoComplete(String url, Object... objects) throws JSONException {
                super.onAutoComplete(url, objects);
                Log.e(SmokeStandbyActivity.this.TAG, "播放完成:" + url);
                SmokeStandbyActivity.this.standbyPresentCmpl.startPlay();
            }
        });
        this.smallVideoHelper.setGsyVideoOptionBuilder(this.gsySmallVideoHelperBuilder);
        AdDataAdapter adDataAdapter = new AdDataAdapter(this, adData, this.smallVideoHelper, this.gsySmallVideoHelperBuilder);
        this.listVideoAdapter = adDataAdapter;
        adDataAdapter.setRootView(this.activityListVideo);
        this.videoList.setAdapter((ListAdapter) this.listVideoAdapter);
        this.videoList.setOnScrollListener(new AbsListView.OnScrollListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeStandbyActivity.2
            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                SmokeStandbyActivity.this.firstVisibleItem = firstVisibleItem;
                SmokeStandbyActivity.this.lastVisibleItem = firstVisibleItem + visibleItemCount;
                if (SmokeStandbyActivity.this.smallVideoHelper.getPlayPosition() >= 0 && SmokeStandbyActivity.this.smallVideoHelper.getPlayTAG().equals(AdDataAdapter.TAG)) {
                    int position = SmokeStandbyActivity.this.smallVideoHelper.getPlayPosition();
                    if (position < firstVisibleItem || position > SmokeStandbyActivity.this.lastVisibleItem) {
                        if (!SmokeStandbyActivity.this.smallVideoHelper.isSmall()) {
                            int size = CommonUtil.dip2px(SmokeStandbyActivity.this, 150.0f);
                            SmokeStandbyActivity.this.smallVideoHelper.showSmallVideo(new Point(size, size), false, true);
                            return;
                        }
                        return;
                    }
                    if (SmokeStandbyActivity.this.smallVideoHelper.isSmall()) {
                        SmokeStandbyActivity.this.smallVideoHelper.smallVideoToNormal();
                    }
                }
            }
        });
    }

    @Override // en.openvem.standardv2.ui.StandbyView
    public void initData(List<GoodsDataModel> data) {
        if (this.adapter == null) {
            this.adapter = new SmokeStandbyAdapter(this, data);
            ScrollSpeedLinearLayoutManger scrollSpeedLinearLayoutManger = new ScrollSpeedLinearLayoutManger(this);
            this.layoutManager = scrollSpeedLinearLayoutManger;
            scrollSpeedLinearLayoutManger.setSpeedSlow();
            this.layoutManager.setOrientation(0);
            this.standby_list.setLayoutManager(this.layoutManager);
            this.standby_list.setAdapter(this.adapter);
        }
    }

    @Override // en.openvem.standardv2.ui.StandbyView
    public void startPlay(int pos, String url) {
        if (this.listVideoAdapter != null) {
            Log.i(this.TAG, url);
            this.listVideoAdapter.startPlay(pos, url);
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent ev) {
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
                Log.d(SmokeStandbyActivity.this.TAG, "网络状态发生变化,是否可用：" + netWorkState);
                if (netWorkState == -1) {
                    SmokeStandbyActivity.this.standbyPresentCmpl.startTimeGetAd();
                }
            }
        }
    }
}
