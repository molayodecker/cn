package en.openvem.standardv2.module.mysqlite.installdata;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Environment;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsCodeDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.model.InstallModel;
import en.openvem.standardv2.model.PayStatusDataModel;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.PayStatusData;
import en.openvem.standardv2.module.mysqlite.goodsdata.VideoUrlData;
import en.openvem.standardv2.utils.DataUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class DataSql {
    public static final String DB_NAME;
    private static final int DB_VERSION = 4;
    private static final String sqlname;
    private String TAG = getClass().getSimpleName();
    private DataSQLiteHelper dbHelper;
    private InstallData installData;
    private Context mcontext;

    static {
        String str = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.SQL;
        sqlname = str;
        DB_NAME = str + "standard_v2_en.db";
    }

    public DataSql(Context context) {
        this.mcontext = context;
        String str = DB_NAME;
        this.dbHelper = new DataSQLiteHelper(context, str, null, 4);
        File f_ = new File(str);
        if (!f_.getParentFile().exists()) {
            Log.e("DBService", "文件夹不存在，新建一个");
            f_.getParentFile().mkdirs();
        }
    }

    public void deleteTb() throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        this.dbHelper.deleteTB(db);
        db.close();
    }

    public void deleteGoodsTb() throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        this.dbHelper.deleteGoodsTB(db);
        db.close();
    }

    public void deleteOrderTb() throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        this.dbHelper.deleteOrderTB(db);
        db.close();
    }

    public void creatTb() throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        this.dbHelper.creat(db);
        db.close();
    }

    public void emptyTb() throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        this.dbHelper.emptyTB(db);
        db.close();
    }

    public long SaveUserInfo(InstallData user) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        ContentValues values = new ContentValues();
        values.put(InstallData.INSTALLNAME, user.machinename);
        values.put(InstallData.INSTALLPASSWORD, user.installpassword);
        values.put(InstallData.MERCHANTACCOUNT, user.merchantaccount);
        values.put(InstallData.INSTALLSTATUS, Integer.valueOf(user.installstatus));
        Long uid = Long.valueOf(db.insert(DataSQLiteHelper.TB_NAME_INSTALL, "id", values));
        Log.e("SaveUserInfo", uid + "");
        db.close();
        return uid.longValue();
    }

    public void initUserInfo(String machinename, String installpassword, String merchantaccount, int installstatus) {
        InstallData installData = new InstallData();
        this.installData = installData;
        installData.machinename = machinename;
        this.installData.installpassword = installpassword;
        this.installData.merchantaccount = merchantaccount;
        this.installData.installstatus = installstatus;
        if (0 != SaveUserInfo(this.installData)) {
            Log.e("initUserInfo", "initUserInfo success");
        }
    }

    public int DelUserInfo(String del, String data) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        int id = db.delete(DataSQLiteHelper.TB_NAME_INSTALL, del + "=?", new String[]{data});
        Log.e("DelUserInfo", id + "");
        db.close();
        return id;
    }

    public int into_Install_Data(ContentValues contentValues) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Cursor cur = db.rawQuery("select * from installname", null);
        int status = db.update(DataSQLiteHelper.TB_NAME_INSTALL, contentValues, "id=1", null);
        if (cur != null) {
            cur.close();
        }
        db.close();
        return status;
    }

    public List<InstallModel> get_Install_Data() {
        List<InstallModel> list = new ArrayList<>();
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Cursor cur = db.rawQuery("select * from installname", null);
        if (cur != null && cur.getCount() == 0) {
            initUserInfo("", "", "", 0);
            InstallModel installModel = new InstallModel();
            installModel.setFloor_num(0);
            installModel.setIs_first_install(true);
            list.add(installModel);
        } else if (cur != null && cur.getCount() > 0) {
            while (cur.moveToNext()) {
                for (int i = 0; i < cur.getCount(); i++) {
                    cur.moveToPosition(i);
                    cur.getInt(cur.getColumnIndex(InstallData.INSTALLSTATUS));
                    cur.getString(cur.getColumnIndex(InstallData.INSTALLNAME));
                    cur.getString(cur.getColumnIndex(InstallData.MERCHANTACCOUNT));
                    cur.getString(cur.getColumnIndex(InstallData.INSTALLPASSWORD));
                    String machine_no = cur.getString(cur.getColumnIndex(InstallData.MACHINENO));
                    String machine_name = cur.getString(cur.getColumnIndex(InstallData.INSTALLNAME));
                    int is_tem = cur.getInt(cur.getColumnIndex(InstallData.IS_TEM));
                    int is_hum = cur.getInt(cur.getColumnIndex(InstallData.IS_HUM));
                    int intsallId = cur.getInt(cur.getColumnIndex(InstallData.INSTALLID));
                    int floor_num = cur.getInt(cur.getColumnIndex(InstallData.FLOOR_NUM));
                    int install_status = cur.getInt(cur.getColumnIndex(InstallData.INSTALLSTATUS));
                    String production_time = cur.getString(cur.getColumnIndex(InstallData.PRODUCTION_TIME));
                    String install_url = cur.getString(cur.getColumnIndex(InstallData.INSTALL_URL));
                    InstallModel installModel2 = new InstallModel();
                    installModel2.setFloor_num(0);
                    installModel2.setShop_id(intsallId);
                    installModel2.setMachine_name(machine_name);
                    installModel2.setHum(is_hum);
                    installModel2.setTem(is_tem);
                    installModel2.setMachine_no(machine_no);
                    installModel2.setFloor_num(floor_num);
                    installModel2.setInstall_status(install_status);
                    installModel2.setInstall_url(install_url);
                    installModel2.setProduction_time(production_time);
                    list.add(installModel2);
                }
            }
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return list;
    }

    public List<PayStatusDataModel> get_Pay_Status_Data() {
        List<PayStatusDataModel> list = new ArrayList<>();
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Cursor cur = db.rawQuery("select * from tab_pay_status", null);
        if (cur != null && cur.getCount() == 0) {
            ContentValues values = new ContentValues();
            PayStatusDataModel payStatusDataModel = new PayStatusDataModel();
            payStatusDataModel.setCash_status(1);
            payStatusDataModel.setCoupons_status(1);
            payStatusDataModel.setScan_status(1);
            payStatusDataModel.setVip_status(1);
            values.put(PayStatusData.CASH_STATUS, Integer.valueOf(payStatusDataModel.getCash_status()));
            values.put(PayStatusData.COUPONS_STATUS, Integer.valueOf(payStatusDataModel.getCoupons_status()));
            values.put(PayStatusData.SCAN_STATUS, Integer.valueOf(payStatusDataModel.getScan_status()));
            values.put(PayStatusData.VIP_STATUS, Integer.valueOf(payStatusDataModel.getVip_status()));
            Long.valueOf(db.insert(DataSQLiteHelper.TB_NAME_PAY_STATUS, "id", values));
            list.add(payStatusDataModel);
        } else if (cur != null && cur.getCount() > 0) {
            while (cur.moveToNext()) {
                for (int i = 0; i < cur.getCount(); i++) {
                    cur.moveToPosition(i);
                    int cash_status = cur.getInt(cur.getColumnIndex(PayStatusData.CASH_STATUS));
                    int coupons_status = cur.getInt(cur.getColumnIndex(PayStatusData.COUPONS_STATUS));
                    int scan_status = cur.getInt(cur.getColumnIndex(PayStatusData.SCAN_STATUS));
                    int vip_status = cur.getInt(cur.getColumnIndex(PayStatusData.VIP_STATUS));
                    PayStatusDataModel payStatusDataModel2 = new PayStatusDataModel();
                    payStatusDataModel2.setVip_status(vip_status);
                    payStatusDataModel2.setScan_status(scan_status);
                    payStatusDataModel2.setCoupons_status(coupons_status);
                    payStatusDataModel2.setCash_status(cash_status);
                    list.add(payStatusDataModel2);
                }
            }
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return list;
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x02a5  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.util.List<java.util.Map<java.lang.String, java.lang.Object>> get_System_Data() {
        /*
            Method dump skipped, instructions count: 684
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.mysqlite.installdata.DataSql.get_System_Data():java.util.List");
    }

    public List<GoodsDataModel> getPickUpDat(String code, int boxId, int goods_num, List<GoodsDataModel> list) {
        SQLiteDatabase db;
        Cursor cur;
        List<GoodsDataModel> list2 = list;
        SQLiteDatabase db2 = this.dbHelper.getReadableDatabase();
        String selection = "code=? and box_id=?";
        String[] selectionArgs = {code, boxId + ""};
        Cursor cur2 = db2.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "code=? and box_id=?", selectionArgs, null, null, null, null);
        if (cur2 != null) {
            while (cur2.moveToNext()) {
                int id = cur2.getInt(cur2.getColumnIndex("id"));
                int goods_id = cur2.getInt(cur2.getColumnIndex("goods_id"));
                int status = cur2.getInt(cur2.getColumnIndex("status"));
                String sell_price = cur2.getString(cur2.getColumnIndex(GoodsData.SHELLPRICE));
                int stock = cur2.getInt(cur2.getColumnIndex(GoodsData.STOCK));
                int volume = cur2.getInt(cur2.getColumnIndex(GoodsData.VOLUME));
                String goods_code = cur2.getString(cur2.getColumnIndex("code"));
                String goods_name = cur2.getString(cur2.getColumnIndex("goods_name"));
                String market_price = cur2.getString(cur2.getColumnIndex(GoodsData.MARKETPRICE));
                String image_url = cur2.getString(cur2.getColumnIndex(GoodsData.IMAGEURL));
                String[] selectionArgs2 = selectionArgs;
                String image_name = cur2.getString(cur2.getColumnIndex(GoodsData.IMAGENAME));
                String selection2 = selection;
                int category_id = cur2.getInt(cur2.getColumnIndex(GoodsData.CATEGORYID));
                String goods_unit_name = cur2.getString(cur2.getColumnIndex(GoodsData.GOODSUNITNAME));
                SQLiteDatabase db3 = db2;
                String display_code = cur2.getString(cur2.getColumnIndex("display_code"));
                String original_price = cur2.getString(cur2.getColumnIndex(GoodsData.ORIGINAL_PRICE));
                String seckill_price = cur2.getString(cur2.getColumnIndex(GoodsData.SECKILL_PRICE));
                int is_seckill = cur2.getInt(cur2.getColumnIndex(GoodsData.IS_SECKILL));
                int fllor_type = cur2.getInt(cur2.getColumnIndex(GoodsData.FLOOR_TYPE));
                int box_id = cur2.getInt(cur2.getColumnIndex(GoodsData.BOX_ID));
                GoodsDataModel goodsDataModel = new GoodsDataModel();
                goodsDataModel.setCategory_id(category_id);
                goodsDataModel.setCode(goods_code);
                goodsDataModel.setFloor_type(fllor_type);
                goodsDataModel.setGoods_id(goods_id);
                goodsDataModel.setGoods_num(goods_num);
                goodsDataModel.setGoods_name(goods_name);
                goodsDataModel.setGoods_unit_name(goods_unit_name);
                goodsDataModel.setId(id);
                goodsDataModel.setBox_id(box_id);
                goodsDataModel.setDisplay_code(display_code);
                goodsDataModel.setImage_name(image_name);
                goodsDataModel.setImage_url(image_url);
                goodsDataModel.setIs_seckill(is_seckill);
                goodsDataModel.setMarket_price(market_price);
                goodsDataModel.setOriginal_price(original_price);
                goodsDataModel.setSeckill_price(seckill_price);
                goodsDataModel.setSell_price(sell_price);
                goodsDataModel.setStatus(status);
                goodsDataModel.setStock(stock);
                goodsDataModel.setVolume(volume);
                list2 = list;
                list2.add(goodsDataModel);
                selectionArgs = selectionArgs2;
                selection = selection2;
                db2 = db3;
                cur2 = cur2;
            }
            db = db2;
            cur = cur2;
        } else {
            db = db2;
            cur = cur2;
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return list2;
    }

    public int getFloorType(String code, int boxId) {
        if (this.dbHelper == null) {
            Log.e("TAG", "getFloorType==error");
        }
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        String[] selectionArgs = {code, boxId + ""};
        int floor_type = 0;
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "code=? and box_id=?", selectionArgs, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                floor_type = cur.getInt(cur.getColumnIndex(GoodsData.FLOOR_TYPE));
            }
            cur.close();
        }
        db.close();
        return floor_type;
    }

    /* JADX WARN: Removed duplicated region for block: B:33:0x01c8  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x01d3  */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 3 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.util.List<en.openvem.standardv2.model.GoodsDataModel> getSmallHomeDat(java.lang.String r35, java.util.List<en.openvem.standardv2.model.GoodsDataModel> r36) throws java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 536
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.mysqlite.installdata.DataSql.getSmallHomeDat(java.lang.String, java.util.List):java.util.List");
    }

    /* JADX WARN: Removed duplicated region for block: B:33:0x01e6  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x01f1  */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 3 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.util.List<en.openvem.standardv2.model.GoodsDataModel> getSmallHomeDat(int r36, java.lang.String r37, java.util.List<en.openvem.standardv2.model.GoodsDataModel> r38) throws java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 562
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.mysqlite.installdata.DataSql.getSmallHomeDat(int, java.lang.String, java.util.List):java.util.List");
    }

    public GoodsDataModel getDisplayCodeGoods(String displayCode) throws NumberFormatException {
        SQLiteDatabase db;
        String show_price;
        StringBuilder sb;
        int id;
        GoodsDataModel goodsDataModel = new GoodsDataModel();
        SQLiteDatabase db2 = this.dbHelper.getReadableDatabase();
        String selection = "display_code=?";
        String[] selectionArgs = {displayCode};
        Cursor cur = db2.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "display_code=?", selectionArgs, null, null, null, null);
        if (cur == null) {
            db = db2;
        } else {
            while (cur.moveToNext()) {
                int id2 = cur.getInt(cur.getColumnIndex("id"));
                int goods_id = cur.getInt(cur.getColumnIndex("goods_id"));
                int status = cur.getInt(cur.getColumnIndex("status"));
                String sell_price = cur.getString(cur.getColumnIndex(GoodsData.SHELLPRICE));
                String original_price = cur.getString(cur.getColumnIndex(GoodsData.ORIGINAL_PRICE));
                int stock = cur.getInt(cur.getColumnIndex(GoodsData.STOCK));
                int volume = cur.getInt(cur.getColumnIndex(GoodsData.VOLUME));
                String code = cur.getString(cur.getColumnIndex("code"));
                String display_code = cur.getString(cur.getColumnIndex("display_code"));
                String goods_name = cur.getString(cur.getColumnIndex("goods_name"));
                String market_price = cur.getString(cur.getColumnIndex(GoodsData.MARKETPRICE));
                String[] selectionArgs2 = selectionArgs;
                String image_url = cur.getString(cur.getColumnIndex(GoodsData.IMAGEURL));
                cur.getString(cur.getColumnIndex(GoodsData.IMAGENAME));
                String selection2 = selection;
                int category_id = cur.getInt(cur.getColumnIndex(GoodsData.CATEGORYID));
                SQLiteDatabase db3 = db2;
                String goods_unit_name = cur.getString(cur.getColumnIndex(GoodsData.GOODSUNITNAME));
                int is_seckill = cur.getInt(cur.getColumnIndex(GoodsData.IS_SECKILL));
                String seckill_price = cur.getString(cur.getColumnIndex(GoodsData.SECKILL_PRICE));
                int xn = cur.getInt(cur.getColumnIndex(GoodsData.Xn));
                int yn = cur.getInt(cur.getColumnIndex(GoodsData.Yn));
                int fllor_type = cur.getInt(cur.getColumnIndex(GoodsData.FLOOR_TYPE));
                int box_id = cur.getInt(cur.getColumnIndex(GoodsData.BOX_ID));
                String limit_age = cur.getString(cur.getColumnIndex(GoodsData.EXT1));
                GoodsDataModel goodsDataModel2 = new GoodsDataModel();
                Cursor cur2 = cur;
                goodsDataModel2.setCategory_id(category_id);
                goodsDataModel2.setCode(code);
                goodsDataModel2.setDisplay_code(display_code);
                goodsDataModel2.setGoods_id(goods_id);
                goodsDataModel2.setFloor_type(fllor_type);
                goodsDataModel2.setGoods_name(goods_name);
                goodsDataModel2.setGoods_unit_name(goods_unit_name);
                goodsDataModel2.setId(id2);
                goodsDataModel2.setBox_id(box_id);
                goodsDataModel2.setIs_seckill(is_seckill);
                goodsDataModel2.setMarket_price(market_price);
                goodsDataModel2.setOriginal_price(original_price);
                goodsDataModel2.setSeckill_price(seckill_price);
                goodsDataModel2.setSell_price(sell_price);
                try {
                    double price = Double.parseDouble(sell_price);
                    show_price = sell_price;
                    if (price > 500.0d) {
                        try {
                            sb = new StringBuilder();
                            id = (int) price;
                        } catch (Exception e) {
                            e = e;
                        }
                        try {
                            sb.append(id);
                            sb.append("");
                            show_price = sb.toString();
                        } catch (Exception e2) {
                            e = e2;
                            e.printStackTrace();
                            goodsDataModel2.setDisplay_price(show_price);
                            goodsDataModel2.setStatus(status);
                            goodsDataModel2.setStock(stock);
                            goodsDataModel2.setOriginal_stock(stock);
                            goodsDataModel2.setImage_url(image_url);
                            goodsDataModel2.setVolume(volume);
                            goodsDataModel2.setXn(xn);
                            goodsDataModel2.setYn(yn);
                            goodsDataModel2.setLimit_age(limit_age);
                            goodsDataModel = goodsDataModel2;
                            selectionArgs = selectionArgs2;
                            selection = selection2;
                            db2 = db3;
                            cur = cur2;
                        }
                    }
                } catch (Exception e3) {
                    e = e3;
                    show_price = sell_price;
                }
                goodsDataModel2.setDisplay_price(show_price);
                goodsDataModel2.setStatus(status);
                goodsDataModel2.setStock(stock);
                goodsDataModel2.setOriginal_stock(stock);
                goodsDataModel2.setImage_url(image_url);
                goodsDataModel2.setVolume(volume);
                goodsDataModel2.setXn(xn);
                goodsDataModel2.setYn(yn);
                goodsDataModel2.setLimit_age(limit_age);
                goodsDataModel = goodsDataModel2;
                selectionArgs = selectionArgs2;
                selection = selection2;
                db2 = db3;
                cur = cur2;
            }
            db = db2;
            cur.close();
        }
        db.close();
        return goodsDataModel;
    }

    public GoodsDataModel getCodeGoods(String code) {
        SQLiteDatabase db;
        GoodsDataModel goodsDataModel = new GoodsDataModel();
        SQLiteDatabase db2 = this.dbHelper.getReadableDatabase();
        String selection = "code=?";
        String[] selectionArgs = {code};
        Cursor cur = db2.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "code=?", selectionArgs, null, null, "code+0", null);
        if (cur == null) {
            db = db2;
        } else {
            while (cur.moveToNext()) {
                int id = cur.getInt(cur.getColumnIndex("id"));
                int goods_id = cur.getInt(cur.getColumnIndex("goods_id"));
                int status = cur.getInt(cur.getColumnIndex("status"));
                String sell_price = cur.getString(cur.getColumnIndex(GoodsData.SHELLPRICE));
                String original_price = cur.getString(cur.getColumnIndex(GoodsData.ORIGINAL_PRICE));
                int stock = cur.getInt(cur.getColumnIndex(GoodsData.STOCK));
                int volume = cur.getInt(cur.getColumnIndex(GoodsData.VOLUME));
                String goods_code = cur.getString(cur.getColumnIndex("code"));
                String goods_name = cur.getString(cur.getColumnIndex("goods_name"));
                String market_price = cur.getString(cur.getColumnIndex(GoodsData.MARKETPRICE));
                int category_id = cur.getInt(cur.getColumnIndex(GoodsData.CATEGORYID));
                String[] selectionArgs2 = selectionArgs;
                String goods_unit_name = cur.getString(cur.getColumnIndex(GoodsData.GOODSUNITNAME));
                String selection2 = selection;
                int is_seckill = cur.getInt(cur.getColumnIndex(GoodsData.IS_SECKILL));
                SQLiteDatabase db3 = db2;
                String display_code = cur.getString(cur.getColumnIndex("display_code"));
                String seckill_price = cur.getString(cur.getColumnIndex(GoodsData.SECKILL_PRICE));
                String image_url = cur.getString(cur.getColumnIndex(GoodsData.IMAGEURL));
                String image_url2 = cur.getString(cur.getColumnIndex(GoodsData.IMAGE_URL_2));
                int fllor_type = cur.getInt(cur.getColumnIndex(GoodsData.FLOOR_TYPE));
                int box_id = cur.getInt(cur.getColumnIndex(GoodsData.BOX_ID));
                goodsDataModel.setCategory_id(category_id);
                goodsDataModel.setCode(goods_code);
                goodsDataModel.setGoods_id(goods_id);
                goodsDataModel.setGoods_name(goods_name);
                goodsDataModel.setGoods_unit_name(goods_unit_name);
                goodsDataModel.setFloor_type(fllor_type);
                goodsDataModel.setId(id);
                goodsDataModel.setBox_id(box_id);
                goodsDataModel.setImage_url(image_url);
                goodsDataModel.setHttp_image_url(image_url2);
                goodsDataModel.setIs_seckill(is_seckill);
                goodsDataModel.setMarket_price(market_price);
                goodsDataModel.setDisplay_code(display_code);
                goodsDataModel.setOriginal_price(original_price);
                goodsDataModel.setSeckill_price(seckill_price);
                goodsDataModel.setSell_price(sell_price);
                goodsDataModel.setStatus(status);
                goodsDataModel.setStock(stock);
                goodsDataModel.setVolume(volume);
                selectionArgs = selectionArgs2;
                selection = selection2;
                db2 = db3;
            }
            db = db2;
            cur.close();
        }
        db.close();
        return goodsDataModel;
    }

    public String getConfigValue(String key) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        String[] selectionArgs = {key};
        String value = null;
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_CONFIG, null, "key=?", selectionArgs, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                value = cur.getString(cur.getColumnIndex(ConfigData.CONFIG_VALUE));
                Log.d(this.TAG, "getConfigValue->value:" + value);
            }
            cur.close();
        }
        db.close();
        return value;
    }

    public String getConfigValue(String key, String value) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        String[] selectionArgs = {key};
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_CONFIG, null, "key=?", selectionArgs, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                value = cur.getString(cur.getColumnIndex(ConfigData.CONFIG_VALUE));
                Log.d(this.TAG, "getConfigValue->key:" + key + ",value" + value);
            }
            cur.close();
        }
        db.close();
        return value;
    }

    public void saveConfigValue(String key, String value) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        ContentValues c = new ContentValues();
        c.put(ConfigData.CONFIG_KEY, key);
        c.put(ConfigData.CONFIG_VALUE, value);
        String[] selectionArgs = {key};
        int code = db.update(DataSQLiteHelper.TB_NAME_CONFIG, c, "key=?", selectionArgs);
        if (code < 1) {
            db.insert(DataSQLiteHelper.TB_NAME_CONFIG, null, c);
        }
        db.close();
    }

    public void save_video(String msg) throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        ContentValues c = new ContentValues();
        c.put(VideoUrlData.json_msg, msg);
        db.execSQL("DELETE FROM tab_video");
        db.insert(DataSQLiteHelper.TB_VIDEO, null, c);
        db.close();
    }

    public String get_video() {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        String value = null;
        Cursor cur = db.query(DataSQLiteHelper.TB_VIDEO, null, null, null, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                value = cur.getString(cur.getColumnIndex(VideoUrlData.json_msg));
                Log.d(this.TAG, "getConfigValue->value:" + value);
            }
            cur.close();
        }
        db.close();
        return value;
    }

    /* JADX WARN: Unreachable blocks removed: 2, instructions: 3 */
    public List<GoodsDataModel> get_GoodsData_Data(List<GoodsDataModel> list) throws NumberFormatException {
        List<GoodsDataModel> list2;
        Cursor cur;
        SQLiteDatabase db;
        String show_price;
        String show_price2;
        StringBuilder sb;
        int category_id;
        List<GoodsDataModel> list3 = list;
        if (list3 == null) {
            return null;
        }
        list.clear();
        String close_blind_box_status = "";
        try {
            close_blind_box_status = getConfigValue(ConfigUtil.CLOSE_BLIND_BOX, ConfigData.CONFIG_FALSE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        SQLiteDatabase db2 = this.dbHelper.getReadableDatabase();
        Cursor cur2 = db2.rawQuery("select * from goods_data Order by code+0", null);
        if (cur2 == null || cur2.getCount() <= 0) {
            list2 = list3;
            cur = cur2;
            db = db2;
        } else {
            SharedPreferences userSettings = this.mcontext.getSharedPreferences("setting", 0);
            boolean cart_status = userSettings.getBoolean("cart_status", false);
            while (cur2.moveToNext()) {
                int i = 0;
                while (i < cur2.getCount()) {
                    cur2.moveToPosition(i);
                    int id = cur2.getInt(cur2.getColumnIndex("id"));
                    int goods_id = cur2.getInt(cur2.getColumnIndex("goods_id"));
                    int status = cur2.getInt(cur2.getColumnIndex("status"));
                    String sell_price = cur2.getString(cur2.getColumnIndex(GoodsData.SHELLPRICE));
                    String original_price = cur2.getString(cur2.getColumnIndex(GoodsData.ORIGINAL_PRICE));
                    int stock = cur2.getInt(cur2.getColumnIndex(GoodsData.STOCK));
                    int volume = cur2.getInt(cur2.getColumnIndex(GoodsData.VOLUME));
                    SharedPreferences userSettings2 = userSettings;
                    String code = cur2.getString(cur2.getColumnIndex("code"));
                    String display_code = cur2.getString(cur2.getColumnIndex("display_code"));
                    SQLiteDatabase db3 = db2;
                    String goods_name = cur2.getString(cur2.getColumnIndex("goods_name"));
                    int i2 = i;
                    String market_price = cur2.getString(cur2.getColumnIndex(GoodsData.MARKETPRICE));
                    String image_url = cur2.getString(cur2.getColumnIndex(GoodsData.IMAGEURL));
                    cur2.getString(cur2.getColumnIndex(GoodsData.IMAGENAME));
                    String close_blind_box_status2 = close_blind_box_status;
                    int category_id2 = cur2.getInt(cur2.getColumnIndex(GoodsData.CATEGORYID));
                    String goods_unit_name = cur2.getString(cur2.getColumnIndex(GoodsData.GOODSUNITNAME));
                    int is_seckill = cur2.getInt(cur2.getColumnIndex(GoodsData.IS_SECKILL));
                    boolean cart_status2 = cart_status;
                    String seckill_price = cur2.getString(cur2.getColumnIndex(GoodsData.SECKILL_PRICE));
                    int xn = cur2.getInt(cur2.getColumnIndex(GoodsData.Xn));
                    int yn = cur2.getInt(cur2.getColumnIndex(GoodsData.Yn));
                    int fllor_type = cur2.getInt(cur2.getColumnIndex(GoodsData.FLOOR_TYPE));
                    int box_id = cur2.getInt(cur2.getColumnIndex(GoodsData.BOX_ID));
                    String limit_age = cur2.getString(cur2.getColumnIndex(GoodsData.EXT1));
                    GoodsDataModel goodsDataModel = new GoodsDataModel();
                    Cursor cur3 = cur2;
                    goodsDataModel.setCategory_id(category_id2);
                    goodsDataModel.setCode(code);
                    goodsDataModel.setDisplay_code(display_code);
                    goodsDataModel.setGoods_id(goods_id);
                    goodsDataModel.setFloor_type(fllor_type);
                    goodsDataModel.setGoods_name(goods_name);
                    goodsDataModel.setGoods_unit_name(goods_unit_name);
                    goodsDataModel.setId(id);
                    goodsDataModel.setBox_id(box_id);
                    goodsDataModel.setIs_seckill(is_seckill);
                    goodsDataModel.setMarket_price(market_price);
                    goodsDataModel.setOriginal_price(original_price);
                    goodsDataModel.setSeckill_price(seckill_price);
                    goodsDataModel.setSell_price(sell_price);
                    try {
                        double price = Double.parseDouble(sell_price);
                        show_price = sell_price;
                        if (price > 500.0d) {
                            try {
                                sb = new StringBuilder();
                                category_id = (int) price;
                            } catch (Exception e2) {
                                e = e2;
                            }
                            try {
                                sb.append(category_id);
                                sb.append("");
                                show_price = sb.toString();
                            } catch (Exception e3) {
                                e = e3;
                                e.printStackTrace();
                                show_price2 = show_price;
                                goodsDataModel.setDisplay_price(show_price2);
                                goodsDataModel.setStatus(status);
                                goodsDataModel.setStock(stock);
                                goodsDataModel.setCart_status(cart_status2);
                                goodsDataModel.setOriginal_stock(stock);
                                goodsDataModel.setImage_url(image_url);
                                goodsDataModel.setVolume(volume);
                                goodsDataModel.setXn(xn);
                                goodsDataModel.setYn(yn);
                                goodsDataModel.setLimit_age(limit_age);
                                if (close_blind_box_status2.equals(ConfigData.CONFIG_TRUE)) {
                                }
                                list.add(goodsDataModel);
                                i = i2 + 1;
                                list3 = list;
                                userSettings = userSettings2;
                                db2 = db3;
                                close_blind_box_status = close_blind_box_status2;
                                cart_status = cart_status2;
                                cur2 = cur3;
                            }
                        }
                        show_price2 = show_price;
                    } catch (Exception e4) {
                        e = e4;
                        show_price = sell_price;
                    }
                    goodsDataModel.setDisplay_price(show_price2);
                    goodsDataModel.setStatus(status);
                    goodsDataModel.setStock(stock);
                    goodsDataModel.setCart_status(cart_status2);
                    goodsDataModel.setOriginal_stock(stock);
                    goodsDataModel.setImage_url(image_url);
                    goodsDataModel.setVolume(volume);
                    goodsDataModel.setXn(xn);
                    goodsDataModel.setYn(yn);
                    goodsDataModel.setLimit_age(limit_age);
                    try {
                        if (close_blind_box_status2.equals(ConfigData.CONFIG_TRUE) && stock < 1) {
                            goodsDataModel.setHaveGone(true);
                        }
                    } catch (Exception e5) {
                        e5.printStackTrace();
                    }
                    list.add(goodsDataModel);
                    i = i2 + 1;
                    list3 = list;
                    userSettings = userSettings2;
                    db2 = db3;
                    close_blind_box_status = close_blind_box_status2;
                    cart_status = cart_status2;
                    cur2 = cur3;
                }
            }
            list2 = list3;
            cur = cur2;
            db = db2;
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        try {
            isHaveGoneNoDb(list);
        } catch (Exception e6) {
            e6.printStackTrace();
        }
        Log.e(this.TAG, "isHaveGoneNoDb:" + list.toString());
        return list2;
    }

    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    public List<GoodsDataModel> get_GoodsData_Data_hg(List<GoodsDataModel> list) throws NumberFormatException {
        Cursor cur;
        SQLiteDatabase db;
        List<GoodsDataModel> list2;
        String show_price;
        String market_price;
        String show_price2;
        StringBuilder sb;
        int is_seckill;
        DataSql dataSql = this;
        List<GoodsDataModel> list3 = list;
        if (list3 == null) {
            return null;
        }
        list.clear();
        String close_blind_box_status = "";
        try {
            close_blind_box_status = dataSql.getConfigValue(ConfigUtil.CLOSE_BLIND_BOX, ConfigData.CONFIG_FALSE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        SQLiteDatabase db2 = dataSql.dbHelper.getReadableDatabase();
        Cursor cur2 = db2.rawQuery("select * from goods_data Order by code+0", null);
        if (cur2 == null || cur2.getCount() <= 0) {
            cur = cur2;
            db = db2;
            list2 = list3;
        } else {
            SharedPreferences userSettings = dataSql.mcontext.getSharedPreferences("setting", 0);
            boolean cart_status = userSettings.getBoolean("cart_status", false);
            while (cur2.moveToNext()) {
                int i = 0;
                while (i < cur2.getCount()) {
                    cur2.moveToPosition(i);
                    int id = cur2.getInt(cur2.getColumnIndex("id"));
                    int goods_id = cur2.getInt(cur2.getColumnIndex("goods_id"));
                    int status = cur2.getInt(cur2.getColumnIndex("status"));
                    String sell_price = cur2.getString(cur2.getColumnIndex(GoodsData.SHELLPRICE));
                    String original_price = cur2.getString(cur2.getColumnIndex(GoodsData.ORIGINAL_PRICE));
                    int stock = cur2.getInt(cur2.getColumnIndex(GoodsData.STOCK));
                    int volume = cur2.getInt(cur2.getColumnIndex(GoodsData.VOLUME));
                    SharedPreferences userSettings2 = userSettings;
                    String code = cur2.getString(cur2.getColumnIndex("code"));
                    SQLiteDatabase db3 = db2;
                    String display_code = cur2.getString(cur2.getColumnIndex("display_code"));
                    int i2 = i;
                    String goods_name = cur2.getString(cur2.getColumnIndex("goods_name"));
                    String market_price2 = cur2.getString(cur2.getColumnIndex(GoodsData.MARKETPRICE));
                    String close_blind_box_status2 = close_blind_box_status;
                    String image_url = cur2.getString(cur2.getColumnIndex(GoodsData.IMAGEURL));
                    cur2.getString(cur2.getColumnIndex(GoodsData.IMAGENAME));
                    int category_id = cur2.getInt(cur2.getColumnIndex(GoodsData.CATEGORYID));
                    String goods_unit_name = cur2.getString(cur2.getColumnIndex(GoodsData.GOODSUNITNAME));
                    int is_seckill2 = cur2.getInt(cur2.getColumnIndex(GoodsData.IS_SECKILL));
                    boolean cart_status2 = cart_status;
                    String seckill_price = cur2.getString(cur2.getColumnIndex(GoodsData.SECKILL_PRICE));
                    int xn = cur2.getInt(cur2.getColumnIndex(GoodsData.Xn));
                    int yn = cur2.getInt(cur2.getColumnIndex(GoodsData.Yn));
                    int fllor_type = cur2.getInt(cur2.getColumnIndex(GoodsData.FLOOR_TYPE));
                    int box_id = cur2.getInt(cur2.getColumnIndex(GoodsData.BOX_ID));
                    String limit_age = cur2.getString(cur2.getColumnIndex(GoodsData.EXT1));
                    GoodsDataModel goodsDataModel = new GoodsDataModel();
                    Cursor cur3 = cur2;
                    goodsDataModel.setCategory_id(category_id);
                    goodsDataModel.setCode(code);
                    goodsDataModel.setDisplay_code(display_code);
                    goodsDataModel.setGoods_id(goods_id);
                    goodsDataModel.setFloor_type(fllor_type);
                    goodsDataModel.setGoods_name(goods_name);
                    goodsDataModel.setGoods_unit_name(goods_unit_name);
                    goodsDataModel.setId(id);
                    goodsDataModel.setBox_id(box_id);
                    goodsDataModel.setIs_seckill(is_seckill2);
                    goodsDataModel.setMarket_price(market_price2);
                    goodsDataModel.setOriginal_price(original_price);
                    goodsDataModel.setSeckill_price(seckill_price);
                    goodsDataModel.setSell_price(sell_price);
                    try {
                        double price = Double.parseDouble(sell_price);
                        show_price = sell_price;
                        if (price <= 500.0d) {
                            market_price = market_price2;
                        } else {
                            market_price = market_price2;
                            try {
                                sb = new StringBuilder();
                                is_seckill = (int) price;
                            } catch (Exception e2) {
                                e = e2;
                            }
                            try {
                                sb.append(is_seckill);
                                sb.append("");
                                show_price = sb.toString();
                            } catch (Exception e3) {
                                e = e3;
                                e.printStackTrace();
                                show_price2 = show_price;
                                goodsDataModel.setDisplay_price(show_price2);
                                goodsDataModel.setStatus(status);
                                goodsDataModel.setStock(stock);
                                goodsDataModel.setCart_status(cart_status2);
                                goodsDataModel.setOriginal_stock(stock);
                                goodsDataModel.setImage_url(image_url);
                                goodsDataModel.setVolume(volume);
                                goodsDataModel.setXn(xn);
                                goodsDataModel.setYn(yn);
                                goodsDataModel.setLimit_age(limit_age);
                                dataSql = this;
                                Log.e(dataSql.TAG, "get_GoodsData_Data:box_id=" + box_id + ",code=" + code);
                                if (close_blind_box_status2.equals(ConfigData.CONFIG_TRUE)) {
                                }
                                list.add(goodsDataModel);
                                i = i2 + 1;
                                close_blind_box_status = close_blind_box_status2;
                                list3 = list;
                                userSettings = userSettings2;
                                db2 = db3;
                                cart_status = cart_status2;
                                cur2 = cur3;
                            }
                        }
                        show_price2 = show_price;
                    } catch (Exception e4) {
                        e = e4;
                        show_price = sell_price;
                        market_price = market_price2;
                    }
                    goodsDataModel.setDisplay_price(show_price2);
                    goodsDataModel.setStatus(status);
                    goodsDataModel.setStock(stock);
                    goodsDataModel.setCart_status(cart_status2);
                    goodsDataModel.setOriginal_stock(stock);
                    goodsDataModel.setImage_url(image_url);
                    goodsDataModel.setVolume(volume);
                    goodsDataModel.setXn(xn);
                    goodsDataModel.setYn(yn);
                    goodsDataModel.setLimit_age(limit_age);
                    dataSql = this;
                    Log.e(dataSql.TAG, "get_GoodsData_Data:box_id=" + box_id + ",code=" + code);
                    try {
                        if (close_blind_box_status2.equals(ConfigData.CONFIG_TRUE) && stock < 1) {
                            goodsDataModel.setHaveGone(true);
                        }
                    } catch (Exception e5) {
                        e5.printStackTrace();
                    }
                    list.add(goodsDataModel);
                    i = i2 + 1;
                    close_blind_box_status = close_blind_box_status2;
                    list3 = list;
                    userSettings = userSettings2;
                    db2 = db3;
                    cart_status = cart_status2;
                    cur2 = cur3;
                }
                list3 = list3;
                db2 = db2;
            }
            cur = cur2;
            db = db2;
            list2 = list3;
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        try {
            isHaveGoneNoDb(list);
        } catch (Exception e6) {
            e6.printStackTrace();
        }
        Log.e(dataSql.TAG, "isHaveGoneNoDb:" + list.toString());
        return list2;
    }

    public GoodsDataModel get_GoodsData_Data(int sxn, int syn) throws NumberFormatException {
        SQLiteDatabase db;
        Cursor cur;
        GoodsDataModel goodsDataModel;
        String show_price;
        String seckill_price;
        StringBuilder sb;
        SQLiteDatabase db2 = this.dbHelper.getReadableDatabase();
        String selection = "yn=? and xn=?";
        Log.e(this.TAG, "查询的xn=" + sxn + ",yn=" + syn);
        LogToFile.d(LogToFile.LOG_COM, "查询的xn=" + sxn + ",yn=" + syn, "M810");
        StringBuilder sb2 = new StringBuilder();
        sb2.append(syn);
        String str = "";
        sb2.append("");
        String[] selectionArgs = {sb2.toString(), sxn + ""};
        Cursor cur2 = db2.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "yn=? and xn=?", selectionArgs, null, null, null, null);
        if (cur2 == null || cur2.getCount() <= 0) {
            db = db2;
            cur = cur2;
            goodsDataModel = null;
        } else {
            SharedPreferences userSettings = this.mcontext.getSharedPreferences("setting", 0);
            boolean cart_status = userSettings.getBoolean("cart_status", false);
            goodsDataModel = null;
            while (cur2.moveToNext()) {
                int i = 0;
                while (i < cur2.getCount()) {
                    cur2.moveToPosition(i);
                    int id = cur2.getInt(cur2.getColumnIndex("id"));
                    int goods_id = cur2.getInt(cur2.getColumnIndex("goods_id"));
                    int status = cur2.getInt(cur2.getColumnIndex("status"));
                    String sell_price = cur2.getString(cur2.getColumnIndex(GoodsData.SHELLPRICE));
                    String original_price = cur2.getString(cur2.getColumnIndex(GoodsData.ORIGINAL_PRICE));
                    int stock = cur2.getInt(cur2.getColumnIndex(GoodsData.STOCK));
                    SharedPreferences userSettings2 = userSettings;
                    int volume = cur2.getInt(cur2.getColumnIndex(GoodsData.VOLUME));
                    String[] selectionArgs2 = selectionArgs;
                    String code = cur2.getString(cur2.getColumnIndex("code"));
                    String selection2 = selection;
                    String display_code = cur2.getString(cur2.getColumnIndex("display_code"));
                    SQLiteDatabase db3 = db2;
                    String goods_name = cur2.getString(cur2.getColumnIndex("goods_name"));
                    int i2 = i;
                    String market_price = cur2.getString(cur2.getColumnIndex(GoodsData.MARKETPRICE));
                    String image_url = cur2.getString(cur2.getColumnIndex(GoodsData.IMAGEURL));
                    cur2.getString(cur2.getColumnIndex(GoodsData.IMAGENAME));
                    int category_id = cur2.getInt(cur2.getColumnIndex(GoodsData.CATEGORYID));
                    String goods_unit_name = cur2.getString(cur2.getColumnIndex(GoodsData.GOODSUNITNAME));
                    boolean cart_status2 = cart_status;
                    int is_seckill = cur2.getInt(cur2.getColumnIndex(GoodsData.IS_SECKILL));
                    String seckill_price2 = cur2.getString(cur2.getColumnIndex(GoodsData.SECKILL_PRICE));
                    int xn = cur2.getInt(cur2.getColumnIndex(GoodsData.Xn));
                    int yn = cur2.getInt(cur2.getColumnIndex(GoodsData.Yn));
                    int fllor_type = cur2.getInt(cur2.getColumnIndex(GoodsData.FLOOR_TYPE));
                    String str2 = str;
                    int box_id = cur2.getInt(cur2.getColumnIndex(GoodsData.BOX_ID));
                    GoodsDataModel goodsDataModel2 = new GoodsDataModel();
                    Cursor cur3 = cur2;
                    goodsDataModel2.setCategory_id(category_id);
                    goodsDataModel2.setCode(code);
                    goodsDataModel2.setDisplay_code(display_code);
                    goodsDataModel2.setGoods_id(goods_id);
                    goodsDataModel2.setFloor_type(fllor_type);
                    goodsDataModel2.setGoods_name(goods_name);
                    goodsDataModel2.setGoods_unit_name(goods_unit_name);
                    goodsDataModel2.setId(id);
                    goodsDataModel2.setBox_id(box_id);
                    goodsDataModel2.setIs_seckill(is_seckill);
                    goodsDataModel2.setMarket_price(market_price);
                    goodsDataModel2.setOriginal_price(original_price);
                    goodsDataModel2.setSeckill_price(seckill_price2);
                    goodsDataModel2.setSell_price(sell_price);
                    try {
                        double price = Double.parseDouble(sell_price);
                        show_price = sell_price;
                        if (price > 500.0d) {
                            try {
                                sb = new StringBuilder();
                                try {
                                    sb.append((int) price);
                                    seckill_price = str2;
                                } catch (Exception e) {
                                    e = e;
                                    seckill_price = str2;
                                }
                            } catch (Exception e2) {
                                e = e2;
                                seckill_price = str2;
                            }
                            try {
                                sb.append(seckill_price);
                                show_price = sb.toString();
                            } catch (Exception e3) {
                                e = e3;
                                e.printStackTrace();
                                goodsDataModel2.setDisplay_price(show_price);
                                goodsDataModel2.setStatus(status);
                                goodsDataModel2.setStock(stock);
                                goodsDataModel2.setCart_status(cart_status2);
                                goodsDataModel2.setOriginal_stock(stock);
                                goodsDataModel2.setImage_url(image_url);
                                goodsDataModel2.setVolume(volume);
                                goodsDataModel2.setXn(xn);
                                goodsDataModel2.setYn(yn);
                                String show_price2 = this.TAG;
                                Log.e(show_price2, "get_GoodsData_Data:box_id=" + box_id + ",code=" + code);
                                i = i2 + 1;
                                str = seckill_price;
                                goodsDataModel = goodsDataModel2;
                                userSettings = userSettings2;
                                selectionArgs = selectionArgs2;
                                selection = selection2;
                                db2 = db3;
                                cart_status = cart_status2;
                                cur2 = cur3;
                            }
                        } else {
                            seckill_price = str2;
                        }
                    } catch (Exception e4) {
                        e = e4;
                        show_price = sell_price;
                        seckill_price = str2;
                    }
                    goodsDataModel2.setDisplay_price(show_price);
                    goodsDataModel2.setStatus(status);
                    goodsDataModel2.setStock(stock);
                    goodsDataModel2.setCart_status(cart_status2);
                    goodsDataModel2.setOriginal_stock(stock);
                    goodsDataModel2.setImage_url(image_url);
                    goodsDataModel2.setVolume(volume);
                    goodsDataModel2.setXn(xn);
                    goodsDataModel2.setYn(yn);
                    String show_price22 = this.TAG;
                    Log.e(show_price22, "get_GoodsData_Data:box_id=" + box_id + ",code=" + code);
                    i = i2 + 1;
                    str = seckill_price;
                    goodsDataModel = goodsDataModel2;
                    userSettings = userSettings2;
                    selectionArgs = selectionArgs2;
                    selection = selection2;
                    db2 = db3;
                    cart_status = cart_status2;
                    cur2 = cur3;
                }
            }
            db = db2;
            cur = cur2;
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return goodsDataModel;
    }

    public void isHaveGoneNoDb(List<GoodsDataModel> data) throws Exception {
        for (GoodsDataModel d1 : data) {
            int yn = d1.getYn();
            int isHaveGone = -1;
            Iterator<GoodsDataModel> it = data.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                GoodsDataModel d = it.next();
                if (1 == d.getStatus() && d.getYn() == yn && d.getStock() > 0) {
                    isHaveGone = d.getStock();
                    break;
                }
            }
            if (-1 == isHaveGone) {
                d1.setHaveGone(true);
            }
        }
    }

    public boolean isHaveGone(int syn, List<GoodsDataModel> data) throws Exception {
        String close_blind_box_status = "";
        try {
            close_blind_box_status = getConfigValue(ConfigUtil.CLOSE_BLIND_BOX, ConfigData.CONFIG_FALSE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (close_blind_box_status.equals(ConfigData.CONFIG_FALSE)) {
            return false;
        }
        int isHaveGone = -1;
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Log.e(this.TAG, "查询的yn=" + syn);
        LogToFile.d(LogToFile.LOG_COM, "查询的yn=" + syn, "M810");
        String[] selectionArgs = {syn + ""};
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "yn=? ", selectionArgs, null, null, null, null);
        if (cur != null && cur.getCount() > 0) {
            while (cur.moveToNext()) {
                int i = 0;
                while (true) {
                    if (i < cur.getCount()) {
                        cur.moveToPosition(i);
                        int stock = cur.getInt(cur.getColumnIndex(GoodsData.STOCK));
                        if (stock <= 0) {
                            i++;
                        } else {
                            isHaveGone = stock;
                            break;
                        }
                    }
                }
            }
        }
        if (-1 == isHaveGone) {
            DataUtil.updateStock(this.mcontext, syn, isHaveGone);
            for (GoodsDataModel d : data) {
                if (d.getYn() == syn) {
                    d.setHaveGone(true);
                }
            }
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return isHaveGone <= 0;
    }

    public void get_Categroy_Data(List<CategroyDataModel> list) {
        if (list != null) {
            list.clear();
        } else {
            list = new ArrayList();
        }
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Cursor cur = db.rawQuery("select * from goods_catpy", null);
        if (cur != null && cur.getCount() > 0) {
            while (cur.moveToNext()) {
                try {
                    int id = cur.getInt(cur.getColumnIndex(GoodsData.CATEGORYID));
                    String category_name = cur.getString(cur.getColumnIndex("category_name"));
                    int boxId = cur.getInt(cur.getColumnIndex("boxId"));
                    CategroyDataModel c = new CategroyDataModel();
                    if (id == 0) {
                        c.setSelect(true);
                    }
                    c.setBoxId(boxId);
                    c.setId(id);
                    c.setCategory_name(category_name);
                    list.add(c);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cur.close();
        }
    }

    public void insert_Categroy_Data(CategroyDataModel c) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("boxId", Integer.valueOf(c.getBoxId()));
        contentValues.put("category_name", c.getCategory_name());
        contentValues.put(GoodsData.CATEGORYID, Integer.valueOf(c.getId()));
        db.insert(DataSQLiteHelper.TB_NAME_GOODSCATPY, null, contentValues);
        db.close();
    }

    /* JADX WARN: Removed duplicated region for block: B:44:0x0231  */
    /* JADX WARN: Removed duplicated region for block: B:50:0x023c  */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 3 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.util.List<en.openvem.standardv2.model.GoodsDataModel> get_GoodsData_Data(int r40, java.util.List<en.openvem.standardv2.model.GoodsDataModel> r41) throws java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 718
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.mysqlite.installdata.DataSql.get_GoodsData_Data(int, java.util.List):java.util.List");
    }

    public void clearGoodsSql() throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        db.execSQL("DELETE FROM goods_data");
        db.close();
    }

    public void clearGoodsCategorySql() throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        db.execSQL("DELETE FROM goods_catpy");
        db.close();
    }

    public void clearSql(String tab) throws SQLException {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        db.execSQL("DELETE FROM " + tab);
        db.close();
    }

    public void insertGoodsSql(ContentValues values) {
        try {
            SQLiteDatabase db = this.dbHelper.getReadableDatabase();
            db.insertWithOnConflict(DataSQLiteHelper.TB_NAME_GOODSDATA, null, values, 4);
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<GoodsCodeDataModel> getGoodsCode(List<GoodsCodeDataModel> list) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Cursor cur = db.rawQuery("select * from goods_data Order by code+0", null);
        if (cur != null && cur.getCount() > 0) {
            while (cur.moveToNext()) {
                for (int i = 0; i < cur.getCount(); i++) {
                    cur.moveToPosition(i);
                    String code = cur.getString(cur.getColumnIndex("code"));
                    String display_code = cur.getString(cur.getColumnIndex("display_code"));
                    int yn = cur.getInt(cur.getColumnIndex(GoodsData.Yn));
                    int box_id = cur.getInt(cur.getColumnIndex(GoodsData.BOX_ID));
                    GoodsCodeDataModel goodsDataModel = new GoodsCodeDataModel();
                    goodsDataModel.setCode(code);
                    goodsDataModel.setBox_id(box_id);
                    goodsDataModel.setDisplay_code(display_code);
                    goodsDataModel.setYn(yn);
                    list.add(goodsDataModel);
                }
            }
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return list;
    }

    public GoodsDataModel getGoodsCode(String code, int boxId) {
        if (this.dbHelper == null) {
            Log.e("TAG", "getFloorType==error");
        }
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        String[] selectionArgs = {code, boxId + ""};
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "code=? and box_id=?", selectionArgs, null, null, null, null);
        GoodsDataModel g = null;
        if (cur != null) {
            int floor_type = 0;
            int is_lift_platform = 0;
            int is_drop_check = 0;
            g = new GoodsDataModel();
            while (cur.moveToNext()) {
                floor_type = cur.getInt(cur.getColumnIndex(GoodsData.FLOOR_TYPE));
                is_lift_platform = cur.getInt(cur.getColumnIndex(GoodsData.IS_LIFT_PLATFORM));
                is_drop_check = cur.getInt(cur.getColumnIndex(GoodsData.IS_DROP_CHECK));
            }
            g.setFloor_type(floor_type);
            g.setIs_drop_check(is_drop_check);
            g.setIs_lift_platform(is_lift_platform);
            cur.close();
        }
        db.close();
        return g;
    }

    public List<GoodsCodeDataModel> getGoodsCode(int boxId, List<GoodsCodeDataModel> list) {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Cursor cur = db.rawQuery("select * from goods_data Order by code+0", null);
        if (cur != null && cur.getCount() > 0) {
            while (cur.moveToNext()) {
                for (int i = 0; i < cur.getCount(); i++) {
                    cur.moveToPosition(i);
                    String code = cur.getString(cur.getColumnIndex("code"));
                    String display_code = cur.getString(cur.getColumnIndex("display_code"));
                    int yn = cur.getInt(cur.getColumnIndex(GoodsData.Yn));
                    int box_id = cur.getInt(cur.getColumnIndex(GoodsData.BOX_ID));
                    if (box_id == boxId) {
                        GoodsCodeDataModel goodsDataModel = new GoodsCodeDataModel();
                        goodsDataModel.setCode(code);
                        goodsDataModel.setDisplay_code(display_code);
                        goodsDataModel.setYn(yn);
                        goodsDataModel.setBox_id(box_id);
                        list.add(goodsDataModel);
                    }
                }
            }
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return list;
    }

    public boolean onKeyFull() {
        SQLiteDatabase db = this.dbHelper.getReadableDatabase();
        Cursor cur = db.rawQuery("select * from goods_data", null);
        if (cur != null && cur.getCount() > 0) {
            while (cur.moveToNext()) {
                for (int i = 0; i < cur.getCount(); i++) {
                    cur.moveToPosition(i);
                    int volume = cur.getInt(cur.getColumnIndex(GoodsData.VOLUME));
                    String code = cur.getString(cur.getColumnIndex("code"));
                    ContentValues values = new ContentValues();
                    values.put(GoodsData.STOCK, Integer.valueOf(volume));
                    int result = db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, "code = ?", new String[]{code});
                    if (result == 0) {
                        cur.close();
                        db.close();
                        return false;
                    }
                }
            }
        }
        if (cur != null) {
            cur.close();
        }
        db.close();
        return true;
    }

    public void Close() {
        DataSQLiteHelper dataSQLiteHelper = this.dbHelper;
        if (dataSQLiteHelper != null) {
            dataSQLiteHelper.close();
        }
    }
}
