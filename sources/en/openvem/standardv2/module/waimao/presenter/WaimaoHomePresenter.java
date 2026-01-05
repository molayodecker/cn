package en.openvem.standardv2.module.waimao.presenter;

import android.content.ContentValues;
import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.luoxudong.app.threadpool.ThreadTaskObject;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.storage.UpCompletionHandler;
import com.qiniu.android.storage.UploadManager;
import com.qiniu.android.storage.UploadOptions;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.CallBack.SmallShopingCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase;
import en.openvem.standardv2.module.interfase.SmallShopingInterfase;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.WaimaoHome;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.module.waimao.model.InfoModel;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class WaimaoHomePresenter implements SmallShopingInterfase, GoodsDataUpdateInterfase {
    private int category_id;
    private Context context;
    private WaimaoHome homePageView;
    private Timer method_timer;
    private Timer timer;
    private Timer timer_60;
    private String TAG = getClass().getSimpleName();
    private List<GoodsDataModel> goods_data = new ArrayList();
    private List<GoodsDataModel> account_data = new ArrayList();
    private List<CategroyDataModel> categroy_data = new ArrayList();
    private int postion = 0;
    private boolean loading_status = false;
    private int cur_boxId = 1;
    private Handler handler = new Handler(Looper.myLooper());

    public WaimaoHomePresenter(Context context, WaimaoHome homePageView) {
        this.homePageView = homePageView;
        this.context = context;
        startGetTimer();
    }

    public void updateCallBack(boolean status) {
        if (status) {
            GoodsDataUpdataCallBack.setCallBack(this);
        } else {
            GoodsDataUpdataCallBack.setCallBack(null);
        }
    }

    public void getYotiStatus(final int i, final View view) {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.PAY_URL + UrlConfig.GET_YOTI_STATUS, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (json_code != 1) {
                        ToastUtil.showToast(WaimaoHomePresenter.this.context, msg);
                        return;
                    }
                    int date_status = jsonObject.getJSONObject("data").getInt("date_status");
                    int time_status = jsonObject.getJSONObject("data").getInt("time_status");
                    if (date_status == 0) {
                        String error = Language.getProperties_new("yoti_date_status_" + ConfigUtil.select_Language);
                        ToastUtil.showToast(WaimaoHomePresenter.this.context, error);
                    } else if (date_status == 1) {
                        if (time_status == 0) {
                            if (WaimaoHomePresenter.this.context instanceof WaimaoMainActivity) {
                                ((WaimaoMainActivity) WaimaoHomePresenter.this.context).waimaoHome.goBuy(i, view);
                            }
                        } else if (WaimaoHomePresenter.this.context instanceof WaimaoMainActivity) {
                            ((WaimaoMainActivity) WaimaoHomePresenter.this.context).waimaoHome.showDialogAgeVer(i, view);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "创建yoti: net error", "uri");
                if (WaimaoHomePresenter.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) WaimaoHomePresenter.this.context).handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.1.1
                        @Override // java.lang.Runnable
                        public void run() throws IOException {
                            String net_error = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                            ToastUtil.showToast(WaimaoHomePresenter.this.context, net_error);
                        }
                    });
                }
            }
        });
    }

    public void showCartDialog() {
        if (this.account_data.size() < 1) {
            showToast("There is no goods");
        } else {
            this.homePageView.showShoppingDialog(this.account_data);
        }
    }

    public void notice() {
        this.homePageView.hideGv();
        new ThreadTaskObject() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    DataSql dataSql = new DataSql(WaimaoHomePresenter.this.context);
                    dataSql.get_Categroy_Data(WaimaoHomePresenter.this.categroy_data);
                    dataSql.Close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                WaimaoHomePresenter waimaoHomePresenter = WaimaoHomePresenter.this;
                waimaoHomePresenter.get_GoodsData_Data(waimaoHomePresenter.goods_data);
                WaimaoHomePresenter.this.postion = 0;
                WaimaoHomePresenter.this.category_id = 0;
                try {
                    String allGoods = Language.getProperties_new("all_goods_" + ConfigUtil.select_Language);
                    WaimaoHomePresenter.this.updateCateyAllGoods(allGoods);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
                WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        WaimaoHomePresenter.this.homePageView.initListData(WaimaoHomePresenter.this.categroy_data);
                        WaimaoHomePresenter.this.homePageView.notifyChanged();
                        WaimaoHomePresenter.this.homePageView.showGv();
                        WaimaoHomePresenter.this.showCart();
                    }
                });
            }
        }.start();
    }

    public void getGoodsData() {
        Context context = this.context;
        if (context instanceof WaimaoMainActivity) {
            ((WaimaoMainActivity) context).showDialogLoading("loading");
        }
        this.homePageView.hideGv();
        Log.e(this.TAG, "getGoodsData：start");
        LogToFile.d(LogToFile.LOG_COM, "开始获取商品列表", "uri");
        OkHttpManager.getInstance().asyncJsonObjectThreadHeaderByUrl(UrlConfig.URL + UrlConfig.GET_GOODS_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                AnonymousClass3 anonymousClass3 = this;
                String str = GoodsData.MARKETPRICE;
                String str2 = GoodsData.BOX_ID;
                String str3 = GoodsData.VOLUME;
                String str4 = GoodsData.IS_DROP_CHECK;
                String str5 = GoodsData.IS_LIFT_PLATFORM;
                String str6 = GoodsData.Yn;
                String str7 = "status";
                String str8 = GoodsData.Xn;
                String str9 = GoodsData.SECKILL_PRICE;
                String str10 = GoodsData.IS_SECKILL;
                try {
                    int json_code = jsonObject.getInt("code");
                    String str11 = GoodsData.GOODSUNITNAME;
                    final String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    String str12 = GoodsData.CATEGORYID;
                    StringBuilder sb = new StringBuilder();
                    String str13 = GoodsData.IMAGENAME;
                    sb.append("获取商品列表:");
                    String rec_msg2 = rec_msg;
                    sb.append(rec_msg2);
                    String string = sb.toString();
                    String str14 = GoodsData.IMAGEURL;
                    LogToFile.d(LogToFile.LOG_COM, string, "uri");
                    Log.e(WaimaoHomePresenter.this.TAG, "getGoodsData：" + rec_msg2);
                    String sqlname = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.IMAGE_PATH;
                    DataUtil.deleteDir(sqlname);
                    int json_code2 = json_code;
                    if (json_code2 != 1) {
                        WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.3.2
                            @Override // java.lang.Runnable
                            public void run() {
                                WaimaoHomePresenter.this.showToast(msg);
                                ((WaimaoMainActivity) WaimaoHomePresenter.this.context).showDialogLoading(msg);
                            }
                        });
                        return;
                    }
                    JSONArray jsonArray = jsonObject.getJSONArray("data");
                    WaimaoHomePresenter.this.clearSql();
                    WaimaoHomePresenter.this.clear();
                    int i = 0;
                    while (true) {
                        String sqlname2 = sqlname;
                        if (i >= jsonArray.length()) {
                            WaimaoHomePresenter.this.cur_boxId = 1;
                            WaimaoHomePresenter waimaoHomePresenter = WaimaoHomePresenter.this;
                            waimaoHomePresenter.get_GoodsData_Data(waimaoHomePresenter.goods_data);
                            WaimaoHomePresenter.this.goods_data.size();
                            WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.3.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    ((WaimaoMainActivity) WaimaoHomePresenter.this.context).dismissDialogLoading();
                                    WaimaoHomePresenter.this.homePageView.initData(WaimaoHomePresenter.this.goods_data);
                                }
                            });
                            WaimaoHomePresenter.this.getGoods_Categroylist();
                            return;
                        }
                        JSONObject temp = (JSONObject) jsonArray.get(i);
                        int id = temp.getInt("id");
                        int goods_id = temp.getInt("goods_id");
                        int status = temp.getInt(str7);
                        String original_price = temp.getString(GoodsData.ORIGINAL_PRICE);
                        int stock = temp.getInt(GoodsData.STOCK);
                        int volume = temp.getInt(str3);
                        String code = temp.getString("code");
                        String display_code = temp.getString("display_code");
                        String goods_name = temp.getString("goods_name");
                        String market_price = temp.getString(str);
                        JSONArray jsonArray2 = jsonArray;
                        String str15 = str14;
                        temp.getString(str15);
                        String rec_msg3 = rec_msg2;
                        String rec_msg4 = str13;
                        String image_name = temp.getString(rec_msg4);
                        int json_code3 = json_code2;
                        String str16 = str12;
                        int category_id = temp.getInt(str16);
                        int i2 = i;
                        String str17 = str11;
                        String goods_unit_name = temp.getString(str17);
                        String str18 = str10;
                        try {
                            int is_seckill = temp.getInt(str18);
                            String str19 = str9;
                            String seckill_price = temp.getString(str19);
                            String str20 = str8;
                            int xn = temp.getInt(str20);
                            String str21 = str6;
                            int yn = temp.getInt(str21);
                            String str22 = str5;
                            int is_lift_platform = temp.getInt(str22);
                            String str23 = str4;
                            int is_drop_check = temp.getInt(str23);
                            String str24 = str2;
                            int box_id = temp.getInt(str24);
                            int fllor_type = temp.getInt(GoodsData.FLOOR_TYPE);
                            String str25 = str;
                            String sell_price = is_seckill == 1 ? seckill_price : temp.getString(GoodsData.SHELLPRICE);
                            String http_image_url = temp.getString("http_image_url");
                            ContentValues values = new ContentValues();
                            values.put("id", Integer.valueOf(id));
                            values.put("goods_id", Integer.valueOf(goods_id));
                            values.put(str7, Integer.valueOf(status));
                            String str26 = str7;
                            values.put(GoodsData.FLOOR_TYPE, Integer.valueOf(fllor_type));
                            values.put(GoodsData.SHELLPRICE, sell_price);
                            values.put(GoodsData.ORIGINAL_PRICE, original_price);
                            values.put(str22, Integer.valueOf(is_lift_platform));
                            values.put(str23, Integer.valueOf(is_drop_check));
                            values.put(GoodsData.STOCK, Integer.valueOf(stock));
                            values.put(str3, Integer.valueOf(volume));
                            values.put("code", code);
                            String str27 = str3;
                            values.put(str24, Integer.valueOf(box_id));
                            values.put("display_code", display_code);
                            values.put("goods_name", goods_name);
                            values.put(str25, market_price);
                            values.put(str15, http_image_url);
                            values.put(rec_msg4, image_name);
                            values.put(str16, Integer.valueOf(category_id));
                            values.put(str17, goods_unit_name);
                            values.put(str18, Integer.valueOf(is_seckill));
                            str10 = str18;
                            values.put(str19, seckill_price);
                            values.put(str20, Integer.valueOf(xn));
                            values.put(str21, Integer.valueOf(yn));
                            anonymousClass3 = this;
                            WaimaoHomePresenter.this.insertSql(values);
                            str4 = str23;
                            str2 = str24;
                            str5 = str22;
                            json_code2 = json_code3;
                            sqlname = sqlname2;
                            jsonArray = jsonArray2;
                            str = str25;
                            rec_msg2 = rec_msg3;
                            str9 = str19;
                            str8 = str20;
                            str6 = str21;
                            str11 = str17;
                            str12 = str16;
                            str13 = rec_msg4;
                            str14 = str15;
                            str7 = str26;
                            i = i2 + 1;
                            str3 = str27;
                        } catch (Exception e) {
                            e = e;
                            e.printStackTrace();
                            return;
                        }
                    }
                } catch (Exception e2) {
                    e = e2;
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "获取商品列表: net error", "uri");
                WaimaoHomePresenter.this.resGetData();
                ((WaimaoMainActivity) WaimaoHomePresenter.this.context).showDialogLoading("network timeout,Please check if the network is connected");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resGetData() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        WaimaoHomePresenter.this.getGoodsData();
                    }
                });
            }
        }, 3000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getGoods_Categroylist() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_GOODS_CATEGORY_LIST_v2, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.5
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(WaimaoHomePresenter.this.TAG, jsonObject.toString());
                    if (json_code != 1) {
                        Log.e(WaimaoHomePresenter.this.TAG, msg);
                        return;
                    }
                    JSONArray jsonArray = jsonObject.getJSONObject("data").getJSONArray("category_arr");
                    JSONArray box_arr = jsonObject.getJSONObject("data").getJSONArray("box_arr");
                    WaimaoHomePresenter.this.postion = 0;
                    WaimaoHomePresenter.this.category_id = 0;
                    CategroyDataModel categroyDataModel = new CategroyDataModel();
                    categroyDataModel.setId(0);
                    String all_goods = Language.getProperties_new("all_goods_" + ConfigUtil.select_Language);
                    categroyDataModel.setCategory_name(all_goods);
                    categroyDataModel.setSelect(true);
                    DataSql dataSql = new DataSql(WaimaoHomePresenter.this.context);
                    try {
                        dataSql.clearGoodsCategorySql();
                        dataSql.insert_Categroy_Data(categroyDataModel);
                        WaimaoHomePresenter.this.categroy_data.add(categroyDataModel);
                        for (int i = 0; i < box_arr.length(); i++) {
                            JSONObject temp = (JSONObject) box_arr.get(i);
                            String category_name = temp.getString("box_name");
                            int id = temp.getInt(GoodsData.BOX_ID);
                            CategroyDataModel categroyDataModel2 = new CategroyDataModel();
                            categroyDataModel2.setId(-1);
                            categroyDataModel2.setBoxId(id);
                            categroyDataModel2.setCategory_name(category_name);
                            dataSql.insert_Categroy_Data(categroyDataModel2);
                        }
                        for (int i2 = 0; i2 < jsonArray.length(); i2++) {
                            JSONObject temp2 = (JSONObject) jsonArray.get(i2);
                            String category_name2 = temp2.getString("category_name");
                            int id2 = temp2.getInt("id");
                            CategroyDataModel categroyDataModel3 = new CategroyDataModel();
                            categroyDataModel3.setId(id2);
                            categroyDataModel3.setCategory_name(category_name2);
                            dataSql.insert_Categroy_Data(categroyDataModel3);
                        }
                        dataSql.get_Categroy_Data(WaimaoHomePresenter.this.categroy_data);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    dataSql.Close();
                    WaimaoHomePresenter.this.homePageView.initListData(WaimaoHomePresenter.this.categroy_data);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public synchronized void onClick_Category(final int pos, final TextView linetextview, final TextView textView) {
        if (pos != this.postion && !this.loading_status) {
            this.loading_status = true;
            this.homePageView.onClick_Category_Select(linetextview, textView);
            this.homePageView.hideGv();
            new ThreadTaskObject() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.6
                @Override // java.lang.Runnable
                public void run() throws NumberFormatException {
                    int category_id = ((CategroyDataModel) WaimaoHomePresenter.this.categroy_data.get(pos)).getId();
                    final String category_name = ((CategroyDataModel) WaimaoHomePresenter.this.categroy_data.get(pos)).getCategory_name();
                    WaimaoHomePresenter.this.clear();
                    WaimaoHomePresenter.this.setCategroy_data(pos);
                    if (category_id == 0) {
                        WaimaoHomePresenter waimaoHomePresenter = WaimaoHomePresenter.this;
                        waimaoHomePresenter.get_GoodsData_Data(waimaoHomePresenter.goods_data);
                    } else if (category_id == -1) {
                        int bId = ((CategroyDataModel) WaimaoHomePresenter.this.categroy_data.get(pos)).getBoxId();
                        WaimaoHomePresenter waimaoHomePresenter2 = WaimaoHomePresenter.this;
                        waimaoHomePresenter2.get_GoodsData_Data(bId, (List<GoodsDataModel>) waimaoHomePresenter2.goods_data);
                    } else {
                        WaimaoHomePresenter.this.get_GoodsData_Data(category_id + "", (List<GoodsDataModel>) WaimaoHomePresenter.this.goods_data);
                    }
                    WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            WaimaoHomePresenter.this.homePageView.initData(WaimaoHomePresenter.this.goods_data);
                            WaimaoHomePresenter.this.homePageView.listViewNotifyChanged();
                            WaimaoHomePresenter.this.homePageView.setCatyename(category_name);
                            WaimaoHomePresenter.this.showCart();
                            WaimaoHomePresenter.this.postion = pos;
                            WaimaoHomePresenter.this.loading_status = false;
                        }
                    });
                }
            }.start();
        }
    }

    public void updateCateyAllGoods(String name) {
        List<CategroyDataModel> list = this.categroy_data;
        if (list != null && list.size() > 0) {
            this.categroy_data.get(0).setCategory_name(name);
        }
    }

    public synchronized void onClick_Category(final int box_id) {
        this.loading_status = true;
        this.homePageView.hideGv();
        new ThreadTaskObject() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.7
            @Override // java.lang.Runnable
            public void run() throws NumberFormatException {
                WaimaoHomePresenter.this.clear();
                WaimaoHomePresenter waimaoHomePresenter = WaimaoHomePresenter.this;
                waimaoHomePresenter.get_GoodsData_Data(box_id, (List<GoodsDataModel>) waimaoHomePresenter.goods_data);
                WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        WaimaoHomePresenter.this.homePageView.initData(WaimaoHomePresenter.this.goods_data);
                        WaimaoHomePresenter.this.showCart();
                        WaimaoHomePresenter.this.postion = -1;
                        WaimaoHomePresenter.this.loading_status = false;
                    }
                });
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCategroy_data(int postion) {
        if (this.categroy_data != null) {
            for (int i = 0; i < this.categroy_data.size(); i++) {
                if (postion == i) {
                    this.categroy_data.get(i).setSelect(true);
                } else {
                    this.categroy_data.get(i).setSelect(false);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearSql() throws SQLException {
        DataSql dataSql = new DataSql(this.context);
        dataSql.clearGoodsSql();
        dataSql.Close();
    }

    public void clear() {
        if (this.goods_data != null) {
            for (int i = 0; i < this.goods_data.size(); i++) {
                Bitmap delBitmap = this.goods_data.get(i).getBitmap();
                if (delBitmap != null && !delBitmap.isRecycled()) {
                    delBitmap.recycle();
                    Log.e(this.TAG, "recycle()");
                }
            }
            this.goods_data.clear();
        }
    }

    public void clearData() {
        List<GoodsDataModel> list = this.goods_data;
        if (list != null) {
            list.clear();
            this.goods_data = null;
        }
        List<GoodsDataModel> list2 = this.account_data;
        if (list2 != null) {
            list2.clear();
            this.account_data = null;
        }
        List<CategroyDataModel> list3 = this.categroy_data;
        if (list3 != null) {
            list3.clear();
            this.categroy_data = null;
        }
    }

    public void clearAccountData() {
        List<GoodsDataModel> list = this.account_data;
        if (list != null) {
            list.clear();
        }
        this.homePageView.setNumAndPrice(0, "0.0");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void insertSql(ContentValues values) {
        DataSql dataSql = new DataSql(this.context);
        dataSql.insertGoodsSql(values);
        dataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void get_GoodsData_Data(List<GoodsDataModel> list) {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.get_GoodsData_Data(list);
        installDataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void get_GoodsData_Data(int box_id, List<GoodsDataModel> list) throws NumberFormatException {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.get_GoodsData_Data(box_id, list);
        installDataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void get_GoodsData_Data(String category_id, List<GoodsDataModel> list) throws NumberFormatException {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.getSmallHomeDat(category_id, list);
        installDataSql.Close();
    }

    private void get_GoodsData_Data(int s_boxid, String category_id, List<GoodsDataModel> list) throws NumberFormatException {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.getSmallHomeDat(s_boxid, category_id, list);
        installDataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }

    public void showOrderCancelView(final int pos) throws NumberFormatException {
        if (this.goods_data.size() <= pos) {
            return;
        }
        int status = this.goods_data.get(pos).getStatus();
        this.goods_data.get(pos).getStock();
        if (status != 1) {
            showToast("Cargo way suspended");
            return;
        }
        boolean isHaveGone = this.goods_data.get(pos).isHaveGone();
        if (isHaveGone) {
            showToast("Has gone");
            return;
        }
        ConfigUtil.is_cart = 0;
        List<GoodsDataModel> list = this.account_data;
        if (list != null) {
            list.clear();
        } else {
            this.account_data = new ArrayList();
        }
        GoodsDataModel goodsDataModel = new GoodsDataModel();
        goodsDataModel.setId(this.goods_data.get(pos).getId());
        goodsDataModel.setGoods_id(this.goods_data.get(pos).getGoods_id());
        goodsDataModel.setStatus(status);
        String show_price = this.goods_data.get(pos).getSell_price();
        goodsDataModel.setSell_price(show_price);
        try {
            double price = Double.parseDouble(show_price);
            if (price > 500.0d) {
                show_price = ((int) price) + "";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        goodsDataModel.setDisplay_price(show_price);
        goodsDataModel.setStock(this.goods_data.get(pos).getStock());
        goodsDataModel.setVolume(this.goods_data.get(pos).getVolume());
        goodsDataModel.setCode(this.goods_data.get(pos).getCode());
        goodsDataModel.setDisplay_code(this.goods_data.get(pos).getDisplay_code());
        goodsDataModel.setGoods_name(this.goods_data.get(pos).getGoods_name());
        goodsDataModel.setMarket_price(this.goods_data.get(pos).getMarket_price());
        goodsDataModel.setImage_name(this.goods_data.get(pos).getImage_name());
        goodsDataModel.setGoods_num(1);
        goodsDataModel.setSelect(1);
        goodsDataModel.setBox_id(this.goods_data.get(pos).getBox_id());
        goodsDataModel.setXn(this.goods_data.get(pos).getXn());
        goodsDataModel.setYn(this.goods_data.get(pos).getYn());
        goodsDataModel.setCategory_id(this.goods_data.get(pos).getCategory_id());
        goodsDataModel.setGoods_unit_name(this.goods_data.get(pos).getGoods_unit_name());
        goodsDataModel.setImage_url(this.goods_data.get(pos).getImage_url());
        this.account_data.add(goodsDataModel);
        String price2 = DataUtil.getTotalPrice(this.account_data);
        int num = DataUtil.getTotalNum(this.account_data);
        this.homePageView.goToAccount();
        this.homePageView.showOrderCancelView(this.account_data, num, price2, 0);
    }

    public void showCart() {
        List<GoodsDataModel> list = this.account_data;
        if (list == null) {
            return;
        }
        if (list.size() < 1) {
            hideHomeCart();
        } else {
            showHomeCart();
        }
    }

    private void hideHomeCart() {
        this.homePageView.hideCart();
    }

    private void showHomeCart() {
        this.homePageView.showCart();
    }

    @Override // en.openvem.standardv2.module.interfase.SmallShopingInterfase
    public void add(int pos, View view, Uri uri) throws NumberFormatException {
        if (this.goods_data.size() <= pos) {
            return;
        }
        int status = this.goods_data.get(pos).getStatus();
        int stock = this.goods_data.get(pos).getStock();
        Log.e(this.TAG, "stock:" + stock);
        if (status != 1) {
            showToast("Cargo way suspended");
            return;
        }
        boolean isHaveGone = this.goods_data.get(pos).isHaveGone();
        if (isHaveGone) {
            showToast("Has gone");
            return;
        }
        List<GoodsDataModel> list = this.account_data;
        if (list != null) {
            list.clear();
        } else {
            this.account_data = new ArrayList();
        }
        ConfigUtil.is_cart = 0;
        GoodsDataModel goodsDataModel = new GoodsDataModel();
        goodsDataModel.setId(this.goods_data.get(pos).getId());
        goodsDataModel.setGoods_id(this.goods_data.get(pos).getGoods_id());
        goodsDataModel.setStatus(status);
        String show_price = this.goods_data.get(pos).getSell_price();
        goodsDataModel.setSell_price(show_price);
        try {
            double price = Double.parseDouble(show_price);
            if (price > 500.0d) {
                show_price = ((int) price) + "";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        goodsDataModel.setDisplay_price(show_price);
        goodsDataModel.setStock(this.goods_data.get(pos).getStock());
        goodsDataModel.setVolume(this.goods_data.get(pos).getVolume());
        goodsDataModel.setCode(this.goods_data.get(pos).getCode());
        goodsDataModel.setDisplay_code(this.goods_data.get(pos).getDisplay_code());
        goodsDataModel.setGoods_name(this.goods_data.get(pos).getGoods_name());
        goodsDataModel.setMarket_price(this.goods_data.get(pos).getMarket_price());
        goodsDataModel.setImage_name(this.goods_data.get(pos).getImage_name());
        goodsDataModel.setGoods_num(1);
        goodsDataModel.setSelect(1);
        goodsDataModel.setXn(this.goods_data.get(pos).getXn());
        goodsDataModel.setYn(this.goods_data.get(pos).getYn());
        goodsDataModel.setBox_id(this.goods_data.get(pos).getBox_id());
        goodsDataModel.setCategory_id(this.goods_data.get(pos).getCategory_id());
        goodsDataModel.setGoods_unit_name(this.goods_data.get(pos).getGoods_unit_name());
        goodsDataModel.setImage_url(this.goods_data.get(pos).getImage_url());
        this.account_data.add(goodsDataModel);
        String totalprice = DataUtil.getTotalPrice(this.account_data);
        this.homePageView.setNumAndPrice(1, totalprice);
        this.homePageView.showWaimaoBuyDialog(pos, this.goods_data, this.account_data);
    }

    @Override // en.openvem.standardv2.module.interfase.SmallShopingInterfase
    public void addWaiMao(int pos, View view) {
        int status = this.goods_data.get(pos).getStatus();
        String code = this.goods_data.get(pos).getDisplay_code();
        int stock = this.goods_data.get(pos).getStock();
        String http_image_url = this.goods_data.get(pos).getImage_url();
        Uri uri = Uri.parse(http_image_url);
        if (DataUtil.getTotalAllNum(this.account_data) > 2) {
            showToast("Add a maximum of 3 items to the shopping cart");
            return;
        }
        if (status != 1) {
            showToast("Cargo way suspended");
            return;
        }
        boolean isHaveGone = this.goods_data.get(pos).isHaveGone();
        if (isHaveGone) {
            showToast("Has gone");
            return;
        }
        for (int i = 0; i < this.account_data.size(); i++) {
            String data_code = this.account_data.get(i).getDisplay_code();
            if (code.equals(data_code)) {
                int goods_num = this.account_data.get(i).getGoods_num();
                if (goods_num >= stock) {
                    showToast("Add no more items than you have in stock");
                    return;
                }
                this.account_data.get(i).setGoods_num(goods_num + 1);
                int totalnum = DataUtil.getTotalNum(this.account_data);
                String totalprice = DataUtil.getTotalPrice(this.account_data);
                this.homePageView.setNumAndPrice(totalnum, totalprice);
                this.homePageView.addAction(view, uri);
                return;
            }
        }
        GoodsDataModel goodsDataModel = new GoodsDataModel();
        goodsDataModel.setId(this.goods_data.get(pos).getId());
        goodsDataModel.setGoods_id(this.goods_data.get(pos).getGoods_id());
        goodsDataModel.setStatus(status);
        String show_price = this.goods_data.get(pos).getSell_price();
        goodsDataModel.setSell_price(show_price);
        goodsDataModel.setStock(this.goods_data.get(pos).getStock());
        goodsDataModel.setVolume(this.goods_data.get(pos).getVolume());
        goodsDataModel.setCode(this.goods_data.get(pos).getCode());
        goodsDataModel.setDisplay_code(this.goods_data.get(pos).getDisplay_code());
        goodsDataModel.setGoods_name(this.goods_data.get(pos).getGoods_name());
        goodsDataModel.setMarket_price(this.goods_data.get(pos).getMarket_price());
        try {
            double price = Double.parseDouble(show_price);
            if (price > 500.0d) {
                show_price = ((int) price) + "";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        goodsDataModel.setDisplay_price(show_price);
        goodsDataModel.setImage_name(this.goods_data.get(pos).getImage_name());
        goodsDataModel.setGoods_num(1);
        goodsDataModel.setSelect(1);
        goodsDataModel.setBox_id(this.goods_data.get(pos).getBox_id());
        goodsDataModel.setXn(this.goods_data.get(pos).getXn());
        goodsDataModel.setYn(this.goods_data.get(pos).getYn());
        goodsDataModel.setCategory_id(this.goods_data.get(pos).getCategory_id());
        goodsDataModel.setGoods_unit_name(this.goods_data.get(pos).getGoods_unit_name());
        goodsDataModel.setImage_url(this.goods_data.get(pos).getImage_url());
        goodsDataModel.setDisplay_code(this.goods_data.get(pos).getDisplay_code());
        this.account_data.add(goodsDataModel);
        int totalnum2 = DataUtil.getTotalNum(this.account_data);
        String totalprice2 = DataUtil.getTotalPrice(this.account_data);
        this.homePageView.setNumAndPrice(totalnum2, totalprice2);
        this.homePageView.addAction(view, uri);
        showCart();
    }

    public void showBuyDialog(int postion) {
        Context context = this.context;
        if (context instanceof WaimaoMainActivity) {
            DataSql dataSql = new DataSql(context);
            try {
                String close_commodity_music_status = dataSql.getConfigValue(ConfigUtil.CLOSE_COMMODITY_MUSIC, ConfigData.CONFIG_FALSE);
                dataSql.Close();
                if (close_commodity_music_status.equals(ConfigData.CONFIG_TRUE)) {
                    ((WaimaoMainActivity) this.context).playMusic("vendingvoice1.mp3");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (postion < this.goods_data.size()) {
            SmallShopingCallBack.add(postion, null, null);
        } else {
            showToast("Buy error.");
        }
    }

    @Override // en.openvem.standardv2.module.interfase.SmallShopingInterfase
    public int gotoAccount() throws NumberFormatException {
        int num = DataUtil.getTotalNum(this.account_data);
        Log.e(this.TAG, num + "data:" + this.account_data.toString());
        if (num < 1) {
            showToast("There is no goods");
        } else {
            ConfigUtil.is_cart = 1;
            this.homePageView.removeData();
            this.homePageView.goToAccount();
            String price = DataUtil.getTotalPrice(this.account_data);
            this.homePageView.showOrderCancelView(this.account_data, num, price, 1);
        }
        return num;
    }

    @Override // en.openvem.standardv2.module.interfase.SmallShopingInterfase
    public int gotoWaiMaoAccount() {
        int num = DataUtil.getTotalAllNum(this.account_data);
        Log.e(this.TAG, num + "data:" + this.account_data.toString());
        if (num < 1) {
            showToast("There is no goods");
        }
        return num;
    }

    @Override // en.openvem.standardv2.module.interfase.SmallShopingInterfase
    public void shoppingDialogCancel() {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.8
            @Override // java.lang.Runnable
            public void run() throws NumberFormatException {
                int totalnum = DataUtil.getTotalNum(WaimaoHomePresenter.this.account_data);
                String totalprice = DataUtil.getTotalPrice(WaimaoHomePresenter.this.context, (List<GoodsDataModel>) WaimaoHomePresenter.this.account_data);
                WaimaoHomePresenter.this.homePageView.setNumAndPrice(totalnum, totalprice);
                WaimaoHomePresenter.this.showCart();
            }
        });
    }

    public void openShoppingCallBack(boolean status) {
        if (status) {
            SmallShopingCallBack.setCallBack(this);
        } else {
            SmallShopingCallBack.setCallBack(null);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:5:0x0032  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void mqttUpdate(java.lang.String r18, java.lang.String r19) {
        /*
            Method dump skipped, instructions count: 450
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.mqttUpdate(java.lang.String, java.lang.String):void");
    }

    private void uploadQinniuFile(String token) {
        if (TextUtils.isEmpty(token)) {
            return;
        }
        UploadManager uploadManager = new UploadManager();
        String data = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.ERROR + "android.log";
        String key = TimeUtil.getYear() + MqttTopic.TOPIC_LEVEL_SEPARATOR + TimeUtil.getMonth() + MqttTopic.TOPIC_LEVEL_SEPARATOR + TimeUtil.getDate() + "/log_android_" + TimeUtil.getTimeString() + "_" + ConfigUtil.api_machine_no + ".log";
        uploadManager.put(data, key, token, new UpCompletionHandler() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.9
            @Override // com.qiniu.android.storage.UpCompletionHandler
            public void complete(String key2, ResponseInfo info, JSONObject res) {
                if (info.isOK()) {
                    Log.i("qiniu", "Upload Success");
                } else {
                    Log.i("qiniu", "Upload Fail");
                }
                Log.i("qiniu", key2 + ",\r\n " + info + ",\r\n " + res);
            }
        }, (UploadOptions) null);
    }

    private void startMethodTimer() {
        Random time = new Random();
        int i = time.nextInt(30000);
        Timer timer = this.method_timer;
        if (timer != null) {
            timer.cancel();
            this.method_timer = null;
        }
        Timer timer2 = new Timer();
        this.method_timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.10
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        WaimaoHomePresenter.this.getGoodsData();
                        if (WaimaoHomePresenter.this.method_timer != null) {
                            WaimaoHomePresenter.this.method_timer.cancel();
                            WaimaoHomePresenter.this.method_timer = null;
                        }
                    }
                });
            }
        }, i);
    }

    private void startGetTimer() {
        Timer timer = this.timer_60;
        if (timer != null) {
            timer.cancel();
            this.timer_60 = null;
        }
        Timer timer2 = new Timer();
        this.timer_60 = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.11
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.11.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if ((WaimaoHomePresenter.this.context instanceof WaimaoMainActivity) && ((WaimaoMainActivity) WaimaoHomePresenter.this.context).isStanby) {
                            WaimaoHomePresenter.this.getGoodsData();
                        }
                    }
                });
            }
        }, 1000L, 14400000L);
    }

    public void getSQLMachineNo(final String machine_no) {
        if (!TextUtils.isEmpty(machine_no)) {
            OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_INFO_MACHINE_NO + machine_no, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.12
                @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                public void onResponse(JSONObject jsonObject) throws JSONException {
                    String str;
                    try {
                        int code = jsonObject.getInt("code");
                        jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                        Log.e(WaimaoHomePresenter.this.TAG, jsonObject.toString());
                        if (code == 1) {
                            String machine_name = jsonObject.getJSONObject("data").getString("machine_name");
                            String machine_no2 = jsonObject.getJSONObject("data").getString(InstallData.MACHINENO);
                            String phone = jsonObject.getJSONObject("data").getString(SystemData.SYSTEM_PHONE);
                            int shop_id = jsonObject.getJSONObject("data").getInt("shop_id");
                            String currency = jsonObject.getJSONObject("data").getString("currency");
                            String logo = jsonObject.getJSONObject("data").getString(ConfigUtil.SQL_LOGO);
                            ConfigUtil.currency = currency + " ";
                            DataSql d = new DataSql(WaimaoHomePresenter.this.context);
                            d.saveConfigValue("currency", currency);
                            d.saveConfigValue(ConfigUtil.SQL_LOGO, logo);
                            d.Close();
                            ContentValues values = new ContentValues();
                            ConfigUtil.api_machine_no = machine_no2;
                            if (machine_name.length() > 8) {
                                str = machine_name.substring(0, 8) + "...";
                            } else {
                                str = machine_name;
                            }
                            ConfigUtil.machine_name = str;
                            ConfigUtil.intsallId = shop_id;
                            values.put(InstallData.INSTALLNAME, machine_name);
                            values.put(InstallData.MACHINENO, machine_no2);
                            values.put(InstallData.INSTALLID, Integer.valueOf(shop_id));
                            WaimaoHomePresenter.this.saveSql(values);
                            WaimaoHomePresenter.this.saveSqlSystem_Phone(phone);
                            Log.i(WaimaoHomePresenter.this.TAG, "shop_id:" + ConfigUtil.intsallId);
                            if (WaimaoHomePresenter.this.context instanceof WaimaoMainActivity) {
                                InfoModel infoModel = new InfoModel();
                                infoModel.setMachine_name(machine_name);
                                infoModel.setCurrency(currency);
                                infoModel.setLogo(logo);
                                ((WaimaoMainActivity) WaimaoHomePresenter.this.context).setMachineName(infoModel);
                            }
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
        getGoodsData();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int saveSqlSystem_Phone(String phone) {
        ContentValues values = new ContentValues();
        values.put(SystemData.SYSTEM_PHONE, phone);
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_SYSTEM, values, "id=1", null);
        db.close();
        if (status != 0) {
            ConfigUtil.system_phone = phone;
        }
        return status;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSql(ContentValues values) {
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        db.update(DataSQLiteHelper.TB_NAME_INSTALL, values, "id=1", null);
        db.close();
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void update(String code, int code_status) {
        if (this.goods_data == null) {
            return;
        }
        for (int i = 0; i < this.goods_data.size(); i++) {
            String goods_code = this.goods_data.get(i).getCode();
            if (goods_code.equals(code)) {
                this.goods_data.get(i).setStatus(code_status);
            }
        }
        this.homePageView.notifyChanged();
        Log.i(this.TAG, "update");
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void updateStock(JSONArray code_stock) throws JSONException {
        try {
            Log.i(this.TAG, "updateStock==start");
            if (this.goods_data == null) {
                return;
            }
            for (int i = 0; i < this.goods_data.size(); i++) {
                String goods_code = this.goods_data.get(i).getCode();
                int box_id = this.goods_data.get(i).getBox_id();
                this.goods_data.get(i).getYn();
                for (int j = 0; j < code_stock.length(); j++) {
                    JSONObject temp = (JSONObject) code_stock.get(j);
                    String code = temp.getString("code");
                    int stock = temp.getInt(GoodsData.STOCK);
                    int bocx_id = temp.getInt(GoodsData.BOX_ID);
                    if (goods_code.equals(code) && box_id == bocx_id) {
                        this.goods_data.get(i).setStock(stock);
                        DataUtil.updateStock(this.context, bocx_id, code, stock);
                        Log.e(this.TAG, "i=" + i);
                    }
                    Log.e(this.TAG, "box_id=" + box_id + ",stock=" + stock + ",bocx_id=" + bocx_id + ",goods_code=" + goods_code + ",code=" + code);
                }
            }
            new Thread(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.13
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        DataSql dataSql = new DataSql(WaimaoHomePresenter.this.context);
                        dataSql.isHaveGoneNoDb(WaimaoHomePresenter.this.goods_data);
                        dataSql.Close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    WaimaoHomePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.13.1
                        @Override // java.lang.Runnable
                        public void run() {
                            WaimaoHomePresenter.this.homePageView.notifyChanged();
                        }
                    });
                }
            }).start();
            Log.i(this.TAG, "updateStock==end");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void update() {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter.14
            @Override // java.lang.Runnable
            public void run() {
                WaimaoHomePresenter.this.getGoodsData();
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void postTem(String tem, String hum) {
    }
}
