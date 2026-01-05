package en.openvem.standardv2.utils;

import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import en.openvem.standardv2.okhttp.OkHttpManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import okhttp3.Response;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes3.dex */
public class DownloadUtil {
    private static DownloadUtil downloadUtil;

    public interface OnDownloadListener {
        void onDownloadFailed();

        void onDownloadSuccess(File str);

        void onDownloading(int progress);
    }

    public static DownloadUtil get() {
        if (downloadUtil == null) {
            downloadUtil = new DownloadUtil();
        }
        return downloadUtil;
    }

    private DownloadUtil() {
    }

    public void download(final String url, final String saveDir, final OnDownloadListener listener) {
        if (TextUtils.isEmpty(url) || !Patterns.WEB_URL.matcher(url.toString()).matches()) {
            return;
        }
        OkHttpManager.getInstance().downloadFile(url, new OkHttpManager.Fun5() { // from class: en.openvem.standardv2.utils.DownloadUtil.1
            /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:18:0x006f -> B:58:0x008d). Please report as a decompilation issue!!! */
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun5
            public void onResponse(Response response) throws IOException {
                InputStream is = null;
                byte[] buf = new byte[2048];
                FileOutputStream fos = null;
                try {
                    try {
                        try {
                            String savePath = DownloadUtil.this.isExistDir(saveDir);
                            is = response.body().byteStream();
                            long total = response.body().contentLength();
                            File file = new File(savePath, DownloadUtil.this.getNameFromUrl(url));
                            fos = new FileOutputStream(file);
                            long sum = 0;
                            while (true) {
                                int len = is.read(buf);
                                if (len == -1) {
                                    break;
                                }
                                fos.write(buf, 0, len);
                                sum += len;
                                int progress = (int) (((sum * 1.0f) / total) * 100.0f);
                                listener.onDownloading(progress);
                            }
                            fos.flush();
                            listener.onDownloadSuccess(file);
                            if (is != null) {
                                try {
                                    is.close();
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                            fos.close();
                        } finally {
                        }
                    } catch (Exception e2) {
                        listener.onDownloadFailed();
                        if (is != null) {
                            try {
                                is.close();
                            } catch (IOException e3) {
                                e3.printStackTrace();
                            }
                        }
                        if (fos != null) {
                            fos.close();
                        }
                    }
                } catch (IOException e4) {
                    e4.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun5
            public void onError() {
                listener.onDownloadFailed();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String isExistDir(String saveDir) throws IOException {
        if (Environment.getExternalStorageState().equals("mounted")) {
            File downloadFile = new File(Environment.getExternalStorageDirectory(), saveDir);
            if (!downloadFile.mkdirs()) {
                downloadFile.createNewFile();
            }
            String savePath = downloadFile.getAbsolutePath();
            Log.e("savePath", savePath);
            return savePath;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getNameFromUrl(String url) {
        return url.substring(url.lastIndexOf(MqttTopic.TOPIC_LEVEL_SEPARATOR) + 1);
    }
}
