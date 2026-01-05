package com.qiniu.android.utils;

import android.os.Process;
import en.openvem.standardv2.config.ConfigUtil;
import java.util.Arrays;
import java.util.Date;
import org.apache.commons.cli.HelpFormatter;

/* loaded from: classes2.dex */
public class Utils {
    public static String sdkVerion() {
        return com.qiniu.android.common.Constants.VERSION;
    }

    public static String sdkLanguage() {
        return "Android";
    }

    public static Integer getCurrentProcessID() {
        return Integer.valueOf(Process.myPid());
    }

    public static Long getCurrentThreadID() {
        Thread thread = Thread.currentThread();
        return Long.valueOf(thread.getId());
    }

    public static String systemName() {
        return System.getProperty("os.name");
    }

    public static String systemVersion() {
        return System.getProperty("os.version");
    }

    public static Integer getCurrentSignalStrength() {
        return Integer.valueOf(AndroidNetwork.getMobileDbm());
    }

    public static String getCurrentNetworkType() {
        return AndroidNetwork.networkType(ContextGetter.applicationContext());
    }

    public static long currentTimestamp() {
        return new Date().getTime();
    }

    public static String sdkDirectory() {
        String directory = ContextGetter.applicationContext().getCacheDir().getAbsolutePath() + "/qiniu";
        return directory;
    }

    public static String formEscape(String string) {
        if (string == null) {
            return null;
        }
        String ret = string.replace("\\", "\\\\");
        return ret.replace("\"", "\\\"");
    }

    public static String getIpType(String ip, String host) throws NumberFormatException {
        if (ip == null || ip.length() == 0) {
            return host;
        }
        if (ip.contains(":")) {
            String type = getIPV6StringType(ip, host);
            return type;
        }
        if (!ip.contains(".")) {
            return host;
        }
        String type2 = getIPV4StringType(ip, host);
        return type2;
    }

    private static String getIPV4StringType(String ipv4String, String host) throws NumberFormatException {
        if (host == null) {
            host = "";
        }
        String type = null;
        String[] ipNumberStrings = ipv4String.split("\\.");
        if (ipNumberStrings.length == 4) {
            int firstNumber = Integer.parseInt(ipNumberStrings[0]);
            if (firstNumber <= 0 || firstNumber >= 127) {
                if (firstNumber > 127 && firstNumber <= 191) {
                    type = "ipv4-B-" + firstNumber + ipNumberStrings[1];
                } else if (firstNumber > 191 && firstNumber <= 223) {
                    type = "ipv4-C-" + firstNumber + ipNumberStrings[1] + ipNumberStrings[2];
                }
            } else {
                type = "ipv4-A-" + firstNumber;
            }
        }
        return host + HelpFormatter.DEFAULT_OPT_PREFIX + type;
    }

    private static String getIPV6StringType(String ipv6String, String host) {
        if (host == null) {
            host = "";
        }
        String[] ipNumberStrings = ipv6String.split(":");
        String[] ipNumberStringsReal = {"0000", "0000", "0000", "0000", "0000", "0000", "0000", "0000"};
        String[] suppleStrings = {"0000", "000", "00", ConfigUtil.WX_FACE_YONG_UNKNOW, ""};
        int i = 0;
        while (i < ipNumberStrings.length) {
            String ipNumberString = ipNumberStrings[i];
            if (ipNumberString.length() <= 0) {
                break;
            }
            ipNumberStringsReal[i] = suppleStrings[ipNumberString.length()] + ipNumberString;
            i++;
        }
        int j = ipNumberStrings.length - 1;
        int indexReal = ipNumberStringsReal.length - 1;
        while (i < j) {
            String ipNumberString2 = ipNumberStrings[j];
            if (ipNumberString2.length() <= 0) {
                break;
            }
            ipNumberStringsReal[indexReal] = suppleStrings[ipNumberString2.length()] + ipNumberString2;
            j += -1;
            indexReal += -1;
        }
        String[] typeNumberArray = (String[]) Arrays.copyOfRange(ipNumberStringsReal, 0, 4);
        String numberInfo = StringUtils.join(typeNumberArray, HelpFormatter.DEFAULT_OPT_PREFIX);
        return host + "-ipv6-" + numberInfo;
    }
}
