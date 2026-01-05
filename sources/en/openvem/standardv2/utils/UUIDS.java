package en.openvem.standardv2.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.UUID;
import org.apache.commons.cli.HelpFormatter;

/* loaded from: classes.dex */
public class UUIDS {
    private static final String DEFAULT_DEVICE_ID = "dervice_id";
    private static final String DEFAULT_FILE_NAME = "system_device_id";
    private static final String DEFAULT_NAME = "system_device_id";
    private static final String FILE_ANDROID_DIR;
    private static final String FILE_DCIM_DIR;
    private static UUIDS device;
    private static SharedPreferences preferences;
    private Context context;
    private String uuid;
    private static final String TAG = UUIDS.class.getName();
    private static final String FILE_ANDROID = Environment.getExternalStoragePublicDirectory("Android") + File.separator + "system_device_id";
    private static final String FILE_DCIM = Environment.getExternalStoragePublicDirectory("DCIM") + File.separator + "system_device_id";

    static {
        StringBuilder sb = new StringBuilder();
        sb.append(Environment.getExternalStoragePublicDirectory("Android"));
        sb.append(File.separator);
        FILE_ANDROID_DIR = sb.toString();
        FILE_DCIM_DIR = Environment.getExternalStoragePublicDirectory("DCIM") + File.separator;
        preferences = null;
    }

    public UUIDS(Context context) {
        this.context = context;
    }

    public static String getMsgId() {
        String uid = UUID.randomUUID().toString();
        return uid.replaceAll(HelpFormatter.DEFAULT_OPT_PREFIX, "");
    }

    public static UUIDS buidleID(Context context) {
        if (device == null) {
            synchronized (UUIDS.class) {
                if (device == null) {
                    device = new UUIDS(context);
                }
            }
        }
        return device;
    }

    public static String getUUID() {
        return Build.SERIAL;
    }

    private String createUUID() {
        return UUID.randomUUID().toString();
    }

    public void check() throws IOException {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("system_device_id", 0);
        preferences = sharedPreferences;
        String string = sharedPreferences.getString(DEFAULT_DEVICE_ID, null);
        this.uuid = string;
        if (string == null) {
            if (checkAndroidFile() == null && checkDCIMFile() == null) {
                String strCreateUUID = createUUID();
                this.uuid = strCreateUUID;
                saveAndroidFile(strCreateUUID);
                saveDCIMFile(this.uuid);
                Log.d(TAG, "new devices,create only id");
            }
            if (checkAndroidFile() == null) {
                String strCheckDCIMFile = checkDCIMFile();
                this.uuid = strCheckDCIMFile;
                saveAndroidFile(strCheckDCIMFile);
                Log.d(TAG, "Android directory was not found in UUID, from the DCIM directory to take out UUID\n");
            }
            if (checkDCIMFile() == null) {
                String strCheckAndroidFile = checkAndroidFile();
                this.uuid = strCheckAndroidFile;
                saveDCIMFile(strCheckAndroidFile);
                Log.d(TAG, "DCIM directory was not found in UUID, from the Android directory to take out UUID");
            }
            this.uuid = checkAndroidFile();
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString(DEFAULT_DEVICE_ID, this.uuid);
            editor.commit();
            Log.d(TAG, "save uuid SharePref:" + this.uuid);
        } else {
            if (checkAndroidFile() == null) {
                saveAndroidFile(this.uuid);
            }
            if (checkDCIMFile() == null) {
                saveDCIMFile(this.uuid);
            }
        }
        Log.d(TAG, "result uuid:" + this.uuid);
    }

    private String checkAndroidFile() throws IOException {
        BufferedReader reader = null;
        try {
            File file = new File(FILE_ANDROID);
            reader = new BufferedReader(new FileReader(file));
            String line = reader.readLine();
            try {
                reader.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return line;
        } catch (Exception e2) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
            }
            return null;
        } catch (Throwable th) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e4) {
                    e4.printStackTrace();
                }
            }
            throw th;
        }
    }

    private void saveAndroidFile(String id) throws IOException {
        try {
            String str = FILE_ANDROID_DIR;
            File file_dir = new File(str);
            Log.i(TAG, "FILE_ANDROID:" + str);
            if (!file_dir.exists()) {
                file_dir.mkdirs();
            }
            File file = new File(FILE_ANDROID);
            if (!file.exists()) {
                file.createNewFile();
            }
            FileWriter writer = new FileWriter(file);
            writer.write(id);
            writer.flush();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String checkDCIMFile() throws IOException {
        BufferedReader reader = null;
        try {
            File file = new File(FILE_DCIM);
            reader = new BufferedReader(new FileReader(file));
            String line = reader.readLine();
            try {
                reader.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return line;
        } catch (Exception e2) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
            }
            return null;
        } catch (Throwable th) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e4) {
                    e4.printStackTrace();
                }
            }
            throw th;
        }
    }

    private void saveDCIMFile(String id) throws IOException {
        try {
            File file_dir = new File(FILE_DCIM_DIR);
            if (!file_dir.exists()) {
                file_dir.mkdirs();
            }
            File file = new File(FILE_DCIM);
            if (!file.exists()) {
                file.createNewFile();
            }
            FileWriter writer = new FileWriter(file);
            writer.write(id);
            writer.flush();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
