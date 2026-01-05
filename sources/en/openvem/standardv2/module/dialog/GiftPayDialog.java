package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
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
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.facebook.drawee.view.SimpleDraweeView;
import com.wang.avi.AVLoadingIndicatorView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.presenter.GiftPayPresentCmpl;
import en.openvem.standardv2.ui.GiftPayView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv3.R;
import java.util.List;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class GiftPayDialog extends Dialog implements GiftPayView {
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
    private ConstraintLayout gift_pay_status_dialog;
    private TextView gift_time;
    private int pos;

    public GiftPayDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.bitmap = null;
        this.context = context;
        setContentView(R.layout.gift_pay_dialog);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        initId();
    }

    public GiftPayDialog(Context context, List<GoodsDataModel> data, int pos) {
        super(context, R.style.loadingDialogStyle);
        this.bitmap = null;
        this.context = context;
        this.data = data;
        this.pos = pos;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e("GiftPayDialog", "onCreate");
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
        gift_pay_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.GiftPayDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws JSONException {
                GiftPayDialog.this.dismiss();
            }
        });
        this.gift_pay_qrCode = (ImageView) findViewById(R.id.gift_pay_qrCode);
        this.gift_pay_error = (TextView) findViewById(R.id.gift_pay_error);
        this.gift_pay_loading = (AVLoadingIndicatorView) findViewById(R.id.gift_pay_loading);
    }

    public void initData(List<GoodsDataModel> data, int pos) {
        this.data = data;
        this.pos = pos;
        Context context = this.context;
        if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).stop_standby();
        }
    }

    @Override // android.app.Dialog
    public void show() {
        initData();
        super.show();
    }

    public void initData() {
        String code = this.data.get(this.pos).getCode();
        String display_code = this.data.get(this.pos).getDisplay_code();
        Uri uri = Uri.parse(this.data.get(this.pos).getImage_url());
        this.gift_pay_image.setImageURI(uri);
        showPayView();
        String goods_name = this.data.get(this.pos).getGoods_name() + "(货道:" + display_code + ")";
        this.gift_pay_name.setText(goods_name);
        String sell_price = "￥" + this.data.get(this.pos).getSell_price();
        this.gift_pay_price.setText(sell_price);
        showLoading();
        this.giftPayPresentCmpl.setCommandCallBack();
        if (SystemData.delivery_way == 1) {
            CommandSendUtil.selectDeliver(code);
        } else {
            getOrderAlipay();
        }
        this.giftPayPresentCmpl.startBackTimer();
    }

    @Override // en.openvem.standardv2.ui.GiftPayView
    public void getOrderAlipay() {
        this.giftPayPresentCmpl.getOrderAlipay(this.pos, this.data);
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

    public void showPayView() {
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
    public void dissmissDialog() throws JSONException {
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
        this.gift_time.setText(style);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() throws JSONException {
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
}
