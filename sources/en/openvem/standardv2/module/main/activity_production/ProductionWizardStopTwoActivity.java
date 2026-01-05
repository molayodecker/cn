package en.openvem.standardv2.module.main.activity_production;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.ScrollIndicatorView;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.model.LayerCodeDataModel;
import en.openvem.standardv2.model.ReplenishmentModel;
import en.openvem.standardv2.module.adapter.MachineTestCodeAdapter;
import en.openvem.standardv2.module.adapter.MachineTestCodeLayerAdapter;
import en.openvem.standardv2.module.adapter.MyAdapter;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.MachineTestPresenter;
import en.openvem.standardv2.ui.MachineTestView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class ProductionWizardStopTwoActivity extends AppCompatActivity implements View.OnClickListener, MachineTestView {
    private String TAG = getClass().getSimpleName();
    boolean isDianji = false;
    private MachineTestCodeAdapter machineTestCodeAdapter;
    private MachineTestPresenter machineTestPresenter;

    @BindView(R.id.production_wizard_step2_data)
    ListView machine_test_code_data;

    @BindView(R.id.production_wizard_step2_layer)
    ListView machine_test_layer;

    @BindView(R.id.production_wizard_step2_time)
    TextView machine_test_time;

    @BindView(R.id.production_wizard_step2_add)
    ImageView production_wizard_step2_add;

    @BindView(R.id.production_wizard_step2_one_key)
    TextView production_wizard_step2_one_key;

    @BindView(R.id.production_wizard_step2_reduce)
    ImageView production_wizard_step2_reduce;

    @BindView(R.id.production_wizard_step2_skip)
    TextView production_wizard_step2_skip;

    @BindView(R.id.production_wizard_step2_stop)
    TextView production_wizard_step2_stop;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_production_wizard_stop_two);
        ButterKnife.bind(this);
        this.machineTestPresenter = new MachineTestPresenter(this, this);
        initView();
        this.machineTestPresenter.getGoodsData();
        this.machineTestPresenter.setShowBoxGoods(1);
        this.machineTestPresenter.setMotorTestCallBack(true);
        MyApplication.getInstance().addActivity(this);
        CommandSendUtil.openSerial();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        Log.i(this.TAG, "onPause");
        this.machineTestPresenter.stopMotorTest();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        this.machineTestPresenter.setMotorTestCallBack(false);
        this.machineTestPresenter.stopMotorTest();
        this.machineTestPresenter.clearData();
        Log.i(this.TAG, "onDestroy");
        MyApplication.getInstance().removeActivity(this);
        super.onDestroy();
    }

    public void initView() {
        this.production_wizard_step2_skip.setOnClickListener(this);
        this.production_wizard_step2_stop.setOnClickListener(this);
        this.production_wizard_step2_one_key.setOnClickListener(this);
        this.production_wizard_step2_reduce.setOnClickListener(this);
        this.production_wizard_step2_add.setOnClickListener(this);
        ScrollIndicatorView fixedIndicatorView = (ScrollIndicatorView) findViewById(R.id.production_code_select);
        set(fixedIndicatorView);
    }

    private void set(Indicator indicator) {
        final List<ReplenishmentModel> data = new ArrayList<>();
        ReplenishmentModel replenishmentModel = new ReplenishmentModel();
        replenishmentModel.setName("A");
        replenishmentModel.setClick(true);
        data.add(replenishmentModel);
        ReplenishmentModel replenishmentModel2 = new ReplenishmentModel();
        replenishmentModel2.setName("B");
        replenishmentModel2.setClick(false);
        data.add(replenishmentModel2);
        ReplenishmentModel replenishmentModel3 = new ReplenishmentModel();
        replenishmentModel3.setName("C");
        replenishmentModel3.setClick(false);
        data.add(replenishmentModel3);
        ReplenishmentModel replenishmentModel4 = new ReplenishmentModel();
        replenishmentModel4.setName("D");
        replenishmentModel4.setClick(false);
        data.add(replenishmentModel4);
        ReplenishmentModel replenishmentModel5 = new ReplenishmentModel();
        replenishmentModel5.setName("E");
        replenishmentModel5.setClick(false);
        data.add(replenishmentModel5);
        final MyAdapter myAdapter = new MyAdapter(this, data);
        indicator.setAdapter(myAdapter);
        this.isDianji = false;
        indicator.setOnIndicatorItemClickListener(new Indicator.OnIndicatorItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_production.ProductionWizardStopTwoActivity.1
            @Override // com.shizhefei.view.indicator.Indicator.OnIndicatorItemClickListener
            public boolean onItemClick(View clickItemView, int position) {
                if (ProductionWizardStopTwoActivity.this.isDianji) {
                    return false;
                }
                ProductionWizardStopTwoActivity.this.isDianji = true;
                for (int i = 0; i < data.size(); i++) {
                    if (i == position) {
                        ((ReplenishmentModel) data.get(i)).setClick(true);
                    } else {
                        ((ReplenishmentModel) data.get(i)).setClick(false);
                    }
                }
                int i2 = position + 1;
                Log.e(ProductionWizardStopTwoActivity.this.TAG, "点击的位置:" + i2);
                new Thread(new RunnableC00221(i2)).start();
                myAdapter.notifyDataSetChanged();
                return false;
            }

            /* renamed from: en.openvem.standardv2.module.main.activity_production.ProductionWizardStopTwoActivity$1$1, reason: invalid class name and collision with other inner class name */
            class RunnableC00221 implements Runnable {
                final /* synthetic */ int val$p;

                RunnableC00221(final int val$p) {
                    this.val$p = val$p;
                }

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ProductionWizardStopTwoActivity.this.machineTestPresenter.getGoodCode(this.val$p);
                    } finally {
                        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_production.-$$Lambda$ProductionWizardStopTwoActivity$1$1$X6ECzBx1aQGTA0AVKyTAB-p4IQk
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$run$0$ProductionWizardStopTwoActivity$1$1();
                            }
                        });
                    }
                }

                public /* synthetic */ void lambda$run$0$ProductionWizardStopTwoActivity$1$1() {
                    ProductionWizardStopTwoActivity.this.isDianji = false;
                }
            }
        });
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.production_wizard_step2_add /* 2131297193 */:
                this.machineTestPresenter.codeTimeAdd();
                break;
            case R.id.production_wizard_step2_one_key /* 2131297197 */:
                this.machineTestPresenter.onKeyClick();
                break;
            case R.id.production_wizard_step2_reduce /* 2131297198 */:
                this.machineTestPresenter.codeTimeSub();
                break;
            case R.id.production_wizard_step2_skip /* 2131297201 */:
                Intent intentProductionTwo = new Intent(this, (Class<?>) ProductionWizardStopThreeActivity.class);
                startActivity(intentProductionTwo);
                break;
            case R.id.production_wizard_step2_stop /* 2131297202 */:
                this.machineTestPresenter.stopMotorTest();
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.MachineTestView
    public void notifyDataSetChanged() {
        MachineTestCodeAdapter machineTestCodeAdapter = this.machineTestCodeAdapter;
        if (machineTestCodeAdapter != null) {
            machineTestCodeAdapter.notifyDataSetChanged();
        }
    }

    @Override // en.openvem.standardv2.ui.MachineTestView
    public void setMachineTestTime(String msg) {
        this.machine_test_time.setText(msg);
    }

    @Override // en.openvem.standardv2.ui.MachineTestView
    public void setMachineCodeData(List<LayerCodeDataModel> data) {
        MachineTestCodeAdapter machineTestCodeAdapter = new MachineTestCodeAdapter(this, data);
        this.machineTestCodeAdapter = machineTestCodeAdapter;
        this.machine_test_code_data.setAdapter((ListAdapter) machineTestCodeAdapter);
        this.machine_test_layer.setAdapter((ListAdapter) new MachineTestCodeLayerAdapter(this, data));
        setHeight(data);
    }

    public void startTimer(String code) {
        this.machineTestPresenter.startTimer(code);
    }

    public void setHeight(List<LayerCodeDataModel> data) {
        Display display = getWindowManager().getDefaultDisplay();
        int height = display.getWidth();
        ViewGroup.LayoutParams params = this.machine_test_code_data.getLayoutParams();
        int w = this.machine_test_code_data.getWidth();
        int h = (height / R2.attr.passwordToggleEnabled) * 100 * data.size();
        if (getResources().getConfiguration().orientation == 2) {
            h = this.machine_test_code_data.getHeight();
        }
        params.width = w;
        params.height = h;
        ViewGroup.LayoutParams params_layer = this.machine_test_layer.getLayoutParams();
        params_layer.height = h;
    }
}
