package com.shizhefei.view.indicator.slidebar;

import android.content.Context;
import android.view.View;
import com.shizhefei.view.indicator.slidebar.ScrollBar;

/* loaded from: classes2.dex */
public class ColorBar implements ScrollBar {
    protected int color;
    protected ScrollBar.Gravity gravity;
    protected int height;
    protected View view;
    protected int width;

    public ColorBar(Context context, int color, int height) {
        this(context, color, height, ScrollBar.Gravity.BOTTOM);
    }

    public ColorBar(Context context, int color, int height, ScrollBar.Gravity gravity) {
        View view = new View(context);
        this.view = view;
        this.color = color;
        view.setBackgroundColor(color);
        this.height = height;
        this.gravity = gravity;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
        this.view.setBackgroundColor(color);
    }

    public void setHeight(int height) {
        this.height = height;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public int getHeight(int tabHeight) {
        int i = this.height;
        if (i == 0) {
            return tabHeight;
        }
        return i;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public int getWidth(int tabWidth) {
        int i = this.width;
        if (i == 0) {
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

    public void setGravity(ScrollBar.Gravity gravity) {
        this.gravity = gravity;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
    }
}
