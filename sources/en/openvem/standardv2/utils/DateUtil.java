package en.openvem.standardv2.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes3.dex */
public class DateUtil {
    public static String getStrTime(String cc_time) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH);
        long lcc_time = Long.valueOf(cc_time.length() > 10 ? cc_time.substring(0, 10) : cc_time).longValue();
        String re_StrTime = sdf.format(new Date(1000 * lcc_time));
        return re_StrTime;
    }

    public static String getDateString() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        return df.format(calendar.getTime());
    }
}
