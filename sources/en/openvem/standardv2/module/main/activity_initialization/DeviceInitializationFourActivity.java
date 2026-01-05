package en.openvem.standardv2.module.main.activity_initialization;

import android.content.ContentValues;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.InstallModel;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.MD5Util;
import en.openvem.standardv2.utils.SqlUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class DeviceInitializationFourActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();

    @BindView(R.id.device_initialization_complete)
    TextView device_initialization_complete;

    @BindView(R.id.device_initialization_previous)
    TextView device_initialization_previous;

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
        setContentView(R.layout.activity_device_initialization_four);
        ButterKnife.bind(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        getMachineData();
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.i(this.TAG, "onDestroy");
        MyApplication.getInstance().removeActivity(this);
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

    public void initView() {
        this.device_initialization_previous.setOnClickListener(this);
        this.device_initialization_complete.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws JSONException {
        switch (view.getId()) {
            case R.id.device_initialization_complete /* 2131296477 */:
                install_Complete();
                break;
            case R.id.device_initialization_previous /* 2131296489 */:
                finish();
                break;
        }
    }

    public void install_Complete() throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("meid", ConfigUtil.clientId);
            boot.put(InstallData.MACHINENO, ConfigUtil.api_machine_no);
            String sign = MD5Util.getSign(boot);
            boot.put("sign", sign);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.d(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.INSTALL_COMPLETE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_initialization.DeviceInitializationFourActivity.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(DeviceInitializationFourActivity.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        ContentValues values = new ContentValues();
                        values.put(InstallData.INSTALLSTATUS, (Integer) 4);
                        int status = SqlUtil.getInstance().sql_Install_Status_Update(DeviceInitializationFourActivity.this, values);
                        if (status != 0) {
                            MyApplication.getInstance().exit();
                            Intent intent = new Intent(DeviceInitializationFourActivity.this, (Class<?>) WaimaoV3Activity.class);
                            DeviceInitializationFourActivity.this.startActivity(intent);
                        } else {
                            ToastUtil.showToast(DeviceInitializationFourActivity.this, "Installation failed,please check local SQL");
                        }
                        return;
                    }
                    ToastUtil.showToast(DeviceInitializationFourActivity.this, msg);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(DeviceInitializationFourActivity.this, "network timeout");
            }
        });
    }
}
