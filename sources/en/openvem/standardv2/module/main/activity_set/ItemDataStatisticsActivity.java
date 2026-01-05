package en.openvem.standardv2.module.main.activity_set;

import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.IndicatorViewPager;
import com.shizhefei.view.indicator.ScrollIndicatorView;
import com.shizhefei.view.indicator.slidebar.ColorBar;
import com.shizhefei.view.indicator.transition.OnTransitionTextListener;
import en.openvem.standardv2.model.DataListModel;
import en.openvem.standardv2.model.DataStatisticsModel;
import en.openvem.standardv2.module.adapter.MyDataStatisticsPagerAdapter;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.ItemDataStatisticsPresenter;
import en.openvem.standardv2.ui.ItemDataStatisticsView;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemDataStatisticsActivity extends AppCompatActivity implements View.OnClickListener, ItemDataStatisticsView {
    private String TAG = getClass().getSimpleName();
    private IndicatorViewPager indicatorViewPager;
    private ItemDataStatisticsPresenter itemDataStatisticsPresenter;

    @BindView(R.id.item_data_statistics_exit)
    LinearLayout item_data_statistics_exit;
    private MyDataStatisticsPagerAdapter myDataStatisticsPagerAdapter;

    @BindView(R.id.item_data_statistics_viewPager)
    ViewPager viewPager;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) throws Resources.NotFoundException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_data_statistics);
        ButterKnife.bind(this);
        this.itemDataStatisticsPresenter = new ItemDataStatisticsPresenter(this, this);
        initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.i(this.TAG, "onDestroy");
        MyApplication.getInstance().removeActivity(this);
        this.itemDataStatisticsPresenter.clear();
    }

    public void initView() throws Resources.NotFoundException {
        this.item_data_statistics_exit.setOnClickListener(this);
        ScrollIndicatorView scrollIndicatorView = (ScrollIndicatorView) findViewById(R.id.item_data_statistics_scrollIndicatorView);
        float selectSize = 1.3f * 12.0f;
        scrollIndicatorView.setOnTransitionListener(new OnTransitionTextListener().setColor(Color.parseColor("#FA513A"), getResources().getColor(R.color.textColor)).setSize(selectSize, 12.0f));
        scrollIndicatorView.setScrollBar(new ColorBar(getApplicationContext(), Color.parseColor("#FA513A"), 1));
        this.viewPager.setOffscreenPageLimit(2);
        this.indicatorViewPager = new IndicatorViewPager(scrollIndicatorView, this.viewPager);
        this.itemDataStatisticsPresenter.getOrderData(0);
        scrollIndicatorView.setOnItemSelectListener(new Indicator.OnItemSelectedListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemDataStatisticsActivity.1
            @Override // com.shizhefei.view.indicator.Indicator.OnItemSelectedListener
            public void onItemSelected(View selectItemView, int select, int preSelect) {
                ItemDataStatisticsActivity.this.itemDataStatisticsPresenter.getOrderData(select);
            }
        });
    }

    @Override // en.openvem.standardv2.ui.ItemDataStatisticsView
    public void setViewPager(int pos) {
        this.viewPager.setVisibility(pos);
    }

    @Override // en.openvem.standardv2.ui.ItemDataStatisticsView
    public void setIndicatorViewPagerData(List<DataStatisticsModel> layer_data, List<DataListModel> goods_data) throws Resources.NotFoundException {
        if (this.myDataStatisticsPagerAdapter != null) {
            this.myDataStatisticsPagerAdapter = null;
        }
        MyDataStatisticsPagerAdapter myDataStatisticsPagerAdapter = new MyDataStatisticsPagerAdapter(this, layer_data, goods_data);
        this.myDataStatisticsPagerAdapter = myDataStatisticsPagerAdapter;
        this.indicatorViewPager.setAdapter(myDataStatisticsPagerAdapter);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_data_statistics_exit /* 2131296782 */:
                finish();
                break;
        }
    }
}
