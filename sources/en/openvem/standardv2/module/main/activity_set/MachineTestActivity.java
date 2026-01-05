package en.openvem.standardv2.module.main.activity_set;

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
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.MachineTestPresenter;
import en.openvem.standardv2.ui.MachineTestView;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class MachineTestActivity extends AppCompatActivity implements View.OnClickListener, MachineTestView {
    private String TAG = getClass().getSimpleName();
    boolean isDianji = false;

    @BindView(R.id.item_machine_test_exit)
    LinearLayout item_machine_test_exit;
    private MachineTestCodeAdapter machineTestCodeAdapter;
    private MachineTestCodeLayerAdapter machineTestCodeLayerAdapter;
    private MachineTestPresenter machineTestPresenter;

    @BindView(R.id.machine_test_add)
    ImageView machine_test_add;

    @BindView(R.id.machine_test_code_data)
    ListView machine_test_code_data;

    @BindView(R.id.machine_test_layer)
    ListView machine_test_layer;

    @BindView(R.id.machine_test_one_key)
    TextView machine_test_one_key;

    @BindView(R.id.machine_test_reduce)
    ImageView machine_test_reduce;

    @BindView(R.id.machine_test_stop)
    TextView machine_test_stop;

    @BindView(R.id.machine_test_time)
    TextView machine_test_time;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_machine_test);
        ButterKnife.bind(this);
        this.machineTestPresenter = new MachineTestPresenter(this, this);
        initView();
        this.machineTestPresenter.getGoodCode(1);
        this.machineTestPresenter.setMotorTestCallBack(true);
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        this.machineTestPresenter.setMotorTestCallBack(false);
        this.machineTestPresenter.stopMotorTest();
        this.machineTestPresenter.clearData();
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        super.onDestroy();
    }

    public void initView() {
        this.item_machine_test_exit.setOnClickListener(this);
        this.machine_test_stop.setOnClickListener(this);
        this.machine_test_add.setOnClickListener(this);
        this.machine_test_reduce.setOnClickListener(this);
        this.machine_test_one_key.setOnClickListener(this);
        ScrollIndicatorView fixedIndicatorView = (ScrollIndicatorView) findViewById(R.id.item_machine_code_select);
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
        indicator.setOnIndicatorItemClickListener(new Indicator.OnIndicatorItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.MachineTestActivity.1
            @Override // com.shizhefei.view.indicator.Indicator.OnIndicatorItemClickListener
            public boolean onItemClick(View clickItemView, int position) {
                if (MachineTestActivity.this.isDianji) {
                    return false;
                }
                MachineTestActivity.this.isDianji = true;
                MachineTestActivity.this.machine_test_code_data.setVisibility(8);
                MachineTestActivity.this.machine_test_layer.setVisibility(8);
                for (int i = 0; i < data.size(); i++) {
                    if (i == position) {
                        ((ReplenishmentModel) data.get(i)).setClick(true);
                    } else {
                        ((ReplenishmentModel) data.get(i)).setClick(false);
                    }
                }
                int i2 = position + 1;
                Log.e(MachineTestActivity.this.TAG, "点击的位置:" + i2);
                new Thread(new RunnableC00231(i2)).start();
                myAdapter.notifyDataSetChanged();
                return false;
            }

            /* renamed from: en.openvem.standardv2.module.main.activity_set.MachineTestActivity$1$1, reason: invalid class name and collision with other inner class name */
            class RunnableC00231 implements Runnable {
                final /* synthetic */ int val$p;

                RunnableC00231(final int val$p) {
                    this.val$p = val$p;
                }

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MachineTestActivity.this.machineTestPresenter.getGoodCode(this.val$p);
                    } finally {
                        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_set.-$$Lambda$MachineTestActivity$1$1$rYG-9WMcQOu7zcGf7Rq0xEAvrj4
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$run$0$MachineTestActivity$1$1();
                            }
                        });
                    }
                }

                public /* synthetic */ void lambda$run$0$MachineTestActivity$1$1() {
                    MachineTestActivity.this.isDianji = false;
                }
            }
        });
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_machine_test_exit /* 2131296800 */:
                finish();
                break;
            case R.id.machine_test_add /* 2131297069 */:
                this.machineTestPresenter.codeTimeAdd();
                break;
            case R.id.machine_test_one_key /* 2131297075 */:
                this.machineTestPresenter.onKeyClick();
                break;
            case R.id.machine_test_reduce /* 2131297076 */:
                this.machineTestPresenter.codeTimeSub();
                break;
            case R.id.machine_test_stop /* 2131297077 */:
                this.machineTestPresenter.stopMotorTest();
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.MachineTestView
    public void setMachineCodeData(List<LayerCodeDataModel> data) {
        if (this.machineTestCodeAdapter != null) {
            this.machineTestCodeAdapter = null;
        }
        if (this.machineTestCodeLayerAdapter != null) {
            this.machineTestCodeLayerAdapter = null;
        }
        MachineTestCodeAdapter machineTestCodeAdapter = new MachineTestCodeAdapter(this, data);
        this.machineTestCodeAdapter = machineTestCodeAdapter;
        this.machine_test_code_data.setAdapter((ListAdapter) machineTestCodeAdapter);
        MachineTestCodeLayerAdapter machineTestCodeLayerAdapter = new MachineTestCodeLayerAdapter(this, data);
        this.machineTestCodeLayerAdapter = machineTestCodeLayerAdapter;
        this.machine_test_layer.setAdapter((ListAdapter) machineTestCodeLayerAdapter);
        setHeight(data);
        this.machine_test_layer.setVisibility(0);
        this.machine_test_code_data.setVisibility(0);
    }

    public void startTimer(String code) {
        this.machineTestPresenter.startTimer(code);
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
