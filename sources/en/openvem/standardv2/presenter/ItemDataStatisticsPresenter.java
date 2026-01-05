package en.openvem.standardv2.presenter;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import en.openvem.standardv2.model.DataListModel;
import en.openvem.standardv2.model.DataStatisticsModel;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.ui.ItemDataStatisticsView;
import en.openvem.standardv2.utils.TimeUtil;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.cli.HelpFormatter;

/* loaded from: classes3.dex */
public class ItemDataStatisticsPresenter {
    private Context context;
    private List<DataStatisticsModel> data;
    private List<DataStatisticsModel> goods_data;
    private ItemDataStatisticsView itemDataStatisticsView;
    private List<DataListModel> total_data;
    private Thread thread = null;
    private String TAG = getClass().getSimpleName();
    private Handler handler = new Handler(Looper.myLooper());

    public ItemDataStatisticsPresenter(Context context, ItemDataStatisticsView itemDataStatisticsView) {
        this.itemDataStatisticsView = itemDataStatisticsView;
        this.context = context;
    }

    public void getOrderData(final int pos) {
        this.itemDataStatisticsView.setViewPager(8);
        Thread thread = new Thread(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemDataStatisticsPresenter.1
            @Override // java.lang.Runnable
            public void run() throws NumberFormatException {
                ItemDataStatisticsPresenter.this.select_Order(pos);
                ItemDataStatisticsPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemDataStatisticsPresenter.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ItemDataStatisticsPresenter.this.itemDataStatisticsView.setIndicatorViewPagerData(ItemDataStatisticsPresenter.this.data, ItemDataStatisticsPresenter.this.total_data);
                        ItemDataStatisticsPresenter.this.itemDataStatisticsView.setViewPager(0);
                    }
                });
            }
        });
        this.thread = thread;
        thread.start();
    }

    public void clear() {
        List<DataStatisticsModel> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
        List<DataStatisticsModel> list2 = this.goods_data;
        if (list2 != null) {
            list2.clear();
            this.goods_data = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void select_Order(int pos) throws NumberFormatException {
        SQLiteDatabase db;
        Cursor cur;
        String display_code;
        List<DataStatisticsModel> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
        this.data = new ArrayList();
        List<DataStatisticsModel> list2 = this.goods_data;
        if (list2 != null) {
            list2.clear();
            this.goods_data = null;
        }
        this.goods_data = new ArrayList();
        String order_time = TimeUtil.getYear() + HelpFormatter.DEFAULT_OPT_PREFIX + TimeUtil.getMonth() + "-01";
        SQLiteDatabase db2 = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        String selection = "datetime(order_time) between datetime('" + order_time + "') and datetime('" + TimeUtil.getDateString() + "')";
        Log.e(this.TAG, "start_time:" + order_time + "end_time:" + selection);
        Cursor cur2 = db2.query(DataSQLiteHelper.TB_NAME_ORDER_EN_GOODS, null, selection, null, null, null, null, null);
        if (cur2 == null) {
            db = db2;
        } else {
            while (cur2.moveToNext()) {
                int goods_id = cur2.getInt(cur2.getColumnIndex("goods_id"));
                Log.i(this.TAG, "goods_id" + goods_id);
                String goods_name = cur2.getString(cur2.getColumnIndex("goods_name"));
                String goods_code = cur2.getString(cur2.getColumnIndex("goods_code"));
                String dis_code = cur2.getString(cur2.getColumnIndex("display_code"));
                String display_code2 = TextUtils.isEmpty(dis_code) ? goods_code : dis_code;
                String goods_price = cur2.getString(cur2.getColumnIndex("goods_price"));
                String order_select_time = cur2.getString(cur2.getColumnIndex("order_time"));
                DataStatisticsModel dataStatisticsModel = new DataStatisticsModel();
                DataStatisticsModel dataIdModel = new DataStatisticsModel();
                boolean goods_use = false;
                String order_time2 = order_time;
                int i = 0;
                boolean use = false;
                while (true) {
                    String selection2 = selection;
                    if (i < this.data.size()) {
                        String code = this.data.get(i).getCode();
                        String dis_code2 = dis_code;
                        int goods_data_id = this.data.get(i).getGoods_id();
                        DataStatisticsModel dataIdModel2 = dataIdModel;
                        boolean goods_use2 = goods_use;
                        SQLiteDatabase db3 = db2;
                        switch (pos) {
                            case 0:
                                if (goods_code.equals(code)) {
                                    try {
                                        if (TimeUtil.IsToday(order_select_time)) {
                                            int num_today = this.data.get(i).getNum_today() + 1;
                                            try {
                                                this.data.get(i).setNum_today(num_today);
                                            } catch (Exception e) {
                                                e = e;
                                                e.printStackTrace();
                                                int num_month = this.data.get(i).getNum_month() + 1;
                                                String price = this.data.get(i).getPrice_month();
                                                Double cny = Double.valueOf(Double.parseDouble(price));
                                                double total_price = Double.parseDouble(goods_price);
                                                cur = cur2;
                                                double total_price2 = total_price + cny.doubleValue();
                                                display_code = display_code2;
                                                DecimalFormat df = new DecimalFormat("0.00");
                                                String CNY = df.format(total_price2).replaceAll(",", ".");
                                                this.data.get(i).setGoods_name(goods_name);
                                                this.data.get(i).setNum_month(num_month);
                                                this.data.get(i).setPrice_month(CNY);
                                                use = true;
                                                i++;
                                                selection = selection2;
                                                dis_code = dis_code2;
                                                dataIdModel = dataIdModel2;
                                                goods_use = goods_use2;
                                                db2 = db3;
                                                display_code2 = display_code;
                                                cur2 = cur;
                                            }
                                        }
                                    } catch (Exception e2) {
                                        e = e2;
                                    }
                                    int num_month2 = this.data.get(i).getNum_month() + 1;
                                    String price2 = this.data.get(i).getPrice_month();
                                    Double cny2 = Double.valueOf(Double.parseDouble(price2));
                                    double total_price3 = Double.parseDouble(goods_price);
                                    cur = cur2;
                                    double total_price22 = total_price3 + cny2.doubleValue();
                                    display_code = display_code2;
                                    DecimalFormat df2 = new DecimalFormat("0.00");
                                    String CNY2 = df2.format(total_price22).replaceAll(",", ".");
                                    this.data.get(i).setGoods_name(goods_name);
                                    this.data.get(i).setNum_month(num_month2);
                                    this.data.get(i).setPrice_month(CNY2);
                                    use = true;
                                } else {
                                    cur = cur2;
                                    display_code = display_code2;
                                }
                            default:
                                cur = cur2;
                                display_code = display_code2;
                                if (goods_data_id != goods_id) {
                                    break;
                                } else {
                                    try {
                                        if (TimeUtil.IsToday(order_select_time)) {
                                            int num_today2 = this.data.get(i).getNum_today() + 1;
                                            this.data.get(i).setNum_today(num_today2);
                                        }
                                    } catch (Exception e3) {
                                        e3.printStackTrace();
                                    }
                                    int num_month3 = this.data.get(i).getNum_month() + 1;
                                    String price3 = this.data.get(i).getPrice_month();
                                    Double cny3 = Double.valueOf(Double.parseDouble(price3));
                                    double total_price4 = Double.parseDouble(goods_price);
                                    double total_price5 = total_price4 + cny3.doubleValue();
                                    DecimalFormat df3 = new DecimalFormat("0.00");
                                    String CNY3 = df3.format(total_price5).replaceAll(",", ".");
                                    this.data.get(i).setGoods_name(goods_name);
                                    this.data.get(i).setNum_month(num_month3);
                                    this.data.get(i).setPrice_month(CNY3);
                                    use = true;
                                    break;
                                }
                        }
                        i++;
                        selection = selection2;
                        dis_code = dis_code2;
                        dataIdModel = dataIdModel2;
                        goods_use = goods_use2;
                        db2 = db3;
                        display_code2 = display_code;
                        cur2 = cur;
                    } else {
                        SQLiteDatabase db4 = db2;
                        Cursor cur3 = cur2;
                        String display_code3 = display_code2;
                        if (!use) {
                            dataStatisticsModel.setCode(goods_code);
                            dataStatisticsModel.setDisplay_code(display_code3);
                            dataStatisticsModel.setGoods_name(goods_name);
                            try {
                                if (TimeUtil.IsToday(order_select_time)) {
                                    dataStatisticsModel.setNum_today(1);
                                }
                            } catch (Exception e4) {
                                e4.printStackTrace();
                            }
                            dataStatisticsModel.setNum_month(1);
                            dataStatisticsModel.setPrice_month(goods_price);
                            dataStatisticsModel.setGoods_id(goods_id);
                            this.data.add(dataStatisticsModel);
                        }
                        order_time = order_time2;
                        selection = selection2;
                        db2 = db4;
                        cur2 = cur3;
                    }
                }
            }
            db = db2;
            cur2.close();
        }
        db.close();
    }
}
