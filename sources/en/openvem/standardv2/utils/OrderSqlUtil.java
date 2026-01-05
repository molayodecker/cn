package en.openvem.standardv2.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.OrderData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;

/* loaded from: classes3.dex */
public class OrderSqlUtil {
    private static String TAG = "OrderSqlUtil";

    public static void insertSql(Context context, String order_tag, String goods_code, String goods_name, int goods_number, String goods_price, String goods_pay_price, int delive_status, String order_time, String pay_status, int update_status, int is_cart, int order_numer, String update_time, int goods_id, String display_code) {
        ContentValues values = new ContentValues();
        values.put(OrderData.ORDER_TAG, order_tag);
        values.put("goods_code", goods_code);
        values.put("display_code", display_code);
        values.put("goods_name", goods_name);
        values.put("goods_number", Integer.valueOf(goods_number));
        values.put("goods_price", goods_price);
        values.put("goods_pay_price", goods_pay_price);
        values.put("deliver_status", Integer.valueOf(delive_status));
        values.put("order_time", order_time);
        values.put("pay_status", pay_status);
        values.put("update_status", Integer.valueOf(update_status));
        values.put("order_number", Integer.valueOf(order_numer));
        values.put("is_cart", Integer.valueOf(is_cart));
        values.put("update_time", update_time);
        values.put("goods_id", Integer.valueOf(goods_id));
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        Long sql_status = Long.valueOf(db.insert(DataSQLiteHelper.TB_NAME_ORDER, null, values));
        if (sql_status.longValue() != 0) {
            ConfigUtil.order_tag = order_tag;
            Log.d(TAG, sql_status + "--insertSql");
        }
        db.close();
    }

    public static void updateSql(Context context, String order_tag, String tab_name, String tab_msg) {
        ContentValues values = new ContentValues();
        values.put(tab_name, tab_msg);
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        db.update(DataSQLiteHelper.TB_NAME_ORDER, values, "order_tag = ?", new String[]{order_tag});
        db.close();
    }

    public static void updateSql(Context context, String order_tag, String order_number, String tab_name, int tab_msg) {
        ContentValues values = new ContentValues();
        values.put(tab_name, Integer.valueOf(tab_msg));
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_ORDER, values, "order_tag = ? and order_number =?", new String[]{order_tag, order_number});
        if (status != 0) {
            Log.i(TAG, status + "--updateSql" + order_number);
        }
        db.close();
    }

    public static void updateSql(Context context, String order_tag, String tab_name, int tab_msg) {
        ContentValues values = new ContentValues();
        values.put(tab_name, Integer.valueOf(tab_msg));
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_ORDER, values, "order_tag = ?", new String[]{order_tag});
        if (status != 0) {
            Log.i(TAG, status + "==updateSql");
        }
        db.close();
    }
}
