package com.shizhefei.view.indicator.slidebar;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Rect;
import android.widget.TextView;
import com.shizhefei.view.indicator.Indicator;

/* loaded from: classes2.dex */
public class TextWidthColorBar extends ColorBar {
    private Indicator indicator;
    private int realWidth;

    public TextWidthColorBar(Context context, Indicator indicator, int color, int height) {
        super(context, color, height);
        this.realWidth = 0;
        this.indicator = indicator;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ColorBar, com.shizhefei.view.indicator.slidebar.ScrollBar
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        int width1 = getTextWidth(getTextView(position));
        int width2 = getTextWidth(getTextView(position + 1));
        this.realWidth = (int) ((width1 * (1.0f - positionOffset)) + (width2 * positionOffset));
    }

    @Override // com.shizhefei.view.indicator.slidebar.ColorBar, com.shizhefei.view.indicator.slidebar.ScrollBar
    public int getWidth(int tabWidth) {
        TextView textView;
        if (this.realWidth == 0 && this.indicator.getIndicatorAdapter() != null && (textView = getTextView(this.indicator.getCurrentItem())) != null) {
            this.realWidth = getTextWidth(textView);
        }
        return this.realWidth;
    }

    protected TextView getTextView(int position) {
        return (TextView) this.indicator.getItemView(position);
    }

    private int getTextWidth(TextView textView) {
        if (textView == null) {
            return 0;
        }
        Rect bounds = new Rect();
        String text = textView.getText().toString();
        Paint paint = textView.getPaint();
        paint.getTextBounds(text, 0, text.length(), bounds);
        int width = bounds.left + bounds.width();
        return width;
    }
}
