package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.AnimationDrawable;
import android.net.Uri;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android_serialport_api.m801x.CallBack.M8o1PayModel;
import android_serialport_api.m801x.M810xSerialPortUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.model.PayStatusDataModel;
import en.openvem.standardv2.module.CallBack.CashCallBack;
import en.openvem.standardv2.module.CallBack.CoinCallBack;
import en.openvem.standardv2.module.CallBack.OrderPayCallBack;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.adapter.AccountListViewAdapter;
import en.openvem.standardv2.module.dialog.CashDialog;
import en.openvem.standardv2.module.dialog.CouponsDialog;
import en.openvem.standardv2.module.dialog.PayMentDialog;
import en.openvem.standardv2.module.dialog.PosPayDialog;
import en.openvem.standardv2.module.dialog.WxPaySmallScanDialog;
import en.openvem.standardv2.module.interfase.CashInterfase;
import en.openvem.standardv2.module.interfase.CoinInterfase;
import en.openvem.standardv2.module.interfase.OrderPayInterface;
import en.openvem.standardv2.module.interfase.PayInterfase;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.presenter.SmallAccountPresentCmpl;
import en.openvem.standardv2.ui.SmallAccountView;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;

/* loaded from: classes.dex */
public class SmallAccountWxPay extends LinearLayout implements View.OnClickListener, SmallAccountView, PayInterfase, CoinInterfase, OrderPayInterface, CashInterfase {
    private String TAG;
    private AccountListViewAdapter accountListViewAdapter;
    private AnimationDrawable adProgressSpinner;
    private CashDialog cashDialog;
    private double cash_price;
    Context context;
    private CouponsDialog couponsDialog;
    private List<GoodsDataModel> data;
    LinearLayout include_wxpay_face;
    private int is_cart;
    private boolean mReceiverTag;
    IntentFilter myIntentFilter;
    private boolean order_status;
    private PayMentDialog payMentDialog;
    private List<PayStatusDataModel> payStatusDataModels;
    private PosPayDialog posPayDialog;
    private SmallAccountPresentCmpl smallAccountPresentCmpl;
    private SmallRechangeDoingStatus smallRechangeDoingStatus;
    ListView small_account_listview;
    private TextView small_account_order_time;
    private TextView small_account_total_number;
    private TextView small_account_total_price;
    private String totalPrice;
    private TextView tv_cash_status;
    private TextView tv_vac;
    private TextView tv_vip_status;
    private WxPaySmallScanDialog wxPaySmallScanDialog;
    private ImageView wxpay_face_image;

    public SmallAccountWxPay(Context context) {
        this(context, null);
        this.context = context;
        this.smallAccountPresentCmpl = new SmallAccountPresentCmpl(this, context);
        initView();
    }

