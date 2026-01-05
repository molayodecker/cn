package en.openvem.standardv2.module.dialog;

import ZtlApi.ZtlManager;
import android.app.AlarmManager;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Process;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.main.activity_set.ItemReplenishmentActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.MD5Util;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.Map;
import okhttp3.RequestBody;
import org.eclipse.paho.client.mqttv3.internal.ClientDefaults;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class RebootDialog extends Dialog {
    public static final int REBOOT = 1;
    public static final int RESTORE_FACTORY = 3;
    public static final int SHUTDOWN = 2;
    public static final int UPDATE_BATCH = 6;
    public static final int UPDATE_BOX = 4;
    public static final int UPDATE_ClEAN = 7;
    public static final int UPDATE_LAYER = 5;
    private String TAG;
    private Context context;
    private Map<String, Object> data;
    private TextView reboot_msg;
    private int style;

    public RebootDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
    }

    public RebootDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.data = data;
        this.context = context;
    }

    public RebootDialog(Context context, int style) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        this.style = style;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_reboot);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        TextView dialog_reboot_cancel = (TextView) findViewById(R.id.dialog_reboot_cancel);
        this.reboot_msg = (TextView) findViewById(R.id.reboot_msg);
        dialog_reboot_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.RebootDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                RebootDialog.this.dismiss();
            }
        });
        TextView dialog_reboot_sure = (TextView) findViewById(R.id.dialog_reboot_sure);
        dialog_reboot_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.RebootDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws JSONException, InterruptedException, IOException {
                switch (RebootDialog.this.style) {
                    case 1:
                        RebootDialog.this.reBoot3();
                        break;
                    case 2:
                        RebootDialog.this.shutDown();
                        break;
                    case 3:
                        RebootDialog.this.restore_Install();
                        break;
                    case 4:
                        if (RebootDialog.this.context instanceof ItemReplenishmentActivity) {
                            ((ItemReplenishmentActivity) RebootDialog.this.context).itemReplenishmentPresenter.updateBox();
                        }
                        RebootDialog.this.dismiss();
                        break;
                    case 5:
                        if (RebootDialog.this.context instanceof ItemReplenishmentActivity) {
                            ((ItemReplenishmentActivity) RebootDialog.this.context).itemReplenishmentPresenter.updateLayer();
                        }
                        RebootDialog.this.dismiss();
                        break;
                    case 6:
                        if (RebootDialog.this.context instanceof ItemReplenishmentActivity) {
                            ((ItemReplenishmentActivity) RebootDialog.this.context).itemReplenishmentPresenter.updateBatch();
                        }
                        RebootDialog.this.dismiss();
                        break;
                    case 7:
                        RebootDialog.this.clearFloorFault();
                        break;
                }
            }
        });
        Log.e("RebootDialog", "onCreate");
    }

    public void setReboot_msg(String msg) {
        this.reboot_msg.setText(msg);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e("RebootDialog", "dismiss");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reBoot3() throws InterruptedException, IOException {
        try {
            ZtlManager.GetInstance().reboot(1);
            Log.v(this.TAG, "root Runtime->reboot");
            Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c", "reboot "});
            proc.waitFor();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shutDown() {
        try {
            ZtlManager.GetInstance().shutdown();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearFloorFault() {
        JSONObject boot = new JSONObject();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CLEAR_FLOOR_FAULT, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.RebootDialog.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                Log.e(RebootDialog.this.TAG, jsonObject.toString());
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(RebootDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(RebootDialog.this.context, msg);
                        return;
                    }
                    int status = DataUtil.updateCodeOnKey(RebootDialog.this.context, ConfigUtil.WX_FACE_YONG_NOT, 1);
                    if (status == 0) {
                        ToastUtil.showToast(RebootDialog.this.context, "Clear lanes of failed or unstuck goods");
                    } else {
                        RebootDialog.this.dismiss();
                        ToastUtil.showToast(RebootDialog.this.context, "Clear success");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(RebootDialog.this.context, "Please clear with the net");
                Log.e(RebootDialog.this.TAG, "clearFloorFault ->网络错误");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restore_Install() throws JSONException {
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
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.RESTORE_INSTALL, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.RebootDialog.4
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(RebootDialog.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ToastUtil.showToast(RebootDialog.this.context, msg);
                    } else {
                        DataSql dataSql = new DataSql(RebootDialog.this.context);
                        dataSql.deleteTb();
                        dataSql.Close();
                        RebootDialog.this.reboot_App();
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(RebootDialog.this.context, "network error");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reboot_App() {
        MyApplication.getInstance().exit();
        Intent mStartActivity = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        PendingIntent restartIntent = PendingIntent.getActivity(this.context, 123456, mStartActivity, ClientDefaults.MAX_MSG_SIZE);
        AlarmManager mgr = (AlarmManager) this.context.getSystemService(NotificationCompat.CATEGORY_ALARM);
        mgr.set(1, System.currentTimeMillis() + 1000, restartIntent);
        Process.killProcess(Process.myPid());
        System.exit(1);
    }
}
