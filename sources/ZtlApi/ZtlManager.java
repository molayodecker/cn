package ZtlApi;

import ZtlApi.CpuInfo;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;
import android.os.SystemClock;
import android.os.storage.StorageManager;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsList;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.eclipse.paho.client.mqttv3.internal.ClientDefaults;
import tv.danmaku.ijk.media.player.IjkMediaPlayer;

/* loaded from: classes.dex */
public class ZtlManager {
    static ZtlManager Instance;
    private static String devType;
    boolean DEBUG_ZTL;
    private CpuInfo cpuInfo;
    protected Context mContext;
    private ZtlI2C ztlI2C;
    static String TAG = "ZtlManager";
    private static boolean isOpenWatchDog = false;
    String BlFile = "/proc/bl_root/bl_entry";
    String HdmiEnableFile = "/sys/class/display/HDMI/enable";
    String BlOn = ConfigUtil.WX_FACE_YONG;
    String BlOff = ConfigUtil.WX_FACE_YONG_UNKNOW;
    String POWER_ON_TIME = "persist.sys.powerontime";
    String IS_OPEN_ALARM = "persist.sys.isopenalarm";
    String ALARM_ON = ConfigUtil.WX_FACE_YONG;
    String ALARM_OFF = ConfigUtil.WX_FACE_YONG_UNKNOW;
    String LCD_DENSITY_PROP = "persist.sys.ztl_density";
    String CAMERA_ORIENTATION_PROP = "persist.sys.cameraOrientation";
    String TP_ORIENTATION_PROP = "persist.sys.tp.orientation";
    Thread watchDogThread = null;

    private static native int setScreenResolution(String str);

    public static native boolean ztl_check();

    public String getJARVersion() {
        return "6.2";
    }

    public static ZtlManager GetInstance() {
        if (Instance == null) {
            String deviceVersion = getDeviceVersion();
            devType = deviceVersion;
            if (deviceVersion.contains("3288") && getAndroidVersion().contains("5.1")) {
                Instance = new ZtlManager();
            } else if (!devType.contains("3399")) {
                if (devType.contains("3288") && getAndroidVersion().contains("7.1")) {
                    Instance = new ZtlManager32887_1();
                } else if (devType.contains("3328")) {
                    Instance = new ZtlManager33287_1();
                } else if (devType.contains("3368")) {
                    Instance = new ZtlManager3368();
                } else if (devType.contains("3126") || devType.contains("3128")) {
                    if (getAndroidVersion().contains("7.1")) {
                        Instance = new ZtlManager3128();
                    } else if (getAndroidVersion().contains("4.4")) {
                        Instance = new ZtlManager31284_4();
                    }
                } else if (devType.contains("A64") || devType.contains("A33")) {
                    Instance = new ZtlManagerA33_A64();
                } else if (devType.contains("A40")) {
                    Instance = new ZtlManagerA40i();
                } else if (devType.contains("u202") || devType.contains("w400")) {
                    Instance = new ZtlManagerU202();
                } else if (devType.contains("3568") || devType.contains("3566") || devType.contains("3588")) {
                    Instance = new ZtlManager3568();
                } else if (devType.contains("kt11")) {
                    Instance = new ZtlManagerkt11_32();
                }
            } else if (getAndroidVersion().contains("7.1")) {
                Instance = new ZtlManager33997_1();
            } else if (getAndroidVersion().contains("11")) {
                Instance = new ZtlManager3568();
            } else {
                Instance = new ZtlManager3399Pro();
            }
            if (Instance == null) {
                Instance = new ZtlManager();
            }
        }
        return Instance;
    }

    public void setContext(Context context) {
        if (context == null) {
            Log.e("context ", "设置为空");
        }
        this.mContext = context;
    }

    ZtlManager() {
        this.DEBUG_ZTL = false;
        this.DEBUG_ZTL = getSystemProperty("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    void LOGD(String msg) {
        if (this.DEBUG_ZTL) {
            Log.d(TAG, msg);
        }
    }

    public static String getDeviceVersion() {
        String model = Build.MODEL;
        if (model.equals("IC2")) {
            return "rk3288";
        }
        return model;
    }

    public static String getAndroidVersion() {
        return Build.VERSION.RELEASE;
    }

    public String getFirmwareVersion() {
        return getSystemProperty("ro.build.display.id", "");
    }

    public int getSDKVersion() {
        return Build.VERSION.SDK_INT;
    }

    public String getDeviceID() throws IOException {
        BufferedReader bre;
        String lineInfo;
        File cpuInfo = new File("/proc/cpuinfo");
        if (!cpuInfo.exists()) {
            LOGD("/proc/cpuinfo not found!");
            return null;
        }
        try {
            bre = new BufferedReader(new FileReader(cpuInfo));
        } catch (Exception e) {
            e.printStackTrace();
        }
        do {
            lineInfo = bre.readLine();
            if (lineInfo == null) {
                return null;
            }
        } while (!lineInfo.contains("Serial"));
        LOGD(lineInfo.length() + lineInfo);
        String cpuSerial = lineInfo.substring(lineInfo.indexOf(":") + 2);
        LOGD(cpuSerial);
        return cpuSerial;
    }

    public long getTotalInternalMemorySize() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSize();
        long totalBlocks = stat.getBlockCount();
        long a = totalBlocks * blockSize;
        long j = ((a / 1024) / 1024) / 1024;
        return a;
    }

    public long getFreeMemory() {
        File datapath = Environment.getDataDirectory();
        StatFs dataFs = new StatFs(datapath.getPath());
        long sizes = dataFs.getFreeBlocks() * dataFs.getBlockSize();
        return sizes;
    }

