package en.openvem.standardv2.presenter;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import en.openvem.standardv2.module.adapter.order.SecondaryListAdapter;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderGoodsEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.ui.ItemOrderView;
import en.openvem.standardv2.utils.DateUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemOrderPresenter {
    public static final int ORDER_CASH = 2;
    public static final int ORDER_DATE = 4;
    public static final int ORDER_ERROR = 3;
    public static final int ORDER_SCAN = 1;
    public static final int ORDER_TOTAL = 0;
    private Context context;
    private List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> data;
    private ItemOrderView itemOrderView;
    private String TAG = getClass().getSimpleName();
    private Thread thread = null;
    private String[] names = new String[5];
    private Handler handler = new Handler(Looper.myLooper());

    public ItemOrderPresenter(Context context, ItemOrderView itemOrderView) {
        this.itemOrderView = itemOrderView;
        this.context = context;
    }

    public void initView() {
        String[] strArr = this.names;
        strArr[0] = "All orders";
        strArr[1] = "Mobile payment";
        strArr[2] = "Cash payments";
        strArr[3] = "error orders";
        strArr[4] = DateUtil.getDateString();
        this.itemOrderView.initView(this.names);
    }

    public void setIndicatorViewNotifyData(String name) {
        this.names[4] = name;
        this.itemOrderView.orderIndicatorViewNotifyDataSetChanged();
    }

    public void getOrderData(final int postion, final String startTime, final String endTime) {
        this.itemOrderView.hide_List_View();
        Log.e(this.TAG, "postion==" + postion);
        Thread thread = new Thread(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemOrderPresenter.1
            @Override // java.lang.Runnable
            public void run() {
                switch (postion) {
                    case 0:
                        ItemOrderPresenter.this.select_Order();
                        break;
                    case 1:
                        ItemOrderPresenter.this.select_Scan_Order("alipay_wechat");
                        break;
                    case 2:
                        ItemOrderPresenter.this.select_Scan_Order("coin");
                        break;
                    case 3:
                        ItemOrderPresenter.this.select_Error_Order(1);
                        break;
                    case 4:
                        if (!TextUtils.isEmpty(startTime) && !TextUtils.isEmpty(endTime)) {
                            ItemOrderPresenter.this.selectData(startTime, endTime);
                            break;
                        }
                        break;
                }
                if (ItemOrderPresenter.this.data.size() > 0) {
                    Collections.reverse(ItemOrderPresenter.this.data);
                }
                ItemOrderPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemOrderPresenter.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ItemOrderPresenter.this.itemOrderView.setItem_order_list_view(ItemOrderPresenter.this.data);
                    }
                });
            }
        });
        this.thread = thread;
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void select_Order() {
        List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
        this.data = new ArrayList();
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, null, null, null, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                int id = cur.getInt(cur.getColumnIndex("id"));
                String goods_pay_price = cur.getString(cur.getColumnIndex("goods_pay_price"));
                String goods_price = cur.getString(cur.getColumnIndex("goods_price"));
                String order_select_time = cur.getString(cur.getColumnIndex("order_time"));
                String pay_status = cur.getString(cur.getColumnIndex("pay_status"));
                int update_status = cur.getInt(cur.getColumnIndex("update_status"));
                String update_time = cur.getString(cur.getColumnIndex("update_time"));
                int order_number = cur.getInt(cur.getColumnIndex("order_number"));
                int is_cart = cur.getInt(cur.getColumnIndex("is_cart"));
                String order_no = cur.getString(cur.getColumnIndex("order_no"));
                String order_detail_time = cur.getString(cur.getColumnIndex("order_detailed_time"));
                OrderMainEnBean orderModel = new OrderMainEnBean();
                orderModel.setId(id);
                orderModel.setGoods_pay_price(goods_pay_price);
                orderModel.setGoods_price(goods_price);
                orderModel.setOrder_time(order_select_time);
                orderModel.setOrder_no(order_no);
                orderModel.setOrder_detailed_time(order_detail_time);
                orderModel.setPay_status(pay_status);
                orderModel.setUpdate_status(update_status);
                orderModel.setUpdate_time(update_time);
                orderModel.setOrder_number(order_number);
                orderModel.setIs_cart(is_cart);
                this.data.add(new SecondaryListAdapter.DataTree<>(orderModel, OrderSqlEnUtil.getInstance().getGoodsData(this.context, order_no)));
            }
            cur.close();
        }
        db.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void select_Scan_Order(String pay_status_arg) {
        List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
        this.data = new ArrayList();
        String selection = "pay_status=?";
        String[] selectionArgs = {pay_status_arg};
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, null, "pay_status=?", selectionArgs, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                int id = cur.getInt(cur.getColumnIndex("id"));
                String goods_pay_price = cur.getString(cur.getColumnIndex("goods_pay_price"));
                String goods_price = cur.getString(cur.getColumnIndex("goods_price"));
                String order_select_time = cur.getString(cur.getColumnIndex("order_time"));
                String pay_status = cur.getString(cur.getColumnIndex("pay_status"));
                int update_status = cur.getInt(cur.getColumnIndex("update_status"));
                String update_time = cur.getString(cur.getColumnIndex("update_time"));
                int order_number = cur.getInt(cur.getColumnIndex("order_number"));
                int is_cart = cur.getInt(cur.getColumnIndex("is_cart"));
                String order_no = cur.getString(cur.getColumnIndex("order_no"));
                String order_detail_time = cur.getString(cur.getColumnIndex("order_detailed_time"));
                OrderMainEnBean orderModel = new OrderMainEnBean();
                orderModel.setId(id);
                orderModel.setGoods_pay_price(goods_pay_price);
                orderModel.setGoods_price(goods_price);
                orderModel.setOrder_time(order_select_time);
                orderModel.setOrder_no(order_no);
                orderModel.setOrder_detailed_time(order_detail_time);
                orderModel.setPay_status(pay_status);
                orderModel.setUpdate_status(update_status);
                orderModel.setUpdate_time(update_time);
                orderModel.setOrder_number(order_number);
                orderModel.setIs_cart(is_cart);
                this.data.add(new SecondaryListAdapter.DataTree<>(orderModel, OrderSqlEnUtil.getInstance().getGoodsData(this.context, order_no)));
                selection = selection;
                selectionArgs = selectionArgs;
            }
            cur.close();
        }
        db.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void select_Error_Order(int error_order) {
        List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
        this.data = new ArrayList();
        String selection = "update_status=?";
        String[] selectionArgs = {error_order + ""};
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, null, "update_status=?", selectionArgs, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                int id = cur.getInt(cur.getColumnIndex("id"));
                String goods_pay_price = cur.getString(cur.getColumnIndex("goods_pay_price"));
                String goods_price = cur.getString(cur.getColumnIndex("goods_price"));
                String order_select_time = cur.getString(cur.getColumnIndex("order_time"));
                String pay_status = cur.getString(cur.getColumnIndex("pay_status"));
                int update_status = cur.getInt(cur.getColumnIndex("update_status"));
                String update_time = cur.getString(cur.getColumnIndex("update_time"));
                int order_number = cur.getInt(cur.getColumnIndex("order_number"));
                int is_cart = cur.getInt(cur.getColumnIndex("is_cart"));
                String order_no = cur.getString(cur.getColumnIndex("order_no"));
                String selection2 = selection;
                String order_detail_time = cur.getString(cur.getColumnIndex("order_detailed_time"));
                OrderMainEnBean orderModel = new OrderMainEnBean();
                orderModel.setId(id);
                orderModel.setGoods_pay_price(goods_pay_price);
                orderModel.setGoods_price(goods_price);
                orderModel.setOrder_time(order_select_time);
                orderModel.setOrder_no(order_no);
                orderModel.setOrder_detailed_time(order_detail_time);
                orderModel.setPay_status(pay_status);
                orderModel.setUpdate_status(update_status);
                orderModel.setUpdate_time(update_time);
                orderModel.setOrder_number(order_number);
                orderModel.setIs_cart(is_cart);
                this.data.add(new SecondaryListAdapter.DataTree<>(orderModel, OrderSqlEnUtil.getInstance().getGoodsData(this.context, order_no)));
                selection = selection2;
                selectionArgs = selectionArgs;
            }
            cur.close();
        }
        db.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectData(String order_time, String end_time) {
        List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
        this.data = new ArrayList();
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        String selection = "datetime(order_time) between datetime('" + order_time + "') and datetime('" + end_time + "')";
        Log.e(this.TAG, "start_time:" + order_time + "end_time:" + selection);
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_ORDER_EN_MAIN, null, selection, null, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                int id = cur.getInt(cur.getColumnIndex("id"));
                String goods_pay_price = cur.getString(cur.getColumnIndex("goods_pay_price"));
                String goods_price = cur.getString(cur.getColumnIndex("goods_price"));
                String order_select_time = cur.getString(cur.getColumnIndex("order_time"));
                String pay_status = cur.getString(cur.getColumnIndex("pay_status"));
                int update_status = cur.getInt(cur.getColumnIndex("update_status"));
                String update_time = cur.getString(cur.getColumnIndex("update_time"));
                int order_number = cur.getInt(cur.getColumnIndex("order_number"));
                int is_cart = cur.getInt(cur.getColumnIndex("is_cart"));
                String order_no = cur.getString(cur.getColumnIndex("order_no"));
                String order_detail_time = cur.getString(cur.getColumnIndex("order_detailed_time"));
                OrderMainEnBean orderModel = new OrderMainEnBean();
                orderModel.setId(id);
                orderModel.setGoods_pay_price(goods_pay_price);
                orderModel.setGoods_price(goods_price);
                orderModel.setOrder_time(order_select_time);
                orderModel.setOrder_no(order_no);
                orderModel.setOrder_detailed_time(order_detail_time);
                orderModel.setPay_status(pay_status);
                orderModel.setUpdate_status(update_status);
                orderModel.setUpdate_time(update_time);
                orderModel.setOrder_number(order_number);
                orderModel.setIs_cart(is_cart);
                this.data.add(new SecondaryListAdapter.DataTree<>(orderModel, OrderSqlEnUtil.getInstance().getGoodsData(this.context, order_no)));
                selection = selection;
            }
            cur.close();
        }
        db.close();
    }
}
