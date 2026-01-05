package en.openvem.standardv2.module.main.activity_initialization;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.model.InstallModel;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class DeviceInitializationTwoActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();

    @BindView(R.id.device_initialization_machine_test)
    TextView device_initialization_machine_test;

    @BindView(R.id.device_initialization_code_number)
    TextView tv_production_wizard_step3_code_number;

    @BindView(R.id.device_initialization_date)
    TextView tv_production_wizard_step3_date;

    @BindView(R.id.device_initialization_machine_name)
    TextView tv_production_wizard_step3_machine_name;

    @BindView(R.id.device_initialization_machine_no)
    TextView tv_production_wizard_step3_machine_no;

    @BindView(R.id.device_initialization_model)
    TextView tv_production_wizard_step3_model;

    @BindView(R.id.device_initialization_tem_status)
    TextView tv_production_wizard_step3_tem_status;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_initialization_two);
        ButterKnife.bind(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        getMachineData();
        Log.i(this.TAG, "onCreate");
    }

    public void getMachineData() {
        DataSql dataSql = new DataSql(this);
        List<InstallModel> data = dataSql.get_Install_Data();
        int is_tem = data.get(0).getTem();
        if (is_tem == 1) {
            this.tv_production_wizard_step3_tem_status.setText(getResources().getString(R.string.refrigeration_status, "started"));
        } else {
            this.tv_production_wizard_step3_tem_status.setText(getResources().getString(R.string.refrigeration_status, "closed"));
        }
        data.get(0).getHum();
        this.tv_production_wizard_step3_date.setText(getResources().getString(R.string.produce_date, data.get(0).getProduction_time()));
        this.tv_production_wizard_step3_machine_name.setText(getResources().getString(R.string.produce_machine_name, data.get(0).getMachine_name()));
        this.tv_production_wizard_step3_machine_no.setText(getResources().getString(R.string.produce_machine_no, data.get(0).getMachine_no()));
        this.tv_production_wizard_step3_code_number.setText(getResources().getString(R.string.produce_code_number, Integer.valueOf(data.get(0).getFloor_num())));
        this.tv_production_wizard_step3_model.setText(getResources().getString(R.string.produce_model, SystemData.drive_code));
        dataSql.Close();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
    }

    public void initView() {
        this.device_initialization_machine_test.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.device_initialization_machine_test /* 2131296487 */:
                Intent intentDeviceInitialization = new Intent(this, (Class<?>) DeviceInitializationThreeActivity.class);
                startActivity(intentDeviceInitialization);
                break;
        }
    }
}
