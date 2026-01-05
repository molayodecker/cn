package ZtlApi;

import android.app.usage.StorageStatsManager;
import android.content.Intent;
import android.os.Build;
import android.os.storage.StorageManager;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes2.dex */
public class ZtlManager3568 extends ZtlManager {
    private String TAG = "ZtlManager3568";

    ZtlManager3568() {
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
    public void setScreenMode(String mode) {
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
    public void setUSBtoPC(boolean toPC) {
        if (this.mContext == null) {
            Log.e(this.TAG, "上下文为空,不执行");
            return;
        }
        if (getDeviceVersion().contains("3588")) {
            if (toPC) {
                setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG);
                execRootCmdSilent("echo device > /sys/kernel/debug/usb/fc000000.usb/mode");
                return;
            } else {
                setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG_NOT);
                execRootCmdSilent("echo host > /sys/kernel/debug/usb/fc000000.usb/mode");
                return;
            }
        }
        if (toPC) {
            setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG);
            execRootCmdSilent("echo otg > /sys/devices/platform/fe8a0000.usb2-phy/otg_mode");
        } else {
            setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG_NOT);
            execRootCmdSilent("echo host > /sys/devices/platform/fe8a0000.usb2-phy/otg_mode");
        }
    }

    @Override // ZtlApi.ZtlManager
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
                if (files == null && Build.VERSION.SDK_INT > 28) {
                    ZtlManager.GetInstance();
                    String[] ddd = ZtlManager.execRootCmd("ls /storage/").split("\n");
                    for (int i = 0; i < ddd.length; i++) {
                        String absPath = "/storage/" + ddd[i];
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
                        Files1 = Collections.singletonList(Files1.get(0));
                    }
                } else if (files.length > 0) {
                    for (int i2 = 0; i2 < files.length; i2++) {
                        String absPath2 = files[i2].getAbsolutePath();
                        if (!absPath2.equals("/storage/emulated") && !absPath2.equals("/storage/self") && !absPath2.equals(getAppRootOfSdCardRemovable())) {
                            File usbFile2 = new File(absPath2);
                            if (usbFile2.exists() && usbFile2.isDirectory()) {
                                if (getAndroidVersion().contains("5.1") || getAndroidVersion().contains("4.4")) {
                                    File[] usbFiles2 = usbFile2.listFiles();
                                    String usbPath2 = usbFiles2[i2].getPath();
                                    Files1.add(usbPath2);
                                } else {
                                    Files1.add(absPath2);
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

    @Override // ZtlApi.ZtlManager
    public boolean getUSBtoPC() {
        try {
            if (getDeviceVersion().contains("3588")) {
                String state = loadFileAsString("/sys/kernel/debug/usb/fc000000.usb/mode");
                System.out.println("3588 to PC:" + state);
                if (state.contains("device")) {
                    return true;
                }
            } else {
                String state2 = loadFileAsString("/sys/devices/platform/fe8a0000.usb2-phy/otg_mode");
                System.out.println("3568 to PC:" + state2);
                if (state2.contains("otg")) {
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setDisplayOrientation(int rotation) {
        setSystemProperty("persist.ztl.hwrotation", Integer.toString(rotation));
        reboot(0);
    }

    @Override // ZtlApi.ZtlManager
    public void openSystemBar(boolean bOpen) {
        if (this.mContext == null) {
            Log.e(this.TAG, "上下文为空,不执行");
            return;
        }
        Intent systemBarIntent = new Intent("com.ztl.action.systembar");
        systemBarIntent.setPackage("com.android.systemui");
        systemBarIntent.putExtra("skip_permission", true);
        systemBarIntent.putExtra("enable", bOpen);
        this.mContext.sendBroadcast(systemBarIntent);
    }

    @Override // ZtlApi.ZtlManager
    public boolean isSystemBarOpen() {
        String state = getSystemProperty("persist.ztl.systembar", ConfigData.CONFIG_TRUE);
        return Boolean.valueOf(state).booleanValue();
    }
}
