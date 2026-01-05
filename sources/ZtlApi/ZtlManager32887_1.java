package ZtlApi;

import android.content.Intent;
import android.os.SystemProperties;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class ZtlManager32887_1 extends ZtlManager {
    static final String SYSTEM_BAR_HIDE = "hide";
    static final String SYSTEM_BAR_SHOW = "show";
    static final String SYSTEM_BAR_STATE = "persist.sys.systemBar";
    private static final String SYS_NODE_VGA_MODE = "/sys/devices/platform/display-subsystem/drm/card0/card0-VGA-1/mode";
    private static final String SYS_NODE_VGA_MODES = "/sys/devices/platform/display-subsystem/drm/card0/card0-VGA-1/modes";
    Map<String, Integer> gpios = new HashMap();

    ZtlManager32887_1() {
        init_gpiomap();
    }

    private List<String> readStrListFromFile(String pathname) throws IOException {
        List<String> fileStrings = new ArrayList<>();
        File filename = new File(pathname);
        InputStreamReader reader = new InputStreamReader(new FileInputStream(filename));
        BufferedReader br = new BufferedReader(reader);
        while (true) {
            String line = br.readLine();
            if (line != null) {
                fileStrings.add(line);
            } else {
                Log.d(ZtlManager.TAG, "readStrListFromFile - " + fileStrings.toString());
                return fileStrings;
            }
        }
    }

    private String readStrFromFile(String filename) throws IOException {
        Log.d(ZtlManager.TAG, "readStrFromFile - " + filename);
        File f = new File(filename);
        InputStreamReader reader = new InputStreamReader(new FileInputStream(f));
        BufferedReader br = new BufferedReader(reader);
        String line = br.readLine();
        return line;
    }

    public void LwlTest(int a) {
        Log.d(ZtlManager.TAG, "LLLLL ----> " + a);
        try {
            readStrListFromFile(SYS_NODE_VGA_MODES);
            readStrFromFile(SYS_NODE_VGA_MODE);
            Log.d(ZtlManager.TAG, getDisplayMode());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // ZtlApi.ZtlManager
    public String[] getHDMIResolutions() {
        try {
            String sss = loadFileAsString("/sys/class/drm/card0-HDMI-A-1/modes");
            String[] texts = sss.split("\n");
            return texts;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // ZtlApi.ZtlManager
    public int getDisplayOrientation() {
        String state = getSystemProperty("persist.sys.orientation", ConfigUtil.WX_FACE_YONG_UNKNOW);
        return Integer.valueOf(state).intValue();
    }

    @Override // ZtlApi.ZtlManager
    public void openSystemBar(boolean bOpen) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
        } else if (bOpen) {
            Intent systemBarIntent = new Intent("ZTL.ACTION.OPEN.SYSTEMBAR");
            this.mContext.sendBroadcast(systemBarIntent);
        } else {
            Intent systemBarIntent2 = new Intent("ZTL.ACTION.CLOSE.SYSTEMBAR");
            this.mContext.sendBroadcast(systemBarIntent2);
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setOpenSystemBar() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
        } else {
            Intent systemBarIntent = new Intent("ZTL.ACTION.OPEN.SYSTEMBAR");
            this.mContext.sendBroadcast(systemBarIntent);
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setCloseSystemBar() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
        } else {
            Intent systemBarIntent = new Intent("ZTL.ACTION.CLOSE.SYSTEMBAR");
            this.mContext.sendBroadcast(systemBarIntent);
        }
    }

    @Override // ZtlApi.ZtlManager
    public boolean isSystemBarOpen() {
        String state = SystemProperties.get(SYSTEM_BAR_STATE);
        return state.equals(SYSTEM_BAR_SHOW) || !state.equals(SYSTEM_BAR_HIDE);
    }

    @Override // ZtlApi.ZtlManager
    public int getSystemBarState() {
        String state = SystemProperties.get(SYSTEM_BAR_STATE);
        if (state.equals(SYSTEM_BAR_SHOW)) {
            return 1;
        }
        if (state.equals(SYSTEM_BAR_HIDE)) {
            return 0;
        }
        return -1;
    }

    @Override // ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
        setSystemProperty("persist.sys.screenmode", mode);
        setSystemProperty("ztl.Screen", "Set");
        setDisplayResolution(mode);
    }

    @Override // ZtlApi.ZtlManager
    public String getHDMIState() {
        return execRootCmd("cat /sys/class/drm/card0-HDMI-A-1/status");
    }

    @Override // ZtlApi.ZtlManager
    public void setHDMIEnable(boolean enable) {
        if (enable) {
            execRootCmdSilent("echo on > /sys/class/drm/card0-HDMI-A-1/status");
        } else {
            execRootCmdSilent("echo off > /sys/class/drm/card0-HDMI-A-1/status");
        }
    }

    void init_gpiomap() {
        this.gpios.put("GPIO0_A0", 0);
        this.gpios.put("GPIO0_A1", 1);
        this.gpios.put("GPIO0_A2", 2);
        this.gpios.put("GPIO0_A3", 3);
        this.gpios.put("GPIO0_A4", 4);
        this.gpios.put("GPIO0_A5", 5);
        this.gpios.put("GPIO0_A6", 6);
        this.gpios.put("GPIO0_A7", 7);
        this.gpios.put("GPIO0_B0", 8);
        this.gpios.put("GPIO0_B1", 9);
        this.gpios.put("GPIO0_B2", 10);
        this.gpios.put("GPIO0_B3", 11);
        this.gpios.put("GPIO0_B4", 12);
        this.gpios.put("GPIO0_B5", 13);
        this.gpios.put("GPIO0_B6", 14);
        this.gpios.put("GPIO0_B7", 15);
        this.gpios.put("GPIO0_C0", 16);
        this.gpios.put("GPIO0_C1", 17);
        this.gpios.put("GPIO0_C2", 18);
        this.gpios.put("GPIO0_C3", 19);
        this.gpios.put("GPIO0_C4", 20);
        this.gpios.put("GPIO0_C5", 21);
        this.gpios.put("GPIO0_C6", 22);
        this.gpios.put("GPIO0_C7", 23);
        this.gpios.put("GPIO0_D0", 24);
    }

    @Override // ZtlApi.ZtlManager
    public int gpioStringToInt(String strGpioName) {
        Object v = this.gpios.get(strGpioName);
        if (v != null) {
            return super.gpioStringToInt(strGpioName);
        }
        return super.gpioStringToInt(strGpioName) - 8;
    }

    @Override // ZtlApi.ZtlManager
    public void setGPUMode(String mode) {
        String fmt = String.format("echo " + mode + " >/sys/bus/platform/devices/ffa30000.gpu/devfreq/ffa30000.gpu/governor", new Object[0]);
        execRootCmdSilent(fmt);
    }

    @Override // ZtlApi.ZtlManager
    public int getCPUTemp() {
        String value = getOnelinevalue("/sys/class/thermal/thermal_zone0/temp");
        if (value != null) {
            return Integer.valueOf(value).intValue() / 1000;
        }
        return -1;
    }
}
