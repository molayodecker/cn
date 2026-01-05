package com.sevenheaven.iosswitch;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import androidx.core.view.ViewCompat;
import org.eclipse.paho.client.mqttv3.internal.ClientDefaults;

/* loaded from: classes2.dex */
public class ShSwitchView extends View {
    private static final int backgroundColor = -3355444;
    private static final long commonDuration = 300;
    private static final int foregroundColor = -657931;
    private static final int intrinsicHeight = 0;
    private static final int intrinsicWidth = 0;
    private int centerX;
    private int centerY;
    private int colorStep;
    private float cornerRadius;
    private boolean dirtyAnimation;
    private GestureDetector gestureDetector;
    private GestureDetector.SimpleOnGestureListener gestureListener;
    private int height;
    private ValueAnimator innerContentAnimator;
    private RectF innerContentBound;
    private float innerContentRate;
    private float intrinsicInnerHeight;
    private float intrinsicInnerWidth;
    private float intrinsicKnobWidth;
    private boolean isAttachedToWindow;
    private boolean isOn;
    private RectF knobBound;
    private ValueAnimator knobExpandAnimator;
    private float knobExpandRate;
    private float knobMaxExpandWidth;
    private ValueAnimator knobMoveAnimator;
    private float knobMoveRate;
    private boolean knobState;
    private OnSwitchStateChangeListener onSwitchStateChangeListener;
    private int outerStrokeWidth;
    private RectF ovalForPath;
    private Paint paint;
    private boolean preIsOn;
    private Path roundRectPath;
    private Drawable shadowDrawable;
    private int shadowSpace;
    private RectF tempForRoundRect;
    private int tempTintColor;
    private int tintColor;
    private int width;

    public interface OnSwitchStateChangeListener {
        void onSwitchStateChange(boolean z);
    }

    public ShSwitchView(Context context) {
        this(context, null);
    }

