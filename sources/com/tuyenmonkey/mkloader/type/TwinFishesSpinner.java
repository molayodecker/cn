package com.tuyenmonkey.mkloader.type;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import com.tuyenmonkey.mkloader.model.Circle;

/* loaded from: classes2.dex */
public class TwinFishesSpinner extends LoaderView {
    private Circle[] circles;
    private int numberOfCircle = 10;
    private float[] rotates = new float[10];

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void initializeObjects() {
        int i;
        float size = Math.min(this.width, this.height);
        float circleRadius = size / 10.0f;
        this.circles = new Circle[this.numberOfCircle];
        int i2 = 0;
        while (true) {
            i = this.numberOfCircle;
            if (i2 >= i / 2) {
                break;
            }
            this.circles[i2] = new Circle();
            this.circles[i2].setCenter(this.center.x, circleRadius);
            this.circles[i2].setColor(this.color);
            this.circles[i2].setRadius(circleRadius - ((i2 * circleRadius) / 6.0f));
            i2++;
        }
        for (int i3 = i / 2; i3 < this.numberOfCircle; i3++) {
            this.circles[i3] = new Circle();
            this.circles[i3].setCenter(this.center.x, size - circleRadius);
            this.circles[i3].setColor(this.color);
            this.circles[i3].setRadius(circleRadius - (((i3 - 5) * circleRadius) / 6.0f));
        }
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void setUpAnimation() {
        for (int i = 0; i < this.numberOfCircle; i++) {
            final int index = i;
            ValueAnimator fadeAnimator = ValueAnimator.ofFloat(0.0f, 360.0f);
            fadeAnimator.setRepeatCount(-1);
            fadeAnimator.setDuration(1700L);
            fadeAnimator.setStartDelay((index >= 5 ? index - 5 : index) * 100);
            fadeAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tuyenmonkey.mkloader.type.TwinFishesSpinner.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    TwinFishesSpinner.this.rotates[index] = ((Float) animation.getAnimatedValue()).floatValue();
                    if (TwinFishesSpinner.this.invalidateListener != null) {
                        TwinFishesSpinner.this.invalidateListener.reDraw();
                    }
                }
            });
            fadeAnimator.start();
        }
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void draw(Canvas canvas) {
        for (int i = 0; i < this.numberOfCircle; i++) {
            canvas.save();
            canvas.rotate(this.rotates[i], this.center.x, this.center.y);
            this.circles[i].draw(canvas);
            canvas.restore();
        }
    }
}
