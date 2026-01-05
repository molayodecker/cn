package en.openvem.standardv2.module.main;

import ZtlApi.ZtlManager;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.InstallModel;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity;
import en.openvem.standardv2.module.main.activity_home_gift.GiftActivity;
import en.openvem.standardv2.module.main.activity_initialization.DeviceInitializationActivity;
import en.openvem.standardv2.module.main.activity_initialization.DeviceInitializationTwoActivity;
import en.openvem.standardv2.module.main.activity_pickup.PickUpStandbyActivity;
import en.openvem.standardv2.module.main.activity_production.ProductionWizardStepOneActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.OrderData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.utils.IntentUtil;
import en.openvem.standardv2.utils.PermissionsUtils;
import en.openvem.standardv3.R;
import java.util.List;
import me.wangyuwei.particleview.ParticleView;

/* loaded from: classes3.dex */
public class BootActivity extends AppCompatActivity {
    private int install_status;

    @BindView(R.id.mParticleView)
    ParticleView mParticleView;
    private String TAG = getClass().getSimpleName();
    PermissionsUtils.IPermissionsResult permissionsResult = new PermissionsUtils.IPermissionsResult() { // from class: en.openvem.standardv2.module.main.BootActivity.1
        @Override // en.openvem.standardv2.utils.PermissionsUtils.IPermissionsResult
        public void passPermissons() {
            BootActivity.this.initView();
            Toast.makeText(BootActivity.this, "Permission to do other things!", 0).show();
        }

        @Override // en.openvem.standardv2.utils.PermissionsUtils.IPermissionsResult
        public void forbitPermissons() {
            Toast.makeText(BootActivity.this, "Permission not passed!", 0).show();
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_boot);
        ButterKnife.bind(this);
        MyApplication.getInstance().addActivity(this);
        setNavigationBarVisibility(false);
        String[] permissions = {"android.permission.WRITE_EXTERNAL_STORAGE", "android.permission.READ_PHONE_STATE", "android.permission.READ_EXTERNAL_STORAGE", "android.permission.RECEIVE_BOOT_COMPLETED", "android.permission.WAKE_LOCK", "android.permission.CAMERA", "android.permission.ACCESS_WIFI_STATE"};
        PermissionsUtils.getInstance().chekPermissions(this, permissions, this.permissionsResult);
        ZtlManager.GetInstance().keepActivity("en.openvem.standardv2");
        try {
            SharedPreferences userSettings = getSharedPreferences("setting", 0);
            boolean nav_status = userSettings.getBoolean("nav_status", false);
            if (nav_status) {
                if (!ZtlManager.GetInstance().isSystemBarOpen()) {
                    ZtlManager.GetInstance().openSystemBar(true);
                }
            } else if (ZtlManager.GetInstance().isSystemBarOpen()) {
                ZtlManager.GetInstance().openSystemBar(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.i(this.TAG, "onCreate");
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "==onCreate", "uri");
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        PermissionsUtils.getInstance().onRequestPermissionsResult(this, requestCode, permissions, grantResults);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        MyApplication.getInstance().removeActivity(this);
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "==onDestroy", "uri");
        Log.i(this.TAG, "onDestroy");
    }

    private void setNavigationBarVisibility(boolean visible) {
        int flag = 0;
        if (!visible) {
            flag = R2.style.AVLoadingIndicatorView;
        }
        getWindow().getDecorView().setSystemUiVisibility(flag);
    }

    public void initView() {
        this.mParticleView.startAnim();
        try {
            getOrder_Tag();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.mParticleView.setOnParticleAnimListener(new ParticleView.ParticleAnimListener() { // from class: en.openvem.standardv2.module.main.BootActivity.2
            @Override // me.wangyuwei.particleview.ParticleView.ParticleAnimListener
            public void onAnimationEnd() {
                BootActivity.this.startBoot();
            }
        });
    }

    public void getOrder_Tag() {
        SQLiteDatabase db = openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_ORDER, null, null, null, null, null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                ConfigUtil.order_tag = cur.getString(cur.getColumnIndex(OrderData.ORDER_TAG));
                Log.i(this.TAG, ConfigUtil.order_tag);
            }
            cur.close();
        }
        db.close();
    }

    public void initData() {
        DataSql dataSql = new DataSql(this);
        List<InstallModel> data = dataSql.get_Install_Data();
        this.install_status = data.get(0).getInstall_status();
        dataSql.Close();
        data.clear();
    }

    public void startBoot() {
        initData();
        Log.i(this.TAG, "install_status:" + this.install_status);
        switch (this.install_status) {
            case 2:
                IntentUtil.intent_Activity(this, DeviceInitializationActivity.class);
                finish();
                break;
            case 3:
                IntentUtil.intent_Activity(this, DeviceInitializationTwoActivity.class);
                finish();
                break;
            case 4:
                goToHome();
                break;
            default:
                IntentUtil.intent_Activity(this, ProductionWizardStepOneActivity.class);
                finish();
                break;
        }
    }

    public void goToHome() {
        DataSql dataSql = new DataSql(this);
        int status_screen = ((Integer) dataSql.get_System_Data().get(0).get(SystemData.SHOPPING_STATUS)).intValue();
        dataSql.Close();
        Log.d(this.TAG, "status_screen:" + status_screen);
        switch (status_screen) {
            case 3:
                IntentUtil.intent_Activity(this, GiftActivity.class);
                finish();
                break;
            case 4:
                IntentUtil.intent_Activity(this, HomeBigActivity.class);
                finish();
                break;
            case 5:
            default:
                IntentUtil.intent_Activity(this, WaimaoV3Activity.class);
                finish();
                break;
            case 6:
                break;
            case 7:
                IntentUtil.intent_Activity(this, PickUpStandbyActivity.class);
                finish();
                break;
            case 8:
                IntentUtil.intent_Activity(this, SmokeWaimaoV3Activity.class);
                finish();
                break;
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 4) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
