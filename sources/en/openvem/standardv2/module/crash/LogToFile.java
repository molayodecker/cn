package en.openvem.standardv2.module.crash;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.utils.TimeUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes3.dex */
public class LogToFile {
    private static final char DEBUG = 'd';
    private static final char ERROR = 'e';
    private static final char INFO = 'i';
    public static final String LOG_ALL = "log_all";
    public static final String LOG_COM = "log_com";
    public static final String LOG_SERVICE = "log_service";
    private static final char VERBOSE = 'v';
    private static final char WARN = 'w';
    private static String TAG = "LogToFile";
    private static String logPath = null;
    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US);
    private static Date date = new Date();

    public static void init(Context context) {
        logPath = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.ERROR + TimeUtil.getYear() + MqttTopic.TOPIC_LEVEL_SEPARATOR + TimeUtil.getMonth() + MqttTopic.TOPIC_LEVEL_SEPARATOR + TimeUtil.getDate() + MqttTopic.TOPIC_LEVEL_SEPARATOR;
    }

    private static String getFilePath(Context context) {
        if ("mounted".equals("mounted") || !Environment.isExternalStorageRemovable()) {
            return context.getExternalFilesDir(null).getPath();
        }
        return context.getFilesDir().getPath();
    }

    public static void v(String tag, String msg, String filename) throws IOException {
        if (tag.equals(LOG_COM)) {
            if (!ConfigUtil.log_com.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(VERBOSE, tag, msg, filename);
            }
        } else if (tag.equals(LOG_SERVICE)) {
            if (!ConfigUtil.log_service.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(VERBOSE, tag, msg, filename);
            }
        } else if (tag.equals(LOG_ALL) && !ConfigUtil.log_all.equals(ConfigData.CONFIG_FALSE)) {
            writeToFile(VERBOSE, tag, msg, filename);
        }
    }

    public static void d(String tag, String msg, String filename) {
        if (tag.equals(LOG_COM)) {
            if (!ConfigUtil.log_com.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(DEBUG, tag, msg, filename);
            }
        } else if (tag.equals(LOG_SERVICE)) {
            if (!ConfigUtil.log_service.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(DEBUG, tag, msg, filename);
            }
        } else if (tag.equals(LOG_ALL) && !ConfigUtil.log_all.equals(ConfigData.CONFIG_FALSE)) {
            writeToFile(DEBUG, tag, msg, filename);
        }
    }

    public static void i(String tag, String msg, String filename) throws IOException {
        if (tag.equals(LOG_COM)) {
            if (!ConfigUtil.log_com.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(INFO, tag, msg, filename);
            }
        } else if (tag.equals(LOG_SERVICE)) {
            if (!ConfigUtil.log_service.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(INFO, tag, msg, filename);
            }
        } else if (tag.equals(LOG_ALL) && !ConfigUtil.log_all.equals(ConfigData.CONFIG_FALSE)) {
            writeToFile(INFO, tag, msg, filename);
        }
    }

    public static void w(String tag, String msg, String filename) throws IOException {
        if (tag.equals(LOG_COM)) {
            if (!ConfigUtil.log_com.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(WARN, tag, msg, filename);
            }
        } else if (tag.equals(LOG_SERVICE)) {
            if (!ConfigUtil.log_service.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(WARN, tag, msg, filename);
            }
        } else if (tag.equals(LOG_ALL) && !ConfigUtil.log_all.equals(ConfigData.CONFIG_FALSE)) {
            writeToFile(WARN, tag, msg, filename);
        }
    }

    public static void e(String tag, String msg, String filename) throws IOException {
        if (tag.equals(LOG_COM)) {
            if (!ConfigUtil.log_com.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(ERROR, tag, msg, filename);
            }
        } else if (tag.equals(LOG_SERVICE)) {
            if (!ConfigUtil.log_service.equals(ConfigData.CONFIG_FALSE)) {
                writeToFile(ERROR, tag, msg, filename);
            }
        } else {
            if (tag.equals(LOG_ALL)) {
                if (!ConfigUtil.log_all.equals(ConfigData.CONFIG_FALSE)) {
                    writeToFile(ERROR, tag, msg, filename);
                    return;
                }
                return;
            }
            writeToFile(ERROR, tag, msg, filename);
        }
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:17:0x00b4 -> B:54:0x00c4). Please report as a decompilation issue!!! */
    private static void writeToFile(char type, String tag, String msg, String filename) throws IOException {
        String str = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.ERROR;
        logPath = str;
        if (str == null) {
            Log.e(TAG, "logPath == null ，未初始化LogToFile");
            return;
        }
        String fileName = logPath + "android.log";
        String log = TimeUtil.getTimeString() + " (" + type + ")" + tag + ":" + msg + "\n";
        File file = new File(logPath);
        if (!file.exists()) {
            file.mkdirs();
        }
        FileOutputStream fos = null;
        FileInputStream fis = null;
        try {
            try {
                try {
                    fis = new FileInputStream(fileName);
                    long size = fis.available();
                    if (20971520 < size) {
                        File delete_file = new File(fileName);
                        delete_file.delete();
                    }
                    Log.e(TAG, "size:" + size);
                    fis.close();
                } catch (Exception e) {
                    e.printStackTrace();
                    if (fis != null) {
                        fis.close();
                    }
                }
            } catch (Throwable th) {
                if (fis != null) {
                    try {
                        fis.close();
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                }
                throw th;
            }
        } catch (Exception e3) {
            e3.printStackTrace();
        }
        try {
            try {
                try {
                    fos = new FileOutputStream(fileName, true);
                    fos.write(log.getBytes());
                    fos.flush();
                    Log.e("LogToFile", "success");
                    fos.close();
                } catch (Throwable th2) {
                    if (fos != null) {
                        try {
                            fos.close();
                        } catch (Exception e4) {
                            e4.printStackTrace();
                        }
                    }
                    throw th2;
                }
            } catch (Exception e5) {
                e5.printStackTrace();
                if (fos != null) {
                    fos.close();
                }
            }
        } catch (Exception e6) {
            e6.printStackTrace();
        }
    }
}
