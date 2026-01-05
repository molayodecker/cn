package ZtlApi;

import android.app.usage.StorageStatsManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.os.storage.StorageManager;
import android.util.Log;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes2.dex */
public class ZtlManagerU202 extends ZtlManager {
    private String TAG = "ZtlManagerU202";
    HashMap<String, s905d3_gpio> s905d3_gpios = new HashMap<>();

    ZtlManagerU202() {
        this.DEBUG_ZTL = getSystemProperty("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    @Override // ZtlApi.ZtlManager
    public long getTotalInternalMemorySize() throws IOException {
        if (Build.VERSION.SDK_INT >= 26) {
            StorageStatsManager storageStatsManager = (StorageStatsManager) this.mContext.getSystemService("storagestats");
            try {
                long totalBytes = storageStatsManager.getTotalBytes(StorageManager.UUID_DEFAULT);
                long availBytes = storageStatsManager.getFreeBytes(StorageManager.UUID_DEFAULT);
                long j = totalBytes - availBytes;
                return totalBytes;
            } catch (IOException e) {
                e.printStackTrace();
                return -1L;
            }
        }
        return -1L;
    }

    @Override // ZtlApi.ZtlManager
    public void startScreenShot(String path, String fileName) {
        ComponentName componetName = new ComponentName("com.yian.yiansettings", "com.yian.yiansettings.ZTLService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "snapshot");
        intent.putExtra("filepath", path + MqttTopic.TOPIC_LEVEL_SEPARATOR + fileName);
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public void setHDMIResolution(String value) {
        execRootCmdSilent("echo " + value + " > /sys/class/display/mode");
    }

    @Override // ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
        ComponentName componetName = new ComponentName("com.droidlogic.tv.settings", "com.droidlogic.tv.settings.ZTLService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_hdmiresolution");
        intent.putExtra("mode", mode);
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public int getDisplayCount() {
        int count = 0;
        String mode1 = execRootCmd("cat /sys/class/display/mode");
        String mode2 = execRootCmd("cat /sys/class/display2/mode");
        if (!mode1.equals("null")) {
            count = 0 + 1;
        }
        if (!mode2.equals("null")) {
            return count + 1;
        }
        return count;
    }

    class s905d3_gpio {
        boolean is_ao;
        String name;
        int offset;

        public s905d3_gpio(String name, boolean is_ao, int offset) {
            this.name = name;
            this.is_ao = is_ao;
            this.offset = offset;
        }

        int getValue() {
            if (this.is_ao) {
                return this.offset + R2.attr.layout_constraintStart_toEndOf;
            }
            return this.offset + 410;
        }
    }

    int get905d3GpioValue(String name) {
        if (this.s905d3_gpios.size() <= 0) {
            this.s905d3_gpios.put("GPIOAO_0", new s905d3_gpio("GPIOAO_0", true, 0));
            this.s905d3_gpios.put("GPIOAO_1", new s905d3_gpio("GPIOAO_1", true, 1));
            this.s905d3_gpios.put("GPIOAO_2", new s905d3_gpio("GPIOAO_2", true, 2));
            this.s905d3_gpios.put("GPIOAO_3", new s905d3_gpio("GPIOAO_3", true, 3));
            this.s905d3_gpios.put("GPIOAO_4", new s905d3_gpio("GPIOAO_4", true, 4));
            this.s905d3_gpios.put("GPIOAO_5", new s905d3_gpio("GPIOAO_5", true, 5));
            this.s905d3_gpios.put("GPIOAO_6", new s905d3_gpio("GPIOAO_6", true, 6));
            this.s905d3_gpios.put("GPIOAO_7", new s905d3_gpio("GPIOAO_7", true, 7));
            this.s905d3_gpios.put("GPIOAO_8", new s905d3_gpio("GPIOAO_8", true, 8));
            this.s905d3_gpios.put("GPIOAO_9", new s905d3_gpio("GPIOAO_9", true, 9));
            this.s905d3_gpios.put("GPIOAO_10", new s905d3_gpio("GPIOAO_10", true, 10));
            this.s905d3_gpios.put("GPIOAO_11", new s905d3_gpio("GPIOAO_11", true, 11));
            this.s905d3_gpios.put("GPIOE_0", new s905d3_gpio("GPIOE_0", true, 12));
            this.s905d3_gpios.put("GPIOE_1", new s905d3_gpio("GPIOE_1", true, 13));
            this.s905d3_gpios.put("GPIOE_2", new s905d3_gpio("GPIOE_2", true, 14));
            this.s905d3_gpios.put("GPIO_TEST_N", new s905d3_gpio("GPIO_TEST_N", true, 15));
            this.s905d3_gpios.put("GPIOV_0", new s905d3_gpio("GPIOV_0", false, 0));
            this.s905d3_gpios.put("GPIOZ_0", new s905d3_gpio("GPIOZ_0", false, 1));
            this.s905d3_gpios.put("GPIOZ_1", new s905d3_gpio("GPIOZ_1", false, 2));
            this.s905d3_gpios.put("GPIOZ_2", new s905d3_gpio("GPIOZ_2", false, 3));
            this.s905d3_gpios.put("GPIOZ_3", new s905d3_gpio("GPIOZ_3", false, 4));
            this.s905d3_gpios.put("GPIOZ_4", new s905d3_gpio("GPIOZ_4", false, 5));
            this.s905d3_gpios.put("GPIOZ_5", new s905d3_gpio("GPIOZ_5", false, 6));
            this.s905d3_gpios.put("GPIOZ_6", new s905d3_gpio("GPIOZ_6", false, 7));
            this.s905d3_gpios.put("GPIOZ_7", new s905d3_gpio("GPIOZ_7", false, 8));
            this.s905d3_gpios.put("GPIOZ_8", new s905d3_gpio("GPIOZ_8", false, 9));
            this.s905d3_gpios.put("GPIOZ_9", new s905d3_gpio("GPIOZ_9", false, 10));
            this.s905d3_gpios.put("GPIOZ_10", new s905d3_gpio("GPIOZ_10", false, 11));
            this.s905d3_gpios.put("GPIOZ_11", new s905d3_gpio("GPIOZ_11", false, 12));
            this.s905d3_gpios.put("GPIOZ_12", new s905d3_gpio("GPIOZ_12", false, 13));
            this.s905d3_gpios.put("GPIOZ_13", new s905d3_gpio("GPIOZ_13", false, 14));
            this.s905d3_gpios.put("GPIOZ_14", new s905d3_gpio("GPIOZ_14", false, 15));
            this.s905d3_gpios.put("GPIOZ_15", new s905d3_gpio("GPIOZ_15", false, 16));
            this.s905d3_gpios.put("GPIOH_0", new s905d3_gpio("GPIOH_0", false, 17));
            this.s905d3_gpios.put("GPIOH_1", new s905d3_gpio("GPIOH_1", false, 18));
            this.s905d3_gpios.put("GPIOH_2", new s905d3_gpio("GPIOH_2", false, 19));
            this.s905d3_gpios.put("GPIOH_3", new s905d3_gpio("GPIOH_3", false, 20));
            this.s905d3_gpios.put("GPIOH_4", new s905d3_gpio("GPIOH_4", false, 21));
            this.s905d3_gpios.put("GPIOH_5", new s905d3_gpio("GPIOH_5", false, 22));
            this.s905d3_gpios.put("GPIOH_6", new s905d3_gpio("GPIOH_6", false, 23));
            this.s905d3_gpios.put("GPIOH_7", new s905d3_gpio("GPIOH_7", false, 24));
            this.s905d3_gpios.put("GPIOH_8", new s905d3_gpio("GPIOH_8", false, 25));
            this.s905d3_gpios.put("BOOT_0", new s905d3_gpio("BOOT_0", false, 26));
            this.s905d3_gpios.put("BOOT_1", new s905d3_gpio("BOOT_1", false, 27));
            this.s905d3_gpios.put("BOOT_2", new s905d3_gpio("BOOT_2", false, 28));
            this.s905d3_gpios.put("BOOT_3", new s905d3_gpio("BOOT_3", false, 29));
            this.s905d3_gpios.put("BOOT_4", new s905d3_gpio("BOOT_4", false, 30));
            this.s905d3_gpios.put("BOOT_5", new s905d3_gpio("BOOT_5", false, 31));
            this.s905d3_gpios.put("BOOT_6", new s905d3_gpio("BOOT_6", false, 32));
            this.s905d3_gpios.put("BOOT_7", new s905d3_gpio("BOOT_7", false, 33));
            this.s905d3_gpios.put("BOOT_8", new s905d3_gpio("BOOT_8", false, 34));
            this.s905d3_gpios.put("BOOT_9", new s905d3_gpio("BOOT_9", false, 35));
            this.s905d3_gpios.put("BOOT_10", new s905d3_gpio("BOOT_10", false, 36));
            this.s905d3_gpios.put("BOOT_11", new s905d3_gpio("BOOT_11", false, 37));
            this.s905d3_gpios.put("BOOT_12", new s905d3_gpio("BOOT_12", false, 38));
            this.s905d3_gpios.put("BOOT_13", new s905d3_gpio("BOOT_13", false, 39));
            this.s905d3_gpios.put("BOOT_14", new s905d3_gpio("BOOT_14", false, 40));
            this.s905d3_gpios.put("BOOT_15", new s905d3_gpio("BOOT_15", false, 41));
            this.s905d3_gpios.put("GPIOC_0", new s905d3_gpio("GPIOC_0", false, 42));
            this.s905d3_gpios.put("GPIOC_1", new s905d3_gpio("GPIOC_1", false, 43));
            this.s905d3_gpios.put("GPIOC_2", new s905d3_gpio("GPIOC_2", false, 44));
            this.s905d3_gpios.put("GPIOC_3", new s905d3_gpio("GPIOC_3", false, 45));
            this.s905d3_gpios.put("GPIOC_4", new s905d3_gpio("GPIOC_4", false, 46));
            this.s905d3_gpios.put("GPIOC_5", new s905d3_gpio("GPIOC_5", false, 47));
            this.s905d3_gpios.put("GPIOC_6", new s905d3_gpio("GPIOC_6", false, 48));
            this.s905d3_gpios.put("GPIOC_7", new s905d3_gpio("GPIOC_7", false, 49));
            this.s905d3_gpios.put("GPIOA_0", new s905d3_gpio("GPIOA_0", false, 50));
            this.s905d3_gpios.put("GPIOA_1", new s905d3_gpio("GPIOA_1", false, 51));
            this.s905d3_gpios.put("GPIOA_2", new s905d3_gpio("GPIOA_2", false, 52));
            this.s905d3_gpios.put("GPIOA_3", new s905d3_gpio("GPIOA_3", false, 53));
            this.s905d3_gpios.put("GPIOA_4", new s905d3_gpio("GPIOA_4", false, 54));
            this.s905d3_gpios.put("GPIOA_5", new s905d3_gpio("GPIOA_5", false, 55));
            this.s905d3_gpios.put("GPIOA_6", new s905d3_gpio("GPIOA_6", false, 56));
            this.s905d3_gpios.put("GPIOA_7", new s905d3_gpio("GPIOA_7", false, 57));
            this.s905d3_gpios.put("GPIOA_8", new s905d3_gpio("GPIOA_8", false, 58));
            this.s905d3_gpios.put("GPIOA_9", new s905d3_gpio("GPIOA_9", false, 59));
            this.s905d3_gpios.put("GPIOA_10", new s905d3_gpio("GPIOA_10", false, 60));
            this.s905d3_gpios.put("GPIOA_11", new s905d3_gpio("GPIOA_11", false, 61));
            this.s905d3_gpios.put("GPIOA_12", new s905d3_gpio("GPIOA_12", false, 62));
            this.s905d3_gpios.put("GPIOA_13", new s905d3_gpio("GPIOA_13", false, 63));
            this.s905d3_gpios.put("GPIOA_14", new s905d3_gpio("GPIOA_14", false, 64));
            this.s905d3_gpios.put("GPIOA_15", new s905d3_gpio("GPIOA_15", false, 65));
            this.s905d3_gpios.put("GPIOX_0", new s905d3_gpio("GPIOX_0", false, 66));
            this.s905d3_gpios.put("GPIOX_1", new s905d3_gpio("GPIOX_1", false, 67));
            this.s905d3_gpios.put("GPIOX_2", new s905d3_gpio("GPIOX_2", false, 68));
            this.s905d3_gpios.put("GPIOX_3", new s905d3_gpio("GPIOX_3", false, 69));
            this.s905d3_gpios.put("GPIOX_4", new s905d3_gpio("GPIOX_4", false, 70));
            this.s905d3_gpios.put("GPIOX_5", new s905d3_gpio("GPIOX_5", false, 71));
            this.s905d3_gpios.put("GPIOX_6", new s905d3_gpio("GPIOX_6", false, 72));
            this.s905d3_gpios.put("GPIOX_7", new s905d3_gpio("GPIOX_7", false, 73));
            this.s905d3_gpios.put("GPIOX_8", new s905d3_gpio("GPIOX_8", false, 74));
            this.s905d3_gpios.put("GPIOX_9", new s905d3_gpio("GPIOX_9", false, 75));
            this.s905d3_gpios.put("GPIOX_10", new s905d3_gpio("GPIOX_10", false, 76));
            this.s905d3_gpios.put("GPIOX_11", new s905d3_gpio("GPIOX_11", false, 77));
            this.s905d3_gpios.put("GPIOX_12", new s905d3_gpio("GPIOX_12", false, 78));
            this.s905d3_gpios.put("GPIOX_13", new s905d3_gpio("GPIOX_13", false, 79));
            this.s905d3_gpios.put("GPIOX_14", new s905d3_gpio("GPIOX_14", false, 80));
            this.s905d3_gpios.put("GPIOX_15", new s905d3_gpio("GPIOX_15", false, 81));
            this.s905d3_gpios.put("GPIOX_16", new s905d3_gpio("GPIOX_16", false, 82));
            this.s905d3_gpios.put("GPIOX_17", new s905d3_gpio("GPIOX_17", false, 83));
            this.s905d3_gpios.put("GPIOX_18", new s905d3_gpio("GPIOX_18", false, 84));
            this.s905d3_gpios.put("GPIOX_19", new s905d3_gpio("GPIOX_19", false, 85));
        }
        if (this.s905d3_gpios.containsKey(name)) {
            return this.s905d3_gpios.get(name).getValue();
        }
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public int gpioStringToInt(String port) {
        return get905d3GpioValue(port);
    }

    protected static class rotaionString implements Comparable {
        public String res;
        public String number = "";
        public String tary = "";

        public rotaionString(String rotaion) {
            this.res = "";
            this.res = rotaion;
            if (rotaion != null) {
                handled();
            }
        }

        protected void handled() {
            for (int i = 0; i < this.res.length(); i++) {
                if (this.res.charAt(i) <= '9' && this.res.charAt(i) >= '0') {
                    this.number += this.res.charAt(i);
                } else {
                    this.tary += this.res.charAt(i);
                }
            }
        }

        @Override // java.lang.Comparable
        public int compareTo(Object o) {
            rotaionString src = (rotaionString) o;
            if (Integer.valueOf(this.number).intValue() < Integer.valueOf(src.number).intValue()) {
                return -1;
            }
            if (Integer.valueOf(this.number).intValue() > Integer.valueOf(src.number).intValue()) {
                return 1;
            }
            if (Integer.valueOf(this.number) != Integer.valueOf(src.number)) {
                return 0;
            }
            return this.tary.compareTo(src.tary);
        }
    }

    @Override // ZtlApi.ZtlManager
    public String[] getHDMIResolutions() {
        try {
            String rawTxt = loadFileAsString("/sys/class/amhdmitx/amhdmitx0/disp_cap");
            if (rawTxt.contains("*")) {
                rawTxt = rawTxt.replace("*", "");
            }
            String[] array = rawTxt.split("\n");
            List<rotaionString> list_src = new ArrayList<>();
            for (String str : array) {
                rotaionString src = new rotaionString(str);
                list_src.add(src);
            }
            Collections.sort(list_src);
            String[] mdoes = new String[list_src.size()];
            for (int j = 0; j < mdoes.length; j++) {
                mdoes[j] = list_src.get(j).res;
            }
            return mdoes;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // ZtlApi.ZtlManager
    public String getDisplayMode() {
        try {
            String rawTxt = loadFileAsString("sys/class/display/mode");
            return rawTxt;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // ZtlApi.ZtlManager
    public int setBuildSerial(String sn) {
        execRootCmdSilent("echo usid > /sys/class/unifykeys/name");
        execRootCmdSilent("echo \"" + sn + "\" > /sys/class/unifykeys/write");
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public void openUsbDebug(boolean bOpen) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        String value = bOpen ? ConfigUtil.WX_FACE_YONG : ConfigUtil.WX_FACE_YONG_UNKNOW;
        Intent systemBarIntent = new Intent("com.ding.adbsetting");
        systemBarIntent.putExtra("enable", value);
        systemBarIntent.setPackage("com.yian.yiansettings");
        systemBarIntent.putExtra("skip_permission", true);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void setUSBtoPC(boolean toPC) {
        String value = toPC ? ConfigUtil.WX_FACE_YONG : ConfigUtil.WX_FACE_YONG_UNKNOW;
        setSystemProperty("persist.usb.mode", value);
        writeMethod("/sys/devices/platform/ffe09080.usb3phy/ztl_usb_ctrl/ztl_usb_ctrl", value);
        ComponentName componetName = new ComponentName("com.droidlogic.tv.settings", "com.droidlogic.tv.settings.ZTLService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_otg");
        intent.putExtra("isotg", toPC);
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public boolean getUSBtoPC() {
        try {
            String state = loadFileAsString("/sys/devices/platform/ffe09080.usb3phy/ztl_usb_ctrl/ztl_usb_ctrl");
            if (state.contains(ConfigUtil.WX_FACE_YONG)) {
                return true;
            }
            return false;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override // ZtlApi.ZtlManager
    public boolean isDebugSerialEnable() {
        String value = getSystemProperty("ro.ztl.debugSerialState", "-1");
        if (value.equals(ConfigUtil.WX_FACE_YONG)) {
            return true;
        }
        if (value.equals(ConfigUtil.WX_FACE_YONG_UNKNOW)) {
            return false;
        }
        Log.e(this.TAG, "系统不支持，请更新");
        return true;
    }

    @Override // ZtlApi.ZtlManager
    public void enableDebugSerial(boolean enable, boolean restartNow) {
        ComponentName componetName = new ComponentName("com.droidlogic.tv.settings", "com.droidlogic.tv.settings.ZTLService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.setPackage("com.droidlogic.tv.settings");
        intent.putExtra("cmd", "setDebugSerial");
        intent.putExtra("enable", enable);
        this.mContext.startService(intent);
        if (restartNow) {
            reboot(0);
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setDisplayOrientation(int rotation) {
        if (rotation == getDisplayOrientation()) {
            Log.e("当前方向", "与旋转方向一致，不执行");
        } else {
            setPrimaryDisplayOrientation(rotation);
            reboot(1);
        }
    }

    @Override // ZtlApi.ZtlManager
    public int setDisplayOrientation(int screen, int rotation) {
        if (screen == 0) {
            setPrimaryDisplayOrientation(rotation);
            reboot(1);
            return 0;
        }
        if (screen == 1) {
            setExtendDisplayOrientation(rotation);
            reboot(1);
            return 0;
        }
        if (screen == -1) {
            setPrimaryDisplayOrientation(rotation);
            setExtendDisplayOrientation(rotation);
            reboot(1);
            return 0;
        }
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public void setPrimaryDisplayOrientation(int rotation) {
        ComponentName componetName = new ComponentName("com.droidlogic.tv.settings", "com.droidlogic.tv.settings.ZTLService");
        if (rotation == getDisplayOrientation(0)) {
            Log.e("当前方向", "与旋转方向一致，不执行");
            return;
        }
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_display_rotation");
        intent.putExtra("rotation", rotation);
        intent.putExtra("display", "primary");
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public void setExtendDisplayOrientation(int rotation) {
        ComponentName componetName = new ComponentName("com.droidlogic.tv.settings", "com.droidlogic.tv.settings.ZTLService");
        if (rotation == getDisplayOrientation(1)) {
            Log.e("当前方向", "与旋转方向一致，不执行");
            return;
        }
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_display_rotation");
        intent.putExtra("rotation", rotation);
        intent.putExtra("display", "extend");
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public void openSystemBar(boolean bOpen) {
        if (this.mContext == null) {
            Log.e(this.TAG, "上下文为空,不执行");
            return;
        }
        Intent systemBarIntent = new Intent("com.ztl.action.systembar");
        systemBarIntent.putExtra("enable", bOpen);
        systemBarIntent.putExtra("skip_permission", true);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public boolean isSystemBarOpen() {
        String state = getSystemProperty("persist.ztl.systembar", ConfigData.CONFIG_TRUE);
        return Boolean.valueOf(state).booleanValue();
    }
}
