package me.wangyuwei.particleview;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import me.wangyuwei.particalview.R;

/* loaded from: classes3.dex */
public class ParticleView extends View {
    private final int COLUMN_NUM;
    public final int DEFAULT_HOST_TEXT_ANIM_TIME;
    private final int DEFAULT_MAX_TEXT_SIZE;
    private final int DEFAULT_MIN_TEXT_SIZE;
    public final int DEFAULT_SPREAD_ANIM_TIME;
    public final int DEFAULT_TEXT_ANIM_TIME;
    private final int ROW_NUM;
    private final int STATUS_MOTIONLESS;
    private final int STATUS_PARTICLE_GATHER;
    private final int STATUS_TEXT_MOVING;
    private int mBgColor;
    private Paint mCirclePaint;
    private PointF mEndMaxP;
    private PointF mEndMinP;
    private int mHeight;
    private Paint mHostBgPaint;
    private float mHostRectWidth;
    private String mHostText;
    private int mHostTextAnimTime;
    private Paint mHostTextPaint;
    private float mHostTextX;
    private Particle[][] mMinParticles;
    private ParticleAnimListener mParticleAnimListener;
    private int mParticleColor;
    private String mParticleText;
    private Paint mParticleTextPaint;
    private int mParticleTextSize;
    private float mParticleTextX;
    private Particle[][] mParticles;
    private int mSpreadAnimTime;
    private float mSpreadWidth;
    private PointF mStartMaxP;
    private PointF mStartMinP;
    private int mStatus;
    private int mTextAnimTime;
    private int mWidth;

    public interface ParticleAnimListener {
        void onAnimationEnd();
    }

