package en.openvem.standardv2.module.main.activity_set;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.sevenheaven.iosswitch.ShSwitchView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetPayActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();

    @BindView(R.id.item_set_Fiserv_close_switch_view)
    ShSwitchView item_set_Fiserv_close_switch_view;

    @BindView(R.id.item_set_MDB_zero_switch_view)
    ShSwitchView item_set_MDB_zero_switch_view;

    @BindView(R.id.item_set_PickupCode_close_switch_view)
    ShSwitchView item_set_PickupCode_close_switch_view;

    @BindView(R.id.item_set_Smartvend_close_switch_view)
    ShSwitchView item_set_Smartvend_close_switch_view;

    @BindView(R.id.item_set_aba_close_switch_view)
    ShSwitchView item_set_aba_close_switch_view;

    @BindView(R.id.item_set_pay_exit)
    LinearLayout item_set_app_exit;

    @BindView(R.id.item_set_cash_close_switch_view)
    ShSwitchView item_set_cash_close_switch_view;

    @BindView(R.id.item_set_flb_close_switch_view)
    ShSwitchView item_set_flb_close_switch_view;

    @BindView(R.id.item_set_free_receive_close_switch_view)
    ShSwitchView item_set_free_receive_close_switch_view;

    @BindView(R.id.item_set_khqr_close_switch_view)
    ShSwitchView item_set_khqr_close_switch_view;

    @BindView(R.id.item_set_oly_close_switch_view)
    ShSwitchView item_set_oly_close_switch_view;

    @BindView(R.id.item_set_pos_close_switch_view)
    ShSwitchView item_set_pos_close_switch_view;

    @BindView(R.id.item_set_scan_close_switch_view)
    ShSwitchView item_set_scan_close_switch_view;

    @BindView(R.id.item_set_sypay_close_switch_view)
    ShSwitchView item_set_sypay_close_switch_view;

    @BindView(R.id.item_set_vip_close_switch_view)
    ShSwitchView item_set_vip_close_switch_view;

    @BindView(R.id.item_set_vip_old_close_switch_view)
    ShSwitchView item_set_vip_old_close_switch_view;

    @BindView(R.id.item_set_wave_close_switch_view)
    ShSwitchView item_set_wave_close_switch_view;

    @BindView(R.id.item_set_yedpay_close_switch_view)
    ShSwitchView item_set_yedpay_close_switch_view;

    @BindView(R.id.item_set_youyoucard_close_switch_view)
    ShSwitchView item_set_youyoucard_close_switch_view;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_pay);
        ButterKnife.bind(this);
        this.item_set_app_exit.setOnClickListener(this);
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
        initView();
    }

    public void initView() {
        DataSql dataSql = new DataSql(this);
        String close_cash = dataSql.getConfigValue(ConfigUtil.CLOSE_CASH, ConfigData.CONFIG_TRUE);
        String close_payment = dataSql.getConfigValue(ConfigUtil.CLOSE_PAYMENT, ConfigData.CONFIG_TRUE);
        String close_vip = dataSql.getConfigValue(ConfigUtil.CLOSE_VIP, ConfigData.CONFIG_TRUE);
        String close_vip_old = dataSql.getConfigValue(ConfigUtil.CLOSE_VIP_OLD, ConfigData.CONFIG_TRUE);
        String close_flb = dataSql.getConfigValue(ConfigUtil.CLOSE_FLB, ConfigData.CONFIG_TRUE);
        String close_khqr = dataSql.getConfigValue(ConfigUtil.CLOSE_khqr, ConfigData.CONFIG_TRUE);
        String close_sypay = dataSql.getConfigValue(ConfigUtil.CLOSE_sypay, ConfigData.CONFIG_FALSE);
        String close_aba = dataSql.getConfigValue(ConfigUtil.CLOSE_aba, ConfigData.CONFIG_FALSE);
        String close_Fiserv = dataSql.getConfigValue(ConfigUtil.CLOSE_Fiserv, ConfigData.CONFIG_TRUE);
        String close_PickupCode = dataSql.getConfigValue(ConfigUtil.CLOSE_PickupCode, ConfigData.CONFIG_TRUE);
        String close_FreeReceive = dataSql.getConfigValue(ConfigUtil.CLOSE_FreeReceive, ConfigData.CONFIG_FALSE);
        String close_Smartvend = dataSql.getConfigValue(ConfigUtil.CLOSE_Smartvend, ConfigData.CONFIG_FALSE);
        String close_Wave = dataSql.getConfigValue(ConfigUtil.CLOSE_Wave, ConfigData.CONFIG_FALSE);
        String close_oly = dataSql.getConfigValue(ConfigUtil.CLOSE_OLY, ConfigData.CONFIG_TRUE);
        String close_pos = dataSql.getConfigValue(ConfigUtil.CLOSE_POS, ConfigData.CONFIG_TRUE);
        String close_scan = dataSql.getConfigValue(ConfigUtil.CLOSE_SCAN, ConfigData.CONFIG_TRUE);
        String close_mdb = dataSql.getConfigValue(ConfigUtil.CLOSE_MDB, ConfigData.CONFIG_TRUE);
        String close_yedpay = dataSql.getConfigValue(ConfigUtil.CLOSE_YEDPAY, ConfigData.CONFIG_TRUE);
        String yedpay_ip = dataSql.getConfigValue(ConfigUtil.SQL_IYEDPAY_IP, "null");
        String intella_machine_no = dataSql.getConfigValue(ConfigUtil.SQL_INTELLA_MACHINE_NO, "");
        dataSql.Close();
        if (close_mdb.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_MDB_zero_switch_view.setOn(true);
        } else {
            this.item_set_MDB_zero_switch_view.setOn(false);
        }
        this.item_set_MDB_zero_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.1
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_MDB, isOn + "");
            }
        });
        if (close_oly.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_oly_close_switch_view.setOn(true);
        } else {
            this.item_set_oly_close_switch_view.setOn(false);
        }
        this.item_set_oly_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.2
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_OLY, isOn + "");
            }
        });
        if (close_pos.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_pos_close_switch_view.setOn(true);
        } else {
            this.item_set_pos_close_switch_view.setOn(false);
        }
        this.item_set_pos_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.3
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_POS, isOn + "");
            }
        });
        findViewById(R.id.item_set_pos_close).setVisibility(8);
        if (close_cash.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_cash_close_switch_view.setOn(true);
        } else {
            this.item_set_cash_close_switch_view.setOn(false);
        }
        this.item_set_cash_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.4
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_CASH, isOn + "");
            }
        });
        if (close_vip.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_vip_close_switch_view.setOn(true);
        } else {
            this.item_set_vip_close_switch_view.setOn(false);
        }
        this.item_set_vip_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.5
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_VIP, isOn + "");
            }
        });
        if (close_vip_old.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_vip_old_close_switch_view.setOn(true);
        } else {
            this.item_set_vip_old_close_switch_view.setOn(false);
        }
        this.item_set_vip_old_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.6
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_VIP_OLD, isOn + "");
            }
        });
        if (close_flb.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_flb_close_switch_view.setOn(true);
        } else {
            this.item_set_flb_close_switch_view.setOn(false);
        }
        this.item_set_flb_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.7
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_FLB, isOn + "");
            }
        });
        if (close_khqr.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_khqr_close_switch_view.setOn(true);
        } else {
            this.item_set_khqr_close_switch_view.setOn(false);
        }
        this.item_set_khqr_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.8
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_khqr, isOn + "");
            }
        });
        if (close_sypay.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_sypay_close_switch_view.setOn(true);
        } else {
            this.item_set_sypay_close_switch_view.setOn(false);
        }
        this.item_set_sypay_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.9
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_sypay, isOn + "");
            }
        });
        if (close_aba.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_aba_close_switch_view.setOn(true);
        } else {
            this.item_set_aba_close_switch_view.setOn(false);
        }
        this.item_set_aba_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.10
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_aba, isOn + "");
            }
        });
        if (close_Fiserv.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_Fiserv_close_switch_view.setOn(true);
        } else {
            this.item_set_Fiserv_close_switch_view.setOn(false);
        }
        this.item_set_Fiserv_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.11
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_Fiserv, isOn + "");
            }
        });
        if (!close_PickupCode.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_PickupCode_close_switch_view.setOn(false);
        } else {
            this.item_set_PickupCode_close_switch_view.setOn(true);
        }
        this.item_set_PickupCode_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.12
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_PickupCode, isOn + "");
            }
        });
        if (!close_FreeReceive.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_free_receive_close_switch_view.setOn(false);
        } else {
            this.item_set_free_receive_close_switch_view.setOn(true);
        }
        this.item_set_free_receive_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.13
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_FreeReceive, isOn + "");
            }
        });
        if (!close_payment.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_youyoucard_close_switch_view.setOn(false);
        } else {
            this.item_set_youyoucard_close_switch_view.setOn(true);
        }
        this.item_set_youyoucard_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.14
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_PAYMENT, isOn + "");
            }
        });
        if (!close_scan.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_scan_close_switch_view.setOn(false);
        } else {
            this.item_set_scan_close_switch_view.setOn(true);
        }
        this.item_set_scan_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.15
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_SCAN, isOn + "");
            }
        });
        if (!close_yedpay.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_yedpay_close_switch_view.setOn(false);
        } else {
            this.item_set_yedpay_close_switch_view.setOn(true);
        }
        this.item_set_yedpay_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.16
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_YEDPAY, isOn + "");
            }
        });
        if (!close_Smartvend.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_Smartvend_close_switch_view.setOn(false);
        } else {
            this.item_set_Smartvend_close_switch_view.setOn(true);
        }
        this.item_set_Smartvend_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.17
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_Smartvend, isOn + "");
            }
        });
        if (close_Wave.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_wave_close_switch_view.setOn(true);
        } else {
            this.item_set_wave_close_switch_view.setOn(false);
        }
        this.item_set_wave_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.18
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn) {
                ItemSetPayActivity.this.saveConfig(ConfigUtil.CLOSE_Wave, isOn + "");
            }
        });
        final EditText item_set_yedPay_ip = (EditText) findViewById(R.id.item_set_yedPay_ip);
        if (yedpay_ip != null) {
            item_set_yedPay_ip.setHint(yedpay_ip);
        }
        item_set_yedPay_ip.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ItemSetPayActivity.this.showInput(item_set_yedPay_ip);
            }
        });
        TextView item_set_yedPay_ip_sure = (TextView) findViewById(R.id.item_set_yedPay_ip_sure);
        item_set_yedPay_ip_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String msg = item_set_yedPay_ip.getText().toString();
                if (!TextUtils.isEmpty(msg)) {
                    DataSql dataSql1 = new DataSql(ItemSetPayActivity.this);
                    dataSql1.saveConfigValue(ConfigUtil.SQL_IYEDPAY_IP, msg);
                    dataSql1.Close();
                }
            }
        });
        final EditText item_set_intella_pos = (EditText) findViewById(R.id.item_set_intella_pos);
        if (intella_machine_no != null) {
            item_set_intella_pos.setHint(intella_machine_no);
        }
        item_set_intella_pos.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.21
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ItemSetPayActivity.this.showInput(item_set_intella_pos);
            }
        });
        TextView item_set_intella_pos_sure = (TextView) findViewById(R.id.item_set_intella_pos_sure);
        item_set_intella_pos_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetPayActivity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String msg = item_set_intella_pos.getText().toString();
                if (!TextUtils.isEmpty(msg)) {
                    DataSql dataSql1 = new DataSql(ItemSetPayActivity.this);
                    dataSql1.saveConfigValue(ConfigUtil.SQL_INTELLA_MACHINE_NO, msg);
                    dataSql1.Close();
                }
            }
        });
    }

    public void showInput(final EditText et) {
        et.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService("input_method");
        imm.showSoftInput(et, 1);
    }

    public int saveStatus(String str, boolean z) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(str, Integer.valueOf(z ? 1 : 0));
        SQLiteDatabase sQLiteDatabaseOpenOrCreateDatabase = openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int iUpdate = sQLiteDatabaseOpenOrCreateDatabase.update(DataSQLiteHelper.TB_NAME_SYSTEM, contentValues, "id=1", null);
        SystemData.is_shipment = z ? 1 : 0;
        sQLiteDatabaseOpenOrCreateDatabase.close();
        return iUpdate;
    }

    public synchronized void saveConfig(String key, String value) {
        DataSql dataSql = new DataSql(this);
        dataSql.saveConfigValue(key, value);
        dataSql.Close();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        super.onDestroy();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_set_pay_exit /* 2131296940 */:
                finish();
                break;
        }
    }
}
