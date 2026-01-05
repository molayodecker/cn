package ZtlApi;

import android.content.Intent;
import android.media.AudioManager;
import android.os.SystemProperties;
import android.util.Log;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public class ZtlManagerA33_A64 extends ZtlManager {
    private boolean DEBUG_ZTL;
    private String TAG = "ZtlManagerA33_A64";
    Map<String, Integer> gpios = new HashMap();

    public ZtlManagerA33_A64() {
        this.DEBUG_ZTL = false;
        init_gpiomap();
        this.DEBUG_ZTL = SystemProperties.get("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    @Override // ZtlApi.ZtlManager
    void LOGD(String msg) {
        if (this.DEBUG_ZTL) {
            Log.d(this.TAG, msg);
        }
    }

    @Override // ZtlApi.ZtlManager
    public String getUsbStoragePath() {
        try {
            String usbPath = getSystemProperty("persist.sys.usbDisk", "unKnown");
            return usbPath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // ZtlApi.ZtlManager
    public String getDeviceID() throws IOException {
        File cpuInfo = new File("/sys/class/android_usb/android0/iSerial");
        if (!cpuInfo.exists()) {
            return null;
        }
        try {
            BufferedReader bre = new BufferedReader(new FileReader(cpuInfo));
            String cpuSerial = bre.readLine();
            return cpuSerial;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // ZtlApi.ZtlManager
    public int setRaiseSystemVolume() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            AudioManager am = (AudioManager) this.mContext.getSystemService("audio");
            am.adjustStreamVolume(3, 1, 4);
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Override // ZtlApi.ZtlManager
    public int setLowerSystemVolume() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        try {
            AudioManager am = (AudioManager) this.mContext.getSystemService("audio");
            am.adjustStreamVolume(3, -1, 4);
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setBootPackageActivity(String pkgName, String pkgActivity) {
        if (pkgName != null && pkgActivity != null) {
            execRootCmdSilent("setprop persist.sys.bootPkgName " + pkgName);
            execRootCmdSilent("setprop persist.sys.bootPkgActivity " + pkgActivity);
            return;
        }
        Log.e(this.TAG, "pkgName (" + pkgName + ") or pkgActivity (" + pkgActivity + ") err");
    }

    public int setAppKey(String key) {
        if (key != null) {
            Intent systemBarIntent = new Intent("com.ztl.key");
            systemBarIntent.putExtra("enable", key);
            this.mContext.sendBroadcast(systemBarIntent);
            return 0;
        }
        Log.e(this.TAG, "设置APP加密密钥值错误");
        return -1;
    }

    @Override // ZtlApi.ZtlManager
    public int getDisplayOrientation() {
        Log.e(this.TAG, "等待后续系统开发此功能");
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public void setDisplayOrientation(int rotation) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ztl.rotation");
        systemBarIntent.putExtra("enable", rotation);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void openSystemBar(boolean bOpen) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        String value = bOpen ? ConfigUtil.WX_FACE_YONG_UNKNOW : ConfigUtil.WX_FACE_YONG;
        Intent systemBarIntent = new Intent("com.ztl.systembar");
        systemBarIntent.putExtra("enable", value);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void setOpenSystemBar() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ztl.systembar");
        systemBarIntent.putExtra("enable", ConfigUtil.WX_FACE_YONG);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void setCloseSystemBar() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ztl.systembar");
        systemBarIntent.putExtra("enable", ConfigUtil.WX_FACE_YONG_UNKNOW);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent systemBarIntent = new Intent("com.ztl.vga");
        systemBarIntent.putExtra("enable", mode);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public int getUsbDebugState() {
        Log.e(this.TAG, "等待后续系统开发此功能");
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public int getSystemBarState() {
        Log.e(this.TAG, "等待后续系统开发此功能");
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public void setGpioValue(String port, int value) throws IOException {
        if (!port.contains("PE")) {
            Log.e(this.TAG, "传入参数错误,请传入PE1之类的，实际以规格书为准");
            return;
        }
        Gpio gpio = new Gpio();
        if (!gpio.open(port)) {
            return;
        }
        gpio.setValue("out", value);
    }

    @Override // ZtlApi.ZtlManager
    public int getGpioValue(String port, String direction) throws IOException {
        if (!port.contains("PE")) {
            Log.e(this.TAG, "传入参数错误,请传入PE1之类的，实际以规格书为准");
            return -1;
        }
        Gpio gpio = new Gpio();
        if (!gpio.open(port)) {
            return -1;
        }
        gpio.setDirection(direction);
        return gpio.getValue();
    }

    @Override // ZtlApi.ZtlManager
    public void setGpioDirection(String port, String direction) throws IOException {
        if (!port.contains("PE")) {
            Log.e(this.TAG, "传入参数错误,请传入PE1之类的，实际以规格书为准");
            return;
        }
        Gpio gpio = new Gpio();
        if (!gpio.open(port)) {
            return;
        }
        gpio.setDirection(direction);
    }

    @Override // ZtlApi.ZtlManager
    public String getGpioDirection(String port) {
        if (!port.contains("PE")) {
            Log.e(this.TAG, "传入参数错误,请传入PE1之类的，实际以规格书为准");
            return null;
        }
        Gpio gpio = new Gpio();
        if (gpio.open(port)) {
            return gpio.getDirection();
        }
        return null;
    }

    void init_gpiomap() {
        this.gpios.put("PE1", 129);
        this.gpios.put("PE2", 130);
        this.gpios.put("PE3", Integer.valueOf(R2.attr.behavior_autoHide));
        this.gpios.put("PE4", Integer.valueOf(R2.attr.behavior_fitToContents));
        this.gpios.put("PE7", 135);
    }

    @Override // ZtlApi.ZtlManager
    public int gpioStringToInt(String strGpioName) {
        if (!this.gpios.containsKey(strGpioName)) {
            return -1;
        }
        Object v = this.gpios.get(strGpioName);
        if (v == null) {
            Log.e("gpio", "name" + strGpioName + "缺乏映射，请联系管理员添加");
        }
        return this.gpios.get(strGpioName).intValue();
    }

    @Override // ZtlApi.ZtlManager
    public String[] getCPUFreq() {
        return null;
    }
}
