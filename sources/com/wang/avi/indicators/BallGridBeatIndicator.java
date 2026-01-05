package com.wang.avi.indicators;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import com.wang.avi.Indicator;
import en.openvem.standardv2.R2;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public class BallGridBeatIndicator extends Indicator {
    public static final int ALPHA = 255;
    int[] alphas = {255, 255, 255, 255, 255, 255, 255, 255, 255};

    @Override // com.wang.avi.Indicator
    public void draw(Canvas canvas, Paint paint) {
        float radius = (getWidth() - (4.0f * 4.0f)) / 6.0f;
        float x = (getWidth() / 2) - ((radius * 2.0f) + 4.0f);
        float y = (getWidth() / 2) - ((radius * 2.0f) + 4.0f);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                canvas.save();
                float translateX = (radius * 2.0f * j) + x + (j * 4.0f);
                float translateY = (radius * 2.0f * i) + y + (i * 4.0f);
                canvas.translate(translateX, translateY);
                paint.setAlpha(this.alphas[(i * 3) + j]);
                canvas.drawCircle(0.0f, 0.0f, radius, paint);
                canvas.restore();
            }
        }
    }

    @Override // com.wang.avi.Indicator
    public ArrayList<ValueAnimator> onCreateAnimators() {
        ArrayList<ValueAnimator> animators = new ArrayList<>();
        int[] durations = {R2.color.abc_primary_text_material_dark, R2.attr.warmth, R2.color.peru, R2.color.material_grey_800, R2.dimen.abc_text_size_title_material_toolbar, R2.attr.windowFixedHeightMinor, R2.color.primary_text_disabled_material_dark, R2.attr.tabMaxWidth, R2.color.peru};
        int[] delays = {R2.attr.flow_firstHorizontalBias, 400, R2.attr.progress_text_visibility, 410, R2.attr.rewind_increment, -150, -120, 10, R2.attr.editTextBackground};
        for (int i = 0; i < 9; i++) {
            final int index = i;
            ValueAnimator alphaAnim = ValueAnimator.ofInt(255, R2.attr.buttonTintMode, 255);
            alphaAnim.setDuration(durations[i]);
            alphaAnim.setRepeatCount(-1);
            alphaAnim.setStartDelay(delays[i]);
            addUpdateListener(alphaAnim, new ValueAnimator.AnimatorUpdateListener() { // from class: com.wang.avi.indicators.BallGridBeatIndicator.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    BallGridBeatIndicator.this.alphas[index] = ((Integer) animation.getAnimatedValue()).intValue();
                    BallGridBeatIndicator.this.postInvalidate();
                }
            });
            animators.add(alphaAnim);
        }
        return animators;
    }
}
