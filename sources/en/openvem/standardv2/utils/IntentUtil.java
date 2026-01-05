package en.openvem.standardv2.utils;

import android.content.Context;
import android.content.Intent;

/* loaded from: classes3.dex */
public class IntentUtil {
    public static void intent_Activity(Context context, Class activity) {
        Intent intent = new Intent(context, (Class<?>) activity);
        context.startActivity(intent);
    }
}
