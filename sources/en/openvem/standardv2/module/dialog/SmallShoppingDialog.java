package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.SmallShopingCallBack;
import en.openvem.standardv2.module.adapter.SmallShoppingDialogAdapter;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes3.dex */
public class SmallShoppingDialog extends Dialog implements View.OnClickListener {
    public static TextView shopping_cart_total_show = null;
    public static TextView small_top_five = null;
    private String TAG;
    private Context context;
    private String select;
    private SmallShoppingDialogAdapter smallShoppingDialogAdapter;
    private ConstraintLayout small_shopping_pur;
    private List<GoodsDataModel> templatedata;
    private String total;

    public SmallShoppingDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.smallShoppingDialogAdapter = null;
        this.TAG = getClass().getSimpleName();
        this.select = "";
        this.total = "";
        this.context = context;
    }

    public SmallShoppingDialog(Context context, List<GoodsDataModel> templatedata) {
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
        setContentView(R.layout.small_shopping_cart);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        ConstraintLayout shopping_cart_dialog = (ConstraintLayout) findViewById(R.id.top_shopping);
        shopping_cart_dialog.setOnClickListener(this);
        this.small_shopping_pur = (ConstraintLayout) findViewById(R.id.small_shopping_pur);
        Log.e(this.TAG, "onCreate");
        ImageView small_top_seven = (ImageView) findViewById(R.id.small_top_seven);
        small_top_seven.setOnClickListener(this);
        TextView small_top_four = (TextView) findViewById(R.id.small_top_four);
        String yedpay_shopping_cart_ = Language.getProperties_new("yedpay_shopping_cart_" + ConfigUtil.select_Language);
        small_top_four.setText(yedpay_shopping_cart_);
        TextView shopping_cart_clear = (TextView) findViewById(R.id.shopping_cart_clear);
        shopping_cart_clear.setOnClickListener(this);
        String cart_clear = Language.getProperties_new("yedpay_empty_shopping_cart_" + ConfigUtil.select_Language);
        shopping_cart_clear.setText(cart_clear);
        TextView shoping_cart_goto_account = (TextView) findViewById(R.id.shoping_cart_goto_account);
        shoping_cart_goto_account.setOnClickListener(this);
        String accountSelect = Language.getProperties_new("yedpay_settle_accounts_" + ConfigUtil.select_Language);
        shoping_cart_goto_account.setText(accountSelect);
        ListView content_listview = (ListView) findViewById(R.id.content_listview);
        shopping_cart_total_show = (TextView) findViewById(R.id.shopping_cart_total_show);
        small_top_five = (TextView) findViewById(R.id.small_top_five);
        String text = ConfigUtil.currency + DataUtil.getTotalPrice(this.templatedata);
        int num = DataUtil.getTotalNum(this.templatedata);
        String num_total = num + "";
        this.select = Language.getProperties_new("yedpay_select_shopping_goods_" + ConfigUtil.select_Language);
        this.total = Language.getProperties_new("yedpay_select_total_" + ConfigUtil.select_Language);
        String msg = this.select + num_total + this.total + text;
        Context context = this.context;
        List<GoodsDataModel> list = this.templatedata;
        String str = this.select;
        String yedpay_shopping_cart_2 = this.total;
        SmallShoppingDialogAdapter smallShoppingDialogAdapter = new SmallShoppingDialogAdapter(context, list, str, yedpay_shopping_cart_2);
        this.smallShoppingDialogAdapter = smallShoppingDialogAdapter;
        content_listview.setAdapter((ListAdapter) smallShoppingDialogAdapter);
        DataUtil.setTextView(shopping_cart_total_show, msg);
        DataUtil.setTextView(small_top_five, num + "");
        zoomOutViewSize();
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
    }

    private void zoomOutViewSize() {
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) this.small_shopping_pur.getLayoutParams();
        int h = getWindow().getWindowManager().getDefaultDisplay().getHeight();
        if (this.templatedata.size() > 3) {
            lp.height = (h / 5) * 3;
        } else {
            lp.height = (h / 5) * 2;
        }
        Log.e(this.TAG, lp.height + "");
        this.small_shopping_pur.setLayoutParams(lp);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.shoping_cart_goto_account /* 2131297306 */:
                int num_total = SmallShopingCallBack.gotoAccount();
                if (num_total > 0) {
                    dismiss();
                    break;
                }
                break;
            case R.id.shopping_cart_clear /* 2131297308 */:
                this.templatedata.clear();
                dismiss();
                break;
            case R.id.top_shopping /* 2131297468 */:
                dismiss();
                break;
        }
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
