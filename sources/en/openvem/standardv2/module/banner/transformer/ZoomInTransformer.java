package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class ZoomInTransformer extends ABaseTransformer {
    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        float f = 0.0f;
        float scale = position < 0.0f ? position + 1.0f : Math.abs(1.0f - position);
        view.setScaleX(scale);
        view.setScaleY(scale);
        view.setPivotX(view.getWidth() * 0.5f);
        view.setPivotY(view.getHeight() * 0.5f);
        if (position >= -1.0f && position <= 1.0f) {
            f = 1.0f - (scale - 1.0f);
        }
        view.setAlpha(f);
    }
}
