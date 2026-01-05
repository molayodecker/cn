package ZtlApi;

import android.content.ComponentName;
import android.content.Intent;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;

/* loaded from: classes2.dex */
public class ZtlManagerkt11_32 extends ZtlManager {
    @Override // ZtlApi.ZtlManager
    public void openSystemBar(boolean bOpen) {
        if (this.mContext == null) {
            Log.e(TAG, "上下文为空,不执行");
            return;
        }
        Intent systemBarIntent = new Intent("com.ztl.action.systembar");
        systemBarIntent.putExtra("enable", bOpen);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public boolean isSystemBarOpen() {
        String state = getSystemProperty("persist.ztl.systembar", ConfigData.CONFIG_TRUE);
        return Boolean.valueOf(state).booleanValue();
    }

    @Override // ZtlApi.ZtlManager
    public String getDeviceID() {
        return execRootCmd("cat /sys/block/mmcblk0/device/cid");
    }

    @Override // ZtlApi.ZtlManager
    public void setUSBtoPC(boolean toPC) {
        ComponentName componetName = new ComponentName("com.yian.yiansettings", "com.yian.yiansettings.ZTLService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_otg");
        intent.putExtra("isotg", toPC);
        intent.setPackage("com.yian.yiansettings");
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public boolean getUSBtoPC() {
        try {
            String state = getSystemProperty("persist.usb.mode", "");
            if (state.contains(ConfigUtil.WX_FACE_YONG)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setDisplayOrientation(int rotation) {
        if (rotation == getDisplayOrientation()) {
            Log.e("当前方向", "与旋转方向一致，不执行");
            return;
        }
        setPrimaryDisplayOrientation(rotation);
        setExtendDisplayOrientation(rotation);
        reboot(1);
    }

    @Override // ZtlApi.ZtlManager
    public void setPrimaryDisplayOrientation(int rotation) {
        ComponentName componetName = new ComponentName("com.yian.yiansettings", "com.yian.yiansettings.ZTLService");
        if (rotation == getDisplayOrientation()) {
            Log.e("当前方向", "与旋转方向一致，不执行");
            return;
        }
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_display_rotation");
        intent.putExtra("rotation", rotation);
        intent.setPackage("com.yian.yiansettings");
        intent.putExtra("display", "primary");
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public void setExtendDisplayOrientation(int rotation) {
        ComponentName componetName = new ComponentName("com.yian.yiansettings", "com.yian.yiansettings.ZTLService");
        if (rotation == getDisplayOrientation()) {
            Log.e("当前方向", "与旋转方向一致，不执行");
            return;
        }
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.putExtra("cmd", "set_display_rotation");
        intent.putExtra("rotation", rotation);
        intent.putExtra("display", "extend");
        intent.setPackage("com.yian.yiansettings");
        this.mContext.startService(intent);
    }

    @Override // ZtlApi.ZtlManager
    public String[] getHDMIResolutions() {
        try {
            String[] wmSize = {execRootCmd("wm size") + "\r mipi屏不支持获取HDMI分辨率列表"};
            return wmSize;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // ZtlApi.ZtlManager
    public int setBuildSerial(String sn) {
        ComponentName componetName = new ComponentName("com.yian.yiansettings", "com.yian.yiansettings.ZTLService");
        Intent intent = new Intent();
        intent.setComponent(componetName);
        intent.setPackage("com.yian.yiansettings");
        intent.putExtra("cmd", "set_sn");
        intent.putExtra(ConfigData.CONFIG_VALUE, sn);
        this.mContext.startService(intent);
        return 0;
    }
}
