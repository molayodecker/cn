package com.tuyenmonkey.mkloader.type;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import com.tuyenmonkey.mkloader.model.Arc;
import en.openvem.standardv2.R2;

/* loaded from: classes2.dex */
public class Whirlpool extends LoaderView {
    private Arc[] arcs;
    private int numberOfArc = 3;
    private float[] rotates;

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void initializeObjects() {
        float r = Math.min(this.width, this.height) / 2.0f;
        int i = this.numberOfArc;
        this.arcs = new Arc[i];
        this.rotates = new float[i];
        for (int i2 = 0; i2 < this.numberOfArc; i2++) {
            float d = (r / 4.0f) + ((i2 * r) / 4.0f);
            this.arcs[i2] = new Arc();
            this.arcs[i2].setColor(this.color);
            this.arcs[i2].setOval(new RectF(this.center.x - d, this.center.y - d, this.center.x + d, this.center.y + d));
            this.arcs[i2].setStartAngle(i2 * 45);
            this.arcs[i2].setSweepAngle((i2 * 45) + 90);
            this.arcs[i2].setStyle(Paint.Style.STROKE);
            this.arcs[i2].setWidth(r / 10.0f);
        }
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void setUpAnimation() {
        for (int i = this.numberOfArc - 1; i >= 0; i--) {
            final int index = i;
            float[] fArr = new float[2];
            fArr[0] = this.arcs[i].getStartAngle();
            fArr[1] = this.arcs[i].getStartAngle() + ((i % 2 == 0 ? -1 : 1) * R2.attr.flow_firstHorizontalBias);
            ValueAnimator fadeAnimator = ValueAnimator.ofFloat(fArr);
            fadeAnimator.setRepeatCount(-1);
            fadeAnimator.setDuration((i + 1) * 500);
            fadeAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tuyenmonkey.mkloader.type.Whirlpool.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    Whirlpool.this.rotates[index] = ((Float) animation.getAnimatedValue()).floatValue();
                    if (Whirlpool.this.invalidateListener != null) {
                        Whirlpool.this.invalidateListener.reDraw();
                    }
                }
            });
            fadeAnimator.start();
        }
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void draw(Canvas canvas) {
        for (int i = 0; i < this.numberOfArc; i++) {
            canvas.save();
            canvas.rotate(this.rotates[i], this.center.x, this.center.y);
            this.arcs[i].draw(canvas);
            canvas.restore();
        }
    }
}
