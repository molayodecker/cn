package com.fantasy.doubledatepicker;

import en.openvem.standardv2.config.ConfigUtil;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.apache.commons.cli.HelpFormatter;

/* loaded from: classes2.dex */
public class TimeUtil {
    public static String formatTime(String str, String oldFormat, String newFormat) {
        if (str == null || oldFormat == null || newFormat == null) {
            return null;
        }
        SimpleDateFormat oldSDF = new SimpleDateFormat(oldFormat);
        SimpleDateFormat newSDF = new SimpleDateFormat(newFormat);
        try {
            Date oldD = oldSDF.parse(str);
            String formatTime = newSDF.format(oldD);
            return formatTime;
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getCurTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date curDate = new Date(System.currentTimeMillis());
        String curTime = formatter.format(curDate);
        return curTime;
    }

    public static String getCurData() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date curDate = new Date(System.currentTimeMillis());
        String curData = formatter.format(curDate);
        return curData;
    }

    public static String getCurData1() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        Date curDate = new Date(System.currentTimeMillis());
        String curData = formatter.format(curDate);
        return curData;
    }

    public static String getCurData2() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMM");
        Date curDate = new Date(System.currentTimeMillis());
        String curData = formatter.format(curDate);
        return curData;
    }

    public static String getCurData3() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy");
        Date curDate = new Date(System.currentTimeMillis());
        String curData = formatter.format(curDate);
        return curData;
    }

    public static int getCurrentHour() {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        Date myDate = new Date();
        calendar.setTime(myDate);
        int hour = calendar.get(10);
        return hour;
    }

    public static int getCurrentMinute() {
        Calendar calendar = Calendar.getInstance();
        Date myDate = new Date();
        calendar.setTime(myDate);
        int minute = calendar.get(12);
        return minute;
    }

    public static String getLastMonthBeginDate() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.add(2, -1);
        calendar.set(5, 1);
        return format.format(calendar.getTime());
    }

    public static String getLastMonthEndDate() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.set(5, 0);
        return format.format(calendar.getTime());
    }

    public static String formatDayContent(String year, String month) throws NumberFormatException {
        String day;
        String currentDate = getCurData();
        String[] time = currentDate.split(HelpFormatter.DEFAULT_OPT_PREFIX);
        String day2 = time[2];
        if (time[2].equals(ConfigUtil.WX_FACE_YONG) || !time[0].equals(year) || !time[1].equals(month)) {
            int dayIntger = Integer.parseInt(year);
            day = getDayByYearAndMonth(dayIntger, Integer.parseInt(month));
        } else {
            int dayIntger2 = Integer.parseInt(day2) - 1;
            day = String.valueOf(dayIntger2);
        }
        if (day.length() == 1) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + day;
        }
        return day;
    }

    public static String getDayByYearAndMonth(int year, int month) {
        Calendar time = Calendar.getInstance();
        time.clear();
        time.set(1, year);
        time.set(2, month - 1);
        String day = time.getActualMaximum(5) + "";
        return day;
    }
}
