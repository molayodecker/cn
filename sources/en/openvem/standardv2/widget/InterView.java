package en.openvem.standardv2.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import androidx.core.content.ContextCompat;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv3.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes3.dex */
public class InterView extends View {
    private boolean isAnimFinish;
    private float mAngleWhenAnim;
    private int mBackgroundColor;
    private int[] mBgColors;
    private int mCalibrationWidth;
    private float mCenterX;
    private float mCenterY;
    private int mCreditValue;
    private SimpleDateFormat mDateFormat;
    private String mHeaderText;
    private float mLength1;
    private float mLength2;
    private int mMax;
    private int mMin;
    private String mMsg;
    private int mPadding;
    private Paint mPaint;
    private Path mPath;
    private int mPortion;
    private int mProgressWidth;
    private int mRadius;
    private RectF mRectFCalibrationFArc;
    private RectF mRectFProgressArc;
    private RectF mRectFTextArc;
    private Rect mRectText;
    private int mSection;
    private int mSolidCreditValue;
    private int mSparkleWidth;
    private int mStartAngle;
    private int mSweepAngle;
    private String[] mTexts;

    public InterView(Context context) {
        this(context, null);
    }

    public InterView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public InterView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mMsg = "";
        this.mStartAngle = R2.attr.boxCornerRadiusTopEnd;
        this.mSweepAngle = 240;
        this.mMin = 0;
        this.mMax = 100;
        this.mSection = 10;
        this.mPortion = 2;
        this.mHeaderText = "宽带测试";
        this.mCreditValue = R2.attr.perpendicularPath_percent;
        this.mSolidCreditValue = R2.attr.perpendicularPath_percent;
        this.isAnimFinish = true;
        init();
    }

    private void init() {
        this.mSparkleWidth = dp2px(20);
        this.mProgressWidth = dp2px(6);
        this.mCalibrationWidth = dp2px(20);
        Paint paint = new Paint();
        this.mPaint = paint;
        paint.setAntiAlias(true);
        this.mPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mRectFProgressArc = new RectF();
        this.mRectFCalibrationFArc = new RectF();
        this.mRectFTextArc = new RectF();
        this.mPath = new Path();
        this.mRectText = new Rect();
        this.mTexts = new String[]{ConfigUtil.WX_FACE_YONG_UNKNOW, "10", "20", "30", "40", "50", "60", "70", "80", "90", "100"};
        int[] iArr = {ContextCompat.getColor(getContext(), R.color.red), ContextCompat.getColor(getContext(), R.color.orange), ContextCompat.getColor(getContext(), R.color.yellow), ContextCompat.getColor(getContext(), R.color.green), ContextCompat.getColor(getContext(), R.color.blue)};
        this.mBgColors = iArr;
        this.mBackgroundColor = iArr[0];
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int iMax = Math.max(Math.max(getPaddingLeft(), getPaddingTop()), Math.max(getPaddingRight(), getPaddingBottom()));
        this.mPadding = iMax;
        setPadding(iMax, iMax, iMax, iMax);
        float fDp2px = this.mPadding + (this.mSparkleWidth / 2.0f) + dp2px(8);
        this.mLength1 = fDp2px;
        this.mLength2 = fDp2px + this.mCalibrationWidth + dp2px(1) + dp2px(5);
        int width = resolveSize(dp2px(R2.attr.collapseIcon), widthMeasureSpec);
        this.mRadius = (width - (this.mPadding * 2)) / 2;
        setMeasuredDimension(width, width - dp2px(30));
        float measuredWidth = getMeasuredWidth() / 2.0f;
        this.mCenterY = measuredWidth;
        this.mCenterX = measuredWidth;
        RectF rectF = this.mRectFProgressArc;
        int i = this.mPadding;
        int i2 = this.mSparkleWidth;
        rectF.set(i + (i2 / 2.0f), i + (i2 / 2.0f), (getMeasuredWidth() - this.mPadding) - (this.mSparkleWidth / 2.0f), (getMeasuredWidth() - this.mPadding) - (this.mSparkleWidth / 2.0f));
        RectF rectF2 = this.mRectFCalibrationFArc;
        float f = this.mLength1;
        int i3 = this.mCalibrationWidth;
        rectF2.set((i3 / 2.0f) + f, f + (i3 / 2.0f), (getMeasuredWidth() - this.mLength1) - (this.mCalibrationWidth / 2.0f), (getMeasuredWidth() - this.mLength1) - (this.mCalibrationWidth / 2.0f));
        this.mPaint.setTextSize(sp2px(20));
        this.mPaint.getTextBounds(ConfigUtil.WX_FACE_YONG_UNKNOW, 0, ConfigUtil.WX_FACE_YONG_UNKNOW.length(), this.mRectText);
        this.mRectFTextArc.set(this.mLength2 + this.mRectText.height(), this.mLength2 + this.mRectText.height(), (getMeasuredWidth() - this.mLength2) - this.mRectText.height(), (getMeasuredWidth() - this.mLength2) - this.mRectText.height());
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(this.mBackgroundColor);
        this.mPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setStrokeWidth(this.mProgressWidth);
        this.mPaint.setAlpha(80);
        int i = 2;
        canvas.drawArc(this.mRectFProgressArc, this.mStartAngle + 1, this.mSweepAngle - 2, false, this.mPaint);
        this.mPaint.setAlpha(255);
        int i2 = 0;
        if (this.isAnimFinish) {
            this.mPaint.setShader(generateSweepGradient());
            canvas.drawArc(this.mRectFProgressArc, this.mStartAngle + 1, calculateRelativeAngleWithValue(this.mCreditValue) - 2.0f, false, this.mPaint);
            float[] point = getCoordinatePoint(this.mRadius - (this.mSparkleWidth / 2.0f), this.mStartAngle + calculateRelativeAngleWithValue(this.mCreditValue));
            this.mPaint.setStyle(Paint.Style.FILL);
            this.mPaint.setShader(generateRadialGradient(point[0], point[1]));
            canvas.drawCircle(point[0], point[1], this.mSparkleWidth / 2.0f, this.mPaint);
        } else {
            this.mPaint.setShader(generateSweepGradient());
            canvas.drawArc(this.mRectFProgressArc, r1 + 1, (this.mAngleWhenAnim - this.mStartAngle) - 2.0f, false, this.mPaint);
            float[] point2 = getCoordinatePoint(this.mRadius - (this.mSparkleWidth / 2.0f), this.mAngleWhenAnim);
            this.mPaint.setStyle(Paint.Style.FILL);
            this.mPaint.setShader(generateRadialGradient(point2[0], point2[1]));
            canvas.drawCircle(point2[0], point2[1], this.mSparkleWidth / 2.0f, this.mPaint);
        }
        this.mPaint.setShader(null);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setColor(-1);
        this.mPaint.setAlpha(80);
        this.mPaint.setStrokeCap(Paint.Cap.SQUARE);
        this.mPaint.setStrokeWidth(this.mCalibrationWidth);
        canvas.drawArc(this.mRectFCalibrationFArc, this.mStartAngle + 3, this.mSweepAngle - 6, false, this.mPaint);
        this.mPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mPaint.setStrokeWidth(dp2px(4));
        this.mPaint.setAlpha(120);
        float x0 = this.mCenterX;
        float y0 = this.mPadding + this.mLength1 + dp2px(1);
        float x1 = this.mCenterX;
        float y1 = y0 + this.mCalibrationWidth;
        canvas.save();
        canvas.drawLine(x0, y0, x1, y1, this.mPaint);
        float degree = this.mSweepAngle / this.mSection;
        int i3 = 0;
        while (i3 < this.mSection / 2) {
            canvas.rotate(-degree, this.mCenterX, this.mCenterY);
            canvas.drawLine(x0, y0, x1, y1, this.mPaint);
            i3++;
            degree = degree;
        }
        float degree2 = degree;
        canvas.restore();
        canvas.save();
        for (int i4 = 0; i4 < this.mSection / 2; i4++) {
            canvas.rotate(degree2, this.mCenterX, this.mCenterY);
            canvas.drawLine(x0, y0, x1, y1, this.mPaint);
        }
        canvas.restore();
        this.mPaint.setStrokeWidth(dp2px(2));
        this.mPaint.setAlpha(80);
        float x2 = this.mCenterX;
        float y2 = (this.mCalibrationWidth + y0) - dp2px(2);
        canvas.save();
        canvas.drawLine(x0, y0, x2, y2, this.mPaint);
        float degree3 = this.mSweepAngle / (this.mSection * this.mPortion);
        for (int i5 = 0; i5 < (this.mSection * this.mPortion) / 2; i5++) {
            canvas.rotate(-degree3, this.mCenterX, this.mCenterY);
            canvas.drawLine(x0, y0, x2, y2, this.mPaint);
        }
        canvas.restore();
        canvas.save();
        for (int i6 = 0; i6 < (this.mSection * this.mPortion) / 2; i6++) {
            canvas.rotate(degree3, this.mCenterX, this.mCenterY);
            canvas.drawLine(x0, y0, x2, y2, this.mPaint);
        }
        canvas.restore();
        this.mPaint.setTextSize(sp2px(20));
        this.mPaint.setTextAlign(Paint.Align.LEFT);
        this.mPaint.setStyle(Paint.Style.FILL);
        this.mPaint.setAlpha(R2.attr.buttonBarStyle);
        int i7 = 0;
        while (true) {
            String[] strArr = this.mTexts;
            if (i7 < strArr.length) {
                this.mPaint.getTextBounds(strArr[i7], i2, strArr[i7].length(), this.mRectText);
                double dWidth = (this.mRectText.width() * 180) / i;
                double dHeight = (this.mRadius - this.mLength2) - this.mRectText.height();
                Double.isNaN(dHeight);
                Double.isNaN(dWidth);
                float f = (float) (dWidth / (dHeight * 3.141592653589793d));
                this.mPath.reset();
                Path path = this.mPath;
                RectF rectF = this.mRectFTextArc;
                int i8 = this.mStartAngle;
                path.addArc(rectF, (i8 + ((r5 / this.mSection) * i7)) - f, this.mSweepAngle);
                canvas.drawTextOnPath(this.mTexts[i7], this.mPath, 0.0f, 0.0f, this.mPaint);
                i7++;
                degree3 = degree3;
                i = 2;
                i2 = 0;
            } else {
                this.mPaint.setAlpha(255);
                this.mPaint.setTextSize(sp2px(50));
                this.mPaint.setTextAlign(Paint.Align.CENTER);
                String value = String.valueOf(this.mSolidCreditValue);
                canvas.drawText(value, this.mCenterX, this.mCenterY + dp2px(30), this.mPaint);
                this.mPaint.setAlpha(R2.attr.buttonBarStyle);
                this.mPaint.setTextSize(sp2px(24));
                canvas.drawText(this.mHeaderText, this.mCenterX, this.mCenterY - dp2px(20), this.mPaint);
                this.mPaint.setAlpha(255);
                this.mPaint.setTextSize(sp2px(40));
                canvas.drawText(calculateCreditDescription(), this.mCenterX, this.mCenterY + dp2px(75), this.mPaint);
                this.mPaint.setAlpha(R2.attr.buttonBarStyle);
                this.mPaint.setTextSize(sp2px(20));
                canvas.drawText(getFormatTimeStr(), this.mCenterX, this.mCenterY + dp2px(120), this.mPaint);
                return;
            }
        }
    }

    private int dp2px(int dp) {
        return (int) TypedValue.applyDimension(1, dp, Resources.getSystem().getDisplayMetrics());
    }

    private int sp2px(int sp) {
        return (int) TypedValue.applyDimension(2, sp, Resources.getSystem().getDisplayMetrics());
    }

    private SweepGradient generateSweepGradient() {
        SweepGradient sweepGradient = new SweepGradient(this.mCenterX, this.mCenterY, new int[]{Color.argb(0, 255, 255, 255), Color.argb(200, 255, 255, 255)}, new float[]{0.0f, calculateRelativeAngleWithValue(this.mCreditValue) / 360.0f});
        Matrix matrix = new Matrix();
        matrix.setRotate(this.mStartAngle - 1, this.mCenterX, this.mCenterY);
        sweepGradient.setLocalMatrix(matrix);
        return sweepGradient;
    }

    private RadialGradient generateRadialGradient(float x, float y) {
        return new RadialGradient(x, y, this.mSparkleWidth / 2.0f, new int[]{Color.argb(255, 255, 255, 255), Color.argb(80, 255, 255, 255)}, new float[]{0.4f, 1.0f}, Shader.TileMode.CLAMP);
    }

    private float[] getCoordinatePoint(float radius, float angle) {
        float[] point = new float[2];
        double arcAngle = Math.toRadians(angle);
        if (angle < 90.0f) {
            double d = this.mCenterX;
            double dCos = Math.cos(arcAngle);
            double d2 = radius;
            Double.isNaN(d2);
            Double.isNaN(d);
            point[0] = (float) (d + (dCos * d2));
            double d3 = this.mCenterY;
            double dSin = Math.sin(arcAngle);
            double d4 = radius;
            Double.isNaN(d4);
            Double.isNaN(d3);
            point[1] = (float) (d3 + (dSin * d4));
        } else if (angle == 90.0f) {
            point[0] = this.mCenterX;
            point[1] = this.mCenterY + radius;
        } else if (angle > 90.0f && angle < 180.0f) {
            double d5 = 180.0f - angle;
            Double.isNaN(d5);
            double arcAngle2 = (d5 * 3.141592653589793d) / 180.0d;
            double d6 = this.mCenterX;
            double dCos2 = Math.cos(arcAngle2);
            double d7 = radius;
            Double.isNaN(d7);
            Double.isNaN(d6);
            point[0] = (float) (d6 - (dCos2 * d7));
            double d8 = this.mCenterY;
            double dSin2 = Math.sin(arcAngle2);
            double d9 = radius;
            Double.isNaN(d9);
            Double.isNaN(d8);
            point[1] = (float) (d8 + (dSin2 * d9));
        } else if (angle == 180.0f) {
            point[0] = this.mCenterX - radius;
            point[1] = this.mCenterY;
        } else if (angle > 180.0f && angle < 270.0f) {
            double d10 = angle - 180.0f;
            Double.isNaN(d10);
            double arcAngle3 = (d10 * 3.141592653589793d) / 180.0d;
            double d11 = this.mCenterX;
            double dCos3 = Math.cos(arcAngle3);
            double d12 = radius;
            Double.isNaN(d12);
            Double.isNaN(d11);
            point[0] = (float) (d11 - (dCos3 * d12));
            double d13 = this.mCenterY;
            double dSin3 = Math.sin(arcAngle3);
            double d14 = radius;
            Double.isNaN(d14);
            Double.isNaN(d13);
            point[1] = (float) (d13 - (dSin3 * d14));
        } else if (angle == 270.0f) {
            point[0] = this.mCenterX;
            point[1] = this.mCenterY - radius;
        } else {
            double d15 = 360.0f - angle;
            Double.isNaN(d15);
            double arcAngle4 = (d15 * 3.141592653589793d) / 180.0d;
            double d16 = this.mCenterX;
            double dCos4 = Math.cos(arcAngle4);
            double d17 = radius;
            Double.isNaN(d17);
            Double.isNaN(d16);
            point[0] = (float) (d16 + (dCos4 * d17));
            double d18 = this.mCenterY;
            double dSin4 = Math.sin(arcAngle4);
            double d19 = radius;
            Double.isNaN(d19);
            Double.isNaN(d18);
            point[1] = (float) (d18 - (dSin4 * d19));
        }
        return point;
    }

    private float calculateRelativeAngleWithValue(int value) {
        float degreePerSection = (this.mSweepAngle * 1.0f) / this.mSection;
        return (degreePerSection / 10.0f) * value;
    }

    private String calculateCreditDescription() {
        return "网速" + this.mMsg;
    }

    private String getFormatTimeStr() {
        if (this.mDateFormat == null) {
            this.mDateFormat = new SimpleDateFormat("yyyy.MM.dd", Locale.CHINA);
        }
        return String.format("评估时间:%s", this.mDateFormat.format(new Date()));
    }

    public int getCreditValue() {
        return this.mCreditValue;
    }

    public void setCreditValue(int creditValue) {
        if (this.mSolidCreditValue == creditValue || creditValue < this.mMin || creditValue > this.mMax) {
            return;
        }
        this.mSolidCreditValue = creditValue;
        this.mCreditValue = creditValue;
        postInvalidate();
    }

    public void setCreditValueWithAnim(int creditValue, String msg) {
        if (creditValue >= this.mMin && creditValue <= this.mMax) {
            if (!this.isAnimFinish) {
                return;
            }
            this.mSolidCreditValue = creditValue;
            this.mMsg = msg;
            ValueAnimator creditValueAnimator = ValueAnimator.ofInt(0, creditValue);
            creditValueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: en.openvem.standardv2.widget.InterView.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    InterView.this.mCreditValue = ((Integer) animation.getAnimatedValue()).intValue();
                    InterView.this.postInvalidate();
                }
            });
            float degree = calculateRelativeAngleWithValue(this.mSolidCreditValue);
            int i = this.mStartAngle;
            ValueAnimator degreeValueAnimator = ValueAnimator.ofFloat(i, i + degree);
            degreeValueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: en.openvem.standardv2.widget.InterView.2
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    InterView.this.mAngleWhenAnim = ((Float) animation.getAnimatedValue()).floatValue();
                }
            });
            int[] iArr = this.mBgColors;
            ObjectAnimator colorAnimator = ObjectAnimator.ofInt(this, "mBackgroundColor", iArr[0], iArr[0]);
            long delay = 1000;
            int i2 = this.mSolidCreditValue;
            if (i2 > 80) {
                int[] iArr2 = this.mBgColors;
                colorAnimator.setIntValues(iArr2[0], iArr2[1], iArr2[2], iArr2[3], iArr2[4]);
                delay = 3000;
            } else if (i2 > 60) {
                int[] iArr3 = this.mBgColors;
                colorAnimator.setIntValues(iArr3[0], iArr3[1], iArr3[2], iArr3[3]);
                delay = 2500;
            } else if (i2 > 40) {
                int[] iArr4 = this.mBgColors;
                colorAnimator.setIntValues(iArr4[0], iArr4[1], iArr4[2]);
                delay = 2000;
            } else if (i2 > 20) {
                int[] iArr5 = this.mBgColors;
                colorAnimator.setIntValues(iArr5[0], iArr5[1]);
                delay = 1500;
            }
            colorAnimator.setEvaluator(new ArgbEvaluator());
            colorAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: en.openvem.standardv2.widget.InterView.3
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    InterView.this.mBackgroundColor = ((Integer) animation.getAnimatedValue()).intValue();
                }
            });
            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.setDuration(delay).playTogether(creditValueAnimator, degreeValueAnimator, colorAnimator);
            animatorSet.addListener(new AnimatorListenerAdapter() { // from class: en.openvem.standardv2.widget.InterView.4
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                    super.onAnimationStart(animation);
                    InterView.this.isAnimFinish = false;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    InterView.this.isAnimFinish = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animation) {
                    super.onAnimationCancel(animation);
                    InterView.this.isAnimFinish = true;
                }
            });
            animatorSet.start();
        }
    }
}
