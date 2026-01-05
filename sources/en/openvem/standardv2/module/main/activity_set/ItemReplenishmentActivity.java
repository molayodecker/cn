package en.openvem.standardv2.module.main.activity_set;

import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.IndicatorViewPager;
import com.shizhefei.view.indicator.ScrollIndicatorView;
import com.shizhefei.view.indicator.transition.OnTransitionTextListener;
import en.openvem.standardv2.model.LayerDataModel;
import en.openvem.standardv2.model.ReplenishmentModel;
import en.openvem.standardv2.module.CallBack.ReishmentCallBack;
import en.openvem.standardv2.module.adapter.MyAdapter;
import en.openvem.standardv2.module.adapter.MyIndicatorViewPagerAdapter;
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.dialog.RebootDialog;
import en.openvem.standardv2.module.interfase.ReishmentInterfase;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.ItemReplenishmentPresenter;
import en.openvem.standardv2.ui.ItemReplenishmentView;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemReplenishmentActivity extends AppCompatActivity implements ReishmentInterfase, View.OnClickListener, ItemReplenishmentView {
    private String TAG = getClass().getSimpleName();

    @BindView(R.id.ark_one_key)
    TextView ark_one_key;
    private IndicatorViewPager indicatorViewPager;
    public ItemReplenishmentPresenter itemReplenishmentPresenter;

    @BindView(R.id.item_replenishment_app_exit)
    LinearLayout item_replenishment_app_exit;

    @BindView(R.id.layer_one_key)
    TextView layer_one_key;
    private LoadingDialog loadingDialog;
    private MyIndicatorViewPagerAdapter myIndicatorViewPagerAdapter;
    private RebootDialog rebootDialog;

    @BindView(R.id.replenishment_sure)
    TextView replenishment_sure;

    @BindView(R.id.item_replenishment_layer_select)
    ScrollIndicatorView scrollIndicatorView;

    @BindView(R.id.moretab_viewPager)
    ViewPager viewPager;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) throws Resources.NotFoundException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_replenishment);
        ButterKnife.bind(this);
        initView();
        this.itemReplenishmentPresenter.setViewPagerData(1);
        ReishmentCallBack.setCallBack(this);
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        this.itemReplenishmentPresenter.clear();
        RebootDialog rebootDialog = this.rebootDialog;
        if (rebootDialog != null) {
            rebootDialog.dismiss();
            this.rebootDialog = null;
        }
        ReishmentCallBack.setCallBack(null);
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        super.onDestroy();
    }

    public void initView() throws Resources.NotFoundException {
        this.itemReplenishmentPresenter = new ItemReplenishmentPresenter(this, this);
        this.item_replenishment_app_exit.setOnClickListener(this);
        this.layer_one_key.setOnClickListener(this);
        this.replenishment_sure.setOnClickListener(this);
        this.ark_one_key.setOnClickListener(this);
        ScrollIndicatorView fixedIndicatorView = (ScrollIndicatorView) findViewById(R.id.item_replenishment_code_select);
        set(fixedIndicatorView);
        float selectSize = 1.3f * 12.0f;
        this.scrollIndicatorView.setOnTransitionListener(new OnTransitionTextListener().setColor(-1, Color.parseColor("#666666")).setSize(selectSize, 12.0f));
        this.viewPager.setOffscreenPageLimit(2);
        this.indicatorViewPager = new IndicatorViewPager(this.scrollIndicatorView, this.viewPager);
    }

    private void set(Indicator indicator) {
        final List<ReplenishmentModel> data = new ArrayList<>();
        ReplenishmentModel replenishmentModel = new ReplenishmentModel();
        replenishmentModel.setName("A");
        replenishmentModel.setClick(true);
        replenishmentModel.setBox_id(1);
        data.add(replenishmentModel);
        ReplenishmentModel replenishmentModel2 = new ReplenishmentModel();
        replenishmentModel2.setName("B");
        replenishmentModel2.setClick(false);
        replenishmentModel2.setBox_id(2);
        data.add(replenishmentModel2);
        ReplenishmentModel replenishmentModel3 = new ReplenishmentModel();
        replenishmentModel3.setName("C");
        replenishmentModel3.setClick(false);
        replenishmentModel3.setBox_id(3);
        data.add(replenishmentModel3);
        ReplenishmentModel replenishmentModel4 = new ReplenishmentModel();
        replenishmentModel4.setName("D");
        replenishmentModel4.setClick(false);
        replenishmentModel4.setBox_id(4);
        data.add(replenishmentModel4);
        ReplenishmentModel replenishmentModel5 = new ReplenishmentModel();
        replenishmentModel5.setName("E");
        replenishmentModel5.setBox_id(5);
        replenishmentModel5.setClick(false);
        data.add(replenishmentModel5);
        final MyAdapter myAdapter = new MyAdapter(this, data);
        indicator.setAdapter(myAdapter);
        float f = 1.2f * 13.0f;
        indicator.setOnIndicatorItemClickListener(new Indicator.OnIndicatorItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemReplenishmentActivity.1
            @Override // com.shizhefei.view.indicator.Indicator.OnIndicatorItemClickListener
            public boolean onItemClick(View clickItemView, int position) {
                for (int i = 0; i < data.size(); i++) {
                    if (i == position) {
                        ((ReplenishmentModel) data.get(i)).setClick(true);
                        int boxId = ((ReplenishmentModel) data.get(i)).getBox_id();
                        ItemReplenishmentActivity.this.itemReplenishmentPresenter.setViewPagerData(boxId);
                    } else {
                        ((ReplenishmentModel) data.get(i)).setClick(false);
                    }
                }
                myAdapter.notifyDataSetChanged();
                return false;
            }
        });
    }

    @Override // en.openvem.standardv2.ui.ItemReplenishmentView
    public int getSelect() {
        ScrollIndicatorView scrollIndicatorView = this.scrollIndicatorView;
        if (scrollIndicatorView != null) {
            return scrollIndicatorView.getCurrentItem();
        }
        return -1;
    }

    @Override // en.openvem.standardv2.ui.ItemReplenishmentView
    public void setIndicatorViewPagerData(List<LayerDataModel> layer_data) throws Resources.NotFoundException {
        if (this.myIndicatorViewPagerAdapter != null) {
            this.myIndicatorViewPagerAdapter = null;
        }
        MyIndicatorViewPagerAdapter myIndicatorViewPagerAdapter = new MyIndicatorViewPagerAdapter(this, layer_data);
        this.myIndicatorViewPagerAdapter = myIndicatorViewPagerAdapter;
        this.indicatorViewPager.setAdapter(myIndicatorViewPagerAdapter);
    }

    @Override // en.openvem.standardv2.ui.ItemReplenishmentView
    public void showDataView() {
        this.viewPager.setVisibility(0);
        this.scrollIndicatorView.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.ItemReplenishmentView
    public void hideDataView() {
        this.viewPager.setVisibility(8);
        this.scrollIndicatorView.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.ItemReplenishmentView
    public void notifyChanged() {
        MyIndicatorViewPagerAdapter myIndicatorViewPagerAdapter = this.myIndicatorViewPagerAdapter;
        if (myIndicatorViewPagerAdapter != null) {
            myIndicatorViewPagerAdapter.notifyDataSetChanged();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.ark_one_key /* 2131296360 */:
                showRebootDialog("Make sure the whole container is filled", 4);
                break;
            case R.id.item_replenishment_app_exit /* 2131296818 */:
                Log.e(this.TAG, "item_replenishment_app_exit");
                finish();
                break;
            case R.id.layer_one_key /* 2131297015 */:
                showRebootDialog("Make sure the whole layer is filled", 5);
                break;
            case R.id.replenishment_sure /* 2131297256 */:
                showRebootDialog("Confirm the replenishment", 6);
                break;
        }
    }

    @Override // en.openvem.standardv2.module.interfase.ReishmentInterfase
    public void notice() {
        this.itemReplenishmentPresenter.notice();
    }

    @Override // en.openvem.standardv2.ui.ItemReplenishmentView
    public void showDialogLoading(String text) {
        if (this.loadingDialog == null) {
            LoadingDialog loadingDialog = new LoadingDialog(this);
            this.loadingDialog = loadingDialog;
            loadingDialog.setCancelable(false);
        }
        this.loadingDialog.setText(text);
        if (!this.loadingDialog.isShowing()) {
            this.loadingDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.ItemReplenishmentView
    public void dismissDialogLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null) {
            loadingDialog.dismiss();
            this.loadingDialog = null;
        }
    }

    public void showRebootDialog(String msg, int style) {
        RebootDialog rebootDialog = this.rebootDialog;
        if (rebootDialog != null) {
            rebootDialog.dismiss();
            this.rebootDialog = null;
        }
        RebootDialog rebootDialog2 = new RebootDialog(this, style);
        this.rebootDialog = rebootDialog2;
        rebootDialog2.setCancelable(false);
        this.rebootDialog.show();
        this.rebootDialog.setReboot_msg(msg);
    }
}
