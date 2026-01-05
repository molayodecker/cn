package com.shizhefei.view.indicator.slidebar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import com.shizhefei.view.indicator.slidebar.ScrollBar;

/* loaded from: classes2.dex */
public class SpringBar extends View implements ScrollBar {
    private float acceleration;
    private Point foot;
    private float footMoveOffset;
    private Point head;
    private float headMoveOffset;
    private float maxRadiusPercent;
    private float minRadiusPercent;
    private Paint paint;
    private Path path;
    private float positionOffset;
    private float radiusMax;
    private float radiusMin;
    private float radiusOffset;
    private int tabWidth;

    public SpringBar(Context context, int springColor) {
        this(context, springColor, 0.9f, 0.35f);
    }

    public SpringBar(Context context, int springColor, float maxRadiusPercent, float minRadiusPercent) {
        super(context);
        this.acceleration = 0.5f;
        this.headMoveOffset = 0.6f;
        this.footMoveOffset = 1.0f - 0.6f;
        this.maxRadiusPercent = maxRadiusPercent;
        this.minRadiusPercent = minRadiusPercent;
        this.foot = new Point();
        this.head = new Point();
        this.path = new Path();
        Paint paint = new Paint();
        this.paint = paint;
        paint.setAntiAlias(true);
        this.paint.setStyle(Paint.Style.FILL_AND_STROKE);
        this.paint.setStrokeWidth(1.0f);
        this.paint.setColor(springColor);
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public int getHeight(int tabHeight) {
        int half = tabHeight / 2;
        this.foot.setY(half);
        this.head.setY(half);
        float f = half * this.maxRadiusPercent;
        this.radiusMax = f;
        float f2 = half * this.minRadiusPercent;
        this.radiusMin = f2;
        this.radiusOffset = f - f2;
        return tabHeight;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public int getWidth(int tabWidth) {
        this.tabWidth = tabWidth;
        float f = this.positionOffset;
        if (f < 0.02f || f > 0.98f) {
            onPageScrolled(0, 0.0f, 0);
        }
        return tabWidth * 2;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public View getSlideView() {
        return this;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public ScrollBar.Gravity getGravity() {
        return ScrollBar.Gravity.CENTENT_BACKGROUND;
    }

    @Override // com.shizhefei.view.indicator.slidebar.ScrollBar
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        this.positionOffset = positionOffset;
        if (positionOffset < 0.02f || positionOffset > 0.98f) {
            this.head.setX(getOffsetX(0.0f));
            this.foot.setX(getOffsetX(0.0f));
            this.head.setRadius(this.radiusMax);
            this.foot.setRadius(this.radiusMax);
            return;
        }
        if (positionOffset < 0.5f) {
            this.head.setRadius(this.radiusMin);
        } else {
            this.head.setRadius((((positionOffset - 0.5f) / (1.0f - 0.5f)) * this.radiusOffset) + this.radiusMin);
        }
        if (positionOffset < 0.5f) {
            this.foot.setRadius(((1.0f - (positionOffset / 0.5f)) * this.radiusOffset) + this.radiusMin);
        } else {
            this.foot.setRadius(this.radiusMin);
        }
        float headX = 0.0f;
        float f = this.headMoveOffset;
        if (positionOffset > f) {
            float positionOffsetTemp = (positionOffset - f) / (1.0f - f);
            float f2 = this.acceleration;
            headX = (float) ((Math.atan(((positionOffsetTemp * f2) * 2.0f) - f2) + Math.atan(this.acceleration)) / (Math.atan(this.acceleration) * 2.0d));
        }
        this.head.setX(getOffsetX(positionOffset) - (getPositionDistance(position) * headX));
        float footX = 1.0f;
        float f3 = this.footMoveOffset;
        if (positionOffset < f3) {
            float positionOffsetTemp2 = positionOffset / f3;
            float f4 = this.acceleration;
            footX = (float) ((Math.atan(((positionOffsetTemp2 * f4) * 2.0f) - f4) + Math.atan(this.acceleration)) / (Math.atan(this.acceleration) * 2.0d));
        }
        this.foot.setX(getOffsetX(positionOffset) - (getPositionDistance(position) * footX));
    }

    private float getOffsetX(float positionOffset) {
        int i = this.tabWidth;
        return (((i * 2) - (i / 4)) - (i * (1.0f - positionOffset))) + (i / 4.0f);
    }

    private float getPositionDistance(int position) {
        return this.tabWidth;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        makePath();
        canvas.drawColor(0);
        canvas.drawPath(this.path, this.paint);
        canvas.drawCircle(this.head.getX(), this.head.getY(), this.head.getRadius(), this.paint);
        canvas.drawCircle(this.foot.getX(), this.foot.getY(), this.foot.getRadius(), this.paint);
        super.onDraw(canvas);
    }

    private void makePath() {
        double radius = this.foot.getRadius();
        double dSin = Math.sin(Math.atan((this.head.getY() - this.foot.getY()) / (this.head.getX() - this.foot.getX())));
        Double.isNaN(radius);
        float headOffsetX = (float) (radius * dSin);
        double radius2 = this.foot.getRadius();
        double dCos = Math.cos(Math.atan((this.head.getY() - this.foot.getY()) / (this.head.getX() - this.foot.getX())));
        Double.isNaN(radius2);
        float headOffsetY = (float) (radius2 * dCos);
        double radius3 = this.head.getRadius();
        double dSin2 = Math.sin(Math.atan((this.head.getY() - this.foot.getY()) / (this.head.getX() - this.foot.getX())));
        Double.isNaN(radius3);
        float footOffsetX = (float) (radius3 * dSin2);
        double radius4 = this.head.getRadius();
        double dCos2 = Math.cos(Math.atan((this.head.getY() - this.foot.getY()) / (this.head.getX() - this.foot.getX())));
        Double.isNaN(radius4);
        float footOffsetY = (float) (radius4 * dCos2);
        float x1 = this.foot.getX() - headOffsetX;
        float y1 = this.foot.getY() + headOffsetY;
        float x2 = this.foot.getX() + headOffsetX;
        float y2 = this.foot.getY() - headOffsetY;
        float x3 = this.head.getX() - footOffsetX;
        float y3 = this.head.getY() + footOffsetY;
        float x4 = this.head.getX() + footOffsetX;
        float y4 = this.head.getY() - footOffsetY;
        float anchorX = (this.head.getX() + this.foot.getX()) / 2.0f;
        float anchorY = (this.head.getY() + this.foot.getY()) / 2.0f;
        this.path.reset();
        this.path.moveTo(x1, y1);
        this.path.quadTo(anchorX, anchorY, x3, y3);
        this.path.lineTo(x4, y4);
        this.path.quadTo(anchorX, anchorY, x2, y2);
        this.path.lineTo(x1, y1);
    }

    private class Point {
        private float radius;
        private float x;
        private float y;

        private Point() {
        }

        public float getX() {
            return this.x;
        }

        public void setX(float x) {
            this.x = x;
        }

        public float getY() {
            return this.y;
        }

        public void setY(float y) {
            this.y = y;
        }

        public float getRadius() {
            return this.radius;
        }

        public void setRadius(float radius) {
            this.radius = radius;
        }
    }
}
