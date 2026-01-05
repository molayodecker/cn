package en.openvem.standardv2.module.banner.transformer;

import android.view.View;

/* loaded from: classes3.dex */
public class CubeInTransformer extends ABaseTransformer {
    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    protected void onTransform(View view, float position) {
        view.setPivotX(position > 0.0f ? 0.0f : view.getWidth());
        view.setPivotY(0.0f);
        view.setRotationY((-90.0f) * position);
    }

    @Override // en.openvem.standardv2.module.banner.transformer.ABaseTransformer
    public boolean isPagingEnabled() {
        return true;
    }
}
