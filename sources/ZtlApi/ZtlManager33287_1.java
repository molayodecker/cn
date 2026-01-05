package ZtlApi;

import android.content.Intent;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;

/* loaded from: classes2.dex */
public class ZtlManager33287_1 extends ZtlManager {
    @Override // ZtlApi.ZtlManager
    public void goToSleep() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent mIntent = new Intent("com.ztl.action.boardstate");
        mIntent.putExtra("state", 0);
        this.mContext.sendBroadcast(mIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void wakeUp() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent mIntent = new Intent("com.ztl.action.boardstate");
        mIntent.putExtra("state", 1);
        this.mContext.sendBroadcast(mIntent);
    }

    @Override // ZtlApi.ZtlManager
    public void setAutoTimezone(boolean z) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent intent = new Intent("com.ztl.action.autotimezone");
        intent.putExtra("checked", z ? 1 : 0);
        this.mContext.sendBroadcast(intent);
    }

    @Override // ZtlApi.ZtlManager
    public int setAutoTimeZone(int checked) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        Intent mIntent = new Intent("com.ztl.action.autotimezone");
        mIntent.putExtra("checked", checked);
        this.mContext.sendBroadcast(mIntent);
        return 0;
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
        int curVolume = getSystemCurrenVolume();
        return setSystemVolumeIndex(curVolume + 1);
    }

    @Override // ZtlApi.ZtlManager
    public int setLowerSystemVolume() {
        int curVolume = getSystemCurrenVolume();
        return setSystemVolumeIndex(curVolume - 1);
    }

    @Override // ZtlApi.ZtlManager
    public int setSystemBrightness(int brightness) {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return -1;
        }
        Intent mIntent = new Intent("com.ztl.action.setbrightness");
        mIntent.putExtra("brightness", brightness);
        this.mContext.sendBroadcast(mIntent);
        return 0;
    }

    @Override // ZtlApi.ZtlManager
    public void recoverySystem() {
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
        } else {
            Intent clearIntent = new Intent("com.ztl.action.recovery");
            this.mContext.sendBroadcast(clearIntent);
        }
    }

    @Override // ZtlApi.ZtlManager
    public int getDisplayOrientation() {
        String state = getSystemProperty("persist.sys.ztlOrientation", ConfigUtil.WX_FACE_YONG_UNKNOW);
        return Integer.valueOf(state).intValue();
    }

    @Override // ZtlApi.ZtlManager
    public boolean isUsbDebugOpen() {
        String state = getSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG);
        int instate = Integer.valueOf(state).intValue();
        if (instate == 1) {
            return true;
        }
        return false;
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
        if (this.mContext == null) {
            Log.e("上下文为空，不执行", "请检查是否已调用setContext()");
            return;
        }
        Intent setModeIntent = new Intent("android.ztl.action.SET_SCREEN_MODE");
        setModeIntent.putExtra("mode", mode);
        this.mContext.sendBroadcast(setModeIntent);
    }
}
