package en.openvem.standardv2.module.waimaov3;

import android.animation.TimeInterpolator;

/* loaded from: classes3.dex */
public class DecelerateAccelerateInterpolator implements TimeInterpolator {
    @Override // android.animation.TimeInterpolator
    public float getInterpolation(float input) {
        if (input <= 0.5d) {
            double d = input;
            Double.isNaN(d);
            float result = ((float) Math.sin(d * 3.141592653589793d)) / 2.0f;
            return result;
        }
        double d2 = input;
        Double.isNaN(d2);
        float result2 = ((float) (2.0d - Math.sin(d2 * 3.141592653589793d))) / 2.0f;
        return result2;
    }
}
