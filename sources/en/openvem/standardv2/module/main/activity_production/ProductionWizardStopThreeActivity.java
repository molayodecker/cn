package en.openvem.standardv2.module.main.activity_production;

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
import en.openvem.standardv2.module.main.activity_initialization.DeviceInitializationActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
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
public class ProductionWizardStopThreeActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();

    @BindView(R.id.production_wizard_step3_retest)
    TextView production_wizard_step3_retest;

    @BindView(R.id.production_wizard_step3_shipment_confirm)
    TextView production_wizard_step3_shipment_confirm;

    @BindView(R.id.tv_production_wizard_step3_code_number)
    TextView tv_production_wizard_step3_code_number;

    @BindView(R.id.tv_production_wizard_step3_date)
    TextView tv_production_wizard_step3_date;

    @BindView(R.id.tv_production_wizard_step3_hum_status)
    TextView tv_production_wizard_step3_hum_status;

    @BindView(R.id.tv_production_wizard_step3_machine_name)
    TextView tv_production_wizard_step3_machine_name;

    @BindView(R.id.tv_production_wizard_step3_machine_no)
    TextView tv_production_wizard_step3_machine_no;

    @BindView(R.id.tv_production_wizard_step3_model)
    TextView tv_production_wizard_step3_model;

    @BindView(R.id.tv_production_wizard_step3_tem_status)
    TextView tv_production_wizard_step3_tem_status;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_production_wizard_stop_three);
        ButterKnife.bind(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        getMachineData();
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
    }

    public void initView() {
        this.production_wizard_step3_retest.setOnClickListener(this);
        this.production_wizard_step3_shipment_confirm.setOnClickListener(this);
    }

    public void getMachineData() {
        DataSql dataSql = new DataSql(this);
        List<InstallModel> data = dataSql.get_Install_Data();
        int is_tem = data.get(0).getTem();
        if (is_tem == 1) {
            this.tv_production_wizard_step3_tem_status.setText(getResources().getString(R.string.produce_tem_status, "opened"));
        } else {
            this.tv_production_wizard_step3_tem_status.setText(getResources().getString(R.string.produce_tem_status, "closed"));
        }
        int is_hum = data.get(0).getHum();
        if (is_hum == 1) {
            this.tv_production_wizard_step3_hum_status.setText(getResources().getString(R.string.produce_hum_status, "opened"));
        } else {
            this.tv_production_wizard_step3_hum_status.setText(getResources().getString(R.string.produce_hum_status, "clsosed"));
        }
        this.tv_production_wizard_step3_date.setText(getResources().getString(R.string.produce_date, data.get(0).getProduction_time()));
        this.tv_production_wizard_step3_machine_name.setText(getResources().getString(R.string.produce_machine_name, data.get(0).getMachine_name()));
        this.tv_production_wizard_step3_machine_no.setText(getResources().getString(R.string.produce_machine_no, data.get(0).getMachine_no()));
        this.tv_production_wizard_step3_code_number.setText(getResources().getString(R.string.produce_code_number, Integer.valueOf(data.get(0).getFloor_num())));
        this.tv_production_wizard_step3_model.setText(getResources().getString(R.string.produce_model, SystemData.drive_code));
        dataSql.Close();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws JSONException {
        switch (view.getId()) {
            case R.id.production_wizard_step3_retest /* 2131297207 */:
                finish();
                break;
            case R.id.production_wizard_step3_shipment_confirm /* 2131297208 */:
                inStall_Sure();
                break;
        }
    }

    public void inStall_Sure() throws JSONException {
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
        Log.i(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.INSTALL_SURE, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_production.ProductionWizardStopThreeActivity.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ProductionWizardStopThreeActivity.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        String qrcode_url = jsonObject.getJSONObject("data").getString("qrcode_url");
                        MyApplication.getInstance().exit();
                        Intent intent = new Intent(ProductionWizardStopThreeActivity.this, (Class<?>) DeviceInitializationActivity.class);
                        ContentValues values = new ContentValues();
                        values.put(InstallData.INSTALLSTATUS, (Integer) 2);
                        values.put(InstallData.INSTALL_URL, qrcode_url);
                        int status = SqlUtil.getInstance().sql_Install_Status_Update(ProductionWizardStopThreeActivity.this, values);
                        if (status != 0) {
                            ProductionWizardStopThreeActivity.this.startActivity(intent);
                        } else {
                            ToastUtil.showToast(ProductionWizardStopThreeActivity.this, "Installation failed, please check local SQL");
                        }
                        return;
                    }
                    ToastUtil.showToast(ProductionWizardStopThreeActivity.this, msg);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(ProductionWizardStopThreeActivity.this, "network timeout");
            }
        });
    }
}
