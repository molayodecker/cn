package en.openvem.standardv2.module.main.activity_initialization;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.model.InstallModel;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.presenter.DeviceInitializationPresenter;
import en.openvem.standardv2.ui.DeviceInitializationView;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;

/* loaded from: classes3.dex */
public class DeviceInitializationActivity extends AppCompatActivity implements View.OnClickListener, DeviceInitializationView {
    private String TAG = getClass().getSimpleName();
    private DeviceInitializationPresenter deviceInitializationPresenter;

    @BindView(R.id.device_initialization_qrcode)
    ImageView device_initialization_qrcode;

    @BindView(R.id.reboot)
    TextView reboot;

    @BindView(R.id.shut_down)
    TextView shut_down;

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
    protected void onCreate(Bundle savedInstanceState) throws UnsupportedEncodingException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_initialization);
        ButterKnife.bind(this);
        this.deviceInitializationPresenter = new DeviceInitializationPresenter(this, this);
        initView();
        MyApplication.getInstance().addActivity(this);
        getMachineData();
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
        this.deviceInitializationPresenter.clear();
        Log.i(this.TAG, "onDestroy");
        MyApplication.getInstance().removeActivity(this);
    }

    public void initView() throws UnsupportedEncodingException {
        this.reboot.setOnClickListener(this);
        this.shut_down.setOnClickListener(this);
        this.device_initialization_qrcode.setVisibility(8);
        DataSql dataSql = new DataSql(this);
        List<InstallModel> data = dataSql.get_Install_Data();
        String qrcode_url = data.get(0).getInstall_url();
        dataSql.Close();
        data.clear();
        this.deviceInitializationPresenter.showBit(qrcode_url);
    }

    @Override // en.openvem.standardv2.ui.DeviceInitializationView
    public void initBit(Bitmap bitmap) {
        this.device_initialization_qrcode.setImageBitmap(bitmap);
        this.device_initialization_qrcode.setVisibility(0);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws InterruptedException, IOException {
        switch (view.getId()) {
            case R.id.reboot /* 2131297247 */:
                try {
                    Log.v(this.TAG, "root Runtime->reboot");
                    Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c", "reboot "});
                    proc.waitFor();
                    break;
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            case R.id.shut_down /* 2131297324 */:
                try {
                    Log.v(this.TAG, "root Runtime->shutdown");
                    Process proc2 = Runtime.getRuntime().exec(new String[]{"su", "-c", "reboot -p"});
                    proc2.waitFor();
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
        }
    }

    @Override // en.openvem.standardv2.ui.DeviceInitializationView
    public void into_DeviceInitializationTwo() {
        Intent intentDeviceInitialization = new Intent(this, (Class<?>) DeviceInitializationTwoActivity.class);
        startActivity(intentDeviceInitialization);
        finish();
    }
}
