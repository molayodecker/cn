package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class RotateDownTransformer extends ABaseTransformer {
    private static final float ROT_MOD = -15.0f;

    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        float width = view.getWidth();
        float height = view.getHeight();
        float rotation = ROT_MOD * position * (-1.25f);
        view.setPivotX(0.5f * width);
        view.setPivotY(height);
        view.setRotation(rotation);
    }

    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected boolean isPagingEnabled() {
        return true;
    }
}
