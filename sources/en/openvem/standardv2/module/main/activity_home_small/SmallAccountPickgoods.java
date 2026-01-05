package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.adapter.AccountListViewAdapter;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class SmallAccountPickgoods extends LinearLayout implements View.OnClickListener {
    private String TAG;
    Context context;
    private List<GoodsDataModel> list;
    private String pickup_code;
    private SmallRechangeDoingStatus smallRechangeDoingStatus;
    ListView small_account_pickgoods_listview;

    public SmallAccountPickgoods(Context context) throws IOException {
        this(context, null);
        this.context = context;
        initView();
    }

    public SmallAccountPickgoods(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallAccountPickgoods(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = "SmallAccountPickgoods";
        this.small_account_pickgoods_listview = null;
        this.smallRechangeDoingStatus = null;
        this.pickup_code = "";
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.account_pickup_goods, this);
        this.smallRechangeDoingStatus = new SmallRechangeDoingStatus(this.context);
        this.small_account_pickgoods_listview = (ListView) findViewById(R.id.small_account_pickgoods_listview);
        TextView account_pickup_goods_cancel = (TextView) findViewById(R.id.account_pickup_goods_cancel);
        String msg = Language.getProperties_3("order_cancel_" + ConfigUtil.select_Language);
        account_pickup_goods_cancel.setText(msg);
        account_pickup_goods_cancel.setOnClickListener(this);
        TextView account_pickup_goods_sure = (TextView) findViewById(R.id.account_pickup_goods_sure);
        String msg2 = Language.getProperties_3("pickup_confirm_" + ConfigUtil.select_Language);
        account_pickup_goods_sure.setText(msg2);
        account_pickup_goods_sure.setOnClickListener(this);
    }

    public void initData(List<GoodsDataModel> data, int order_id, String order_no, String pickup_code) {
        this.small_account_pickgoods_listview.setAdapter((ListAdapter) new AccountListViewAdapter(this.context, data));
        this.smallRechangeDoingStatus.getData(data);
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, null);
        this.pickup_code = pickup_code;
        this.list = data;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws JSONException, IOException {
        switch (v.getId()) {
            case R.id.account_pickup_goods_cancel /* 2131296315 */:
                Context context = this.context;
                ((HomeSmallActivity) context).addContentView(((HomeSmallActivity) context).smallPickGoods);
                ((HomeSmallActivity) this.context).hideOrderCancelView();
                break;
            case R.id.account_pickup_goods_sure /* 2131296316 */:
                ((HomeSmallActivity) this.context).addContentView(this.smallRechangeDoingStatus);
                String ship = Language.getProperties_3("shipmenting_" + ConfigUtil.select_Language);
                this.smallRechangeDoingStatus.initData(R.mipmap.small_pay_shipment, ship);
                this.smallRechangeDoingStatus.startTimer();
                this.smallRechangeDoingStatus.pickUpOrder();
                PostUtil.postPickup(this.pickup_code);
                break;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        ConfigUtil.ORDERCANCEL = 1;
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        List<GoodsDataModel> list = this.list;
        if (list != null) {
            list.clear();
            this.list = null;
        }
        Log.e(this.TAG, "onDetachedFromWindow");
    }
}
