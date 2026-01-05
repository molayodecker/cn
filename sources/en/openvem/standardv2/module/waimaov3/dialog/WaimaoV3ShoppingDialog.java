package en.openvem.standardv2.module.waimaov3.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.SmallShopingCallBack;
import en.openvem.standardv2.module.adapter.SmallShoppingDialogAdapter;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import passport.tw.com.util.PassUtil;

/* loaded from: classes3.dex */
public class WaimaoV3ShoppingDialog extends Dialog implements View.OnClickListener {
    public static TextView shopping_cart_total_show = null;
    public static TextView small_top_five = null;
    private String TAG;
    private Context context;
    private String select;
    private SmallShoppingDialogAdapter smallShoppingDialogAdapter;
    private ConstraintLayout small_shopping_pur;
    private List<GoodsDataModel> templatedata;
    private String total;

    public WaimaoV3ShoppingDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.smallShoppingDialogAdapter = null;
        this.TAG = getClass().getSimpleName();
        this.select = "";
        this.total = "";
        this.context = context;
    }

    public WaimaoV3ShoppingDialog(Context context, List<GoodsDataModel> templatedata) {
        super(context, R.style.loadingDialogStyle);
        this.smallShoppingDialogAdapter = null;
        this.TAG = getClass().getSimpleName();
        this.select = "";
        this.total = "";
        this.templatedata = templatedata;
        this.context = context;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) throws IOException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.waimao_shopping_cart);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.small_shopping_pur = (ConstraintLayout) findViewById(R.id.small_shopping_pur);
        Log.e(this.TAG, "onCreate");
        ImageView small_top_seven = (ImageView) findViewById(R.id.show_cart);
        small_top_seven.setOnClickListener(this);
        TextView shopping_cart_clear = (TextView) findViewById(R.id.waimaov3_cart_empty);
        shopping_cart_clear.setOnClickListener(this);
        String cart_clear = Language.getProperties_new("yedpay_empty_shopping_cart_" + ConfigUtil.select_Language);
        shopping_cart_clear.setText(cart_clear);
        TextView shoping_cart_goto_account = (TextView) findViewById(R.id.waimaov3_check_out);
        shoping_cart_goto_account.setOnClickListener(this);
        String accountSelect = Language.getProperties_new("yedpay_settle_accounts_" + ConfigUtil.select_Language);
        shoping_cart_goto_account.setText(accountSelect);
        ListView content_listview = (ListView) findViewById(R.id.content_listview);
        shopping_cart_total_show = (TextView) findViewById(R.id.waimaov3_total_price);
        small_top_five = (TextView) findViewById(R.id.waimaov3_show_cart_num);
        String text = ConfigUtil.currency + DataUtil.getTotalPrice(this.templatedata);
        int num = DataUtil.getTotalNum(this.templatedata);
        SmallShoppingDialogAdapter smallShoppingDialogAdapter = new SmallShoppingDialogAdapter(this.context, this.templatedata, this.select, this.total);
        this.smallShoppingDialogAdapter = smallShoppingDialogAdapter;
        content_listview.setAdapter((ListAdapter) smallShoppingDialogAdapter);
        TextView small_shopping_exit = (TextView) findViewById(R.id.small_shopping_exit);
        small_shopping_exit.setOnClickListener(this);
        DataUtil.setTextView(shopping_cart_total_show, text);
        DataUtil.setTextView(small_top_five, num + "");
        zoomOutViewSize();
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
    }

    private void zoomOutViewSize() {
        ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) this.small_shopping_pur.getLayoutParams();
        int h = getWindow().getWindowManager().getDefaultDisplay().getHeight();
        if (this.templatedata.size() > 3) {
            lp.height = (h / 5) * 3;
        } else {
            lp.height = (h / 5) * 2;
        }
        if (this.context.getResources().getConfiguration().orientation == 2) {
            double d = lp.height;
            Double.isNaN(d);
            lp.height = (int) (d * 1.5d);
        }
        Log.e(this.TAG, lp.height + "");
        this.small_shopping_pur.setLayoutParams(lp);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws NumberFormatException {
        switch (view.getId()) {
            case R.id.show_cart /* 2131297322 */:
            case R.id.small_shopping_exit /* 2131297366 */:
                dismiss();
                break;
            case R.id.waimaov3_cart_empty /* 2131297803 */:
                this.templatedata.clear();
                dismiss();
                break;
            case R.id.waimaov3_check_out /* 2131297806 */:
                boolean needVerifyAge = GetNeedVerifyAge(this.templatedata);
                if (needVerifyAge) {
                    Context context = this.context;
                    if (context instanceof WaimaoV3Activity) {
                        ((WaimaoV3Activity) context).waimaoHome.Cart_VerifyAge(-1, view);
                        break;
                    } else {
                        boolean z = context instanceof SmokeWaimaoV3Activity;
                        break;
                    }
                } else {
                    int num_total = SmallShopingCallBack.gotoAccount();
                    if (num_total > 0) {
                        dismiss();
                        break;
                    }
                }
                break;
        }
    }

    public boolean GetNeedVerifyAge(List<GoodsDataModel> templatedata_) throws NumberFormatException {
        boolean is_needVerifyAge = false;
        int i = 0;
        while (true) {
            if (i >= templatedata_.size()) {
                break;
            }
            if (!PassUtil.getInstance().isAgePass_(templatedata_.get(i).getLimit_age())) {
                i++;
            } else {
                is_needVerifyAge = true;
                break;
            }
        }
        int NeedVerlitAge = 500;
        if (is_needVerifyAge) {
            for (int i2 = 0; i2 < templatedata_.size(); i2++) {
                String litAge = templatedata_.get(i2).getLimit_age();
                if (litAge != "" && Integer.parseInt(litAge) != 0 && NeedVerlitAge > Integer.parseInt(litAge)) {
                    NeedVerlitAge = Integer.parseInt(litAge);
                }
            }
            PassUtil.getInstance().litAge = NeedVerlitAge + "";
        }
        return is_needVerifyAge;
    }

    public void removeData() {
        Iterator<GoodsDataModel> it = this.templatedata.iterator();
        while (it.hasNext()) {
            int select = it.next().getSelect();
            if (select == 0) {
                it.remove();
            }
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        this.smallShoppingDialogAdapter = null;
        shopping_cart_total_show = null;
        small_top_five = null;
        SmallShopingCallBack.dialogCancel();
        Log.e(this.TAG, "dismiss");
    }
}
