package com.shizhefei.view.indicator.transition;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.widget.TextView;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.utils.ColorGradient;

/* loaded from: classes2.dex */
public class OnTransitionTextListener implements Indicator.OnTransitionListener {
    private ColorGradient gradient;
    private float selectSize = -1.0f;
    private float unSelectSize = -1.0f;
    private float dFontFize = -1.0f;
    private boolean isPxSize = false;

    public OnTransitionTextListener() {
    }

    public OnTransitionTextListener(float selectSize, float unSelectSize, int selectColor, int unSelectColor) {
        setColor(selectColor, unSelectColor);
        setSize(selectSize, unSelectSize);
    }

    public final OnTransitionTextListener setSize(float selectSize, float unSelectSize) {
        this.isPxSize = false;
        this.selectSize = selectSize;
        this.unSelectSize = unSelectSize;
        this.dFontFize = selectSize - unSelectSize;
        return this;
    }

    public final OnTransitionTextListener setValueFromRes(Context context, int selectColorId, int unSelectColorId, int selectSizeId, int unSelectSizeId) {
        setColorId(context, selectColorId, unSelectColorId);
        setSizeId(context, selectSizeId, unSelectSizeId);
        return this;
    }

    public final OnTransitionTextListener setColorId(Context context, int selectColorId, int unSelectColorId) {
        Resources res = context.getResources();
        setColor(res.getColor(selectColorId), res.getColor(unSelectColorId));
        return this;
    }

    public final OnTransitionTextListener setSizeId(Context context, int selectSizeId, int unSelectSizeId) {
        Resources res = context.getResources();
        setSize(res.getDimensionPixelSize(selectSizeId), res.getDimensionPixelSize(unSelectSizeId));
        this.isPxSize = true;
        return this;
    }

    public final OnTransitionTextListener setColor(int selectColor, int unSelectColor) {
        this.gradient = new ColorGradient(unSelectColor, selectColor, 100);
        return this;
    }

    public TextView getTextView(View tabItemView, int position) {
        return (TextView) tabItemView;
    }

    @Override // com.shizhefei.view.indicator.Indicator.OnTransitionListener
    public void onTransition(View view, int position, float selectPercent) {
        TextView selectTextView = getTextView(view, position);
        ColorGradient colorGradient = this.gradient;
        if (colorGradient != null) {
            selectTextView.setTextColor(colorGradient.getColor((int) (100.0f * selectPercent)));
        }
        float f = this.unSelectSize;
        if (f > 0.0f && this.selectSize > 0.0f) {
            if (this.isPxSize) {
                selectTextView.setTextSize(0, f + (this.dFontFize * selectPercent));
            } else {
                selectTextView.setTextSize(f + (this.dFontFize * selectPercent));
            }
        }
    }
}