    public SmallAccountWxPay(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallAccountWxPay(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.couponsDialog = null;
        this.cashDialog = null;
        this.mReceiverTag = false;
        this.order_status = false;
        this.totalPrice = "";
        this.cash_price = 0.0d;
    }

    public void initView() {
        LayoutInflater.from(this.context).inflate(R.layout.home_small_account_wxpay, this);
        this.smallRechangeDoingStatus = new SmallRechangeDoingStatus(this.context);
        this.small_account_listview = (ListView) findViewById(R.id.small_account_wxpay_listview);
        this.small_account_total_number = (TextView) findViewById(R.id.small_account_wxpay_total_number);
        this.small_account_total_price = (TextView) findViewById(R.id.small_account_wxpay_total_price);
        this.small_account_order_time = (TextView) findViewById(R.id.small_account_wxpay_order_time);
        this.tv_vip_status = (TextView) findViewById(R.id.tv_vip_status);
        this.tv_vac = (TextView) findViewById(R.id.tv_vac);
        this.tv_cash_status = (TextView) findViewById(R.id.tv_cash_status);
        this.include_wxpay_face = (LinearLayout) findViewById(R.id.include_wxpay_face);
        ImageView wxpay_scan_image = (ImageView) findViewById(R.id.wxpay_scan_image);
        wxpay_scan_image.setOnClickListener(this);
        ImageView wxpay_cash_image = (ImageView) findViewById(R.id.wxpay_cash_image);
        wxpay_cash_image.setOnClickListener(this);
        ImageView wxpay_payment_image = (ImageView) findViewById(R.id.wxpay_payment_image);
        wxpay_payment_image.setOnClickListener(this);
        ImageView wxpay_olay_image = (ImageView) findViewById(R.id.wxpay_olay_image);
        wxpay_olay_image.setOnClickListener(this);
        TextView account_wxpay_total = (TextView) findViewById(R.id.account_wxpay_total);
        account_wxpay_total.setText(Language.getProperties_3("total_" + ConfigUtil.select_Language));
        TextView account_wxpay_shop_total = (TextView) findViewById(R.id.account_wxpay_shop_total);
        account_wxpay_shop_total.setText(Language.getProperties_3("shop_total_" + ConfigUtil.select_Language));
        TextView account_wxpay_shop_piece = (TextView) findViewById(R.id.account_wxpay_shop_piece);
        account_wxpay_shop_piece.setText(Language.getProperties_3("shop_piece_" + ConfigUtil.select_Language));
        TextView small_account_wxpay_pay_one = (TextView) findViewById(R.id.small_account_wxpay_pay_one);
        small_account_wxpay_pay_one.setText(Language.getProperties_3("please_pay_" + ConfigUtil.select_Language));
        TextView small_account_wxpay_pay_second = (TextView) findViewById(R.id.small_account_wxpay_pay_second);
        small_account_wxpay_pay_second.setText(Language.getProperties_3("pay_second_" + ConfigUtil.select_Language));
        TextView wx_pay_status_choice = (TextView) findViewById(R.id.wx_pay_status_choice);
        wx_pay_status_choice.setText(Language.getProperties_3("pay_choice_" + ConfigUtil.select_Language));
        TextView wxpay_cash = (TextView) findViewById(R.id.wxpay_cash);
        wxpay_cash.setText(Language.getProperties_3("cash_" + ConfigUtil.select_Language));
        TextView wx_credit_card = (TextView) findViewById(R.id.wx_credit_card);
        wx_credit_card.setText(Language.getProperties_3("credit_card_" + ConfigUtil.select_Language));
        TextView wx_scan_msg = (TextView) findViewById(R.id.wx_scan_msg);
        wx_scan_msg.setText(Language.getProperties_3("qr_code_" + ConfigUtil.select_Language));
        DataSql dataSql = new DataSql(this.context);
        String close_cash = dataSql.getConfigValue(ConfigUtil.CLOSE_CASH, ConfigData.CONFIG_TRUE);
        String close_scan = dataSql.getConfigValue(ConfigUtil.CLOSE_SCAN, ConfigData.CONFIG_TRUE);
        String close_payment = dataSql.getConfigValue(ConfigUtil.CLOSE_PAYMENT, ConfigData.CONFIG_TRUE);
        String close_vip = dataSql.getConfigValue(ConfigUtil.CLOSE_VIP, ConfigData.CONFIG_TRUE);
        String close_oly = dataSql.getConfigValue(ConfigUtil.CLOSE_OLY, ConfigData.CONFIG_TRUE);
        dataSql.Close();
        TextView wxpay_payment = (TextView) findViewById(R.id.wxpay_payment);
        wxpay_payment.setText(Language.getProperties_3("pay_ment_" + ConfigUtil.select_Language));
        TextView wx_olay_msg = (TextView) findViewById(R.id.wx_olay_msg);
        wx_olay_msg.setText(Language.getProperties_3("pay_scan2pay_" + ConfigUtil.select_Language));
        ImageView imageView = (ImageView) findViewById(R.id.wxpay_face_image);
        this.wxpay_face_image = imageView;
        imageView.setOnClickListener(this);
        LinearLayout include_wxpay_cash = (LinearLayout) findViewById(R.id.include_wxpay_cash);
        LinearLayout include_wxpay_payment = (LinearLayout) findViewById(R.id.include_wxpay_payment);
        LinearLayout include_wxpay_olay = (LinearLayout) findViewById(R.id.include_wxpay_olay);
        LinearLayout include_wxpay_scan = (LinearLayout) findViewById(R.id.include_wxpay_scan);
        if (!close_cash.equals(ConfigData.CONFIG_TRUE)) {
            include_wxpay_cash.setVisibility(8);
        }
        if (!close_scan.equals(ConfigData.CONFIG_TRUE)) {
            include_wxpay_scan.setVisibility(8);
        }
        if (!close_payment.equals(ConfigData.CONFIG_TRUE)) {
            include_wxpay_payment.setVisibility(8);
        }
        if (!close_vip.equals(ConfigData.CONFIG_TRUE)) {
            this.include_wxpay_face.setVisibility(8);
        }
        if (!close_oly.equals(ConfigData.CONFIG_TRUE)) {
            include_wxpay_olay.setVisibility(8);
        }
    }

    public void initData(List<GoodsDataModel> data, int is_cart) {
        List<PayStatusDataModel> list = this.payStatusDataModels;
        if (list != null && list.get(0).getVip_status() == 1) {
            this.tv_vip_status.setText(this.context.getString(R.string.pay_vip_use));
        } else {
            this.tv_vip_status.setText("Membership card function has been closed");
        }
        AccountListViewAdapter accountListViewAdapter = new AccountListViewAdapter(this.context, data);
        this.accountListViewAdapter = accountListViewAdapter;
        this.small_account_listview.setAdapter((ListAdapter) accountListViewAdapter);
        this.smallRechangeDoingStatus.getData(data);
        this.data = data;
        this.is_cart = is_cart;
        this.smallAccountPresentCmpl.clearOrder();
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showYedPayDialog(GetOrderModel getOrderModel, String m) {
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.include_small_account_coupons /* 2131296743 */:
                List<PayStatusDataModel> list = this.payStatusDataModels;
                if (list != null && list.get(0).getCoupons_status() == 1) {
                    this.smallAccountPresentCmpl.showCouponsDialog();
                    break;
                } else {
                    ToastUtil.showToast(this.context, "Coupon function has been closed");
                    break;
                }
                break;
            case R.id.wxpay_cash_image /* 2131297830 */:
                this.smallAccountPresentCmpl.createOfflineOrder("Cash", true);
                break;
            case R.id.wxpay_face_image /* 2131297832 */:
                this.smallAccountPresentCmpl.createOfflineOrder("Credit Card", true);
                break;
            case R.id.wxpay_olay_image /* 2131297833 */:
                this.smallAccountPresentCmpl.showWxPayScanDialog(ConfigUtil.PAY_INTELLA_OLPAY);
                break;
            case R.id.wxpay_payment_image /* 2131297835 */:
                this.smallAccountPresentCmpl.showPayMentDialog();
                break;
            case R.id.wxpay_scan_image /* 2131297839 */:
                this.smallAccountPresentCmpl.showWxPayScanDialog("alipay_wechat");
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showWxPayScanDialog(GetOrderModel getOrderModel) throws JSONException, UnsupportedEncodingException {
        if (this.data == null) {
            return;
        }
        if (this.wxPaySmallScanDialog == null) {
            WxPaySmallScanDialog wxPaySmallScanDialog = new WxPaySmallScanDialog(this.context);
            this.wxPaySmallScanDialog = wxPaySmallScanDialog;
            wxPaySmallScanDialog.setCancelable(false);
        }
        this.wxPaySmallScanDialog.initData(getOrderModel, this.data, this.is_cart, this.totalPrice);
        if (!this.wxPaySmallScanDialog.isShowing()) {
            this.wxPaySmallScanDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showPosDialog(GetOrderModel getOrderModel, String m, boolean isClick) {
        if (this.posPayDialog == null) {
            PosPayDialog posPayDialog = new PosPayDialog(this.context);
            this.posPayDialog = posPayDialog;
            posPayDialog.setCancelable(false);
        }
        this.posPayDialog.initData(this.totalPrice);
        this.posPayDialog.getOrderAlipay(getOrderModel, this.data, this.is_cart);
        if (!this.posPayDialog.isShowing()) {
            this.posPayDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showSmokePosDialog(GetOrderModel getOrderModel, String m, boolean isClick) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setTotalPrice(String code, String totalPrice, String disAmount) {
        this.totalPrice = totalPrice;
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showPayMentDialog(GetOrderModel getOrderModel) {
        PayMentDialog payMentDialog = this.payMentDialog;
        if (payMentDialog != null) {
            payMentDialog.dismiss();
            this.payMentDialog = null;
        }
        PayMentDialog payMentDialog2 = new PayMentDialog(this.context);
        this.payMentDialog = payMentDialog2;
        payMentDialog2.setCancelable(false);
        this.payMentDialog.initData(this.totalPrice);
        if (!this.payMentDialog.isShowing()) {
            this.payMentDialog.show();
        }
        this.payMentDialog.getOrderAlipay(getOrderModel, this.data, this.is_cart);
    }

    private void dismissPosDialog() {
        PosPayDialog posPayDialog = this.posPayDialog;
        if (posPayDialog != null) {
            posPayDialog.dismiss();
            this.posPayDialog = null;
        }
        PayMentDialog payMentDialog = this.payMentDialog;
        if (payMentDialog != null) {
            payMentDialog.dismiss();
            this.payMentDialog = null;
        }
    }

    private void dismissWxPayScanDialog() {
        WxPaySmallScanDialog wxPaySmallScanDialog = this.wxPaySmallScanDialog;
        if (wxPaySmallScanDialog != null) {
            wxPaySmallScanDialog.dismiss();
            this.wxPaySmallScanDialog = null;
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void readICButtonListener() {
    }

    @Override // en.openvem.standardv2.module.interfase.CashInterfase
    public void pay(double price) throws NumberFormatException {
        try {
            double total_price = Double.parseDouble(this.totalPrice);
            double d = this.cash_price + price;
            this.cash_price = d;
            this.smallAccountPresentCmpl.showCashDialog(d);
            if (total_price <= this.cash_price) {
                ConfigUtil.order_satus = "coin";
                this.smallAccountPresentCmpl.doCashPay(this.cash_price);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.module.interfase.CashInterfase
    public void pay() throws NumberFormatException {
        try {
            this.smallAccountPresentCmpl.doPosPay();
            Double.parseDouble(this.totalPrice);
            ConfigUtil.order_satus = ConfigUtil.pay_code_pos;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.module.interfase.CashInterfase
    public void pay(String pay_code) {
        try {
            this.smallAccountPresentCmpl.doPosPay();
            ConfigUtil.order_satus = pay_code;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.module.interfase.CashInterfase
    public void yedPay() {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setSimpleDraweeView(String uri) {
        Uri uri1 = Uri.parse(uri);
        this.wxpay_face_image.setImageURI(uri1);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setCoupos(boolean status) {
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void success() {
        this.smallAccountPresentCmpl.paySuccess();
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void doPay(String car_no) {
        List<PayStatusDataModel> list = this.payStatusDataModels;
        if (list != null && list.get(0).getVip_status() == 1) {
            this.smallAccountPresentCmpl.doPay(car_no);
        } else {
            this.smallAccountPresentCmpl.showMsg("Membership card function has been closed, please choose other payment method");
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void paySuccess(int order_id, String order_no) {
        dismissWxPayScanDialog();
        this.order_status = true;
        OrderMainEnBean orderMainEnBean = new OrderMainEnBean();
        orderMainEnBean.setIs_cart(0);
        orderMainEnBean.setOrder_no(order_no);
        orderMainEnBean.setOrder_number(1);
        orderMainEnBean.setOrder_time(TimeUtil.getDateString());
        orderMainEnBean.setOrder_detailed_time(TimeUtil.getTimeString());
        orderMainEnBean.setPay_status(ConfigUtil.order_satus);
        orderMainEnBean.setUpdate_status(1);
        try {
            OrderSqlEnUtil.getInstance().insertSql(this.context, this.data, orderMainEnBean);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.smallAccountPresentCmpl.deliver(order_id);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void deliver(int order_id, String order_no) throws IOException {
        ((HomeSmallActivity) this.context).addContentView(this.smallRechangeDoingStatus);
        String pay_success = Language.getProperties_3("pay_success_" + ConfigUtil.select_Language);
        this.smallRechangeDoingStatus.initData(R.mipmap.small_pay_success, pay_success);
        this.smallRechangeDoingStatus.startTimer();
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, this.totalPrice);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setTotalPriceAndNumber(String number, String price) {
        this.small_account_total_number.setText(number);
        this.totalPrice = price;
        this.small_account_total_price.setText(ConfigUtil.currency + this.totalPrice);
        Log.d(this.TAG, "totalPrice:" + this.totalPrice);
    }

    private String padPrice(String price) {
        if (price != null) {
            while (price.length() != 8) {
                price = ConfigUtil.WX_FACE_YONG_UNKNOW + price;
            }
        }
        return price;
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void startServie(int order_id, String url) {
        OrderNew.getInstance().startOrderTimer(order_id, url);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setAlipayBitmap(Bitmap bitmap) {
    }

    @Override // android.view.View
    public void onFinishInflate() {
        super.onFinishInflate();
        Log.e(this.TAG, "onFinishInflate");
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setAlipayError(String msg) {
    }

    @Override // en.openvem.standardv2.module.interfase.CoinInterfase
    public void coinData(int count) {
    }

    public void showProgressSpinner() {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void stopProgressSpinner() {
        AnimationDrawable animationDrawable = this.adProgressSpinner;
        if (animationDrawable != null && animationDrawable.isRunning()) {
            this.adProgressSpinner.stop();
            this.adProgressSpinner = null;
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(M8o1PayModel m) {
        TextView textView = this.tv_vac;
        if (textView != null) {
            textView.setText("Current available balance:" + ConfigUtil.currency + m.getM810_vacancies());
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        DataSql dataSql = new DataSql(this.context);
        this.payStatusDataModels = dataSql.get_Pay_Status_Data();
        dataSql.Close();
        ConfigUtil.ORDERCANCEL = 0;
        this.smallAccountPresentCmpl.startOrderTime();
        M810xSerialPortUtil.getInstance().setCom_send_type("E10300050002");
        M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf("E10300050002")));
        showProgressSpinner();
        this.order_status = false;
        this.cash_price = 0.0d;
        PayCallBack.setCallBack(this);
        CoinCallBack.setCallBack(this);
        OrderPayCallBack.setCallBack(this);
        List<PayStatusDataModel> list = this.payStatusDataModels;
        if (list != null && list.get(0).getCash_status() == 1) {
            CashCallBack.setCallBack(this);
            this.tv_cash_status.setText(this.context.getString(R.string.pay_cash_use));
        } else {
            this.tv_cash_status.setText("The cash function has been disabled");
        }
        Log.e(this.TAG, "onAttachedToWindow：");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        List<PayStatusDataModel> list = this.payStatusDataModels;
        if (list != null) {
            list.clear();
            this.payStatusDataModels = null;
        }
        PayCallBack.setCallBack(null);
        CoinCallBack.setCallBack(null);
        OrderPayCallBack.setCallBack(null);
        CashCallBack.setCallBack(null);
        this.smallAccountPresentCmpl.cancelTimer();
        stopProgressSpinner();
        this.smallAccountPresentCmpl.recycle();
        if (!this.order_status) {
            this.smallAccountPresentCmpl.cancelOrder();
        }
        OrderNew.getInstance().stopOrderTimer();
        this.accountListViewAdapter = null;
        List<GoodsDataModel> list2 = this.data;
        if (list2 != null) {
            if (this.is_cart == 1) {
                list2.clear();
            } else {
                list2.clear();
            }
        }
        CouponsDialog couponsDialog = this.couponsDialog;
        if (couponsDialog != null) {
            couponsDialog.dismiss();
            this.couponsDialog = null;
        }
        CashDialog cashDialog = this.cashDialog;
        if (cashDialog != null) {
            cashDialog.dismiss();
            this.cashDialog = null;
        }
        dismissWxPayScanDialog();
        dismissPosDialog();
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    @Override // en.openvem.standardv2.module.interfase.OrderPayInterface
    public void orderPaySuccess(int order_id, String order_no) throws IOException {
        Log.e(this.TAG, "paySuccess: " + order_id);
        OrderMainEnBean orderMainEnBean = new OrderMainEnBean();
        orderMainEnBean.setIs_cart(0);
        orderMainEnBean.setOrder_no(order_no);
        orderMainEnBean.setOrder_number(1);
        orderMainEnBean.setOrder_time(TimeUtil.getDateString());
        orderMainEnBean.setOrder_detailed_time(TimeUtil.getTimeString());
        orderMainEnBean.setPay_status(ConfigUtil.order_satus);
        orderMainEnBean.setUpdate_status(1);
        OrderSqlEnUtil.getInstance().insertSql(this.context, this.data, orderMainEnBean);
        this.order_status = true;
        ((HomeSmallActivity) this.context).addContentView(this.smallRechangeDoingStatus);
        String pay_success = Language.getProperties_3("pay_success_" + ConfigUtil.select_Language);
        this.smallRechangeDoingStatus.initData(R.mipmap.small_pay_success, pay_success);
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, this.totalPrice);
        this.smallRechangeDoingStatus.startTimer();
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showCouponsDialog(String order_no) {
        CouponsDialog couponsDialog = this.couponsDialog;
        if (couponsDialog != null) {
            couponsDialog.dismiss();
            this.couponsDialog = null;
        }
        CouponsDialog couponsDialog2 = new CouponsDialog(this.context, order_no);
        this.couponsDialog = couponsDialog2;
        couponsDialog2.setCancelable(false);
        this.couponsDialog.show();
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showCashDialog(double msg) {
        if (this.cashDialog == null) {
            CashDialog cashDialog = new CashDialog(this.context);
            this.cashDialog = cashDialog;
            cashDialog.setCancelable(false);
        }
        if (!this.cashDialog.isShowing()) {
            this.cashDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setOrderTime(String msg) {
        this.small_account_order_time.setText(msg);
        if (WxPaySmallScanDialog.wxpay_retime_tv != null) {
            WxPaySmallScanDialog.wxpay_retime_tv.setText(msg);
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void back() {
        ((HomeSmallActivity) this.context).hideOrderCancelView();
        ((HomeSmallActivity) this.context).setOrderCancel(true);
        if (ConfigUtil.ORDERCANCEL == 0) {
            Context context = this.context;
            ((HomeSmallActivity) context).addContentView(((HomeSmallActivity) context).homePageView);
        } else if (ConfigUtil.ORDERCANCEL == 1) {
            Context context2 = this.context;
            ((HomeSmallActivity) context2).addContentView(((HomeSmallActivity) context2).smallPickGoods);
        } else {
            Context context3 = this.context;
            ((HomeSmallActivity) context3).addContentView(((HomeSmallActivity) context3).smallVip);
        }
    }
}