    public ParticleView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ParticleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.STATUS_MOTIONLESS = 0;
        this.STATUS_PARTICLE_GATHER = 1;
        this.STATUS_TEXT_MOVING = 2;
        this.ROW_NUM = 10;
        this.COLUMN_NUM = 10;
        this.DEFAULT_MAX_TEXT_SIZE = sp2px(80.0f);
        int iSp2px = sp2px(30.0f);
        this.DEFAULT_MIN_TEXT_SIZE = iSp2px;
        this.DEFAULT_TEXT_ANIM_TIME = 1000;
        this.DEFAULT_SPREAD_ANIM_TIME = 300;
        this.DEFAULT_HOST_TEXT_ANIM_TIME = 800;
        this.mParticles = (Particle[][]) Array.newInstance((Class<?>) Particle.class, 10, 10);
        this.mMinParticles = (Particle[][]) Array.newInstance((Class<?>) Particle.class, 10, 10);
        this.mParticleTextSize = iSp2px;
        this.mStatus = 0;
        initView(attrs);
    }

    private void initView(AttributeSet attrs) {
        TypedArray typeArray = getContext().obtainStyledAttributes(attrs, R.styleable.ParticleView);
        this.mHostText = typeArray.getString(R.styleable.ParticleView_pv_host_text) == null ? "" : typeArray.getString(R.styleable.ParticleView_pv_host_text);
        this.mParticleText = typeArray.getString(R.styleable.ParticleView_pv_particle_text) != null ? typeArray.getString(R.styleable.ParticleView_pv_particle_text) : "";
        this.mParticleTextSize = (int) typeArray.getDimension(R.styleable.ParticleView_pv_particle_text_size, this.DEFAULT_MIN_TEXT_SIZE);
        int hostTextSize = (int) typeArray.getDimension(R.styleable.ParticleView_pv_host_text_size, this.DEFAULT_MIN_TEXT_SIZE);
        this.mBgColor = typeArray.getColor(R.styleable.ParticleView_pv_background_color, -16226389);
        this.mParticleColor = typeArray.getColor(R.styleable.ParticleView_pv_text_color, -3214083);
        this.mTextAnimTime = typeArray.getInt(R.styleable.ParticleView_pv_text_anim_time, 1000);
        this.mSpreadAnimTime = typeArray.getInt(R.styleable.ParticleView_pv_text_anim_time, 300);
        this.mHostTextAnimTime = typeArray.getInt(R.styleable.ParticleView_pv_text_anim_time, 800);
        typeArray.recycle();
        Paint paint = new Paint();
        this.mHostTextPaint = paint;
        paint.setAntiAlias(true);
        this.mHostTextPaint.setTextSize(hostTextSize);
        Paint paint2 = new Paint();
        this.mParticleTextPaint = paint2;
        paint2.setAntiAlias(true);
        Paint paint3 = new Paint();
        this.mCirclePaint = paint3;
        paint3.setAntiAlias(true);
        Paint paint4 = new Paint();
        this.mHostBgPaint = paint4;
        paint4.setAntiAlias(true);
        this.mHostBgPaint.setTextSize(hostTextSize);
        this.mParticleTextPaint.setTextSize(this.mParticleTextSize);
        this.mCirclePaint.setTextSize(this.mParticleTextSize);
        this.mParticleTextPaint.setColor(this.mBgColor);
        this.mHostTextPaint.setColor(this.mBgColor);
        this.mCirclePaint.setColor(this.mParticleColor);
        this.mHostBgPaint.setColor(this.mParticleColor);
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        this.mWidth = w;
        this.mHeight = h;
        this.mStartMinP = new PointF(((this.mWidth / 2) - (getTextWidth(this.mParticleText, this.mParticleTextPaint) / 2.0f)) - dip2px(4.0f), ((this.mHeight / 2) + (getTextHeight(this.mHostText, this.mHostTextPaint) / 2.0f)) - (getTextHeight(this.mParticleText, this.mParticleTextPaint) / 0.7f));
        this.mEndMinP = new PointF((this.mWidth / 2) + (getTextWidth(this.mParticleText, this.mParticleTextPaint) / 2.0f) + dip2px(10.0f), (this.mHeight / 2) + (getTextHeight(this.mHostText, this.mHostTextPaint) / 2.0f));
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                this.mMinParticles[i][j] = new Particle(this.mStartMinP.x + (((this.mEndMinP.x - this.mStartMinP.x) / 10.0f) * j), this.mStartMinP.y + (((this.mEndMinP.y - this.mStartMinP.y) / 10.0f) * i), dip2px(0.8f));
            }
        }
        int i2 = this.mWidth / 2;
        int i3 = this.DEFAULT_MAX_TEXT_SIZE;
        this.mStartMaxP = new PointF(i2 - i3, (this.mHeight / 2) - i3);
        int i4 = this.mWidth / 2;
        int i5 = this.DEFAULT_MAX_TEXT_SIZE;
        this.mEndMaxP = new PointF(i4 + i5, (this.mHeight / 2) + i5);
        for (int i6 = 0; i6 < 10; i6++) {
            for (int j2 = 0; j2 < 10; j2++) {
                this.mParticles[i6][j2] = new Particle(this.mStartMaxP.x + (((this.mEndMaxP.x - this.mStartMaxP.x) / 10.0f) * j2), this.mStartMaxP.y + (((this.mEndMaxP.y - this.mStartMaxP.y) / 10.0f) * i6), getTextWidth(this.mHostText + this.mParticleText, this.mParticleTextPaint) / 18.0f);
            }
        }
        float textWidth = (this.mWidth / 2) - (getTextWidth(this.mParticleText, this.mCirclePaint) / 2.0f);
        float textHeight = (this.mHeight / 2) - (getTextHeight(this.mParticleText, this.mCirclePaint) / 2.0f);
        float textWidth2 = (this.mWidth / 2) - (getTextWidth(this.mParticleText, this.mCirclePaint) / 2.0f);
        float textHeight2 = (this.mHeight / 2) + (getTextHeight(this.mParticleText, this.mCirclePaint) / 2.0f);
        int i7 = this.mParticleColor;
        Shader linearGradient = new LinearGradient(textWidth, textHeight, textWidth2, textHeight2, new int[]{i7, Color.argb(120, getR(i7), getG(this.mParticleColor), getB(this.mParticleColor))}, (float[]) null, Shader.TileMode.CLAMP);
        this.mCirclePaint.setShader(linearGradient);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mStatus == 1) {
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 10; j++) {
                    canvas.drawCircle(this.mParticles[i][j].x, this.mParticles[i][j].y, this.mParticles[i][j].radius, this.mCirclePaint);
                }
            }
        }
        int i2 = this.mStatus;
        if (i2 == 2) {
            String str = this.mHostText;
            canvas.drawText(str, this.mHostTextX, (this.mHeight / 2) + (getTextHeight(str, this.mHostBgPaint) / 2.0f), this.mHostBgPaint);
            canvas.drawRect(this.mHostTextX + this.mHostRectWidth, (this.mHeight / 2) - (getTextHeight(this.mHostText, this.mHostBgPaint) / 1.2f), this.mHostTextX + getTextWidth(this.mHostText, this.mHostTextPaint), (this.mHeight / 2) + (getTextHeight(this.mHostText, this.mHostBgPaint) / 1.2f), this.mHostTextPaint);
        }
        int i3 = this.mStatus;
        if (i3 == 1) {
            canvas.drawRoundRect(new RectF((this.mWidth / 2) - this.mSpreadWidth, this.mStartMinP.y, (this.mWidth / 2) + this.mSpreadWidth, this.mEndMinP.y), dip2px(2.0f), dip2px(2.0f), this.mHostBgPaint);
            String str2 = this.mParticleText;
            canvas.drawText(str2, (this.mWidth / 2) - (getTextWidth(str2, this.mParticleTextPaint) / 2.0f), this.mStartMinP.y + ((this.mEndMinP.y - this.mStartMinP.y) / 2.0f) + (getTextHeight(this.mParticleText, this.mParticleTextPaint) / 2.0f), this.mParticleTextPaint);
        } else if (i3 == 2) {
            canvas.drawRoundRect(new RectF(this.mParticleTextX - dip2px(4.0f), this.mStartMinP.y, this.mParticleTextX + getTextWidth(this.mParticleText, this.mParticleTextPaint) + dip2px(4.0f), this.mEndMinP.y), dip2px(2.0f), dip2px(2.0f), this.mHostBgPaint);
            canvas.drawText(this.mParticleText, this.mParticleTextX, this.mStartMinP.y + ((this.mEndMinP.y - this.mStartMinP.y) / 2.0f) + (getTextHeight(this.mParticleText, this.mParticleTextPaint) / 2.0f), this.mParticleTextPaint);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startParticleAnim() {
        this.mStatus = 1;
        Collection<Animator> animList = new ArrayList<>();
        ValueAnimator textAnim = ValueAnimator.ofInt(this.DEFAULT_MAX_TEXT_SIZE, this.mParticleTextSize);
        textAnim.setDuration((int) (this.mTextAnimTime * 0.8f));
        textAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: me.wangyuwei.particleview.ParticleView.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                int textSize = ((Integer) valueAnimator.getAnimatedValue()).intValue();
                ParticleView.this.mParticleTextPaint.setTextSize(textSize);
            }
        });
        animList.add(textAnim);
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                final int tempI = i;
                final int tempJ = j;
                ValueAnimator animator = ValueAnimator.ofObject(new LineEvaluator(), this.mParticles[i][j], this.mMinParticles[i][j]);
                int i2 = this.mTextAnimTime;
                animator.setDuration((((int) (i2 * 0.02f)) * i) + i2 + (((int) (i2 * 0.03f)) * j));
                animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: me.wangyuwei.particleview.ParticleView.2
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator animation) {
                        ParticleView.this.mParticles[tempI][tempJ] = (Particle) animation.getAnimatedValue();
                        if (tempI == 9 && tempJ == 9) {
                            ParticleView.this.invalidate();
                        }
                    }
                });
                animList.add(animator);
            }
        }
        AnimatorSet set = new AnimatorSet();
        set.playTogether(animList);
        set.start();
        set.addListener(new AnimListener() { // from class: me.wangyuwei.particleview.ParticleView.3
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                ParticleView.this.startSpreadAnim();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startSpreadAnim() {
        ValueAnimator animator = ValueAnimator.ofFloat(0.0f, (getTextWidth(this.mParticleText, this.mParticleTextPaint) / 2.0f) + dip2px(4.0f));
        animator.setDuration(this.mSpreadAnimTime);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: me.wangyuwei.particleview.ParticleView.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ParticleView.this.mSpreadWidth = ((Float) animation.getAnimatedValue()).floatValue();
                ParticleView.this.invalidate();
            }
        });
        animator.addListener(new AnimListener() { // from class: me.wangyuwei.particleview.ParticleView.5
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                ParticleView.this.startHostTextAnim();
            }
        });
        animator.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startHostTextAnim() {
        this.mStatus = 2;
        Collection<Animator> animList = new ArrayList<>();
        ValueAnimator particleTextXAnim = ValueAnimator.ofFloat(this.mStartMinP.x + dip2px(4.0f), ((this.mWidth / 2) - ((getTextWidth(this.mHostText, this.mHostTextPaint) + getTextWidth(this.mParticleText, this.mParticleTextPaint)) / 2.0f)) + getTextWidth(this.mHostText, this.mHostTextPaint));
        particleTextXAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: me.wangyuwei.particleview.ParticleView.6
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ParticleView.this.mParticleTextX = ((Float) animation.getAnimatedValue()).floatValue();
            }
        });
        animList.add(particleTextXAnim);
        ValueAnimator animator = ValueAnimator.ofFloat(0.0f, getTextWidth(this.mHostText, this.mHostTextPaint));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: me.wangyuwei.particleview.ParticleView.7
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ParticleView.this.mHostRectWidth = ((Float) animation.getAnimatedValue()).floatValue();
            }
        });
        animList.add(animator);
        ValueAnimator hostTextXAnim = ValueAnimator.ofFloat(this.mStartMinP.x, (this.mWidth / 2) - (((getTextWidth(this.mHostText, this.mHostTextPaint) + getTextWidth(this.mParticleText, this.mParticleTextPaint)) + dip2px(20.0f)) / 2.0f));
        hostTextXAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: me.wangyuwei.particleview.ParticleView.8
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ParticleView.this.mHostTextX = ((Float) animation.getAnimatedValue()).floatValue();
                ParticleView.this.invalidate();
            }
        });
        animList.add(hostTextXAnim);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(animList);
        set.setDuration(this.mHostTextAnimTime);
        set.addListener(new AnimListener() { // from class: me.wangyuwei.particleview.ParticleView.9
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                if (ParticleView.this.mParticleAnimListener != null) {
                    ParticleView.this.mParticleAnimListener.onAnimationEnd();
                }
            }
        });
        set.start();
    }

    public void startAnim() {
        post(new Runnable() { // from class: me.wangyuwei.particleview.ParticleView.10
            @Override // java.lang.Runnable
            public void run() {
                ParticleView.this.startParticleAnim();
            }
        });
    }

    private abstract class AnimListener implements Animator.AnimatorListener {
        private AnimListener() {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationStart(Animator animation) {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationCancel(Animator animation) {
        }

        @Override // android.animation.Animator.AnimatorListener
        public void onAnimationRepeat(Animator animation) {
        }
    }

    public void setOnParticleAnimListener(ParticleAnimListener particleAnimListener) {
        this.mParticleAnimListener = particleAnimListener;
    }

    private int dip2px(float dipValue) {
        float scale = getContext().getResources().getDisplayMetrics().density;
        return (int) ((dipValue * scale) + 0.5f);
    }

    private int sp2px(float spValue) {
        float fontScale = getContext().getResources().getDisplayMetrics().scaledDensity;
        return (int) ((spValue * fontScale) + 0.5f);
    }

    private float getTextHeight(String text, Paint paint) {
        Rect rect = new Rect();
        paint.getTextBounds(text, 0, text.length(), rect);
        return rect.height() / 1.1f;
    }

    private float getTextWidth(String text, Paint paint) {
        return paint.measureText(text);
    }

    private int getR(int color) {
        int r = (color >> 16) & 255;
        return r;
    }

    private int getG(int color) {
        int g = (color >> 8) & 255;
        return g;
    }

    private int getB(int color) {
        int b = color & 255;
        return b;
    }
}
