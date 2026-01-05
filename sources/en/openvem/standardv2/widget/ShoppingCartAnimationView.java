package en.openvem.standardv2.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ShoppingCartAnimationView extends PercentTextView implements ValueAnimator.AnimatorUpdateListener {
    public static final int VIEW_SIZE = 20;
    private String TAG;
    protected Bitmap bitmap;
    protected Point endPosition;
    protected Context mContext;
    protected Paint mPaint4Circle;
    protected int radius;
    protected Point startPosition;

    public ShoppingCartAnimationView(Context context) {
        this(context, null);
    }

    public ShoppingCartAnimationView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ShoppingCartAnimationView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.mContext = context;
        Paint paint = new Paint();
        this.mPaint4Circle = paint;
        paint.setColor(getResources().getColor(R.color.background));
        this.mPaint4Circle.setAntiAlias(true);
        setGravity(17);
        setText(ConfigUtil.WX_FACE_YONG);
        setTextColor(-1);
        setTextSize(getResources().getDimension(R.dimen.p6));
    }

    public void setStartPosition(Point startPosition) {
        startPosition.y -= 10;
        this.startPosition = startPosition;
    }

    public void setEndPosition(Point endPosition) {
        this.endPosition = endPosition;
    }

    @Override // androidx.appcompat.widget.AppCompatTextView, android.widget.TextView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int PX4SIZE = (int) convertDpToPixel(20.0f, this.mContext);
        setMeasuredDimension(PX4SIZE, PX4SIZE);
        this.radius = PX4SIZE / 2;
    }

    @Override // android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        int w = canvas.getWidth();
        int h = canvas.getHeight();
        Log.e(this.TAG, w + "h:" + h);
        canvas.drawCircle((float) (getMeasuredWidth() / 2), (float) (getMeasuredHeight() / 2), (float) this.radius, this.mPaint4Circle);
        super.onDraw(canvas);
    }

    public void startBeizerAnimation() {
        Point point = this.startPosition;
        if (point == null || this.endPosition == null) {
            return;
        }
        int pointX = (point.x + this.endPosition.x) / 2;
        int pointY = (int) (this.startPosition.y - convertDpToPixel(100.0f, this.mContext));
        Point controllPoint = new Point(pointX, pointY);
        BezierEvaluator bezierEvaluator = new BezierEvaluator(controllPoint);
        ValueAnimator anim = ValueAnimator.ofObject(bezierEvaluator, this.startPosition, this.endPosition);
        anim.addUpdateListener(this);
        anim.setDuration(1000L);
        anim.addListener(new AnimatorListenerAdapter() { // from class: en.openvem.standardv2.widget.ShoppingCartAnimationView.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                ViewGroup viewGroup = (ViewGroup) ShoppingCartAnimationView.this.getParent();
                viewGroup.removeView(ShoppingCartAnimationView.this);
            }
        });
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.start();
    }

    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
    public void onAnimationUpdate(ValueAnimator animation) {
        Point point = (Point) animation.getAnimatedValue();
        setX(point.x);
        setY(point.y);
        invalidate();
    }

    public class BezierEvaluator implements TypeEvaluator<Point> {
        private Point controllPoint;

        public BezierEvaluator(Point controllPoint) {
            this.controllPoint = controllPoint;
        }

        @Override // android.animation.TypeEvaluator
        public Point evaluate(float t, Point startValue, Point endValue) {
            int x = (int) (((1.0f - t) * (1.0f - t) * startValue.x) + (t * 2.0f * (1.0f - t) * this.controllPoint.x) + (t * t * endValue.x));
            int y = (int) (((1.0f - t) * (1.0f - t) * startValue.y) + (2.0f * t * (1.0f - t) * this.controllPoint.y) + (t * t * endValue.y));
            return new Point(x, y);
        }
    }

    public static float convertDpToPixel(float dp, Context context) {
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        float px = (metrics.densityDpi / 160.0f) * dp;
        return px;
    }
}
