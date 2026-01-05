package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import com.facebook.drawee.view.SimpleDraweeView;
import com.wang.avi.AVLoadingIndicatorView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity;
import en.openvem.standardv2.module.main.activity_home_gift.GiftActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.presenter.GiftPayPresentCmpl;
import en.openvem.standardv2.ui.GiftPayView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv3.R;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class GiftWxPayDialog extends Dialog implements GiftPayView, View.OnClickListener {
    private String TAG;
    private Bitmap bitmap;
    private Context context;
    private List<GoodsDataModel> data;
    private GiftPayPresentCmpl giftPayPresentCmpl;
    private ImageView gift_deliver_imageView;
    private ConstraintLayout gift_deliver_status_dialog;
    private TextView gift_deliver_text;
    private TextView gift_pay_error;
    private SimpleDraweeView gift_pay_image;
    private AVLoadingIndicatorView gift_pay_loading;
    private TextView gift_pay_name;
    private TextView gift_pay_price;
    private ImageView gift_pay_qrCode;
    private LinearLayout gift_pay_qrCode_top;
    private ConstraintLayout gift_pay_status_dialog;
    private TextView gift_time;
    private SimpleDraweeView gift_wxpay_face;
    private TextView gift_wxpay_face_bg;
    private int pos;
    private boolean scan;
    private ImageView wxface_big_face_image;
    private TextView wxface_big_face_tv;
    private ImageView wxface_big_scan_image;
    private TextView wxface_big_scan_tv;

    public GiftWxPayDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.bitmap = null;
        this.TAG = getClass().getSimpleName();
        this.scan = false;
        this.context = context;
        setContentView(R.layout.gift_pay_dialog);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        initId();
    }

    public GiftWxPayDialog(Context context, List<GoodsDataModel> data, int pos) {
        super(context, R.style.loadingDialogStyle);
        this.bitmap = null;
        this.TAG = getClass().getSimpleName();
        this.scan = false;
        this.context = context;
        this.data = data;
        this.pos = pos;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e("GiftPayDialog", "onCreate");
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.gift_wxpay_face /* 2131296684 */:
                this.giftPayPresentCmpl.wxpayfaceClick();
                break;
            case R.id.wxface_big_face_click /* 2131297823 */:
                face_Click();
                break;
            case R.id.wxface_big_scan_click /* 2131297826 */:
                scan_Click();
                break;
        }
    }

    private void initId() {
        this.giftPayPresentCmpl = new GiftPayPresentCmpl(this, this.context);
        this.gift_pay_image = (SimpleDraweeView) findViewById(R.id.gift_pay_image);
        this.gift_pay_name = (TextView) findViewById(R.id.gift_pay_name);
        this.gift_pay_price = (TextView) findViewById(R.id.gift_pay_price);
        ImageView gift_pay_cancel = (ImageView) findViewById(R.id.gift_pay_cancel);
        this.gift_time = (TextView) findViewById(R.id.gift_pay_time);
        this.gift_deliver_status_dialog = (ConstraintLayout) findViewById(R.id.gift_deliver_status_dialog);
        this.gift_pay_status_dialog = (ConstraintLayout) findViewById(R.id.gift_pay_status_dialog);
        this.gift_deliver_imageView = (ImageView) findViewById(R.id.gift_deliver_imageView);
        this.gift_deliver_text = (TextView) findViewById(R.id.gift_deliver_text);
        gift_pay_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.GiftWxPayDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GiftWxPayDialog.this.dismiss();
            }
        });
        this.gift_pay_qrCode_top = (LinearLayout) findViewById(R.id.gift_pay_qrCode_top);
        this.gift_pay_qrCode = (ImageView) findViewById(R.id.gift_pay_qrCode);
        this.gift_pay_error = (TextView) findViewById(R.id.gift_pay_error);
        this.gift_pay_loading = (AVLoadingIndicatorView) findViewById(R.id.gift_pay_loading);
        this.wxface_big_face_tv = (TextView) findViewById(R.id.wxface_big_face_tv);
        this.wxface_big_scan_tv = (TextView) findViewById(R.id.wxface_big_scan_tv);
        this.wxface_big_face_image = (ImageView) findViewById(R.id.wxface_big_face_image);
        this.wxface_big_scan_image = (ImageView) findViewById(R.id.wxface_big_scan_image);
        this.gift_wxpay_face = (SimpleDraweeView) findViewById(R.id.gift_wxpay_face);
        this.gift_wxpay_face_bg = (TextView) findViewById(R.id.gift_wxpay_face_bg);
        LinearLayout wxface_big_face_click = (LinearLayout) findViewById(R.id.wxface_big_face_click);
        LinearLayout wxface_big_scan_click = (LinearLayout) findViewById(R.id.wxface_big_scan_click);
        wxface_big_scan_click.setOnClickListener(this);
        wxface_big_face_click.setOnClickListener(this);
        this.gift_wxpay_face.setOnClickListener(this);
    }

    private void face_Click() {
        this.wxface_big_face_tv.setTextColor(Color.parseColor("#FF7B08"));
        this.wxface_big_face_image.setImageResource(R.mipmap.wxface_big_face_select);
        this.wxface_big_scan_tv.setTextColor(Color.parseColor("#333333"));
        this.wxface_big_scan_image.setImageResource(R.mipmap.wxface_big_scan);
        this.scan = false;
        showWxPayFace(true);
    }

    private void scan_Click() {
        this.wxface_big_scan_tv.setTextColor(Color.parseColor("#FF7B08"));
        this.wxface_big_scan_image.setImageResource(R.mipmap.wxface_big_scan_select);
        this.wxface_big_face_tv.setTextColor(Color.parseColor("#333333"));
        this.wxface_big_face_image.setImageResource(R.mipmap.wxface_big_face);
        this.scan = true;
        showWxPayFace(false);
    }

    public void initData(List<GoodsDataModel> data, int pos) {
        this.data = data;
        this.pos = pos;
        Context context = this.context;
        if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).stop_standby();
        } else {
            boolean z = context instanceof GiftActivity;
        }
        initData();
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
    }

    public void initData() {
        SharedPreferences userSettings = this.context.getSharedPreferences("setting", 0);
        boolean wxpay_status = userSettings.getBoolean("wxpay_status", true);
        int v = wxpay_status ? 0 : 8;
        this.gift_pay_qrCode.setVisibility(v);
        this.gift_pay_qrCode_top.setVisibility(v);
        if (wxpay_status) {
            face_Click();
        } else {
            scan_Click();
        }
        String code = this.data.get(this.pos).getCode();
        String display_code = this.data.get(this.pos).getDisplay_code();
        Uri uri = Uri.parse(this.data.get(this.pos).getImage_url());
        this.gift_pay_image.setImageURI(uri);
        showPayView();
        String goods_name = this.data.get(this.pos).getGoods_name() + "(code:" + display_code + ")";
        this.gift_pay_name.setText(goods_name);
        String sell_price = "$" + this.data.get(this.pos).getSell_price();
        this.gift_pay_price.setText(sell_price);
        showLoading();
        this.giftPayPresentCmpl.setCommandCallBack();
        if (SystemData.delivery_way == 1) {
            CommandSendUtil.selectDeliver(code);
        } else {
            getOrderAlipay();
        }
        this.giftPayPresentCmpl.startBackTimer();
        getWxFaceIcon();
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void getOrderAlipay() {
        this.giftPayPresentCmpl.getOrderAlipay(this.pos, this.data);
    }

    private void showWxPayFace(boolean status) {
        this.gift_wxpay_face.setVisibility(status ? 0 : 8);
        this.gift_wxpay_face_bg.setVisibility(status ? 0 : 8);
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void showError(String msg) {
        this.gift_pay_qrCode.setVisibility(8);
        this.gift_pay_loading.setVisibility(8);
        this.gift_pay_error.setVisibility(0);
        this.gift_pay_error.setText(msg);
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void showLoading() {
        this.gift_pay_error.setVisibility(8);
        this.gift_pay_qrCode.setVisibility(8);
        this.gift_pay_loading.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void showQrCode(Bitmap bitmap) {
        this.gift_pay_error.setVisibility(8);
        this.gift_pay_loading.setVisibility(8);
        this.gift_pay_qrCode.setVisibility(0);
        this.gift_pay_qrCode.setImageBitmap(bitmap);
    }

    private void showPayView() {
        this.gift_pay_status_dialog.setVisibility(0);
        this.gift_deliver_status_dialog.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void showDeliverMsg(int id, String msg) {
        this.gift_pay_status_dialog.setVisibility(8);
        this.gift_deliver_status_dialog.setVisibility(0);
        this.gift_deliver_imageView.setImageResource(id);
        this.gift_deliver_text.setText(msg);
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void showMsg(String msg) {
        this.gift_deliver_imageView.setImageResource(R.mipmap.deliver_doing);
        this.gift_deliver_text.setText(msg);
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void dissmissDialog() {
        dismiss();
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void paySuccess(String order_no) {
        this.giftPayPresentCmpl.setPayCallBack(false);
        String sell_price = this.data.get(this.pos).getSell_price();
        OrderMainEnBean orderMainEnBean = new OrderMainEnBean();
        orderMainEnBean.setGoods_price(sell_price);
        orderMainEnBean.setGoods_pay_price(sell_price);
        orderMainEnBean.setIs_cart(0);
        orderMainEnBean.setOrder_no(order_no);
        orderMainEnBean.setOrder_number(1);
        orderMainEnBean.setOrder_time(TimeUtil.getDateString());
        orderMainEnBean.setOrder_detailed_time(TimeUtil.getTimeString());
        orderMainEnBean.setPay_status(ConfigUtil.order_satus);
        orderMainEnBean.setUpdate_status(1);
        OrderSqlEnUtil.getInstance().insertSql(this.context, this.data, orderMainEnBean);
        this.giftPayPresentCmpl.deliverStatusShipment(this.pos, this.data);
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void setGiftTimeText(int time) {
        String time_str = time + "";
        String code = this.context.getString(R.string.gift_pay_time, time_str);
        SpannableStringBuilder style = new SpannableStringBuilder(code);
        style.setSpan(new ForegroundColorSpan(Color.parseColor("#D92B2C")), 2, time_str.length() + 2, 34);
        if (this.scan) {
            this.gift_time.setText(style);
        } else {
            this.gift_time.setText("Click on WeChat to swipe my face to pay");
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        this.giftPayPresentCmpl.cancelOrder();
        this.giftPayPresentCmpl.recycle();
        Bitmap bitmap = this.bitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.bitmap.isRecycled();
            this.bitmap = null;
            Log.i("GiftPayDialog", "isRecycled");
        }
        this.giftPayPresentCmpl.setCommandCallBackNull();
        Context context = this.context;
        if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).restart_standby();
        }
        super.dismiss();
        Log.e("GiftPayDialog", "dismiss");
    }

    private void getWxFaceIcon() {
        Log.e(this.TAG, "getWxFaceIcon");
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_WX_PAY_FACE_ICON, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.GiftWxPayDialog.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(GiftWxPayDialog.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        String icon = jsonObject.getJSONObject("data").getString("icon");
                        Uri uri = Uri.parse(icon);
                        GiftWxPayDialog.this.gift_wxpay_face.setImageURI(uri);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }
}
