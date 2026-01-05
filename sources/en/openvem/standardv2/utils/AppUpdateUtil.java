package en.openvem.standardv2.utils;

import ZtlApi.ZtlManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Environment;
import android.util.Log;
import en.openvem.standardv2.BuildConfig;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.PublishMqttData;
import en.openvem.standardv2.service.ClientEntry;
import en.openvem.standardv2.utils.DownloadUtil;
import java.io.File;

/* loaded from: classes3.dex */
public class AppUpdateUtil {
    private static AppUpdateUtil instance;
    private String TAG = "AppUpdateUtil";
    private int pro = 0;
    private boolean isUpdating = false;

    public static AppUpdateUtil getInstance() {
        if (instance == null) {
            instance = new AppUpdateUtil();
        }
        return instance;
    }

    public String getVersion(Context context) throws PackageManager.NameNotFoundException {
        try {
            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageInfo(context.getPackageName(), 0);
            String version = info.versionName;
            return version;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public void updateApp(final Context context, final String md5, String url, final String require_version, final String version, final String number) throws PackageManager.NameNotFoundException {
        String cur_version = getVersion(context);
        Log.d(this.TAG, "cur_version:" + cur_version);
        if (!cur_version.equals(require_version)) {
            try {
                String msg = PublishMqttData.createAppUpload(context, number, require_version, version, "4", ConfigUtil.WX_FACE_YONG_UNKNOW, "当前版本不是待升级版本");
                ClientEntry.getInstance().publish(msg);
                return;
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }
        if (this.isUpdating) {
            try {
                String msg2 = PublishMqttData.createAppUpload(context, number, require_version, version, "4", ConfigUtil.WX_FACE_YONG_UNKNOW, "在升级中，请不要重复下发");
                ClientEntry.getInstance().publish(msg2);
                return;
            } catch (Exception e2) {
                e2.printStackTrace();
                return;
            }
        }
        String bootpicture = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.APK_DOWNLOAD;
        File bootpictureDir = new File(bootpicture);
        if (!bootpictureDir.exists()) {
            bootpictureDir.mkdirs();
            Log.e("UpdateAppDialog", bootpicture + "ddd:::");
        } else {
            Log.e("UpdateAppDialog", bootpicture + "================ddd:::");
        }
        this.pro = 0;
        this.isUpdating = true;
        try {
            DataCleanManager.cleanCustomCache(ConfigUtil.APK_DOWNLOAD);
        } catch (Exception e3) {
            e3.printStackTrace();
        }
        DownloadUtil.get().download(url, ConfigUtil.APK_DOWNLOAD, new DownloadUtil.OnDownloadListener() { // from class: en.openvem.standardv2.utils.AppUpdateUtil.1
            @Override // en.openvem.standardv2.utils.DownloadUtil.OnDownloadListener
            public void onDownloadSuccess(final File str) {
                String fileMd5;
                String path = str.getAbsolutePath();
                Log.d(AppUpdateUtil.this.TAG, "onDownloadSuccess：" + path);
                AppUpdateUtil.this.isUpdating = false;
                try {
                    fileMd5 = MD5Util.getFileMD5(str);
                    Log.d(AppUpdateUtil.this.TAG, "md5:" + fileMd5);
                } catch (Exception e4) {
                    e4.printStackTrace();
                }
                if (!md5.equals(fileMd5)) {
                    String msg3 = PublishMqttData.createAppUpload(context, number, require_version, version, "4", AppUpdateUtil.this.pro + "", "文件下载完成,md5校验失败");
                    ClientEntry.getInstance().publish(msg3);
                    return;
                }
                String msg4 = PublishMqttData.createAppUpload(context, number, require_version, version, "3", AppUpdateUtil.this.pro + "", str.getName() + "下载完成");
                ClientEntry.getInstance().publish(msg4);
                ZtlManager.GetInstance().installAppAndStartUp(path, BuildConfig.APPLICATION_ID);
            }

            @Override // en.openvem.standardv2.utils.DownloadUtil.OnDownloadListener
            public void onDownloading(final int progress) {
                if (AppUpdateUtil.this.pro != progress) {
                    AppUpdateUtil.this.pro = progress;
                    try {
                        String msg3 = PublishMqttData.createAppUpload(context, number, require_version, version, ConfigUtil.WX_FACE_YONG_NOT, AppUpdateUtil.this.pro + "", "apk下载中");
                        ClientEntry.getInstance().publish(msg3);
                    } catch (Exception e4) {
                        e4.printStackTrace();
                    }
                }
                Log.d(AppUpdateUtil.this.TAG, "onDownloading：" + progress);
            }

            @Override // en.openvem.standardv2.utils.DownloadUtil.OnDownloadListener
            public void onDownloadFailed() {
                try {
                    String msg3 = PublishMqttData.createAppUpload(context, number, require_version, version, "4", AppUpdateUtil.this.pro + "", "apk下载失败");
                    ClientEntry.getInstance().publish(msg3);
                } catch (Exception e4) {
                    e4.printStackTrace();
                }
                AppUpdateUtil.this.isUpdating = false;
                Log.d(AppUpdateUtil.this.TAG, "onDownloadFailed：");
            }
        });
    }
}
