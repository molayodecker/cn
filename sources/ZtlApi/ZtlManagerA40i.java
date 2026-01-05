package ZtlApi;

import android.os.SystemProperties;
import android.util.Log;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.File;

/* loaded from: classes2.dex */
public class ZtlManagerA40i extends ZtlManager {
    private boolean DEBUG_ZTL;
    private String TAG = "ZtlManagerA40i";

    public ZtlManagerA40i() {
        this.DEBUG_ZTL = false;
        this.DEBUG_ZTL = SystemProperties.get("persist.sys.ztl.debug", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    @Override // ZtlApi.ZtlManager
    void LOGD(String msg) {
        if (this.DEBUG_ZTL) {
            Log.d(this.TAG, msg);
        }
    }

    @Override // ZtlApi.ZtlManager
    public String getUsbStoragePath() {
        try {
            File file = new File("/storage/udisk3");
            if (file.exists()) {
                return "/storage/udisk3";
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // ZtlApi.ZtlManager
    public void setScreenMode(String mode) {
    }

    @Override // ZtlApi.ZtlManager
    public int gpioStringToInt(String port) throws NumberFormatException {
        try {
            if (!port.startsWith(Constants._TAG_P)) {
                Log.e(this.TAG, "传入参数错误,请传入PE7之类的，实际以规格书为准");
                return -1;
            }
            int iTemp = port.charAt(1) - 'A';
            if (iTemp <= 9 && iTemp >= 0) {
                int iTemp2 = Integer.parseInt(port.substring(2));
                if (iTemp2 <= 31 && iTemp2 >= 0) {
                    return (iTemp * 32) + iTemp2;
                }
                Log.e(this.TAG, "传入参数错误,请传入PE7之类的，实际以规格书为准");
                return -1;
            }
            Log.e(this.TAG, "传入参数错误,请传入PE7之类的，实际以规格书为准");
            return -1;
        } catch (Exception e) {
            return -1;
        }
    }
}
