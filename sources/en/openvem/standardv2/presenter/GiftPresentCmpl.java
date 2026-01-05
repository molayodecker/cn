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
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.dialog.ZProgressHUD;
import en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.GiftView;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class GiftPresentCmpl implements GoodsDataUpdateInterfase {
    private Context context;
    private GiftView giftView;
    private List<String> goodsdata_nomal;
    private Handler handler;
    private Map<String, Object> map;
    private Timer method_timer;
    private int pos;
    private Timer timer;
    private String TAG = getClass().getSimpleName();
    private boolean initDataStatus = false;
    private List<Object> banner_data = new ArrayList();
    private Thread thread = null;
    private List<GoodsDataModel> goodsdata = new ArrayList();
    private boolean update_goods_status = false;

    public GiftPresentCmpl(Context context, GiftView giftView) {
        this.handler = null;
        this.giftView = giftView;
        this.context = context;
        this.handler = new Handler(Looper.myLooper());
        GoodsDataUpdataCallBack.setCallBack(this);
    }

    public void getGoodsData() {
        showLoading("loading");
        this.giftView.hideGridView();
        OkHttpManager.getInstance().asyncJsonObjectThreadHeaderByUrl(UrlConfig.URL + UrlConfig.GET_GOODS_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                String str = GoodsData.IMAGENAME;
                String str2 = GoodsData.FLOOR_TYPE;
                String str3 = GoodsData.ORIGINAL_PRICE;
                String str4 = GoodsData.Yn;
                String str5 = GoodsData.Xn;
                String str6 = GoodsData.SECKILL_PRICE;
                String str7 = GoodsData.IS_SECKILL;
                try {
                    int json_code = jsonObject.getInt("code");
                    String str8 = GoodsData.GOODSUNITNAME;
                    final String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str9 = GiftPresentCmpl.this.TAG;
                    String str10 = GoodsData.CATEGORYID;
                    Log.e(str9, jsonObject.toString());
                    String sqlname = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.IMAGE_PATH;
                    DataUtil.deleteDir(sqlname);
                    if (json_code != 1) {
                        GiftPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.1.3
                            @Override // java.lang.Runnable
                            public void run() {
                                GiftPresentCmpl.this.showToast(msg);
                                GiftPresentCmpl.this.update_goods_status = false;
                            }
                        });
                        return;
                    }
                    JSONArray jsonArray = jsonObject.getJSONArray("data");
                    GiftPresentCmpl.this.clearSql();
                    GiftPresentCmpl.this.clear();
                    if (jsonArray.length() < 1) {
                        GiftPresentCmpl giftPresentCmpl = GiftPresentCmpl.this;
                        giftPresentCmpl.get_GoodsData_Data(giftPresentCmpl.goodsdata);
                        GiftPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                GiftPresentCmpl.this.giftView.initGridViewData(GiftPresentCmpl.this.goodsdata);
                                GiftPresentCmpl.this.dMissLoading();
                                GiftPresentCmpl.this.initDataStatus = true;
                            }
                        });
                    }
                    int i = 0;
                    while (i < jsonArray.length()) {
                        JSONObject temp = (JSONObject) jsonArray.get(i);
                        int id = temp.getInt("id");
                        int goods_id = temp.getInt("goods_id");
                        int status = temp.getInt("status");
                        String original_price = temp.getString(str3);
                        int stock = temp.getInt(GoodsData.STOCK);
                        int volume = temp.getInt(GoodsData.VOLUME);
                        String code = temp.getString("code");
                        String display_code = temp.getString("display_code");
                        String goods_name = temp.getString("goods_name");
                        String market_price = temp.getString(GoodsData.MARKETPRICE);
                        temp.getString(GoodsData.IMAGEURL);
                        JSONArray jsonArray2 = jsonArray;
                        String http_image_url = temp.getString("http_image_url");
                        String image_name = temp.getString(str);
                        int i2 = i;
                        String str11 = str10;
                        int category_id = temp.getInt(str11);
                        String str12 = str8;
                        try {
                            String goods_unit_name = temp.getString(str12);
                            String str13 = str7;
                            int is_seckill = temp.getInt(str13);
                            String str14 = str6;
                            String seckill_price = temp.getString(str14);
                            String str15 = str5;
                            int xn = temp.getInt(str15);
                            String str16 = str4;
                            int yn = temp.getInt(str16);
                            String str17 = str2;
                            int floor_type = temp.getInt(str17);
                            String str18 = str;
                            String sell_price = is_seckill == 1 ? seckill_price : temp.getString(GoodsData.SHELLPRICE);
                            ContentValues values = new ContentValues();
                            values.put("id", Integer.valueOf(id));
                            values.put("goods_id", Integer.valueOf(goods_id));
                            values.put("status", Integer.valueOf(status));
                            values.put(str17, Integer.valueOf(floor_type));
                            values.put(GoodsData.SHELLPRICE, sell_price);
                            values.put(str3, original_price);
                            String str19 = str3;
                            values.put(GoodsData.STOCK, Integer.valueOf(stock));
                            values.put(GoodsData.VOLUME, Integer.valueOf(volume));
                            values.put("code", code);
                            values.put("display_code", display_code);
                            values.put("goods_name", goods_name);
                            values.put(GoodsData.MARKETPRICE, market_price);
                            values.put(GoodsData.IMAGEURL, http_image_url);
                            values.put(str18, image_name);
                            values.put(str11, Integer.valueOf(category_id));
                            values.put(str12, goods_unit_name);
                            values.put(str13, Integer.valueOf(is_seckill));
                            str7 = str13;
                            values.put(str14, seckill_price);
                            values.put(str15, Integer.valueOf(xn));
                            values.put(str16, Integer.valueOf(yn));
                            GiftPresentCmpl.this.insertSql(values);
                            GiftPresentCmpl giftPresentCmpl2 = GiftPresentCmpl.this;
                            giftPresentCmpl2.get_GoodsData_Data(giftPresentCmpl2.goodsdata);
                            GiftPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.1.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    GiftPresentCmpl.this.giftView.initGridViewData(GiftPresentCmpl.this.goodsdata);
                                    GiftPresentCmpl.this.dMissLoading();
                                    GiftPresentCmpl.this.initDataStatus = true;
                                    GiftPresentCmpl.this.update_goods_status = false;
                                }
                            });
                            i = i2 + 1;
                            str3 = str19;
                            jsonArray = jsonArray2;
                            str2 = str17;
                            str8 = str12;
                            str6 = str14;
                            str5 = str15;
                            str4 = str16;
                            str10 = str11;
                            str = str18;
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
                GiftPresentCmpl.this.resGetData();
                GiftPresentCmpl.this.update_goods_status = false;
                GiftPresentCmpl.this.showToast("network timeout");
                GiftPresentCmpl.this.showLoading("network timeout");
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
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                GiftPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        GiftPresentCmpl.this.getGoodsData();
                    }
                });
            }
        }, 3000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dMissLoading() {
        ZProgressHUD.getInstance(this.context).dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLoading(String msg) {
        ZProgressHUD.getInstance(this.context).setMessage(msg);
        ZProgressHUD.getInstance(this.context).setSpinnerType(0);
        ZProgressHUD.getInstance(this.context).setCancelable(false);
        ZProgressHUD.getInstance(this.context).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<GoodsDataModel> get_GoodsData_Data(List<GoodsDataModel> list) throws NumberFormatException {
        DataSql installDataSql = new DataSql(this.context);
        List<GoodsDataModel> list2 = installDataSql.get_GoodsData_Data(list);
        installDataSql.Close();
        return list2;
    }

    public void clear() {
        List<GoodsDataModel> list = this.goodsdata;
        if (list != null) {
            list.clear();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearSql() throws SQLException {
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        db.execSQL("DELETE FROM goods_data");
        db.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void insertSql(ContentValues values) {
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        db.insert(DataSQLiteHelper.TB_NAME_GOODSDATA, null, values);
        db.close();
    }

    public void updateGoodsData() {
        if (!this.initDataStatus) {
            return;
        }
        showLoading("loading");
        this.giftView.hideGridView();
        Thread thread = new Thread(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.3
            @Override // java.lang.Runnable
            public void run() {
                GiftPresentCmpl.this.clear();
                GiftPresentCmpl giftPresentCmpl = GiftPresentCmpl.this;
                giftPresentCmpl.goodsdata = giftPresentCmpl.get_GoodsData_Data(giftPresentCmpl.goodsdata);
                GiftPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        GiftPresentCmpl.this.dMissLoading();
                        GiftPresentCmpl.this.giftView.initGridViewData(GiftPresentCmpl.this.goodsdata);
                    }
                });
            }
        });
        this.thread = thread;
        thread.start();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Removed duplicated region for block: B:5:0x001f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void upDataGoods(java.lang.String r29, java.lang.String r30) {
        /*
            Method dump skipped, instructions count: 566
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.presenter.GiftPresentCmpl.upDataGoods(java.lang.String, java.lang.String):void");
    }

    private void getMachineNo(final String machine_no) {
        if (!TextUtils.isEmpty(machine_no)) {
            OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_INFO_MACHINE_NO + machine_no, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.5
                @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                public void onResponse(JSONObject jsonObject) throws JSONException {
                    String str;
                    try {
                        int code = jsonObject.getInt("code");
                        jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                        Log.e(GiftPresentCmpl.this.TAG, jsonObject.toString());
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
                            GiftPresentCmpl.this.saveSql(values);
                            GiftPresentCmpl.this.saveSqlSystem_Phone(phone);
                            Log.i(GiftPresentCmpl.this.TAG, "shop_id:" + ConfigUtil.intsallId);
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
    }

    public void getSQLMachineNo(final String machine_no) {
        getMachineNo(machine_no);
        getGoodsData();
        getBanner();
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

    private void startMethodTimer() {
        Random time = new Random();
        int i = time.nextInt(ConfigUtil.age_delay_time);
        Timer timer = this.method_timer;
        if (timer != null) {
            timer.cancel();
            this.method_timer = null;
        }
        Timer timer2 = new Timer();
        this.method_timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.6
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                GiftPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.6.1
                    @Override // java.lang.Runnable
                    public void run() {
                        GiftPresentCmpl.this.getGoodsData();
                        if (GiftPresentCmpl.this.method_timer != null) {
                            GiftPresentCmpl.this.method_timer.cancel();
                            GiftPresentCmpl.this.method_timer = null;
                        }
                    }
                });
            }
        }, i);
    }

    public void showLuckyDialog() {
        if (this.goodsdata == null) {
            return;
        }
        List<String> list = this.goodsdata_nomal;
        if (list == null) {
            this.goodsdata_nomal = new ArrayList();
        } else {
            list.clear();
        }
        for (int i = 0; i < this.goodsdata.size(); i++) {
            int status = this.goodsdata.get(i).getStatus();
            int stock = this.goodsdata.get(i).getStock();
            if (status == 1 && stock > 0) {
                this.goodsdata_nomal.add(this.goodsdata.get(i).getCode());
            }
        }
        if (this.goodsdata_nomal.size() < 1) {
            showToast("dear,no normal use of goods!");
        } else {
            this.giftView.showLuckyDialog(this.goodsdata_nomal, this.goodsdata);
        }
    }

    public void showPayDialog(int pos) {
        int status = this.goodsdata.get(pos).getStatus();
        int stock = this.goodsdata.get(pos).getStock();
        if (status == 1) {
            if (stock < 1) {
                ToastUtil.showToast(this.context, "insufficient inventory");
                return;
            } else {
                this.giftView.showPayDialog(this.goodsdata, pos);
                return;
            }
        }
        ToastUtil.showToast(this.context, "aisle fault");
    }

    public void getBanner() {
        List<Object> list = this.banner_data;
        if (list == null) {
            return;
        }
        list.add(Integer.valueOf(R.mipmap.banner_gift));
        this.giftView.initBanner(this.banner_data);
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_BANNER, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.GiftPresentCmpl.7
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(GiftPresentCmpl.this.TAG, "getBanner:" + jsonObject.toString());
                    JSONArray data = jsonObject.getJSONArray("data");
                    int size = data.length();
                    if (size < 1) {
                        return;
                    }
                    GiftPresentCmpl.this.banner_data.clear();
                    for (int i = 0; i < size; i++) {
                        String image_url = (String) data.get(i);
                        GiftPresentCmpl.this.banner_data.add(image_url);
                    }
                    GiftPresentCmpl.this.giftView.initBanner(GiftPresentCmpl.this.banner_data);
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
        List<GSYVideoModel> myvideoList = new ArrayList<>();
        String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.MOVE;
        File appDir = new File(move);
        if (!appDir.exists()) {
            appDir.mkdirs();
            Log.e(this.TAG, appDir + "ddd:::");
        } else {
            Log.e(this.TAG, appDir + "================ddd:::");
        }
        List<GSYVideoModel> myvideoList2 = DataUtil.getGSYVideoFile(myvideoList, appDir);
        if (myvideoList2.size() > 0) {
            this.giftView.startDetailPlayer(myvideoList2);
            this.giftView.dismissFlipper();
        } else {
            this.giftView.showFlipper();
            this.giftView.hidePlayer();
        }
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void update(String code, int code_status) {
        Log.i(this.TAG, "notifyGridViewData==update" + code);
        if (this.goodsdata == null) {
            return;
        }
        for (int i = 0; i < this.goodsdata.size(); i++) {
            String goods_code = this.goodsdata.get(i).getCode();
            if (goods_code.equals(code)) {
                this.goodsdata.get(i).setStatus(code_status);
            }
        }
        Log.i(this.TAG, "notifyGridViewData==update");
        this.giftView.notifyGridViewData();
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void update() {
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void postTem(String tem, String hum) {
    }

    @Override // en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase
    public void updateStock(JSONArray code_stock) throws JSONException {
        try {
            if (this.goodsdata == null) {
                return;
            }
            for (int i = 0; i < this.goodsdata.size(); i++) {
                String goods_code = this.goodsdata.get(i).getCode();
                int box_id = this.goodsdata.get(i).getBox_id();
                for (int j = 0; j < code_stock.length(); j++) {
                    JSONObject temp = (JSONObject) code_stock.get(j);
                    String code = temp.getString("code");
                    int stock = temp.getInt(GoodsData.STOCK);
                    int boxId = temp.getInt(GoodsData.BOX_ID);
                    if (goods_code.equals(code) && boxId == box_id) {
                        this.goodsdata.get(i).setStock(stock);
                        DataUtil.updateStock(this.context, boxId, code, stock);
                    }
                }
            }
            Log.i(this.TAG, "notifyGridViewData==update");
            this.giftView.notifyGridViewData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
