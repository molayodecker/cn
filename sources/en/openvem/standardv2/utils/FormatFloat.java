package en.openvem.standardv2.utils;

import android.content.Context;

/* loaded from: classes3.dex */
public class FormatFloat {
    public static String formatStringNoBoolean(String numberStr, Context context) throws NumberFormatException {
        try {
            float number = Float.parseFloat(numberStr);
            return String.valueOf((int) number);
        } catch (NumberFormatException e) {
            return "Invalid number format";
        }
    }
}
