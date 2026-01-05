package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android_serialport_api.m801x.CallBack.MdbPosCallBack;
import android_serialport_api.m801x.CallBack.MdbPosInterFace;
import android_serialport_api.m801x.M801PayModel;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.cls.CvDrvBoard;
import en.openvem.standardv2.cls.clsMdbCashlessDeviceEnterSessionPara;
import en.openvem.standardv2.cls.clsMdbCashlessDeviceExitSessionPara;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CashCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.pos.PosMsg;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;
import okhttp3.RequestBody;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PosPayDialog extends Dialog implements View.OnClickListener, MdbPosInterFace {
    private String TAG;
    private Context context;
    private TextView credit_price;
    private double minPos;
    private int order_id;
    private String order_no;
    private ImageView pos_close_image;
    private ConstraintLayout pos_pay_loading;
    private TextView pos_price;
    private double totPrice;

    public PosPayDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.minPos = -1.0d;
        this.order_id = 0;
        this.order_no = "";
        this.context = context;
        initView();
    }

    @Override // android_serialport_api.m801x.CallBack.MdbPosInterFace
    public void posMin(int p, double m) {
        if (p == -1) {
            M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf("E10300030002")));
            this.minPos = m;
            Log.i("posMin", "接受到的最小金额:" + this.minPos);
            LogToFile.d(LogToFile.LOG_COM, "MDB接收到最小收款面额:" + this.minPos, "M810");
            return;
        }
        if (p == 0) {
            try {
                double n_f = this.totPrice / this.minPos;
                Log.i("posMin", "计算的金额：" + n_f);
                int n = (int) Math.round(n_f);
                String posWantPay = "E1060001" + DataUtil.integerTo4HexString(n);
                M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(posWantPay)));
                Log.i("posMin", "发起收款:最小面额" + this.minPos + ",总金额:" + this.totPrice + ",倍数:" + n);
                LogToFile.d(LogToFile.LOG_COM, "发起收款:最小面额" + this.minPos + ",总金额:" + this.totPrice + ",倍数:" + n, "M810");
            } catch (Exception e) {
                e.printStackTrace();
                Log.i("posMin", "发起收款:最小面额" + e.toString());
                LogToFile.d(LogToFile.LOG_COM, "发起收款:最小面额" + e.toString(), "M810");
            }
        }
    }

    @Override // android_serialport_api.m801x.CallBack.MdbPosInterFace
    public void posSuccess(M801PayModel m801PayModel) throws JSONException {
        doPosPay(m801PayModel.getCash_amount());
    }

    public void initData(String totalPrice) {
        MdbPosCallBack.setCallBack(this);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        WxPaySmallScanDialog.wxpay_retime_tv = (TextView) findViewById(R.id.pos_retime_tv);
        this.totPrice = Double.parseDouble(totalPrice);
        this.pos_price.setText(ConfigUtil.currency + totalPrice);
    }

    public void setPos_msg(String text) {
        if (!TextUtils.isEmpty(text)) {
            this.pos_price.setText(text);
        }
    }

    public void CashlessEnterSession(int price, int itemid) throws InterruptedException {
        clsMdbCashlessDeviceEnterSessionPara para = new clsMdbCashlessDeviceEnterSessionPara();
        para.setPrice(price);
        para.setItemid((byte) itemid);
        para.setAddr(0);
        CvDrvBoard.getInstance().EF_CashlessEnterSession(para);
        Log.i(this.TAG, "进入非现金交易状态");
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    private void initView() {
        setContentView(R.layout.dialog_pos_pay);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        ImageView imageView = (ImageView) findViewById(R.id.pos_close_image);
        this.pos_close_image = imageView;
        imageView.setOnClickListener(this);
        TextView pos_tv_msg = (TextView) findViewById(R.id.pos_tv_msg);
        pos_tv_msg.setText(Language.getProperties_3("pos_wait_" + ConfigUtil.select_Language));
        pos_tv_msg.setVisibility(0);
        ConstraintLayout constraintLayout = (ConstraintLayout) findViewById(R.id.pos_pay_loading);
        this.pos_pay_loading = constraintLayout;
        constraintLayout.setVisibility(8);
        TextView pos_retime_left = (TextView) findViewById(R.id.pos_retime_left);
        pos_retime_left.setText(Language.getProperties_3("please_pay_" + ConfigUtil.select_Language));
        TextView pos_retime_right = (TextView) findViewById(R.id.pos_retime_right);
        pos_retime_right.setText(Language.getProperties_3("pay_second_" + ConfigUtil.select_Language));
        TextView credit_msg = (TextView) findViewById(R.id.credit_msg);
        StringBuilder sb = new StringBuilder();
        sb.append(Language.getProperties_3("cash_" + ConfigUtil.select_Language));
        sb.append(":");
        credit_msg.setText(sb.toString());
        TextView pos_msg = (TextView) findViewById(R.id.pos_msg);
        pos_msg.setText(Language.getProperties_3("price_" + ConfigUtil.select_Language));
        this.pos_price = (TextView) findViewById(R.id.pos_price);
        this.credit_price = (TextView) findViewById(R.id.credit_price);
        this.pos_pay_loading = (ConstraintLayout) findViewById(R.id.pos_pay_loading);
        this.credit_price.setText(ConfigUtil.currency + "0.0");
        TextView youyoucard_confirm = (TextView) findViewById(R.id.youyoucard_confirm);
        youyoucard_confirm.setVisibility(8);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.pos_close_image /* 2131297165 */:
                dismiss();
                break;
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPosEvent(PosMsg posMsg) {
        if (posMsg != null) {
            this.credit_price.setText(posMsg.getPosMsg());
        }
        if (posMsg == null || posMsg.getPosError() != 2001) {
            return;
        }
        Context context = this.context;
        if (context instanceof HomeSmallActivity) {
            ((HomeSmallActivity) context).orderCancel();
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        WxPaySmallScanDialog.wxpay_retime_tv = null;
        clsMdbCashlessDeviceExitSessionPara para = new clsMdbCashlessDeviceExitSessionPara();
        para.setAddr(0);
        CvDrvBoard.getInstance().EF_CashlessExitSession(para);
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        MdbPosCallBack.setCallBack(null);
        Log.e(this.TAG, "dismiss");
    }

    private void showLoading() {
        this.pos_pay_loading.setVisibility(0);
    }

    public void getOrderAlipay(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart) {
        if (getOrderModel.getOrder_id() > 0) {
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            String uri = DataUtil.getOrder(getOrderModel.getPay_host(), this.order_no, ConfigUtil.alipay_order_type);
            Log.e(this.TAG, uri);
            OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
            M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_0004)));
            M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_0004);
            LogToFile.d(LogToFile.LOG_COM, "pos 已经创建过订单了:", "uri");
            return;
        }
        this.order_id = 0;
        JSONObject jSONObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject jObj = new JSONObject();
                jObj.put("code", data.get(i).getCode());
                jObj.put(GoodsData.BOX_ID, data.get(i).getBox_id());
                jObj.put("goods_num", data.get(i).getGoods_num());
                jsonArray.put(jObj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        jSONObject.put("goods_list", jsonArray);
        jSONObject.put("is_cart", is_cart);
        if (!TextUtils.isEmpty(M810xSerialPortUtil.getInstance().isHgOrc)) {
            jSONObject.put("hgorc", M810xSerialPortUtil.getInstance().isHgOrc);
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.PosPayDialog.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    Log.e(PosPayDialog.this.TAG, rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:" + rec_msg, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(PosPayDialog.this.context, msg);
                    } else {
                        OrderNew.getInstance().qur_num = 0;
                        PosPayDialog.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                        String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                        PosPayDialog.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                        String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                        String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                        String uri2 = DataUtil.getOrder(pay_host, PosPayDialog.this.order_no, ConfigUtil.alipay_order_type);
                        getOrderModel.setPay_url(pay_url);
                        getOrderModel.setOrder_id(PosPayDialog.this.order_id);
                        getOrderModel.setOrder_no(PosPayDialog.this.order_no);
                        getOrderModel.setOrder_amount(order_amount);
                        getOrderModel.setPay_host(pay_host);
                        Log.e(PosPayDialog.this.TAG, uri2);
                        OrderNew.getInstance().startOrderTimer(PosPayDialog.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                        M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_0004)));
                        M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_0004);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "pos 创建订单:network error", "uri");
                ToastUtil.showToast(PosPayDialog.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    private void doPosPay(double cash_amount) throws JSONException {
        LogToFile.d(LogToFile.LOG_COM, "发起doCashPay:", "uri");
        if (TextUtils.isEmpty(this.order_no)) {
            ToastUtil.showToast(this.context, "Failed to create order");
            return;
        }
        int cash = (int) (this.totPrice * 100.0d);
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.order_no);
            boot.put("pay_code", "cash");
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            boot.put("cash_amount", cash);
            Context context = this.context;
            if (context instanceof WaimaoMainActivity) {
                ((WaimaoMainActivity) context).waimaoSettlement.payBean.setOrder_no(this.order_no);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setPay_code("cash");
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setCash_amount(cash);
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setCard_no("");
                ((WaimaoMainActivity) this.context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(this.TAG, body_msg);
        LogToFile.d(LogToFile.LOG_COM, "doCashPay数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.PosPayDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(PosPayDialog.this.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                    if (code != 1) {
                        ToastUtil.showToast(PosPayDialog.this.context, msg);
                    } else {
                        OrderNew.getInstance().stopOrderTimer();
                        ConfigUtil.order_satus = ConfigUtil.pay_code_pos;
                        CashCallBack.pay();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (PosPayDialog.this.context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) PosPayDialog.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
                ToastUtil.showToast(PosPayDialog.this.context, Language.getProperties_3("network_error_" + ConfigUtil.select_Language));
            }
        });
    }
}
