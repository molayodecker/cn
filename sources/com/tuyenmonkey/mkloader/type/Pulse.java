package com.tuyenmonkey.mkloader.type;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.PointF;
import com.tuyenmonkey.mkloader.exception.InvalidNumberOfPulseException;
import com.tuyenmonkey.mkloader.model.Line;

/* loaded from: classes2.dex */
public class Pulse extends LoaderView {
    private float lineDistance;
    private float lineWidth;
    private Line[] lines;
    private int numberOfLines;
    private float[] scaleY;

    public Pulse(int numberOfLines) throws InvalidNumberOfPulseException {
        if (numberOfLines < 3 || numberOfLines > 5) {
            throw new InvalidNumberOfPulseException();
        }
        this.numberOfLines = numberOfLines;
        this.lines = new Line[numberOfLines];
        this.scaleY = new float[numberOfLines];
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void initializeObjects() {
        float f = this.width / (this.numberOfLines * 2);
        this.lineWidth = f;
        this.lineDistance = f / 4.0f;
        float f2 = this.width;
        float f3 = this.lineWidth;
        float firstX = ((f2 - ((this.numberOfLines * f3) + (this.lineDistance * (r3 - 1)))) / 2.0f) + (f3 / 2.0f);
        for (int i = 0; i < this.numberOfLines; i++) {
            this.lines[i] = new Line();
            this.lines[i].setColor(this.color);
            this.lines[i].setWidth(this.lineWidth);
            this.lines[i].setPoint1(new PointF(firstX, this.center.y - (this.height / 4.0f)));
            this.lines[i].setPoint2(new PointF(firstX, this.center.y + (this.height / 4.0f)));
        }
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void setUpAnimation() {
        for (int i = 0; i < this.numberOfLines; i++) {
            final int index = i;
            ValueAnimator scaleAnimator = ValueAnimator.ofFloat(1.0f, 1.5f, 1.0f);
            scaleAnimator.setDuration(1000L);
            scaleAnimator.setStartDelay(i * 120);
            scaleAnimator.setRepeatCount(-1);
            scaleAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tuyenmonkey.mkloader.type.Pulse.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    Pulse.this.scaleY[index] = ((Float) animation.getAnimatedValue()).floatValue();
                    if (Pulse.this.invalidateListener != null) {
                        Pulse.this.invalidateListener.reDraw();
                    }
                }
            });
            scaleAnimator.start();
        }
    }

    @Override // com.tuyenmonkey.mkloader.type.LoaderView
    public void draw(Canvas canvas) {
        for (int i = 0; i < this.numberOfLines; i++) {
            canvas.save();
            canvas.translate(i * (this.lineWidth + this.lineDistance), 0.0f);
            canvas.scale(1.0f, this.scaleY[i], this.lines[i].getPoint1().x, this.center.y);
            this.lines[i].draw(canvas);
            canvas.restore();
        }
    }
}
