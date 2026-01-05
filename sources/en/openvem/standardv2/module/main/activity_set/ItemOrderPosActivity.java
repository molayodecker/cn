package en.openvem.standardv2.module.main.activity_set;

import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.fantasy.doubledatepicker.DoubleDateSelectDialog;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.IndicatorViewPager;
import com.shizhefei.view.indicator.ScrollIndicatorView;
import com.shizhefei.view.indicator.slidebar.ColorBar;
import com.shizhefei.view.indicator.transition.OnTransitionTextListener;
import en.openvem.standardv2.module.adapter.MyOrderIndicatorViewPagerAdapter;
import en.openvem.standardv2.module.adapter.order.OrderRecyclerAdapter;
import en.openvem.standardv2.module.adapter.order.RvDividerItemDecoration;
import en.openvem.standardv2.module.adapter.order.SecondaryListAdapter;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderGoodsEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.presenter.ItemOrderPresenter;
import en.openvem.standardv2.ui.ItemOrderView;
import en.openvem.standardv2.utils.DateUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemOrderPosActivity extends AppCompatActivity implements View.OnClickListener, ItemOrderView {
    private String allowedBiggestTime;
    private String allowedSmallestTime;
    private String defaultChooseDate;
    private IndicatorViewPager indicatorViewPager;
    private ItemOrderPresenter itemOrderPresenter;

    @BindView(R.id.item_order_app_exit)
    LinearLayout item_order_app_exit;

    @BindView(R.id.item_order_list_view)
    RecyclerView item_order_list_view;
    private DoubleDateSelectDialog mDoubleTimeSelectDialog;
    private OrderRecyclerAdapter orderItemAdapter;
    private MyOrderIndicatorViewPagerAdapter myOrderIndicatorViewPagerAdapter = null;
    private String TAG = getClass().getSimpleName();

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_order);
        ButterKnife.bind(this);
        ItemOrderPresenter itemOrderPresenter = new ItemOrderPresenter(this, this);
        this.itemOrderPresenter = itemOrderPresenter;
        itemOrderPresenter.initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
    }

    @Override // en.openvem.standardv2.ui.ItemOrderView
    public void initView(String[] names) throws Resources.NotFoundException {
        this.item_order_app_exit.setOnClickListener(this);
        ScrollIndicatorView scrollIndicatorView = (ScrollIndicatorView) findViewById(R.id.item_order_select);
        ViewPager viewPager = (ViewPager) findViewById(R.id.item_order_viewPager);
        float selectSize = 1.3f * 8.0f;
        scrollIndicatorView.setOnTransitionListener(new OnTransitionTextListener().setColor(Color.parseColor("#FA513A"), getResources().getColor(R.color.textColor)).setSize(selectSize, 8.0f));
        scrollIndicatorView.setScrollBar(new ColorBar(getApplicationContext(), Color.parseColor("#FA513A"), 1));
        viewPager.setOffscreenPageLimit(2);
        this.indicatorViewPager = new IndicatorViewPager(scrollIndicatorView, viewPager);
        MyOrderIndicatorViewPagerAdapter myOrderIndicatorViewPagerAdapter = new MyOrderIndicatorViewPagerAdapter(this, names);
        this.myOrderIndicatorViewPagerAdapter = myOrderIndicatorViewPagerAdapter;
        this.indicatorViewPager.setAdapter(myOrderIndicatorViewPagerAdapter);
        this.itemOrderPresenter.getOrderData(0, null, null);
        this.allowedSmallestTime = "2016-11-12";
        this.allowedBiggestTime = DateUtil.getDateString();
        this.defaultChooseDate = DateUtil.getDateString();
        scrollIndicatorView.setOnItemSelectListener(new Indicator.OnItemSelectedListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemOrderPosActivity.1
            @Override // com.shizhefei.view.indicator.Indicator.OnItemSelectedListener
            public void onItemSelected(View selectItemView, int select, int preSelect) {
                if (select < 4) {
                    if (select != preSelect) {
                        ItemOrderPosActivity.this.itemOrderPresenter.getOrderData(select, null, null);
                    }
                } else if (select == 4) {
                    ItemOrderPosActivity.this.showCustomTimePicker(select);
                }
            }
        });
        this.item_order_list_view.setLayoutManager(new LinearLayoutManager(this));
        this.item_order_list_view.setHasFixedSize(true);
        this.item_order_list_view.addItemDecoration(new RvDividerItemDecoration(this, 1));
    }

    @Override // en.openvem.standardv2.ui.ItemOrderView
    public void orderIndicatorViewNotifyDataSetChanged() {
        MyOrderIndicatorViewPagerAdapter myOrderIndicatorViewPagerAdapter = this.myOrderIndicatorViewPagerAdapter;
        if (myOrderIndicatorViewPagerAdapter != null) {
            myOrderIndicatorViewPagerAdapter.notifyDataSetChanged();
        }
    }

    @Override // en.openvem.standardv2.ui.ItemOrderView
    public void setItem_order_list_view(List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> dts) {
        if (this.orderItemAdapter != null) {
            this.orderItemAdapter = null;
        }
        OrderRecyclerAdapter orderRecyclerAdapter = new OrderRecyclerAdapter(this);
        this.orderItemAdapter = orderRecyclerAdapter;
        orderRecyclerAdapter.setData(dts);
        this.item_order_list_view.setAdapter(this.orderItemAdapter);
        this.item_order_list_view.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.ItemOrderView
    public void hide_List_View() {
        this.item_order_list_view.setVisibility(8);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_order_app_exit /* 2131296806 */:
                finish();
                break;
        }
    }

    public void showCustomTimePicker(final int select) {
        if (this.mDoubleTimeSelectDialog == null) {
            DoubleDateSelectDialog doubleDateSelectDialog = new DoubleDateSelectDialog(this, this.allowedSmallestTime, this.allowedBiggestTime, this.defaultChooseDate);
            this.mDoubleTimeSelectDialog = doubleDateSelectDialog;
            doubleDateSelectDialog.setOnDateSelectFinished(new DoubleDateSelectDialog.OnDateSelectFinished() { // from class: en.openvem.standardv2.module.main.activity_set.ItemOrderPosActivity.2
                @Override // com.fantasy.doubledatepicker.DoubleDateSelectDialog.OnDateSelectFinished
                public void onSelectFinished(String startTime, String endTime) {
                    ItemOrderPosActivity.this.itemOrderPresenter.setIndicatorViewNotifyData(startTime + "to" + endTime);
                    ItemOrderPosActivity.this.itemOrderPresenter.getOrderData(select, startTime, endTime);
                }
            });
            this.mDoubleTimeSelectDialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemOrderPosActivity.3
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                }
            });
        }
        if (!this.mDoubleTimeSelectDialog.isShowing()) {
            this.mDoubleTimeSelectDialog.show();
        }
    }
}