    public long getFreeMemorySize() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1L;
        }
        ActivityManager.MemoryInfo outInfo = new ActivityManager.MemoryInfo();
        ActivityManager am = (ActivityManager) this.mContext.getSystemService("activity");
        am.getMemoryInfo(outInfo);
        long avaliMem = outInfo.availMem;
        return avaliMem;
    }

    public String getInternalSDCardPath() {
        String path = System.getenv("EXTERNAL_STORAGE");
        return path;
    }

    public String getExternalSDCardPath() {
        return getAppRootOfSdCardRemovable();
    }

    String getAppRootOfSdCardRemovable() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, ArrayIndexOutOfBoundsException, IllegalArgumentException, InvocationTargetException {
        GetInstance();
        if (getAndroidVersion().contains("5.1")) {
            File file = new File("/mnt/external_sd");
            String[] files = file.list();
            if (files == null || files.length <= 0) {
                return null;
            }
            return "/mnt/external_sd";
        }
        StorageManager mStorageManager = (StorageManager) this.mContext.getSystemService("storage");
        try {
            Class<?> storageVolumeClazz = Class.forName("android.os.storage.StorageVolume");
            int i = 0;
            Method getVolumeList = mStorageManager.getClass().getMethod("getVolumeList", new Class[0]);
            Method getPath = storageVolumeClazz.getMethod("getPath", new Class[0]);
            Method isRemovable = storageVolumeClazz.getMethod("isRemovable", new Class[0]);
            Method getDescription = storageVolumeClazz.getMethod("getDescription", Context.class);
            Object result = getVolumeList.invoke(mStorageManager, new Object[0]);
            int length = Array.getLength(result);
            int i2 = 0;
            while (i2 < length) {
                Object storageVolumeElement = Array.get(result, i2);
                String path = (String) getPath.invoke(storageVolumeElement, new Object[i]);
                Object[] objArr = new Object[1];
                objArr[i] = this.mContext;
                String description = (String) getDescription.invoke(storageVolumeElement, objArr);
                boolean removable = ((Boolean) isRemovable.invoke(storageVolumeElement, new Object[i])).booleanValue();
                if (true != removable || (!description.contains("SD") && !description.contains("SD 卡"))) {
                    i2++;
                    i = 0;
                } else {
                    return path;
                }
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int getUSBDiskCount() {
        return getUSBDisks().size();
    }

    public String getUSBDisk(int index) {
        if (index < 0) {
            return null;
        }
        List<String> usbDisks = getUSBDisks();
        if (usbDisks.size() <= 0 || index >= usbDisks.size()) {
            return null;
        }
        return usbDisks.get(index);
    }

    public List<String> getUSBDisks() {
        String usbBasePath;
        if (getAndroidVersion().contains("5.1.1") || getAndroidVersion().contains("4.4")) {
            usbBasePath = "/mnt/usb_storage/";
        } else {
            usbBasePath = "/storage/";
        }
        List<String> Files1 = new ArrayList<>();
        File file = new File(usbBasePath);
        try {
            if (file.exists() && file.isDirectory()) {
                File[] files = file.listFiles();
                if (files.length > 0) {
                    for (int i = 0; i < files.length; i++) {
                        String absPath = files[i].getAbsolutePath();
                        if (!absPath.equals("/storage/emulated") && !absPath.equals("/storage/self") && !absPath.equals(getAppRootOfSdCardRemovable())) {
                            File usbFile = new File(absPath);
                            if (usbFile.exists() && usbFile.isDirectory()) {
                                if (getAndroidVersion().contains("5.1") || getAndroidVersion().contains("4.4")) {
                                    File[] usbFiles = usbFile.listFiles();
                                    String usbPath = usbFiles[i].getPath();
                                    Files1.add(usbPath);
                                } else {
                                    Files1.add(absPath);
                                }
                            }
                        }
                    }
                    if (0 < Files1.size()) {
                        return Collections.singletonList(Files1.get(0));
                    }
                    return Files1;
                }
                return Files1;
            }
            return Files1;
        } catch (Exception e) {
            e.printStackTrace();
            return Files1;
        }
    }

    public String getUsbStoragePath() {
        try {
            List<String> usbPath = getUSBDisks();
            if (usbPath.size() == 0) {
                return null;
            }
            return usbPath.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void sleep() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "sleep");
        this.mContext.startService(intent);
    }

    public void awake() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "awake");
        this.mContext.startService(intent);
    }

    public void shutdown() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "shutdown");
        this.mContext.startService(intent);
    }

    public void reboot(int delay) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "reboot");
        intent.putExtra("delay", delay);
        this.mContext.startService(intent);
    }

    public void startScreenShot(String path, String fileName) {
        if (isExist(path)) {
            String filePath = path + MqttTopic.TOPIC_LEVEL_SEPARATOR + fileName;
            String screenShotCmd = "screencap -p " + filePath;
            execRootCmdSilent(screenShotCmd);
            return;
        }
        Log.e(TAG, "file path " + path + " not exist");
    }

    public void setLauncher(String pkgage, String Activity) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "setLauncher");
        intent.putExtra("package", pkgage);
        intent.putExtra("activity", Activity);
        this.mContext.startService(intent);
    }

    public void setDesktop(String pkgage) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        setSystemProperty("persist.ztl.desktopName", pkgage);
        execRootCmdSilent("sync");
    }

    public String getDesktop() {
        return getSystemProperty("persist.ztl.desktopName", "");
    }

    public boolean isAppExist(String pkgName) throws PackageManager.NameNotFoundException {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return false;
        }
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(pkgName, 0);
            return info != null;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public void resetSystem() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "resetSystem");
        this.mContext.startService(intent);
    }

    public void startSettings() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        try {
            context.startActivity(new Intent("android.settings.SETTINGS"));
        } catch (Exception e) {
            LOGD("start settings fail!");
        }
    }

    public void startWifiSettings() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        try {
            context.startActivity(new Intent("android.settings.WIFI_SETTINGS"));
        } catch (Exception e) {
            LOGD("start wifi settings fail!");
        }
    }

    public void openSystemBar(boolean bOpen) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        String value = bOpen ? ConfigUtil.WX_FACE_YONG_UNKNOW : ConfigUtil.WX_FACE_YONG;
        Intent systemBarIntent = new Intent("com.ding.systembar.chang");
        systemBarIntent.putExtra("enable", value);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    public boolean isSystemBarOpen() throws NoSuchMethodException, ClassNotFoundException, SecurityException, NumberFormatException {
        String state = getSystemProperty("persist.sys.barState", ConfigUtil.WX_FACE_YONG);
        int value = Integer.parseInt(state);
        return value != 0;
    }

    public void openUsbDebug(boolean bOpen) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        String value = bOpen ? ConfigUtil.WX_FACE_YONG : ConfigUtil.WX_FACE_YONG_UNKNOW;
        Intent systemBarIntent = new Intent("com.ding.adbsetting");
        systemBarIntent.putExtra("enable", value);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    public boolean isUsbDebugOpen() {
        try {
            String state = getSystemProperty("persist.sys.adbState", ConfigUtil.WX_FACE_YONG);
            int instate = Integer.valueOf(state).intValue();
            if (instate != 1) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void setUSBtoPC(boolean toPC) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IOException, IllegalArgumentException, InvocationTargetException {
        String value = toPC ? ConfigUtil.WX_FACE_YONG_NOT : ConfigUtil.WX_FACE_YONG;
        setSystemProperty("persist.usb.mode", value);
        writeMethod("/sys/bus/platform/drivers/usb20_otg/force_usb_mode", value);
    }

    public boolean getUSBtoPC() {
        try {
            String state = loadFileAsString("/sys/bus/platform/drivers/usb20_otg/force_usb_mode");
            if (state.contains(ConfigUtil.WX_FACE_YONG_NOT)) {
                return true;
            }
            return false;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isDebugSerialEnable() {
        Log.e(TAG, "todo");
        return true;
    }

    public void enableDebugSerial(boolean enable, boolean restartNow) {
        Log.e(TAG, "todo");
    }

    public void setBuildSi(String buildSi) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "buildSi");
        intent.putExtra("si", buildSi);
        this.mContext.startService(intent);
    }

    public String getBuildSi() {
        return Build.SERIAL;
    }

    public int setBuildSerial(String sn) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (sn != null) {
            setSystemProperty("persist.sys.ztlsn", sn);
        }
        return 0;
    }

    public String getBuildSerial() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        if (Build.VERSION.SDK_INT >= 26) {
            String sn = Build.getSerial();
            return sn;
        }
        String sn2 = getSystemProperty("persist.sys.ztlsn", "unknown");
        return sn2;
    }

    public static String get4gStatic(Context context) {
        try {
            ContentResolver contentProvider = context.getContentResolver();
            return contentProvider.getType(Uri.parse("content://com.ztl.helper.ZtlApi/get4gStatic"));
        } catch (Exception e) {
            return null;
        }
    }

    public void WatchDog() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "appWatchDog");
        this.mContext.startService(intent);
    }

    public int isSwapTouch() {
        try {
            String pref_usb_main_str = GetInstance().getSystemProperty("persist.ztl.swap_touch", "");
            if (pref_usb_main_str != null && !pref_usb_main_str.equals("")) {
                if (pref_usb_main_str.trim().equals(ConfigData.CONFIG_TRUE)) {
                    return 1;
                }
                return 0;
            }
            return -1;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("isSwapTouch error");
            return -1;
        }
    }

    public boolean setSwapTouch(boolean isSwap, boolean restartNow) {
        boolean flag = false;
        try {
            String pref_usb_main_str = GetInstance().getSystemProperty("persist.ztl.swap_touch", "");
            if (pref_usb_main_str == null || pref_usb_main_str.equals("")) {
                System.out.println("usb SwapTouch not");
            } else {
                GetInstance().setSystemProperty("persist.ztl.swap_touch", isSwap + "");
                if (isSwapTouch() == 1 && isSwap) {
                    flag = true;
                } else if (isSwapTouch() == 0 && !isSwap) {
                    flag = true;
                }
                if (flag && restartNow) {
                    reboot(0);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("setSwapTouch error");
        }
        return flag;
    }

    public void lockScreenSettings(boolean bEnable, String password) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "lock_screen_settings");
        intent.putExtra("bEnable", bEnable);
        intent.putExtra(GoodsList.PASSWORD, password);
        this.mContext.startService(intent);
    }

    public void lockScreen() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "lock_screen");
        this.mContext.startService(intent);
    }

    private static String ReadFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.isFile() || !file.exists()) {
            return null;
        }
        StringBuffer sb = new StringBuffer();
        byte[] tempbytes = new byte[1024];
        try {
            InputStream in = new FileInputStream(file);
            while (true) {
                int byteread = in.read(tempbytes);
                if (byteread != -1) {
                    String str = new String(tempbytes, 0, byteread);
                    sb.append(str);
                } else {
                    String jsonString = new String(sb);
                    return jsonString;
                }
            }
        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException e2) {
            return null;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x008c A[Catch: IOException -> 0x00c0, TryCatch #1 {IOException -> 0x00c0, blocks: (B:11:0x0084, B:13:0x008c, B:14:0x0097, B:16:0x009e), top: B:25:0x0084 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.String tryExec(java.lang.String r10, java.lang.String r11) throws java.lang.InterruptedException, java.io.IOException {
        /*
            java.lang.String r0 = ""
            r1 = 0
            r2 = 0
            r3 = 0
            java.lang.Runtime r4 = java.lang.Runtime.getRuntime()
            java.lang.Process r4 = r4.exec(r10)
            java.io.DataOutputStream r5 = new java.io.DataOutputStream
            java.io.OutputStream r6 = r4.getOutputStream()
            r5.<init>(r6)
            r1 = r5
            java.io.DataInputStream r5 = new java.io.DataInputStream
            java.io.InputStream r6 = r4.getInputStream()
            r5.<init>(r6)
            r2 = r5
            java.io.DataInputStream r5 = new java.io.DataInputStream
            java.io.InputStream r6 = r4.getErrorStream()
            r5.<init>(r6)
            r3 = r5
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
            r5.append(r11)
            java.lang.String r6 = "\n"
            r5.append(r6)
            java.lang.String r5 = r5.toString()
            r1.writeBytes(r5)
            r1.flush()
            r7 = 100
            java.lang.Thread.sleep(r7)     // Catch: java.lang.Exception -> L50
            java.lang.String r5 = "exit\n"
            r1.writeBytes(r5)     // Catch: java.lang.Exception -> L50
            r1.flush()     // Catch: java.lang.Exception -> L50
            goto L51
        L50:
            r5 = move-exception
        L51:
            r5 = 0
            java.io.BufferedReader r7 = new java.io.BufferedReader
            java.io.InputStreamReader r8 = new java.io.InputStreamReader
            r8.<init>(r2)
            r7.<init>(r8)
        L5c:
            java.lang.String r8 = r7.readLine()
            r5 = r8
            if (r8 == 0) goto L82
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            r8.<init>()
            r8.append(r0)
            r8.append(r5)
            java.lang.String r0 = r8.toString()
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            r8.<init>()
            r8.append(r0)
            r8.append(r6)
            java.lang.String r0 = r8.toString()
            goto L5c
        L82:
            if (r0 == 0) goto L8c
            java.lang.String r8 = ""
            boolean r8 = r0.equals(r8)     // Catch: java.io.IOException -> Lc0
            if (r8 == 0) goto Lbf
        L8c:
            java.io.BufferedReader r8 = new java.io.BufferedReader     // Catch: java.io.IOException -> Lc0
            java.io.InputStreamReader r9 = new java.io.InputStreamReader     // Catch: java.io.IOException -> Lc0
            r9.<init>(r3)     // Catch: java.io.IOException -> Lc0
            r8.<init>(r9)     // Catch: java.io.IOException -> Lc0
            r7 = r8
        L97:
            java.lang.String r8 = r7.readLine()     // Catch: java.io.IOException -> Lc0
            r5 = r8
            if (r8 == 0) goto Lbf
            java.lang.StringBuilder r8 = new java.lang.StringBuilder     // Catch: java.io.IOException -> Lc0
            r8.<init>()     // Catch: java.io.IOException -> Lc0
            r8.append(r0)     // Catch: java.io.IOException -> Lc0
            r8.append(r5)     // Catch: java.io.IOException -> Lc0
            java.lang.String r8 = r8.toString()     // Catch: java.io.IOException -> Lc0
            r0 = r8
            java.lang.StringBuilder r8 = new java.lang.StringBuilder     // Catch: java.io.IOException -> Lc0
            r8.<init>()     // Catch: java.io.IOException -> Lc0
            r8.append(r0)     // Catch: java.io.IOException -> Lc0
            r8.append(r6)     // Catch: java.io.IOException -> Lc0
            java.lang.String r8 = r8.toString()     // Catch: java.io.IOException -> Lc0
            r0 = r8
            goto L97
        Lbf:
            goto Lc4
        Lc0:
            r6 = move-exception
            r6.printStackTrace()
        Lc4:
            r4.waitFor()
            r1.close()
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: ZtlApi.ZtlManager.tryExec(java.lang.String, java.lang.String):java.lang.String");
    }

    public static String execRootCmd(String cmd) {
        try {
            String ret = tryExec("su", cmd);
            return ret;
        } catch (IOException | InterruptedException e) {
            Log.e("exec su failed", "exec su failed.trying testsu:" + cmd);
            try {
                String ret2 = tryExec("testsu", cmd);
                return ret2;
            } catch (IOException | InterruptedException e2) {
                Log.e("exec testsu failed", cmd + " exec failed.");
                try {
                    String ret3 = tryExec("", cmd);
                    return ret3;
                } catch (Exception e3) {
                    Log.e("exec failed", cmd + " exec failed.");
                    return "";
                }
            }
        }
    }

    public int execRootCmdSilent(String cmd) {
        try {
            int result = _execCmdAsSU("su", cmd);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "su失败,正在尝试testsu " + cmd);
            try {
                int result2 = _execCmdAsSU("testsu", cmd);
                return result2;
            } catch (Exception e2) {
                Log.e(TAG, "testsu失败\r" + cmd + "\r执行失败");
                e.printStackTrace();
                return -1;
            }
        }
    }

    int _execCmdAsSU(String strSU, String cmd) throws Exception {
        Process p = Runtime.getRuntime().exec(strSU);
        DataOutputStream dos = new DataOutputStream(p.getOutputStream());
        dos.writeBytes(cmd + "\n");
        dos.flush();
        dos.writeBytes("exit\n");
        dos.flush();
        int result = p.waitFor();
        dos.close();
        return result;
    }

    public void setBootPackageActivity(String pkgName, String pkgActivity) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (pkgName != null && pkgActivity != null) {
            setSystemProperty("persist.sys.bootPkgName", pkgName);
            setSystemProperty("persist.sys.bootPkgActivity", pkgActivity);
        } else {
            setSystemProperty("persist.sys.bootPkgName", "unknown");
            setSystemProperty("persist.sys.bootPkgActivity", "unknown");
        }
    }

    public String getBootPackageName() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String PkgName = getSystemProperty("persist.sys.bootPkgName", "unknown");
        return PkgName;
    }

    public String getBootPackageActivity() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String pkgActivity = getSystemProperty("persist.sys.bootPkgActivity", "unknown");
        return pkgActivity;
    }

    public void startActivity(String pkgName, String pkgActivity) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        if (pkgName != null && pkgActivity != null) {
            try {
                ComponentName componetName = new ComponentName(pkgName, pkgActivity);
                Intent gameIntent = new Intent();
                gameIntent.setComponent(componetName);
                this.mContext.startActivity(gameIntent);
                return;
            } catch (Exception e) {
                LOGD("start app (" + pkgName + "," + pkgActivity + ") fail!");
                return;
            }
        }
        Log.e(TAG, "pkg is null please check it");
    }

    public void installAppSilent(String filePath) {
        if (!isExist(filePath)) {
            Log.e(TAG, "file [" + filePath + "] not isExist");
            return;
        }
        if (!filePath.contains(".apk")) {
            Log.e(TAG, "file [" + filePath + "] 后缀不合法");
            return;
        }
        execRootCmdSilent("pm install -r " + filePath);
    }

    public void installApp(String filePath) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "install");
        intent.putExtra("filepath", filePath);
        this.mContext.startService(intent);
    }

    public void uninstallAppSilent(String packageName) {
        try {
            execRootCmdSilent("pm uninstall " + packageName);
        } catch (Exception e) {
            Log.e(TAG, "uninstall package " + packageName + " faild");
        }
    }

    public void uninstallAppAndInstall(String filePath, String pkgName) {
        try {
            execRootCmdSilent("pm uninstall " + pkgName);
        } catch (Exception e) {
            Log.e(TAG, "uninstall package " + pkgName + " faild");
        }
        installApp(filePath);
    }

    public void installAppSilentAndRebootSystem(String filePath, int reboot_in_sec) {
        reboot(reboot_in_sec);
        installApp(filePath);
    }

    public void installAppAndStartUp(String filePath, String pkgName) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName1 = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent1 = new Intent();
        intent1.setComponent(componetName1);
        intent1.putExtra("cmd", "start_up_app");
        intent1.putExtra("package", pkgName);
        this.mContext.startService(intent1);
        Intent intent = new Intent();
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        intent.setComponent(componetName);
        intent.putExtra("cmd", "install");
        intent.putExtra("filepath", filePath);
        intent.putExtra("package", pkgName);
        this.mContext.startService(intent);
    }

    public int setUninstallPackage(String packageS) {
        try {
            String sysUnintstall = getSystemProperty("persist.ztl.forbituninstall", ConfigUtil.WX_FACE_YONG);
            if (sysUnintstall.equals(ConfigUtil.WX_FACE_YONG)) {
                return -1;
            }
            int len = packageS.length();
            if (len <= 200) {
                setSystemProperty("persist.ztl.forbituninstall", packageS);
                String sysUnintstall2 = getSystemProperty("persist.ztl.forbituninstall", ConfigUtil.WX_FACE_YONG);
                if (sysUnintstall2.equals(packageS)) {
                    return 1;
                }
                return -2;
            }
            String[] tempS = packageS.split(";");
            String pack1 = "";
            String pack2 = "";
            for (int i = 0; i < tempS.length; i++) {
                if (!tempS[i].trim().equals("")) {
                    String str = pack1 + tempS[i];
                    if (!pack2.equals("") || str.length() > 200) {
                        pack2 = pack2 + tempS[i] + ";";
                    } else {
                        pack1 = pack1 + tempS[i] + ";";
                    }
                }
            }
            setSystemProperty("persist.ztl.forbituninstall", pack1);
            String sysUnintstall3 = getSystemProperty("persist.ztl.forbituninstall", ConfigUtil.WX_FACE_YONG);
            if (sysUnintstall3.equals(pack1)) {
                setSystemProperty("persist.ztl.forbituninstall1", pack2);
                String sysUnintstall4 = getSystemProperty("persist.ztl.forbituninstall1", ConfigUtil.WX_FACE_YONG);
                if (sysUnintstall4.equals(pack2)) {
                    return 1;
                }
                return -2;
            }
            return -2;
        } catch (Exception e) {
            e.printStackTrace();
            return -3;
        }
    }

    public String getUninstallPackage() {
        try {
            String sysUnintstall = getSystemProperty("persist.ztl.forbituninstall", ConfigUtil.WX_FACE_YONG);
            if (!sysUnintstall.equals(ConfigUtil.WX_FACE_YONG)) {
                String sysUnintstall2 = getSystemProperty("persist.ztl.forbituninstall1", ConfigUtil.WX_FACE_YONG);
                if (!sysUnintstall2.trim().equals("") && !sysUnintstall2.trim().equals(ConfigUtil.WX_FACE_YONG)) {
                    if (!sysUnintstall.trim().endsWith(";")) {
                        sysUnintstall = sysUnintstall + ";";
                    }
                    return sysUnintstall + sysUnintstall2;
                }
                return sysUnintstall;
            }
            return sysUnintstall;
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    public void keepActivity(String pkgName) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.appservice", "com.ztl.appservice.BasicService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "keepActivity");
        intent.putExtra("package", pkgName);
        this.mContext.startService(intent);
    }

    public void keepActivity(String pkgName, int sec) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        if (sec < 2) {
            Log.e(TAG, "sec can't < 2");
        }
        ComponentName componetName = new ComponentName("com.ztl.appservice", "com.ztl.appservice.BasicService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "keepActivity");
        intent.putExtra("package", pkgName);
        intent.putExtra("time", sec);
        this.mContext.startService(intent);
    }

    public void unKeepActivity() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.appservice", "com.ztl.appservice.BasicService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "unkeepActivity");
        this.mContext.startService(intent);
    }

    public void keepService(String package_name, String service) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.appservice", "com.ztl.appservice.BasicService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "keepService");
        intent.putExtra("package", package_name);
        intent.putExtra(NotificationCompat.CATEGORY_SERVICE, service);
        this.mContext.startService(intent);
    }

    public void keepService(String package_name, String service, int sec) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        if (sec < 2) {
            Log.e(TAG, "参数不能小于2");
        }
        ComponentName componetName = new ComponentName("com.ztl.appservice", "com.ztl.appservice.BasicService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "keepService");
        intent.putExtra("package", package_name);
        intent.putExtra(NotificationCompat.CATEGORY_SERVICE, service);
        intent.putExtra("time", sec);
        this.mContext.startService(intent);
    }

    public void unkeepService() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.appservice", "com.ztl.appservice.BasicService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "unkeepService");
        this.mContext.startService(intent);
    }

    public String getSystemDate() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(1);
        int monthOfYear = calendar.get(2) + 1;
        int dayOfMonth = calendar.get(5);
        String date = year + MqttTopic.TOPIC_LEVEL_SEPARATOR + monthOfYear + MqttTopic.TOPIC_LEVEL_SEPARATOR + dayOfMonth;
        return date;
    }

    public String getSystemTime() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(11);
        int minute = calendar.get(12);
        int second = calendar.get(13);
        String time = hour + ":" + minute + ":" + second;
        return time;
    }

    public void syncNetworkTime() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "sync_time_now");
        this.mContext.startService(intent);
    }

    public void setSyncNetworkTimePeroid(int peroid_in_minute) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "sync_time_period");
        intent.putExtra("peroid", peroid_in_minute);
        this.mContext.startService(intent);
    }

    public void setSystemTime(long timeinmili) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "setSystemTime");
        intent.putExtra("time", timeinmili);
        this.mContext.startService(intent);
    }

    public void setSystemTime(Calendar cal) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "setSystemTime");
        intent.putExtra("time", cal.getTimeInMillis());
        this.mContext.startService(intent);
    }

    public boolean isAutoTimezone() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return false;
        }
        try {
            return Settings.Global.getInt(context.getContentResolver(), "auto_time_zone") > 0;
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isAutoDateTime() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return false;
        }
        try {
            return Settings.Global.getInt(context.getContentResolver(), "auto_time") > 0;
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void setAutoDateTime(boolean z) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
        } else {
            Settings.Global.putInt(context.getContentResolver(), "auto_time", z ? 1 : 0);
        }
    }

    public void setAutoTimezone(boolean z) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
        } else {
            Settings.Global.putInt(context.getContentResolver(), "auto_time_zone", z ? 1 : 0);
        }
    }

    private boolean isNew() {
        boolean isNew = false;
        Log.e("第一次设置", "getprop  powerontime" + getSystemProperty("persist.sys.powerontime", "new"));
        Log.e("第一次设置", "getprop  isopenalarm" + getSystemProperty("persist.sys.isopenalarm", "new"));
        Log.e("第一次设置", "getprop  powerOffTime" + getSystemProperty("persist.sys.powerOffTime", "new"));
        Log.e("第一次设置", "getprop  powerOffEnable" + getSystemProperty("persist.sys.powerOffEnable", "new"));
        Log.e("第一次设置", "getprop  powerOffEveryday" + getSystemProperty("persist.sys.powerOffEveryday", "new"));
        Log.e("第一次设置", "getprop  powerOffTimeMillis" + getSystemProperty("persist.sys.powerOffTimeMillis", "new"));
        Log.e("第一次设置", "getprop  iseverydayalarm" + getSystemProperty("persist.sys.iseverydayalarm", "new"));
        if (GetInstance().getSystemProperty("persist.sys.powerontime", "new").equals("new") && GetInstance().getSystemProperty("persist.sys.isopenalarm", "new").equals("new") && GetInstance().getSystemProperty("persist.sys.powerOffTime", "new").equals("new") && GetInstance().getSystemProperty("persist.sys.powerOffEnable", "new").equals("new") && GetInstance().getSystemProperty("persist.sys.powerOffEveryday", "new").equals("new") && GetInstance().getSystemProperty("persist.sys.powerOffTimeMillis", "new").equals("new") && GetInstance().getSystemProperty("persist.sys.iseverydayalarm", "new").equals("new") && isAppInstalled("com.ztl.helper")) {
            isNew = true;
        }
        Log.e(TAG, "定时开关机是否新接口" + isNew);
        return isNew;
    }

    private boolean isAppInstalled(String uri) throws PackageManager.NameNotFoundException {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return false;
        }
        PackageManager pm = context.getPackageManager();
        try {
            pm.getPackageInfo(uri, 1);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public void setPoweroffEveryday(int hour, int minute, boolean enableSchedulPowerOff) {
        setPoweroffCustom(hour, minute, 127, enableSchedulPowerOff);
    }

    public void setPoweronEveryday(int hour, int minute, boolean enableSchedulPowerOn) {
        setPoweronCustom(hour, minute, 127, enableSchedulPowerOn);
    }

    public void setPoweroffOnce(int year, int month, int day, int hour, int minute, boolean enableSchedulPowerOff) {
        Calendar c = Calendar.getInstance();
        c.set(year, month - 1, day, hour, minute, 0);
        _setPowerOnOff(c, "timingOff", 0, enableSchedulPowerOff);
    }

    public void setPoweronOnce(int year, int month, int day, int hour, int minute, boolean enableSchedulPowerOn) {
        Calendar c = Calendar.getInstance();
        c.set(year, month - 1, day, hour, minute, 0);
        _setPowerOnOff(c, "timingOn", 0, enableSchedulPowerOn);
    }

    public void setPoweronCustom(int hour, int minute, int weekDays, boolean bEnable) {
        Calendar c = Calendar.getInstance();
        int year = c.get(1);
        int month = c.get(2);
        int day = c.get(5);
        c.set(year, month, day, hour, minute, 0);
        _setPowerOnOff(c, "timingOn", weekDays, bEnable);
    }

    public void setPoweroffCustom(int hour, int minute, int weekDays, boolean bEnable) {
        Calendar c = Calendar.getInstance();
        int year = c.get(1);
        int month = c.get(2);
        int day = c.get(5);
        c.set(year, month, day, hour, minute, 0);
        _setPowerOnOff(c, "timingOff", weekDays, bEnable);
    }

    private void _setPowerOnOff(Calendar cal, String cmd, int weekDays, boolean bEnable) {
        if (!isAppInstalled("com.ztl.helper")) {
            Log.e(TAG, "助手不存在，不使用新接口");
            return;
        }
        Log.i(TAG, "定时关机使用新接口,设置时间为：" + cal.getTimeInMillis());
        setSchedulePowerOnAndOff(cmd, cal.getTimeInMillis(), weekDays, bEnable);
    }

    private void setSchedulePowerOnAndOff(String cmd, long time, int weekDays, boolean bEnable) {
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", cmd);
        intent.putExtra("time", time);
        intent.putExtra("weekdays", weekDays);
        intent.putExtra("enable", bEnable);
        this.mContext.startService(intent);
    }

    public void timingRebootAlarm(int year, int month, int day, int hour, int minute, boolean enable) {
        Calendar cal = Calendar.getInstance();
        cal.set(1, year);
        cal.set(2, month);
        cal.set(5, day);
        cal.set(11, hour);
        cal.set(12, minute);
        setTimingReboot(cal.getTimeInMillis(), 0, enable);
        Log.i("设置一次性定时重启", "时间为" + year + "年" + (month + 1) + "月" + day + "日" + hour + "时" + minute + "分");
    }

    public void timingReboot(int hour, int minute, int week, boolean enable) {
        Calendar cal = Calendar.getInstance();
        cal.set(11, hour);
        cal.set(12, minute);
        setTimingReboot(cal.getTimeInMillis(), week, enable);
        Log.i("设置定时重启", "时间为" + hour + "时" + minute + "分,周期为：" + week);
    }

    private void setTimingReboot(long timestamp, int period, boolean enable) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "timingReboot");
        intent.putExtra("timestamp", timestamp);
        intent.putExtra("period", period);
        intent.putExtra("enable", enable);
        this.mContext.startService(intent);
    }

    void _setPowerOn(long sec, boolean isEveryDay) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (sec == 0) {
            setSystemProperty(this.POWER_ON_TIME, ConfigUtil.WX_FACE_YONG_UNKNOW);
            setSystemProperty(this.IS_OPEN_ALARM, this.ALARM_OFF);
            return;
        }
        setSystemProperty(this.POWER_ON_TIME, sec + "");
        setSystemProperty(this.IS_OPEN_ALARM, this.ALARM_ON);
        if (isEveryDay) {
            setSystemProperty("persist.sys.iseverydayalarm", ConfigUtil.WX_FACE_YONG);
        } else {
            setSystemProperty("persist.sys.iseverydayalarm", ConfigUtil.WX_FACE_YONG_UNKNOW);
        }
    }

    public long getStringToDate(String dateString, String pattern) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        Date date = new Date();
        try {
            date = dateFormat.parse(dateString);
            Log.d("steve", " " + date.getYear() + " " + date.getMonth() + " " + date.getDay() + " " + date.getHours() + " " + date.getMinutes() + " " + date.getSeconds());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date.getTime();
    }

    public String getDisplayMode() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String Mode = getSystemProperty("persist.sys.screenmode", ConfigUtil.WX_FACE_YONG_UNKNOW);
        return Mode;
    }

    public int getDisplayHeight() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        WindowManager wm = (WindowManager) context.getSystemService("window");
        DisplayMetrics metrics = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(metrics);
        int height = metrics.heightPixels;
        return height;
    }

    public String getHDMIState() {
        return execRootCmd("cat /sys/class/switch/hdmi/state");
    }

    public void setHDMIEnable(boolean enable) {
        if (isExist("/sys/class/display/HDMI/enable")) {
            if (enable) {
                execRootCmdSilent("echo 1 > /sys/class/display/HDMI/enable");
                return;
            } else {
                execRootCmdSilent("echo 0 > /sys/class/display/HDMI/enable");
                return;
            }
        }
        Log.e(TAG, "节点不存在，系统暂不支持此接口");
    }

    public String[] getHDMIResolutions() {
        try {
            String sss = loadFileAsString("/sys/class/display/HDMI/modes");
            String[] texts = sss.split("\n");
            return texts;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setHDMIResolution(String value) {
        Log.e("设置HDMI分辨率", "5.1 7.1待做");
    }

    public int getDisplayWidth() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        WindowManager wm = (WindowManager) context.getSystemService("window");
        DisplayMetrics metrics = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(metrics);
        int width = metrics.widthPixels;
        return width;
    }

    public int getDisplayDensity() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        WindowManager wm = (WindowManager) context.getSystemService("window");
        DisplayMetrics metrics = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(metrics);
        int density = metrics.densityDpi;
        return density;
    }

    public void setDisplayDensity(int dpis) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        String lcdDensity;
        Log.d(TAG, "set lcd density value = " + dpis);
        getSystemProperty("ro.sf.lcd_density", "160");
        int ztl_density = Integer.parseInt(getSystemProperty(this.LCD_DENSITY_PROP, ConfigUtil.WX_FACE_YONG_UNKNOW));
        if (ztl_density > 0) {
            String str = ztl_density + "";
        }
        switch (dpis) {
            case 0:
                lcdDensity = "120";
                break;
            case 1:
                lcdDensity = "160";
                break;
            case 2:
                lcdDensity = "240";
                break;
            case 3:
                lcdDensity = "320";
                break;
            default:
                dpis = Math.abs(dpis);
                lcdDensity = String.valueOf(dpis);
                break;
        }
        execRootCmdSilent("wm density " + dpis);
        setSystemProperty(this.LCD_DENSITY_PROP, lcdDensity);
    }

    public void reverseBrighness(boolean true_or_false) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (true_or_false) {
            setSystemProperty("persist.ztl.reverseBri", ConfigUtil.WX_FACE_YONG);
        } else {
            setSystemProperty("persist.ztl.reverseBri", ConfigUtil.WX_FACE_YONG_UNKNOW);
        }
    }

    public boolean isReverseBrighness() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String getProperty = getSystemProperty("persist.ztl.reverseBri", ConfigUtil.WX_FACE_YONG);
        if (getProperty.equals(ConfigUtil.WX_FACE_YONG)) {
            return true;
        }
        return false;
    }

    public int setLcdBackLight(int status) throws IOException {
        if (isExist(this.BlFile)) {
            if (status == 1) {
                writeMethod(this.BlFile, this.BlOn);
            } else if (status == 0) {
                writeMethod(this.BlFile, this.BlOff);
            } else {
                Log.e(TAG, "status illegal");
            }
        } else {
            Log.e(TAG, "lcd bl node not found");
        }
        if (isExist(this.HdmiEnableFile)) {
            if (status == 1) {
                writeMethod(this.HdmiEnableFile, this.BlOn);
                return 0;
            }
            if (status == 0) {
                writeMethod(this.HdmiEnableFile, this.BlOff);
                return 0;
            }
            Log.e(TAG, "status illegal");
            return -1;
        }
        Log.e(TAG, "hdmi enable node not found");
        return -1;
    }

    public int getSystemBrightness() throws Settings.SettingNotFoundException {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            int systemBrightness = Settings.System.getInt(context.getContentResolver(), "screen_brightness");
            return systemBrightness;
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int getSystemMaxBrightness() {
        return 255;
    }

    public void increaseBrightness() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "increaseBrightness");
        this.mContext.startService(intent);
    }

    public void decreaseBrightness() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "decreaseBrightness");
        this.mContext.startService(intent);
    }

    public void setBrightness(int brightness) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "setBrightness");
        intent.putExtra("brightness", brightness);
        this.mContext.startService(intent);
    }

    public void setDisplayOrientation(int rotation) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        if (rotation == getDisplayOrientation()) {
            Log.e("当前方向", "与旋转方向一致，不执行");
            return;
        }
        int oritation = rotation / 90;
        try {
            Intent oritationIntent = new Intent("ACTION_ZTL_ROTATION");
            oritationIntent.putExtra("rotation", oritation);
            this.mContext.sendBroadcast(oritationIntent);
        } catch (Exception e) {
            Log.e(TAG, "set rotation err!");
        }
    }

    public int getDisplayCount() throws NumberFormatException {
        int count = 0;
        for (int i = 0; i < 10; i++) {
            int okFlag = GetInstance().getDisplayOrientation(i);
            if (okFlag == -1) {
                break;
            }
            count++;
        }
        return count;
    }

    public void setPrimaryDisplayOrientation(int rotation) {
    }

    public void setExtendDisplayOrientation(int rotation) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            setSystemProperty("persist.ztl.extend.rotation", rotation + "");
            Integer.parseInt(getSystemProperty("persist.ztl.extend.rotation", "-1"));
        } catch (NumberFormatException e) {
            e.printStackTrace();
            Log.e(TAG, "暂不支持此接口，等待后续开发");
        }
    }

    public int setDisplayOrientation(int screen, int rotation) throws NumberFormatException {
        int okFlag;
        int okFlag2;
        try {
            if (screen == -1) {
                for (int screen2 = 1; screen2 < 10; screen2++) {
                    String extend = "persist.ztl.extend.rotation";
                    if (screen2 > 1) {
                        StringBuilder sb = new StringBuilder();
                        sb.append("persist.ztl.extend.rotation");
                        sb.append(screen2 - 1);
                        extend = sb.toString();
                    }
                    System.out.println("extend:" + extend);
                    try {
                        okFlag2 = Integer.parseInt(GetInstance().getSystemProperty(extend, "-1"));
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                        okFlag2 = -1;
                    }
                    if (okFlag2 == -1) {
                        break;
                    }
                    GetInstance().setSystemProperty(extend, rotation + "");
                }
                GetInstance().setDisplayOrientation(rotation);
                GetInstance().reboot(0);
                return 0;
            }
            if (screen == 0) {
                GetInstance().setDisplayOrientation(rotation);
                return 0;
            }
            String extend2 = "persist.ztl.extend.rotation";
            if (screen > 1) {
                StringBuilder sb2 = new StringBuilder();
                sb2.append("persist.ztl.extend.rotation");
                sb2.append(screen - 1);
                extend2 = sb2.toString();
            }
            System.out.println("extend:" + extend2);
            try {
                okFlag = Integer.parseInt(GetInstance().getSystemProperty(extend2, "-1"));
            } catch (NumberFormatException e2) {
                e2.printStackTrace();
                okFlag = -1;
            }
            if (okFlag != -1) {
                GetInstance().setSystemProperty(extend2, rotation + "");
                GetInstance().reboot(0);
                return 0;
            }
            return okFlag;
        } catch (Exception e3) {
            e3.printStackTrace();
            System.out.println("set error");
            return -1;
        }
        e3.printStackTrace();
        System.out.println("set error");
        return -1;
    }

    public int getDisplayOrientation() {
        try {
            String state = getSystemProperty("persist.ztl.hwrotation", ConfigUtil.WX_FACE_YONG_UNKNOW);
            return Integer.parseInt(state);
        } catch (Exception e) {
            return -1;
        }
    }

    public int getDisplayOrientation(int screen) throws NumberFormatException {
        if (screen < 0) {
            return -1;
        }
        if (screen == 0) {
            return getDisplayOrientation();
        }
        String extend = "persist.ztl.extend.rotation";
        if (screen > 1) {
            StringBuilder sb = new StringBuilder();
            sb.append("persist.ztl.extend.rotation");
            sb.append(screen - 1);
            extend = sb.toString();
        }
        System.out.println("extend:" + extend);
        try {
            int okFlag = Integer.parseInt(GetInstance().getSystemProperty(extend, "-1"));
            return okFlag;
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static String setUsbTouchEnable(Context context, boolean bEnable, boolean bAllways) {
        try {
            ContentResolver contentProvider = context.getContentResolver();
            return contentProvider.getType(Uri.parse("content://com.ztl.helper.ZtlApi/UsbTouch_" + bEnable + "_" + bAllways));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int getTouchOrientation() {
        try {
            String value = getSystemProperty(this.TP_ORIENTATION_PROP, ConfigUtil.WX_FACE_YONG_UNKNOW);
            int ret = Integer.valueOf(value).intValue();
            return ret * 90;
        } catch (Exception e) {
            return 0;
        }
    }

    public void setTouchOrientation(int orientation, boolean rebootnow) {
        String str = Integer.toString(orientation / 90);
        try {
            setSystemProperty(this.TP_ORIENTATION_PROP, str);
            if (rebootnow) {
                rebootSystem();
            }
        } catch (Exception e) {
        }
    }

    public void setSplitScreenLeftRightEnable(boolean isEnable) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (isEnable) {
            setSystemProperty("persist.sys.leftRightEnable", ConfigData.CONFIG_TRUE);
        } else {
            setSystemProperty("persist.sys.leftRightEnable", ConfigData.CONFIG_FALSE);
        }
    }

    public void setSplitScreenUpDownEnable(boolean isEnable) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (isEnable) {
            setSystemProperty("persist.sys.upDownEnable", ConfigData.CONFIG_TRUE);
        } else {
            setSystemProperty("persist.sys.upDownEnable", ConfigData.CONFIG_FALSE);
        }
    }

    public String[] getScreenModes() {
        Log.e("ztllib", "unsupport fucntion now for this board.todo later.");
        return null;
    }

    public void setResolution(String mode) {
    }

    public void setScreenMode(String mode) {
        int index;
        boolean splitScreenLeftRightEnable = getSystemProperty("persist.sys.leftRightEnable", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
        boolean splitScreenUpDownEnable = getSystemProperty("persist.sys.upDownEnable", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
        if (mode != null) {
            if (mode.equals("800x600@60p")) {
                index = 1;
            } else if (mode.equals("1024x768@60p")) {
                index = 2;
            } else if (mode.equals("1280x1024@60p")) {
                index = 3;
            } else if (mode.equals("1280x720@60p")) {
                index = 4;
            } else if (mode.equals("1366x768@60p")) {
                index = 14;
            } else if (mode.equals("1440x900@60p")) {
                index = 15;
            } else if (mode.equals("1600x900@60p")) {
                index = 16;
            } else if (mode.equals("1920x1080@60p")) {
                index = 5;
            } else if (mode.equals("1600x600@60p")) {
                if (splitScreenLeftRightEnable) {
                    index = 6;
                } else {
                    index = 1;
                }
            } else if (mode.equals("2048x768@60p")) {
                if (splitScreenLeftRightEnable) {
                    index = 7;
                } else {
                    index = 2;
                }
            } else if (mode.equals("2560x720@60p")) {
                if (splitScreenLeftRightEnable) {
                    index = 8;
                } else {
                    index = 4;
                }
            } else if (mode.equals("2732x768@60p")) {
                if (splitScreenLeftRightEnable) {
                    index = 17;
                } else {
                    index = 14;
                }
            } else if (mode.equals("2880x900@60p")) {
                if (splitScreenLeftRightEnable) {
                    index = 18;
                } else {
                    index = 15;
                }
            } else if (mode.equals("3200x900@60p")) {
                if (splitScreenLeftRightEnable) {
                    index = 19;
                } else {
                    index = 16;
                }
            } else if (mode.equals("3840x1080@60p")) {
                if (splitScreenLeftRightEnable) {
                    index = 9;
                } else {
                    index = 5;
                }
            } else if (mode.equals("1600x1800@60p")) {
                if (splitScreenUpDownEnable) {
                    index = 11;
                } else {
                    index = 16;
                }
            } else if (mode.equals("1280x1440@60p")) {
                if (splitScreenUpDownEnable) {
                    index = 12;
                } else {
                    index = 4;
                }
            } else if (mode.equals("1920x2160@60p")) {
                if (splitScreenUpDownEnable) {
                    index = 13;
                } else {
                    index = 5;
                }
            } else {
                LOGD("set screen mode dwError , please check mode list");
                return;
            }
            String cmd = "lcdparamservice " + index;
            LOGD("set screen mode " + cmd);
            execRootCmdSilent(cmd);
            return;
        }
        LOGD("mode is null , please check it");
    }

    public int setDisplayResolution(String resolution) {
        String resolution2;
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            String resolution3 = resolution + ".cfg";
            if (!new File("/ztloem/etc/lcd/" + resolution3).exists()) {
                if (!new File("/system/etc/lcd/" + resolution3).exists()) {
                    return -1;
                }
                resolution2 = "/system/etc/lcd/" + resolution3;
            } else {
                resolution2 = "/ztloem/etc/lcd/" + resolution3;
            }
            if (new File("/system/bin/ztlparamservice").exists()) {
                execRootCmd("/system/bin/ztlparamservice 1 " + resolution2);
                return 0;
            }
            if (!new File("/system/bin/lcdparamservice").exists()) {
                return -1;
            }
            execRootCmd("/system/bin/lcdparamservice 1 " + resolution2);
            return 0;
        } catch (Exception e) {
            return -1;
        }
    }

    public ArrayList<String> getDisplayResolutionList() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return null;
        }
        ArrayList<String> listResolution = new ArrayList<>();
        try {
            for (File file : new File("/ztloem/etc/lcd/").listFiles()) {
                try {
                    String fileNmae = file.getName();
                    if (fileNmae.endsWith(".cfg")) {
                        listResolution.add(fileNmae.replace(".cfg", ""));
                    }
                } catch (Exception e) {
                }
            }
        } catch (Exception e2) {
        }
        if (listResolution.size() <= 0) {
            try {
                File[] fileList = new File("/system/etc/lcd/").listFiles();
                for (File file2 : fileList) {
                    try {
                        String fileNmae2 = file2.getName();
                        if (fileNmae2.endsWith(".cfg")) {
                            listResolution.add(fileNmae2.replace(".cfg", ""));
                        }
                    } catch (Exception e3) {
                    }
                }
            } catch (Exception e4) {
            }
        }
        return listResolution;
    }

    public String getDisplayResolution() throws NumberFormatException {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return null;
        }
        try {
            String[] xx = execRootCmd("wm size").split("\n");
            String dd = xx[0].trim().substring(xx[0].trim().lastIndexOf(" "));
            int w = Integer.parseInt(dd.split("x")[0].trim());
            int h = Integer.parseInt(dd.split("x")[1].trim());
            String size = w + "x" + h;
            return size;
        } catch (Exception e) {
            return null;
        }
    }

    public void setFontSize(int index) {
        float[] values = {0.85f, 1.0f, 1.15f, 1.3f};
        try {
            setFontScale(values[index]);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setFontScale(float fontSize) {
        try {
            Settings.System.putFloat(this.mContext.getContentResolver(), "font_scale", fontSize);
            Uri uri = Settings.System.getUriFor("font_scale");
            this.mContext.getContentResolver().notifyChange(uri, (ContentObserver) null);
        } catch (Exception var3) {
            var3.printStackTrace();
        }
    }

    public void setWallpaper(String filePath) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "Wallpaper");
        intent.putExtra("filepath", filePath);
        this.mContext.startService(intent);
    }

    public String getMacAddress() {
        try {
            return loadFileAsString("/sys/class/net/eth0/address").toUpperCase().substring(0, 17);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getLocalIpAddress() throws SocketException {
        try {
            Enumeration<NetworkInterface> en2 = NetworkInterface.getNetworkInterfaces();
            while (en2.hasMoreElements()) {
                NetworkInterface intf = en2.nextElement();
                Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses();
                while (enumIpAddr.hasMoreElements()) {
                    InetAddress inetAddress = enumIpAddr.nextElement();
                    if (!inetAddress.isLoopbackAddress()) {
                        String ipAddress = inetAddress.getHostAddress().toString();
                        if (!ipAddress.contains("::")) {
                            return inetAddress.getHostAddress().toString();
                        }
                    }
                }
            }
            return null;
        } catch (SocketException e) {
            return null;
        }
    }

    NetworkInfo getConnectedType() {
        Context context = this.mContext;
        if (context == null) {
            return null;
        }
        ConnectivityManager mConnectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        NetworkInfo mNetworkInfo = mConnectivityManager.getActiveNetworkInfo();
        if (mNetworkInfo == null || !mNetworkInfo.isAvailable()) {
            return null;
        }
        return mNetworkInfo;
    }

    public int getNetWorkType() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        NetworkInfo ni = getConnectedType();
        if (ni == null) {
            return -1;
        }
        if (ni.getType() == 9) {
            return 0;
        }
        if (ni.getType() == 1) {
            return 1;
        }
        if (ni.getType() == 0) {
            int nSubType = ni.getSubtype();
            TelephonyManager mTelephony = (TelephonyManager) this.mContext.getSystemService(SystemData.SYSTEM_PHONE);
            if (nSubType == 1 || nSubType == 2 || nSubType == 4 || (nSubType == 16 && !mTelephony.isNetworkRoaming())) {
                return 2;
            }
            if (nSubType == 3 || nSubType == 8 || (nSubType == 5 && !mTelephony.isNetworkRoaming())) {
                return 3;
            }
            if (nSubType == 13) {
                return 4;
            }
        }
        return -1;
    }

    public void keepWifiConnect(String SSID, String password) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "keepWifiConnect");
        intent.putExtra("ssid", SSID);
        intent.putExtra("psw", password);
        this.mContext.startService(intent);
    }

    public void stopKeepWifiConnect() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "stopKeepWifiConnect");
        this.mContext.startService(intent);
    }

    public void setNetAdb(boolean bEnable) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_net_adb");
        intent.putExtra("enable", bEnable);
        this.mContext.startService(intent);
    }

    public void openAp(String ssid, String psw) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "openAP");
        intent.putExtra("ssid", ssid);
        intent.putExtra("psw", psw);
        this.mContext.startService(intent);
    }

    public void closeAp() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "closeAP");
        this.mContext.startService(intent);
    }

    public String getIPv4(String nettype) throws SocketException {
        try {
            Enumeration<NetworkInterface> en2 = NetworkInterface.getNetworkInterfaces();
            while (en2.hasMoreElements()) {
                NetworkInterface intf = en2.nextElement();
                if (nettype.equals(intf.getDisplayName())) {
                    Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses();
                    while (enumIpAddr.hasMoreElements()) {
                        InetAddress inetAddress = enumIpAddr.nextElement();
                        if (!inetAddress.isLoopbackAddress() && (inetAddress instanceof Inet4Address)) {
                            return inetAddress.getHostAddress().toString();
                        }
                    }
                }
            }
            return null;
        } catch (Exception e) {
            Log.e(TAG, "获取IP信息出错");
            return null;
        }
    }

    public void setEthIP(boolean bStatic, String ip, String mask, String gate, String dns, String dns2) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_ethip");
        intent.putExtra("staitc", bStatic);
        intent.putExtra(IjkMediaPlayer.OnNativeInvokeListener.ARG_IP, ip);
        intent.putExtra("mask", mask);
        intent.putExtra("gate", gate);
        intent.putExtra("dns", dns);
        intent.putExtra("dns2", dns2);
        this.mContext.startService(intent);
    }

    public void setEthIP(boolean bStatic, String name, String ip, String mask, String gate, String dns, String dns2) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_ethip");
        intent.putExtra("staitc", bStatic);
        intent.putExtra("name", name);
        intent.putExtra(IjkMediaPlayer.OnNativeInvokeListener.ARG_IP, ip);
        intent.putExtra("mask", mask);
        intent.putExtra("gate", gate);
        intent.putExtra("dns", dns);
        intent.putExtra("dns2", dns2);
        this.mContext.startService(intent);
    }

    public void setWifiIP(String ssid, String psw, boolean bStatic, String ip, String mask, String gate, String dns, String dns2) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_wifiip");
        intent.putExtra("ssid", ssid);
        intent.putExtra("psw", psw);
        intent.putExtra("staitc", bStatic);
        intent.putExtra(IjkMediaPlayer.OnNativeInvokeListener.ARG_IP, ip);
        intent.putExtra("mask", mask);
        intent.putExtra("gate", gate);
        intent.putExtra("dns", dns);
        intent.putExtra("dns2", dns2);
        this.mContext.startService(intent);
    }

    public void setWifiApConfig(String SSID, String Password, int channel, int WifiMode, boolean enable) {
        Intent mIntent = new Intent();
        mIntent.setAction("com.ztl.wifisetting");
        mIntent.putExtra("SSID", SSID);
        mIntent.putExtra("Password", Password);
        mIntent.putExtra("Channel", channel);
        mIntent.putExtra("WifiMode", WifiMode);
        mIntent.putExtra("Enable", enable);
        this.mContext.sendBroadcast(mIntent);
    }

    public void enable4GReset(boolean bEnable) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "4greset");
        intent.putExtra("enable", bEnable);
        this.mContext.startService(intent);
    }

    public String getImei() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return "";
        }
        TelephonyManager telManager = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE);
        String imei = telManager.getDeviceId();
        return imei;
    }

    public String getSimTel() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return "";
        }
        TelephonyManager telManager = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE);
        String tel = telManager.getLine1Number();
        return tel;
    }

    public String getSimIccid() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return "";
        }
        TelephonyManager telManager = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE);
        String iccid = telManager.getSimSerialNumber();
        return iccid;
    }

    public String getSimImsi() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return "";
        }
        TelephonyManager telManager = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE);
        String imsi = telManager.getSubscriberId();
        return imsi;
    }

    public String getBaseBand() throws IllegalAccessException, NoSuchMethodException, InstantiationException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Class cl = Class.forName("android.os.SystemProperties");
            Object invoker = cl.newInstance();
            Method m = cl.getMethod("get", String.class, String.class);
            Object result = m.invoke(invoker, "gsm.version.baseband", "no message");
            return (String) result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getSimOperator() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return "";
        }
        TelephonyManager telManager = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE);
        String operatorNum = telManager.getSimOperator();
        if (operatorNum == null) {
            return "";
        }
        if (operatorNum.equals("46000") || operatorNum.equals("46002") || operatorNum.equals("46007")) {
            return "CMCC";
        }
        if (operatorNum.equals("46001")) {
            return "CUCC";
        }
        if (!operatorNum.equals("46003")) {
            return "";
        }
        return "CT";
    }

    public String hasAPN(String apn) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return null;
        }
        try {
            ContentResolver contentProvider = context.getContentResolver();
            return contentProvider.getType(Uri.parse("content://com.ztl.helper.ZtlApi/ztlapn_" + apn));
        } catch (Exception e) {
            return null;
        }
    }

    public void setAPN(String apn) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "apn");
        intent.putExtra("name", apn);
        this.mContext.startService(intent);
    }

    final void writeMethod(String file, String conent) throws IOException {
        BufferedWriter out = null;
        try {
            try {
                out = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, true)));
                out.write(conent);
                out.flush();
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } catch (Throwable th) {
                if (out != null) {
                    try {
                        out.close();
                    } catch (IOException e2) {
                        e2.printStackTrace();
                    }
                }
                throw th;
            }
        } catch (Exception e3) {
            e3.printStackTrace();
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e4) {
                    e4.printStackTrace();
                }
            }
        }
    }

    public String getFileType(String filePath) {
        if (!isExist(filePath)) {
            return "";
        }
        File f = new File(filePath);
        String fileName = f.getName();
        String prefix = fileName.substring(fileName.lastIndexOf(".") + 1);
        return prefix;
    }

    public boolean isExist(String path) {
        try {
            File file = new File(path);
            return file.exists();
        } catch (Exception e) {
            return false;
        }
    }

    String loadFileAsString(String filePath) throws IOException {
        StringBuffer fileData = new StringBuffer(1000);
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        char[] buf = new char[1024];
        while (true) {
            int numRead = reader.read(buf);
            if (numRead != -1) {
                String readData = String.valueOf(buf, 0, numRead);
                fileData.append(readData);
            } else {
                reader.close();
                return fileData.toString();
            }
        }
    }

    public boolean openZtlI2C(String filePath, int chipID, int addrLen) {
        if (this.ztlI2C == null) {
            ZtlI2C ztlI2C = new ZtlI2C();
            this.ztlI2C = ztlI2C;
            boolean isOpen = ztlI2C.open(filePath, chipID, addrLen);
            if (isOpen) {
                return true;
            }
            this.ztlI2C = null;
            return false;
        }
        Log.e(TAG, "openZtlI2C()  上次使用未关闭,有泄露，不执行");
        return false;
    }

    public void flashWrite(int addr, byte[] data, int nCount) {
        ZtlI2C ztlI2C = this.ztlI2C;
        if (ztlI2C == null) {
            Log.e(TAG, "flashWrite() ztlI2C 为空，不执行");
        } else {
            ztlI2C.flash_write(addr, data, nCount);
        }
    }

    public byte[] flashRead(int addr, int nCount) {
        ZtlI2C ztlI2C = this.ztlI2C;
        if (ztlI2C == null) {
            Log.e(TAG, "flashRead() ztlI2C 为空，不执行");
            return null;
        }
        return ztlI2C.flash_read(addr, nCount);
    }

    public void chipWrite(int cmd, byte[] data, int nCount) {
        ZtlI2C ztlI2C = this.ztlI2C;
        if (ztlI2C == null) {
            Log.e(TAG, "chipWrite() ztlI2C 为空，不执行");
        } else {
            ztlI2C.chip_write(cmd, data, nCount);
        }
    }

    public byte[] chipRead(int cmd, int nCount) {
        ZtlI2C ztlI2C = this.ztlI2C;
        if (ztlI2C == null) {
            Log.e(TAG, "chipRead() ztlI2C 为空，不执行");
            return null;
        }
        return ztlI2C.chip_read(cmd, nCount);
    }

    public void closeI2C() {
        ZtlI2C ztlI2C = this.ztlI2C;
        if (ztlI2C != null) {
            ztlI2C.close();
            this.ztlI2C = null;
        }
    }

    public String getADCValue() {
        if (!isExist("/sys/class/adc_dev/adc_test/adc_test")) {
            return null;
        }
        try {
            return execRootCmd("cat /sys/class/adc_dev/adc_test/adc_test");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int gpioStringToInt(String port) {
        if (!port.contains("GPIO")) {
            Log.e(TAG, "传入参数错误,请传入GPIO7_A5之类的，实际以规格书为准");
            return -1;
        }
        int A = port.charAt(4);
        int B = port.charAt(6);
        int C = port.charAt(7);
        int value = (((((A - 48) & 255) * 32) + ((B - 65) * 8)) + C) - 48;
        return value;
    }

    public int setGpioValue(int i, boolean z, boolean z2) throws IOException {
        if (devType.contains("3288")) {
            devType = "rk3288";
        } else if (devType.contains("3126")) {
            devType = "rk3126";
        } else if (devType.contains("a64")) {
            devType = "A64";
        } else if (devType.contains("3368")) {
            devType = "rk3368";
        } else if (devType.contains("3399")) {
            devType = "rk3399";
        } else {
            Log.e(TAG, "该系统暂不支持该接口");
            return -1;
        }
        if (i < 0) {
            Log.e(TAG, "输入值" + i + " 错误，请输入正确的参数");
            return -2;
        }
        String[] strArr = Gpio.GpioNameMap.get(devType);
        Gpio gpio = new Gpio();
        if (!gpio.open(strArr[i])) {
            return -3;
        }
        gpio.setValue(z ? "in" : "out", z2 ? 1 : 0);
        return 1;
    }

    public int getGpioValue(int type) {
        if (devType.contains("3288")) {
            devType = "rk3288";
        } else if (devType.contains("3126")) {
            devType = "rk3126";
        } else if (devType.contains("a64")) {
            devType = "A64";
        } else if (devType.contains("3368")) {
            devType = "rk3368";
        } else if (devType.contains("3399")) {
            devType = "rk3399";
        } else {
            Log.e(TAG, "该系统暂不支持该接口");
            return -1;
        }
        if (type < 0) {
            Log.e(TAG, "输入值" + type + " 错误，请输入正确的参数");
            return -2;
        }
        String[] gpioName = Gpio.GpioNameMap.get(devType);
        Gpio gpio = new Gpio();
        if (!gpio.open(gpioName[type])) {
            return -3;
        }
        if (gpio.getDirection().contains("in")) {
            if (gpio.getValue() == 1) {
                return 1;
            }
            if (gpio.getValue() == 0) {
                return 2;
            }
        } else if (gpio.getDirection().contains("out")) {
            if (gpio.getValue() == 1) {
                return 3;
            }
            if (gpio.getValue() == 0) {
                return 4;
            }
        }
        return -1;
    }

    public void setGpioValue(String port, int value) throws IOException {
        if (!port.contains("GPIO")) {
            Log.e(TAG, "传入参数错误,请传入GPIO7_A5之类的，实际以规格书为准");
            return;
        }
        Gpio gpio = new Gpio();
        if (!gpio.open(port)) {
            return;
        }
        gpio.setValue("out", value);
    }

    public void setGpioValue(int port, int value) throws IOException {
        Gpio gpio = new Gpio();
        if (!gpio.open(port)) {
            return;
        }
        gpio.setValue("out", value);
    }

    public int getGpioValue(String port, String direction) {
        if (!port.contains("GPIO")) {
            Log.e(TAG, "传入参数错误,请传入GPIO7_A5之类的，实际以规格书为准");
            return -1;
        }
        Gpio gpio = new Gpio();
        if (gpio.open(port)) {
            return gpio.getValue(direction);
        }
        return -1;
    }

    public void setGpioDirection(String port, String direction) throws IOException {
        if (!port.contains("GPIO")) {
            Log.e(TAG, "传入参数错误,请传入GPIO7_A5之类的，实际以规格书为准");
            return;
        }
        Gpio gpio = new Gpio();
        if (!gpio.open(port)) {
            return;
        }
        gpio.setDirection(direction);
    }

    public String getGpioDirection(String port) {
        if (!port.contains("GPIO")) {
            Log.e(TAG, "传入参数错误,请传入GPIO7_A5之类的，实际以规格书为准");
            return null;
        }
        Gpio gpio = new Gpio();
        if (gpio.open(port)) {
            return gpio.getDirection();
        }
        return null;
    }

    public int getSystemMaxVolume() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        AudioManager am = (AudioManager) context.getSystemService("audio");
        int maxVolume = am.getStreamMaxVolume(3);
        return maxVolume;
    }

    public int getSystemCurrenVolume() {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        AudioManager am = (AudioManager) context.getSystemService("audio");
        int currentVolume = am.getStreamVolume(3);
        return currentVolume;
    }

    public int setRaiseSystemVolume() {
        int curVolume = getSystemCurrenVolume() + 1;
        if (curVolume > getSystemMaxVolume()) {
            curVolume = getSystemMaxVolume();
        }
        return setSystemVolumeIndex(curVolume);
    }

    public int setLowerSystemVolume() {
        int curVolume = getSystemCurrenVolume() - 1;
        if (curVolume < 0) {
            curVolume = 0;
        }
        return setSystemVolumeIndex(curVolume);
    }

    public int setSystemVolumeIndex(int index) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            AudioManager am = (AudioManager) context.getSystemService("audio");
            int maxVolume = am.getStreamMaxVolume(3);
            if (index >= 0 && index <= maxVolume) {
                am.setStreamVolume(3, index, 5);
                return 0;
            }
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public void setVolume(int streamType, int value) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "sys_sound");
        intent.putExtra("streamType", streamType);
        intent.putExtra(ConfigData.CONFIG_VALUE, value);
        this.mContext.startService(intent);
    }

    public int getVolume(int streamType) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        AudioManager am = (AudioManager) context.getSystemService("audio");
        int currentVolume = am.getStreamVolume(streamType);
        return currentVolume;
    }

    public int getMaxVolume(int streamType) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        AudioManager am = (AudioManager) context.getSystemService("audio");
        int maxVolume = am.getStreamMaxVolume(streamType);
        return maxVolume;
    }

    public void setCameraOrientation(int orientation) {
        if (orientation < 0 || orientation > 360) {
            String str = TAG;
            Log.e(str, "set camera orientation value(" + orientation + ") err!,set close");
            return;
        }
        String str2 = orientation + "";
        Log.d(TAG, "set camera orientation value = " + orientation);
        try {
            setSystemProperty(this.CAMERA_ORIENTATION_PROP, str2);
        } catch (Exception e) {
            Log.w(TAG, "Unable to set camera orientation");
        }
    }

    public int getCameraOrientation() {
        try {
            String state = getSystemProperty("persist.sys.cameraOrientation", ConfigUtil.WX_FACE_YONG_UNKNOW);
            return Integer.parseInt(state);
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isCameraMirror() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String state = getSystemProperty("persist.ztl.ismirror", ConfigUtil.WX_FACE_YONG_UNKNOW);
        if (state.contains(ConfigUtil.WX_FACE_YONG_UNKNOW)) {
            return false;
        }
        return true;
    }

    public void setCameraMirror(boolean bMisrror) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        String value = bMisrror ? ConfigUtil.WX_FACE_YONG : ConfigUtil.WX_FACE_YONG_UNKNOW;
        setSystemProperty("persist.ztl.ismirror", value);
    }

    public String getSystemProperty(String property, String defaultValue) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String value;
        try {
            Class clazz = Class.forName("android.os.SystemProperties");
            Method getter = clazz.getDeclaredMethod("get", String.class);
            value = (String) getter.invoke(clazz.newInstance(), property);
        } catch (Exception e) {
            String value2 = execRootCmd("getprop " + property);
            if (!value2.isEmpty()) {
                return value2;
            }
        }
        if (!TextUtils.isEmpty(value)) {
            return value;
        }
        return defaultValue;
    }

    public void setSystemProperty(String key, String value) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Class<?> c = Class.forName("android.os.SystemProperties");
            Method set = c.getMethod("set", String.class, String.class);
            set.invoke(c, key, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    PendingIntent getPendingIntent(String paramString, int paramInt) {
        Intent localIntent = new Intent();
        localIntent.setAction(paramString);
        return PendingIntent.getBroadcast(this.mContext, paramInt, localIntent, ClientDefaults.MAX_MSG_SIZE);
    }

    public void setGPUMode(String mode) {
    }

    public void openMonitor() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "open_monitor");
        this.mContext.startService(intent);
    }

    public String[] getCPUFreq() throws IOException {
        if (this.cpuInfo == null) {
            CpuInfo cpuInfo = new CpuInfo();
            this.cpuInfo = cpuInfo;
            cpuInfo.Init(null);
        }
        return CpuInfo.SubCore.getFreq();
    }

    public void setCPUFreq(String cpu_freq) throws IOException {
        if (this.cpuInfo == null) {
            CpuInfo cpuInfo = new CpuInfo();
            this.cpuInfo = cpuInfo;
            cpuInfo.Init(null);
        }
        this.cpuInfo.setCPUFreq(cpu_freq);
    }

    public int getCPUTemp() throws IOException {
        String value = getOnelinevalue("/sys/bus/platform/drivers/tsadc/ff280000.tsadc/temp1_input");
        if (value != null) {
            return Integer.valueOf(value).intValue();
        }
        return -1;
    }

    static String getOnelinevalue(String path) throws IOException {
        List<String> astring = getLines(path, 1);
        if (astring != null) {
            return astring.get(0);
        }
        return null;
    }

    static List<String> getLines(String path, int lineCount) throws IOException {
        List<String> lines = new ArrayList<>();
        try {
            FileReader fr = new FileReader(path);
            BufferedReader br = new BufferedReader(fr);
            int curLine = 0;
            while (curLine < lineCount) {
                String text = br.readLine();
                if (text == null) {
                    break;
                }
                curLine++;
                lines.add(text);
            }
            fr.close();
            return lines;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        } catch (IOException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    @Deprecated
    public void goToSleep() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        PowerManager powerManager = (PowerManager) context.getSystemService("power");
        try {
            powerManager.getClass().getMethod("goToSleep", Long.TYPE).invoke(powerManager, Long.valueOf(SystemClock.uptimeMillis()));
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e2) {
            e2.printStackTrace();
        } catch (InvocationTargetException e3) {
            e3.printStackTrace();
        }
    }

    @Deprecated
    public void setSystemVolumeValue(int value) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "sys_sound");
        intent.putExtra(ConfigData.CONFIG_VALUE, value);
        this.mContext.startService(intent);
    }

    @Deprecated
    public int setAutoDateTime(int checked) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            Settings.Global.putInt(context.getContentResolver(), "auto_time", checked);
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Deprecated
    public String getSystemVersion() {
        return Build.VERSION.RELEASE;
    }

    @Deprecated
    public void wakeUp() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        try {
            powerManager.getClass().getMethod("wakeUp", Long.TYPE).invoke(powerManager, Long.valueOf(SystemClock.uptimeMillis()));
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e2) {
            e2.printStackTrace();
        } catch (InvocationTargetException e3) {
            e3.printStackTrace();
        }
    }

    @Deprecated
    public void shutDownSystem() {
        execRootCmdSilent("reboot -p");
    }

    @Deprecated
    public void rebootSystem() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent intent = new Intent("reboot");
        this.mContext.sendBroadcast(intent);
        execRootCmdSilent("reboot");
    }

    @Deprecated
    public void recoverySystem() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent clearIntent = new Intent("android.intent.action.MASTER_CLEAR");
        clearIntent.putExtra("isReformate", true);
        this.mContext.sendBroadcast(clearIntent);
    }

    @Deprecated
    public void setOpenSystemBar() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ding.systembar.chang");
        systemBarIntent.putExtra("enable", ConfigUtil.WX_FACE_YONG_UNKNOW);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Deprecated
    public void setCloseSystemBar() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ding.systembar.chang");
        systemBarIntent.putExtra("enable", ConfigUtil.WX_FACE_YONG);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Deprecated
    public int getSystemBarState() throws NoSuchMethodException, ClassNotFoundException, SecurityException, NumberFormatException {
        String state = getSystemProperty("persist.sys.barState", ConfigUtil.WX_FACE_YONG);
        int value = Integer.parseInt(state);
        if (value != 0) {
            return 0;
        }
        return 1;
    }

    @Deprecated
    public void setOpenUsbDebug() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ding.adbsetting");
        systemBarIntent.putExtra("enable", ConfigUtil.WX_FACE_YONG);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Deprecated
    public void setCloseUsbDebug() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ding.adbsetting");
        systemBarIntent.putExtra("enable", ConfigUtil.WX_FACE_YONG_UNKNOW);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Deprecated
    public int getUsbDebugState() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String state = getSystemProperty("persist.sys.adbState", ConfigUtil.WX_FACE_YONG);
        return Integer.valueOf(state).intValue();
    }

    @Deprecated
    public void getDefaultInputMethod(String DefaultInputMethodID) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "getDefaultInputMethod请检查是否已调用setContext()");
            return;
        }
        ComponentName componetName = new ComponentName("com.ztl.helper", "com.ztl.helper.ZTLHelperService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "default_input_method");
        intent.putExtra("id", DefaultInputMethodID);
        this.mContext.startService(intent);
    }

    @Deprecated
    public void setSystemDate(int year, int month, int day) {
        LOGD("set system Date " + year + MqttTopic.TOPIC_LEVEL_SEPARATOR + month + MqttTopic.TOPIC_LEVEL_SEPARATOR + day);
        Calendar c = Calendar.getInstance();
        c.set(1, year);
        c.set(2, month + (-1));
        c.set(5, day);
        SystemClock.setCurrentTimeMillis(c.getTimeInMillis());
    }

    @Deprecated
    public void setSystemTime(int hour, int minute, int second, int millisecond) {
        LOGD("set system time " + hour + ":" + minute);
        Calendar c = Calendar.getInstance();
        c.set(11, hour);
        c.set(12, minute);
        c.set(13, second);
        c.set(14, millisecond);
        SystemClock.setCurrentTimeMillis(c.getTimeInMillis());
    }

    @Deprecated
    public void setSystemDateAndTime(int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.set(1, Integer.parseInt(String.valueOf(year)));
        c.set(2, Integer.parseInt(String.valueOf(month)) - 1);
        c.set(5, Integer.parseInt(String.valueOf(day)));
        c.set(11, Integer.parseInt(String.valueOf(hour)));
        c.set(12, Integer.parseInt(String.valueOf(minute)));
        long when = c.getTimeInMillis();
        SystemClock.setCurrentTimeMillis(when);
    }

    @Deprecated
    public int setAutoTimeZone(int checked) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            Settings.Global.putInt(context.getContentResolver(), "auto_time_zone", checked);
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Deprecated
    public int setRaiseSystemBrightness() throws Settings.SettingNotFoundException {
        int curBrightnss = getSystemBrightness();
        return setSystemBrightness(curBrightnss + 1);
    }

    @Deprecated
    public int setLowerSystemBrightness() throws Settings.SettingNotFoundException {
        int curBrightnss = getSystemBrightness();
        return setSystemBrightness(curBrightnss - 1);
    }

    @Deprecated
    public int setSystemBrightness(int brightness) {
        Context context = this.mContext;
        if (context == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            if (brightness >= 0 && brightness <= 255) {
                try {
                    Settings.System.putInt(context.getContentResolver(), "screen_brightness", brightness);
                    Uri uri = Settings.System.getUriFor("screen_brightness");
                    this.mContext.getContentResolver().notifyChange(uri, null);
                    return 0;
                } catch (Exception localException) {
                    localException.printStackTrace();
                    return 0;
                }
            }
            LOGD("brightness index 0~255 , please check it");
            return -1;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Deprecated
    public int getTpOrientation() {
        try {
            String value = getSystemProperty(this.TP_ORIENTATION_PROP, ConfigUtil.WX_FACE_YONG_UNKNOW);
            int ret = Integer.valueOf(value).intValue();
            return ret;
        } catch (Exception e) {
            return 0;
        }
    }

    @Deprecated
    public void setTpOrientation(int orientation, boolean rebootnow) {
        if (orientation < 0 || orientation > 3) {
            return;
        }
        String str = Integer.toString(orientation);
        try {
            setSystemProperty(this.TP_ORIENTATION_PROP, str);
            if (rebootnow) {
                execRootCmdSilent("reboot");
            }
        } catch (Exception e) {
        }
    }

    @Deprecated
    public boolean hasWatchDog() {
        if (isExist("/proc/ztl-wdog/wdog")) {
            return true;
        }
        Log.e(TAG, "系统暂不支持看门狗，如需使用该功能，请联系技术支持");
        return false;
    }

    @Deprecated
    public boolean openWatchDog() {
        if (isOpenWatchDog) {
            Log.e(TAG, "已经打开看门狗，请勿重复打开");
            return true;
        }
        if (isExist("/proc/ztl-wdog/wdog")) {
            Log.e(TAG, "正在使能看门狗");
            execRootCmdSilent("echo 1 > /proc/ztl-wdog/wdog");
            isOpenWatchDog = true;
            Log.e(TAG, "已打开看门狗，进行喂狗");
            feedWatchDog();
            return true;
        }
        Log.e(TAG, "系统暂不支持看门狗，如需使用该功能，请联系技术支持");
        return false;
    }

    @Deprecated
    private void feedWatchDog() {
        if (isOpenWatchDog && this.watchDogThread == null) {
            Thread thread = new Thread(new Runnable() { // from class: ZtlApi.ZtlManager.1
                @Override // java.lang.Runnable
                public void run() throws InterruptedException {
                    while (true) {
                        Log.e(ZtlManager.TAG, "开始喂狗");
                        ZtlManager.this.execRootCmdSilent("echo 2 > /proc/ztl-wdog/wdog");
                        try {
                            Thread.sleep(20000L);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                            Log.e(ZtlManager.TAG, "喂狗线程已退出");
                            return;
                        }
                    }
                }
            });
            this.watchDogThread = thread;
            thread.start();
        }
    }

    @Deprecated
    public boolean closeWatchDog() {
        Thread thread = this.watchDogThread;
        if (thread != null) {
            thread.interrupt();
            this.watchDogThread = null;
        }
        isOpenWatchDog = false;
        execRootCmdSilent("echo 3 > /proc/ztl-wdog/wdog");
        return isRunWatchDog();
    }

    @Deprecated
    public boolean isRunWatchDog() {
        if (ReadFile("/proc/ztl-wdog/wdog").contains(ConfigUtil.WX_FACE_YONG) || ReadFile("/proc/ztl-wdog/wdog").contains(ConfigUtil.WX_FACE_YONG_NOT)) {
            return true;
        }
        if (!ReadFile("/proc/ztl-wdog/wdog").contains("3")) {
            return false;
        }
        return false;
    }

    @Deprecated
    public String watchDogValue() throws IOException {
        String watchdogState = ReadFile("/proc/ztl-wdog/wdog");
        if (watchdogState != null) {
            return watchdogState;
        }
        return watchdogState;
    }

    @Deprecated
    public void setSchedulePowerOn(int hour, int minute, boolean enableSchedulPowerOn) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Calendar c = Calendar.getInstance();
        int year = c.get(1);
        int month = c.get(2);
        int day = c.get(5);
        c.set(year, month, day, hour, minute, 0);
        if (isNew()) {
            c.getTimeInMillis();
            setSchedulePowerOnAndOff("timingOn", c.getTimeInMillis(), 127, enableSchedulPowerOn);
            return;
        }
        System.currentTimeMillis();
        if (!enableSchedulPowerOn) {
            c.setTimeInMillis(0L);
        }
        _setPowerOn(c.getTimeInMillis() / 1000, true);
        Log.d("定时开机设置的时间：", "" + (c.getTimeInMillis() / 1000));
    }

    @Deprecated
    public void setSchedulePowerOff(int hour, int minute, boolean enableSchedulPowerOff) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        long targetTime;
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Calendar c = Calendar.getInstance();
        long curTime = c.getTimeInMillis();
        c.set(11, hour);
        c.set(12, minute);
        c.set(13, 0);
        long targetTime2 = c.getTimeInMillis();
        if (targetTime2 >= curTime) {
            targetTime = targetTime2;
        } else {
            c.add(5, 1);
            targetTime = c.getTimeInMillis();
        }
        if (isNew()) {
            setSchedulePowerOnAndOff("timingOff", targetTime, 127, enableSchedulPowerOff);
            return;
        }
        if (!enableSchedulPowerOff) {
            setSystemProperty("persist.sys.powerOffTime", "unknown");
            setSystemProperty("persist.sys.powerOffEnable", ConfigData.CONFIG_FALSE);
            Log.d(TAG, "已禁用定时关机");
            return;
        }
        Intent intent = new Intent("com.android.settings.action.REQUEST_POWER_OFF");
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, ClientDefaults.MAX_MSG_SIZE);
        AlarmManager am = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
        am.set(0, c.getTimeInMillis(), pendingIntent);
        setSystemProperty("persist.sys.powerOffTime", hour + ":" + minute);
        setSystemProperty("persist.sys.powerOffEnable", ConfigData.CONFIG_TRUE);
        setSystemProperty("persist.sys.powerOffEveryday", ConfigData.CONFIG_TRUE);
        setSystemProperty("persist.sys.powerOffTimeMillis", (targetTime / 1000) + "");
        Log.i(TAG, "Next time power off " + hour + ":" + minute);
    }

    @Deprecated
    public void setPowerOnAlarm(int year, int month, int day, int hour, int minute, boolean enableSchedulPowerOn) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, day, hour, minute, 0);
        if (isNew()) {
            setSchedulePowerOnAndOff("timingOn", cal.getTimeInMillis(), 0, enableSchedulPowerOn);
        } else {
            if (!enableSchedulPowerOn) {
                cal.setTimeInMillis(0L);
            }
            _setPowerOn(cal.getTimeInMillis() / 1000, false);
        }
        Log.d("一次性定时开机设置的时间：", "" + (cal.getTimeInMillis() / 1000));
    }

    @Deprecated
    public void setPowerOffAlarm(int year, int month, int day, int hour, int minute, boolean enableSchedulPowerOff) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Calendar c = Calendar.getInstance();
        long curTime = c.getTimeInMillis() / 1000;
        int month2 = month - 1;
        c.set(year, month2, day, hour, minute, 0);
        long targetTime = c.getTimeInMillis() / 1000;
        if (isNew()) {
            setSchedulePowerOnAndOff("timingOff", c.getTimeInMillis(), 0, enableSchedulPowerOff);
        } else {
            if (!enableSchedulPowerOff) {
                setSystemProperty("persist.sys.powerOffTime", "unknown");
                setSystemProperty("persist.sys.powerOffEnable", ConfigData.CONFIG_FALSE);
                Log.d(TAG, "已禁用定时关机");
                return;
            }
            if (targetTime < curTime) {
                Log.d(TAG, "set false tar " + targetTime + " cur" + curTime);
                setSystemProperty("persist.sys.powerOffEnable", ConfigData.CONFIG_FALSE);
                return;
            }
            Intent intent = new Intent("com.android.settings.action.REQUEST_POWER_OFF");
            PendingIntent pendingIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, ClientDefaults.MAX_MSG_SIZE);
            AlarmManager am = (AlarmManager) this.mContext.getSystemService(NotificationCompat.CATEGORY_ALARM);
            am.set(0, c.getTimeInMillis(), pendingIntent);
            setSystemProperty("persist.sys.powerOffTime", hour + ":" + minute);
            setSystemProperty("persist.sys.powerOffEnable", ConfigData.CONFIG_TRUE);
            setSystemProperty("persist.sys.powerOffEveryday", ConfigData.CONFIG_FALSE);
            setSystemProperty("persist.sys.powerOffTimeMillis", targetTime + "");
        }
        Log.d(TAG, "set next time power off " + year + MqttTopic.TOPIC_LEVEL_SEPARATOR + (month2 + 1) + MqttTopic.TOPIC_LEVEL_SEPARATOR + day + " " + hour + ":" + minute);
    }
}
