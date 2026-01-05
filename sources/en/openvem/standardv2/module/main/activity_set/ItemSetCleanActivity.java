package en.openvem.standardv2.module.main.activity_set;

import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.dialog.CleanDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.ItemSetCleanPresenter;
import en.openvem.standardv2.ui.ItemSetCleanView;
import en.openvem.standardv2.utils.DataCleanManager;
import en.openvem.standardv2.utils.StringUtil;
import en.openvem.standardv3.R;
import java.io.File;

/* loaded from: classes3.dex */
public class ItemSetCleanActivity extends AppCompatActivity implements View.OnClickListener, ItemSetCleanView {
    private String TAG = getClass().getSimpleName();
    private CleanDialog cleanDialog;
    private ItemSetCleanPresenter itemSetCleanPresenter;

    @BindView(R.id.item_set_clean_app_exit)
    LinearLayout item_set_clean_app_exit;

    @BindView(R.id.ll_ad_data_clean)
    LinearLayout ll_ad_data_clean;

    @BindView(R.id.ll_ad_data_clean_size)
    TextView ll_ad_data_clean_size;

    @BindView(R.id.ll_ad_photo_clean)
    LinearLayout ll_ad_photo_clean;

    @BindView(R.id.ll_goods_photo_clean)
    LinearLayout ll_goods_photo_clean;

    @BindView(R.id.ll_log_clean)
    LinearLayout ll_log_clean;

    @BindView(R.id.ll_log_clean_size)
    TextView ll_log_clean_size;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_clean);
        ButterKnife.bind(this);
        this.itemSetCleanPresenter = new ItemSetCleanPresenter(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        initMediaData();
        Log.i(this.TAG, "onResume");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        dismissCleanDialog();
        this.itemSetCleanPresenter.clearData();
    }

    public void initView() {
        this.item_set_clean_app_exit.setOnClickListener(this);
        this.ll_ad_data_clean.setOnClickListener(this);
        this.ll_ad_photo_clean.setOnClickListener(this);
        this.ll_goods_photo_clean.setOnClickListener(this);
        this.ll_log_clean.setOnClickListener(this);
    }

    @Override // en.openvem.standardv2.ui.ItemSetCleanView
    public void initMediaData() {
        String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.MOVE;
        File appDir = new File(move);
        if (!appDir.exists()) {
            appDir.mkdirs();
            Log.e(this.TAG, appDir + "ddd:::");
        } else {
            Log.e(this.TAG, appDir + "================ddd:::");
        }
        String logcat = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.ERROR;
        File logcatDir = new File(logcat);
        if (!logcatDir.exists()) {
            logcatDir.mkdirs();
            Log.e(this.TAG, logcatDir + "ddd:::");
        } else {
            Log.e(this.TAG, logcatDir + "================ddd:::");
        }
        try {
            Long size = Long.valueOf(DataCleanManager.getFolderSize(appDir));
            Long move_size = Long.valueOf((size.longValue() / 1024) / 1024);
            this.ll_ad_data_clean_size.setText(StringUtil.keepTwoDecimalPlaces(move_size.longValue()) + "M");
            Long logcat_size = Long.valueOf((DataCleanManager.getFolderSize(logcatDir) / 1024) / 1024);
            this.ll_log_clean_size.setText(StringUtil.keepTwoDecimalPlaces(logcat_size.longValue()) + "M");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_set_clean_app_exit /* 2131296879 */:
                finish();
                break;
            case R.id.ll_ad_data_clean /* 2131297038 */:
                this.itemSetCleanPresenter.adDataClean();
                break;
            case R.id.ll_log_clean /* 2131297046 */:
                this.itemSetCleanPresenter.logDataClean();
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.ItemSetCleanView
    public void cleanMediaData(String file) {
        try {
            DataCleanManager.deleteFolderFile(file, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.ui.ItemSetCleanView
    public void showCleanDialog(String msg) {
        if (this.cleanDialog == null) {
            CleanDialog cleanDialog = new CleanDialog(this);
            this.cleanDialog = cleanDialog;
            cleanDialog.setCancelable(false);
        }
        this.cleanDialog.setShowMsg(msg);
        if (!this.cleanDialog.isShowing()) {
            this.cleanDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.ItemSetCleanView
    public void showCleanResultDialog(String msg) {
        if (this.cleanDialog == null) {
            CleanDialog cleanDialog = new CleanDialog(this);
            this.cleanDialog = cleanDialog;
            cleanDialog.setCancelable(false);
        }
        this.cleanDialog.setDismissMsg(msg);
        if (!this.cleanDialog.isShowing()) {
            this.cleanDialog.show();
        }
    }

    @Override // en.openvem.standardv2.ui.ItemSetCleanView
    public void dismissCleanDialog() {
        CleanDialog cleanDialog = this.cleanDialog;
        if (cleanDialog != null) {
            cleanDialog.dismiss();
            this.cleanDialog = null;
        }
    }
}
