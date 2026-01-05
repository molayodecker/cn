package ZtlApi;

import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes2.dex */
public class ZtlManager3399Pro extends ZtlManagerU202 {
    private String TAG = "ZtlManager3399Pro";

    ZtlManager3399Pro() {
        this.DEBUG_ZTL = getSystemProperty("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    class ResolutionInfo implements Comparable<ResolutionInfo> {
        String dev;
        int height;
        int width;

        public ResolutionInfo(String info) {
            this.dev = info;
            String sss = info.substring(0, info.indexOf(112));
            String[] texts = sss.split("x");
            this.width = Integer.valueOf(texts[0]).intValue();
            this.height = Integer.valueOf(texts[1]).intValue();
        }

        public ResolutionInfo(int w, int h) {
            this.width = w;
            this.height = h;
            this.dev = String.format("%dx%dp60", Integer.valueOf(w), Integer.valueOf(h));
        }

        public String toString() {
            return this.dev;
        }

        public boolean isSame(ResolutionInfo ri) {
            if (this.width == ri.width && this.height == ri.height) {
                return true;
            }
            return false;
        }

        @Override // java.lang.Comparable
        public int compareTo(ResolutionInfo rhs) {
            int i = this.width;
            int i2 = rhs.width;
            if (i > i2) {
                return -1;
            }
            if (i != i2) {
                return 1;
            }
            int i3 = this.height;
            int i4 = rhs.height;
            if (i3 > i4) {
                return -1;
            }
            if (i3 < i4) {
                return 1;
            }
            String str = this.dev;
            if (str != null) {
                return -str.compareTo(rhs.dev);
            }
            return 0;
        }
    }

    @Override // ZtlApi.ZtlManagerU202, ZtlApi.ZtlManager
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

    @Override // ZtlApi.ZtlManagerU202, ZtlApi.ZtlManager
    public void setDisplayOrientation(int rotation) {
        setSystemProperty("persist.ztl.hwrotation", String.valueOf(rotation));
        reboot(0);
    }

    @Override // ZtlApi.ZtlManagerU202, ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
        int sub_mode_pos = mode.indexOf(112);
        if (sub_mode_pos == -1) {
            return;
        }
        String raw_mode = mode.substring(0, sub_mode_pos);
        setSystemProperty("persist.sys.framebuffer.main", raw_mode);
        setSystemProperty("persist.sys.resolution.aux", mode);
        reboot(0);
    }

    @Override // ZtlApi.ZtlManagerU202, ZtlApi.ZtlManager
    public String getDisplayMode() {
        try {
            String sss = loadFileAsString("/sys/class/drm/card0-HDMI-A-1/modes");
            return sss;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean isValidResolution(ResolutionInfo ru) {
        List<ResolutionInfo> resolutionInfos = getHdmiResolu();
        for (ResolutionInfo ri : resolutionInfos) {
            if (ri.isSame(ru)) {
                return true;
            }
        }
        return false;
    }

    @Override // ZtlApi.ZtlManagerU202, ZtlApi.ZtlManager
    public int gpioStringToInt(String port) {
        if (!port.contains("GPIO")) {
            Log.e(this.TAG, "传入参数错误,请传入GPIO7_A5之类的，实际以规格书为准");
            return -1;
        }
        int A = port.charAt(4);
        int B = port.charAt(6);
        int C = port.charAt(7);
        int value = (((((A - 48) & 255) * 32) + ((B - 65) * 8)) + C) - 48;
        return value;
    }

    List<ResolutionInfo> getHdmiResolu() {
        try {
            String sss = loadFileAsString("/sys/class/drm/card0-HDMI-A-1/modes");
            String[] texts = sss.split("\n");
            List<ResolutionInfo> resolutionInfos = new ArrayList<>();
            for (String str : texts) {
                ResolutionInfo ri = new ResolutionInfo(str);
                resolutionInfos.add(ri);
            }
            Collections.sort(resolutionInfos);
            return resolutionInfos;
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList();
        }
    }

    List<String> getHdmiResolutions() {
        List<ResolutionInfo> resolutionInfos = getHdmiResolu();
        List<String> rets = new ArrayList<>();
        for (ResolutionInfo ri : resolutionInfos) {
            rets.add(ri.toString());
        }
        return rets;
    }

    @Override // ZtlApi.ZtlManagerU202, ZtlApi.ZtlManager
    public void setUSBtoPC(boolean toPC) {
        if (toPC) {
            setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG_NOT);
            execRootCmdSilent("echo 2 > /sys/devices/platform/usb0/dwc3_mode");
        } else {
            setSystemProperty("persist.usb.mode", ConfigUtil.WX_FACE_YONG);
            execRootCmdSilent("echo 1 > /sys/devices/platform/usb0/dwc3_mode");
        }
    }

    @Override // ZtlApi.ZtlManagerU202, ZtlApi.ZtlManager
    public boolean getUSBtoPC() {
        String state = getSystemProperty("persist.usb.mode", "");
        if (state.equals(ConfigUtil.WX_FACE_YONG_NOT)) {
            return true;
        }
        return false;
    }
}
