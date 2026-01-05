package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class WaimaoBuyDialog extends Dialog {
    private String TAG;
    public List<GoodsDataModel> account_data;
    private ImageView buy_exit;
    private Context context;
    private List<GoodsDataModel> goods_data;
    private Handler handler;
    private String hide_details_;
    boolean isShow;
    public MobileDialog mobileDialog;
    private String msg_error;
    private int postion;
    private String show_details_;
    private Timer timer;
    private int times;
    private TextView tv_remark;
    private TextView wai_dialog_buy_amount;
    private TextView wai_dialog_buy_amount_he;
    private TextView wai_dialog_buy_amount_text;
    private TextView wai_dialog_buy_amount_text_he;
    private TextView wai_dialog_buy_back;
    private TextView wai_dialog_buy_balance;
    private TextView wai_dialog_buy_balance_he;
    private TextView wai_dialog_buy_balance_text;
    private TextView wai_dialog_buy_balance_text_he;
    ConstraintLayout wai_dialog_buy_first;
    private TextView wai_dialog_buy_goods_code;
    private SimpleDraweeView wai_dialog_buy_goods_image;
    private TextView wai_dialog_buy_goods_name;
    private TextView wai_dialog_buy_goods_price;
    private TextView wai_dialog_stock;
    private TextView wai_dialog_stock_text;
    private TextView waimao_add_cart;
    private TextView waimao_buy_now;
    private TextView waimao_goods_production_error;
    private SimpleDraweeView waimao_goods_production_image;
    private TextView waimao_show_details;
    private ConstraintLayout waimao_show_details_content;
    private ImageView waimao_show_details_image;

    static /* synthetic */ int access$710(WaimaoBuyDialog x0) {
        int i = x0.times;
        x0.times = i - 1;
        return i;
    }

    public WaimaoBuyDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.isShow = false;
        this.times = 60;
        this.msg_error = "";
        this.hide_details_ = "";
        this.show_details_ = "";
        this.mobileDialog = null;
        this.context = context;
        initView();
        this.postion = pos;
        this.account_data = account_data;
        this.goods_data = goods_data;
    }

    public void setData(int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        this.postion = pos;
        this.account_data = account_data;
        this.goods_data = goods_data;
    }

    public WaimaoBuyDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.isShow = false;
        this.times = 60;
        this.msg_error = "";
        this.hide_details_ = "";
        this.show_details_ = "";
        this.mobileDialog = null;
        this.context = context;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        setContentView(R.layout.waimao_dialog_buy);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        this.handler = new Handler(Looper.getMainLooper());
        getWindow().setLayout(-1, -1);
        this.wai_dialog_buy_goods_image = (SimpleDraweeView) findViewById(R.id.wai_dialog_buy_goods_image);
        this.waimao_goods_production_image = (SimpleDraweeView) findViewById(R.id.waimao_goods_production_image);
        this.waimao_goods_production_error = (TextView) findViewById(R.id.waimao_goods_production_error);
        this.wai_dialog_buy_goods_code = (TextView) findViewById(R.id.wai_dialog_buy_goods_code);
        this.wai_dialog_buy_amount = (TextView) findViewById(R.id.wai_dialog_buy_amount);
        this.wai_dialog_buy_goods_name = (TextView) findViewById(R.id.wai_dialog_buy_goods_name);
        this.wai_dialog_buy_balance = (TextView) findViewById(R.id.wai_dialog_buy_balance);
        this.wai_dialog_buy_balance_he = (TextView) findViewById(R.id.wai_dialog_buy_balance_he);
        this.waimao_add_cart = (TextView) findViewById(R.id.waimao_add_cart);
        this.wai_dialog_buy_first = (ConstraintLayout) findViewById(R.id.wai_dialog_buy_first);
        this.buy_exit = (ImageView) findViewById(R.id.buy_exit);
        this.waimao_show_details = (TextView) findViewById(R.id.waimao_show_details);
        this.wai_dialog_buy_amount_text = (TextView) findViewById(R.id.wai_dialog_buy_amount_text);
        this.wai_dialog_stock_text = (TextView) findViewById(R.id.wai_dialog_stock_text);
        this.wai_dialog_stock = (TextView) findViewById(R.id.wai_dialog_stock);
        this.wai_dialog_buy_amount_text_he = (TextView) findViewById(R.id.wai_dialog_buy_amount_text_he);
        this.wai_dialog_buy_balance_text_he = (TextView) findViewById(R.id.wai_dialog_buy_balance_text_he);
        this.wai_dialog_buy_amount_he = (TextView) findViewById(R.id.wai_dialog_buy_amount_he);
        this.wai_dialog_buy_balance_text = (TextView) findViewById(R.id.wai_dialog_buy_balance_text);
        this.waimao_show_details_content = (ConstraintLayout) findViewById(R.id.waimao_show_details_content);
        this.wai_dialog_buy_goods_price = (TextView) findViewById(R.id.wai_dialog_buy_goods_price);
        this.waimao_show_details_image = (ImageView) findViewById(R.id.waimao_show_details_image);
        this.wai_dialog_buy_back = (TextView) findViewById(R.id.wai_dialog_buy_back);
        this.tv_remark = (TextView) findViewById(R.id.tv_remark);
        this.buy_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.WaimaoBuyDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WaimaoBuyDialog.this.dismiss();
            }
        });
        this.waimao_show_details_image.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.WaimaoBuyDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (WaimaoBuyDialog.this.isShow) {
                    WaimaoBuyDialog.this.waimao_show_details_content.setVisibility(8);
                    WaimaoBuyDialog.this.waimao_show_details_image.setImageDrawable(WaimaoBuyDialog.this.context.getResources().getDrawable(R.drawable.ic_bottom));
                    WaimaoBuyDialog.this.isShow = false;
                    WaimaoBuyDialog.this.waimao_show_details.setText(WaimaoBuyDialog.this.show_details_);
                    WaimaoBuyDialog.this.wai_dialog_buy_first.setBackgroundResource(R.drawable.waimao_roundcorner13_full_white_press);
                    return;
                }
                WaimaoBuyDialog.this.waimao_show_details_content.setVisibility(0);
                WaimaoBuyDialog.this.waimao_show_details_image.setImageDrawable(WaimaoBuyDialog.this.context.getResources().getDrawable(R.drawable.ic_top));
                WaimaoBuyDialog.this.isShow = true;
                WaimaoBuyDialog.this.waimao_show_details.setText(WaimaoBuyDialog.this.hide_details_);
                WaimaoBuyDialog.this.wai_dialog_buy_first.setBackgroundResource(R.drawable.waimaov3_buy_top);
            }
        });
        this.waimao_add_cart.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.WaimaoBuyDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
            }
        });
        TextView textView = (TextView) findViewById(R.id.waimao_buy_now);
        this.waimao_buy_now = textView;
        textView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.WaimaoBuyDialog.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    DataSql dataSql = new DataSql(WaimaoBuyDialog.this.context);
                    String close_discount = dataSql.getConfigValue(ConfigUtil.CLOSE_DISCOUNT, ConfigData.CONFIG_FALSE);
                    dataSql.Close();
                    if (close_discount.equals(ConfigData.CONFIG_TRUE)) {
                        WaimaoBuyDialog waimaoBuyDialog = WaimaoBuyDialog.this;
                        waimaoBuyDialog.showDialogMobile(waimaoBuyDialog.account_data);
                        WaimaoBuyDialog.this.dismiss();
                        return;
                    }
                    try {
                        DataSql dataSql2 = new DataSql(WaimaoBuyDialog.this.context);
                        dataSql2.saveConfigValue(ConfigUtil.MEMBER_DISCOUNT, "100");
                        dataSql2.Close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (WaimaoBuyDialog.this.context instanceof WaimaoV3Activity) {
                        ((WaimaoV3Activity) WaimaoBuyDialog.this.context).addContentView(((WaimaoV3Activity) WaimaoBuyDialog.this.context).waimaoSettlement);
                        ((WaimaoV3Activity) WaimaoBuyDialog.this.context).waimaoSettlement.initData(WaimaoBuyDialog.this.account_data, 0);
                        WaimaoBuyDialog.this.dismiss();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDialogMobile(List<GoodsDataModel> account_data) {
        if (this.mobileDialog == null) {
            MobileDialog mobileDialog = new MobileDialog(this.context);
            this.mobileDialog = mobileDialog;
            mobileDialog.setCancelable(false);
        }
        this.mobileDialog.setAccount_data(account_data);
        this.mobileDialog.initLanguageView();
        this.mobileDialog.startTime();
        if (!this.mobileDialog.isShowing()) {
            this.mobileDialog.show();
        }
    }

    public void initLanguageView() {
        try {
            String add_cart_ = Language.getProperties_new("add_cart_" + ConfigUtil.select_Language);
            this.waimao_add_cart.setText(add_cart_);
        } catch (Exception e) {
            e.printStackTrace();
        }
        String buy_now_ = Language.getProperties_new("buy_now_" + ConfigUtil.select_Language);
        this.waimao_buy_now.setText(buy_now_);
        String amount_ = Language.getProperties_new("amount_" + ConfigUtil.select_Language);
        this.wai_dialog_buy_amount_text.setText(amount_);
        String stock_ = Language.getProperties_new("stock_" + ConfigUtil.select_Language);
        this.wai_dialog_stock_text.setText(stock_ + ":");
        String balance_ = Language.getProperties_new("balance_" + ConfigUtil.select_Language);
        this.wai_dialog_buy_balance_text.setText(balance_);
        this.hide_details_ = Language.getProperties_new("hide_details_" + ConfigUtil.select_Language);
        String properties_new = Language.getProperties_new("show_details_" + ConfigUtil.select_Language);
        this.show_details_ = properties_new;
        this.waimao_show_details.setText(properties_new);
        if (!TextUtils.isEmpty(ConfigUtil.select_Language) && ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_HE)) {
            this.wai_dialog_buy_amount_text_he.setText(amount_);
            this.wai_dialog_buy_balance_text_he.setText(balance_);
            if (4 != this.wai_dialog_buy_amount_text.getVisibility()) {
                this.wai_dialog_buy_amount_text.setVisibility(4);
                this.wai_dialog_buy_amount.setVisibility(4);
                this.wai_dialog_buy_balance_text.setVisibility(4);
                this.wai_dialog_buy_balance.setVisibility(4);
            }
        } else {
            this.wai_dialog_buy_amount_text_he.setText("");
            this.wai_dialog_buy_balance_text_he.setText("");
            this.wai_dialog_buy_balance_he.setText("");
            this.wai_dialog_buy_amount_he.setText("");
            if (this.wai_dialog_buy_amount_text.getVisibility() != 0) {
                this.wai_dialog_buy_amount_text.setVisibility(0);
                this.wai_dialog_buy_amount.setVisibility(0);
                this.wai_dialog_buy_balance_text.setVisibility(0);
                this.wai_dialog_buy_balance.setVisibility(0);
            }
        }
        this.wai_dialog_buy_amount_text.setVisibility(8);
        this.wai_dialog_buy_amount.setVisibility(8);
    }

    public void initData() {
        String url = this.goods_data.get(this.postion).getImage_url();
        setWai_dialog_buy_goods_image(url);
        String display_code = this.goods_data.get(this.postion).getDisplay_code();
        String sell_price = this.goods_data.get(this.postion).getDisplay_price();
        String name = this.goods_data.get(this.postion).getGoods_name();
        setWai_dialog_buy_goods_code(display_code);
        int totalnum = DataUtil.getTotalNum(this.account_data);
        DataUtil.getTotalPrice(this.account_data);
        String total_num = totalnum + "";
        int stock = this.goods_data.get(this.postion).getStock();
        this.wai_dialog_stock.setText(stock + "");
        this.wai_dialog_buy_amount.setText(total_num);
        this.wai_dialog_buy_amount_he.setText(total_num);
        this.wai_dialog_buy_balance.setText(sell_price);
        this.wai_dialog_buy_balance_he.setText(sell_price);
        this.wai_dialog_buy_goods_name.setText(name);
        this.wai_dialog_buy_goods_price.setText(ConfigUtil.currency + sell_price);
        this.times = 60;
        String times = this.times + "s";
        getProduction();
        if (this.timer == null) {
            this.timer = new Timer();
        }
        this.wai_dialog_buy_back.setText(times);
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.WaimaoBuyDialog.5
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                WaimaoBuyDialog.access$710(WaimaoBuyDialog.this);
                final String times2 = WaimaoBuyDialog.this.times + "s";
                WaimaoBuyDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.WaimaoBuyDialog.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (WaimaoBuyDialog.this.times < 0) {
                            if (WaimaoBuyDialog.this.timer != null) {
                                WaimaoBuyDialog.this.timer.cancel();
                                WaimaoBuyDialog.this.timer = null;
                            }
                            WaimaoBuyDialog.this.dismiss();
                            return;
                        }
                        WaimaoBuyDialog.this.wai_dialog_buy_back.setText(times2);
                    }
                });
            }
        }, 1000L, 1000L);
    }

    public void setWai_dialog_buy_goods_image(String url) {
        Uri uri = Uri.parse(url);
        this.wai_dialog_buy_goods_image.setImageURI(uri);
    }

    public void setWai_dialog_buy_goods_code(String code) {
        this.wai_dialog_buy_goods_code.setText(code);
    }

    private void getProduction() {
        String url = UrlConfig.URL + "/goods/detail?goods_id=" + this.goods_data.get(this.postion).getGoods_id();
        Log.d(this.TAG, "访问地址:" + url);
        this.msg_error = "";
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(url, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.WaimaoBuyDialog.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(WaimaoBuyDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        WaimaoBuyDialog.this.waimao_goods_production_error.setText(msg);
                        return;
                    }
                    String desc_image = jsonObject.getJSONObject("data").getString("desc_image");
                    String remark = jsonObject.getJSONObject("data").getString("remark");
                    if (!TextUtils.isEmpty(desc_image)) {
                        Uri uri = Uri.parse(desc_image);
                        WaimaoBuyDialog.this.waimao_goods_production_image.setImageURI(uri);
                        WaimaoBuyDialog.this.waimao_goods_production_error.setText(WaimaoBuyDialog.this.msg_error);
                    } else {
                        WaimaoBuyDialog.this.msg_error = Language.getProperties_new("no_picture_" + ConfigUtil.select_Language);
                        WaimaoBuyDialog.this.waimao_goods_production_error.setText(WaimaoBuyDialog.this.msg_error);
                    }
                    WaimaoBuyDialog.this.tv_remark.setText(TextUtils.isEmpty(remark) ? "" : remark);
                } catch (Exception e) {
                    e.printStackTrace();
                    WaimaoBuyDialog.this.msg_error = Language.getProperties_new("error_" + ConfigUtil.select_Language);
                    WaimaoBuyDialog.this.waimao_goods_production_error.setText(WaimaoBuyDialog.this.msg_error);
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                WaimaoBuyDialog.this.msg_error = Language.getProperties_new("no_picture_" + ConfigUtil.select_Language);
                WaimaoBuyDialog.this.waimao_goods_production_error.setText(WaimaoBuyDialog.this.msg_error);
            }
        });
    }
}
