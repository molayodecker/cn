package en.openvem.standardv2.module.main.activity_set;

import ZtlApi.ZtlManager;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android_serialport_api.YanLongMDBUtil;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.BindView;
import butterknife.BindViews;
import butterknife.ButterKnife;
import com.sevenheaven.iosswitch.ShSwitchView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.dialog.LanguageDialog;
import en.openvem.standardv2.module.dialog.RebootDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.pos.YanLongMDBUtilMsg;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Map;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public class ItemSetActivity extends AppCompatActivity implements View.OnClickListener {
    public static ItemSetActivity instance;
    private String TAG = getClass().getSimpleName();

    @BindViews({R.id.item_set_shipping_way, R.id.item_set_clean, R.id.item_set_screen, R.id.item_set_driver_serial, R.id.item_set_reset, R.id.item_error_goods_clean, R.id.item_set_card_set, R.id.item_set_language, R.id.item_set_product_arrangement, R.id.item_set_pay, R.id.item_age_com_set, R.id.item_set_coins, R.id.item_set_papermoney, R.id.item_set_coins_balance, R.id.item_set_shopping_cart_max_num})
    List<ConstraintLayout> itemViews;

    @BindView(R.id.item_buy_close_switch_view)
    ShSwitchView item_buy_close_switch_view;

    @BindView(R.id.item_catye_switch_view)
    ShSwitchView item_catye_switch_view;

    @BindView(R.id.item_coinRestriction_close_switch_view)
    ShSwitchView item_coinRestriction_close_switch_view;

    @BindView(R.id.item_numericKeypad_close_switch_view)
    ShSwitchView item_numericKeypad_close_switch_view;

    @BindView(R.id.item_set_adult_verification_function18)
    ConstraintLayout item_set_adult_verification_function18;

    @BindView(R.id.item_set_adult_verification_function18_switch)
    ShSwitchView item_set_adult_verification_function18_switch;

    @BindView(R.id.item_set_adult_verification_function21)
    ConstraintLayout item_set_adult_verification_function21;

    @BindView(R.id.item_set_adult_verification_function21_switch)
    ShSwitchView item_set_adult_verification_function21_switch;

    @BindView(R.id.item_set_adult_verification_function_switch)
    ShSwitchView item_set_adult_verification_function_switch;

    @BindView(R.id.item_set_age_close_switch_view)
    ShSwitchView item_set_age_close_switch_view;

    @BindView(R.id.item_set_age_reminder_close_switch_view)
    ShSwitchView item_set_age_reminder_close_switch_view;

    @BindView(R.id.item_set_age_reminder_show18_close)
    ConstraintLayout item_set_age_reminder_show18;

    @BindView(R.id.item_set_age_reminder_close_show18_switch_view)
    ShSwitchView item_set_age_reminder_show18_close;

    @BindView(R.id.item_set_age_reminder_show21_close)
    ConstraintLayout item_set_age_reminder_show21;

    @BindView(R.id.item_set_age_reminder_close_show21_switch_view)
    ShSwitchView item_set_age_reminder_show21_close;

    @BindView(R.id.item_set_age_show18_close)
    ConstraintLayout item_set_age_show18;

    @BindView(R.id.item_set_age_close_show18_switch_view)
    ShSwitchView item_set_age_show18_close;

    @BindView(R.id.item_set_age_show21_close)
    ConstraintLayout item_set_age_show21;

    @BindView(R.id.item_set_age_close_show21_switch_view)
    ShSwitchView item_set_age_show21_close;

    @BindView(R.id.item_set_app_exit)
    LinearLayout item_set_app_exit;

    @BindView(R.id.item_set_automatic_scrolling_close_switch_view)
    ShSwitchView item_set_automatic_scrolling_close_switch_view;

    @BindView(R.id.item_set_blind_box_close_switch_view)
    ShSwitchView item_set_blind_box_close_switch_view;

    @BindView(R.id.item_set_commodity_music_close_switch_view)
    ShSwitchView item_set_commodity_music_close_switch_view;

    @BindView(R.id.item_set_discount_close_switch_view)
    ShSwitchView item_set_discount_close_switch_view;

    @BindView(R.id.item_set_discount_code_close_switch_view)
    ShSwitchView item_set_discount_code_close_switch_view;

    @BindView(R.id.item_set_drpass_age_defaultpass_switch)
    ShSwitchView item_set_drpass_age_defaultpass_switch;

    @BindView(R.id.item_set_drpass_age_showphoto_switch)
    ShSwitchView item_set_drpass_age_showphoto_switch;

    @BindView(R.id.item_set_drpass_age_switch)
    ShSwitchView item_set_drpass_age_switch;

    @BindView(R.id.item_set_finished_music_close_switch_view)
    ShSwitchView item_set_finished_music_close_switch_view;

    @BindView(R.id.item_set_language_show)
    ConstraintLayout item_set_language_show;

    @BindView(R.id.item_set_ocr_age18_switch)
    ShSwitchView item_set_ocr_age18_switch;

    @BindView(R.id.item_set_ocr_age21_switch)
    ShSwitchView item_set_ocr_age21_switch;

    @BindView(R.id.item_set_ocr_age_function18)
    ConstraintLayout item_set_ocr_age_function18;

    @BindView(R.id.item_set_ocr_age_function21)
    ConstraintLayout item_set_ocr_age_function21;

    @BindView(R.id.item_set_ocr_age_switch)
    ShSwitchView item_set_ocr_age_switch;

    @BindView(R.id.item_set_product_scrolling_vertical_close_switch_view)
    ShSwitchView item_set_product_scrolling_vertical_close_switch_view;

    @BindView(R.id.item_set_standby_close_switch_view)
    ShSwitchView item_set_standby_close_switch_view;

    @BindView(R.id.item_set_yoti_age_close_switch_view)
    ShSwitchView item_set_yoti_age_close_switch_view;
    private LanguageDialog languageDialog;

    @BindView(R.id.production_cart_switch_view)
    ShSwitchView production_cart_switch_view;

    @BindView(R.id.production_navigation_switch_view)
    ShSwitchView production_navigation_switch_view;

    @BindView(R.id.production_shipment_switch_view)
    ShSwitchView production_shipment_switch_view;

    @BindView(R.id.production_standby_switch_view)
    ShSwitchView production_standby_switch_view;

    @BindView(R.id.production_wxpay_switch_view)
    ShSwitchView production_wxpay_switch_view;
    private RebootDialog rebootDialog;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set);
        instance = this;
        ButterKnife.bind(this);
        this.item_set_app_exit.setOnClickListener(this);
        for (int i = 0; i < this.itemViews.size(); i++) {
            this.itemViews.get(i).setOnClickListener(this);
        }
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
        initView();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r14v2 */
    /* JADX WARN: Type inference failed for: r14v3, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r14v8 */
    public void initView() {
        ?? r14;
        String redeemer_base;
        String pulse_base;
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        DataSql dataSql = new DataSql(this);
        List<Map<String, Object>> systemDataSqldata = dataSql.get_System_Data();
        ((Integer) systemDataSqldata.get(0).get(SystemData.IS_TEM)).intValue();
        int is_shipment = ((Integer) systemDataSqldata.get(0).get(SystemData.IS_SHIPMENT)).intValue();
        SystemData.is_shipment = is_shipment;
        dataSql.getConfigValue(ConfigUtil.SQL_INTELLA_MACHINE_NO, "");
        String close_age = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE, ConfigData.CONFIG_FALSE);
        String close_adVer = dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER, ConfigData.CONFIG_FALSE);
        String close_ocrAge = dataSql.getConfigValue(ConfigUtil.CLOSE_OCR_AGE, ConfigData.CONFIG_FALSE);
        String close_drpass = dataSql.getConfigValue(ConfigUtil.CLOSE_DRPASS_AGE, ConfigData.CONFIG_FALSE);
        String close_drpass_ShowPhoto = dataSql.getConfigValue(ConfigUtil.CLOSE_DRPASS_AGE_ShowPhoto, ConfigData.CONFIG_TRUE);
        String close_drpass_DefaultPass = dataSql.getConfigValue(ConfigUtil.CLOSE_DRPASS_AGE_DefaultPass, ConfigData.CONFIG_FALSE);
        String is_automatic_scrolling = dataSql.getConfigValue(ConfigUtil.IS_automatic_scrolling, ConfigData.CONFIG_TRUE);
        String is_product_scrolling_vertical = dataSql.getConfigValue(ConfigUtil.IS_product_scrolling_vertical, ConfigData.CONFIG_FALSE);
        String close_ocrAge18 = dataSql.getConfigValue(ConfigUtil.CLOSE_OCR_AGE18, ConfigData.CONFIG_TRUE);
        String close_ageReminder = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE_REMINDER, ConfigData.CONFIG_FALSE);
        dataSql.getConfigValue(ConfigUtil.CLOSE_AGE_REMINDER18, ConfigData.CONFIG_TRUE);
        String close_yoti_age = dataSql.getConfigValue(ConfigUtil.CLOSE_YOTI_AGE, ConfigData.CONFIG_FALSE);
        String close_discount_code = dataSql.getConfigValue(ConfigUtil.CLOSE_DISCOUNT_CODE, ConfigData.CONFIG_FALSE);
        String close_blind_box = dataSql.getConfigValue(ConfigUtil.CLOSE_BLIND_BOX, ConfigData.CONFIG_FALSE);
        String close_standby = dataSql.getConfigValue(ConfigUtil.CLOSE_STANDBY, ConfigData.CONFIG_TRUE);
        String close_buy = dataSql.getConfigValue(ConfigUtil.CLOSE_BUY, ConfigData.CONFIG_TRUE);
        String close_age18 = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE18, ConfigData.CONFIG_TRUE);
        dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER18, ConfigData.CONFIG_TRUE);
        String close_discount = dataSql.getConfigValue(ConfigUtil.CLOSE_DISCOUNT, ConfigData.CONFIG_FALSE);
        String close_commodity_music = dataSql.getConfigValue(ConfigUtil.CLOSE_COMMODITY_MUSIC, ConfigData.CONFIG_FALSE);
        String close_finished_music = dataSql.getConfigValue(ConfigUtil.CLOSE_FINISHED_MUSIC, ConfigData.CONFIG_FALSE);
        String redeemer_base2 = dataSql.getConfigValue(ConfigUtil.SQL_SET_REDEEMER_BASE, "null");
        String pulse_base2 = dataSql.getConfigValue(ConfigUtil.SQL_SET_PULSE_BASE, "null");
        String close_numeric_keypad = dataSql.getConfigValue(ConfigUtil.CLOSE_NUMERICKETPAD, ConfigData.CONFIG_TRUE);
        String close_coin_restriction = dataSql.getConfigValue(ConfigUtil.CLOSE_COINRESTRICTION, ConfigData.CONFIG_FALSE);
        dataSql.Close();
        systemDataSqldata.clear();
        boolean isOn = false;
        if (is_shipment == 1) {
            isOn = true;
        }
        this.production_shipment_switch_view.setOn(isOn);
        if (!close_numeric_keypad.equals(ConfigData.CONFIG_TRUE)) {
            this.item_numericKeypad_close_switch_view.setOn(false);
        } else {
            this.item_numericKeypad_close_switch_view.setOn(true);
        }
        if (!close_coin_restriction.equals(ConfigData.CONFIG_TRUE)) {
            this.item_coinRestriction_close_switch_view.setOn(false);
        } else {
            this.item_coinRestriction_close_switch_view.setOn(true);
        }
        if (!is_automatic_scrolling.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_automatic_scrolling_close_switch_view.setOn(false);
        } else {
            this.item_set_automatic_scrolling_close_switch_view.setOn(true);
        }
        if (is_product_scrolling_vertical.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_product_scrolling_vertical_close_switch_view.setOn(true);
        } else {
            this.item_set_product_scrolling_vertical_close_switch_view.setOn(false);
        }
        if (close_age.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_age_close_switch_view.setOn(true);
            this.item_set_age_show18.setVisibility(0);
            this.item_set_age_show21.setVisibility(0);
            if (close_age18.equals(ConfigData.CONFIG_TRUE)) {
                this.item_set_age_show18_close.setOn(true);
                this.item_set_age_show21_close.setOn(false);
            } else {
                this.item_set_age_show18_close.setOn(false);
                this.item_set_age_show21_close.setOn(true);
            }
        } else {
            this.item_set_age_close_switch_view.setOn(false);
            this.item_set_age_show18.setVisibility(8);
            this.item_set_age_show21.setVisibility(8);
        }
        if (!close_adVer.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_adult_verification_function_switch.setOn(false);
        } else {
            this.item_set_adult_verification_function_switch.setOn(true);
        }
        if (close_drpass.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_drpass_age_switch.setOn(true);
        } else {
            this.item_set_drpass_age_switch.setOn(false);
        }
        this.item_set_drpass_age_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.1
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_DRPASS_AGE, isOn2 + "");
            }
        });
        if (close_drpass_ShowPhoto.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_drpass_age_showphoto_switch.setOn(true);
        } else {
            this.item_set_drpass_age_showphoto_switch.setOn(false);
        }
        this.item_set_drpass_age_showphoto_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.2
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_DRPASS_AGE_ShowPhoto, isOn2 + "");
            }
        });
        if (close_drpass_DefaultPass.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_drpass_age_defaultpass_switch.setOn(true);
        } else {
            this.item_set_drpass_age_defaultpass_switch.setOn(false);
        }
        this.item_set_drpass_age_defaultpass_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.3
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_DRPASS_AGE_DefaultPass, isOn2 + "");
            }
        });
        if (!close_ocrAge.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_ocr_age_switch.setOn(false);
            this.item_set_ocr_age_function18.setVisibility(8);
            this.item_set_ocr_age_function21.setVisibility(8);
        } else {
            this.item_set_ocr_age_switch.setOn(true);
            this.item_set_ocr_age_function18.setVisibility(0);
            this.item_set_ocr_age_function21.setVisibility(0);
            if (!close_ocrAge18.equals(ConfigData.CONFIG_TRUE)) {
                this.item_set_ocr_age18_switch.setOn(false);
                this.item_set_ocr_age21_switch.setOn(true);
            } else {
                this.item_set_ocr_age18_switch.setOn(true);
                this.item_set_ocr_age21_switch.setOn(false);
            }
        }
        if (!close_ageReminder.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_age_reminder_close_switch_view.setOn(false);
        } else {
            this.item_set_age_reminder_close_switch_view.setOn(true);
        }
        if (!close_buy.equals(ConfigData.CONFIG_TRUE)) {
            this.item_buy_close_switch_view.setOn(false);
        } else {
            this.item_buy_close_switch_view.setOn(true);
        }
        this.item_buy_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.4
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_BUY, isOn2 + "");
            }
        });
        if (!close_standby.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_standby_close_switch_view.setOn(false);
        } else {
            this.item_set_standby_close_switch_view.setOn(true);
        }
        this.item_set_standby_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.5
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_STANDBY, isOn2 + "");
            }
        });
        this.item_set_age_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.6
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_AGE, isOn2 + "");
                ItemSetActivity.this.item_set_age_show18.setVisibility(isOn2 ? 0 : 8);
                ItemSetActivity.this.item_set_age_show21.setVisibility(isOn2 ? 0 : 8);
            }
        });
        this.item_set_age_reminder_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.7
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_AGE_REMINDER, isOn2 + "");
            }
        });
        this.item_set_automatic_scrolling_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.8
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.IS_automatic_scrolling, isOn2 + "");
            }
        });
        this.item_set_product_scrolling_vertical_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.9
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.IS_product_scrolling_vertical, isOn2 + "");
                ConfigUtil.isRecreateHome = true;
            }
        });
        this.item_set_age_show18_close.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.10
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_AGE18, isOn2 + "");
                ItemSetActivity.this.item_set_age_show21_close.setOn(isOn2 ^ true);
            }
        });
        this.item_set_age_show21_close.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.11
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity itemSetActivity = ItemSetActivity.this;
                StringBuilder sb = new StringBuilder();
                sb.append(!isOn2);
                sb.append("");
                itemSetActivity.saveConfig(ConfigUtil.CLOSE_AGE18, sb.toString());
                ItemSetActivity.this.item_set_age_show18_close.setOn(!isOn2);
            }
        });
        this.item_set_age_reminder_show18_close.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.12
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_AGE_REMINDER18, isOn2 + "");
                ItemSetActivity.this.item_set_age_reminder_show21_close.setOn(isOn2 ^ true);
            }
        });
        this.item_set_age_reminder_show21_close.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.13
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity itemSetActivity = ItemSetActivity.this;
                StringBuilder sb = new StringBuilder();
                sb.append(!isOn2);
                sb.append("");
                itemSetActivity.saveConfig(ConfigUtil.CLOSE_AGE_REMINDER18, sb.toString());
                ItemSetActivity.this.item_set_age_reminder_show18_close.setOn(!isOn2);
            }
        });
        this.item_set_language_show.setOnClickListener(this);
        this.item_set_adult_verification_function_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.14
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_ADULT_VER, isOn2 + "");
            }
        });
        this.item_set_ocr_age_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.15
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_OCR_AGE, isOn2 + "");
                ItemSetActivity.this.item_set_ocr_age_function18.setVisibility(isOn2 ? 0 : 8);
                ItemSetActivity.this.item_set_ocr_age_function21.setVisibility(isOn2 ? 0 : 8);
            }
        });
        this.item_set_adult_verification_function18_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.16
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                int age;
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_ADULT_VER18, isOn2 + "");
                ItemSetActivity.this.item_set_adult_verification_function21_switch.setOn(isOn2 ^ true);
                if (isOn2) {
                    age = 18;
                } else {
                    age = 21;
                }
                try {
                    YanLongMDBUtil.getInstance().send_SET_PURCHASE_AGE(age);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        this.item_set_adult_verification_function21_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.17
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity itemSetActivity = ItemSetActivity.this;
                StringBuilder sb = new StringBuilder();
                sb.append(!isOn2);
                sb.append("");
                itemSetActivity.saveConfig(ConfigUtil.CLOSE_ADULT_VER18, sb.toString());
                ItemSetActivity.this.item_set_adult_verification_function18_switch.setOn(!isOn2);
            }
        });
        this.item_set_ocr_age21_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.18
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity itemSetActivity = ItemSetActivity.this;
                StringBuilder sb = new StringBuilder();
                sb.append(!isOn2);
                sb.append("");
                itemSetActivity.saveConfig(ConfigUtil.CLOSE_OCR_AGE18, sb.toString());
                ItemSetActivity.this.item_set_ocr_age18_switch.setOn(!isOn2);
            }
        });
        this.item_set_ocr_age18_switch.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.19
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity itemSetActivity = ItemSetActivity.this;
                StringBuilder sb = new StringBuilder();
                sb.append(!isOn2);
                sb.append("");
                itemSetActivity.saveConfig(ConfigUtil.CLOSE_OCR_AGE18, sb.toString());
                ItemSetActivity.this.item_set_ocr_age21_switch.setOn(!isOn2);
            }
        });
        if (!close_discount.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_discount_close_switch_view.setOn(false);
        } else {
            this.item_set_discount_close_switch_view.setOn(true);
        }
        this.item_set_discount_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.20
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_DISCOUNT, isOn2 + "");
            }
        });
        if (!close_commodity_music.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_commodity_music_close_switch_view.setOn(false);
        } else {
            this.item_set_commodity_music_close_switch_view.setOn(true);
        }
        this.item_set_commodity_music_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.21
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_COMMODITY_MUSIC, isOn2 + "");
            }
        });
        if (!close_finished_music.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_finished_music_close_switch_view.setOn(false);
        } else {
            this.item_set_finished_music_close_switch_view.setOn(true);
        }
        this.item_set_finished_music_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.22
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_FINISHED_MUSIC, isOn2 + "");
            }
        });
        if (!close_yoti_age.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_yoti_age_close_switch_view.setOn(false);
        } else {
            this.item_set_yoti_age_close_switch_view.setOn(true);
        }
        if (!close_discount_code.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_discount_code_close_switch_view.setOn(false);
        } else {
            this.item_set_discount_code_close_switch_view.setOn(true);
        }
        if (close_blind_box.equals(ConfigData.CONFIG_TRUE)) {
            this.item_set_blind_box_close_switch_view.setOn(true);
            r14 = 0;
        } else {
            r14 = 0;
            this.item_set_blind_box_close_switch_view.setOn(false);
        }
        SharedPreferences sharedPreferences = getSharedPreferences("setting", r14);
        boolean cart_status = sharedPreferences.getBoolean("cart_status", r14);
        this.production_cart_switch_view.setOn(cart_status);
        boolean standby_status = sharedPreferences.getBoolean("standby_status", true);
        this.production_standby_switch_view.setOn(standby_status);
        boolean navSettings = sharedPreferences.getBoolean("nav_status", false);
        this.production_navigation_switch_view.setOn(navSettings);
        this.production_navigation_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.23
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveNavStatus(isOn2);
            }
        });
        boolean wxpay_status = sharedPreferences.getBoolean("wxpay_status", true);
        boolean catye_status = sharedPreferences.getBoolean("catye_status", false);
        this.production_wxpay_switch_view.setOn(wxpay_status);
        this.item_catye_switch_view.setOn(catye_status);
        this.item_catye_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.24
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveCatyeStatus(isOn2);
            }
        });
        this.production_cart_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.25
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveCartStatus(isOn2);
            }
        });
        boolean numeric_keypad_status = sharedPreferences.getBoolean("numeric_keypad_status", true);
        this.item_numericKeypad_close_switch_view.setOn(numeric_keypad_status);
        this.item_numericKeypad_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.26
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveNumericKeypadStatus(isOn2);
            }
        });
        boolean coinRestriction_status = sharedPreferences.getBoolean("coin_restriction_status", false);
        this.item_coinRestriction_close_switch_view.setOn(coinRestriction_status);
        this.item_coinRestriction_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.27
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveCoinRestrictionStatus(isOn2);
                YanLongMDBUtil.getInstance().send_CoinRestriction(Boolean.valueOf(isOn2));
            }
        });
        this.production_standby_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.28
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveStandbyStatus(isOn2);
            }
        });
        this.production_shipment_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.29
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                int status = ItemSetActivity.this.saveStatus(SystemData.IS_SHIPMENT, isOn2);
                if (status == 0) {
                    ItemSetActivity.this.production_shipment_switch_view.setOn(!isOn2);
                    ToastUtil.showToast(ItemSetActivity.this, "Setup failed, please check the local database");
                }
            }
        });
        this.production_wxpay_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.30
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveWxpayStatus(isOn2);
            }
        });
        this.item_set_yoti_age_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.31
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_YOTI_AGE, isOn2 + "");
            }
        });
        this.item_set_discount_code_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.32
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_DISCOUNT_CODE, isOn2 + "");
            }
        });
        this.item_set_blind_box_close_switch_view.setOnSwitchStateChangeListener(new ShSwitchView.OnSwitchStateChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.33
            @Override // com.sevenheaven.iosswitch.ShSwitchView.OnSwitchStateChangeListener
            public void onSwitchStateChange(boolean isOn2) {
                ItemSetActivity.this.saveConfig(ConfigUtil.CLOSE_BLIND_BOX, isOn2 + "");
            }
        });
        final EditText item_set_redeemer_base = (EditText) findViewById(R.id.item_set_redeemer_base);
        if (redeemer_base2 == null) {
            redeemer_base = redeemer_base2;
        } else {
            redeemer_base = redeemer_base2;
            item_set_redeemer_base.setHint(redeemer_base);
        }
        item_set_redeemer_base.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.34
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ItemSetActivity.this.showInput(item_set_redeemer_base);
            }
        });
        TextView item_set_redeemer_base_sure = (TextView) findViewById(R.id.item_set_redeemer_base_sure);
        item_set_redeemer_base_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.35
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws NumberFormatException {
                String msg = item_set_redeemer_base.getText().toString();
                if (!TextUtils.isEmpty(msg)) {
                    try {
                        int value = Integer.parseInt(msg);
                        if (value > 0) {
                            DataSql dataSql1 = new DataSql(ItemSetActivity.this);
                            dataSql1.saveConfigValue(ConfigUtil.SQL_SET_REDEEMER_BASE, msg);
                            dataSql1.Close();
                            YanLongMDBUtil.getInstance().send_SET_REDEEMER_BASE(value);
                        } else {
                            ToastUtil.showToast(ItemSetActivity.this, "Please enter a value greater than 0");
                        }
                        return;
                    } catch (NumberFormatException e) {
                        ToastUtil.showToast(ItemSetActivity.this, "Please enter a valid numerical format");
                        return;
                    }
                }
                ToastUtil.showToast(ItemSetActivity.this, "Input cannot be empty");
            }
        });
        final EditText item_set_pulse_base = (EditText) findViewById(R.id.item_set_pulse_base);
        if (pulse_base2 != null) {
            pulse_base = pulse_base2;
            item_set_pulse_base.setHint(pulse_base);
        } else {
            pulse_base = pulse_base2;
        }
        item_set_pulse_base.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.36
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ItemSetActivity.this.showInput(item_set_pulse_base);
            }
        });
        TextView item_set_pulse_base_sure = (TextView) findViewById(R.id.item_set_pulse_base_sure);
        item_set_pulse_base_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.37
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws NumberFormatException {
                String msg = item_set_pulse_base.getText().toString();
                if (!TextUtils.isEmpty(msg)) {
                    DataSql dataSql1 = new DataSql(ItemSetActivity.this);
                    dataSql1.saveConfigValue(ConfigUtil.SQL_SET_PULSE_BASE, msg);
                    dataSql1.Close();
                }
                if (!TextUtils.isEmpty(msg)) {
                    try {
                        int value = Integer.parseInt(msg);
                        if (value > 0) {
                            DataSql dataSql12 = new DataSql(ItemSetActivity.this);
                            dataSql12.saveConfigValue(ConfigUtil.SQL_SET_PULSE_BASE, msg);
                            dataSql12.Close();
                            YanLongMDBUtil.getInstance().send_SET_PULSE_BASE(value);
                        } else {
                            ToastUtil.showToast(ItemSetActivity.this, "Please enter a value greater than 0");
                        }
                        return;
                    } catch (NumberFormatException e) {
                        ToastUtil.showToast(ItemSetActivity.this, "Please enter a valid numerical format");
                        return;
                    }
                }
                ToastUtil.showToast(ItemSetActivity.this, "Input cannot be empty");
            }
        });
        final TextView item_set_resolution = (TextView) findViewById(R.id.item_set_resolution);
        double minPos = YanLongMDBUtil.getInstance().minPos;
        item_set_resolution.setText(minPos + "");
        item_set_resolution.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.-$$Lambda$ItemSetActivity$k0gchQhf0kEZS5w5ri2I63-Ftqo
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initView$1$ItemSetActivity(item_set_resolution, view);
            }
        });
    }

    public /* synthetic */ void lambda$initView$1$ItemSetActivity(final TextView item_set_resolution, View v) {
        final String[] resolutions = {"0.01", ConfigUtil.WX_FACE_YONG, "10", "100"};
        new AlertDialog.Builder(this).setTitle("Select Resolution").setItems(resolutions, new DialogInterface.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.-$$Lambda$ItemSetActivity$PuGVuhGNTaQoc3k4zfUk09k4tO4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ItemSetActivity.lambda$initView$0(resolutions, item_set_resolution, dialogInterface, i);
            }
        }).show();
    }

    static /* synthetic */ void lambda$initView$0(String[] resolutions, TextView item_set_resolution, DialogInterface dialog, int which) {
        String selected = resolutions[which];
        item_set_resolution.setText(selected + "");
        YanLongMDBUtil.getInstance().send_SET_RESOLUTION(which);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPosEvent(YanLongMDBUtilMsg yanLongMDBUtilMsgMsg) {
        ToastUtil.showToast(this, yanLongMDBUtilMsgMsg.getPosMsg());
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

    public void saveNavStatus(boolean nav_status) {
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        SharedPreferences.Editor editor = userSettings.edit();
        editor.putBoolean("nav_status", nav_status);
        editor.apply();
        if (nav_status) {
            Intent intent1 = new Intent();
            intent1.setAction("android.intent.action.SHOW_NAVIGATION_BAR");
            sendBroadcast(intent1);
            if (!ZtlManager.GetInstance().isSystemBarOpen()) {
                ZtlManager.GetInstance().openSystemBar(true);
            }
        } else {
            Intent intent12 = new Intent();
            intent12.setAction("android.intent.action.HIDE_NAVIGATION_BAR");
            sendBroadcast(intent12);
            if (ZtlManager.GetInstance().isSystemBarOpen()) {
                ZtlManager.GetInstance().openSystemBar(false);
            }
        }
        Log.i(this.TAG, "saveCartStatus--success");
    }

    public void saveNumericKeypadStatus(boolean numeric_keypad_status) {
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        SharedPreferences.Editor editor = userSettings.edit();
        editor.putBoolean("numeric_keypad_status", numeric_keypad_status);
        editor.apply();
        Log.i(this.TAG, "saveNumericKeypadStatus--success");
    }

    public void saveCoinRestrictionStatus(boolean coin_restriction_status) {
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        SharedPreferences.Editor editor = userSettings.edit();
        editor.putBoolean("coin_restriction_status", coin_restriction_status);
        editor.apply();
        Log.i(this.TAG, "saveCoinRestrictionStatus--success");
    }

    public void saveCartStatus(boolean cart_status) {
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        SharedPreferences.Editor editor = userSettings.edit();
        editor.putBoolean("cart_status", cart_status);
        editor.apply();
        Log.i(this.TAG, "saveCartStatus--success");
    }

    public void saveStandbyStatus(boolean standby_status) {
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        SharedPreferences.Editor editor = userSettings.edit();
        editor.putBoolean("standby_status", standby_status);
        editor.apply();
        Log.i(this.TAG, "standby_status--success");
    }

    public void saveWxpayStatus(boolean cart_status) {
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        SharedPreferences.Editor editor = userSettings.edit();
        editor.putBoolean("wxpay_status", cart_status);
        editor.apply();
        Log.i(this.TAG, "saveWxpayStatus--success");
    }

    public void saveCatyeStatus(boolean cart_status) {
        SharedPreferences userSettings = getSharedPreferences("setting", 0);
        SharedPreferences.Editor editor = userSettings.edit();
        editor.putBoolean("catye_status", cart_status);
        editor.apply();
        Log.i(this.TAG, "saveWxpayStatus--success");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        RebootDialog rebootDialog = this.rebootDialog;
        if (rebootDialog != null) {
            rebootDialog.dismiss();
            this.rebootDialog = null;
        }
        LanguageDialog languageDialog = this.languageDialog;
        if (languageDialog != null) {
            languageDialog.dismiss();
            this.languageDialog = null;
        }
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        super.onDestroy();
    }

    public void start_ItemSetPapermoneyActivity() {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.38
            @Override // java.lang.Runnable
            public void run() {
                Intent intent_Item_coins = new Intent(ItemSetActivity.instance, (Class<?>) ItemSetPapermoneyActivity.class);
                ItemSetActivity.this.startActivity(intent_Item_coins);
                Handler handler2 = new Handler(Looper.getMainLooper());
                handler2.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.38.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (ItemSetPapermoneyActivity.instance != null) {
                            ToastUtil.showToast(ItemSetPapermoneyActivity.instance.context, "Refresh successful");
                        }
                    }
                }, 500L);
            }
        }, 500L);
    }

    public void start_ItemSetCoinsActivity() {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.39
            @Override // java.lang.Runnable
            public void run() {
                Intent intent_Item_coins = new Intent(ItemSetActivity.instance, (Class<?>) ItemSetCoinsActivity.class);
                ItemSetActivity.this.startActivity(intent_Item_coins);
                Handler handler2 = new Handler(Looper.getMainLooper());
                handler2.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetActivity.39.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (ItemSetCoinsActivity.instance != null) {
                            ToastUtil.showToast(ItemSetCoinsActivity.instance.context, "Refresh successful");
                        }
                    }
                }, 500L);
            }
        }, 500L);
    }

    public void CoinRestrictionStatus() {
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_age_com_set /* 2131296766 */:
                Intent intent_age_com = new Intent(this, (Class<?>) ItemSetAgeComActivity.class);
                startActivity(intent_age_com);
                break;
            case R.id.item_error_goods_clean /* 2131296786 */:
                showRebootDialog("confirm clearance card cargo?", 7);
                break;
            case R.id.item_set_app_exit /* 2131296865 */:
                finish();
                break;
            case R.id.item_set_card_set /* 2131296872 */:
                Intent intent_Item_Card = new Intent(this, (Class<?>) ItemSetCardSetActivity.class);
                startActivity(intent_Item_Card);
                break;
            case R.id.item_set_clean /* 2131296878 */:
                Intent intent_Item_Clean = new Intent(this, (Class<?>) ItemSetCleanActivity.class);
                startActivity(intent_Item_Clean);
                break;
            case R.id.item_set_coins /* 2131296881 */:
                Intent intent_Item_coins = new Intent(this, (Class<?>) ItemSetCoinsActivity.class);
                startActivity(intent_Item_coins);
                break;
            case R.id.item_set_coins_balance /* 2131296882 */:
                Intent ItemCoinsBalance = new Intent(this, (Class<?>) ItemCoinsBalanceActivity.class);
                startActivity(ItemCoinsBalance);
                break;
            case R.id.item_set_driver_serial /* 2131296894 */:
                Intent intent_Item_Driver = new Intent(this, (Class<?>) ItemSetDriverSerialActivity.class);
                startActivity(intent_Item_Driver);
                break;
            case R.id.item_set_language /* 2131296921 */:
                Intent intent_Item_Language = new Intent(this, (Class<?>) ItemSetLanguageActivity.class);
                startActivity(intent_Item_Language);
                break;
            case R.id.item_set_language_show /* 2131296923 */:
                Intent intent_language_show = new Intent(this, (Class<?>) ItemSetLanguageShowActivity.class);
                startActivity(intent_language_show);
                break;
            case R.id.item_set_papermoney /* 2131296936 */:
                Intent intent_Item_papermoney = new Intent(this, (Class<?>) ItemSetPapermoneyActivity.class);
                startActivity(intent_Item_papermoney);
                break;
            case R.id.item_set_pay /* 2131296938 */:
                Intent intent_Item_Pay = new Intent(this, (Class<?>) ItemSetPayActivity.class);
                startActivity(intent_Item_Pay);
                break;
            case R.id.item_set_product_arrangement /* 2131296944 */:
                Intent intent_Item_ProductArrangement = new Intent(this, (Class<?>) ItemSetProductArrangementActivity.class);
                startActivity(intent_Item_ProductArrangement);
                break;
            case R.id.item_set_reset /* 2131296955 */:
                showRebootDialog(getResources().getString(R.string.restore_factory), 3);
                break;
            case R.id.item_set_screen /* 2131296965 */:
                Intent intent_Item_Screen = new Intent(this, (Class<?>) ItemSetScreenActivity.class);
                startActivity(intent_Item_Screen);
                break;
            case R.id.item_set_shipping_way /* 2131296968 */:
                Intent intent_shipping_way = new Intent(this, (Class<?>) ItemSetShippingWayActivity.class);
                startActivity(intent_shipping_way);
                break;
            case R.id.item_set_shopping_cart_max_num /* 2131296970 */:
                Intent intent_Item_ShoppingCartMaxNum = new Intent(this, (Class<?>) ItemSetShoppingCartMaxNumActivity.class);
                startActivity(intent_Item_ShoppingCartMaxNum);
                break;
        }
    }

    public void showRebootDialog(String msg, int style) {
        RebootDialog rebootDialog = this.rebootDialog;
        if (rebootDialog != null) {
            rebootDialog.dismiss();
            this.rebootDialog = null;
        }
        RebootDialog rebootDialog2 = new RebootDialog(this, style);
        this.rebootDialog = rebootDialog2;
        rebootDialog2.setCancelable(false);
        this.rebootDialog.show();
        this.rebootDialog.setReboot_msg(msg);
    }

    public void showLanguageDialog() {
        LanguageDialog languageDialog = this.languageDialog;
        if (languageDialog != null) {
            languageDialog.dismiss();
            this.languageDialog = null;
        }
        LanguageDialog languageDialog2 = new LanguageDialog(this);
        this.languageDialog = languageDialog2;
        languageDialog2.setCancelable(false);
        this.languageDialog.show();
    }
}
