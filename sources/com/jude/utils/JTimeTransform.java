package com.jude.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/* loaded from: classes2.dex */
public class JTimeTransform {
    public static final int DAY = 86400;
    public static final int HOUR = 3600;
    public static final int SECOND = 60;
    public static final int WEEK = 604800;
    Calendar currentTime;

    public interface DateFormat {
        String format(JTimeTransform jTimeTransform, long j);
    }

    public JTimeTransform() {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        this.currentTime = gregorianCalendar;
        gregorianCalendar.setTime(new Date());
    }

    public JTimeTransform(long timestamp) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        this.currentTime = gregorianCalendar;
        gregorianCalendar.setTime(new Date(1000 * timestamp));
    }

    public JTimeTransform(int year, int month, int day) {
        this.currentTime = new GregorianCalendar(year, month, day);
    }

    public int getDay() {
        return this.currentTime.get(5);
    }

    public int getMonth() {
        return this.currentTime.get(2) + 1;
    }

    public int getYear() {
        return this.currentTime.get(1);
    }

    public long getTimestamp() {
        return this.currentTime.getTime().getTime() / 1000;
    }

    public String toString(String formatString) {
        SimpleDateFormat format = new SimpleDateFormat(formatString);
        String date = format.format(this.currentTime.getTime());
        return date;
    }

    public JTimeTransform parse(String formatString, String content) {
        SimpleDateFormat format = new SimpleDateFormat(formatString);
        try {
            this.currentTime.setTime(format.parse(content));
            return this;
        } catch (ParseException e) {
            return null;
        }
    }

    public String toString(DateFormat format) {
        long delta = (System.currentTimeMillis() - this.currentTime.getTime().getTime()) / 1000;
        return format.format(this, delta);
    }

    public static class RecentDateFormat implements DateFormat {
        private String lastFormat;

        public RecentDateFormat() {
            this("MM-dd");
        }

        public RecentDateFormat(String lastFormat) {
            this.lastFormat = lastFormat;
        }

        @Override // com.jude.utils.JTimeTransform.DateFormat
        public String format(JTimeTransform date, long delta) {
            if (delta > 0) {
                if (delta / 60 < 1) {
                    return delta + "秒前";
                }
                if (delta / 3600 < 1) {
                    return (delta / 60) + "分钟前";
                }
                if (delta / 86400 < 2 && new JTimeTransform().getDay() == date.getDay()) {
                    return (delta / 3600) + "小时前";
                }
                if (delta / 86400 < 3 && new JTimeTransform().getDay() == new JTimeTransform(date.getTimestamp() + 86400).getDay()) {
                    return "昨天" + date.toString("HH:mm");
                }
                if (delta / 86400 < 4 && new JTimeTransform().getDay() == new JTimeTransform(date.getTimestamp() + 172800).getDay()) {
                    return "前天" + date.toString("HH:mm");
                }
                return date.toString(this.lastFormat);
            }
            long delta2 = -delta;
            if (delta2 / 60 < 1) {
                return delta2 + "秒后";
            }
            if (delta2 / 3600 < 1) {
                return (delta2 / 60) + "分钟后";
            }
            if (delta2 / 86400 > -2 && new JTimeTransform().getDay() == date.getDay()) {
                return (delta2 / 3600) + "小时后";
            }
            if (delta2 / 86400 > -3 && new JTimeTransform().getDay() == new JTimeTransform(date.getTimestamp() - 86400).getDay()) {
                return "明天" + date.toString("HH:mm");
            }
            if (delta2 / 86400 > -4 && new JTimeTransform().getDay() == new JTimeTransform(date.getTimestamp() - 172800).getDay()) {
                return "后天" + date.toString("HH:mm");
            }
            return date.toString(this.lastFormat);
        }
    }
}
