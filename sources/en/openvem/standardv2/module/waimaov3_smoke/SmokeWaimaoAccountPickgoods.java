package en.openvem.standardv2.module.waimaov3_smoke;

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
import en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeWaimaoSettlementListViewAdapter;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class SmokeWaimaoAccountPickgoods extends LinearLayout implements View.OnClickListener {
    private String TAG;
    private TextView account_pickup_goods_cancel;
    private TextView account_pickup_goods_sure;
    Context context;
    private List<GoodsDataModel> list;
    private String pickup_code;
    private SmokeWaimaoRechangeDoingStatus smallRechangeDoingStatus;
    ListView small_account_pickgoods_listview;
    private SmokeWaimaoSettlementListViewAdapter waimaoSettlementListViewAdapter;

    public SmokeWaimaoAccountPickgoods(Context context) throws IOException {
        this(context, null);
        this.context = context;
        initView();
    }

    public SmokeWaimaoAccountPickgoods(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmokeWaimaoAccountPickgoods(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.small_account_pickgoods_listview = null;
        this.smallRechangeDoingStatus = null;
        this.pickup_code = "";
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.smoke_waimao_pickup_list, this);
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            this.smallRechangeDoingStatus = ((SmokeWaimaoV3Activity) context).waimaoSettlement.smallRechangeDoingStatus;
        }
        this.small_account_pickgoods_listview = (ListView) findViewById(R.id.waimao_account_pickgoods_listview);
        this.account_pickup_goods_cancel = (TextView) findViewById(R.id.waimao_pickup_list_exit);
        this.account_pickup_goods_sure = (TextView) findViewById(R.id.waimao_pickup_goods_sure);
        String msg = Language.getProperties_3("order_cancel_" + ConfigUtil.select_Language);
        this.account_pickup_goods_cancel.setText(msg);
        String msg2 = Language.getProperties_3("pickup_confirm_" + ConfigUtil.select_Language);
        this.account_pickup_goods_sure.setText(msg2);
        this.account_pickup_goods_cancel.setOnClickListener(this);
        this.account_pickup_goods_sure.setOnClickListener(this);
    }

    public void initData(List<GoodsDataModel> data, int order_id, String order_no, String pickup_code) {
        SmokeWaimaoSettlementListViewAdapter smokeWaimaoSettlementListViewAdapter = this.waimaoSettlementListViewAdapter;
        if (smokeWaimaoSettlementListViewAdapter == null) {
            SmokeWaimaoSettlementListViewAdapter smokeWaimaoSettlementListViewAdapter2 = new SmokeWaimaoSettlementListViewAdapter(this.context, data, 0.2d);
            this.waimaoSettlementListViewAdapter = smokeWaimaoSettlementListViewAdapter2;
            this.small_account_pickgoods_listview.setAdapter((ListAdapter) smokeWaimaoSettlementListViewAdapter2);
        } else {
            smokeWaimaoSettlementListViewAdapter.notifyDataSetChanged();
        }
        this.smallRechangeDoingStatus.getData(data);
        String price = DataUtil.getTotalPrice(data);
        this.smallRechangeDoingStatus.initOrder_id(order_id, order_no, price);
        this.pickup_code = pickup_code;
        this.list = data;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws JSONException, IOException {
        switch (v.getId()) {
            case R.id.waimao_pickup_goods_sure /* 2131297734 */:
                String ship = Language.getProperties_3("shipmenting_" + ConfigUtil.select_Language);
                this.smallRechangeDoingStatus.initData(R.mipmap.pic_done, ship);
                this.smallRechangeDoingStatus.startTimer();
                Context context = this.context;
                if (context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) context).addContentView(this.smallRechangeDoingStatus);
                }
                this.smallRechangeDoingStatus.pickUpOrder();
                PostUtil.postPickup(this.pickup_code);
                break;
            case R.id.waimao_pickup_list_exit /* 2131297738 */:
                Context context2 = this.context;
                ((SmokeWaimaoV3Activity) context2).addContentView(((SmokeWaimaoV3Activity) context2).waimaoHome);
                ((SmokeWaimaoV3Activity) this.context).hideOrderCancelView();
                break;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() throws IOException {
        super.onAttachedToWindow();
        String msg = Language.getProperties_3("order_cancel_" + ConfigUtil.select_Language);
        this.account_pickup_goods_cancel.setText(msg);
        String msg2 = Language.getProperties_3("pickup_confirm_" + ConfigUtil.select_Language);
        this.account_pickup_goods_sure.setText(msg2);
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
