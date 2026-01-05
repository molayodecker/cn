package en.openvem.standardv2.presenter;

import android.content.ContentValues;
import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.luoxudong.app.threadpool.ThreadTaskObject;
import com.shuyu.gsyvideoplayer.GSYVideoManager;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase;
import en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.HomeBigView;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class HomeBigPresenter implements GoodsDataUpdateInterfase {
    private Context context;
    private List<String> goodsdata_nomal;
    private HomeBigView homeBigView;
    private Timer method_timer;
    private Timer timer;
    private List<Object> banner_data = new ArrayList();
    private List<GSYVideoModel> myvideoList = new ArrayList();
    private List<GoodsDataModel> goods_data = new ArrayList();
    private List<CategroyDataModel> categroy_data = new ArrayList();
    private int postion = 0;
    private String TAG = getClass().getSimpleName();
    private boolean loading_status = false;
    private Handler handler = new Handler(Looper.myLooper());

    public HomeBigPresenter(HomeBigView homeBigView, Context context) {
        this.homeBigView = homeBigView;
        this.context = context;
    }

    public void getBanner() {
        List<Object> list = this.banner_data;
        if (list == null) {
            return;
        }
        list.add(Integer.valueOf(R.mipmap.home));
        this.homeBigView.initBanner(this.banner_data);
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_BANNER, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(HomeBigPresenter.this.TAG, "getBanner:" + jsonObject.toString());
                    JSONArray data = jsonObject.getJSONArray("data");
                    int size = data.length();
                    if (size < 1) {
                        return;
                    }
                    HomeBigPresenter.this.banner_data.clear();
                    for (int i = 0; i < size; i++) {
                        String image_url = (String) data.get(i);
                        HomeBigPresenter.this.banner_data.add(image_url);
                    }
                    HomeBigPresenter.this.homeBigView.initBanner(HomeBigPresenter.this.banner_data);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:7:0x0035  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void mqttUpdate(java.lang.String r18, java.lang.String r19) {
        /*
            Method dump skipped, instructions count: 302
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.presenter.HomeBigPresenter.mqttUpdate(java.lang.String, java.lang.String):void");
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
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                HomeBigPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomeBigPresenter.this.getGoodsData();
                        if (HomeBigPresenter.this.method_timer != null) {
                            HomeBigPresenter.this.method_timer.cancel();
                            HomeBigPresenter.this.method_timer = null;
                        }
                    }
                });
            }
        }, i);
    }

    public void getSQLMachineNo(final String machine_no) {
        Log.d(this.TAG, "getSQLMachineNo");
        if (!TextUtils.isEmpty(machine_no)) {
            OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_INFO_MACHINE_NO + machine_no, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.3
                @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                public void onResponse(JSONObject jsonObject) throws JSONException {
                    String str;
                    try {
                        int code = jsonObject.getInt("code");
                        jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                        Log.e(HomeBigPresenter.this.TAG, jsonObject.toString());
                        if (code == 1) {
                            String machine_name = jsonObject.getJSONObject("data").getString("machine_name");
                            String machine_no2 = jsonObject.getJSONObject("data").getString(InstallData.MACHINENO);
                            String phone = jsonObject.getJSONObject("data").getString(SystemData.SYSTEM_PHONE);
                            int shop_id = jsonObject.getJSONObject("data").getInt("shop_id");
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
                            HomeBigPresenter.this.saveSql(values);
                            HomeBigPresenter.this.saveSqlSystem_Phone(phone);
                            Log.i(HomeBigPresenter.this.TAG, "shop_id:" + ConfigUtil.intsallId);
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
    public void saveSqlSystem_Phone(String phone) {
        ContentValues values = new ContentValues();
        values.put(SystemData.SYSTEM_PHONE, phone);
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_SYSTEM, values, "id=1", null);
        db.close();
        if (status != 0) {
            Log.i(this.TAG, "saveSqlSystem_Phone:" + status + "phone:" + phone);
            ConfigUtil.system_phone = phone;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSql(ContentValues values) {
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        db.update(DataSQLiteHelper.TB_NAME_INSTALL, values, "id=1", null);
        db.close();
    }

    public void getGoodsData() {
        ((HomeBigActivity) this.context).showDialogLoading("loading");
        this.homeBigView.hideGv();
        OkHttpManager.getInstance().asyncJsonObjectThreadHeaderByUrl(UrlConfig.URL + UrlConfig.GET_GOODS_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                AnonymousClass4 anonymousClass4 = this;
                String str = GoodsData.IMAGENAME;
                String str2 = GoodsData.IMAGEURL;
                String str3 = GoodsData.IS_LIFT_PLATFORM;
                String str4 = GoodsData.VOLUME;
                String str5 = GoodsData.BOX_ID;
                String str6 = GoodsData.FLOOR_TYPE;
                String str7 = GoodsData.ORIGINAL_PRICE;
                String str8 = GoodsData.Yn;
                String str9 = GoodsData.Xn;
                String str10 = GoodsData.SECKILL_PRICE;
                String str11 = GoodsData.IS_SECKILL;
                try {
                    int json_code = jsonObject.getInt("code");
                    String str12 = GoodsData.GOODSUNITNAME;
                    final String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str13 = HomeBigPresenter.this.TAG;
                    String str14 = GoodsData.CATEGORYID;
                    Log.e(str13, jsonObject.toString());
                    String sqlname = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.IMAGE_PATH;
                    DataUtil.deleteDir(sqlname);
                    int json_code2 = json_code;
                    if (json_code2 != 1) {
                        HomeBigPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.4.2
                            @Override // java.lang.Runnable
                            public void run() {
                                HomeBigPresenter.this.showToast(msg);
                                ((HomeBigActivity) HomeBigPresenter.this.context).showDialogLoading(msg);
                            }
                        });
                        return;
                    }
                    JSONArray jsonArray = jsonObject.getJSONArray("data");
                    HomeBigPresenter.this.clearSql();
                    HomeBigPresenter.this.clear();
                    int i = 0;
                    while (true) {
                        int json_code3 = json_code2;
                        int json_code4 = jsonArray.length();
                        if (i < json_code4) {
                            JSONObject temp = (JSONObject) jsonArray.get(i);
                            int id = temp.getInt("id");
                            int goods_id = temp.getInt("goods_id");
                            int status = temp.getInt("status");
                            String original_price = temp.getString(str7);
                            int stock = temp.getInt(GoodsData.STOCK);
                            int volume = temp.getInt(str4);
                            String code = temp.getString("code");
                            String display_code = temp.getString("display_code");
                            String goods_name = temp.getString("goods_name");
                            String market_price = temp.getString(GoodsData.MARKETPRICE);
                            temp.getString(str2);
                            String image_name = temp.getString(str);
                            JSONArray jsonArray2 = jsonArray;
                            String str15 = str14;
                            int category_id = temp.getInt(str15);
                            int i2 = i;
                            String str16 = str12;
                            String goods_unit_name = temp.getString(str16);
                            String str17 = str11;
                            try {
                                int is_seckill = temp.getInt(str17);
                                String str18 = str10;
                                String seckill_price = temp.getString(str18);
                                String str19 = str9;
                                int xn = temp.getInt(str19);
                                String str20 = str8;
                                int yn = temp.getInt(str20);
                                String str21 = str6;
                                int floor_type = temp.getInt(str21);
                                String str22 = str5;
                                int box_id = temp.getInt(str22);
                                ContentValues values = new ContentValues();
                                String str23 = str3;
                                int is_lift_platform = temp.getInt(str23);
                                int is_drop_check = temp.getInt(GoodsData.IS_DROP_CHECK);
                                String str24 = str;
                                String market_price2 = str2;
                                values.put(str23, Integer.valueOf(is_lift_platform));
                                values.put(GoodsData.IS_DROP_CHECK, Integer.valueOf(is_drop_check));
                                String sell_price = is_seckill == 1 ? seckill_price : temp.getString(GoodsData.SHELLPRICE);
                                String http_image_url = temp.getString("http_image_url");
                                values.put("id", Integer.valueOf(id));
                                values.put("goods_id", Integer.valueOf(goods_id));
                                values.put("status", Integer.valueOf(status));
                                values.put(GoodsData.SHELLPRICE, sell_price);
                                values.put(str7, original_price);
                                String str25 = str7;
                                values.put(GoodsData.STOCK, Integer.valueOf(stock));
                                values.put(str4, Integer.valueOf(volume));
                                values.put("code", code);
                                String str26 = str4;
                                values.put(str21, Integer.valueOf(floor_type));
                                values.put("display_code", display_code);
                                values.put("goods_name", goods_name);
                                values.put(GoodsData.MARKETPRICE, market_price);
                                values.put(market_price2, http_image_url);
                                values.put(str24, image_name);
                                values.put(str22, Integer.valueOf(box_id));
                                values.put(str15, Integer.valueOf(category_id));
                                values.put(str16, goods_unit_name);
                                values.put(str17, Integer.valueOf(is_seckill));
                                str11 = str17;
                                values.put(str18, seckill_price);
                                values.put(str19, Integer.valueOf(xn));
                                values.put(str20, Integer.valueOf(yn));
                                anonymousClass4 = this;
                                HomeBigPresenter.this.insertSql(values);
                                i = i2 + 1;
                                json_code2 = json_code3;
                                str7 = str25;
                                str4 = str26;
                                jsonArray = jsonArray2;
                                str6 = str21;
                                str10 = str18;
                                str9 = str19;
                                str8 = str20;
                                str12 = str16;
                                str14 = str15;
                                str3 = str23;
                                str5 = str22;
                                str2 = market_price2;
                                str = str24;
                            } catch (Exception e) {
                                e = e;
                                e.printStackTrace();
                                return;
                            }
                        } else {
                            HomeBigPresenter homeBigPresenter = HomeBigPresenter.this;
                            homeBigPresenter.get_GoodsData_Data(homeBigPresenter.goods_data);
                            final int size = HomeBigPresenter.this.goods_data.size();
                            HomeBigPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.4.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (size > 0) {
                                        HomeBigPresenter.this.homeBigView.initData(HomeBigPresenter.this.goods_data);
                                    }
                                    ((HomeBigActivity) HomeBigPresenter.this.context).dismissDialogLoading();
                                }
                            });
                            HomeBigPresenter.this.getGoods_Categroylist();
                            return;
                        }
                    }
                } catch (Exception e2) {
                    e = e2;
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                HomeBigPresenter.this.resGetData();
                HomeBigPresenter.this.showToast("network timeout");
                ((HomeBigActivity) HomeBigPresenter.this.context).showDialogLoading("network timeout,please check whether the network is connected");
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
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.5
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                HomeBigPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomeBigPresenter.this.getGoodsData();
                    }
                });
            }
        }, 3000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getGoods_Categroylist() {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_GOODS_CATEGORY_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(HomeBigPresenter.this.TAG, jsonObject.toString());
                    if (json_code != 1) {
                        Log.e(HomeBigPresenter.this.TAG, msg);
                        return;
                    }
                    JSONArray jsonArray = jsonObject.getJSONArray("data");
                    if (HomeBigPresenter.this.categroy_data != null) {
                        HomeBigPresenter.this.categroy_data.clear();
                    }
                    HomeBigPresenter.this.postion = 0;
                    CategroyDataModel categroyDataModel = new CategroyDataModel();
                    categroyDataModel.setId(0);
                    categroyDataModel.setCategory_name("all");
                    HomeBigPresenter.this.categroy_data.add(categroyDataModel);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject temp = (JSONObject) jsonArray.get(i);
                        String category_name = temp.getString("category_name");
                        int id = temp.getInt("id");
                        CategroyDataModel categroyDataModel2 = new CategroyDataModel();
                        categroyDataModel2.setId(id);
                        categroyDataModel2.setCategory_name(category_name);
                        HomeBigPresenter.this.categroy_data.add(categroyDataModel2);
                    }
                    HomeBigPresenter.this.homeBigView.initListData(HomeBigPresenter.this.categroy_data);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public void notice() {
        this.homeBigView.hideGv();
        new ThreadTaskObject() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.7
            @Override // java.lang.Runnable
            public void run() throws NumberFormatException {
                if (HomeBigPresenter.this.postion >= HomeBigPresenter.this.categroy_data.size()) {
                    return;
                }
                int category_id = ((CategroyDataModel) HomeBigPresenter.this.categroy_data.get(HomeBigPresenter.this.postion)).getId();
                HomeBigPresenter.this.clear();
                if (category_id == 0) {
                    HomeBigPresenter homeBigPresenter = HomeBigPresenter.this;
                    homeBigPresenter.get_GoodsData_Data(homeBigPresenter.goods_data);
                } else {
                    HomeBigPresenter.this.get_GoodsData_Data(category_id + "", HomeBigPresenter.this.goods_data);
                }
                HomeBigPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomeBigPresenter.this.homeBigView.notifyChanged();
                    }
                });
            }
        }.start();
    }

    public void onClick_Category(final int pos) {
        if (pos == this.postion || this.loading_status) {
            return;
        }
        this.loading_status = true;
        this.homeBigView.hideGv();
        new ThreadTaskObject() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.8
            @Override // java.lang.Runnable
            public void run() throws NumberFormatException {
                int category_id = ((CategroyDataModel) HomeBigPresenter.this.categroy_data.get(pos)).getId();
                HomeBigPresenter.this.clear();
                if (category_id == 0) {
                    HomeBigPresenter homeBigPresenter = HomeBigPresenter.this;
                    homeBigPresenter.get_GoodsData_Data(homeBigPresenter.goods_data);
                } else {
                    HomeBigPresenter.this.get_GoodsData_Data(category_id + "", HomeBigPresenter.this.goods_data);
                }
                HomeBigPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.8.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomeBigPresenter.this.homeBigView.notifyChanged();
                        HomeBigPresenter.this.postion = pos;
                        HomeBigPresenter.this.loading_status = false;
                    }
                });
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearSql() throws SQLException {
        DataSql dataSql = new DataSql(this.context);
        dataSql.clearGoodsSql();
        dataSql.Close();
    }

    public void clear() {
        List<GoodsDataModel> list = this.goods_data;
        if (list != null) {
            list.clear();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void get_GoodsData_Data(String category_id, List<GoodsDataModel> list) throws NumberFormatException {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.getSmallHomeDat(category_id, list);
        installDataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void get_GoodsData_Data(List<GoodsDataModel> list) throws NumberFormatException {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.get_GoodsData_Data(list);
        installDataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void insertSql(ContentValues values) {
        DataSql dataSql = new DataSql(this.context);
        dataSql.insertGoodsSql(values);
        dataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }

    public void startDetailPlayer() {
        GSYVideoManager.releaseAllVideos();
        new ThreadTaskObject() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.9
            @Override // java.lang.Runnable
            public void run() {
                if (HomeBigPresenter.this.myvideoList == null) {
                    return;
                }
                HomeBigPresenter.this.myvideoList.clear();
                String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.MOVE;
                final File appDir = new File(move);
                if (appDir.exists()) {
                    Log.e(HomeBigPresenter.this.TAG, appDir + "================ddd:::");
                } else {
                    appDir.mkdirs();
                    Log.e(HomeBigPresenter.this.TAG, appDir + "ddd:::");
                }
                HomeBigPresenter homeBigPresenter = HomeBigPresenter.this;
                homeBigPresenter.myvideoList = DataUtil.getGSYVideoFile(homeBigPresenter.myvideoList, appDir);
                HomeBigPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.9.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (HomeBigPresenter.this.myvideoList.size() > 0) {
                            HomeBigPresenter.this.homeBigView.startDetailPlayer(HomeBigPresenter.this.myvideoList, appDir);
                            HomeBigPresenter.this.homeBigView.dismissFlipper();
                        } else {
                            HomeBigPresenter.this.homeBigView.showFlipper();
                            HomeBigPresenter.this.homeBigView.hidePlayer();
                        }
                    }
                });
            }
        }.start();
    }

    public void showPayDialog(int pos) {
        if (pos < this.goods_data.size()) {
            int status = this.goods_data.get(pos).getStatus();
            int stock = this.goods_data.get(pos).getStock();
            if (status == 1) {
                if (stock < 1) {
                    ToastUtil.showToast(this.context, "Insufficient inventory");
                    return;
                } else {
                    this.homeBigView.showPayDialog(this.goods_data, pos);
                    return;
                }
            }
            ToastUtil.showToast(this.context, "Aisle fault");
        }
    }

    public void showLuckyDialog() {
        if (this.goods_data == null) {
            return;
        }
        List<String> list = this.goodsdata_nomal;
        if (list == null) {
            this.goodsdata_nomal = new ArrayList();
        } else {
            list.clear();
        }
        for (int i = 0; i < this.goods_data.size(); i++) {
            int status = this.goods_data.get(i).getStatus();
            int stock = this.goods_data.get(i).getStock();
            if (status == 1 && stock > 0) {
                this.goodsdata_nomal.add(this.goods_data.get(i).getCode());
            }
        }
        if (this.goodsdata_nomal.size() < 1) {
            showToast("dear!no normal use of goods!");
        } else {
            this.homeBigView.showLuckyDialog(this.goodsdata_nomal, this.goods_data);
        }
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void update(String code, int code_status) {
        Log.i(this.TAG, "notifyGridViewData==update" + code);
        if (this.goods_data == null) {
            return;
        }
        for (int i = 0; i < this.goods_data.size(); i++) {
            String goods_code = this.goods_data.get(i).getCode();
            if (goods_code.equals(code)) {
                this.goods_data.get(i).setStatus(code_status);
            }
        }
        Log.i(this.TAG, "notifyGridViewData==update");
        this.homeBigView.notifyChanged();
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void update() {
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void postTem(final String tem, final String hum) {
        final String o_tem = tem + "°C";
        final String o_hum = hum + "%";
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.HomeBigPresenter.10
            @Override // java.lang.Runnable
            public void run() {
                HomeBigPresenter.this.homeBigView.setTem(o_tem, o_hum);
            }
        });
    }

    public void setGoodsCallBack(boolean status) {
        if (status) {
            GoodsDataUpdataCallBack.setCallBack(this);
        } else {
            GoodsDataUpdataCallBack.setCallBack(null);
        }
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void updateStock(JSONArray code_stock) throws JSONException {
        try {
            if (this.goods_data == null) {
                return;
            }
            for (int i = 0; i < this.goods_data.size(); i++) {
                String goods_code = this.goods_data.get(i).getCode();
                int box_id = this.goods_data.get(i).getBox_id();
                for (int j = 0; j < code_stock.length(); j++) {
                    JSONObject temp = (JSONObject) code_stock.get(j);
                    String code = temp.getString("code");
                    int boxId = temp.getInt(GoodsData.BOX_ID);
                    int stock = temp.getInt(GoodsData.STOCK);
                    if (goods_code.equals(code) && box_id == boxId) {
                        this.goods_data.get(i).setStock(stock);
                        DataUtil.updateStock(this.context, boxId, code, stock);
                    }
                }
            }
            Log.i(this.TAG, "notifyGridViewData==update");
            this.homeBigView.notifyChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
