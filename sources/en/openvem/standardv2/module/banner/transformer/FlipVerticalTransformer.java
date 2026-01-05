package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class FlipVerticalTransformer extends ABaseTransformer {
    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        float rotation = (-180.0f) * position;
        view.setAlpha((rotation > 90.0f || rotation < -90.0f) ? 0.0f : 1.0f);
        view.setPivotX(view.getWidth() * 0.5f);
        view.setPivotY(view.getHeight() * 0.5f);
        view.setRotationX(rotation);
    }

    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onPostTransform(View page, float position) {
        super.onPostTransform(page, position);
        if (position > -0.5f && position < 0.5f) {
            page.setVisibility(0);
        } else {
            page.setVisibility(4);
        }
    }
}
