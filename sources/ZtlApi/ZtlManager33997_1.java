package ZtlApi;

import ZtlApi.ZtlManagerU202;
import android.content.Intent;
import android.os.SystemProperties;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes2.dex */
public class ZtlManager33997_1 extends ZtlManager {
    ZtlManager33997_1() {
        this.DEBUG_ZTL = SystemProperties.get("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    @Override // ZtlApi.ZtlManager
    public boolean isUsbDebugOpen() {
        String state = getSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG);
        if (state.contains(ConfigUtil.WX_FACE_YONG)) {
            return false;
        }
        return true;
    }

    @Override // ZtlApi.ZtlManager
    public String getHDMIState() {
        return execRootCmd("cat /sys/devices/virtual/switch/hdmi/state");
    }

    @Override // ZtlApi.ZtlManager
    public void setHDMIEnable(boolean enable) {
        if (enable) {
            execRootCmdSilent("echo on > /sys/class/drm/card0-HDMI-A-1/status");
        } else {
            execRootCmdSilent("echo off > /sys/class/drm/card0-HDMI-A-1/status");
        }
    }

    @Override // ZtlApi.ZtlManager
    public int getUsbDebugState() {
        String state;
        String state2 = getSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG);
        if (state2.equals(ConfigUtil.WX_FACE_YONG_UNKNOW) || state2.equals(ConfigUtil.WX_FACE_YONG_NOT)) {
            state = ConfigUtil.WX_FACE_YONG;
        } else {
            state = ConfigUtil.WX_FACE_YONG_UNKNOW;
        }
        return Integer.valueOf(state).intValue();
    }

    @Override // ZtlApi.ZtlManager
    public boolean getUSBtoPC() {
        String state = getSystemProperty("persist.usb.mode", "");
        if (state.equals(ConfigUtil.WX_FACE_YONG_NOT)) {
            return true;
        }
        return false;
    }

    @Override // ZtlApi.ZtlManager
    public void setUSBtoPC(boolean toPC) {
        if (toPC) {
            setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG_NOT);
            writeMethod("/sys/kernel/debug/usb@fe800000/rk_usb_force_mode", ConfigUtil.WX_FACE_YONG_NOT);
        } else {
            setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG);
            writeMethod("/sys/kernel/debug/usb@fe800000/rk_usb_force_mode", ConfigUtil.WX_FACE_YONG);
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setSplitScreenLeftRightEnable(boolean isEnable) {
        Log.e("ztllib", "unsupport fucntion now for this board.todo later.");
    }

    @Override // ZtlApi.ZtlManager
    public void setSplitScreenUpDownEnable(boolean isEnable) {
        Log.e("ztllib", "unsupport fucntion now for this board.todo later.");
    }

    @Override // ZtlApi.ZtlManager
    public String[] getHDMIResolutions() {
        try {
            String rawTxt = loadFileAsString("/sys/class/drm/card0-HDMI-A-1/modes");
            String[] array = rawTxt.split("\n");
            List<ZtlManagerU202.rotaionString> list_src = new ArrayList<>();
            for (String str : array) {
                ZtlManagerU202.rotaionString src = new ZtlManagerU202.rotaionString(str);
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
    public String[] getScreenModes() {
        String displayModes = getSystemProperty("persist.sys.displaymdoes", "");
        String[] modes = displayModes.split(",");
        return modes;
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

    @Override // ZtlApi.ZtlManager
    public void setGPUMode(String mode) {
        String fmt = String.format("echo " + mode + " >/sys/bus/platform/devices/ff9a0000.gpu/devfreq/ff9a0000.gpu/governor", new Object[0]);
        execRootCmdSilent(fmt);
    }
}