    public ShSwitchView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ShSwitchView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.gestureListener = new GestureDetector.SimpleOnGestureListener() { // from class: com.sevenheaven.iosswitch.ShSwitchView.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onDown(MotionEvent event) {
                if (!ShSwitchView.this.isEnabled()) {
                    return false;
                }
                ShSwitchView shSwitchView = ShSwitchView.this;
                shSwitchView.preIsOn = shSwitchView.isOn;
                ShSwitchView.this.innerContentAnimator.setFloatValues(ShSwitchView.this.innerContentRate, 0.0f);
                ShSwitchView.this.innerContentAnimator.start();
                ShSwitchView.this.knobExpandAnimator.setFloatValues(ShSwitchView.this.knobExpandRate, 1.0f);
                ShSwitchView.this.knobExpandAnimator.start();
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public void onShowPress(MotionEvent event) {
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onSingleTapUp(MotionEvent event) {
                ShSwitchView shSwitchView = ShSwitchView.this;
                shSwitchView.isOn = shSwitchView.knobState;
                if (ShSwitchView.this.preIsOn == ShSwitchView.this.isOn) {
                    ShSwitchView.this.isOn = !r0.isOn;
                    ShSwitchView.this.knobState = !r0.knobState;
                }
                if (ShSwitchView.this.knobState) {
                    ShSwitchView.this.knobMoveAnimator.setFloatValues(ShSwitchView.this.knobMoveRate, 1.0f);
                    ShSwitchView.this.knobMoveAnimator.start();
                    ShSwitchView.this.innerContentAnimator.setFloatValues(ShSwitchView.this.innerContentRate, 0.0f);
                    ShSwitchView.this.innerContentAnimator.start();
                } else {
                    ShSwitchView.this.knobMoveAnimator.setFloatValues(ShSwitchView.this.knobMoveRate, 0.0f);
                    ShSwitchView.this.knobMoveAnimator.start();
                    ShSwitchView.this.innerContentAnimator.setFloatValues(ShSwitchView.this.innerContentRate, 1.0f);
                    ShSwitchView.this.innerContentAnimator.start();
                }
                ShSwitchView.this.knobExpandAnimator.setFloatValues(ShSwitchView.this.knobExpandRate, 0.0f);
                ShSwitchView.this.knobExpandAnimator.start();
                if (ShSwitchView.this.onSwitchStateChangeListener != null && ShSwitchView.this.isOn != ShSwitchView.this.preIsOn) {
                    ShSwitchView.this.onSwitchStateChangeListener.onSwitchStateChange(ShSwitchView.this.isOn);
                }
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                if (e2.getX() > ShSwitchView.this.centerX) {
                    if (!ShSwitchView.this.knobState) {
                        ShSwitchView.this.knobState = !r0.knobState;
                        ShSwitchView.this.knobMoveAnimator.setFloatValues(ShSwitchView.this.knobMoveRate, 1.0f);
                        ShSwitchView.this.knobMoveAnimator.start();
                        ShSwitchView.this.innerContentAnimator.setFloatValues(ShSwitchView.this.innerContentRate, 0.0f);
                        ShSwitchView.this.innerContentAnimator.start();
                    }
                } else if (ShSwitchView.this.knobState) {
                    ShSwitchView.this.knobState = !r0.knobState;
                    ShSwitchView.this.knobMoveAnimator.setFloatValues(ShSwitchView.this.knobMoveRate, 0.0f);
                    ShSwitchView.this.knobMoveAnimator.start();
                }
                return true;
            }
        };
        this.innerContentRate = 1.0f;
        this.colorStep = backgroundColor;
        this.dirtyAnimation = false;
        this.isAttachedToWindow = false;
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.ShSwitchView);
        int color = ta.getColor(R.styleable.ShSwitchView_tintColor, -6493879);
        this.tintColor = color;
        this.tempTintColor = color;
        int defaultOuterStrokeWidth = (int) TypedValue.applyDimension(1, 1.5f, context.getResources().getDisplayMetrics());
        int defaultShadowSpace = (int) TypedValue.applyDimension(1, 5.0f, context.getResources().getDisplayMetrics());
        this.outerStrokeWidth = ta.getDimensionPixelOffset(R.styleable.ShSwitchView_outerStrokeWidth, defaultOuterStrokeWidth);
        this.shadowSpace = ta.getDimensionPixelOffset(R.styleable.ShSwitchView_shadowSpace, defaultShadowSpace);
        ta.recycle();
        this.knobBound = new RectF();
        this.innerContentBound = new RectF();
        this.ovalForPath = new RectF();
        this.tempForRoundRect = new RectF();
        this.paint = new Paint(1);
        this.roundRectPath = new Path();
        GestureDetector gestureDetector = new GestureDetector(context, this.gestureListener);
        this.gestureDetector = gestureDetector;
        gestureDetector.setIsLongpressEnabled(false);
        if (Build.VERSION.SDK_INT >= 11) {
            setLayerType(1, null);
        }
        initAnimators();
        this.shadowDrawable = context.getResources().getDrawable(R.drawable.shadow);
    }

    private void initAnimators() {
        this.innerContentAnimator = ValueAnimator.ofFloat(this.innerContentRate, 1.0f);
        this.knobExpandAnimator = ValueAnimator.ofFloat(this.knobExpandRate, 1.0f);
        this.knobMoveAnimator = ValueAnimator.ofFloat(this.knobMoveRate, 1.0f);
        this.innerContentAnimator.setDuration(commonDuration);
        this.knobExpandAnimator.setDuration(commonDuration);
        this.knobMoveAnimator.setDuration(commonDuration);
        this.innerContentAnimator.setInterpolator(new DecelerateInterpolator());
        this.knobExpandAnimator.setInterpolator(new DecelerateInterpolator());
        this.knobMoveAnimator.setInterpolator(new DecelerateInterpolator());
        this.innerContentAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.sevenheaven.iosswitch.ShSwitchView.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ShSwitchView.this.setInnerContentRate(((Float) animation.getAnimatedValue()).floatValue());
            }
        });
        this.knobExpandAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.sevenheaven.iosswitch.ShSwitchView.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ShSwitchView.this.setKnobExpandRate(((Float) animation.getAnimatedValue()).floatValue());
            }
        });
        this.knobMoveAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.sevenheaven.iosswitch.ShSwitchView.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ShSwitchView.this.setKnobMoveRate(((Float) animation.getAnimatedValue()).floatValue());
            }
        });
    }

    public void setOnSwitchStateChangeListener(OnSwitchStateChangeListener onSwitchStateChangeListener) {
        this.onSwitchStateChangeListener = onSwitchStateChangeListener;
    }

    public OnSwitchStateChangeListener getOnSwitchStateChangeListener() {
        return this.onSwitchStateChangeListener;
    }

    void setInnerContentRate(float rate) {
        this.innerContentRate = rate;
        invalidate();
    }

    float getInnerContentRate() {
        return this.innerContentRate;
    }

    void setKnobExpandRate(float rate) {
        this.knobExpandRate = rate;
        invalidate();
    }

    float getKnobExpandRate() {
        return this.knobExpandRate;
    }

    void setKnobMoveRate(float rate) {
        this.knobMoveRate = rate;
        invalidate();
    }

    float getKnobMoveRate() {
        return this.knobMoveRate;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        boolean z;
        super.onAttachedToWindow();
        this.isAttachedToWindow = true;
        if (this.dirtyAnimation) {
            boolean z2 = this.isOn;
            this.knobState = z2;
            if (z2) {
                this.knobMoveAnimator.setFloatValues(this.knobMoveRate, 1.0f);
                this.knobMoveAnimator.start();
                this.innerContentAnimator.setFloatValues(this.innerContentRate, 0.0f);
                this.innerContentAnimator.start();
            } else {
                this.knobMoveAnimator.setFloatValues(this.knobMoveRate, 0.0f);
                this.knobMoveAnimator.start();
                this.innerContentAnimator.setFloatValues(this.innerContentRate, 1.0f);
                this.innerContentAnimator.start();
            }
            this.knobExpandAnimator.setFloatValues(this.knobExpandRate, 0.0f);
            this.knobExpandAnimator.start();
            OnSwitchStateChangeListener onSwitchStateChangeListener = this.onSwitchStateChangeListener;
            if (onSwitchStateChangeListener != null && (z = this.isOn) != this.preIsOn) {
                onSwitchStateChangeListener.onSwitchStateChange(z);
            }
            this.dirtyAnimation = false;
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.isAttachedToWindow = false;
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        this.width = View.MeasureSpec.getSize(widthMeasureSpec);
        int size = View.MeasureSpec.getSize(heightMeasureSpec);
        this.height = size;
        int i = this.width;
        if (size / i < 0.33333f) {
            this.height = (int) (i * 0.33333f);
            super.setMeasuredDimension(View.MeasureSpec.makeMeasureSpec(i, View.MeasureSpec.getMode(widthMeasureSpec)), View.MeasureSpec.makeMeasureSpec(this.height, View.MeasureSpec.getMode(heightMeasureSpec)));
        }
        this.centerX = this.width / 2;
        this.centerY = this.height / 2;
        int i2 = this.shadowSpace;
        this.cornerRadius = r0 - i2;
        this.innerContentBound.left = this.outerStrokeWidth + i2;
        this.innerContentBound.top = this.outerStrokeWidth + this.shadowSpace;
        this.innerContentBound.right = (this.width - this.outerStrokeWidth) - this.shadowSpace;
        this.innerContentBound.bottom = (this.height - this.outerStrokeWidth) - this.shadowSpace;
        this.intrinsicInnerWidth = this.innerContentBound.width();
        this.intrinsicInnerHeight = this.innerContentBound.height();
        this.knobBound.left = this.outerStrokeWidth + this.shadowSpace;
        this.knobBound.top = this.outerStrokeWidth + this.shadowSpace;
        this.knobBound.right = (this.height - this.outerStrokeWidth) - this.shadowSpace;
        this.knobBound.bottom = (this.height - this.outerStrokeWidth) - this.shadowSpace;
        this.intrinsicKnobWidth = this.knobBound.height();
        float f = this.width * 0.7f;
        this.knobMaxExpandWidth = f;
        if (f > this.knobBound.width() * 1.25f) {
            this.knobMaxExpandWidth = this.knobBound.width() * 1.25f;
        }
    }

    public boolean isOn() {
        return this.isOn;
    }

    public void setOn(boolean on) {
        setOn(on, false);
    }

    public void setOn(boolean on, boolean animated) {
        boolean z;
        if (this.isOn == on) {
            return;
        }
        if (!this.isAttachedToWindow && animated) {
            this.dirtyAnimation = true;
            this.isOn = on;
            return;
        }
        this.isOn = on;
        this.knobState = on;
        if (!animated) {
            if (on) {
                setKnobMoveRate(1.0f);
                setInnerContentRate(0.0f);
            } else {
                setKnobMoveRate(0.0f);
                setInnerContentRate(1.0f);
            }
            setKnobExpandRate(0.0f);
        } else {
            if (on) {
                this.knobMoveAnimator.setFloatValues(this.knobMoveRate, 1.0f);
                this.knobMoveAnimator.start();
                this.innerContentAnimator.setFloatValues(this.innerContentRate, 0.0f);
                this.innerContentAnimator.start();
            } else {
                this.knobMoveAnimator.setFloatValues(this.knobMoveRate, 0.0f);
                this.knobMoveAnimator.start();
                this.innerContentAnimator.setFloatValues(this.innerContentRate, 1.0f);
                this.innerContentAnimator.start();
            }
            this.knobExpandAnimator.setFloatValues(this.knobExpandRate, 0.0f);
            this.knobExpandAnimator.start();
        }
        OnSwitchStateChangeListener onSwitchStateChangeListener = this.onSwitchStateChangeListener;
        if (onSwitchStateChangeListener != null && (z = this.isOn) != this.preIsOn) {
            onSwitchStateChangeListener.onSwitchStateChange(z);
        }
    }

    public void setTintColor(int tintColor) {
        this.tintColor = tintColor;
        this.tempTintColor = tintColor;
    }

    public int getTintColor() {
        return this.tintColor;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }
        switch (event.getAction()) {
            case 1:
            case 3:
                if (!this.knobState) {
                    this.innerContentAnimator.setFloatValues(this.innerContentRate, 1.0f);
                    this.innerContentAnimator.start();
                }
                this.knobExpandAnimator.setFloatValues(this.knobExpandRate, 0.0f);
                this.knobExpandAnimator.start();
                boolean z = this.knobState;
                this.isOn = z;
                OnSwitchStateChangeListener onSwitchStateChangeListener = this.onSwitchStateChangeListener;
                if (onSwitchStateChangeListener != null && z != this.preIsOn) {
                    onSwitchStateChangeListener.onSwitchStateChange(z);
                    break;
                }
                break;
        }
        return this.gestureDetector.onTouchEvent(event);
    }

    @Override // android.view.View
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (enabled) {
            this.tintColor = this.tempTintColor;
        } else {
            this.tintColor = RGBColorTransform(0.5f, this.tempTintColor, -1);
        }
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float f = this.intrinsicInnerWidth / 2.0f;
        float f2 = this.innerContentRate;
        float w = f * f2;
        float h = (this.intrinsicInnerHeight / 2.0f) * f2;
        this.innerContentBound.left = this.centerX - w;
        this.innerContentBound.top = this.centerY - h;
        this.innerContentBound.right = this.centerX + w;
        this.innerContentBound.bottom = this.centerY + h;
        float f3 = this.intrinsicKnobWidth;
        float w2 = f3 + ((this.knobMaxExpandWidth - f3) * this.knobExpandRate);
        boolean left = this.knobBound.left + (this.knobBound.width() / 2.0f) > ((float) this.centerX);
        if (left) {
            RectF rectF = this.knobBound;
            rectF.left = rectF.right - w2;
        } else {
            RectF rectF2 = this.knobBound;
            rectF2.right = rectF2.left + w2;
        }
        float kw = this.knobBound.width();
        float f4 = this.knobMoveRate;
        this.colorStep = RGBColorTransform(f4, backgroundColor, this.tintColor);
        this.knobBound.left = this.shadowSpace + this.outerStrokeWidth + (((this.width - kw) - ((this.shadowSpace + this.outerStrokeWidth) * 2)) * f4);
        RectF rectF3 = this.knobBound;
        rectF3.right = rectF3.left + kw;
        this.paint.setColor(this.colorStep);
        this.paint.setStyle(Paint.Style.FILL);
        int i = this.shadowSpace;
        drawRoundRect(i, i, this.width - i, this.height - i, this.cornerRadius, canvas, this.paint);
        this.paint.setColor(foregroundColor);
        RectF rectF4 = this.innerContentBound;
        canvas.drawRoundRect(rectF4, rectF4.height() / 2.0f, this.innerContentBound.height() / 2.0f, this.paint);
        this.paint.setShadowLayer(2.0f, 0.0f, this.shadowSpace / 2, isEnabled() ? 536870912 : ClientDefaults.MAX_MSG_SIZE);
        RectF rectF5 = this.knobBound;
        float f5 = this.cornerRadius;
        int i2 = this.outerStrokeWidth;
        canvas.drawRoundRect(rectF5, f5 - i2, f5 - i2, this.paint);
        this.paint.setShadowLayer(0.0f, 0.0f, 0.0f, 0);
        this.paint.setColor(backgroundColor);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(1.0f);
        RectF rectF6 = this.knobBound;
        float f6 = this.cornerRadius;
        int i3 = this.outerStrokeWidth;
        canvas.drawRoundRect(rectF6, f6 - i3, f6 - i3, this.paint);
    }

    private void drawRoundRect(float left, float top, float right, float bottom, float radius, Canvas canvas, Paint paint) {
        this.tempForRoundRect.left = left;
        this.tempForRoundRect.top = top;
        this.tempForRoundRect.right = right;
        this.tempForRoundRect.bottom = bottom;
        canvas.drawRoundRect(this.tempForRoundRect, radius, radius, paint);
    }

    private int RGBColorTransform(float progress, int fromColor, int toColor) {
        int or = (fromColor >> 16) & 255;
        int og = (fromColor >> 8) & 255;
        int ob = fromColor & 255;
        int nr = (toColor >> 16) & 255;
        int ng = (toColor >> 8) & 255;
        int nb = toColor & 255;
        int rGap = (int) ((nr - or) * progress);
        int gGap = (int) ((ng - og) * progress);
        int bGap = (int) ((nb - ob) * progress);
        return ((or + rGap) << 16) | ViewCompat.MEASURED_STATE_MASK | ((og + gGap) << 8) | (ob + bGap);
    }
}
