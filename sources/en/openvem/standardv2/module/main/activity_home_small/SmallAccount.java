package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.AnimationDrawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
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
import en.openvem.standardv2.module.interfase.CashInterfase;
import en.openvem.standardv2.module.interfase.CoinInterfase;
import en.openvem.standardv2.module.interfase.OrderPayInterface;
import en.openvem.standardv2.module.interfase.PayInterfase;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.presenter.SmallAccountPresentCmpl;
import en.openvem.standardv2.ui.SmallAccountView;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class SmallAccount extends LinearLayout implements View.OnClickListener, SmallAccountView, PayInterfase, CoinInterfase, OrderPayInterface, CashInterfase {
    private String TAG;
    private AccountListViewAdapter accountListViewAdapter;
    private AnimationDrawable adProgressSpinner;
    private CashDialog cashDialog;
    private double cash_price;
    Context context;
    private CouponsDialog couponsDialog;
    private List<GoodsDataModel> data;
    LinearLayout include_small_account_coupons;
    private int is_cart;
    private boolean mReceiverTag;
    IntentFilter myIntentFilter;
    private boolean order_status;
    private List<PayStatusDataModel> payStatusDataModels;
    private SmallAccountPresentCmpl smallAccountPresentCmpl;
    private SmallRechangeDoingStatus smallRechangeDoingStatus;
    ImageView small_account_alipay;
    TextView small_account_error;
    ListView small_account_listview;
    View small_account_loading;
    private TextView small_account_order_time;
    private TextView small_account_total_number;
    private TextView small_account_total_price;
    private String totalPrice;
    private TextView tv_cash_status;
    private TextView tv_vip_status;

    public SmallAccount(Context context) {
        this(context, null);
        this.context = context;
        this.smallAccountPresentCmpl = new SmallAccountPresentCmpl(this, context);
        initView();
    }

    public SmallAccount(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallAccount(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = "SmallAccount";
        this.couponsDialog = null;
        this.cashDialog = null;
        this.mReceiverTag = false;
        this.order_status = false;
        this.totalPrice = "";
        this.cash_price = 0.0d;
    }

    public void initView() {
        LayoutInflater.from(this.context).inflate(R.layout.home_small_account, this);
        this.smallRechangeDoingStatus = new SmallRechangeDoingStatus(this.context);
        this.small_account_listview = (ListView) findViewById(R.id.small_account_listview);
        this.small_account_alipay = (ImageView) findViewById(R.id.small_account_alipay);
        this.small_account_total_number = (TextView) findViewById(R.id.small_account_total_number);
        this.small_account_total_price = (TextView) findViewById(R.id.small_account_total_price);
        this.small_account_order_time = (TextView) findViewById(R.id.small_account_order_time);
        this.small_account_loading = findViewById(R.id.small_account_loading);
        this.small_account_error = (TextView) findViewById(R.id.small_account_error);
        this.tv_vip_status = (TextView) findViewById(R.id.tv_vip_status);
        this.tv_cash_status = (TextView) findViewById(R.id.tv_cash_status);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.include_small_account_coupons);
        this.include_small_account_coupons = linearLayout;
        linearLayout.setOnClickListener(this);
    }

    public void initData(List<GoodsDataModel> data, int is_cart) throws JSONException {
        List<PayStatusDataModel> list = this.payStatusDataModels;
        if (list != null && list.get(0).getScan_status() == 1) {
            this.smallAccountPresentCmpl.getOrderAlipay(data, is_cart);
        } else {
            setAlipayError("scan code payment closed");
        }
        List<PayStatusDataModel> list2 = this.payStatusDataModels;
        if (list2 != null && list2.get(0).getVip_status() == 1) {
            this.tv_vip_status.setText(this.context.getString(R.string.pay_vip_use));
        } else {
            this.tv_vip_status.setText("membership card function has been turned off");
        }
        AccountListViewAdapter accountListViewAdapter = new AccountListViewAdapter(this.context, data);
        this.accountListViewAdapter = accountListViewAdapter;
        this.small_account_listview.setAdapter((ListAdapter) accountListViewAdapter);
        this.smallRechangeDoingStatus.getData(data);
        this.data = data;
        this.is_cart = is_cart;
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
                    ToastUtil.showToast(this.context, "coupon function has been closed");
                    break;
                }
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showPosDialog(GetOrderModel getOrderModel, String m, boolean isClick) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showSmokePosDialog(GetOrderModel getOrderModel, String m, boolean isClick) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showYedPayDialog(GetOrderModel getOrderModel, String m) {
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
            double total_price = Double.parseDouble(this.totalPrice);
            ConfigUtil.order_satus = "coin";
            this.smallAccountPresentCmpl.doCashPay(total_price);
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
    public void setCoupos(boolean status) {
        this.include_small_account_coupons.setClickable(status);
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
        this.order_status = true;
        OrderMainEnBean orderMainEnBean = new OrderMainEnBean();
        orderMainEnBean.setIs_cart(0);
        orderMainEnBean.setOrder_no(order_no);
        orderMainEnBean.setGoods_pay_price(this.cash_price + "");
        orderMainEnBean.setOrder_number(1);
        orderMainEnBean.setOrder_time(TimeUtil.getDateString());
        orderMainEnBean.setOrder_detailed_time(TimeUtil.getTimeString());
        orderMainEnBean.setPay_status(ConfigUtil.order_satus);
        orderMainEnBean.setUpdate_status(1);
        OrderSqlEnUtil.getInstance().insertSql(this.context, this.data, orderMainEnBean);
        this.smallAccountPresentCmpl.deliver(order_id);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void deliver(int order_id, String order_no) {
        ((HomeSmallActivity) this.context).addContentView(this.smallRechangeDoingStatus);
        this.smallRechangeDoingStatus.initData(R.mipmap.small_pay_success, "pay success");
        this.smallRechangeDoingStatus.startTimer();
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, null);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showWxPayScanDialog(GetOrderModel getOrderModel) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setSimpleDraweeView(String uri) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showPayMentDialog(GetOrderModel getOrderModel) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setTotalPrice(String code, String totalPrice, String disAmount) {
        this.totalPrice = totalPrice;
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setTotalPriceAndNumber(String number, String price) {
        this.small_account_total_number.setText(number);
        this.totalPrice = price;
        this.small_account_total_price.setText("$" + this.totalPrice);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void startServie(int order_id, String url) {
        OrderNew.getInstance().startOrderTimer(order_id, url);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setAlipayBitmap(Bitmap bitmap) {
        this.small_account_loading.setVisibility(8);
        this.small_account_error.setVisibility(8);
        this.small_account_alipay.setVisibility(0);
        this.small_account_alipay.setImageBitmap(bitmap);
    }

    @Override // android.view.View
    public void onFinishInflate() {
        super.onFinishInflate();
        Log.e(this.TAG, "onFinishInflate");
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setAlipayError(String msg) {
        stopProgressSpinner();
        this.small_account_loading.setVisibility(8);
        this.small_account_error.setVisibility(0);
        this.small_account_error.setText(msg);
        this.small_account_alipay.setVisibility(8);
    }

    @Override // en.openvem.standardv2.module.interfase.CoinInterfase
    public void coinData(int count) {
    }

    public void showProgressSpinner() {
        this.small_account_loading.setVisibility(0);
        this.small_account_alipay.setVisibility(8);
        this.small_account_error.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void stopProgressSpinner() {
        AnimationDrawable animationDrawable = this.adProgressSpinner;
        if (animationDrawable != null && animationDrawable.isRunning()) {
            this.adProgressSpinner.stop();
            this.adProgressSpinner = null;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        DataSql dataSql = new DataSql(this.context);
        this.payStatusDataModels = dataSql.get_Pay_Status_Data();
        dataSql.Close();
        ConfigUtil.ORDERCANCEL = 0;
        this.smallAccountPresentCmpl.startOrderTime();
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
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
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
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    @Override // en.openvem.standardv2.module.interfase.OrderPayInterface
    public void orderPaySuccess(int order_id, String order_no) {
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
        this.smallRechangeDoingStatus.initData(R.mipmap.small_pay_success, "pay success");
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, null);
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
