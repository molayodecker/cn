package en.openvem.standardv2.module.waimaov3_smoke;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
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
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android_serialport_api.m801x.CallBack.M8o1PayModel;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import butterknife.BindView;
import butterknife.BindViews;
import butterknife.ButterKnife;
import co.intella.scan2pay.Utility;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.zxing.MultiFormatWriter;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.IntellaConfig;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GetOrderModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.model.PayStatusDataModel;
import en.openvem.standardv2.module.CallBack.CashCallBack;
import en.openvem.standardv2.module.CallBack.CoinCallBack;
import en.openvem.standardv2.module.CallBack.OrderPayCallBack;
import en.openvem.standardv2.module.CallBack.PayCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.dialog.QrFlbDialog;
import en.openvem.standardv2.module.dialog.QrFlbSelectDialog;
import en.openvem.standardv2.module.dialog.WxPaySmallScanDialog;
import en.openvem.standardv2.module.interfase.CashInterfase;
import en.openvem.standardv2.module.interfase.CoinInterfase;
import en.openvem.standardv2.module.interfase.OrderPayInterface;
import en.openvem.standardv2.module.interfase.PayInterfase;
import en.openvem.standardv2.module.main.OrderNew;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeWaimaoSettlementListViewAdapter;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.FiservDilaog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeCashDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePayMentDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePaySuccessDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokePosDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeQrDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoPickupCodeInputDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelInputDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeYedPayDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.aba.AbaDilaog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.khqr.KhqrDilaog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.sypay.SYpayDilaog;
import en.openvem.standardv2.module.waimaov3_smoke.pay.SmokePayBean;
import en.openvem.standardv2.module.waimaov3_smoke.pay.SmokePosPay;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.presenter.SmallAccountPresentCmpl;
import en.openvem.standardv2.ui.SmallAccountView;
import en.openvem.standardv2.utils.BitUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.RequestBody;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SmokeWaimaoSettlement extends LinearLayout implements View.OnClickListener, SmallAccountView, PayInterfase, CoinInterfase, OrderPayInterface, CashInterfase {
    private final int QRCODE_EXPIRE_TIME;
    private String TAG;
    private final int TIMEOUT_OLPAY_WAITING;
    public AbaDilaog abaDilaog;
    private List<GoodsDataModel> account_data;
    private Bitmap bitmap;
    private String body;
    public SmokeCashDialog cashDialog;
    private double cash_price;
    Context context;
    private int curr_pos;
    public FiservDilaog fiservDilaog;
    public QrFlbSelectDialog flbSelectDialog;
    private Handler handler;

    @BindView(R.id.include_waimao_settlement_cash)
    ConstraintLayout include_waimao_settlement_cash;
    private boolean intella_select;
    public boolean isPayFiled;
    private int is_cart;
    public KhqrDilaog khqrDilaog;
    private int order_id;
    private String order_no;
    private boolean order_status;
    public SmokePayBean payBean;
    private SmokePayMentDialog payMentDialog;
    private List<PayStatusDataModel> payStatusDataModels;
    public SmokePaySuccessDialog paySuccessDialog;
    public SmokePosPay posPay;
    public SmokeQrDialog qrDialog;
    public QrFlbDialog qrFlbDialog;

    @BindView(R.id.rappel_add)
    ImageView rappel_add;

    @BindView(R.id.reppel_discount_)
    TextView reppel_discount_;

    @BindView(R.id.reppel_discount_amount)
    TextView reppel_discount_amount;

    @BindView(R.id.reppel_discount_code)
    TextView reppel_discount_code;

    @BindView(R.id.reppel_enter_discount_amount)
    TextView reppel_enter_discount_amount;

    @BindView(R.id.reppel_total_pay)
    TextView reppel_total_pay;

    @BindView(R.id.reppel_total_pay_amount)
    TextView reppel_total_pay_amount;

    @BindView(R.id.reppel_total_pay_amount_he)
    TextView reppel_total_pay_amount_he;

    @BindView(R.id.reppel_total_pay_he)
    TextView reppel_total_pay_he;

    @BindView(R.id.reppel_total_product)
    TextView reppel_total_product;

    @BindView(R.id.reppel_total_product_amount)
    TextView reppel_total_product_amount;
    public SmallAccountPresentCmpl smallAccountPresentCmpl;
    public SmokeWaimaoRechangeDoingStatus smallRechangeDoingStatus;
    public SmokePosDialog smokePosDialog;
    public SYpayDilaog sypayDilaog;
    private String totalPrice;
    private SmokeWaimaoSettlementListViewAdapter waimaoHomeListViewAdapter;
    public SmokeWaimaoPickupCodeInputDialog waimaoPickupCodeInputDialog;
    public SmokeWaimaoRappelInputDialog waimaoRappelInputDialog;
    TextView waimao_cash_error;
    ImageView waimao_cash_icon_cash;

    @BindView(R.id.waimao_settlement_back_text)
    TextView waimao_settlement_back_text;

    @BindView(R.id.waimao_settlement_cart_subtotal)
    TextView waimao_settlement_cart_subtotal;
    TextView waimao_settlement_error;

    @BindView(R.id.waimao_settlement_exit)
    ConstraintLayout waimao_settlement_exit;

    @BindView(R.id.waimao_settlement_goods_list)
    ListView waimao_settlement_goods_list;
    ImageView waimao_settlement_image;
    LottieAnimationView waimao_settlement_loading;

    @BindViews({R.id.waimao_settlement_payment_cash_, R.id.waimao_settlement_payment_credit_card_, R.id.waimao_settlement_payment_olpay_, R.id.waimao_settlement_payment_qr_code_, R.id.waimao_settlement_payment_easy_card_, R.id.waimao_settlement_payment_yedpay_, R.id.waimao_settlement_payment_pos_, R.id.waimao_settlement_payment_vip_old, R.id.waimao_settlement_payment_flb_old, R.id.waimao_settlement_payment_khqr_old, R.id.waimao_settlement_payment_PickupCode_, R.id.waimao_settlement_payment_free_receive_, R.id.waimao_settlement_payment_Fiserv_old, R.id.waimao_settlement_payment_aba_old, R.id.waimao_settlement_payment_sypay_old})
    TextView[] waimao_settlement_payment;
    TextView waimao_settlement_payment_PickupCode_;
    TextView waimao_settlement_payment_cash_;
    TextView waimao_settlement_payment_cash_he;
    TextView waimao_settlement_payment_cash_total;
    TextView waimao_settlement_payment_cash_total_he;

    @BindView(R.id.waimao_settlement_payment_method)
    TextView waimao_settlement_payment_method;
    TextView waimao_settlement_payment_price_;
    TextView waimao_settlement_payment_price_he;
    TextView waimao_settlement_payment_price_total;
    TextView waimao_settlement_payment_price_total_he;

    @BindView(R.id.waimao_settlement_payment_time_font)
    TextView waimao_settlement_payment_time_font;

    @BindViews({R.id.tv3, R.id.tv4, R.id.tv5, R.id.tv6, R.id.tv7, R.id.tv8, R.id.tv9, R.id.tv10, R.id.tv11, R.id.tv2, R.id.tv1, R.id.tv12, R.id.tv13, R.id.tv14})
    TextView[] waimao_settlement_payment_tv;

    @BindView(R.id.waimao_settlement_shopping_list)
    TextView waimao_settlement_shopping_list;

    @BindView(R.id.waimao_settlement_total_items)
    TextView waimao_settlement_total_items;

    @BindView(R.id.waimao_settlement_total_price)
    TextView waimao_settlement_total_price;
    public SmokeYedPayDialog yedPayDialog;

    public SmokeWaimaoSettlement(Context context) throws IOException {
        this(context, null);
        this.context = context;
        this.handler = new Handler(Looper.getMainLooper());
        this.smallAccountPresentCmpl = new SmallAccountPresentCmpl(this, context);
        initView();
    }

    public SmokeWaimaoSettlement(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmokeWaimaoSettlement(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.curr_pos = -1;
        this.order_status = false;
        this.totalPrice = "";
        this.cash_price = 0.0d;
        this.intella_select = false;
        this.QRCODE_EXPIRE_TIME = 90;
        this.TIMEOUT_OLPAY_WAITING = 120;
        this.body = "";
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.smoke_waimao_settlement, this);
        ButterKnife.bind(this);
        this.payBean = new SmokePayBean();
        this.smallRechangeDoingStatus = new SmokeWaimaoRechangeDoingStatus(this.context);
        this.posPay = new SmokePosPay(this.context, this, this.handler);
        this.waimao_settlement_exit.setOnClickListener(this);
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.waimao_settlement_payment;
            if (i >= textViewArr.length) {
                break;
            }
            textViewArr[i].setOnClickListener(this);
            i++;
        }
        this.rappel_add.setOnClickListener(this);
        DataSql dataSql = new DataSql(this.context);
        String close_cash = dataSql.getConfigValue(ConfigUtil.CLOSE_CASH, ConfigData.CONFIG_TRUE);
        String close_scan = dataSql.getConfigValue(ConfigUtil.CLOSE_SCAN, ConfigData.CONFIG_TRUE);
        String close_yedpay = dataSql.getConfigValue(ConfigUtil.CLOSE_YEDPAY, ConfigData.CONFIG_TRUE);
        String close_payment = dataSql.getConfigValue(ConfigUtil.CLOSE_PAYMENT, ConfigData.CONFIG_TRUE);
        String close_vip = dataSql.getConfigValue(ConfigUtil.CLOSE_VIP, ConfigData.CONFIG_TRUE);
        String close_vip_old = dataSql.getConfigValue(ConfigUtil.CLOSE_VIP_OLD, ConfigData.CONFIG_TRUE);
        String close_flb = dataSql.getConfigValue(ConfigUtil.CLOSE_FLB, ConfigData.CONFIG_TRUE);
        String close_khqr = dataSql.getConfigValue(ConfigUtil.CLOSE_khqr, ConfigData.CONFIG_TRUE);
        String close_sypay = dataSql.getConfigValue(ConfigUtil.CLOSE_sypay, ConfigData.CONFIG_FALSE);
        String close_aba = dataSql.getConfigValue(ConfigUtil.CLOSE_aba, ConfigData.CONFIG_FALSE);
        String close_Fiserv = dataSql.getConfigValue(ConfigUtil.CLOSE_Fiserv, ConfigData.CONFIG_TRUE);
        String close_PickupCode = dataSql.getConfigValue(ConfigUtil.CLOSE_PickupCode, ConfigData.CONFIG_TRUE);
        String close_FreeReceive = dataSql.getConfigValue(ConfigUtil.CLOSE_FreeReceive, ConfigData.CONFIG_FALSE);
        String close_oly = dataSql.getConfigValue(ConfigUtil.CLOSE_OLY, ConfigData.CONFIG_TRUE);
        String close_pos = dataSql.getConfigValue(ConfigUtil.CLOSE_POS, ConfigData.CONFIG_TRUE);
        dataSql.Close();
        if (!close_cash.equals(ConfigData.CONFIG_TRUE)) {
            hideCash();
        }
        if (!close_yedpay.equals(ConfigData.CONFIG_TRUE)) {
            hideYedPay();
        }
        if (!close_scan.equals(ConfigData.CONFIG_TRUE)) {
            hideQrCode();
        }
        if (!close_payment.equals(ConfigData.CONFIG_TRUE)) {
            hideEasyCard();
        }
        if (!close_vip.equals(ConfigData.CONFIG_TRUE)) {
            hideCreditCard();
        }
        if (!close_oly.equals(ConfigData.CONFIG_TRUE)) {
            hideOlpay();
        }
        if (!close_khqr.equals(ConfigData.CONFIG_TRUE)) {
            hideKhqr();
        }
        if (!close_sypay.equals(ConfigData.CONFIG_TRUE)) {
            hideSYpay();
        }
        if (!close_aba.equals(ConfigData.CONFIG_TRUE)) {
            hideAba();
        }
        if (!close_Fiserv.equals(ConfigData.CONFIG_TRUE)) {
            hideFiserv();
        }
        if (!close_pos.equals(ConfigData.CONFIG_TRUE)) {
            hidePos();
        }
        if (!close_vip_old.equals(ConfigData.CONFIG_TRUE)) {
            hideVip();
        }
        if (!close_flb.equals(ConfigData.CONFIG_TRUE)) {
            hideFlb();
        }
        if (!close_PickupCode.equals(ConfigData.CONFIG_TRUE)) {
            hidePickupCode();
        }
        if (!close_FreeReceive.equals(ConfigData.CONFIG_TRUE)) {
            hideFreeReceive();
        }
        showCashDialog("", false);
        showQrDialog(false);
    }

    public void initData(List<GoodsDataModel> account_data, int is_cart) throws NumberFormatException, IOException {
        int totalnum = DataUtil.getTotalNum(account_data);
        String totalprice = DataUtil.getTotalPrice(this.context, account_data);
        setTotalPriceAndNumber(totalnum + "", totalprice);
        String num = Language.getProperties_new("items_left_" + ConfigUtil.select_Language) + totalnum + Language.getProperties_new("items_" + ConfigUtil.select_Language);
        String pri = ConfigUtil.currency + totalprice;
        this.waimao_settlement_total_price.setText(pri);
        this.reppel_total_product_amount.setText(pri);
        this.reppel_total_pay_amount.setText(pri);
        this.reppel_total_pay_amount_he.setText(pri);
        this.waimao_settlement_total_items.setText(num);
        SmokeWaimaoSettlementListViewAdapter smokeWaimaoSettlementListViewAdapter = this.waimaoHomeListViewAdapter;
        if (smokeWaimaoSettlementListViewAdapter == null) {
            SmokeWaimaoSettlementListViewAdapter smokeWaimaoSettlementListViewAdapter2 = new SmokeWaimaoSettlementListViewAdapter(this.context, account_data, 0.4d);
            this.waimaoHomeListViewAdapter = smokeWaimaoSettlementListViewAdapter2;
            this.waimao_settlement_goods_list.setAdapter((ListAdapter) smokeWaimaoSettlementListViewAdapter2);
        } else {
            smokeWaimaoSettlementListViewAdapter.notifyDataSetChanged();
        }
        this.account_data = account_data;
        if (account_data.size() > 0) {
            this.body = account_data.get(0).getGoods_name();
        }
        this.smallRechangeDoingStatus.getData(account_data);
        this.is_cart = is_cart;
        this.smallAccountPresentCmpl.clearOrder();
        M810xSerialPortUtil.getInstance().isSendPos = false;
        onPayCashClick(false);
        DataSql dataSql = new DataSql(this.context);
        String close_disCode = dataSql.getConfigValue(ConfigUtil.CLOSE_DISCOUNT_CODE, ConfigData.CONFIG_FALSE);
        dataSql.Close();
        if (!close_disCode.equals(ConfigData.CONFIG_TRUE)) {
            hideDisCode();
        } else {
            showDisCode();
        }
        this.reppel_discount_code.setText("");
        this.reppel_discount_.setText("");
        this.isPayFiled = false;
    }

    public void updateInfo() {
        SmokeWaimaoSettlementListViewAdapter smokeWaimaoSettlementListViewAdapter = this.waimaoHomeListViewAdapter;
        if (smokeWaimaoSettlementListViewAdapter != null) {
            smokeWaimaoSettlementListViewAdapter.notifyDataSetChanged();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(M8o1PayModel m) {
        String text = ConfigUtil.currency + m.getM810_vacancies_str();
        LogToFile.d(LogToFile.LOG_COM, "显示金额:" + text + ",数值:" + m.getM810_vacancies(), "M810");
        this.waimao_settlement_payment_cash_total.setText(text);
        this.waimao_settlement_payment_cash_total_he.setText(text);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        ConfigUtil.order_satus = "alipay_wechat";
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
        showQrLoading();
        this.order_status = false;
        this.cash_price = 0.0d;
        PayCallBack.setCallBack(this);
        CoinCallBack.setCallBack(this);
        OrderPayCallBack.setCallBack(this);
        CashCallBack.setCallBack(this);
        List<PayStatusDataModel> list = this.payStatusDataModels;
        if (list == null || list.get(0).getCash_status() != 1) {
            this.waimao_cash_error.setVisibility(0);
            this.waimao_cash_icon_cash.setVisibility(4);
            this.waimao_settlement_payment_cash_.setVisibility(8);
            this.waimao_settlement_payment_cash_total.setVisibility(8);
            this.waimao_settlement_payment_cash_he.setVisibility(8);
            this.waimao_settlement_payment_cash_total_he.setVisibility(8);
            this.waimao_settlement_payment_price_.setVisibility(8);
            this.waimao_settlement_payment_price_he.setVisibility(8);
            this.waimao_settlement_payment_price_total.setVisibility(8);
            this.waimao_settlement_payment_price_total_he.setVisibility(8);
            this.waimao_cash_error.setText("The cash function has been disabled");
        } else {
            this.waimao_cash_error.setVisibility(8);
            this.waimao_cash_error.setText(this.context.getString(R.string.pay_cash_use));
            ImageView imageView = this.waimao_cash_icon_cash;
            if (imageView != null) {
                imageView.setVisibility(0);
            }
            this.waimao_settlement_payment_cash_.setVisibility(0);
            this.waimao_settlement_payment_cash_total.setVisibility(0);
            this.waimao_settlement_payment_cash_he.setVisibility(0);
            this.waimao_settlement_payment_cash_total_he.setVisibility(0);
            this.waimao_settlement_payment_price_.setVisibility(0);
            this.waimao_settlement_payment_price_he.setVisibility(0);
            this.waimao_settlement_payment_price_total.setVisibility(0);
            this.waimao_settlement_payment_price_total_he.setVisibility(0);
        }
        this.smallAccountPresentCmpl.getGetOrderModel().setOrder_no("");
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
        this.intella_select = true;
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
        List<GoodsDataModel> list2 = this.account_data;
        if (list2 != null) {
            list2.clear();
        }
        this.posPay.dismiss();
        onPayUnClick(this.curr_pos);
        this.curr_pos = -1;
        dismissPosDialog();
        dismissYedPayDialogDialog();
        dismissWaimaoRappelInputDialog();
        dismissWaimaoPickupCodeInputDialog();
        dismissCashDialog();
        dismissSmokePosDialog();
        dismissQrDialog();
        this.waimao_settlement_payment_cash_total.setText(ConfigUtil.WX_FACE_YONG_UNKNOW);
        this.waimao_settlement_payment_cash_total_he.setText(ConfigUtil.WX_FACE_YONG_UNKNOW);
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws IOException {
        switch (view.getId()) {
            case R.id.rappel_add /* 2131297219 */:
                showWaimaoRappelInputDialog();
                break;
            case R.id.waimao_settlement_exit /* 2131297747 */:
                Context context = this.context;
                if (context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) context).addContentView(((SmokeWaimaoV3Activity) context).waimaoHome);
                    if (!this.isPayFiled) {
                        M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_pay_cancel);
                        M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_pay_cancel)));
                        break;
                    }
                }
                break;
            case R.id.waimao_settlement_payment_Fiserv_old /* 2131297757 */:
                onPayFiservClick();
                this.rappel_add.setClickable(false);
                break;
            case R.id.waimao_settlement_payment_PickupCode_ /* 2131297758 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error);
                    break;
                } else {
                    onPayPickupCodeClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_aba_old /* 2131297759 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error2 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error2);
                    break;
                } else {
                    onPayAbaClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_cash_ /* 2131297761 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error3 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error3);
                    break;
                } else {
                    onPayCashClick(true);
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_credit_card_ /* 2131297767 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error4 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error4);
                    break;
                } else {
                    onPayCreditCardClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_easy_card_ /* 2131297769 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error5 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error5);
                    break;
                } else {
                    onPayMentClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_flb_old /* 2131297770 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error6 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error6);
                    break;
                } else {
                    onPayFlbClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_free_receive_ /* 2131297771 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error7 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error7);
                    break;
                } else {
                    onPayFreeReceiveClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_khqr_old /* 2131297772 */:
                onPayKhqrClick();
                this.rappel_add.setClickable(false);
                break;
            case R.id.waimao_settlement_payment_olpay_ /* 2131297776 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error8 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error8);
                    break;
                } else {
                    onPayOLPAYClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_pos_ /* 2131297777 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error9 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error9);
                    break;
                } else {
                    onPayPosClick(true);
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_qr_code_ /* 2131297783 */:
                onPayScanClick();
                this.rappel_add.setClickable(false);
                break;
            case R.id.waimao_settlement_payment_sypay_old /* 2131297785 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error10 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error10);
                    break;
                } else {
                    onPaySYpayClick();
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_vip_old /* 2131297787 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error11 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error11);
                    break;
                } else {
                    onPayVipClick(true);
                    this.rappel_add.setClickable(false);
                    break;
                }
            case R.id.waimao_settlement_payment_yedpay_ /* 2131297791 */:
                if (TextUtils.isEmpty(this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no())) {
                    String error12 = Language.getProperties_new("error_order_no_null_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, error12);
                    break;
                } else {
                    onPayYedPay();
                    this.rappel_add.setClickable(false);
                    break;
                }
        }
    }

    private void onPayClick(int pos) {
        if (this.curr_pos == pos) {
            return;
        }
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.waimao_settlement_payment;
            if (i < textViewArr.length) {
                if (pos == i) {
                    textViewArr[i].setBackground(this.context.getResources().getDrawable(R.drawable.bg_waimaov3_smoke_tv_nomal_p));
                } else {
                    textViewArr[i].setBackground(this.context.getResources().getDrawable(R.drawable.smoke_bg_waimaov3_tv));
                }
                i++;
            } else {
                return;
            }
        }
    }

    private void onPayUnClick(int pos) {
        if (pos < 0) {
            return;
        }
        try {
            this.waimao_settlement_payment[pos].setBackground(this.context.getResources().getDrawable(R.drawable.smoke_bg_waimaov3_tv));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void hideFreeReceive() {
        this.waimao_settlement_payment[11].setVisibility(8);
        this.waimao_settlement_payment_tv[10].setVisibility(8);
    }

    public void hidePickupCode() {
        this.waimao_settlement_payment[10].setVisibility(8);
        this.waimao_settlement_payment_tv[9].setVisibility(8);
    }

    public void hideCash() {
        this.waimao_settlement_payment[0].setVisibility(8);
        this.waimao_settlement_payment_tv[0].setVisibility(8);
    }

    public void hideYedPay() {
        this.waimao_settlement_payment[5].setVisibility(8);
        this.waimao_settlement_payment_tv[5].setVisibility(8);
    }

    public void hideCreditCard() {
        this.waimao_settlement_payment[1].setVisibility(8);
        this.waimao_settlement_payment_tv[1].setVisibility(8);
    }

    public void hideOlpay() {
        this.waimao_settlement_payment[2].setVisibility(8);
        this.waimao_settlement_payment_tv[2].setVisibility(8);
    }

    public void hidePos() {
        this.waimao_settlement_payment[6].setVisibility(8);
        this.waimao_settlement_payment_tv[6].setVisibility(8);
    }

    public void hideVip() {
        this.waimao_settlement_payment[7].setVisibility(8);
        this.waimao_settlement_payment_tv[7].setVisibility(8);
    }

    public void hideFlb() {
        this.waimao_settlement_payment[8].setVisibility(8);
        this.waimao_settlement_payment_tv[8].setVisibility(8);
    }

    public void hideKhqr() {
        this.waimao_settlement_payment[9].setVisibility(8);
        this.waimao_settlement_payment_tv[8].setVisibility(8);
    }

    public void hideFiserv() {
        this.waimao_settlement_payment[12].setVisibility(8);
        this.waimao_settlement_payment_tv[11].setVisibility(8);
    }

    public void hideAba() {
        this.waimao_settlement_payment[13].setVisibility(8);
        this.waimao_settlement_payment_tv[12].setVisibility(8);
    }

    public void hideSYpay() {
        this.waimao_settlement_payment[14].setVisibility(8);
        this.waimao_settlement_payment_tv[13].setVisibility(8);
    }

    public void hideDisCode() {
        if (8 != this.reppel_discount_amount.getVisibility()) {
            this.reppel_discount_amount.setVisibility(8);
        }
        if (8 != this.reppel_enter_discount_amount.getVisibility()) {
            this.reppel_enter_discount_amount.setVisibility(8);
        }
        if (8 != this.rappel_add.getVisibility()) {
            this.rappel_add.setVisibility(8);
        }
    }

    public void showDisCode() {
        if (this.reppel_discount_amount.getVisibility() != 0) {
            this.reppel_discount_amount.setVisibility(0);
        }
        if (this.reppel_enter_discount_amount.getVisibility() != 0) {
            this.reppel_enter_discount_amount.setVisibility(0);
        }
        if (this.rappel_add.getVisibility() != 0) {
            this.rappel_add.setVisibility(0);
        }
        this.rappel_add.setClickable(true);
    }

    public void hideQrCode() {
        this.waimao_settlement_payment[3].setVisibility(8);
        this.waimao_settlement_payment_tv[3].setVisibility(8);
    }

    public void hideEasyCard() {
        this.waimao_settlement_payment[4].setVisibility(8);
        this.waimao_settlement_payment_tv[4].setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showWxPayScanDialog(GetOrderModel getOrderModel) throws JSONException, UnsupportedEncodingException {
        initData(getOrderModel, this.account_data, this.is_cart, this.totalPrice);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showPosDialog(GetOrderModel getOrderModel, String m, boolean isClick) {
        this.posPay.initData(this.totalPrice);
        this.posPay.getOrderAlipay(isClick, getOrderModel, this.account_data, this.is_cart, m);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showSmokePosDialog(GetOrderModel getOrderModel, String m, boolean isClick) {
        this.posPay.initData(this.totalPrice);
        SmokePosDialog smokePosDialog = this.smokePosDialog;
        if (smokePosDialog != null) {
            smokePosDialog.getOrderAlipay(isClick, getOrderModel, this.account_data, this.is_cart, m);
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showYedPayDialog(GetOrderModel getOrderModel, String m) {
        this.posPay.initData(this.totalPrice);
        if (m.equals("Flb")) {
            this.posPay.flbPayAlipay(getOrderModel, this.account_data, this.is_cart, m);
        } else {
            this.posPay.yedPayAlipay(getOrderModel, this.account_data, this.is_cart, m);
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
    public void pay() {
        try {
            this.smallAccountPresentCmpl.doPosPay();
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
    public void yedPay() throws NumberFormatException {
        try {
            double total_price = Double.parseDouble(this.totalPrice);
            this.smallAccountPresentCmpl.doYedPay(ConfigUtil.pay_code_yedPay, total_price);
            ConfigUtil.order_satus = ConfigUtil.pay_code_yedPay;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setSimpleDraweeView(String uri) {
        Uri.parse(uri);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setCoupos(boolean status) {
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void success() {
        this.smallAccountPresentCmpl.paySuccess();
    }

    @Override // en.openvem.standardv2.module.interfase.PayInterfase
    public void doPay(String car_no) throws IOException {
        List<PayStatusDataModel> list = this.payStatusDataModels;
        if (list != null && list.get(0).getVip_status() == 1) {
            this.smallAccountPresentCmpl.doPay(car_no);
            return;
        }
        String msg = Language.getProperties_new("card_close_" + ConfigUtil.select_Language);
        this.smallAccountPresentCmpl.showMsg(msg);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void paySuccess(int order_id, String order_no) {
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
            OrderSqlEnUtil.getInstance().insertSql(this.context, this.account_data, orderMainEnBean);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LogToFile.d(LogToFile.LOG_COM, "支付成功出货:order_id：" + order_id + ",order_no:" + order_no, this.TAG);
        this.smallAccountPresentCmpl.deliver(order_id);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void deliver(int order_id, String order_no) throws IOException {
        String pay_success = Language.getProperties_new("pay_success_" + ConfigUtil.select_Language);
        showPaySuccessDialog();
        this.smallRechangeDoingStatus.initData(R.mipmap.pic_done, pay_success);
        this.smallRechangeDoingStatus.startTimer();
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, this.totalPrice);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setTotalPriceAndNumber(String number, String price) {
        this.totalPrice = price;
        this.waimao_settlement_payment_price_total_he.setText(ConfigUtil.currency + this.totalPrice);
        this.waimao_settlement_payment_price_total.setText(ConfigUtil.currency + this.totalPrice);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setTotalPrice(String code, String totalPrice, String disAmount) {
        this.totalPrice = totalPrice;
        String pri = ConfigUtil.currency + totalPrice;
        this.reppel_total_pay_amount.setText(pri);
        this.reppel_total_pay_amount_he.setText(pri);
        this.reppel_discount_code.setText(disAmount);
        this.reppel_discount_code.setVisibility(0);
        this.reppel_discount_.setText(code);
        this.reppel_discount_.setVisibility(0);
        this.rappel_add.setVisibility(8);
        this.waimao_settlement_payment_price_total.setText(pri);
        this.waimao_settlement_payment_price_total_he.setText(pri);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void startServie(int order_id, String url) {
        OrderNew.getInstance().startOrderTimer(order_id, url);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setAlipayBitmap(Bitmap bitmap) {
        showQr(bitmap);
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setAlipayError(String msg) {
        showError(msg);
    }

    @Override // en.openvem.standardv2.module.interfase.CoinInterfase
    public void coinData(int count) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void stopProgressSpinner() {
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
        OrderSqlEnUtil.getInstance().insertSql(this.context, this.account_data, orderMainEnBean);
        showPaySuccessDialog();
        this.order_status = true;
        String pay_success = Language.getProperties_new("pay_success_" + ConfigUtil.select_Language);
        this.smallRechangeDoingStatus.initData(R.mipmap.pic_done, pay_success);
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, this.totalPrice);
        this.smallRechangeDoingStatus.startTimer();
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showCouponsDialog(String order_no) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showCashDialog(double msg) {
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void setOrderTime(String msg) {
        StringBuilder sb = new StringBuilder();
        sb.append(Language.getProperties_new("payment_time_" + ConfigUtil.select_Language));
        sb.append(msg);
        sb.append(Language.getProperties_new("seconds_" + ConfigUtil.select_Language));
        String text = sb.toString();
        this.waimao_settlement_payment_time_font.setText(text);
        if (WxPaySmallScanDialog.wxpay_retime_tv != null) {
            WxPaySmallScanDialog.wxpay_retime_tv.setText(msg);
        }
        try {
            SmokeCashDialog smokeCashDialog = this.cashDialog;
            if (smokeCashDialog != null) {
                smokeCashDialog.waimao_settlement_payment_time_font.setText(text);
            }
            SmokePosDialog smokePosDialog = this.smokePosDialog;
            if (smokePosDialog != null) {
                smokePosDialog.waimao_settlement_payment_time_font.setText(text);
            }
            SmokeQrDialog smokeQrDialog = this.qrDialog;
            if (smokeQrDialog != null) {
                smokeQrDialog.waimao_settlement_payment_time_font.setText(text);
            }
            QrFlbDialog qrFlbDialog = this.qrFlbDialog;
            if (qrFlbDialog != null) {
                qrFlbDialog.waimao_settlement_payment_time_font.setText(text);
            }
            FiservDilaog fiservDilaog = this.fiservDilaog;
            if (fiservDilaog != null) {
                fiservDilaog.waimao_settlement_payment_time_font.setText(text);
            }
            SYpayDilaog sYpayDilaog = this.sypayDilaog;
            if (sYpayDilaog != null) {
                sYpayDilaog.waimao_settlement_payment_time_font.setText(text);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void back() {
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).addContentView(((SmokeWaimaoV3Activity) context).waimaoHome);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:8:0x00bf  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public int GetOrderStatus(java.lang.String r17) throws android.content.res.Resources.NotFoundException, java.security.NoSuchAlgorithmException, java.io.IOException {
        /*
            r16 = this;
            r1 = r16
            java.util.HashMap r0 = new java.util.HashMap
            r0.<init>()
            r2 = r0
            java.util.Date r0 = new java.util.Date
            r0.<init>()
            java.lang.String r3 = "yyyyMMddhhmmss"
            java.lang.CharSequence r0 = android.text.format.DateFormat.format(r3, r0)
            java.lang.String r3 = r0.toString()
            java.lang.String r0 = "Method"
            java.lang.String r4 = "00000"
            r2.put(r0, r4)
            java.lang.String r0 = "ServiceType"
            java.lang.String r4 = "SingleOrderQuery"
            r2.put(r0, r4)
            en.openvem.standardv2.module.mysqlite.installdata.DataSql r0 = new en.openvem.standardv2.module.mysqlite.installdata.DataSql
            android.content.Context r4 = r1.context
            r0.<init>(r4)
            r4 = r0
            java.lang.String r0 = "intella_account"
            java.lang.String r5 = "S2PT90000"
            java.lang.String r5 = r4.getConfigValue(r0, r5)
            java.lang.String r0 = "intella_deal_password"
            java.lang.String r6 = "9000"
            java.lang.String r6 = r4.getConfigValue(r0, r6)
            r4.Close()
            java.lang.String r7 = en.openvem.standardv2.config.IntellaConfig.getSHA256(r6)
            java.lang.String r0 = "MchId"
            r2.put(r0, r5)
            java.lang.String r0 = "TradeKey"
            r2.put(r0, r7)
            java.lang.String r0 = "DeviceInfo"
            java.lang.String r8 = "skb0001"
            r2.put(r0, r8)
            java.lang.String r0 = "CreateTime"
            r2.put(r0, r3)
            java.lang.String r0 = "StoreOrderNo"
            r8 = r17
            r2.put(r0, r8)
            java.lang.String r0 = r1.TAG
            java.lang.StringBuilder r9 = new java.lang.StringBuilder
            r9.<init>()
            java.lang.String r10 = "GetOrderStatus:"
            r9.append(r10)
            java.lang.String r11 = r2.toString()
            r9.append(r11)
            java.lang.String r9 = r9.toString()
            android.util.Log.e(r0, r9)
            r9 = -1
            android.content.Context r0 = r1.context     // Catch: java.lang.Exception -> Ldf
            android.content.res.Resources r0 = r0.getResources()     // Catch: java.lang.Exception -> Ldf
            r11 = 2131623936(0x7f0e0000, float:1.8875038E38)
            java.io.InputStream r0 = r0.openRawResource(r11)     // Catch: java.lang.Exception -> Ldf
            r11 = r0
            java.lang.String r0 = "https://a.intella.co/allpaypass/api/general"
            java.lang.String r0 = co.intella.scan2pay.Utility.doRequest(r0, r11, r2)     // Catch: java.lang.Throwable -> Ld1
            java.lang.String r12 = r1.TAG     // Catch: java.lang.Throwable -> Ld1
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> Ld1
            r13.<init>()     // Catch: java.lang.Throwable -> Ld1
            r13.append(r10)     // Catch: java.lang.Throwable -> Ld1
            r13.append(r0)     // Catch: java.lang.Throwable -> Ld1
            java.lang.String r10 = r13.toString()     // Catch: java.lang.Throwable -> Ld1
            android.util.Log.e(r12, r10)     // Catch: java.lang.Throwable -> Ld1
            com.google.gson.GsonBuilder r10 = new com.google.gson.GsonBuilder     // Catch: java.lang.Throwable -> Ld1
            r10.<init>()     // Catch: java.lang.Throwable -> Ld1
            com.google.gson.Gson r10 = r10.create()     // Catch: java.lang.Throwable -> Ld1
            java.lang.Class<en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement$TestOLPay$SingleOrderQueryResponse> r12 = en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.TestOLPay.SingleOrderQueryResponse.class
            java.lang.Object r12 = r10.fromJson(r0, r12)     // Catch: java.lang.Throwable -> Ld1
            en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement$TestOLPay$SingleOrderQueryResponse r12 = (en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.TestOLPay.SingleOrderQueryResponse) r12     // Catch: java.lang.Throwable -> Ld1
            en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement$TestOLPay$SingleOrderQueryData r13 = r12.Data     // Catch: java.lang.Throwable -> Ld1
            java.lang.String r13 = r13.OrderStatus     // Catch: java.lang.Throwable -> Ld1
            int r13 = java.lang.Integer.parseInt(r13)     // Catch: java.lang.Throwable -> Ld1
            r15 = 1
            if (r13 != r15) goto Lc1
        Lbf:
            r14 = 0
            goto Lcb
        Lc1:
            r14 = 2
            if (r13 != r14) goto Lc6
            r14 = 1
            goto Lcb
        Lc6:
            r14 = 3
            if (r13 != r14) goto Lca
            goto Lbf
        Lca:
            r14 = -1
        Lcb:
            if (r11 == 0) goto Ld0
            r11.close()     // Catch: java.lang.Exception -> Ldf
        Ld0:
            return r14
        Ld1:
            r0 = move-exception
            r10 = r0
            if (r11 == 0) goto Lde
            r11.close()     // Catch: java.lang.Throwable -> Ld9
            goto Lde
        Ld9:
            r0 = move-exception
            r12 = r0
            r10.addSuppressed(r12)     // Catch: java.lang.Exception -> Ldf
        Lde:
            throw r10     // Catch: java.lang.Exception -> Ldf
        Ldf:
            r0 = move-exception
            return r9
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.GetOrderStatus(java.lang.String):int");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ShowQRCode(GetOrderModel getOrderModel, final String url) {
        getOrderModel.setOlay_url(url);
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.1
            @Override // java.lang.Runnable
            public void run() {
                new MultiFormatWriter();
                try {
                    if (SmokeWaimaoSettlement.this.bitmap != null && !SmokeWaimaoSettlement.this.bitmap.isRecycled()) {
                        SmokeWaimaoSettlement.this.bitmap.recycle();
                        SmokeWaimaoSettlement.this.bitmap = null;
                    }
                    SmokeWaimaoSettlement.this.bitmap = BitUtil.generateBitmap(url, 600, 600);
                    SmokeWaimaoSettlement smokeWaimaoSettlement = SmokeWaimaoSettlement.this;
                    smokeWaimaoSettlement.setAlipayBitmap(smokeWaimaoSettlement.bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /* loaded from: classes3.dex */
    private class TestOLPay extends Thread {
        private GetOrderModel getOrderModel;
        private String total_price;

        public TestOLPay(GetOrderModel getOrderModel, String total_price) {
            this.getOrderModel = getOrderModel;
            this.total_price = total_price;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws Throwable {
            Throwable th;
            Map<String, String> requestMap = new HashMap<>();
            Calendar calendar = Calendar.getInstance();
            String dateString = DateFormat.format("yyyyMMddHHmmss", calendar.getTime()).toString();
            DataSql dataSql = new DataSql(SmokeWaimaoSettlement.this.context);
            String account = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, IntellaConfig.INTELLA_ACCOUNT);
            String password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, IntellaConfig.INTELLA_DEAL_PASSWORD);
            dataSql.Close();
            String trade_key = IntellaConfig.getSHA256(password);
            requestMap.put("Method", "00000");
            requestMap.put("ServiceType", ConfigUtil.PAY_INTELLA_OLPAY);
            requestMap.put("MchId", account);
            requestMap.put("TradeKey", trade_key);
            requestMap.put("DeviceInfo", "skb0001");
            requestMap.put("CreateTime", dateString);
            requestMap.put("StoreOrderNo", this.getOrderModel.getOrder_no());
            requestMap.put("Body", SmokeWaimaoSettlement.this.body);
            requestMap.put("TotalFee", this.total_price);
            calendar.add(13, 90);
            String expireDateString = DateFormat.format("yyyyMMddHHmmss", calendar.getTime()).toString();
            requestMap.put("TimeExpire", expireDateString);
            try {
                InputStream rsaPubKeyStream = SmokeWaimaoSettlement.this.context.getResources().openRawResource(R.raw.stage_pub);
                try {
                    try {
                        String response = Utility.doRequest(IntellaConfig.INTELLA_URL, rsaPubKeyStream, requestMap);
                        Log.e(SmokeWaimaoSettlement.this.TAG, "TestOLPay:" + response);
                        Gson gson = new GsonBuilder().create();
                        final OLPayResponse olpayRsp = (OLPayResponse) gson.fromJson(response, OLPayResponse.class);
                        if (olpayRsp.Header.StatusCode.equals("0000")) {
                            SmokeWaimaoSettlement.this.ShowQRCode(this.getOrderModel, olpayRsp.Data.urlToken);
                            Thread.sleep(DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS);
                            int resultCode = -1;
                            int timeoutCounter = 0;
                            SmokeWaimaoSettlement.this.intella_select = false;
                            while (!SmokeWaimaoSettlement.this.intella_select) {
                                int iGetOrderStatus = SmokeWaimaoSettlement.this.GetOrderStatus(this.getOrderModel.getOrder_no());
                                resultCode = iGetOrderStatus;
                                if (-1 != iGetOrderStatus) {
                                    break;
                                }
                                Thread.sleep(1000L);
                                int timeoutCounter2 = timeoutCounter + 1;
                                if (timeoutCounter2 > 120) {
                                    break;
                                }
                                Map<String, String> requestMap2 = requestMap;
                                try {
                                    final String remindingSecs = String.format("Countdown: %d secs", Integer.valueOf(120 - timeoutCounter2));
                                    timeoutCounter = timeoutCounter2;
                                    SmokeWaimaoSettlement.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.TestOLPay.2
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            Log.e(SmokeWaimaoSettlement.this.TAG, remindingSecs);
                                        }
                                    });
                                    requestMap = requestMap2;
                                } catch (Throwable th2) {
                                    th = th2;
                                }
                            }
                            if (resultCode == 0) {
                                OrderNew.getInstance().stopOrderTimer();
                                CashCallBack.pay();
                                SmokeWaimaoSettlement.this.doPosPay(this.total_price);
                                ConfigUtil.order_satus = ConfigUtil.PAY_INTELLA_OLPAY;
                            }
                            olpayRsp.Header.StatusDesc = resultCode == 0 ? "Trade Succeeded" : resultCode == 1 ? "Trade Failed" : "Trade TimeOut";
                            SmokeWaimaoSettlement.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.TestOLPay.3
                                @Override // java.lang.Runnable
                                public void run() {
                                    SmokeWaimaoSettlement.this.setAlipayError(olpayRsp.Header.StatusDesc);
                                }
                            });
                            if (rsaPubKeyStream != null) {
                                rsaPubKeyStream.close();
                                return;
                            }
                            return;
                        }
                        try {
                            SmokeWaimaoSettlement.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.TestOLPay.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    SmokeWaimaoSettlement.this.setAlipayError(olpayRsp.Header.StatusDesc);
                                }
                            });
                            if (rsaPubKeyStream != null) {
                                try {
                                    rsaPubKeyStream.close();
                                    return;
                                } catch (Exception e) {
                                    e = e;
                                    SmokeWaimaoSettlement.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.TestOLPay.4
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            SmokeWaimaoSettlement.this.setAlipayError(e.getMessage());
                                        }
                                    });
                                    return;
                                }
                            }
                            return;
                        } catch (Throwable th3) {
                            th = th3;
                        }
                    } catch (Exception e2) {
                        e = e2;
                    }
                } catch (Throwable th4) {
                    th = th4;
                }
                if (rsaPubKeyStream == null) {
                    throw th;
                }
                try {
                    rsaPubKeyStream.close();
                    throw th;
                } catch (Throwable th5) {
                    th.addSuppressed(th5);
                    throw th;
                }
            } catch (Exception e3) {
                e = e3;
            }
        }

        class Scan2PayResponseHeader {
            String MchId;
            String ResponseTime;
            String ServiceType;
            String StatusCode;
            String StatusDesc;

            Scan2PayResponseHeader() {
            }
        }

        class OLPayData {
            String urlToken;

            OLPayData() {
            }
        }

        class OLPayResponse {
            OLPayData Data;
            Scan2PayResponseHeader Header;

            OLPayResponse() {
            }
        }

        class SingleOrderQueryData {
            String Body;
            String Detail;
            String DeviceInfo;
            String FeeType;
            String OrderStatus;
            String StoreInfo;
            String StoreOrderNo;
            String SysOrderNo;

            SingleOrderQueryData() {
            }
        }

        class SingleOrderQueryResponse {
            SingleOrderQueryData Data;
            Scan2PayResponseHeader Header;

            SingleOrderQueryResponse() {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doPosPay(String totPrice) throws JSONException, NumberFormatException {
        LogToFile.d(LogToFile.LOG_COM, "发起doCashPay:", "uri");
        if (TextUtils.isEmpty(this.order_no)) {
            ToastUtil.showToast(this.context, "Failed to create order");
            return;
        }
        JSONObject boot = new JSONObject();
        try {
            boot.put("order_no", this.order_no);
            boot.put("pay_code", ConfigUtil.pay_code_scan2pay);
            boot.put("order_type", ConfigUtil.alipay_order_type);
            boot.put("card_no", "");
            double tot_Price = Double.parseDouble(totPrice);
            int cash = (int) (100.0d * tot_Price);
            boot.put("cash_amount", cash);
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoSettlement.payBean.setOrder_no(this.order_no);
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setPay_code(ConfigUtil.pay_code_scan2pay);
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setCard_no("");
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setOrder_type(ConfigUtil.alipay_order_type);
                ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.payBean.setCash_amount(cash);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        Log.e(this.TAG, body_msg);
        LogToFile.d(LogToFile.LOG_COM, "doCashPay数据:" + body_msg, "uri");
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.PAY_URL + "/payment/doPay", body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String str = jsonObject.toString();
                    Log.e(SmokeWaimaoSettlement.this.TAG, str);
                    LogToFile.d(LogToFile.LOG_SERVICE, "doCashPay:" + str, "uri");
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                if (SmokeWaimaoSettlement.this.context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) SmokeWaimaoSettlement.this.context).waimaoSettlement.isPayFiled = true;
                }
                LogToFile.d(LogToFile.LOG_COM, "doCashPay:network error", "uri");
                Log.e(SmokeWaimaoSettlement.this.TAG, "network_error_" + ConfigUtil.select_Language);
            }
        });
    }

    public void initData(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, String total_price) throws JSONException, UnsupportedEncodingException {
        showQrLoading();
        if (data.size() > 0) {
            this.body = data.get(0).getGoods_name();
        }
        Log.e(this.TAG, "getOrderModel.getOrder_id():" + getOrderModel.getOrder_id());
        if (getOrderModel.getOrder_id() > 0) {
            if (getOrderModel.getCreate_way().equals(ConfigUtil.PAY_INTELLA_OLPAY)) {
                if (TextUtils.isEmpty(getOrderModel.getOlay_url())) {
                    createOrderInterall(getOrderModel, total_price);
                    return;
                }
                ShowQRCode(getOrderModel, getOrderModel.getOlay_url());
                new Thread(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.3
                    @Override // java.lang.Runnable
                    public void run() throws InterruptedException {
                        try {
                            SmokeWaimaoSettlement.this.intella_select = false;
                            int timeoutCounter = 0;
                            int resultCode = -1;
                            while (!SmokeWaimaoSettlement.this.intella_select) {
                                int iGetOrderStatus = SmokeWaimaoSettlement.this.GetOrderStatus(getOrderModel.getOrder_no());
                                resultCode = iGetOrderStatus;
                                if (-1 != iGetOrderStatus) {
                                    break;
                                }
                                Thread.sleep(1000L);
                                timeoutCounter++;
                                if (timeoutCounter > 120) {
                                    break;
                                }
                                final String remindingSecs = String.format("Countdown: %d secs", Integer.valueOf(120 - timeoutCounter));
                                SmokeWaimaoSettlement.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.3.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        Log.e(SmokeWaimaoSettlement.this.TAG, remindingSecs);
                                    }
                                });
                            }
                            if (resultCode == 0) {
                                OrderNew.getInstance().stopOrderTimer();
                                CashCallBack.pay();
                                ConfigUtil.order_satus = ConfigUtil.PAY_INTELLA_OLPAY;
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }).start();
                Log.e(this.TAG, "PAY_INTELLA_OLPAY");
                return;
            }
            if (getOrderModel.getCreate_way().equals(ConfigUtil.pay_khqr)) {
                this.order_id = getOrderModel.getOrder_id();
                this.order_no = getOrderModel.getOrder_no();
                String uri = getOrderModel.getPay_host() + "?order_no=" + this.order_no + "&pay_code=" + ConfigUtil.pay_khqr + "&order_type=order";
                Bitmap bitmap = this.bitmap;
                if (bitmap != null && !bitmap.isRecycled()) {
                    this.bitmap.recycle();
                    this.bitmap = null;
                }
                Bitmap bitmapGenerateBitmap = BitUtil.generateBitmap(uri, 600, 600);
                this.bitmap = bitmapGenerateBitmap;
                setAlipayBitmap(bitmapGenerateBitmap);
                OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
                LogToFile.d(LogToFile.LOG_COM, "qr 已经创建过订单了:", "uri");
                Log.e(this.TAG, "ORDER_PAY_STATUS，uri:" + uri);
                return;
            }
            if (getOrderModel.getCreate_way().equals(ConfigUtil.pay_sypay)) {
                this.order_id = getOrderModel.getOrder_id();
                this.order_no = getOrderModel.getOrder_no();
                String uri2 = getOrderModel.getPay_host() + "?order_no=" + this.order_no + "&pay_code=" + ConfigUtil.pay_sypay + "&order_type=order";
                Bitmap bitmap2 = this.bitmap;
                if (bitmap2 != null && !bitmap2.isRecycled()) {
                    this.bitmap.recycle();
                    this.bitmap = null;
                }
                Bitmap bitmapGenerateBitmap2 = BitUtil.generateBitmap(uri2, 600, 600);
                this.bitmap = bitmapGenerateBitmap2;
                setAlipayBitmap(bitmapGenerateBitmap2);
                OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
                LogToFile.d(LogToFile.LOG_COM, "qr 已经创建过订单了:", "uri");
                Log.e(this.TAG, "ORDER_PAY_STATUS");
                return;
            }
            if (!getOrderModel.getCreate_way().equals(ConfigUtil.pay_aba)) {
                if (getOrderModel.getCreate_way().equals(ConfigUtil.pay_Fiserv)) {
                    this.order_id = getOrderModel.getOrder_id();
                    this.order_no = getOrderModel.getOrder_no();
                    return;
                }
                this.order_id = getOrderModel.getOrder_id();
                this.order_no = getOrderModel.getOrder_no();
                Bitmap bitmap3 = this.bitmap;
                if (bitmap3 != null && !bitmap3.isRecycled()) {
                    this.bitmap.recycle();
                    this.bitmap = null;
                }
                Bitmap bitmapGenerateBitmap3 = BitUtil.generateBitmap(getOrderModel.getPay_url(), 600, 600);
                this.bitmap = bitmapGenerateBitmap3;
                setAlipayBitmap(bitmapGenerateBitmap3);
                OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
                LogToFile.d(LogToFile.LOG_COM, "qr 已经创建过订单了:", "uri");
                Log.e(this.TAG, "ORDER_PAY_STATUS");
                return;
            }
            this.order_id = getOrderModel.getOrder_id();
            this.order_no = getOrderModel.getOrder_no();
            String uri3 = getOrderModel.getPay_host() + "?order_no=" + this.order_no + "&pay_code=" + ConfigUtil.pay_aba + "&order_type=order";
            Bitmap bitmap4 = this.bitmap;
            if (bitmap4 != null && !bitmap4.isRecycled()) {
                this.bitmap.recycle();
                this.bitmap = null;
            }
            Bitmap bitmapGenerateBitmap4 = BitUtil.generateBitmap(uri3, 600, 600);
            this.bitmap = bitmapGenerateBitmap4;
            setAlipayBitmap(bitmapGenerateBitmap4);
            OrderNew.getInstance().startOrderTimer(this.order_id, UrlConfig.ORDER_PAY_STATUS);
            LogToFile.d(LogToFile.LOG_COM, "qr 已经创建过订单了:", "uri");
            Log.e(this.TAG, "ORDER_PAY_STATUS，uri:" + uri3);
            return;
        }
        getOrderAlipay(getOrderModel, data, is_cart, total_price);
    }

    private void getOrderAlipay(final GetOrderModel getOrderModel, List<GoodsDataModel> data, int is_cart, final String total_price) throws JSONException {
        Log.d(this.TAG, "getOrderAlipay");
        if (data == null) {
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
        Log.d(this.TAG, jSONObject.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ORDER_CREATE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoSettlement.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    String rec_msg = jsonObject.toString();
                    Log.e(SmokeWaimaoSettlement.this.TAG, rec_msg);
                    LogToFile.d(LogToFile.LOG_COM, "qr 创建过订单:" + rec_msg, "uri");
                    if (code == 1) {
                        OrderNew.getInstance().qur_num = 0;
                        SmokeWaimaoSettlement.this.order_id = jsonObject.getJSONObject("data").getInt("order_id");
                        String pay_host = jsonObject.getJSONObject("data").getString("pay_host");
                        SmokeWaimaoSettlement.this.order_no = jsonObject.getJSONObject("data").getString("order_no");
                        String order_amount = jsonObject.getJSONObject("data").getString("order_amount");
                        String pay_url = jsonObject.getJSONObject("data").getString("pay_url");
                        getOrderModel.setPay_url(pay_url);
                        getOrderModel.setOrder_id(SmokeWaimaoSettlement.this.order_id);
                        getOrderModel.setOrder_no(SmokeWaimaoSettlement.this.order_no);
                        getOrderModel.setOrder_amount(order_amount);
                        getOrderModel.setPay_host(pay_host);
                        Log.e(SmokeWaimaoSettlement.this.TAG, pay_url);
                        if (getOrderModel.getCreate_way().equals(ConfigUtil.PAY_INTELLA_OLPAY)) {
                            SmokeWaimaoSettlement.this.createOrderInterall(getOrderModel, total_price);
                        } else if (getOrderModel.getCreate_way().equals(ConfigUtil.pay_sypay)) {
                            if (SmokeWaimaoSettlement.this.bitmap != null && !SmokeWaimaoSettlement.this.bitmap.isRecycled()) {
                                SmokeWaimaoSettlement.this.bitmap.recycle();
                                SmokeWaimaoSettlement.this.bitmap = null;
                            }
                            String uri = pay_host + "?order_no=" + SmokeWaimaoSettlement.this.order_no + "&pay_code=" + ConfigUtil.pay_sypay + "&order_type=order";
                            Log.e(SmokeWaimaoSettlement.this.TAG, uri);
                            SmokeWaimaoSettlement.this.bitmap = BitUtil.generateBitmap(uri, 600, 600);
                            SmokeWaimaoSettlement smokeWaimaoSettlement = SmokeWaimaoSettlement.this;
                            smokeWaimaoSettlement.setAlipayBitmap(smokeWaimaoSettlement.bitmap);
                            OrderNew.getInstance().startOrderTimer(SmokeWaimaoSettlement.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                        } else if (getOrderModel.getCreate_way().equals(ConfigUtil.pay_khqr)) {
                            if (SmokeWaimaoSettlement.this.bitmap != null && !SmokeWaimaoSettlement.this.bitmap.isRecycled()) {
                                SmokeWaimaoSettlement.this.bitmap.recycle();
                                SmokeWaimaoSettlement.this.bitmap = null;
                            }
                            String uri2 = pay_host + "?order_no=" + SmokeWaimaoSettlement.this.order_no + "&pay_code=" + ConfigUtil.pay_khqr + "&order_type=order";
                            Log.e(SmokeWaimaoSettlement.this.TAG, uri2);
                            SmokeWaimaoSettlement.this.bitmap = BitUtil.generateBitmap(uri2, 600, 600);
                            SmokeWaimaoSettlement smokeWaimaoSettlement2 = SmokeWaimaoSettlement.this;
                            smokeWaimaoSettlement2.setAlipayBitmap(smokeWaimaoSettlement2.bitmap);
                            OrderNew.getInstance().startOrderTimer(SmokeWaimaoSettlement.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                        } else if (getOrderModel.getCreate_way().equals(ConfigUtil.pay_aba)) {
                            if (SmokeWaimaoSettlement.this.bitmap != null && !SmokeWaimaoSettlement.this.bitmap.isRecycled()) {
                                SmokeWaimaoSettlement.this.bitmap.recycle();
                                SmokeWaimaoSettlement.this.bitmap = null;
                            }
                            String uri3 = pay_host + "?order_no=" + SmokeWaimaoSettlement.this.order_no + "&pay_code=" + ConfigUtil.pay_aba + "&order_type=order";
                            Log.e(SmokeWaimaoSettlement.this.TAG, uri3);
                            SmokeWaimaoSettlement.this.bitmap = BitUtil.generateBitmap(uri3, 600, 600);
                            SmokeWaimaoSettlement smokeWaimaoSettlement3 = SmokeWaimaoSettlement.this;
                            smokeWaimaoSettlement3.setAlipayBitmap(smokeWaimaoSettlement3.bitmap);
                            OrderNew.getInstance().startOrderTimer(SmokeWaimaoSettlement.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                        } else if (!getOrderModel.getCreate_way().equals(ConfigUtil.pay_Fiserv)) {
                            if (SmokeWaimaoSettlement.this.bitmap != null && !SmokeWaimaoSettlement.this.bitmap.isRecycled()) {
                                SmokeWaimaoSettlement.this.bitmap.recycle();
                                SmokeWaimaoSettlement.this.bitmap = null;
                            }
                            SmokeWaimaoSettlement.this.bitmap = BitUtil.generateBitmap(pay_url, 600, 600);
                            SmokeWaimaoSettlement smokeWaimaoSettlement4 = SmokeWaimaoSettlement.this;
                            smokeWaimaoSettlement4.setAlipayBitmap(smokeWaimaoSettlement4.bitmap);
                            OrderNew.getInstance().startOrderTimer(SmokeWaimaoSettlement.this.order_id, UrlConfig.ORDER_PAY_STATUS);
                        }
                        return;
                    }
                    SmokeWaimaoSettlement.this.setAlipayError(msg);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                LogToFile.d(LogToFile.LOG_COM, "qr 创建过订单:network error", "uri");
                SmokeWaimaoSettlement.this.setAlipayError(Language.getProperties_new("network_error_" + ConfigUtil.select_Language));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createOrderInterall(final GetOrderModel getOrderModel, String total_price) {
        TestOLPay myTask = new TestOLPay(getOrderModel, total_price);
        myTask.start();
    }

    private void showError(String error) {
        this.waimao_settlement_image.setVisibility(4);
        this.waimao_settlement_error.setText(error);
        this.waimao_settlement_error.setVisibility(0);
        this.waimao_settlement_loading.setVisibility(8);
        this.include_waimao_settlement_cash.setVisibility(8);
    }

    private void showQrLoading() {
        this.waimao_settlement_image.setVisibility(4);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(0);
        this.include_waimao_settlement_cash.setVisibility(8);
    }

    private void showQr(Bitmap b) {
        this.waimao_settlement_image.setVisibility(0);
        this.waimao_settlement_image.setImageBitmap(b);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(8);
        this.include_waimao_settlement_cash.setVisibility(8);
    }

    private void showCash(String type, boolean isClick) throws IOException {
        showCashDialog(type, isClick);
        this.waimao_settlement_image.setVisibility(4);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(8);
        this.include_waimao_settlement_cash.setVisibility(0);
    }

    private void showPos(boolean isClick) {
        showPosDialog(isClick);
        this.waimao_settlement_image.setVisibility(4);
        this.waimao_settlement_error.setVisibility(8);
        this.waimao_settlement_loading.setVisibility(8);
        this.include_waimao_settlement_cash.setVisibility(0);
    }

    private void onPayScanClick() {
        if (this.curr_pos == 3) {
            return;
        }
        showQrDialog(true);
        this.smallAccountPresentCmpl.showWxPayScanDialog("alipay_wechat");
        onPayClick(3);
        this.curr_pos = 3;
    }

    private void onPayKhqrClick() {
        if (this.curr_pos == 9) {
            return;
        }
        showKhqrDialog(ConfigUtil.pay_khqr);
        onPayClick(9);
        this.curr_pos = 9;
    }

    private void onPayFiservClick() {
        if (this.curr_pos == 12) {
            return;
        }
        showFiservDialog(ConfigUtil.pay_Fiserv);
        onPayClick(12);
        this.curr_pos = 12;
    }

    private void onPayAbaClick() {
        if (this.curr_pos == 13) {
            return;
        }
        showAbaDialog(ConfigUtil.pay_aba);
        onPayClick(13);
        this.curr_pos = 13;
    }

    private void onPaySYpayClick() {
        if (this.curr_pos == 14) {
            return;
        }
        showSYpayDialog(ConfigUtil.pay_sypay);
        onPayClick(14);
        this.curr_pos = 14;
    }

    private void onPayCashClick(boolean isClick) throws IOException {
        if (this.curr_pos == 0) {
            return;
        }
        this.smallAccountPresentCmpl.createOfflineOrder("Cash", isClick);
        if (isClick) {
            onPayClick(0);
            this.curr_pos = 0;
        }
        showCash("Cash", isClick);
    }

    private void onPayVipClick(boolean isClick) throws IOException {
        if (this.curr_pos == 7) {
            return;
        }
        this.smallAccountPresentCmpl.createOfflineOrder("vip", isClick);
        if (isClick) {
            onPayClick(7);
            this.curr_pos = 7;
        }
        showCash("vip", isClick);
    }

    private void onPayPosClick(boolean isClick) {
        if (this.curr_pos == 6) {
            return;
        }
        if (isClick) {
            onPayClick(6);
            this.curr_pos = 6;
        }
        showPos(isClick);
        this.smallAccountPresentCmpl.createSmokePos("Valarpick Pos", isClick);
    }

    private void onPayCreditCardClick() throws IOException {
        if (this.curr_pos == 1) {
            return;
        }
        this.smallAccountPresentCmpl.createOfflineOrder("Credit Card", true);
        onPayClick(1);
        showCash("CreditCard", true);
        this.curr_pos = 1;
    }

    private void onPayMentClick() {
        this.smallAccountPresentCmpl.showPayMentDialog();
        onPayClick(4);
        this.curr_pos = 4;
    }

    private void onPayOLPAYClick() {
        if (this.curr_pos == 2) {
            return;
        }
        showQrDialog(true);
        this.smallAccountPresentCmpl.showWxPayScanDialog(ConfigUtil.PAY_INTELLA_OLPAY);
        onPayClick(2);
        this.curr_pos = 2;
    }

    private void onPayYedPay() {
        try {
            this.smallAccountPresentCmpl.createYedPayOrder("YedPay");
            onPayClick(5);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.curr_pos = 5;
    }

    private void onPayFlbClick() {
        try {
            this.smallAccountPresentCmpl.createYedPayOrder("Flb");
            onPayClick(8);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.curr_pos = 8;
    }

    private void onPayPickupCodeClick() {
        showWaimaoPickupCodeInputDialog();
        if (this.curr_pos == 10) {
            return;
        }
        onPayClick(10);
        this.curr_pos = 10;
    }

    private void onPayFreeReceiveClick() {
        if (this.curr_pos == 11) {
            return;
        }
        SmallAccountPresentCmpl smallAccountPresentCmpl = this.smallAccountPresentCmpl;
        smallAccountPresentCmpl.useFreeReceive(smallAccountPresentCmpl.getGetOrderModel());
        onPayClick(11);
        this.curr_pos = 11;
    }

    public void updateLanguageView() throws IOException {
        String back_one_ = Language.getProperties_new("back_one_" + ConfigUtil.select_Language);
        this.waimao_settlement_back_text.setText(back_one_);
        String shopping_list_ = Language.getProperties_new("shopping_list_" + ConfigUtil.select_Language);
        this.waimao_settlement_shopping_list.setText(shopping_list_);
        String reppel_product_ = Language.getProperties_new("reppel_product_" + ConfigUtil.select_Language);
        this.reppel_total_product.setText(reppel_product_);
        String reppel_pay_ = Language.getProperties_new("reppel_pay_" + ConfigUtil.select_Language);
        this.reppel_total_pay.setText(reppel_pay_);
        this.reppel_total_pay_he.setText(reppel_pay_);
        if (!TextUtils.isEmpty(ConfigUtil.select_Language) && ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_HE)) {
            this.reppel_total_pay.setVisibility(4);
            this.reppel_total_pay_amount.setVisibility(4);
            this.reppel_total_pay_he.setVisibility(0);
        } else {
            if (this.reppel_total_pay.getVisibility() != 0) {
                this.reppel_total_pay.setVisibility(0);
            }
            this.reppel_total_pay_he.setText("");
        }
        String reppel_discount_ = Language.getProperties_new("reppel_discount_" + ConfigUtil.select_Language);
        this.reppel_discount_amount.setText(reppel_discount_);
        String reppel_enter_discount_ = Language.getProperties_new("reppel_enter_discount_" + ConfigUtil.select_Language);
        this.reppel_enter_discount_amount.setText(reppel_enter_discount_);
        String cart_notice_ = Language.getProperties_new("cart_notice_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_method.setText(cart_notice_);
        String cash_ = Language.getProperties_new("cash_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment[0].setText(cash_);
        String credit_card_ = Language.getProperties_new("credit_card_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment[1].setText(credit_card_);
        String olpay_ = Language.getProperties_new("olpay_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment[2].setText(olpay_);
        String qr_code_ = Language.getProperties_new("qr_code_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment[3].setText(qr_code_);
        String easy_card_ = Language.getProperties_new("easy_card_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment[4].setText(easy_card_);
        String qrcode_pay_ = Language.getProperties_new("qrcode_pay_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment[8].setText(qrcode_pay_);
        String cash_h_ = Language.getProperties_new("cash_h_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_cash_.setText(cash_h_);
        this.waimao_settlement_payment_cash_he.setText(cash_h_);
        String price_h_ = Language.getProperties_new("price_h_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment_price_.setText(price_h_);
        this.waimao_settlement_payment_price_he.setText(price_h_);
        this.waimao_settlement_payment[14].setText(qr_code_);
        String PickupCode_pay_ = Language.getProperties_new("PickupCode_pay_" + ConfigUtil.select_Language);
        this.waimao_settlement_payment[10].setText(PickupCode_pay_);
        String FreeReceive_pay_ = Language.getProperties_new("FreeReceive_pay_" + ConfigUtil.select_Language);
        if (FreeReceive_pay_ == null) {
            FreeReceive_pay_ = Language.getProperties_new("FreeReceive_pay_en");
        }
        this.waimao_settlement_payment[11].setText(FreeReceive_pay_);
        SmokeYedPayDialog smokeYedPayDialog = this.yedPayDialog;
        if (smokeYedPayDialog != null) {
            smokeYedPayDialog.initLanguageView();
        }
    }

    public void showCashDialog(String type, boolean isShow) throws IOException {
        if (this.cashDialog == null) {
            SmokeCashDialog smokeCashDialog = new SmokeCashDialog(this.context);
            this.cashDialog = smokeCashDialog;
            this.waimao_settlement_payment_price_total_he = smokeCashDialog.waimao_settlement_payment_price_total_he;
            this.waimao_settlement_payment_price_total = this.cashDialog.waimao_settlement_payment_price_total;
            this.waimao_cash_icon_cash = this.cashDialog.waimao_cash_icon_cash;
            this.waimao_cash_error = this.cashDialog.waimao_cash_error;
            this.waimao_settlement_payment_price_ = this.cashDialog.waimao_settlement_payment_price_;
            this.waimao_settlement_payment_cash_ = this.cashDialog.waimao_settlement_payment_cash_;
            this.waimao_settlement_payment_cash_total = this.cashDialog.waimao_settlement_payment_cash_total;
            this.waimao_settlement_payment_cash_he = this.cashDialog.waimao_settlement_payment_cash_s_he;
            this.waimao_settlement_payment_cash_total_he = this.cashDialog.waimao_settlement_payment_cash_total_he;
            this.waimao_settlement_payment_price_he = this.cashDialog.waimao_settlement_payment_price_he;
        }
        this.cashDialog.setCancelable(false);
        if (isShow) {
            if (!this.cashDialog.isShowing()) {
                this.cashDialog.show();
                this.cashDialog.updateLanguage();
            }
            this.cashDialog.setType(type);
        }
    }

    private void dismissCashDialog() {
        SmokeCashDialog smokeCashDialog = this.cashDialog;
        if (smokeCashDialog != null) {
            smokeCashDialog.dismiss();
        }
    }

    public void showPosDialog(boolean isShow) {
        SmokePosDialog smokePosDialog = this.smokePosDialog;
        if (smokePosDialog != null) {
            smokePosDialog.dismiss();
            this.smokePosDialog = null;
        }
        SmokePosDialog smokePosDialog2 = new SmokePosDialog(this.context);
        this.smokePosDialog = smokePosDialog2;
        smokePosDialog2.setCancelable(false);
        if (isShow && !this.smokePosDialog.isShowing()) {
            this.smokePosDialog.show();
            this.smokePosDialog.updateLanguage();
            this.smokePosDialog.setTotalPrice(this.totalPrice);
        }
    }

    private void dismissSmokePosDialog() {
        SmokePosDialog smokePosDialog = this.smokePosDialog;
        if (smokePosDialog != null) {
            smokePosDialog.dismiss();
        }
    }

    public void showQrDialog(boolean isShow) {
        if (this.qrDialog == null) {
            SmokeQrDialog smokeQrDialog = new SmokeQrDialog(this.context);
            this.qrDialog = smokeQrDialog;
            this.waimao_settlement_error = smokeQrDialog.waimao_settlement_error;
            this.waimao_settlement_image = this.qrDialog.waimao_settlement_image;
            this.waimao_settlement_loading = this.qrDialog.waimao_settlement_loading;
        }
        this.qrDialog.setCancelable(false);
        if (isShow && !this.qrDialog.isShowing()) {
            this.qrDialog.show();
            this.qrDialog.updateLanguage();
        }
    }

    private void dismissQrDialog() {
        SmokeQrDialog smokeQrDialog = this.qrDialog;
        if (smokeQrDialog != null) {
            smokeQrDialog.dismiss();
        }
    }

    public void showPaySuccessDialog() throws IOException {
        SmokePaySuccessDialog smokePaySuccessDialog = this.paySuccessDialog;
        if (smokePaySuccessDialog != null) {
            smokePaySuccessDialog.dismiss();
            this.paySuccessDialog = null;
        }
        SmokePaySuccessDialog smokePaySuccessDialog2 = new SmokePaySuccessDialog(this.context);
        this.paySuccessDialog = smokePaySuccessDialog2;
        smokePaySuccessDialog2.setCancelable(false);
        if (!this.paySuccessDialog.isShowing()) {
            this.paySuccessDialog.show();
        }
        this.paySuccessDialog.updateLanguage();
        this.paySuccessDialog.setTotalMsg(ConfigUtil.currency + this.totalPrice);
    }

    public void dissmissPaySuccessDialog() {
        SmokePaySuccessDialog smokePaySuccessDialog = this.paySuccessDialog;
        if (smokePaySuccessDialog != null) {
            smokePaySuccessDialog.dismiss();
            this.paySuccessDialog = null;
        }
    }

    @Override // en.openvem.standardv2.ui.SmallAccountView
    public void showPayMentDialog(GetOrderModel getOrderModel) {
        SmokePayMentDialog smokePayMentDialog = this.payMentDialog;
        if (smokePayMentDialog != null) {
            smokePayMentDialog.dismiss();
            this.payMentDialog = null;
        }
        SmokePayMentDialog smokePayMentDialog2 = new SmokePayMentDialog(this.context);
        this.payMentDialog = smokePayMentDialog2;
        smokePayMentDialog2.setCancelable(false);
        this.payMentDialog.initData(this.totalPrice);
        if (!this.payMentDialog.isShowing()) {
            this.payMentDialog.show();
        }
        this.payMentDialog.getOrderAlipay(getOrderModel, this.account_data, this.is_cart);
    }

    private void dismissPosDialog() {
        SmokePayMentDialog smokePayMentDialog = this.payMentDialog;
        if (smokePayMentDialog != null) {
            smokePayMentDialog.dismiss();
            this.payMentDialog = null;
        }
    }

    public void showYedPayDialog() {
        if (this.yedPayDialog == null) {
            SmokeYedPayDialog smokeYedPayDialog = new SmokeYedPayDialog(this.context);
            this.yedPayDialog = smokeYedPayDialog;
            smokeYedPayDialog.setCancelable(false);
        }
        this.yedPayDialog.setPay_pos(0);
        this.yedPayDialog.setAmount(Double.parseDouble(this.totalPrice));
        this.yedPayDialog.showSelectPay();
        if (!this.yedPayDialog.isShowing()) {
            this.yedPayDialog.show();
        }
    }

    public void showFlbPayDialog() {
        if (this.flbSelectDialog == null) {
            QrFlbSelectDialog qrFlbSelectDialog = new QrFlbSelectDialog(this.context);
            this.flbSelectDialog = qrFlbSelectDialog;
            qrFlbSelectDialog.setCancelable(false);
        }
        this.flbSelectDialog.setPay_pos(0);
        this.flbSelectDialog.setAmount(Double.parseDouble(this.totalPrice));
        this.flbSelectDialog.showSelectPay();
        this.flbSelectDialog.initLanguageView();
        if (!this.flbSelectDialog.isShowing()) {
            this.flbSelectDialog.show();
        }
    }

    public void showFlbQrDialog(String pay_way) {
        if (this.qrFlbDialog == null) {
            QrFlbDialog qrFlbDialog = new QrFlbDialog(this.context);
            this.qrFlbDialog = qrFlbDialog;
            qrFlbDialog.setCancelable(false);
        }
        this.order_no = this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no();
        if (pay_way.equals(ConfigUtil.pay_khqr) || pay_way.equals(ConfigUtil.pay_aba)) {
            this.qrFlbDialog.doKhqrPay(this.order_no, pay_way);
        } else {
            this.qrFlbDialog.doFlbPay(this.order_no, pay_way);
        }
        if (!this.qrFlbDialog.isShowing()) {
            this.qrFlbDialog.show();
        }
    }

    public void showFiservDialog(String pay_way) {
        if (this.fiservDilaog == null) {
            FiservDilaog fiservDilaog = new FiservDilaog(this.context);
            this.fiservDilaog = fiservDilaog;
            fiservDilaog.setCancelable(false);
        }
        String order_no = this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no();
        this.order_no = order_no;
        this.fiservDilaog.doFiservPay(order_no, pay_way);
        this.fiservDilaog.setPrice(this.totalPrice);
        if (!this.fiservDilaog.isShowing()) {
            this.fiservDilaog.show();
            this.fiservDilaog.updateLanguage();
        }
    }

    public void showKhqrDialog(String pay_way) {
        if (this.khqrDilaog == null) {
            KhqrDilaog khqrDilaog = new KhqrDilaog(this.context);
            this.khqrDilaog = khqrDilaog;
            khqrDilaog.setCancelable(false);
        }
        String order_no = this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no();
        this.order_no = order_no;
        this.khqrDilaog.doKhqrPay(order_no, pay_way);
        this.khqrDilaog.setPrice(this.totalPrice);
        if (!this.khqrDilaog.isShowing()) {
            this.khqrDilaog.show();
        }
    }

    public void showSYpayDialog(String pay_way) {
        if (this.sypayDilaog == null) {
            SYpayDilaog sYpayDilaog = new SYpayDilaog(this.context);
            this.sypayDilaog = sYpayDilaog;
            sYpayDilaog.setCancelable(false);
        }
        String order_no = this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no();
        this.order_no = order_no;
        this.sypayDilaog.doSYpay(order_no, pay_way);
        this.sypayDilaog.setPrice(this.totalPrice);
        if (!this.sypayDilaog.isShowing()) {
            this.sypayDilaog.show();
        }
    }

    public void showAbaDialog(String pay_way) {
        if (this.abaDilaog == null) {
            AbaDilaog abaDilaog = new AbaDilaog(this.context);
            this.abaDilaog = abaDilaog;
            abaDilaog.setCancelable(false);
        }
        String order_no = this.smallAccountPresentCmpl.getGetOrderModel().getOrder_no();
        this.order_no = order_no;
        this.abaDilaog.doAbaPay(order_no, pay_way);
        this.abaDilaog.setPrice(this.totalPrice);
        if (!this.abaDilaog.isShowing()) {
            this.abaDilaog.show();
        }
    }

    private void dismissYedPayDialogDialog() {
        SmokeYedPayDialog smokeYedPayDialog = this.yedPayDialog;
        if (smokeYedPayDialog != null) {
            smokeYedPayDialog.dismiss();
            this.yedPayDialog = null;
        }
        QrFlbSelectDialog qrFlbSelectDialog = this.flbSelectDialog;
        if (qrFlbSelectDialog != null) {
            qrFlbSelectDialog.dismiss();
            this.flbSelectDialog = null;
        }
        QrFlbDialog qrFlbDialog = this.qrFlbDialog;
        if (qrFlbDialog != null) {
            qrFlbDialog.dismiss();
            this.qrFlbDialog = null;
        }
        KhqrDilaog khqrDilaog = this.khqrDilaog;
        if (khqrDilaog != null) {
            khqrDilaog.dismiss();
            this.khqrDilaog = null;
        }
        AbaDilaog abaDilaog = this.abaDilaog;
        if (abaDilaog != null) {
            abaDilaog.dismiss();
            this.abaDilaog = null;
        }
        FiservDilaog fiservDilaog = this.fiservDilaog;
        if (fiservDilaog != null) {
            fiservDilaog.dismiss();
            this.fiservDilaog = null;
        }
    }

    public void showWaimaoRappelInputDialog() {
        if (this.waimaoRappelInputDialog == null) {
            SmokeWaimaoRappelInputDialog smokeWaimaoRappelInputDialog = new SmokeWaimaoRappelInputDialog(this.context);
            this.waimaoRappelInputDialog = smokeWaimaoRappelInputDialog;
            smokeWaimaoRappelInputDialog.setCancelable(false);
        }
        this.waimaoRappelInputDialog.setOrder_no(this.order_no);
        this.waimaoRappelInputDialog.initLanguageView();
        if (!this.waimaoRappelInputDialog.isShowing()) {
            this.waimaoRappelInputDialog.show();
        }
    }

    public void dismissWaimaoRappelInputDialog() {
        SmokeWaimaoRappelInputDialog smokeWaimaoRappelInputDialog = this.waimaoRappelInputDialog;
        if (smokeWaimaoRappelInputDialog != null) {
            smokeWaimaoRappelInputDialog.dismiss();
            this.waimaoRappelInputDialog = null;
        }
    }

    public void showWaimaoPickupCodeInputDialog() {
        if (this.waimaoPickupCodeInputDialog == null) {
            SmokeWaimaoPickupCodeInputDialog smokeWaimaoPickupCodeInputDialog = new SmokeWaimaoPickupCodeInputDialog(this.context);
            this.waimaoPickupCodeInputDialog = smokeWaimaoPickupCodeInputDialog;
            smokeWaimaoPickupCodeInputDialog.setCancelable(false);
        }
        this.waimaoPickupCodeInputDialog.setOrder_no(this.order_no);
        this.waimaoPickupCodeInputDialog.initLanguageView();
        if (!this.waimaoPickupCodeInputDialog.isShowing()) {
            this.waimaoPickupCodeInputDialog.show();
        }
    }

    public void dismissWaimaoPickupCodeInputDialog() {
        SmokeWaimaoPickupCodeInputDialog smokeWaimaoPickupCodeInputDialog = this.waimaoPickupCodeInputDialog;
        if (smokeWaimaoPickupCodeInputDialog != null) {
            smokeWaimaoPickupCodeInputDialog.dismiss();
            this.waimaoPickupCodeInputDialog = null;
        }
    }
}
