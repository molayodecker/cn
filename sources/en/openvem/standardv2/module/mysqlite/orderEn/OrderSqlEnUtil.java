package en.openvem.standardv2.module.mysqlite.orderEn;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class OrderSqlEnUtil {
    private static String TAG = "OrderSqlEnUtil";
    private static OrderSqlEnUtil instance;
    ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();

    public static OrderSqlEnUtil getInstance() {
        if (instance == null) {
            instance = new OrderSqlEnUtil();
        }
        return instance;
    }

    public synchronized void insertSql(final Context context, final List<GoodsDataModel> data, final OrderMainEnBean orderMainEnBean) {
        int order_number = 0;
        double totalprice = 0.0d;
        char c = 0;
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int size = data.size();
        Log.e(TAG, "data.size:" + size);
        int j = 0;
        while (j < size) {
            int i = 0;
            while (i < data.get(j).getGoods_num()) {
                ContentValues goodsValues = new ContentValues();
                goodsValues.put("order_no", orderMainEnBean.getOrder_no());
                goodsValues.put("order_time", orderMainEnBean.getOrder_time());
                goodsValues.put("order_detailed_time", orderMainEnBean.getOrder_detailed_time());
                goodsValues.put("goods_id", Integer.valueOf(data.get(j).getGoods_id()));
                goodsValues.put("goods_code", data.get(j).getCode());
                goodsValues.put("display_code", data.get(j).getDisplay_code());
                goodsValues.put("goods_name", data.get(j).getGoods_name());
                int num = j + 1;
                goodsValues.put("goods_number", Integer.valueOf(num));
                goodsValues.put("goods_price", data.get(j).getSell_price());
                goodsValues.put("deliver_status", (Integer) 2);
                String[] strArr = new String[1];
                strArr[c] = orderMainEnBean.getOrder_no();
                if (1 > db.update(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, goodsValues, "order_no = ?", strArr)) {
                    db.insert(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, null, goodsValues);
                }
                double d = Double.parseDouble(data.get(j).getSell_price());
                double goods_num = data.get(j).getGoods_num();
                Double.isNaN(goods_num);
                Double cny = Double.valueOf(d * goods_num);
                totalprice += cny.doubleValue();
                order_number++;
                i++;
                c = 0;
            }
            j++;
            c = 0;
        }
        ContentValues mainValues = new ContentValues();
        DecimalFormat df = new DecimalFormat("0.00");
        String CNY = df.format(totalprice).replaceAll(",", ".");
        String goods_price = TextUtils.isEmpty(orderMainEnBean.getGoods_price()) ? CNY : orderMainEnBean.getGoods_price();
        String goods_pay_price = TextUtils.isEmpty(orderMainEnBean.getGoods_pay_price()) ? CNY : orderMainEnBean.getGoods_pay_price();
        mainValues.put("goods_price", goods_price);
        mainValues.put("order_no", orderMainEnBean.getOrder_no());
        mainValues.put("order_number", Integer.valueOf(order_number));
        mainValues.put("is_cart", Integer.valueOf(orderMainEnBean.getIs_cart()));
        mainValues.put("goods_pay_price", goods_pay_price);
        mainValues.put("order_time", orderMainEnBean.getOrder_time());
        mainValues.put("order_detailed_time", orderMainEnBean.getOrder_detailed_time());
        mainValues.put("pay_status", orderMainEnBean.getPay_status());
        mainValues.put("update_status", (Integer) 1);
        mainValues.put("update_time", orderMainEnBean.getUpdate_time());
        if (1 > db.update(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, mainValues, "order_no = ?", new String[]{orderMainEnBean.getOrder_no()})) {
            Long sql_status = Long.valueOf(db.insert(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, null, mainValues));
            if (sql_status.longValue() != 0) {
                Log.d(TAG, sql_status + "--insertSql");
            }
        }
        db.close();
    }

    public void insertPickSql(final Context context, final List<Map<String, Object>> data, final OrderMainEnBean orderMainEnBean) {
        List<Map<String, Object>> list = data;
        int order_number = 0;
        double totalprice = 0.0d;
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int i = 0;
        while (i < data.size()) {
            ContentValues goodsValues = new ContentValues();
            goodsValues.put("order_no", orderMainEnBean.getOrder_no());
            goodsValues.put("order_time", orderMainEnBean.getOrder_time());
            goodsValues.put("order_detailed_time", orderMainEnBean.getOrder_detailed_time());
            int goods_id = ((Integer) list.get(i).get("goods_id")).intValue();
            String code = (String) list.get(i).get("code");
            String display_code = (String) list.get(i).get("display_code");
            String goods_name = (String) list.get(i).get("goods_name");
            String sell_price = (String) list.get(i).get(GoodsData.SHELLPRICE);
            goodsValues.put("goods_id", Integer.valueOf(goods_id));
            goodsValues.put("goods_code", code);
            goodsValues.put("display_code", display_code);
            goodsValues.put("goods_name", goods_name);
            goodsValues.put("goods_number", (Integer) 1);
            goodsValues.put("goods_price", sell_price);
            goodsValues.put("deliver_status", (Integer) 2);
            db.insert(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, null, goodsValues);
            order_number++;
            Double cny = Double.valueOf(Double.parseDouble(sell_price));
            totalprice += cny.doubleValue();
            i++;
            list = data;
        }
        ContentValues mainValues = new ContentValues();
        DecimalFormat df = new DecimalFormat("0.00");
        String CNY = df.format(totalprice).replaceAll(",", ".");
        mainValues.put("goods_price", CNY);
        mainValues.put("order_no", orderMainEnBean.getOrder_no());
        mainValues.put("order_number", Integer.valueOf(order_number));
        mainValues.put("is_cart", Integer.valueOf(orderMainEnBean.getIs_cart()));
        mainValues.put("goods_pay_price", CNY);
        mainValues.put("order_time", orderMainEnBean.getOrder_time());
        mainValues.put("order_detailed_time", orderMainEnBean.getOrder_detailed_time());
        mainValues.put("pay_status", orderMainEnBean.getPay_status());
        mainValues.put("update_status", (Integer) 1);
        mainValues.put("update_time", orderMainEnBean.getUpdate_time());
        Long sql_status = Long.valueOf(db.insert(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, null, mainValues));
        if (sql_status.longValue() != 0) {
            Log.d(TAG, sql_status + "--insertSql");
        }
        db.close();
    }

    public void updateOrderMainTimeAndStatus(final Context context, final String order_no, final String update_time, final int update_status) {
        if (TextUtils.isEmpty(order_no)) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("update_time", update_time);
        values.put("update_status", Integer.valueOf(update_status));
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        db.update(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, values, "order_no = ?", new String[]{order_no});
        db.close();
    }

    public void updateDeliverSuccess(final Context context, final String order_no, final String order_number, final int deliver_status) {
        if (TextUtils.isEmpty(order_no)) {
            return;
        }
        ContentValues values = new ContentValues();
        values.put("deliver_status", Integer.valueOf(deliver_status));
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, values, "order_no = ? and goods_number =?", new String[]{order_no, order_number});
        if (status != 0) {
            Log.i(TAG, status + "--updateSql" + order_number + ",order_no:" + order_no);
            doUpdateDeliver(context, order_no);
        }
        db.close();
    }

    public List<OrderGoodsEnBean> getGoodsData(Context context, String order_select_no) {
        List<OrderGoodsEnBean> data = new ArrayList<>();
        String selection = "order_no=?";
        String[] selectionArgs = {order_select_no};
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, null, "order_no=?", selectionArgs, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                int id = cur.getInt(cur.getColumnIndex("id"));
                int goods_id = cur.getInt(cur.getColumnIndex("goods_id"));
                String order_detailed_time = cur.getString(cur.getColumnIndex("order_detailed_time"));
                String goods_name = cur.getString(cur.getColumnIndex("goods_name"));
                String goods_code = cur.getString(cur.getColumnIndex("goods_code"));
                String code = cur.getString(cur.getColumnIndex("display_code"));
                String order_select_time = cur.getString(cur.getColumnIndex("order_time"));
                String order_no = cur.getString(cur.getColumnIndex("order_no"));
                String display_code = TextUtils.isEmpty(code) ? goods_code : code;
                String str = TAG;
                String[] selectionArgs2 = selectionArgs;
                StringBuilder sb = new StringBuilder();
                String selection2 = selection;
                sb.append("code :");
                sb.append(goods_code);
                sb.append("display_code :");
                sb.append(code);
                Log.i(str, sb.toString());
                int deliver_status = cur.getInt(cur.getColumnIndex("deliver_status"));
                int goods_number = cur.getInt(cur.getColumnIndex("goods_number"));
                String goods_price = cur.getString(cur.getColumnIndex("goods_price"));
                OrderGoodsEnBean orderModel = new OrderGoodsEnBean();
                orderModel.setId(id);
                orderModel.setOrder_no(order_no);
                orderModel.setOrder_detailed_time(order_detailed_time);
                orderModel.setGoods_id(goods_id);
                orderModel.setGoods_name(goods_name);
                orderModel.setGoods_code(goods_code);
                orderModel.setDisplay_code(display_code);
                orderModel.setDeliver_status(deliver_status);
                orderModel.setGoods_number(goods_number);
                orderModel.setGoods_price(goods_price);
                orderModel.setOrder_time(order_select_time);
                data.add(orderModel);
                selectionArgs = selectionArgs2;
                selection = selection2;
            }
            cur.close();
        }
        db.close();
        return data;
    }

    public String getGoodsName(Context context, String order_select_no) {
        String name = "";
        String[] selectionArgs = {order_select_no};
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, null, "order_no=?", selectionArgs, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                String goods_name = cur.getString(cur.getColumnIndex("goods_name")) + "\n";
                name = name + goods_name;
            }
            cur.close();
        }
        db.close();
        return name;
    }

    /*  JADX ERROR: Types fix failed
        jadx.core.utils.exceptions.JadxOverflowException: Type inference error: updates count limit reached
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:96)
        */
    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 12 */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    public void updateBatchOrder(final android.content.Context r41) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 731
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil.updateBatchOrder(android.content.Context):void");
    }

    public void doUpdateOrder(final Context context) {
        ScheduledExecutorService scheduledUpload = Executors.newSingleThreadScheduledExecutor();
        scheduledUpload.scheduleAtFixedRate(new Runnable() { // from class: en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil.1
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                OrderSqlEnUtil.this.updateBatchOrder(context);
                Log.e(OrderSqlEnUtil.TAG, "更新订单123213:doUpdateOrder ");
            }
        }, 0L, 3L, TimeUnit.MINUTES);
    }

    private void doUpdateDeliver(final Context context, final String order_no) {
        ScheduledExecutorService scheduledUpload = Executors.newSingleThreadScheduledExecutor();
        scheduledUpload.execute(new Runnable() { // from class: en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil.2
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                OrderSqlEnUtil.this.updateDeliver(context, order_no);
                Log.e(OrderSqlEnUtil.TAG, "更新订单123213:doUpdateDeliver ");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public void updateDeliver(final Context context, String order_no) throws JSONException {
        SQLiteDatabase db;
        Cursor cur;
        String display_code;
        String pay_time;
        int goods_num;
        String created_at;
        String goods_price;
        String cost_price;
        int category_id;
        String pay_amount;
        int deliver_status;
        String goods_unit_name;
        Context context2 = context;
        String str = order_no;
        String str2 = "deliver_status";
        String str3 = "goods_price";
        SQLiteDatabase db2 = context2.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        String[] selectionArgs = {str};
        Cursor cur2 = db2.query(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, null, "order_no=?", selectionArgs, null, null, null, null);
        if (cur2 == null) {
            db = db2;
        } else {
            String goods_price2 = ConfigUtil.WX_FACE_YONG;
            JSONArray batchData = new JSONArray();
            while (cur2.moveToNext()) {
                JSONObject jSONObject = new JSONObject();
                int order_amount = cur2.getInt(cur2.getColumnIndex("order_number"));
                String created_at2 = cur2.getString(cur2.getColumnIndex("order_detailed_time"));
                String[] selectionArgs2 = selectionArgs;
                String pay_amount2 = cur2.getString(cur2.getColumnIndex("goods_pay_price"));
                JSONArray jSONArray = batchData;
                String str4 = str2;
                String pay_code = cur2.getString(cur2.getColumnIndex("pay_status"));
                String pay_status = str3;
                String pay_time2 = cur2.getString(cur2.getColumnIndex("order_detailed_time"));
                try {
                    jSONObject.put("pay_status", goods_price2);
                    jSONObject.put("order_no", str);
                    jSONObject.put("order_amount", order_amount);
                    jSONObject.put("created_at", created_at2);
                    jSONObject.put("pay_amount", pay_amount2);
                    jSONObject.put("pay_code", pay_code);
                    jSONObject.put("pay_time", pay_time2);
                    jSONObject.put("order_status", 6);
                    JSONArray goods_list = new JSONArray();
                    try {
                        String[] selectionArgs_en = new String[1];
                        try {
                            selectionArgs_en[0] = str;
                            int order_amount2 = order_amount;
                            try {
                                Cursor cur_en_goods = db2.query(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, null, "order_no=?", selectionArgs_en, null, null, null, null);
                                if (cur_en_goods != null) {
                                    while (cur_en_goods.moveToNext()) {
                                        JSONObject goods_list_data = new JSONObject();
                                        String code = cur_en_goods.getString(cur_en_goods.getColumnIndex("goods_code"));
                                        DataSql dataSql = new DataSql(context2);
                                        GoodsDataModel data = dataSql.getCodeGoods(code);
                                        dataSql.Close();
                                        int goods_id = cur_en_goods.getInt(cur_en_goods.getColumnIndex("goods_id"));
                                        String goods_name = cur_en_goods.getString(cur_en_goods.getColumnIndex("goods_name"));
                                        String image_url = data.getImage_url();
                                        int order_amount3 = order_amount2;
                                        try {
                                            display_code = cur_en_goods.getString(cur_en_goods.getColumnIndex("display_code"));
                                            pay_time = pay_time2;
                                            try {
                                                goods_num = cur_en_goods.getInt(cur_en_goods.getColumnIndex("goods_number"));
                                                created_at = created_at2;
                                                created_at2 = pay_status;
                                                pay_status = goods_price2;
                                                try {
                                                    goods_price = cur_en_goods.getString(cur_en_goods.getColumnIndex(created_at2));
                                                    cost_price = data.getOriginal_price();
                                                    category_id = data.getCategory_id();
                                                    pay_amount = pay_amount2;
                                                    pay_amount2 = str4;
                                                    str4 = db2;
                                                    try {
                                                        deliver_status = cur_en_goods.getInt(cur_en_goods.getColumnIndex(pay_amount2));
                                                        goods_unit_name = data.getGoods_unit_name();
                                                        cur = cur2;
                                                    } catch (Exception e) {
                                                        e = e;
                                                        cur = cur2;
                                                    }
                                                } catch (Exception e2) {
                                                    e = e2;
                                                    cur = cur2;
                                                    pay_amount2 = str4;
                                                    str4 = db2;
                                                }
                                            } catch (Exception e3) {
                                                e = e3;
                                                cur = cur2;
                                                pay_amount2 = str4;
                                                created_at2 = pay_status;
                                                str4 = db2;
                                                pay_status = goods_price2;
                                            }
                                        } catch (Exception e4) {
                                            e = e4;
                                            cur = cur2;
                                            pay_amount2 = str4;
                                            created_at2 = pay_status;
                                            str4 = db2;
                                            pay_status = goods_price2;
                                        }
                                        try {
                                            goods_list_data.put("goods_id", goods_id);
                                            goods_list_data.put("goods_name", goods_name);
                                            goods_list_data.put("code", code);
                                            goods_list_data.put("display_code", display_code);
                                            goods_list_data.put(created_at2, goods_price);
                                            goods_list_data.put(pay_amount2, deliver_status);
                                            data.getHttp_image_url();
                                            goods_list_data.put(GoodsData.IMAGEURL, image_url);
                                            goods_list_data.put("goods_num", goods_num);
                                            goods_list_data.put("cost_price", cost_price);
                                            goods_list_data.put(GoodsData.CATEGORYID, category_id);
                                            goods_list_data.put(GoodsData.GOODSUNITNAME, goods_unit_name);
                                            goods_list.put(goods_list_data);
                                            context2 = context;
                                            order_amount2 = order_amount3;
                                            db2 = str4;
                                            goods_price2 = pay_status;
                                            pay_time2 = pay_time;
                                            cur2 = cur;
                                            pay_status = created_at2;
                                            str4 = pay_amount2;
                                            created_at2 = created_at;
                                            pay_amount2 = pay_amount;
                                        } catch (Exception e5) {
                                            e = e5;
                                            e.printStackTrace();
                                            jSONArray.put(jSONObject);
                                            str = order_no;
                                            batchData = jSONArray;
                                            str3 = created_at2;
                                            str2 = pay_amount2;
                                            selectionArgs = selectionArgs2;
                                            db2 = str4;
                                            goods_price2 = pay_status;
                                            cur2 = cur;
                                            context2 = context;
                                        }
                                    }
                                    cur = cur2;
                                    pay_amount2 = str4;
                                    created_at2 = pay_status;
                                    str4 = db2;
                                    pay_status = goods_price2;
                                    cur_en_goods.close();
                                } else {
                                    cur = cur2;
                                    pay_amount2 = str4;
                                    created_at2 = pay_status;
                                    str4 = db2;
                                    pay_status = goods_price2;
                                }
                                jSONObject.put("goods_list", goods_list);
                            } catch (Exception e6) {
                                e = e6;
                                cur = cur2;
                                pay_amount2 = str4;
                                created_at2 = pay_status;
                                str4 = db2;
                                pay_status = goods_price2;
                            }
                        } catch (Exception e7) {
                            e = e7;
                            cur = cur2;
                            pay_amount2 = str4;
                            created_at2 = pay_status;
                            str4 = db2;
                            pay_status = goods_price2;
                            e.printStackTrace();
                            jSONArray.put(jSONObject);
                            str = order_no;
                            batchData = jSONArray;
                            str3 = created_at2;
                            str2 = pay_amount2;
                            selectionArgs = selectionArgs2;
                            db2 = str4;
                            goods_price2 = pay_status;
                            cur2 = cur;
                            context2 = context;
                        }
                    } catch (Exception e8) {
                        e = e8;
                        cur = cur2;
                        pay_amount2 = str4;
                        created_at2 = pay_status;
                    }
                } catch (Exception e9) {
                    e = e9;
                    cur = cur2;
                    pay_amount2 = str4;
                    created_at2 = pay_status;
                    str4 = db2;
                    pay_status = goods_price2;
                }
                jSONArray.put(jSONObject);
                str = order_no;
                batchData = jSONArray;
                str3 = created_at2;
                str2 = pay_amount2;
                selectionArgs = selectionArgs2;
                db2 = str4;
                goods_price2 = pay_status;
                cur2 = cur;
                context2 = context;
            }
            db = db2;
            cur2.close();
        }
        db.close();
    }
}
