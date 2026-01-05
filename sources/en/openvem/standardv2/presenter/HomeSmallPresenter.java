package en.openvem.standardv2.presenter;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android_serialport_api.m801x.M810xSerialPortUtil;
import com.luoxudong.app.threadpool.ThreadTaskObject;
import com.shuyu.gsyvideoplayer.GSYVideoManager;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.IntellaConfig;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.config.YedPayConfig;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsList;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.HomeSmallView;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv3.R;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import org.apache.http.util.TextUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import tv.danmaku.ijk.media.player.IjkMediaMeta;

/* loaded from: classes3.dex */
public class HomeSmallPresenter {
    private Context context;
    private HomeSmallView homeSmallView;
    private Timer timer;
    private Timer timerBanner;
    private String TAG = getClass().getSimpleName();
    private int cur_home = 0;
    private List<Object> banner_data = new ArrayList();
    private List<GSYVideoModel> myvideoList = new ArrayList();
    private Handler handler = new Handler(Looper.myLooper());

    public HomeSmallPresenter(Context context, HomeSmallView homeSmallView) {
        this.homeSmallView = homeSmallView;
        this.context = context;
    }

    public void orderCancel() {
        if ((this.context instanceof HomeSmallActivity) && ConfigUtil.ORDERCANCEL == 2) {
            HomeSmallView homeSmallView = this.homeSmallView;
            homeSmallView.addContentView(((HomeSmallActivity) homeSmallView).smallVip);
            this.homeSmallView.hideOrderCancelView();
            return;
        }
        M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_pay_cancel);
        M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_pay_cancel)));
        String msg = Language.getProperties_3("cancel_order_" + ConfigUtil.select_Language);
        this.homeSmallView.showLoading(msg);
        this.homeSmallView.setOrderCancel(false);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.timer = new Timer();
        OrderNew.getInstance().stopOrderTimer();
        this.homeSmallView.setCancelDoing();
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                HomeSmallPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomeSmallPresenter.this.homeSmallView.hideOrderCancelView();
                        HomeSmallPresenter.this.homeSmallView.setOrderCancel(true);
                        if (HomeSmallPresenter.this.timer != null) {
                            HomeSmallPresenter.this.timer.cancel();
                            HomeSmallPresenter.this.timer = null;
                        }
                        if (!(HomeSmallPresenter.this.context instanceof HomeSmallActivity) || ConfigUtil.ORDERCANCEL != 0) {
                            if ((HomeSmallPresenter.this.context instanceof HomeSmallActivity) && ConfigUtil.ORDERCANCEL == 1) {
                                HomeSmallPresenter.this.homeSmallView.addContentView(((HomeSmallActivity) HomeSmallPresenter.this.homeSmallView).smallPickGoods);
                            }
                        } else {
                            HomeSmallPresenter.this.homeSmallView.addContentView(((HomeSmallActivity) HomeSmallPresenter.this.homeSmallView).homePageView);
                        }
                        HomeSmallPresenter.this.homeSmallView.dissLoading();
                    }
                });
            }
        }, 500L);
    }

    public void navigation_home_onClick() {
        if (this.cur_home == 0) {
            return;
        }
        this.homeSmallView.navigation_home_onClick();
        this.cur_home = 0;
    }

    public void navigation_dashboard_onClick() {
        if (this.cur_home == 1) {
            return;
        }
        this.homeSmallView.navigation_dashboard_onClick();
        this.cur_home = 1;
    }

    public void navigation_notifications_onClick() {
        if (this.cur_home == 2) {
            return;
        }
        this.homeSmallView.navigation_notifications_onClick();
        this.cur_home = 2;
    }

    public void getBanner() {
        List<Object> list = this.banner_data;
        if (list == null) {
            return;
        }
        list.clear();
        this.banner_data.add(Integer.valueOf(R.mipmap.home));
        this.homeSmallView.initBanner(this.banner_data);
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_BANNER, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(HomeSmallPresenter.this.TAG, "getBanner:" + jsonObject.toString());
                    JSONArray data = jsonObject.getJSONArray("data");
                    int size = data.length();
                    if (size < 1) {
                        return;
                    }
                    HomeSmallPresenter.this.banner_data.clear();
                    for (int i = 0; i < size; i++) {
                        String image_url = (String) data.get(i);
                        HomeSmallPresenter.this.banner_data.add(image_url);
                    }
                    HomeSmallPresenter.this.homeSmallView.initBanner(HomeSmallPresenter.this.banner_data);
                    if (HomeSmallPresenter.this.timerBanner != null) {
                        HomeSmallPresenter.this.timerBanner.cancel();
                        HomeSmallPresenter.this.timerBanner = null;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                HomeSmallPresenter.this.resGetBanner();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resGetBanner() {
        Timer timer = this.timerBanner;
        if (timer != null) {
            timer.cancel();
            this.timerBanner = null;
        }
        Timer timer2 = new Timer();
        this.timerBanner = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                HomeSmallPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomeSmallPresenter.this.getBanner();
                    }
                });
            }
        }, 3000L);
    }

    public void getBackGround() {
        OkHttpManager.getInstance().asyncJsonObjectThreadHeaderByUrl(UrlConfig.URL + UrlConfig.GET_BACK_GROUND, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    String scan2pay = jsonObject.toString();
                    Log.e(HomeSmallPresenter.this.TAG, "getBackGround:" + scan2pay);
                    int code = jsonObject.getInt("code");
                    String image_url = "";
                    if (code == 1) {
                        JSONArray data = jsonObject.getJSONArray("data");
                        int i = 0;
                        while (true) {
                            if (i >= data.length()) {
                                break;
                            }
                            JSONObject data_ = (JSONObject) data.get(i);
                            String type = data_.getString(IjkMediaMeta.IJKM_KEY_TYPE);
                            if (!type.equals("foreign_home")) {
                                i++;
                            } else {
                                image_url = data_.getString(GoodsData.IMAGEURL);
                                break;
                            }
                        }
                    }
                    if (!TextUtils.isEmpty(image_url)) {
                        final Uri uri = Uri.parse(image_url);
                        HomeSmallPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.4.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (HomeSmallPresenter.this.context instanceof WaimaoV3Activity) {
                                    ((WaimaoV3Activity) HomeSmallPresenter.this.context).setMain_background(uri);
                                } else if (HomeSmallPresenter.this.context instanceof SmokeWaimaoV3Activity) {
                                    ((SmokeWaimaoV3Activity) HomeSmallPresenter.this.context).setMain_background(uri);
                                }
                            }
                        });
                    }
                } catch (Exception e) {
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void getScan2payConfig() {
        Log.e(this.TAG, "getScan2payConfig: --- start");
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.SCAN2PAY_CONFIG, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.5
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    String scan2pay = jsonObject.toString();
                    Log.e(HomeSmallPresenter.this.TAG, "getScan2payConfig:" + scan2pay);
                    LogToFile.d(LogToFile.LOG_COM, "getScan2payConfig 返回:" + scan2pay, "uri");
                    jsonObject.getJSONObject("data").getInt("is_refund");
                    String account = jsonObject.getJSONObject("data").getString("account");
                    String password = jsonObject.getJSONObject("data").getString(GoodsList.PASSWORD);
                    String refund_password = jsonObject.getJSONObject("data").getString("refund_password");
                    jsonObject.getJSONObject("data").getString("aes_iv");
                    jsonObject.getJSONObject("data").getString("public_pem_path");
                    jsonObject.getJSONObject("data").getString("pub_der_path");
                    DataSql dataSql = new DataSql(HomeSmallPresenter.this.context);
                    dataSql.saveConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, account);
                    dataSql.saveConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, password);
                    dataSql.saveConfigValue(IntellaConfig.SQL_INTELLA_REFUND_PASSWORD, refund_password);
                    dataSql.Close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void getYedPayConfig() {
        Log.e(this.TAG, "getYedPayConfig: --- start");
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.YEDPAY_CONFIG, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    String scan2pay = jsonObject.toString();
                    Log.e(HomeSmallPresenter.this.TAG, "getYedPayConfig:" + scan2pay);
                    LogToFile.d(LogToFile.LOG_COM, "getYedPayConfig 返回:" + scan2pay, "uri");
                    int code = jsonObject.getInt("code");
                    if (code == 1) {
                        String yedPay_api_key = jsonObject.getJSONObject("data").getString("api_key");
                        DataSql dataSql = new DataSql(HomeSmallPresenter.this.context);
                        dataSql.saveConfigValue(YedPayConfig.SQL_YedPay_Api_Key, yedPay_api_key);
                        dataSql.Close();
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

    public void startDetailPlayer() {
        GSYVideoManager.releaseAllVideos();
        new ThreadTaskObject() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.7
            @Override // java.lang.Runnable
            public void run() {
                if (HomeSmallPresenter.this.myvideoList == null) {
                    return;
                }
                HomeSmallPresenter.this.myvideoList.clear();
                String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.MOVE;
                final File appDir = new File(move);
                if (appDir.exists()) {
                    Log.e(HomeSmallPresenter.this.TAG, appDir + "================ddd:::");
                } else {
                    appDir.mkdirs();
                    Log.e(HomeSmallPresenter.this.TAG, appDir + "ddd:::");
                }
                HomeSmallPresenter homeSmallPresenter = HomeSmallPresenter.this;
                homeSmallPresenter.myvideoList = DataUtil.getGSYVideoFile(homeSmallPresenter.myvideoList, appDir);
                HomeSmallPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeSmallPresenter.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (HomeSmallPresenter.this.myvideoList.size() > 0) {
                            HomeSmallPresenter.this.homeSmallView.startDetailPlayer(HomeSmallPresenter.this.myvideoList, appDir);
                            HomeSmallPresenter.this.homeSmallView.dismissFlipper();
                        } else {
                            HomeSmallPresenter.this.homeSmallView.showFlipper();
                            HomeSmallPresenter.this.homeSmallView.hidePlayer();
                        }
                    }
                });
            }
        }.start();
    }
}
