package en.openvem.standardv2.module.main.activity_initialization;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.MachineTestPresenter;
import en.openvem.standardv2.ui.MachineTestView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class DeviceInitializationThreeActivity extends AppCompatActivity implements View.OnClickListener, MachineTestView {

    @BindView(R.id.device_initialization_exit)
    LinearLayout device_initialization_exit;

    @BindView(R.id.device_initialization_skip)
    TextView device_initialization_skip;
    public LoadingDialog loadingDialog;
    private MachineTestCodeAdapter machineTestCodeAdapter;
    private MachineTestPresenter machineTestPresenter;

    @BindView(R.id.device_initialization_data)
    ListView machine_test_code_data;

    @BindView(R.id.device_initialization_layer)
    ListView machine_test_layer;

    @BindView(R.id.device_initialization_time)
    TextView machine_test_time;

    @BindView(R.id.device_initialization_add)
    ImageView production_wizard_step2_add;

    @BindView(R.id.device_initialization_test_one_key)
    TextView production_wizard_step2_one_key;

    @BindView(R.id.device_initialization_reduce)
    ImageView production_wizard_step2_reduce;

    @BindView(R.id.device_initialization_stop)
    TextView production_wizard_step2_stop;
    private String TAG = getClass().getSimpleName();
    boolean isDianji = false;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_initialization_three);
        ButterKnife.bind(this);
        this.machineTestPresenter = new MachineTestPresenter(this, this);
        initView();
        this.machineTestPresenter.getGoodCode(1);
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
        this.device_initialization_exit.setOnClickListener(this);
        this.device_initialization_skip.setOnClickListener(this);
        this.production_wizard_step2_add.setOnClickListener(this);
        this.production_wizard_step2_reduce.setOnClickListener(this);
        this.production_wizard_step2_one_key.setOnClickListener(this);
        this.production_wizard_step2_stop.setOnClickListener(this);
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
        indicator.setOnIndicatorItemClickListener(new Indicator.OnIndicatorItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_initialization.DeviceInitializationThreeActivity.1
            @Override // com.shizhefei.view.indicator.Indicator.OnIndicatorItemClickListener
            public boolean onItemClick(View clickItemView, int position) {
                if (DeviceInitializationThreeActivity.this.isDianji) {
                    return false;
                }
                DeviceInitializationThreeActivity.this.isDianji = true;
                for (int i = 0; i < data.size(); i++) {
                    if (i == position) {
                        ((ReplenishmentModel) data.get(i)).setClick(true);
                    } else {
                        ((ReplenishmentModel) data.get(i)).setClick(false);
                    }
                }
                int i2 = position + 1;
                Log.e(DeviceInitializationThreeActivity.this.TAG, "点击的位置:" + i2);
                new Thread(new RunnableC00201(i2)).start();
                myAdapter.notifyDataSetChanged();
                return false;
            }

            /* renamed from: en.openvem.standardv2.module.main.activity_initialization.DeviceInitializationThreeActivity$1$1, reason: invalid class name and collision with other inner class name */
            class RunnableC00201 implements Runnable {
                final /* synthetic */ int val$p;

                RunnableC00201(final int val$p) {
                    this.val$p = val$p;
                }

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        DeviceInitializationThreeActivity.this.machineTestPresenter.getGoodCode(this.val$p);
                    } finally {
                        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_initialization.-$$Lambda$DeviceInitializationThreeActivity$1$1$V9_GUEdHI4tMT9ZWJ7_pCcXDKOs
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$run$0$DeviceInitializationThreeActivity$1$1();
                            }
                        });
                    }
                }

                public /* synthetic */ void lambda$run$0$DeviceInitializationThreeActivity$1$1() {
                    DeviceInitializationThreeActivity.this.isDianji = false;
                }
            }
        });
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.device_initialization_add /* 2131296474 */:
                this.machineTestPresenter.codeTimeAdd();
                break;
            case R.id.device_initialization_exit /* 2131296483 */:
                finish();
                break;
            case R.id.device_initialization_reduce /* 2131296491 */:
                this.machineTestPresenter.codeTimeSub();
                break;
            case R.id.device_initialization_skip /* 2131296494 */:
                Intent intentDeviceInitialization = new Intent(this, (Class<?>) DeviceInitializationFourActivity.class);
                startActivity(intentDeviceInitialization);
                break;
            case R.id.device_initialization_stop /* 2131296495 */:
                this.machineTestPresenter.stopMotorTest();
                break;
            case R.id.device_initialization_test_one_key /* 2131296498 */:
                this.machineTestPresenter.onKeyClick();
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
