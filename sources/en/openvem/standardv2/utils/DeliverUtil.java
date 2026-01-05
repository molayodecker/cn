package en.openvem.standardv2.utils;

import android.content.Context;
import android.util.Log;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.model.YotiModel;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public class DeliverUtil {
    private static DeliverUtil instance;
    List<YotiModel> yotiModels;
    public int times = 16;
    private String TAG = getClass().getSimpleName();

    public static DeliverUtil getInstance(Context context) {
        if (instance == null) {
            instance = new DeliverUtil(context);
        }
        return instance;
    }

    public DeliverUtil(Context context) {
        if (this.yotiModels == null) {
            this.yotiModels = SpUtils.getYotiListValue(context, SpUtils.BIND);
        }
        Log.d(this.TAG, "初始盲盒数据:" + this.yotiModels.size());
    }

    public String deliver(Context c, List<Map<String, Object>> order_data, int pos) throws NumberFormatException {
        DeliverUtil deliverUtil;
        boolean isAdd;
        GoodsDataModel goodsDataModel;
        int i = this.times - 1;
        this.times = i;
        if (i < 0) {
            return "";
        }
        Log.e(this.TAG, "deliver 查询开始2");
        LogToFile.d(LogToFile.LOG_COM, "deliver 查询开始2" + this.times, "M810");
        if (this.yotiModels == null || order_data == null) {
            deliverUtil = this;
        } else {
            if (pos >= order_data.size()) {
                return "";
            }
            Log.e(this.TAG, "deliver 查询开始2 data:" + order_data.toString());
            int yn = ((Integer) order_data.get(pos).get(GoodsData.Yn)).intValue();
            Iterator<YotiModel> it = this.yotiModels.iterator();
            while (true) {
                if (!it.hasNext()) {
                    deliverUtil = this;
                    isAdd = false;
                    break;
                }
                YotiModel y = it.next();
                if (y.getLay() == yn) {
                    int xn = y.getCurCode() + 1;
                    y.setCurCode(xn);
                    DataSql dataSql = new DataSql(c);
                    try {
                        GoodsDataModel goodsDataModel2 = dataSql.get_GoodsData_Data(xn, yn);
                        goodsDataModel = goodsDataModel2;
                    } catch (Exception e) {
                        e.printStackTrace();
                        goodsDataModel = null;
                    }
                    dataSql.Close();
                    if (goodsDataModel != null) {
                        if (goodsDataModel.getStock() > 0) {
                            isAdd = true;
                            if (1 == goodsDataModel.getStatus()) {
                                String code = goodsDataModel.getCode();
                                try {
                                    replaceData(goodsDataModel, order_data, pos);
                                } catch (Exception e2) {
                                    e2.printStackTrace();
                                }
                                Log.e(this.TAG, "出货：" + code + ",:" + goodsDataModel.getDisplay_code());
                                LogToFile.d(LogToFile.LOG_COM, "出货：" + code + ",:" + goodsDataModel.getDisplay_code() + ",stock:" + goodsDataModel.getStock(), "M810");
                                CommandSendUtil.sendDeliver(c, 2, code);
                                saveBind(c);
                                return code;
                            }
                        } else {
                            isAdd = true;
                        }
                        LogToFile.d(LogToFile.LOG_COM, "没有库存：" + goodsDataModel.getCode(), "M810");
                        deliver(c, order_data, pos);
                        deliverUtil = this;
                    } else {
                        isAdd = true;
                        if (xn < 10) {
                            deliver(c, order_data, pos);
                            return "";
                        }
                        y.setCurCode(1);
                        DataSql dataSql2 = new DataSql(c);
                        try {
                            goodsDataModel = dataSql2.get_GoodsData_Data(1, yn);
                        } catch (Exception e3) {
                            e3.printStackTrace();
                        }
                        if (goodsDataModel == null) {
                            deliverUtil = this;
                        } else if (goodsDataModel.getStock() <= 0 || 1 != goodsDataModel.getStatus()) {
                            deliverUtil = this;
                            LogToFile.d(LogToFile.LOG_COM, "没有库存2：" + goodsDataModel.getCode(), "M810");
                            deliver(c, order_data, pos);
                        } else {
                            String code2 = goodsDataModel.getCode();
                            try {
                                replaceData(goodsDataModel, order_data, pos);
                            } catch (Exception e4) {
                                e4.printStackTrace();
                            }
                            Log.e(this.TAG, "出货2：" + code2 + ",:" + goodsDataModel.getDisplay_code());
                            LogToFile.d(LogToFile.LOG_COM, "出货2：" + code2 + ",:" + goodsDataModel.getDisplay_code() + ",stock:" + goodsDataModel.getStock(), "M810");
                            CommandSendUtil.sendDeliver(c, 2, code2);
                            saveBind(c);
                            return code2;
                        }
                        dataSql2.Close();
                    }
                }
            }
            if (!isAdd) {
                YotiModel yotiModel = new YotiModel();
                yotiModel.setLay(yn);
                yotiModel.setCurCode(1);
                deliverUtil.yotiModels.add(yotiModel);
                DataSql dataSql3 = new DataSql(c);
                GoodsDataModel goodsDataModel3 = null;
                try {
                    goodsDataModel3 = dataSql3.get_GoodsData_Data(1, yn);
                } catch (Exception e5) {
                    e5.printStackTrace();
                }
                dataSql3.Close();
                if (goodsDataModel3 != null) {
                    if (goodsDataModel3.getStock() > 0 && 1 == goodsDataModel3.getStatus()) {
                        String code3 = goodsDataModel3.getCode();
                        try {
                            deliverUtil.replaceData(goodsDataModel3, order_data, pos);
                        } catch (Exception e6) {
                            e6.printStackTrace();
                        }
                        Log.e(deliverUtil.TAG, "出货3：" + code3 + ",:" + goodsDataModel3.getDisplay_code());
                        LogToFile.d(LogToFile.LOG_COM, "出货3：" + code3 + ",:" + goodsDataModel3.getDisplay_code() + ",stock:" + goodsDataModel3.getStock(), "M810");
                        CommandSendUtil.sendDeliver(c, 2, code3);
                        saveBind(c);
                        return code3;
                    }
                    LogToFile.d(LogToFile.LOG_COM, "没有库存3：", "M810");
                    deliver(c, order_data, pos);
                }
            }
        }
        Log.e(deliverUtil.TAG, "查询到的货道：");
        LogToFile.d(LogToFile.LOG_COM, "查询到的货道：", "M810");
        return "";
    }

    private void replaceData(GoodsDataModel goodsDataModel, List<Map<String, Object>> order_data, int pos) throws Exception {
        goodsDataModel.getGoods_num();
        String sell_price = goodsDataModel.getSell_price();
        String goods_name = goodsDataModel.getGoods_name();
        String url = goodsDataModel.getImage_url();
        int goods_id = goodsDataModel.getGoods_id();
        int xn = goodsDataModel.getXn();
        int box_id = goodsDataModel.getBox_id();
        String dis_code = goodsDataModel.getDisplay_code();
        String code = goodsDataModel.getCode();
        order_data.get(pos).put("code", code);
        order_data.get(pos).put(GoodsData.SHELLPRICE, sell_price);
        order_data.get(pos).put("goods_name", goods_name);
        order_data.get(pos).put(GoodsData.IMAGEURL, url);
        order_data.get(pos).put(GoodsData.Xn, Integer.valueOf(xn));
        order_data.get(pos).put("goods_id", Integer.valueOf(goods_id));
        order_data.get(pos).put(GoodsData.BOX_ID, Integer.valueOf(box_id));
        order_data.get(pos).put("display_code", dis_code);
    }

    private synchronized void saveBind(final Context c) {
        new Thread(new Runnable() { // from class: en.openvem.standardv2.utils.DeliverUtil.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SpUtils.putYotiListValue(c, SpUtils.BIND, DeliverUtil.this.yotiModels);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}
