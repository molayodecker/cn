package ZtlApi;

import android.util.DisplayMetrics;
import android.util.Log;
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
public class ZtlManager31284_4 extends ZtlManager {
    static final String SYSTEM_BAR_HIDE = "hide";
    static final String SYSTEM_BAR_SHOW = "show";
    static final String SYSTEM_BAR_STATE = "persist.sys.systemBar";
    private static final String SYS_NODE_VGA_MODE = "/sys/devices/platform/display-subsystem/drm/card0/card0-VGA-1/mode";
    private static final String SYS_NODE_VGA_MODES = "/sys/devices/platform/display-subsystem/drm/card0/card0-VGA-1/modes";
    private String TAG = "ZTS_3128_44";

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

    ZtlManager31284_4() {
        this.DEBUG_ZTL = getSystemProperty("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    @Override // ZtlApi.ZtlManager
    public String getUsbStoragePath() {
        for (int i = 0; i < 100; i++) {
            try {
                File file = new File("/mnt/usb_storage/USB_DISK1/udisk" + i + MqttTopic.TOPIC_LEVEL_SEPARATOR);
                if (file.exists()) {
                    String usbPath = "/mnt/usb_storage/USB_DISK1/udisk" + i + MqttTopic.TOPIC_LEVEL_SEPARATOR;
                    return usbPath;
                }
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    public int Getcurrentgpio(int port) throws IOException {
        execRootCmdSilent("cat /sys/class/gpio/gpio" + port + "/value");
        String value = null;
        try {
            value = readStrFromFile("/sys/class/gpio/gpio" + port + "/value");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Integer.parseInt(value);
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
            Log.e(this.TAG, "set rotation err!");
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setTouchOrientation(int orientation, boolean rebootnow) {
        try {
            setSystemProperty(this.TP_ORIENTATION_PROP, orientation + "");
            if (rebootnow) {
                execRootCmdSilent("reboot");
            }
        } catch (Exception e) {
        }
    }

    @Override // ZtlApi.ZtlManager
    public int getTouchOrientation() {
        String value = getSystemProperty(this.TP_ORIENTATION_PROP, ConfigUtil.WX_FACE_YONG_UNKNOW);
        int ret = Integer.valueOf(value).intValue();
        return ret;
    }

    @Override // ZtlApi.ZtlManager
    public String getDisplayMode() {
        if (this.mContext == null) {
            Log.e("上下文为空", "不执行");
            return null;
        }
        try {
            new DisplayMetrics();
            DisplayMetrics dm = this.mContext.getResources().getDisplayMetrics();
            int screenWidth = dm.widthPixels;
            int screenHeight = dm.heightPixels;
            return screenWidth + "x" + screenHeight;
        } catch (Exception e) {
            Log.e(this.TAG, "getDisplayMode err!");
            return "1920x1080";
        }
    }

    @Override // ZtlApi.ZtlManager
    public String[] getScreenModes() {
        return new String[]{"1920x1080", "1280x720"};
    }

    @Override // ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
        if (mode.contains("1920x1080")) {
            execRootCmdSilent("/system/xbin/resolution 1080 1920 60");
            reboot(0);
        } else if (mode.contains("1280x720")) {
            execRootCmdSilent("/system/xbin/resolution 720  1280 60");
            reboot(0);
        }
    }

    @Override // ZtlApi.ZtlManager
    public String[] getCPUFreq() {
        return null;
    }
}
