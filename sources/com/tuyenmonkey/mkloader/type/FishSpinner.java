package com.tuyenmonkey.mkloader.type;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import com.tuyenmonkey.mkloader.model.Circle;

/* loaded from: classes2.dex */
public class FishSpinner extends LoaderView {
    private Circle[] circles;
    private int numberOfCircle = 5;
    private float[] rotates = new float[5];

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void initializeObjects() {
        float size = Math.min(this.width, this.height);
        float circleRadius = size / 10.0f;
        this.circles = new Circle[this.numberOfCircle];
        for (int i = 0; i < this.numberOfCircle; i++) {
            this.circles[i] = new Circle();
            this.circles[i].setCenter(this.center.x, circleRadius);
            this.circles[i].setColor(this.color);
            this.circles[i].setRadius(circleRadius - ((i * circleRadius) / 6.0f));
        }
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void setUpAnimation() {
        for (int i = 0; i < this.numberOfCircle; i++) {
            final int index = i;
            ValueAnimator fadeAnimator = ValueAnimator.ofFloat(0.0f, 360.0f);
            fadeAnimator.setRepeatCount(-1);
            fadeAnimator.setDuration(1700L);
            fadeAnimator.setStartDelay(index * 100);
            fadeAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tuyenmonkey.mkloader.type.FishSpinner.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    FishSpinner.this.rotates[index] = ((Float) animation.getAnimatedValue()).floatValue();
                    if (FishSpinner.this.invalidateListener != null) {
                        FishSpinner.this.invalidateListener.reDraw();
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
