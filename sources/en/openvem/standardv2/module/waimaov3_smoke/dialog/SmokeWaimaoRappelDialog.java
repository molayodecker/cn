package en.openvem.standardv2.module.waimaov3_smoke.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android_serialport_api.age.AgeMode;
import android_serialport_api.age.AgeSerialPortUtil;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.ui.AgeUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import passport.tw.com.util.PassUtil;

/* loaded from: classes.dex */
public class SmokeWaimaoRappelDialog extends Dialog {
    private String TAG;
    private boolean cart_status;
    private Context context;
    private boolean isOldAge;
    private boolean isOption;
    private TextView petit_parpel;
    private TextView petit_parpel_msg;
    private TextView petit_parpel_notice;
    private int pos;
    private ConstraintLayout rappel_age;
    private ImageView rappel_age_exit;
    private ImageView rappel_age_img;
    private TextView rappel_age_reScan;
    private TextView rappel_age_title;
    private ConstraintLayout rappel_content;
    private ImageView rappel_exit;
    private TextView rappel_scan_id;
    private TextView rappel_scan_time;
    private Timer timer;
    private Timer timer_fail;
    private int times;
    private View view;

    static /* synthetic */ int access$410(SmokeWaimaoRappelDialog x0) {
        int i = x0.times;
        x0.times = i - 1;
        return i;
    }

    public SmokeWaimaoRappelDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.isOption = false;
        this.context = context;
        initView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
        try {
            if (!EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().register(this);
            }
            AgeSerialPortUtil.getInstance().sendSerialPort(AgeSerialPortUtil.LED_ON);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = this.timer_fail;
        if (timer2 != null) {
            timer2.cancel();
            this.timer_fail = null;
        }
        this.isOption = false;
        M810xSerialPortUtil.getInstance().removeCmd(M810xSerialPortUtil.com_get_age);
        try {
            if (EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().unregister(this);
            }
            AgeSerialPortUtil.getInstance().sendSerialPort(AgeSerialPortUtil.LED_OFF);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e(this.TAG, "dismiss");
    }

    public void setPos(int pos, boolean isOldAge, View view, boolean cart_status) {
        this.pos = pos;
        this.isOldAge = isOldAge;
        this.view = view;
        this.cart_status = cart_status;
        this.isOption = true;
        M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_get_age);
        M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_get_age)), false);
    }

    public void initView() {
        setContentView(R.layout.smoke_dialog_petit_rappel);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.petit_parpel = (TextView) findViewById(R.id.petit_parpel);
        this.petit_parpel_msg = (TextView) findViewById(R.id.petit_parpel_msg);
        this.petit_parpel_notice = (TextView) findViewById(R.id.petit_parpel_notice);
        this.rappel_scan_id = (TextView) findViewById(R.id.rappel_scan_id);
        this.rappel_scan_time = (TextView) findViewById(R.id.rappel_scan_time);
        this.rappel_exit = (ImageView) findViewById(R.id.rappel_exit);
        this.rappel_content = (ConstraintLayout) findViewById(R.id.rappel_content);
        this.rappel_age = (ConstraintLayout) findViewById(R.id.rappel_age);
        this.rappel_age_title = (TextView) findViewById(R.id.rappel_age_title);
        this.rappel_age_img = (ImageView) findViewById(R.id.rappel_age_img);
        this.rappel_age_reScan = (TextView) findViewById(R.id.rappel_age_reScan);
        this.rappel_age_exit = (ImageView) findViewById(R.id.rappel_age_exit);
        this.rappel_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeWaimaoRappelDialog.this.dismiss();
            }
        });
        this.rappel_age_exit.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SmokeWaimaoRappelDialog.this.dismiss();
            }
        });
        this.rappel_age_reScan.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SmokeWaimaoRappelDialog.this.rappel_content.setVisibility(0);
                SmokeWaimaoRappelDialog.this.rappel_age.setVisibility(8);
                SmokeWaimaoRappelDialog.this.isOption = true;
                if (SmokeWaimaoRappelDialog.this.timer_fail != null) {
                    SmokeWaimaoRappelDialog.this.timer_fail.cancel();
                    SmokeWaimaoRappelDialog.this.timer_fail = null;
                }
            }
        });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getMqttMessage(AgeMode ageMode) throws IOException, NumberFormatException {
        if (this.isOption) {
            this.isOption = false;
            showAgeResult(ageMode.getAge());
        }
    }

    public void initLanguageView() {
        String petit_parpel_ = Language.getProperties_new("petit_parpel_" + ConfigUtil.select_Language);
        this.petit_parpel.setText(petit_parpel_);
        DataSql dataSql = new DataSql(this.context);
        try {
            dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER18, ConfigData.CONFIG_TRUE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        dataSql.Close();
        String litAge = PassUtil.getInstance().litAge;
        String petit_parpel_msg_ = "";
        if (!TextUtils.isEmpty(litAge)) {
            switch (litAge) {
                case "15":
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg15_" + ConfigUtil.select_Language);
                    break;
                case "16":
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg16_" + ConfigUtil.select_Language);
                    break;
                case "17":
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg17_" + ConfigUtil.select_Language);
                    break;
                case "18":
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg_" + ConfigUtil.select_Language);
                    break;
                case "19":
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg19_" + ConfigUtil.select_Language);
                    break;
                case "20":
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg20_" + ConfigUtil.select_Language);
                    break;
                case "22":
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg22_" + ConfigUtil.select_Language);
                    break;
                default:
                    petit_parpel_msg_ = Language.getProperties_new("petit_parpel_msg21_" + ConfigUtil.select_Language);
                    break;
            }
        }
        this.petit_parpel_msg.setText(petit_parpel_msg_);
        String petit_parpel_notice_ = Language.getProperties_new("petit_parpel_notice_" + ConfigUtil.select_Language);
        this.petit_parpel_notice.setText(petit_parpel_notice_);
        String rappel_scan_id_ = Language.getProperties_new("rappel_scan_id_" + ConfigUtil.select_Language);
        this.rappel_scan_id.setText(rappel_scan_id_);
        String rappel_rescan_ = Language.getProperties_new("rappel_rescan_" + ConfigUtil.select_Language);
        this.rappel_age_reScan.setText(rappel_rescan_);
        this.rappel_content.setVisibility(0);
        this.rappel_age.setVisibility(8);
        startTimer(90, true);
    }

    private void showAgeResult(int age) throws IOException, NumberFormatException {
        DataSql dataSql = new DataSql(this.context);
        String age18_open = "";
        try {
            age18_open = dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER18, ConfigData.CONFIG_TRUE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        dataSql.Close();
        Log.e(this.TAG, "age18_open:" + age18_open);
        this.rappel_content.setVisibility(8);
        this.rappel_age.setVisibility(0);
        String litAge = PassUtil.getInstance().litAge;
        if (!TextUtils.isEmpty(litAge)) {
            try {
                int cur_age = Integer.parseInt(litAge);
                init21Age(age, cur_age);
                return;
            } catch (Exception e2) {
                init21Age(age, 21);
                e2.printStackTrace();
                return;
            }
        }
        init21Age(age, 21);
    }

    private void init21Age(int age, int cur_age) throws IOException {
        if (age < cur_age) {
            this.rappel_age_reScan.setVisibility(0);
            this.rappel_age_exit.setVisibility(0);
            String fail_ = Language.getProperties_new("fail_" + ConfigUtil.select_Language);
            this.rappel_age_title.setText(fail_);
            this.rappel_age_img.setImageResource(R.drawable.pay_fault);
            this.rappel_age_title.setTextColor(Color.parseColor("#ffff1d2d"));
            startTimer_fail();
            return;
        }
        this.rappel_age_img.setImageResource(R.drawable.pay_success);
        this.rappel_age_reScan.setVisibility(8);
        this.rappel_age_exit.setVisibility(8);
        String pass_ = Language.getProperties_new("pass_" + ConfigUtil.select_Language);
        this.rappel_age_title.setText(pass_);
        this.rappel_age_title.setTextColor(Color.parseColor("#ff3db916"));
        startTimer(1, false);
    }

    private void startTimer_fail() {
        Timer timer = this.timer_fail;
        if (timer != null) {
            timer.cancel();
            this.timer_fail = null;
        }
        this.timer_fail = new Timer();
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelDialog.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeWaimaoRappelDialog.this.isOption = true;
            }
        }, 300L);
    }

    private void startTimer(int t, final boolean isShow) {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.timer = new Timer();
        this.times = t;
        if (isShow) {
            this.rappel_scan_time.setText(this.times + "s");
        }
        this.timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelDialog.5
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeWaimaoRappelDialog.access$410(SmokeWaimaoRappelDialog.this);
                M810xSerialPortUtil.getInstance().setCom_send_type(M810xSerialPortUtil.com_get_age);
                M810xSerialPortUtil.getInstance().sendSerialPort(DataUtil.getBufHexStr(DataUtil.getSendBuf(M810xSerialPortUtil.com_get_age)), false);
                if (SmokeWaimaoRappelDialog.this.context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) SmokeWaimaoRappelDialog.this.context).handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelDialog.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SmokeWaimaoRappelDialog.this.times < 0) {
                                if (SmokeWaimaoRappelDialog.this.timer != null) {
                                    SmokeWaimaoRappelDialog.this.timer.cancel();
                                    SmokeWaimaoRappelDialog.this.timer = null;
                                }
                                if (!isShow) {
                                    if (SmokeWaimaoRappelDialog.this.isOldAge) {
                                        if (SmokeWaimaoRappelDialog.this.context instanceof SmokeWaimaoV3Activity) {
                                            ((SmokeWaimaoV3Activity) SmokeWaimaoRappelDialog.this.context).waimaoHome.showDialogAge(SmokeWaimaoRappelDialog.this.pos, SmokeWaimaoRappelDialog.this.view, SmokeWaimaoRappelDialog.this.cart_status);
                                        }
                                    } else if (SmokeWaimaoRappelDialog.this.context instanceof SmokeWaimaoV3Activity) {
                                        if (!SmokeWaimaoRappelDialog.this.cart_status) {
                                            ((SmokeWaimaoV3Activity) SmokeWaimaoRappelDialog.this.context).waimaoHome.waimaoHomePresenter.showBuyDialog(SmokeWaimaoRappelDialog.this.pos);
                                        } else if (SmokeWaimaoRappelDialog.this.pos == -1) {
                                            ((SmokeWaimaoV3Activity) SmokeWaimaoRappelDialog.this.context).waimaoHome.Cart_VerifyAge_callback();
                                        } else {
                                            ((SmokeWaimaoV3Activity) SmokeWaimaoRappelDialog.this.context).waimaoHome.waimaoHomePresenter.addWaiMao(SmokeWaimaoRappelDialog.this.pos, SmokeWaimaoRappelDialog.this.view);
                                        }
                                    }
                                    AgeUtil.getInstance().avd_age_time = System.currentTimeMillis();
                                }
                                SmokeWaimaoRappelDialog.this.dismiss();
                                return;
                            }
                            SmokeWaimaoRappelDialog.this.rappel_scan_time.setText(SmokeWaimaoRappelDialog.this.times + "s");
                        }
                    });
                }
            }
        }, 1000L, 1000L);
    }
}
