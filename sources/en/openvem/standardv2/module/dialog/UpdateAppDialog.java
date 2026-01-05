package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.utils.DownloadUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.File;

/* loaded from: classes3.dex */
public class UpdateAppDialog extends Dialog implements View.OnClickListener {
    private TextView app_update_sure;
    private Context context;
    private Handler handler;
    private ProgressBar update_progressBar;
    private String url;

    public UpdateAppDialog(Context context, String url) {
        super(context, R.style.loadingDialogStyle);
        this.url = url;
        this.context = context;
        this.handler = new Handler(Looper.myLooper());
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_app_update);
        this.app_update_sure = (TextView) findViewById(R.id.app_update_sure);
        TextView app_update_cancel = (TextView) findViewById(R.id.app_update_cancel);
        TextView tv_app_update_msg = (TextView) findViewById(R.id.tv_app_update_msg);
        this.update_progressBar = (ProgressBar) findViewById(R.id.update_progressBar);
        tv_app_update_msg.setText("检测到新版本，需要更新吗？");
        Log.e("UpdateAppDialog", "onCreate");
        app_update_cancel.setOnClickListener(this);
        this.app_update_sure.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.app_update_cancel /* 2131296355 */:
                dismiss();
                break;
            case R.id.app_update_sure /* 2131296356 */:
                String bootpicture = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.APK_DOWNLOAD;
                File bootpictureDir = new File(bootpicture);
                if (!bootpictureDir.exists()) {
                    bootpictureDir.mkdirs();
                    Log.e("UpdateAppDialog", bootpicture + "ddd:::");
                } else {
                    Log.e("UpdateAppDialog", bootpicture + "================ddd:::");
                }
                DownloadUtil.get().download(this.url, ConfigUtil.APK_DOWNLOAD, new DownloadUtil.OnDownloadListener() { // from class: en.openvem.standardv2.module.dialog.UpdateAppDialog.1
                    @Override // en.openvem.standardv2.utils.DownloadUtil.OnDownloadListener
                    public void onDownloadSuccess(final File str) {
                        UpdateAppDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.UpdateAppDialog.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                ToastUtil.showToast(UpdateAppDialog.this.context, "下载完成");
                                UpdateAppDialog.this.update_progressBar.setVisibility(4);
                                Intent intent = new Intent("android.intent.action.VIEW");
                                intent.setDataAndType(Uri.fromFile(str), "application/vnd.android.package-archive");
                                UpdateAppDialog.this.context.startActivity(intent);
                            }
                        });
                    }

                    @Override // en.openvem.standardv2.utils.DownloadUtil.OnDownloadListener
                    public void onDownloading(final int progress) {
                        UpdateAppDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.UpdateAppDialog.1.2
                            @Override // java.lang.Runnable
                            public void run() {
                                UpdateAppDialog.this.app_update_sure.setClickable(false);
                                UpdateAppDialog.this.update_progressBar.setVisibility(0);
                                UpdateAppDialog.this.update_progressBar.setProgress(progress);
                            }
                        });
                    }

                    @Override // en.openvem.standardv2.utils.DownloadUtil.OnDownloadListener
                    public void onDownloadFailed() {
                        UpdateAppDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.UpdateAppDialog.1.3
                            @Override // java.lang.Runnable
                            public void run() {
                                ToastUtil.showToast(UpdateAppDialog.this.context, "下载失败");
                            }
                        });
                    }
                });
                break;
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e("UpdateAppDialog", "dismiss");
    }
}
