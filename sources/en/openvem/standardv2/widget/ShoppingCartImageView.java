package en.openvem.standardv2.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Point;
import android.net.Uri;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ShoppingCartImageView extends SimpleDraweeView implements ValueAnimator.AnimatorUpdateListener {
    public static final int VIEW_SIZE = 40;
    private String TAG;
    protected Point endPosition;
    protected Context mContext;
    protected int radius;
    protected Point startPosition;
    protected Uri uri;
    private View view;

    public ShoppingCartImageView(Context context) {
        this(context, null, null);
    }

    public ShoppingCartImageView(Context context, Uri uri, View view) {
        this(context, null, uri, view);
    }

    public ShoppingCartImageView(Context context, AttributeSet attrs, Uri uri, View view) {
        this(context, attrs, 0, uri, view);
    }

    public ShoppingCartImageView(Context context, AttributeSet attrs, int defStyleAttr, Uri uri, View view) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.mContext = context;
        this.uri = uri;
        this.view = view;
    }

    public void setStartPosition(Point startPosition) {
        startPosition.y -= 10;
        this.startPosition = startPosition;
    }

    public void setEndPosition(Point endPosition) {
        this.endPosition = endPosition;
    }

    @Override // com.facebook.drawee.view.DraweeView, android.widget.ImageView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int PX4SIZE = (int) convertDpToPixel(40.0f, this.mContext);
        setMeasuredDimension(PX4SIZE, PX4SIZE);
        this.radius = PX4SIZE / 2;
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        setImageURI(this.uri);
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
        anim.addListener(new AnimatorListenerAdapter() { // from class: en.openvem.standardv2.widget.ShoppingCartImageView.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) throws Resources.NotFoundException {
                super.onAnimationEnd(animation);
                ViewGroup viewGroup = (ViewGroup) ShoppingCartImageView.this.getParent();
                viewGroup.removeView(ShoppingCartImageView.this);
                Animation scaleAnim = AnimationUtils.loadAnimation(ShoppingCartImageView.this.mContext, R.anim.shop_scale);
                ShoppingCartImageView.this.view.startAnimation(scaleAnim);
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
