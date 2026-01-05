package en.openvem.standardv2.utils;

import com.google.android.exoplayer2.source.chunk.ChunkedTrackBlacklistUtil;
import en.openvem.standardv2.config.ConfigUtil;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import kotlin.UByte;
import org.apache.http.message.TokenParser;

/* loaded from: classes.dex */
public class TimeUtil {
    private static ThreadLocal<SimpleDateFormat> DateLocal = new ThreadLocal<>();

    public static String getDistanceTime(String str1, String str2) {
        long diff;
        long time1 = Long.parseLong(str1) * 1000;
        long time2 = Long.parseLong(str2) * 1000;
        if (time1 < time2) {
            diff = time2 - time1;
        } else {
            diff = 0;
        }
        long day = diff / 86400000;
        long hour = (diff / 3600000) - (day * 24);
        long min = ((diff / ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS) - ((day * 24) * 60)) - (hour * 60);
        long sec = (((diff / 1000) - (((24 * day) * 60) * 60)) - ((hour * 60) * 60)) - (60 * min);
        return day + "天" + hour + "小时" + min + "分" + sec + "秒";
    }

    public static String getYear() {
        Calendar calendar = Calendar.getInstance();
        String year = calendar.get(1) + "";
        return year;
    }

    public static int getYearInt() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(1);
    }

    public static String getMonth() {
        Calendar calendar = Calendar.getInstance();
        String month = (calendar.get(2) + 1) + "";
        if (month.length() >= 2) {
            return month;
        }
        return ConfigUtil.WX_FACE_YONG_UNKNOW + month;
    }

    public static int getMonthInt() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(2) + 1;
    }

    public static String getDate() {
        Calendar calendar = Calendar.getInstance();
        String day = calendar.get(5) + "";
        return day;
    }

    public static int getDateInt() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(5);
    }

    public static String getHour() {
        Calendar calendar = Calendar.getInstance();
        String hour = calendar.get(10) + "";
        return hour;
    }

    public static int getHourInt() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(11);
    }

    public static String getMinute() {
        Calendar calendar = Calendar.getInstance();
        String minute = calendar.get(12) + "";
        return minute;
    }

    public static int getMinuteInt() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(12);
    }

    public static int getSecondInt() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(13);
    }

    public static String getDay(String str1, String str2) {
        long diff;
        long time1 = Long.parseLong(str1) * 1000;
        long time2 = Long.parseLong(str2) * 1000;
        if (time1 < time2) {
            diff = time2 - time1;
        } else {
            diff = 0;
        }
        long day = diff / 86400000;
        if (day < 10) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + day;
        }
        return day + "";
    }

    public static String getHour(String str1, String str2) {
        long diff;
        long time1 = Long.parseLong(str1) * 1000;
        long time2 = Long.parseLong(str2) * 1000;
        if (time1 < time2) {
            diff = time2 - time1;
        } else {
            diff = 0;
        }
        long day = diff / 86400000;
        long hour = (diff / 3600000) - (24 * day);
        if (hour < 10) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + hour;
        }
        return hour + "";
    }

    public static String getMinute(String str1, String str2) {
        long diff;
        long time1 = Long.parseLong(str1) * 1000;
        long time2 = Long.parseLong(str2) * 1000;
        if (time1 < time2) {
            diff = time2 - time1;
        } else {
            diff = 0;
        }
        long day = diff / 86400000;
        long hour = (diff / 3600000) - (day * 24);
        long min = ((diff / ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS) - ((24 * day) * 60)) - (60 * hour);
        if (min < 10) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + min;
        }
        return min + "";
    }

    public static String getSec(String str1, String str2) {
        long diff;
        long time1 = Long.parseLong(str1) * 1000;
        long time2 = Long.parseLong(str2) * 1000;
        if (time1 < time2) {
            diff = time2 - time1;
        } else {
            diff = 0;
        }
        long day = diff / 86400000;
        long hour = (diff / 3600000) - (day * 24);
        long min = ((diff / ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS) - ((day * 24) * 60)) - (hour * 60);
        long min2 = diff / 1000;
        long sec = ((min2 - (((24 * day) * 60) * 60)) - ((hour * 60) * 60)) - (60 * min);
        if (sec < 10) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + sec;
        }
        return sec + "";
    }

    public static int getTime() {
        int time = (int) (System.currentTimeMillis() / 1000);
        return time;
    }

    public static String getTimeString() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        return df.format(calendar.getTime());
    }

    public static String getDateString() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        return df.format(calendar.getTime());
    }

    public static String getFistDay() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM");
        Calendar calendar = Calendar.getInstance();
        return df.format(calendar.getTime());
    }

    public static long getStringToDate(String dateString, String pattern) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        Date date = new Date();
        try {
            date = dateFormat.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date.getTime();
    }

    public static String getLogcatTimeString() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        return df.format(calendar.getTime());
    }

    public static String dateToStamp(String time) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = null;
        try {
            date = simpleDateFormat.parse(time);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        long ts = date.getTime();
        return String.valueOf(ts);
    }

    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (byte b : src) {
            int v = b & UByte.MAX_VALUE;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    public static String bytesToHexString(byte[] src, int size) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || size <= 0) {
            return null;
        }
        for (int i = 0; i < size; i++) {
            int v = src[i] & UByte.MAX_VALUE;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    public static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        String hexString2 = hexString.toUpperCase();
        int length = hexString2.length() / 2;
        char[] hexChars = hexString2.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) ((charToByte(hexChars[pos]) << 4) | charToByte(hexChars[pos + 1]));
        }
        return d;
    }

    public static String hex2String(String hex) throws Exception {
        String r = bytes2String(hexString2Bytes(hex));
        return r;
    }

    public static String bytes2String(byte[] b) throws Exception {
        String r = new String(b, "UTF-8");
        return r;
    }

    public static byte[] hexStrToBytes(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(i * 2, (i * 2) + 2), 16);
        }
        return bytes;
    }

    public static byte[] hexString2Bytes(String hex) {
        if (hex == null || hex.equals("") || hex.length() % 2 != 0) {
            return null;
        }
        String hex2 = hex.toUpperCase();
        int len = hex2.length() / 2;
        byte[] b = new byte[len];
        char[] hc = hex2.toCharArray();
        for (int i = 0; i < len; i++) {
            int p = i * 2;
            b[i] = (byte) ((charToByte(hc[p]) << 4) | charToByte(hc[p + 1]));
        }
        return b;
    }

    public static String str2HexStr(String str) {
        char[] chars = "0123456789ABCDEF".toCharArray();
        StringBuilder sb = new StringBuilder("");
        byte[] bs = str.getBytes();
        for (int i = 0; i < bs.length; i++) {
            int bit = (bs[i] & 240) >> 4;
            sb.append(chars[bit]);
            int bit2 = bs[i] & 15;
            sb.append(chars[bit2]);
            sb.append(TokenParser.SP);
        }
        return sb.toString().trim();
    }

    public static SimpleDateFormat getDateFormat() {
        if (DateLocal.get() == null) {
            DateLocal.set(new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA));
        }
        return DateLocal.get();
    }

    public static boolean IsToday(String day) throws ParseException {
        Calendar pre = Calendar.getInstance();
        Date predate = new Date(System.currentTimeMillis());
        pre.setTime(predate);
        Calendar cal = Calendar.getInstance();
        Date date = getDateFormat().parse(day);
        cal.setTime(date);
        if (cal.get(1) == pre.get(1)) {
            int diffDay = cal.get(6) - pre.get(6);
            if (diffDay == 0) {
                return true;
            }
            return false;
        }
        return false;
    }

    private static byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }
}
