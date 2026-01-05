package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class ScaleInOutTransformer extends ABaseTransformer {
    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        view.setPivotX(position < 0.0f ? 0.0f : view.getWidth());
        view.setPivotY(view.getHeight() / 2.0f);
        float scale = position < 0.0f ? 1.0f + position : 1.0f - position;
        view.setScaleX(scale);
        view.setScaleY(scale);
    }
}
