package en.openvem.standardv2.module.mysqlite.installdata;

import android.content.ContentValues;
import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;

/* loaded from: classes3.dex */
public class DataSQLiteHelper extends SQLiteOpenHelper {
    public static final String TB_NAME_CONFIG = "tab_config";
    public static final String TB_NAME_FLOOR = "floor";
    public static final String TB_NAME_GOODSCATPY = "goods_catpy";
    public static final String TB_NAME_GOODSDATA = "goods_data";
    public static final String TB_NAME_INSTALL = "installname";
    public static final String TB_NAME_ORDER = "tab_order_first";
    public static final String TB_NAME_ORDER_EN_GOODS = "tab_order_goods_en";
    public static final String TB_NAME_ORDER_EN_MAIN = "tab_order_main_en";
    public static final String TB_NAME_PAY_STATUS = "tab_pay_status";
    public static final String TB_NAME_PLATFORM = "platform";
    public static final String TB_NAME_SYSTEM = "system";
    public static final String TB_VIDEO = "tab_video";
    private String CONFIG;
    private String FLOORNAME;
    private String GOODSCATPY;
    private String GOODSDATA;
    private String INSTALLNAME;
    private String ORDERDATA;
    private String ORDER_GOODS_EN_DATA;
    private String ORDER_MAIN_EN_DATA;
    private String PAY_STATUS;
    private String PLATFORMNAME;
    private String SYSTEMNAME;
    private String TAG;
    private String VIDEO;

