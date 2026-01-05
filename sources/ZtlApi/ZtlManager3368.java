package ZtlApi;

import android.content.Intent;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.lang.reflect.InvocationTargetException;

/* loaded from: classes2.dex */
public class ZtlManager3368 extends ZtlManager {
    ZtlManager3368() {
        this.DEBUG_ZTL = SystemProperties.get("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    @Override // ZtlApi.ZtlManager
    public void goToSleep() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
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

    @Override // ZtlApi.ZtlManager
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

    @Override // ZtlApi.ZtlManager
    public void setDisplayOrientation(int rotation) {
        if (this.mContext == null) {
            Log.e("上下文为空", "不执行");
            return;
        }
        if (rotation == getDisplayOrientation()) {
            Log.e("当前方向", "与旋转方向一致，不执行");
            return;
        }
        try {
            setSystemProperty("persist.ztl.hwrotation", rotation + "");
            execRootCmdSilent("reboot");
        } catch (Exception e) {
            Log.e(TAG, "set rotation err!");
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
    public int getSystemBarState() {
        String state = getSystemProperty("persist.sys.barState", ConfigUtil.WX_FACE_YONG);
        return Integer.valueOf(state).intValue();
    }

    @Override // ZtlApi.ZtlManager
    public void setSplitScreenLeftRightEnable(boolean isEnable) {
    }

    @Override // ZtlApi.ZtlManager
    public void setSplitScreenUpDownEnable(boolean isEnable) {
    }

    @Override // ZtlApi.ZtlManager
    public String[] getScreenModes() {
        String displayModes = getSystemProperty("persist.sys.displaymdoes", "");
        String[] modes = displayModes.split(",");
        return modes;
    }

    @Override // ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
        Intent setModeIntent = new Intent("android.ztl.action.SET_SCREEN_MODE");
        setModeIntent.putExtra("mode", mode);
        this.mContext.sendBroadcast(setModeIntent);
    }
}
