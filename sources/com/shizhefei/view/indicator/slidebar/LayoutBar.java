package com.shizhefei.view.indicator.slidebar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.shizhefei.view.indicator.slidebar.ScrollBar;

/* loaded from: classes2.dex */
public class LayoutBar implements ScrollBar {
    protected Context context;
    protected ScrollBar.Gravity gravity;
    protected int height;
    protected int layoutId;
    private ViewGroup.LayoutParams layoutParams;
    protected View view;
    protected int width;

    public LayoutBar(Context context, int layoutId) {
        this(context, layoutId, ScrollBar.Gravity.BOTTOM);
    }

    public LayoutBar(Context context, int layoutId, ScrollBar.Gravity gravity) {
        this.context = context;
        this.layoutId = layoutId;
        View viewInflate = LayoutInflater.from(context).inflate(layoutId, (ViewGroup) new LinearLayout(context), false);
        this.view = viewInflate;
        this.layoutParams = viewInflate.getLayoutParams();
        this.height = this.view.getLayoutParams().height;
        this.width = this.view.getLayoutParams().width;
        this.gravity = gravity;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public int getHeight(int tabHeight) {
        int i = this.height;
        if (i <= 0) {
            this.layoutParams.height = tabHeight;
            return tabHeight;
        }
        return i;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public int getWidth(int tabWidth) {
        int i = this.width;
        if (i <= 0) {
            this.layoutParams.width = tabWidth;
            return tabWidth;
        }
        return i;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public View getSlideView() {
        return this.view;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public ScrollBar.Gravity getGravity() {
        return this.gravity;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
    }
}