    public DataSQLiteHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
        this.FLOORNAME = "CREATE TABLE IF NOT EXISTS floor(id integer primary key,temperature varchar, code varchar, command varchar)";
        this.CONFIG = "CREATE TABLE IF NOT EXISTS tab_config(id integer primary key,key varchar, value varchar, data varchar)";
        this.VIDEO = "CREATE TABLE IF NOT EXISTS tab_video(id integer primary key,json_msg varchar, value varchar, data varchar)";
        this.GOODSCATPY = "CREATE TABLE IF NOT EXISTS goods_catpy(id integer primary key,category_id integer, category_name varchar, boxId integer)";
        this.INSTALLNAME = "CREATE TABLE IF NOT EXISTS installname(id integer primary key,merchantaccount varchar, machinename varchar, installpassword varchar,machine_no varchar,production_time varchar,install_url varchar,installId integer,is_tem integer,is_hum integer,floor_num integer,installstatus integer)";
        this.PAY_STATUS = "CREATE TABLE IF NOT EXISTS tab_pay_status(id integer primary key,cash_status integer, coupons_status integer, scan_status integer,vip_status integer)";
        this.GOODSDATA = "CREATE TABLE IF NOT EXISTS goods_data(id integer primary key,goods_id integer, status integer,sell_price varchar,original_price varchar,stock integer,volume integer,code varchar,display_code varchar,goods_name varchar,market_price varchar,image_url varchar,image_url_2 varchar,image_name varchar,category_id integer,seckill_price varchar,xn integer,yn integer,floor_type integer,is_seckill integer,is_lift_platform integer,is_drop_check integer,box_id integer,EXT1 varchar,EXT2 varchar,EXT3 varchar,EXT4 varchar,EXT5 varchar,EXT6 varchar,EXT7 varchar,goods_unit_name varchar)";
        this.SYSTEMNAME = "CREATE TABLE IF NOT EXISTS system(id integer primary key,phone varchar, core_com varchar, iccard_com varchar, plat_form_com varchar,shopping_status integer,template_id integer,is_temperature integer,is_humidity integer,is_shipment integer,drive_code varchar,traffic varchar,traffic_use varchar,delivery_way integer,sort_type varchar,shopping_way integer)";
        this.ORDERDATA = "CREATE TABLE IF NOT EXISTS tab_order_first(id integer primary key,order_tag varchar, goods_code varchar, display_code varchar, goods_name varchar, goods_number integer, goods_id integer, goods_price varchar, goods_pay_price varchar, deliver_status integer, order_time varchar, pay_status varchar, update_status integer, order_number integer, is_cart integer, update_time varchar)";
        this.ORDER_MAIN_EN_DATA = "CREATE TABLE IF NOT EXISTS tab_order_main_en(id integer primary key,order_no varchar, order_number integer, is_cart integer, goods_price varchar, goods_pay_price varchar, order_time varchar, order_detailed_time varchar, pay_status varchar, update_status integer, update_time varchar)";
        this.ORDER_GOODS_EN_DATA = "CREATE TABLE IF NOT EXISTS tab_order_goods_en(id integer primary key,order_no varchar, order_time varchar, order_detailed_time varchar, goods_id integer, goods_code varchar, display_code varchar, goods_name varchar, goods_price varchar, goods_number integer, deliver_status integer)";
        this.PLATFORMNAME = "CREATE TABLE IF NOT EXISTS platform(id integer primary key,platform_status integer, start_distance integer, stopover_time integer, distance_one integer, distance_two integer, distance_three integer, distance_four integer, distance_five integer, distance_six integer, stanby_time integer)";
        this.TAG = "DataSQLiteHelper";
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) throws SQLException {
        db.execSQL(this.INSTALLNAME);
        db.execSQL(this.VIDEO);
        db.execSQL(this.GOODSCATPY);
        db.execSQL(this.GOODSDATA);
        db.execSQL(this.SYSTEMNAME);
        db.execSQL(this.PLATFORMNAME);
        db.execSQL(this.FLOORNAME);
        db.execSQL(this.CONFIG);
        db.execSQL(this.ORDERDATA);
        db.execSQL(this.ORDER_MAIN_EN_DATA);
        db.execSQL(this.ORDER_GOODS_EN_DATA);
        db.execSQL(this.PAY_STATUS);
        Log.i(this.TAG, "onCreate");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) throws SQLException {
        if (oldVersion < 4) {
            if (oldVersion < 3) {
                if (oldVersion < 2) {
                    db.execSQL("Alter table tab_order_first add column display_code varchar ");
                }
                db.execSQL("Alter table system add column is_shipment integer ");
                ContentValues contentValues = new ContentValues();
                contentValues.put(SystemData.IS_SHIPMENT, (Integer) 0);
                db.update(TB_NAME_SYSTEM, contentValues, null, null);
            }
            db.execSQL("Alter table goods_data add column is_lift_platform integer ");
            db.execSQL("Alter table goods_data add column is_drop_check integer ");
            db.execSQL("Alter table goods_data add column box_id integer ");
            db.execSQL("Alter table goods_data add column EXT1 varchar ");
            db.execSQL("Alter table goods_data add column EXT2 varchar ");
            db.execSQL("Alter table goods_data add column EXT3 varchar ");
            db.execSQL("Alter table goods_data add column EXT4 varchar ");
            db.execSQL("Alter table goods_data add column EXT5 varchar ");
            db.execSQL("Alter table goods_data add column EXT6 varchar ");
            db.execSQL("Alter table goods_data add column EXT7 varchar ");
        }
        onCreate(db);
    }

    public void creat(SQLiteDatabase db) throws SQLException {
        db.execSQL(this.INSTALLNAME);
        db.execSQL(this.VIDEO);
        db.execSQL(this.GOODSCATPY);
        db.execSQL(this.GOODSDATA);
        db.execSQL(this.SYSTEMNAME);
        db.execSQL(this.PLATFORMNAME);
        db.execSQL(this.FLOORNAME);
        db.execSQL(this.CONFIG);
        db.execSQL(this.ORDERDATA);
        db.execSQL(this.ORDER_MAIN_EN_DATA);
        db.execSQL(this.ORDER_GOODS_EN_DATA);
        db.execSQL(this.PAY_STATUS);
    }

    public void deleteTB(SQLiteDatabase db) throws SQLException {
        db.execSQL("DROP TABLE IF EXISTS installname");
        creat(db);
    }

    public void deleteGoodsTB(SQLiteDatabase db) throws SQLException {
        db.execSQL("DROP TABLE IF EXISTS goods_data");
        creat(db);
    }

    public void deleteOrderTB(SQLiteDatabase db) throws SQLException {
        db.execSQL("DROP TABLE IF EXISTS tab_order_main_en");
        db.execSQL("DROP TABLE IF EXISTS tab_order_goods_en");
        creat(db);
    }

    public void emptyTB(SQLiteDatabase db) throws SQLException {
        db.execSQL("DELETE FROM installname");
    }

    public void updateColumn(SQLiteDatabase db, String oldColumn, String newColumn, String typeColumn) throws SQLException {
        try {
            db.execSQL("ALTER TABLE installname CHANGE " + oldColumn + " " + newColumn + " " + typeColumn);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
