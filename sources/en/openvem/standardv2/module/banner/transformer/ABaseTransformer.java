package en.openvem.standardv2.module.banner.transformer;

import android.view.View;
import androidx.viewpager.widget.ViewPager;

/* loaded from: classes3.dex */
public abstract class ABaseTransformer implements ViewPager.PageTransformer {
    protected abstract void onTransform(View page, float position);

    @Override // androidx.viewpager.widget.ViewPager.PageTransformer
    public void transformPage(View page, float position) {
        onPreTransform(page, position);
        onTransform(page, position);
        onPostTransform(page, position);
    }

    protected boolean hideOffscreenPages() {
        return true;
    }

    protected boolean isPagingEnabled() {
        return false;
    }

    protected void onPreTransform(View page, float position) {
        float width = page.getWidth();
        float f = 0.0f;
        page.setRotationX(0.0f);
        page.setRotationY(0.0f);
        page.setRotation(0.0f);
        page.setScaleX(1.0f);
        page.setScaleY(1.0f);
        page.setPivotX(0.0f);
        page.setPivotY(0.0f);
        page.setTranslationY(0.0f);
        page.setTranslationX(isPagingEnabled() ? 0.0f : (-width) * position);
        if (!hideOffscreenPages()) {
            page.setAlpha(1.0f);
            return;
        }
        if (position > -1.0f && position < 1.0f) {
            f = 1.0f;
        }
        page.setAlpha(f);
    }

    protected void onPostTransform(View page, float position) {
    }

    protected static final float min(float val, float min) {
        return val < min ? min : val;
    }
}
