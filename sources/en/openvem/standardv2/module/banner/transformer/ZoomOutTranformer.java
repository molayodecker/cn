package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class ZoomOutTranformer extends ABaseTransformer {
    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        float scale = Math.abs(position) + 1.0f;
        view.setScaleX(scale);
        view.setScaleY(scale);
        view.setPivotX(view.getWidth() * 0.5f);
        view.setPivotY(view.getHeight() * 0.5f);
        view.setAlpha((position < -1.0f || position > 1.0f) ? 0.0f : 1.0f - (scale - 1.0f));
        if (position == -1.0f) {
            view.setTranslationX(view.getWidth() * (-1));
        }
    }
}
