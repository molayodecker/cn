package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.content.res.Resources;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android_serialport_api.SerialPortUtil;
import android_serialport_api.VD606.VD606SerialPortUtil;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.core.app.NotificationCompat;
import co.intella.scan2pay.Utility;
import com.facebook.common.util.UriUtil;
import en.openvem.standardv2.config.ChangFengCamdUtil;
import en.openvem.standardv2.config.CommandUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.IntellaConfig;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CommandCallBack;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.interfase.CommandInterfase;
import en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.OrderSqlUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.io.InputStream;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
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
public class SmallRechangeDoingStatus extends LinearLayout implements View.OnClickListener, CommandInterfase {
    private String TAG;
    Context context;
    private ImageView decor_doing_image;
    private TextView decor_doing_text;
    private Timer deliver_dismss;
    private int goods_deliver;
    private Handler handler;
    private Map<String, Object> map;
    private List<Map<String, Object>> order_data;
    private int order_id;
    private String order_no;
    private boolean select_status;
    private int time;
    private Timer timer;
    private Timer timerError;
    private String totalprice;

    static /* synthetic */ int access$208(SmallRechangeDoingStatus x0) {
        int i = x0.goods_deliver;
        x0.goods_deliver = i + 1;
        return i;
    }

    static /* synthetic */ int access$710(SmallRechangeDoingStatus x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public SmallRechangeDoingStatus(Context context) {
        this(context, null);
        this.context = context;
        initView();
    }

    public SmallRechangeDoingStatus(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallRechangeDoingStatus(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = "SmallRechangeDoingStatus";
        this.timer = null;
        this.timerError = null;
        this.deliver_dismss = null;
        this.goods_deliver = 0;
        this.select_status = false;
    }

    public void initView() {
        LayoutInflater.from(this.context).inflate(R.layout.account_recharge_success, this);
        this.decor_doing_image = (ImageView) findViewById(R.id.decor_doing_image);
        this.decor_doing_text = (TextView) findViewById(R.id.decor_doing_text);
        this.handler = new Handler(Looper.getMainLooper());
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void aisle_State(final int status, final String code) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.1
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                Log.e(SmallRechangeDoingStatus.this.TAG, "aisle_State:" + status + "code:" + code);
                int i = status;
                if (i == 1) {
                    SmallRechangeDoingStatus.this.startTimeOut();
                    SmallRechangeDoingStatus.this.select_status = false;
                    CommandSendUtil.sendDeliver(SmallRechangeDoingStatus.this.context, 2, code);
                    return;
                }
                if (i == 2) {
                    SmallRechangeDoingStatus.this.startTimeOut();
                    SmallRechangeDoingStatus.this.select_status = false;
                    CommandSendUtil.sendDeliver(SmallRechangeDoingStatus.this.context, 2, code);
                    return;
                }
                if (i == 5) {
                    SmallRechangeDoingStatus.this.startTimeErrorOut("There's something on the lift", code);
                    return;
                }
                if (i == 6) {
                    SmallRechangeDoingStatus.this.startTimeErrorOut("The pickup door was open", code);
                    return;
                }
                if (i == 3) {
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", 0);
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "The channel does not exist");
                    int box_id = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id, code, 0);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 0);
                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, "The channel does not exist");
                    if (SmallRechangeDoingStatus.this.goods_deliver != SmallRechangeDoingStatus.this.order_data.size() - 1) {
                        if (SmallRechangeDoingStatus.this.goods_deliver < SmallRechangeDoingStatus.this.order_data.size() - 1) {
                            SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                            SmallRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmallRechangeDoingStatus.this.deliver_dismss();
                    SmallRechangeDoingStatus smallRechangeDoingStatus = SmallRechangeDoingStatus.this;
                    smallRechangeDoingStatus.updateOrderDeliver(smallRechangeDoingStatus.order_id, SmallRechangeDoingStatus.this.order_data);
                    return;
                }
                if (i == 7) {
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", 7);
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Lift fault");
                    int box_id2 = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id2, code, 7);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 7);
                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, "Lift fault");
                    if (SmallRechangeDoingStatus.this.goods_deliver != SmallRechangeDoingStatus.this.order_data.size() - 1) {
                        if (SmallRechangeDoingStatus.this.goods_deliver < SmallRechangeDoingStatus.this.order_data.size() - 1) {
                            SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                            SmallRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmallRechangeDoingStatus.this.deliver_dismss();
                    SmallRechangeDoingStatus smallRechangeDoingStatus2 = SmallRechangeDoingStatus.this;
                    smallRechangeDoingStatus2.updateOrderDeliver(smallRechangeDoingStatus2.order_id, SmallRechangeDoingStatus.this.order_data);
                    return;
                }
                if (i == 8) {
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", 8);
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Lift self check error");
                    int box_id3 = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id3, code, 8);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 8);
                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, "Lift self check error");
                    if (SmallRechangeDoingStatus.this.goods_deliver != SmallRechangeDoingStatus.this.order_data.size() - 1) {
                        if (SmallRechangeDoingStatus.this.goods_deliver < SmallRechangeDoingStatus.this.order_data.size() - 1) {
                            SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                            SmallRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmallRechangeDoingStatus.this.deliver_dismss();
                    SmallRechangeDoingStatus smallRechangeDoingStatus3 = SmallRechangeDoingStatus.this;
                    smallRechangeDoingStatus3.updateOrderDeliver(smallRechangeDoingStatus3.order_id, SmallRechangeDoingStatus.this.order_data);
                    return;
                }
                ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", 2);
                ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Cargo way suspended");
                int box_id4 = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id4, code, 2);
                GoodsDataUpdataCallBack.doCallBackMethod(code, 2);
                SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, "Cargo way suspended");
                if (SmallRechangeDoingStatus.this.goods_deliver != SmallRechangeDoingStatus.this.order_data.size() - 1) {
                    if (SmallRechangeDoingStatus.this.goods_deliver < SmallRechangeDoingStatus.this.order_data.size() - 1) {
                        SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                        SmallRechangeDoingStatus.this.startTimer();
                        return;
                    }
                    return;
                }
                SmallRechangeDoingStatus.this.deliver_dismss();
                SmallRechangeDoingStatus smallRechangeDoingStatus4 = SmallRechangeDoingStatus.this;
                smallRechangeDoingStatus4.updateOrderDeliver(smallRechangeDoingStatus4.order_id, SmallRechangeDoingStatus.this.order_data);
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void delvier(final int status, final int code, final String erro_code) {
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
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.2
            @Override // java.lang.Runnable
            public void run() throws JSONException, IOException {
                int size = SmallRechangeDoingStatus.this.order_data.size() - 1;
                if (status == 1) {
                    int order_number = SmallRechangeDoingStatus.this.goods_deliver + 1;
                    OrderSqlEnUtil.getInstance().updateDeliverSuccess(SmallRechangeDoingStatus.this.context, SmallRechangeDoingStatus.this.order_no, order_number + "", 1);
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", 1);
                    String content = TextUtils.isEmpty(erro_code) ? "Delivery success" : erro_code;
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, content);
                    int box_id = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id, DataUtil.intTo3String(code), 1);
                    GoodsDataUpdataCallBack.doCallBackMethod(DataUtil.intTo3String(code), 1);
                    String delivery_success = Language.getProperties_3("delivery_success_" + ConfigUtil.select_Language);
                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_success, delivery_success);
                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("deliver_status", 1);
                    if (SmallRechangeDoingStatus.this.goods_deliver != size) {
                        if (SmallRechangeDoingStatus.this.goods_deliver < size) {
                            SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                            SmallRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmallRechangeDoingStatus.this.deliver_dismss();
                    SmallRechangeDoingStatus smallRechangeDoingStatus = SmallRechangeDoingStatus.this;
                    smallRechangeDoingStatus.updateOrderDeliver(smallRechangeDoingStatus.order_id, SmallRechangeDoingStatus.this.order_data);
                    return;
                }
                ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", 2);
                String content2 = TextUtils.isEmpty(erro_code) ? "Delivery failure" : erro_code;
                ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, content2);
                int box_id2 = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id2, DataUtil.intTo3String(code), 2);
                GoodsDataUpdataCallBack.doCallBackMethod(DataUtil.intTo3String(code), 2);
                String delivery_failure = Language.getProperties_3("delivery_failure_" + ConfigUtil.select_Language);
                SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, delivery_failure);
                if (SmallRechangeDoingStatus.this.goods_deliver != size) {
                    if (SmallRechangeDoingStatus.this.goods_deliver < size) {
                        SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                        SmallRechangeDoingStatus.this.startTimer();
                        return;
                    }
                    return;
                }
                SmallRechangeDoingStatus.this.deliver_dismss();
                SmallRechangeDoingStatus smallRechangeDoingStatus2 = SmallRechangeDoingStatus.this;
                smallRechangeDoingStatus2.updateOrderDeliver(smallRechangeDoingStatus2.order_id, SmallRechangeDoingStatus.this.order_data);
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void postCard(String card_no) {
    }

    public void initData(int id, String text) {
        this.decor_doing_image.setImageResource(id);
        this.decor_doing_text.setText(text);
        this.decor_doing_image.setVisibility(0);
        this.decor_doing_text.setVisibility(0);
    }

    public void initOrder_id(int order_id, String order_no, String totalprice) {
        this.order_id = order_id;
        this.order_no = order_no;
        this.totalprice = totalprice;
        Log.e(this.TAG, order_id + ":initOrder_id,order_no:" + order_no);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        getData();
        Context context = this.context;
        if (context instanceof HomeSmallActivity) {
            ((HomeSmallActivity) context).hideButtomView();
        }
        CommandCallBack.setCallBack(this);
        Log.e(this.TAG, "onAttachedToWindow");
    }

    public synchronized void getData(List<GoodsDataModel> data) {
        List<Map<String, Object>> list = this.order_data;
        if (list == null) {
            this.order_data = new ArrayList();
        } else {
            list.clear();
        }
        if (data == null) {
            return;
        }
        for (int i = 0; i < data.size(); i++) {
            int goods_num = data.get(i).getGoods_num();
            String sell_price = data.get(i).getSell_price();
            String goods_name = data.get(i).getGoods_name();
            int goods_id = data.get(i).getGoods_id();
            for (int j = 0; j < goods_num; j++) {
                HashMap map = new HashMap();
                this.map = map;
                map.put("code", data.get(i).getCode());
                this.map.put("deliver_status", 2);
                this.map.put("floor_status", Integer.valueOf(data.get(i).getStatus()));
                this.map.put(UriUtil.LOCAL_CONTENT_SCHEME, "Shipment timeout");
                this.map.put(GoodsData.SHELLPRICE, sell_price);
                this.map.put("goods_name", goods_name);
                this.map.put("goods_id", Integer.valueOf(goods_id));
                this.map.put(GoodsData.BOX_ID, Integer.valueOf(data.get(i).getBox_id()));
                this.map.put("display_code", data.get(i).getDisplay_code());
                Log.i(this.TAG, "getDisplay_code:" + data.get(i).getDisplay_code());
                this.order_data.add(this.map);
            }
        }
        Log.e(this.TAG, this.order_data.toString());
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
        stopTimer();
        Timer timer = new Timer();
        this.timer = timer;
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws IOException {
                final String the = Language.getProperties_3("the_" + ConfigUtil.select_Language);
                final String goods = Language.getProperties_3("goods_" + ConfigUtil.select_Language);
                SmallRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        LogToFile.d(LogToFile.LOG_COM, "开始驱动出货", "M810");
                        if (SmallRechangeDoingStatus.this.order_data == null) {
                            return;
                        }
                        if (SmallRechangeDoingStatus.this.goods_deliver < SmallRechangeDoingStatus.this.order_data.size()) {
                            String code = (String) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get("code");
                            int box_id = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                            Log.i(SmallRechangeDoingStatus.this.TAG, "SystemData.delivery_way:" + SystemData.delivery_way);
                            SmallRechangeDoingStatus.this.select_status = false;
                            VD606SerialPortUtil.com_addr = ConfigUtil.WX_FACE_YONG_UNKNOW + box_id;
                            CommandSendUtil.sendDeliver(SmallRechangeDoingStatus.this.context, 2, code);
                            LogToFile.d(LogToFile.LOG_COM, "下发出货:box_id" + box_id, "M810");
                            int num = SmallRechangeDoingStatus.this.goods_deliver + 1;
                            if (ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_ES)) {
                                SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_shipment, goods);
                            } else {
                                SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_shipment, the + num + goods);
                            }
                            SmallRechangeDoingStatus.this.startTimeOut();
                        }
                        LogToFile.d(LogToFile.LOG_COM, "正在出货", "M810");
                    }
                });
            }
        }, 2000L);
    }

    public void startTimeOut() {
        this.time = 120;
        stopTimer();
        Timer timer = new Timer();
        this.timer = timer;
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws IOException {
                final String the = Language.getProperties_3("the_" + ConfigUtil.select_Language);
                final String remaining_time = Language.getProperties_3("remaining_time_" + ConfigUtil.select_Language);
                final String second = Language.getProperties_3("second_" + ConfigUtil.select_Language);
                final String goods = Language.getProperties_3("goods_" + ConfigUtil.select_Language);
                SmallRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.4.1
                    @Override // java.lang.Runnable
                    public void run() throws JSONException {
                        int num = SmallRechangeDoingStatus.this.goods_deliver + 1;
                        int timeout = SmallRechangeDoingStatus.this.time + 1;
                        if (ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_ES)) {
                            SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_shipment, goods);
                        } else {
                            SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_shipment, the + num + remaining_time + timeout + second);
                        }
                        if (SmallRechangeDoingStatus.this.context instanceof HomeSmallActivity) {
                            ((HomeSmallActivity) SmallRechangeDoingStatus.this.context).resetTime();
                        }
                        if (SmallRechangeDoingStatus.this.time <= 0) {
                            SmallRechangeDoingStatus.this.updateOrderDeliver(SmallRechangeDoingStatus.this.order_id, SmallRechangeDoingStatus.this.order_data);
                            SmallRechangeDoingStatus.this.deliver_dismss();
                            if (SmallRechangeDoingStatus.this.timer != null) {
                                SmallRechangeDoingStatus.this.timer.cancel();
                                SmallRechangeDoingStatus.this.timer = null;
                            }
                        }
                    }
                });
                SmallRechangeDoingStatus.access$710(SmallRechangeDoingStatus.this);
            }
        }, 1000L, 1000L);
    }

    public void startTimeErrorOut(final String msg, final String code) {
        this.select_status = true;
        CommandSendUtil.selectDeliver(code);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = this.deliver_dismss;
        if (timer2 != null) {
            timer2.cancel();
            this.deliver_dismss = null;
        }
        if (this.timerError == null) {
            this.time = 120;
            Timer timer3 = new Timer();
            this.timerError = timer3;
            timer3.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.5
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    SmallRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.5.1
                        @Override // java.lang.Runnable
                        public void run() throws JSONException {
                            int timeout = SmallRechangeDoingStatus.this.time + 1;
                            SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_shipment, msg + "For the rest of:" + timeout + "s");
                            if (SmallRechangeDoingStatus.this.time <= 0) {
                                SmallRechangeDoingStatus.this.updateOrderDeliver(SmallRechangeDoingStatus.this.order_id, SmallRechangeDoingStatus.this.order_data);
                                if (SmallRechangeDoingStatus.this.timerError != null) {
                                    SmallRechangeDoingStatus.this.timerError.cancel();
                                    SmallRechangeDoingStatus.this.timerError = null;
                                }
                                SmallRechangeDoingStatus.this.deliver_dismss();
                            }
                        }
                    });
                    SmallRechangeDoingStatus.access$710(SmallRechangeDoingStatus.this);
                }
            }, 1000L, 1000L);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.goods_deliver = 0;
        stopTimer();
        Context context = this.context;
        if (context instanceof HomeSmallActivity) {
            ((HomeSmallActivity) context).hideOrderCancelView();
        }
        CommandCallBack.setCallBack(null);
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    public void stopTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = this.deliver_dismss;
        if (timer2 != null) {
            timer2.cancel();
            this.deliver_dismss = null;
        }
        Timer timer3 = this.timerError;
        if (timer3 != null) {
            timer3.cancel();
            this.timerError = null;
        }
    }

    public void deliver_dismss() {
        M810xSerialPortUtil.getInstance().send_get_Coin_dispenser_balance();
        M810xSerialPortUtil.getInstance().send_get_papermoney_dispenser_balance();
        stopTimer();
        Timer timer = new Timer();
        this.deliver_dismss = timer;
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.6
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmallRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.6.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SmallRechangeDoingStatus.this.context instanceof HomeSmallActivity) {
                            ((HomeSmallActivity) SmallRechangeDoingStatus.this.context).hideOrderCancelView();
                            ((HomeSmallActivity) SmallRechangeDoingStatus.this.context).setOrderCancel(true);
                            if (ConfigUtil.ORDERCANCEL == 0) {
                                ((HomeSmallActivity) SmallRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmallRechangeDoingStatus.this.context).homePageView);
                                return;
                            } else if (ConfigUtil.ORDERCANCEL == 1) {
                                ((HomeSmallActivity) SmallRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmallRechangeDoingStatus.this.context).smallPickGoods);
                                return;
                            } else {
                                ((HomeSmallActivity) SmallRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmallRechangeDoingStatus.this.context).smallVip);
                                return;
                            }
                        }
                        if (SmallRechangeDoingStatus.this.context instanceof PickUpGoodsActivity) {
                            ((PickUpGoodsActivity) SmallRechangeDoingStatus.this.context).finish();
                        }
                    }
                });
            }
        }, 3000L);
    }

    public void getData() {
        SerialPortUtil.getInstance().setOnSetMachineInfo(new SerialPortUtil.OnRecData() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.7
            @Override // android_serialport_api.SerialPortUtil.OnRecData
            public void getData(String data) {
                String cmd = data.substring(6, 8);
                if (cmd.equals(CommandUtil.COM_A3) && data.length() > 22) {
                    final String spring_status = data.substring(18, 20);
                    final String deliver_status = data.substring(20, 22);
                    SmallRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.7.1
                        @Override // java.lang.Runnable
                        public void run() throws JSONException, IOException {
                            String code;
                            Log.e(SmallRechangeDoingStatus.this.TAG, "模式:" + deliver_status);
                            if (SmallRechangeDoingStatus.this.timer != null) {
                                SmallRechangeDoingStatus.this.timer.cancel();
                                SmallRechangeDoingStatus.this.timer = null;
                            }
                            code = (String) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get("code");
                            switch (deliver_status) {
                                case "0f":
                                    int status_code = 2;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code = 3;
                                    }
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code));
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Stuck the goods");
                                    int box_id = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id, code, status_code);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code);
                                    String delivery_failure = Language.getProperties_3("delivery_failure_" + ConfigUtil.select_Language);
                                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, delivery_failure);
                                    Log.e(SmallRechangeDoingStatus.this.TAG, SmallRechangeDoingStatus.this.order_data.toString());
                                    if (SmallRechangeDoingStatus.this.goods_deliver != SmallRechangeDoingStatus.this.order_data.size() - 1) {
                                        if (SmallRechangeDoingStatus.this.goods_deliver < SmallRechangeDoingStatus.this.order_data.size() - 1) {
                                            SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                                            SmallRechangeDoingStatus.this.startTimer();
                                            break;
                                        }
                                    } else {
                                        SmallRechangeDoingStatus.this.deliver_dismss();
                                        SmallRechangeDoingStatus.this.updateOrderDeliver(SmallRechangeDoingStatus.this.order_id, SmallRechangeDoingStatus.this.order_data);
                                        break;
                                    }
                                    break;
                                case "a0":
                                    int order_number = SmallRechangeDoingStatus.this.goods_deliver + 1;
                                    OrderSqlEnUtil.getInstance().updateDeliverSuccess(SmallRechangeDoingStatus.this.context, SmallRechangeDoingStatus.this.order_no, order_number + "", 1);
                                    int status_code2 = 1;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code2 = 3;
                                    }
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code2));
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Successful delivery");
                                    int box_id2 = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id2, code, status_code2);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code2);
                                    String delivery_success = Language.getProperties_3("delivery_success_" + ConfigUtil.select_Language);
                                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_success, delivery_success);
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("deliver_status", 1);
                                    if (SmallRechangeDoingStatus.this.goods_deliver != SmallRechangeDoingStatus.this.order_data.size() - 1) {
                                        if (SmallRechangeDoingStatus.this.goods_deliver < SmallRechangeDoingStatus.this.order_data.size() - 1) {
                                            SmallRechangeDoingStatus.access$208(SmallRechangeDoingStatus.this);
                                            SmallRechangeDoingStatus.this.startTimer();
                                            break;
                                        }
                                    } else {
                                        SmallRechangeDoingStatus.this.deliver_dismss();
                                        SmallRechangeDoingStatus.this.updateOrderDeliver(SmallRechangeDoingStatus.this.order_id, SmallRechangeDoingStatus.this.order_data);
                                        break;
                                    }
                                    break;
                                case "0c":
                                    int status_code3 = 2;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code3 = 3;
                                    }
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code3));
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "overtemperature");
                                    int box_id3 = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, box_id3, code, status_code3);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code3);
                                    SmallRechangeDoingStatus.this.deliver_dismss();
                                    SmallRechangeDoingStatus.this.updateOrderDeliver(SmallRechangeDoingStatus.this.order_id, SmallRechangeDoingStatus.this.order_data);
                                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, "overtemperature");
                                    break;
                                case "0e":
                                    int status_code4 = 2;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code4 = 3;
                                    }
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code4));
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Drop test closed");
                                    int boxId = ((Integer) ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmallRechangeDoingStatus.this.context, boxId, code, status_code4);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code4);
                                    SmallRechangeDoingStatus.this.deliver_dismss();
                                    SmallRechangeDoingStatus.this.updateOrderDeliver(SmallRechangeDoingStatus.this.order_id, SmallRechangeDoingStatus.this.order_data);
                                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, "Drop test closed");
                                    break;
                                default:
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put("floor_status", 2);
                                    ((Map) SmallRechangeDoingStatus.this.order_data.get(SmallRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Card goods");
                                    SmallRechangeDoingStatus.this.deliver_dismss();
                                    SmallRechangeDoingStatus.this.updateOrderDeliver(SmallRechangeDoingStatus.this.order_id, SmallRechangeDoingStatus.this.order_data);
                                    SmallRechangeDoingStatus.this.initData(R.mipmap.small_pay_failed, "Shipment anomalies");
                                    break;
                            }
                        }
                    });
                }
            }
        });
    }

    public void updateOrderDeliver(int order_id, final List<Map<String, Object>> data) throws JSONException {
        final String no = this.order_no;
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                jObj.put("code", (String) data.get(i).get("code"));
                int status = ((Integer) data.get(i).get("deliver_status")).intValue();
                if (status != 1 && this.totalprice != null) {
                    if (ConfigUtil.order_satus.equals(ConfigUtil.PAY_INTELLA_PAYMENT)) {
                        new RefundDeviceId().execute(new Void[0]);
                    } else if (ConfigUtil.order_satus.equals(ConfigUtil.PAY_INTELLA_OLPAY)) {
                        new RefundSignOn().execute(new Void[0]);
                    }
                }
                jObj.put("deliver_status", status);
                jObj.put("floor_status", ((Integer) data.get(i).get("floor_status")).intValue());
                jObj.put(UriUtil.LOCAL_CONTENT_SCHEME, (String) data.get(i).get(UriUtil.LOCAL_CONTENT_SCHEME));
                jsonArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        jSONObject.put("code_list", jsonArray);
        jSONObject.put("order_id", order_id);
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        Log.e(this.TAG, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_ORDER_DELIVER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_home_small.SmallRechangeDoingStatus.8
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallRechangeDoingStatus.this.TAG, jsonObject.toString());
                    if (json_code == 1) {
                        Log.e(SmallRechangeDoingStatus.this.TAG, "出货成功");
                        OrderSqlUtil.updateSql(SmallRechangeDoingStatus.this.context, ConfigUtil.order_tag, "update_status", 2);
                        OrderSqlUtil.updateSql(SmallRechangeDoingStatus.this.context, ConfigUtil.order_tag, "update_time", TimeUtil.getTimeString());
                        OrderSqlEnUtil.getInstance().updateOrderMainTimeAndStatus(SmallRechangeDoingStatus.this.context, no, TimeUtil.getTimeString(), 2);
                        JSONArray data2 = jsonObject.getJSONArray("data");
                        GoodsDataUpdataCallBack.updateStock(data2);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public class RefundSignOn extends AsyncTask<Void, Void, String> {
        final String order_n;

        public RefundSignOn() {
            this.order_n = SmallRechangeDoingStatus.this.order_no;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Void... voids) throws Resources.NotFoundException, NoSuchAlgorithmException, IOException {
            StringBuilder sb;
            String strSubstring;
            Map<String, String> requestMap = new HashMap<>();
            String dateString = DateFormat.format("yyyyMMddhhmmss", new Date()).toString();
            requestMap.put("Method", "00000");
            requestMap.put("ServiceType", "Refund");
            DataSql dataSql = new DataSql(SmallRechangeDoingStatus.this.context);
            String account = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, IntellaConfig.INTELLA_ACCOUNT);
            String deal_password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, IntellaConfig.INTELLA_DEAL_PASSWORD);
            String password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_REFUND_PASSWORD, IntellaConfig.INTELLA_REFUND_PASSWORD);
            dataSql.Close();
            requestMap.put("MchId", account);
            String trade_key = IntellaConfig.getSHA256(deal_password);
            String refundKey = IntellaConfig.getSHA256(password);
            requestMap.put("TradeKey", trade_key);
            requestMap.put("CreateTime", dateString);
            if (this.order_n.length() >= 18) {
                sb = new StringBuilder();
                sb.append("RF");
                strSubstring = this.order_n.substring(0, 18);
            } else {
                sb = new StringBuilder();
                sb.append("RF");
                strSubstring = this.order_n;
            }
            sb.append(strSubstring);
            String storeRefundNo = sb.toString();
            requestMap.put("StoreRefundNo", storeRefundNo);
            requestMap.put("StoreOrderNo", this.order_n);
            requestMap.put("DeviceInfo", "skb0001");
            requestMap.put("RefundKey", refundKey);
            int price = (int) Double.parseDouble(SmallRechangeDoingStatus.this.totalprice);
            requestMap.put("RefundFee", price + "");
            requestMap.put("RefundedMsg", "出货失败");
            Log.e(SmallRechangeDoingStatus.this.TAG, "RefundSignOn:" + requestMap.toString());
            LogToFile.d(LogToFile.LOG_COM, "RefundSignOn :" + requestMap.toString(), "uri");
            try {
                InputStream rsaPubKeyStream = SmallRechangeDoingStatus.this.context.getResources().openRawResource(R.raw.stage_pub);
                try {
                    String strDoRequest = Utility.doRequest(IntellaConfig.INTELLA_URL, rsaPubKeyStream, requestMap);
                    if (rsaPubKeyStream != null) {
                        rsaPubKeyStream.close();
                    }
                    return strDoRequest;
                } finally {
                }
            } catch (Exception e) {
                return "";
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String s) {
            Log.e(SmallRechangeDoingStatus.this.TAG, "RefundSignOn:" + s);
        }
    }

    public class RefundDeviceId extends AsyncTask<Void, Void, String> {
        final String order_n;

        public RefundDeviceId() {
            this.order_n = SmallRechangeDoingStatus.this.order_no;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Void... voids) throws Resources.NotFoundException, NoSuchAlgorithmException, IOException {
            Map<String, String> requestMap = new HashMap<>();
            String dateString = DateFormat.format("yyyyMMddhhmmss", new Date()).toString();
            requestMap.put("Method", "00000");
            requestMap.put("ServiceType", "Refund");
            DataSql dataSql = new DataSql(SmallRechangeDoingStatus.this.context);
            String account = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, IntellaConfig.INTELLA_ACCOUNT);
            String deal_password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, IntellaConfig.INTELLA_DEAL_PASSWORD);
            String password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_REFUND_PASSWORD, IntellaConfig.INTELLA_REFUND_PASSWORD);
            String deviceId = IntellaConfig.INTELLA_DEVICE_ID;
            String deviceId2 = dataSql.getConfigValue(ConfigUtil.SQL_INTELLA_MACHINE_NO, IntellaConfig.INTELLA_DEVICE_ID);
            dataSql.Close();
            requestMap.put("MchId", account);
            String trade_key = IntellaConfig.getSHA256(deal_password);
            String refundKey = IntellaConfig.getSHA256(password);
            requestMap.put("TradeKey", trade_key);
            requestMap.put("CreateTime", dateString);
            requestMap.put("StoreOrderNo", this.order_n);
            if (!TextUtils.isEmpty(deviceId2)) {
                deviceId = deviceId2;
            }
            requestMap.put("DeviceId", deviceId);
            requestMap.put("RefundKey", refundKey);
            requestMap.put("Retry", ConfigUtil.WX_FACE_YONG_UNKNOW);
            int price = (int) Double.parseDouble(SmallRechangeDoingStatus.this.totalprice);
            requestMap.put("Amount", price + "");
            Log.e(SmallRechangeDoingStatus.this.TAG, "RefundDeviceId:" + requestMap.toString());
            LogToFile.d(LogToFile.LOG_COM, "RefundDeviceId :" + requestMap.toString(), "uri");
            try {
                InputStream rsaPubKeyStream = SmallRechangeDoingStatus.this.context.getResources().openRawResource(R.raw.stage_pub);
                try {
                    String strDoRequest = Utility.doRequest(IntellaConfig.INTELLA_URL, rsaPubKeyStream, requestMap);
                    if (rsaPubKeyStream != null) {
                        rsaPubKeyStream.close();
                    }
                    return strDoRequest;
                } finally {
                }
            } catch (Exception e) {
                return "";
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String s) {
            Log.e(SmallRechangeDoingStatus.this.TAG, "RefundSignOn:" + s);
        }
    }
}
