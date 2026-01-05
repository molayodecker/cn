package en.openvem.standardv2.module.main.activity_set;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.dialog.UpdateAppDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.DateUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import org.apache.http.cookie.ClientCookie;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ItemAppUpdateActivity extends AppCompatActivity implements View.OnClickListener {

    @BindView(R.id.item_app_update_exit)
    LinearLayout item_app_update_exit;

    @BindView(R.id.tv_app_update_date)
    TextView tv_app_update_date;

    @BindView(R.id.tv_app_update_date_sure)
    TextView tv_app_update_date_sure;

    @BindView(R.id.tv_app_update_version)
    TextView tv_app_update_version;
    private String TAG = getClass().getSimpleName();
    private UpdateAppDialog updateAppDialog = null;
    private String version = "";

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_update);
        ButterKnife.bind(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.i(this.TAG, "onDestroy");
        UpdateAppDialog updateAppDialog = this.updateAppDialog;
        if (updateAppDialog != null) {
            updateAppDialog.dismiss();
            this.updateAppDialog = null;
        }
        MyApplication.getInstance().removeActivity(this);
    }

    public void initView() {
        this.item_app_update_exit.setOnClickListener(this);
        this.tv_app_update_date_sure.setOnClickListener(this);
        this.version = getVersion();
        this.tv_app_update_version.setText(getResources().getString(R.string.version_cour, this.version));
        this.tv_app_update_date.setText(getResources().getString(R.string.version_update_date, getAppUpdateTime()));
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_app_update_exit /* 2131296768 */:
                finish();
                break;
            case R.id.tv_app_update_date_sure /* 2131297505 */:
                postCheckAppUpdate(this.version);
                break;
        }
    }

    public String getVersion() throws PackageManager.NameNotFoundException {
        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(getPackageName(), 0);
            String version = info.versionName;
            return version;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public String getAppUpdateTime() throws PackageManager.NameNotFoundException {
        String time = "";
        try {
            PackageManager packageManager = getApplicationContext().getPackageManager();
            PackageInfo packageInfo = packageManager.getPackageInfo(getPackageName(), 0);
            long firstInstallTime = packageInfo.firstInstallTime;
            long lastUpdateTime = packageInfo.lastUpdateTime;
            time = DateUtil.getStrTime(lastUpdateTime + "");
            Log.e(this.TAG, "first install time : " + firstInstallTime + " last update time :" + lastUpdateTime);
            return time;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return time;
        }
    }

    public void postCheckAppUpdate(final String app_version) {
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.APP_LASTED_VERSION, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_set.ItemAppUpdateActivity.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int json_code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ItemAppUpdateActivity.this.TAG, jsonObject.toString());
                    if (json_code == 1) {
                        jsonObject.getJSONObject("data").getString("name");
                        String version = jsonObject.getJSONObject("data").getString(ClientCookie.VERSION_ATTR);
                        String download_url = jsonObject.getJSONObject("data").getString("download_url");
                        int compareVersion = DataUtil.compareVersion(version, app_version);
                        if (compareVersion > 0) {
                            ItemAppUpdateActivity.this.update_dialogshow(download_url);
                        } else {
                            ToastUtil.showToast(ItemAppUpdateActivity.this, "The current version is the latest");
                        }
                        return;
                    }
                    ToastUtil.showToast(ItemAppUpdateActivity.this, msg);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(ItemAppUpdateActivity.this, "Request network error");
            }
        });
    }

    public void update_dialogshow(String url) {
        UpdateAppDialog updateAppDialog = this.updateAppDialog;
        if (updateAppDialog != null) {
            updateAppDialog.dismiss();
            this.updateAppDialog = null;
        }
        UpdateAppDialog updateAppDialog2 = new UpdateAppDialog(this, url);
        this.updateAppDialog = updateAppDialog2;
        updateAppDialog2.setCancelable(false);
        this.updateAppDialog.show();
        Display display = getWindowManager().getDefaultDisplay();
        WindowManager.LayoutParams params = this.updateAppDialog.getWindow().getAttributes();
        params.width = (display.getWidth() / R2.attr.flow_firstHorizontalBias) * 180;
        params.height = (display.getWidth() / R2.attr.flow_firstHorizontalBias) * 124;
        this.updateAppDialog.getWindow().setAttributes(params);
    }
}
