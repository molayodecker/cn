package en.openvem.standardv2.module.main.activity_production;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.sevenheaven.iosswitch.ShSwitchView;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.model.DriverTypeModel;
import en.openvem.standardv2.model.FloorTypeModel;
import en.openvem.standardv2.module.adapter.GvFloorTypeAdapter;
import en.openvem.standardv2.module.adapter.GvProductionDriverTypeAdapter;
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.presenter.ProductionWizardStepOnePresenter;
import en.openvem.standardv2.ui.ProductionWizardStepOneView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Map;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class ProductionWizardStepOneActivity extends AppCompatActivity implements View.OnClickListener, ProductionWizardStepOneView {
    private String TAG = getClass().getSimpleName();

    @BindView(R.id.gv_production_code_type)
    GridView gv_production_code_type;

    @BindView(R.id.gv_production_driver_error)
    TextView gv_production_driver_error;

    @BindView(R.id.gv_production_driver_type)
    GridView gv_production_driver_type;

    @BindView(R.id.install_confirm)
    TextView install_confirm;
    private LoadingDialog loadingDialog;
    private ProductionWizardStepOnePresenter productionWizardStepOnePresenter;

    @BindView(R.id.production_drop_shipment_switch_view)
    ShSwitchView production_drop_shipment_switch_view;

    @BindView(R.id.production_hum_switch_view)
    ShSwitchView production_hum_switch_view;

    @BindView(R.id.production_tem_switch_view)
    ShSwitchView production_tem_switch_view;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(this.TAG, "onCreate");
        setContentView(R.layout.activity_production_wizard_step_one);
        ButterKnife.bind(this);
        this.productionWizardStepOnePresenter = new ProductionWizardStepOnePresenter(this, this);
        initView();
        this.productionWizardStepOnePresenter.getTemplateData();
        MyApplication.getInstance().addActivity(this);
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public int saveSql(ContentValues values) {
        DataSql dataSql = new DataSql(this);
        int status = dataSql.into_Install_Data(values);
        dataSql.Close();
        return status;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        this.productionWizardStepOnePresenter.clear();
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
    }

    public void initView() {
        this.install_confirm.setOnClickListener(this);
        DataSql dataSql = new DataSql(this);
        List<Map<String, Object>> systemDataSqldata = dataSql.get_System_Data();
        ((Integer) systemDataSqldata.get(0).get(SystemData.IS_TEM)).intValue();
        int is_shipment = ((Integer) systemDataSqldata.get(0).get(SystemData.IS_SHIPMENT)).intValue();
        SystemData.is_shipment = is_shipment;
        dataSql.Close();
        systemDataSqldata.clear();
        boolean isOn = false;
        if (is_shipment == 1) {
            isOn = true;
        }
        this.production_drop_shipment_switch_view.setOn(isOn);
        this.production_tem_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_production.ProductionWizardStepOneActivity.1
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ProductionWizardStepOneActivity.this.productionWizardStepOnePresenter.setTemStatus(isOn2);
            }
        });
        this.production_hum_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_production.ProductionWizardStepOneActivity.2
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ProductionWizardStepOneActivity.this.productionWizardStepOnePresenter.setHumStatus(isOn2);
            }
        });
        this.production_drop_shipment_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_production.ProductionWizardStepOneActivity.3
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                int status = ProductionWizardStepOneActivity.this.saveStatus(SystemData.IS_SHIPMENT, isOn2);
                if (status == 0) {
                    ProductionWizardStepOneActivity.this.production_drop_shipment_switch_view.setOn(!isOn2);
                    ToastUtil.showToast(ProductionWizardStepOneActivity.this, "Setup failed, please check the database");
                }
            }
        });
    }

    public int saveStatus(String str, boolean z) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(str, Integer.valueOf(z ? 1 : 0));
        SQLiteDatabase sQLiteDatabaseOpenOrCreateDatabase = openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int iUpdate = sQLiteDatabaseOpenOrCreateDatabase.update(DataSQLiteHelper.TB_NAME_SYSTEM, contentValues, "id=1", null);
        sQLiteDatabaseOpenOrCreateDatabase.close();
        SystemData.is_shipment = z ? 1 : 0;
        return iUpdate;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws JSONException {
        switch (view.getId()) {
            case R.id.install_confirm /* 2131296761 */:
                this.productionWizardStepOnePresenter.inStall();
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void intoStopTwoActivity() {
        Intent intentProductionOne = new Intent(this, (Class<?>) ProductionWizardStopTwoActivity.class);
        startActivity(intentProductionOne);
        finish();
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void initGridViewData(List<DriverTypeModel> data) {
        this.gv_production_driver_type.setAdapter((ListAdapter) new GvProductionDriverTypeAdapter(this, data));
        this.gv_production_driver_type.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_production.ProductionWizardStepOneActivity.4
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ProductionWizardStepOneActivity.this.productionWizardStepOnePresenter.onItemClick(position, parent, view);
            }
        });
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void initFloorData(List<FloorTypeModel> data) {
        this.gv_production_code_type.setAdapter((ListAdapter) new GvFloorTypeAdapter(this, data));
        this.gv_production_code_type.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_production.ProductionWizardStepOneActivity.5
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ProductionWizardStepOneActivity.this.productionWizardStepOnePresenter.onItemFloorClick(position, parent, view);
            }
        });
        setFloorHeight(data);
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void onItemClick(int position, AdapterView<?> parent, View view, int lastPosition) {
        TextView textView = (TextView) parent.getChildAt(lastPosition).findViewById(R.id.gv_production_driver_type_name);
        textView.setBackgroundResource(R.drawable.vip_full_gray);
        textView.setTextColor(Color.parseColor("#666666"));
        TextView textViewselect = (TextView) view.findViewById(R.id.gv_production_driver_type_name);
        textViewselect.setBackgroundResource(R.color.mSlantedBackgroundColor);
        textViewselect.setTextColor(-1);
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void showTemplate(List<DriverTypeModel> data) {
        setHeight(data);
        this.gv_production_driver_type.setVisibility(0);
        this.gv_production_driver_error.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void setError(String msg) {
        this.gv_production_driver_type.setVisibility(4);
        this.gv_production_driver_error.setVisibility(0);
        this.gv_production_driver_error.setText(msg);
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void setHeight(List<DriverTypeModel> data) {
        int s = data.size() < 4 ? 1 : data.size();
        ViewGroup.LayoutParams params = this.gv_production_driver_type.getLayoutParams();
        int w = this.gv_production_driver_type.getWidth();
        int size = s % 3 == 0 ? s / 3 : (s / 3) + 1;
        int h = ((this.install_confirm.getHeight() * size) * 3) / 2;
        params.width = w;
        Display display = getWindowManager().getDefaultDisplay();
        int height = display.getWidth();
        if (data.size() < 1) {
            params.height = (height / R2.attr.passwordToggleEnabled) * 100;
        } else {
            params.height = h;
        }
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void setFloorHeight(List<FloorTypeModel> data) {
        int s = data.size() < 4 ? 1 : data.size();
        ViewGroup.LayoutParams params = this.gv_production_code_type.getLayoutParams();
        int w = this.gv_production_code_type.getWidth();
        int size = s % 3 == 0 ? s / 3 : (s / 3) + 1;
        int h = ((this.install_confirm.getHeight() * size) * 3) / 2;
        params.width = w;
        Display display = getWindowManager().getDefaultDisplay();
        int height = display.getWidth();
        if (data.size() < 1) {
            params.height = (height / R2.attr.passwordToggleEnabled) * 100;
        } else {
            params.height = h;
        }
    }

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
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

    @Override // en.openvem.standardv2.ui.ProductionWizardStepOneView
    public void dismissDialogLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null) {
            loadingDialog.dismiss();
            this.loadingDialog = null;
        }
    }
}
