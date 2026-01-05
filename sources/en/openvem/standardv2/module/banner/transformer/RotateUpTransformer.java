package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class RotateUpTransformer extends ABaseTransformer {
    private static final float ROT_MOD = -15.0f;

    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        float width = view.getWidth();
        float rotation = ROT_MOD * position;
        view.setPivotX(0.5f * width);
        view.setPivotY(0.0f);
        view.setTranslationX(0.0f);
        view.setRotation(rotation);
    }

    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected boolean isPagingEnabled() {
        return true;
    }
}
