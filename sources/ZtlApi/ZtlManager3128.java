package ZtlApi;

import android.content.Intent;
import android.media.AudioManager;
import android.os.SystemProperties;
import android.util.Log;
import com.fantasy.doubledatepicker.DoubleDateSelectDialog;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes2.dex */
public class ZtlManager3128 extends ZtlManager {
    static final String SYSTEM_BAR_HIDE = "hide";
    static final String SYSTEM_BAR_SHOW = "show";
    static final String SYSTEM_BAR_STATE = "persist.sys.systemBar";
    private static final String SYS_NODE_VGA_MODE = "/sys/devices/platform/display-subsystem/drm/card0/card0-VGA-1/mode";
    private static final String SYS_NODE_VGA_MODES = "/sys/devices/platform/display-subsystem/drm/card0/card0-VGA-1/modes";
    private String TAG = "Arctan";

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
                Log.d(this.TAG, "readStrListFromFile - " + fileStrings.toString());
                return fileStrings;
            }
        }
    }

    private String readStrFromFile(String filename) throws IOException {
        Log.d(this.TAG, "readStrFromFile - " + filename);
        File f = new File(filename);
        InputStreamReader reader = new InputStreamReader(new FileInputStream(f));
        BufferedReader br = new BufferedReader(reader);
        String line = br.readLine();
        return line;
    }

    public void LwlTest(int a) {
        Log.d(this.TAG, "22LLLLL ----> " + a);
        try {
            readStrListFromFile(SYS_NODE_VGA_MODES);
            readStrFromFile(SYS_NODE_VGA_MODE);
            Log.d(this.TAG, getDisplayMode());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    ZtlManager3128() {
        this.DEBUG_ZTL = getSystemProperty("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    @Override // ZtlApi.ZtlManager
    public void setSystemDate(int year, int month, int day) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        LOGD("set system Date " + year + MqttTopic.TOPIC_LEVEL_SEPARATOR + month + MqttTopic.TOPIC_LEVEL_SEPARATOR + day);
        Intent mIntent = new Intent("com.ztl.action.setdate");
        mIntent.putExtra(DoubleDateSelectDialog.YEAR, year);
        mIntent.putExtra(DoubleDateSelectDialog.MONTH, month);
        mIntent.putExtra(DoubleDateSelectDialog.DAY, day);
        this.mContext.sendBroadcast(mIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void setAutoDateTime(boolean z) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent intent = new Intent("com.ztl.action.autodatetime");
        intent.putExtra("checked", z ? 1 : 0);
        this.mContext.sendBroadcast(intent);
    }

    @Override // ZtlApi.ZtlManager
    public int setAutoDateTime(int checked) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        Intent mIntent = new Intent("com.ztl.action.autodatetime");
        mIntent.putExtra("checked", checked);
        this.mContext.sendBroadcast(mIntent);
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public int setRaiseSystemVolume() {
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
    public int setSystemBrightness(int brightness) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        Log.d("Arctan", "ztl enter set ");
        try {
            if (brightness >= 0 && brightness <= 255) {
                try {
                    Log.d("Arctan", "before send brodcast");
                    Intent mIntent = new Intent("ZTL.ACTION.SET.SYSTEMBRIGHTNESS");
                    mIntent.putExtra("ztl_brightness", brightness);
                    this.mContext.sendBroadcast(mIntent);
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

    @Override // ZtlApi.ZtlManager
    public int getDisplayOrientation() {
        String state = getSystemProperty("persist.sys.ztlOrientation", ConfigUtil.WX_FACE_YONG_UNKNOW);
        return Integer.valueOf(state).intValue();
    }

    @Override // ZtlApi.ZtlManager
    public void openSystemBar(boolean bOpen) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
        } else if (bOpen) {
            Intent systemBarOpen = new Intent("ZTL.ACTION.OPEN.SYSTEMBAR");
            this.mContext.sendBroadcast(systemBarOpen);
        } else {
            Intent systemBarClose = new Intent("ZTL.ACTION.CLOSE.SYSTEMBAR");
            this.mContext.sendBroadcast(systemBarClose);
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
        return !state.equals(SYSTEM_BAR_SHOW) && state.equals(SYSTEM_BAR_HIDE);
    }

    @Override // ZtlApi.ZtlManager
    public int getSystemBarState() {
        String state = SystemProperties.get(SYSTEM_BAR_STATE);
        if (state.equals(SYSTEM_BAR_SHOW)) {
            return 1;
        }
        if (!state.equals(SYSTEM_BAR_HIDE)) {
            return -1;
        }
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public String[] getScreenModes() {
        String displayModes = getSystemProperty("persist.sys.displaymdoes", "");
        String[] modes = displayModes.split(",");
        return modes;
    }

    @Override // ZtlApi.ZtlManager
    public String getHDMIState() {
        return execRootCmd("cat /sys/devices/virtual/switch/hdmi/state");
    }

    @Override // ZtlApi.ZtlManager
    public void setHDMIEnable(boolean enable) {
        if (enable) {
            execRootCmdSilent("echo 1 > /sys/devices/virtual/display/HDMI/enable");
        } else {
            execRootCmdSilent("echo 0 > /sys/devices/virtual/display/HDMI/enable");
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent setModeIntent = new Intent("android.ztl.action.SET_SCREEN_MODE");
        setModeIntent.putExtra("mode", mode);
        this.mContext.sendBroadcast(setModeIntent);
    }
}
