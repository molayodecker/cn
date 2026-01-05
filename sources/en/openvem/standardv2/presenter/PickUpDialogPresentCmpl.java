package en.openvem.standardv2.presenter;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android_serialport_api.SerialPortUtil;
import android_serialport_api.VD606.VD606SerialPortUtil;
import androidx.core.app.NotificationCompat;
import com.facebook.common.util.UriUtil;
import en.openvem.standardv2.config.CommandUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CommandCallBack;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.interfase.CommandInterfase;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.PickUpDialogView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.OrderSqlUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class PickUpDialogPresentCmpl implements CommandInterfase {
    private Context context;
    List<GoodsDataModel> list;
    private Map<String, Object> map;
    private List<Map<String, Object>> order_data;
    private int order_id;
    private String order_no;
    private PickUpDialogView pickUpDialogView;
    private int time;
    private String TAG = "PickUpDialogPresentCmpl";
    private Timer timer = null;
    private Timer platform_timer = null;
    private int deliverstatus = 2;
    private int goods_deliver = 0;
    private String content = "Shipment timeout";
    private boolean select_status = false;
    private Handler handler = new Handler(Looper.myLooper());

    static /* synthetic */ int access$1208(PickUpDialogPresentCmpl x0) {
        int i = x0.goods_deliver;
        x0.goods_deliver = i + 1;
        return i;
    }

    static /* synthetic */ int access$810(PickUpDialogPresentCmpl x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public PickUpDialogPresentCmpl(PickUpDialogView pickUpDialogView) {
        this.pickUpDialogView = pickUpDialogView;
    }

    public PickUpDialogPresentCmpl(PickUpDialogView pickUpDialogView, Context context) {
        this.pickUpDialogView = pickUpDialogView;
        this.context = context;
    }

    public void setCommandCallBack(boolean status) {
        if (status) {
            CommandCallBack.setCallBack(this);
        } else {
            CommandCallBack.setCallBack(null);
        }
    }

    public void getPickUpData(String code) {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.PICKUP_CODE + code, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                String str = "goods_id";
                String str2 = "goods_name";
                String shell_price = "display_code";
                try {
                    int code2 = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(PickUpDialogPresentCmpl.this.TAG, jsonObject.toString());
                    if (code2 == 1) {
                        PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.deliver_doing, "Shipmenting");
                        JSONArray goods_list = jsonObject.getJSONObject("data").getJSONArray("goods_list");
                        PickUpDialogPresentCmpl.this.order_id = jsonObject.getJSONObject("data").getJSONObject(ConfigUtil.alipay_order_type).getInt("order_id");
                        PickUpDialogPresentCmpl.this.order_no = jsonObject.getJSONObject("data").getJSONObject(ConfigUtil.alipay_order_type).getString("order_no");
                        if (PickUpDialogPresentCmpl.this.order_data != null) {
                            PickUpDialogPresentCmpl.this.order_data.clear();
                        } else {
                            PickUpDialogPresentCmpl.this.order_data = new ArrayList();
                        }
                        if (PickUpDialogPresentCmpl.this.list == null) {
                            PickUpDialogPresentCmpl.this.list = new ArrayList();
                        } else {
                            PickUpDialogPresentCmpl.this.listClear(false);
                        }
                        int i = 0;
                        while (i < goods_list.length()) {
                            JSONObject temp = (JSONObject) goods_list.get(i);
                            String goodscode = temp.getString("code");
                            String display_code = temp.getString(shell_price);
                            int goods_num = temp.getInt("goods_num");
                            String shell_price2 = temp.getString(GoodsData.SHELLPRICE);
                            String goods_name = temp.getString(str2);
                            int goods_id = temp.getInt(str);
                            int boxId = temp.getInt(GoodsData.BOX_ID);
                            int j = 0;
                            while (j < goods_num) {
                                int code3 = code2;
                                PickUpDialogPresentCmpl.this.map = new HashMap();
                                PickUpDialogPresentCmpl.this.map.put("code", goodscode);
                                PickUpDialogPresentCmpl.this.map.put(shell_price, display_code);
                                PickUpDialogPresentCmpl.this.map.put(str, Integer.valueOf(goods_id));
                                PickUpDialogPresentCmpl.this.map.put("deliver_status", 2);
                                String str3 = shell_price;
                                PickUpDialogPresentCmpl.this.map.put("floor_status", 0);
                                String shell_price3 = shell_price2;
                                PickUpDialogPresentCmpl.this.map.put(GoodsData.SHELLPRICE, shell_price3);
                                String goods_name2 = goods_name;
                                PickUpDialogPresentCmpl.this.map.put(str2, goods_name2);
                                PickUpDialogPresentCmpl.this.map.put(UriUtil.LOCAL_CONTENT_SCHEME, PickUpDialogPresentCmpl.this.content);
                                PickUpDialogPresentCmpl.this.map.put(GoodsData.BOX_ID, Integer.valueOf(boxId));
                                PickUpDialogPresentCmpl.this.order_data.add(PickUpDialogPresentCmpl.this.map);
                                j++;
                                shell_price2 = shell_price3;
                                shell_price = str3;
                                str2 = str2;
                                goods_list = goods_list;
                                str = str;
                                goods_name = goods_name2;
                                code2 = code3;
                            }
                            String goods_name3 = str2;
                            PickUpDialogPresentCmpl pickUpDialogPresentCmpl = PickUpDialogPresentCmpl.this;
                            pickUpDialogPresentCmpl.selectGoods(goodscode, boxId, goods_num, pickUpDialogPresentCmpl.list);
                            i++;
                            shell_price = shell_price;
                            str2 = goods_name3;
                            code2 = code2;
                            goods_list = goods_list;
                            str = str;
                        }
                        Log.e(PickUpDialogPresentCmpl.this.TAG, "list:" + PickUpDialogPresentCmpl.this.list.toString());
                        PickUpDialogPresentCmpl.this.pickUpDialogView.showPickUpDialogList(PickUpDialogPresentCmpl.this.list);
                        return;
                    }
                    PickUpDialogPresentCmpl.this.pickUpDialogView.showToast(msg);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                PickUpDialogPresentCmpl.this.pickUpDialogView.showToast("network timeout");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<GoodsDataModel> selectGoods(String code, int box_id, int goods_num, List<GoodsDataModel> list) {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.getPickUpDat(code, box_id, goods_num, list);
        installDataSql.Close();
        return list;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTimeOut() {
        final int num = this.goods_deliver + 1;
        this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_shipment, "The " + num + " product is coming out");
        getData();
        this.time = 120;
        stopTimer();
        Timer timer = new Timer();
        this.timer = timer;
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws JSONException {
                PickUpDialogPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        int timeout = PickUpDialogPresentCmpl.this.time + 1;
                        PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.deliver_doing, "Item " + num + " is being shipped, remaining time :" + timeout + "s");
                    }
                });
                if (PickUpDialogPresentCmpl.this.time == 0) {
                    PickUpDialogPresentCmpl pickUpDialogPresentCmpl = PickUpDialogPresentCmpl.this;
                    pickUpDialogPresentCmpl.updateOrderDeliver(pickUpDialogPresentCmpl.order_id, PickUpDialogPresentCmpl.this.order_data);
                    PickUpDialogPresentCmpl.this.pickUpDialogView.dismiss();
                    PickUpDialogPresentCmpl.this.stopTimer();
                }
                PickUpDialogPresentCmpl.access$810(PickUpDialogPresentCmpl.this);
            }
        }, 1000L, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateOrderDeliver(int order_id, final List<Map<String, Object>> data) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                jObj.put("code", (String) data.get(i).get("code"));
                jObj.put("deliver_status", ((Integer) data.get(i).get("deliver_status")).intValue());
                jObj.put("floor_status", ((Integer) data.get(i).get("deliver_status")).intValue());
                jObj.put(UriUtil.LOCAL_CONTENT_SCHEME, (String) data.get(i).get(UriUtil.LOCAL_CONTENT_SCHEME));
                jsonArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        jSONObject.put("code_list", jsonArray);
        jSONObject.put("order_id", order_id);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_ORDER_DELIVER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    if (json_code == 1) {
                        OrderSqlUtil.updateSql(PickUpDialogPresentCmpl.this.context, ConfigUtil.order_tag, "update_status", 2);
                        OrderSqlUtil.updateSql(PickUpDialogPresentCmpl.this.context, ConfigUtil.order_tag, "update_time", TimeUtil.getTimeString());
                        JSONArray data2 = jsonObject.getJSONArray("data");
                        GoodsDataUpdataCallBack.updateStock(data2);
                    }
                    Log.e(PickUpDialogPresentCmpl.this.TAG, jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                Log.e(PickUpDialogPresentCmpl.this.TAG, "更新出货失败: No network");
            }
        });
    }

    public void pickUpOrder() {
        ConfigUtil.order_satus = "pickup";
        if (this.order_data == null) {
            return;
        }
        OrderMainEnBean orderMainEnBean = new OrderMainEnBean();
        orderMainEnBean.setIs_cart(0);
        orderMainEnBean.setOrder_no(this.order_no);
        orderMainEnBean.setOrder_number(1);
        orderMainEnBean.setOrder_time(TimeUtil.getDateString());
        orderMainEnBean.setOrder_detailed_time(TimeUtil.getTimeString());
        orderMainEnBean.setPay_status(ConfigUtil.order_satus);
        orderMainEnBean.setUpdate_status(1);
        OrderSqlEnUtil.getInstance().insertPickSql(this.context, this.order_data, orderMainEnBean);
    }

    public void startTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                PickUpDialogPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (PickUpDialogPresentCmpl.this.order_data != null && PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size()) {
                            String code = (String) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get("code");
                            int box_id = ((Integer) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                            if (SystemData.delivery_way == 1) {
                                PickUpDialogPresentCmpl.this.select_status = true;
                                CommandSendUtil.selectDeliver(code);
                            } else {
                                VD606SerialPortUtil.com_addr = ConfigUtil.WX_FACE_YONG_UNKNOW + box_id;
                                PickUpDialogPresentCmpl.this.select_status = false;
                                CommandSendUtil.sendDeliver(PickUpDialogPresentCmpl.this.context, 2, code);
                            }
                            PickUpDialogPresentCmpl.this.startTimeOut();
                        }
                    }
                });
            }
        }, 1000L);
    }

    public void getData() {
        SerialPortUtil.getInstance().setOnSetMachineInfo(new SerialPortUtil.OnRecData() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.5
            @Override // android_serialport_api.SerialPortUtil.OnRecData
            public void getData(final String data) {
                String cmd = data.substring(6, 8);
                if (cmd.equals(CommandUtil.COM_A3) && data.length() > 22) {
                    final String spring_status = data.substring(18, 20);
                    final String deliver_status = data.substring(20, 22);
                    PickUpDialogPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.5.1
                        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
                        /* JADX WARN: Removed duplicated region for block: B:17:0x0070  */
                        @Override // java.lang.Runnable
                        /*
                            Code decompiled incorrectly, please refer to instructions dump.
                            To view partially-correct add '--show-bad-code' argument
                        */
                        public void run() throws org.json.JSONException {
                            /*
                                Method dump skipped, instructions count: 916
                                To view this dump add '--comments-level debug' option
                            */
                            throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.AnonymousClass5.AnonymousClass1.run():void");
                        }
                    });
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deliver_dismss() {
        stopTimer();
        Timer timer = new Timer();
        this.timer = timer;
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.6
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                PickUpDialogPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.6.1
                    @Override // java.lang.Runnable
                    public void run() {
                        PickUpDialogPresentCmpl.this.pickUpDialogView.dismiss();
                    }
                });
            }
        }, 3000L);
    }

    public void stopTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = this.platform_timer;
        if (timer2 != null) {
            timer2.cancel();
            this.platform_timer = null;
        }
    }

    public void clear() {
        List<Map<String, Object>> list = this.order_data;
        if (list != null) {
            list.clear();
        }
    }

    public void listClear(boolean status) {
        List<GoodsDataModel> list = this.list;
        if (list != null) {
            list.clear();
            if (status) {
                this.list = null;
            }
        }
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void aisle_State(final int status, final String code) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.7
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                Log.e(PickUpDialogPresentCmpl.this.TAG, "aisle_State:" + status + "code:" + code);
                if (PickUpDialogPresentCmpl.this.order_data != null && PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size()) {
                    int i = status;
                    if (i == 1) {
                        PickUpDialogPresentCmpl.this.startTimeOut();
                        PickUpDialogPresentCmpl.this.select_status = false;
                        CommandSendUtil.sendDeliver(PickUpDialogPresentCmpl.this.context, 2, code);
                        return;
                    }
                    if (i == 2) {
                        PickUpDialogPresentCmpl.this.startTimeOut();
                        PickUpDialogPresentCmpl.this.select_status = false;
                        CommandSendUtil.sendDeliver(PickUpDialogPresentCmpl.this.context, 2, code);
                        return;
                    }
                    if (i == 5) {
                        PickUpDialogPresentCmpl.this.startTimeErrorOut("There's something on the lift", code);
                        return;
                    }
                    if (i == 6) {
                        PickUpDialogPresentCmpl.this.startTimeErrorOut("The pickup door was open", code);
                        return;
                    }
                    if (i == 3) {
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put("floor_status", 0);
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "The channel does not exist");
                        int box_id = ((Integer) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                        DataUtil.updateCode(PickUpDialogPresentCmpl.this.context, box_id, code, 0);
                        GoodsDataUpdataCallBack.doCallBackMethod(code, 0);
                        PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_failed, "The channel does not exist");
                        if (PickUpDialogPresentCmpl.this.goods_deliver == PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                            PickUpDialogPresentCmpl.this.deliver_dismss();
                            PickUpDialogPresentCmpl pickUpDialogPresentCmpl = PickUpDialogPresentCmpl.this;
                            pickUpDialogPresentCmpl.updateOrderDeliver(pickUpDialogPresentCmpl.order_id, PickUpDialogPresentCmpl.this.order_data);
                            return;
                        } else {
                            if (PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                                PickUpDialogPresentCmpl.access$1208(PickUpDialogPresentCmpl.this);
                                PickUpDialogPresentCmpl.this.startTimer();
                                return;
                            }
                            return;
                        }
                    }
                    if (i == 7) {
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put("floor_status", 7);
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Lift fault");
                        int box_id2 = ((Integer) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                        DataUtil.updateCode(PickUpDialogPresentCmpl.this.context, box_id2, code, 7);
                        GoodsDataUpdataCallBack.doCallBackMethod(code, 7);
                        PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_failed, "Lift fault");
                        if (PickUpDialogPresentCmpl.this.goods_deliver == PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                            PickUpDialogPresentCmpl.this.deliver_dismss();
                            PickUpDialogPresentCmpl pickUpDialogPresentCmpl2 = PickUpDialogPresentCmpl.this;
                            pickUpDialogPresentCmpl2.updateOrderDeliver(pickUpDialogPresentCmpl2.order_id, PickUpDialogPresentCmpl.this.order_data);
                            return;
                        } else {
                            if (PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                                PickUpDialogPresentCmpl.access$1208(PickUpDialogPresentCmpl.this);
                                PickUpDialogPresentCmpl.this.startTimer();
                                return;
                            }
                            return;
                        }
                    }
                    if (i == 8) {
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put("floor_status", 8);
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Lift self check error");
                        int box_id3 = ((Integer) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                        DataUtil.updateCode(PickUpDialogPresentCmpl.this.context, box_id3, code, 8);
                        GoodsDataUpdataCallBack.doCallBackMethod(code, 8);
                        PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_failed, "Lift self check error");
                        if (PickUpDialogPresentCmpl.this.goods_deliver == PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                            PickUpDialogPresentCmpl.this.deliver_dismss();
                            PickUpDialogPresentCmpl pickUpDialogPresentCmpl3 = PickUpDialogPresentCmpl.this;
                            pickUpDialogPresentCmpl3.updateOrderDeliver(pickUpDialogPresentCmpl3.order_id, PickUpDialogPresentCmpl.this.order_data);
                            return;
                        } else {
                            if (PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                                PickUpDialogPresentCmpl.access$1208(PickUpDialogPresentCmpl.this);
                                PickUpDialogPresentCmpl.this.startTimer();
                                return;
                            }
                            return;
                        }
                    }
                    ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put("floor_status", 2);
                    ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Cargo way suspended");
                    int box_id4 = ((Integer) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(PickUpDialogPresentCmpl.this.context, box_id4, code, 2);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 2);
                    PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_failed, "Cargo way suspended");
                    if (PickUpDialogPresentCmpl.this.goods_deliver == PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                        PickUpDialogPresentCmpl.this.deliver_dismss();
                        PickUpDialogPresentCmpl pickUpDialogPresentCmpl4 = PickUpDialogPresentCmpl.this;
                        pickUpDialogPresentCmpl4.updateOrderDeliver(pickUpDialogPresentCmpl4.order_id, PickUpDialogPresentCmpl.this.order_data);
                    } else if (PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                        PickUpDialogPresentCmpl.access$1208(PickUpDialogPresentCmpl.this);
                        PickUpDialogPresentCmpl.this.startTimer();
                    }
                }
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void delvier(final int status, final int code, final String errCode) {
        Log.e(this.TAG, "delvier:" + status + "code:" + code);
        if (this.select_status) {
            if (status == 51) {
                aisle_State(5, code + "");
                return;
            }
            if (status == 1) {
                aisle_State(1, code + "");
                return;
            }
            aisle_State(4, code + "");
            return;
        }
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.8
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                if (status == 1) {
                    int order_number = PickUpDialogPresentCmpl.this.goods_deliver + 1;
                    OrderSqlEnUtil.getInstance().updateDeliverSuccess(PickUpDialogPresentCmpl.this.context, PickUpDialogPresentCmpl.this.order_no, order_number + "", 1);
                    int box_id = ((Integer) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(PickUpDialogPresentCmpl.this.context, box_id, DataUtil.intTo3String(code), 1);
                    GoodsDataUpdataCallBack.doCallBackMethod(DataUtil.intTo3String(code), 1);
                    PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_success, "Delivery success");
                    if (PickUpDialogPresentCmpl.this.order_data != null && PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size()) {
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put("floor_status", 1);
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put("deliver_status", 1);
                        String content = TextUtils.isEmpty(errCode) ? "Delivery success" : errCode;
                        ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, content);
                        if (PickUpDialogPresentCmpl.this.goods_deliver == PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                            PickUpDialogPresentCmpl.this.deliver_dismss();
                            PickUpDialogPresentCmpl pickUpDialogPresentCmpl = PickUpDialogPresentCmpl.this;
                            pickUpDialogPresentCmpl.updateOrderDeliver(pickUpDialogPresentCmpl.order_id, PickUpDialogPresentCmpl.this.order_data);
                            return;
                        } else {
                            if (PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                                PickUpDialogPresentCmpl.access$1208(PickUpDialogPresentCmpl.this);
                                PickUpDialogPresentCmpl.this.startTimer();
                                return;
                            }
                            return;
                        }
                    }
                    return;
                }
                GoodsDataUpdataCallBack.doCallBackMethod(DataUtil.intTo3String(code), 2);
                PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_failed, "failure");
                if (PickUpDialogPresentCmpl.this.order_data != null && PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size()) {
                    int box_id2 = ((Integer) ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(PickUpDialogPresentCmpl.this.context, box_id2, DataUtil.intTo3String(code), 2);
                    ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put("floor_status", 2);
                    String content2 = TextUtils.isEmpty(errCode) ? "failure" : errCode;
                    ((Map) PickUpDialogPresentCmpl.this.order_data.get(PickUpDialogPresentCmpl.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, content2);
                    if (PickUpDialogPresentCmpl.this.goods_deliver == PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                        PickUpDialogPresentCmpl.this.deliver_dismss();
                        PickUpDialogPresentCmpl pickUpDialogPresentCmpl2 = PickUpDialogPresentCmpl.this;
                        pickUpDialogPresentCmpl2.updateOrderDeliver(pickUpDialogPresentCmpl2.order_id, PickUpDialogPresentCmpl.this.order_data);
                    } else if (PickUpDialogPresentCmpl.this.goods_deliver < PickUpDialogPresentCmpl.this.order_data.size() - 1) {
                        PickUpDialogPresentCmpl.access$1208(PickUpDialogPresentCmpl.this);
                        PickUpDialogPresentCmpl.this.startTimer();
                    }
                }
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void postCard(String card_no) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTimeErrorOut(final String msg, final String code) {
        this.select_status = true;
        CommandSendUtil.selectDeliver(code);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        if (this.platform_timer == null) {
            this.time = 120;
            Timer timer2 = new Timer();
            this.platform_timer = timer2;
            timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.9
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    PickUpDialogPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.PickUpDialogPresentCmpl.9.1
                        @Override // java.lang.Runnable
                        public void run() throws JSONException {
                            int timeout = PickUpDialogPresentCmpl.this.time + 1;
                            PickUpDialogPresentCmpl.this.pickUpDialogView.showPickuoDeliverStatus(R.mipmap.small_pay_shipment, msg + "For the rest of:" + timeout + "s");
                            if (PickUpDialogPresentCmpl.this.time == 0) {
                                PickUpDialogPresentCmpl.this.updateOrderDeliver(PickUpDialogPresentCmpl.this.order_id, PickUpDialogPresentCmpl.this.order_data);
                                if (PickUpDialogPresentCmpl.this.platform_timer != null) {
                                    PickUpDialogPresentCmpl.this.platform_timer.cancel();
                                    PickUpDialogPresentCmpl.this.platform_timer = null;
                                }
                                PickUpDialogPresentCmpl.this.deliver_dismss();
                            }
                        }
                    });
                    PickUpDialogPresentCmpl.access$810(PickUpDialogPresentCmpl.this);
                }
            }, 1000L, 1000L);
        }
    }
}
