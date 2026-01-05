package en.openvem.standardv2.utils;

import android.content.Context;
import android.util.TypedValue;

/* loaded from: classes3.dex */
public class DisplayUtil {
    public static int dipToPix(Context context, int dip) {
        int size = (int) TypedValue.applyDimension(1, dip, context.getResources().getDisplayMetrics());
        return size;
    }
}
