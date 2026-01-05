package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class BackgroundToForegroundTransformer extends ABaseTransformer {
    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        float height = view.getHeight();
        float width = view.getWidth();
        float scale = min(position >= 0.0f ? Math.abs(1.0f - position) : 1.0f, 0.5f);
        view.setScaleX(scale);
        view.setScaleY(scale);
        view.setPivotX(width * 0.5f);
        view.setPivotY(0.5f * height);
        view.setTranslationX(position < 0.0f ? width * position : (-width) * position * 0.25f);
    }
}
