package android_serialport_api.vendele_util;

import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.utils.DataUtil;

/* loaded from: classes2.dex */
public class VendeleCommandUtil {
    private static int Id = 0;
    private static String address = "00";
    private static String cmd = "";
    private static String data = "";
    public static String code = "";
    private static String TAG = "VendeleCommandUtil";

    public static String command() {
        int i;
        String msg = "5758" + address + "66" + DataUtil.intTo4ByteHex(Id + "") + cmd + DataUtil.intTo2Byte(data.length() / 2) + data;
        int i2 = Id;
        if (i2 < 65535) {
            i = i2 + 1;
            Id = i;
        } else {
            i = 0;
        }
        Id = i;
        return msg + makeChecksum(msg);
    }

    public static void setCmdAndData(String set_cmd, String set_data) {
        cmd = set_cmd;
        data = set_data;
    }

    private static String makeChecksum(String data2) {
        if (data2 == null || data2.equals("")) {
            return "";
        }
        int total = 0;
        int len = data2.length();
        for (int num = 0; num < len; num += 2) {
            String s = data2.substring(num, num + 2);
            total += Integer.parseInt(s, 16);
        }
        int mod = total % 256;
        String hex = Integer.toHexString(mod);
        int len2 = hex.length();
        if (len2 < 2) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + hex;
        }
        return hex;
    }
}
