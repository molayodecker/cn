package en.openvem.standardv2.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.ImageView;
import androidx.appcompat.widget.AppCompatImageView;
import en.openvem.standardv2.R;

/* loaded from: classes3.dex */
public class SWImageView extends AppCompatImageView {
    private static final int BODER_RADIUS_DEFAULT = 10;
    private static final int BORDER_COLOR = -16777216;
    private static final int BORDER_WIDTH = 0;
    private static final String STATE_BORDER_COLOR = "state_border_color";
    private static final String STATE_BORDER_RADIUS = "state_border_radius";
    private static final String STATE_BORDER_WIDTH = "state_border_width";
    private static final String STATE_INSTANCE = "state_instance";
    private static final String STATE_TYPE = "state_type";
    private static final int TYPE_CIRCLE = 0;
    private static final int TYPE_NORMAL = -1;
    private static final int TYPE_ROUND = 1;
    private BitmapShader bitmapShader;
    private Paint boder_paint;
    private int borderRadius;
    private int border_color;
    private int border_width;
    private Matrix matrix;
    private Paint paint;
    private int radius;
    private RectF rectF;
    private int type;
    private int width;

    public SWImageView(Context context) {
        super(context);
    }

    public SWImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        inital(context, attrs);
    }

    private void inital(Context context, AttributeSet attrs) {
        this.matrix = new Matrix();
        this.paint = new Paint();
        this.boder_paint = new Paint();
        TypedArray array = context.obtainStyledAttributes(attrs, R.styleable.SWImageView);
        this.borderRadius = dp2px(array.getDimension(1, 10.0f));
        this.type = array.getInt(3, -1);
        this.border_width = dp2px(array.getDimension(2, 0.0f));
        this.border_color = array.getInt(0, -16777216);
        array.recycle();
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (this.type == 0) {
            int iMin = Math.min(getMeasuredWidth(), getMeasuredHeight());
            this.width = iMin;
            this.radius = (iMin / 2) - (this.border_width / 2);
            setMeasuredDimension(iMin, iMin);
            return;
        }
        int iMin2 = Math.min(getMeasuredWidth(), getMeasuredHeight());
        this.width = iMin2;
        setMeasuredDimension(iMin2, iMin2);
    }

    private void setBitmapShader() {
        Bitmap bitmap;
        float scale;
        Matrix matrix;
        float scale2;
        Drawable drawable = getDrawable();
        if (drawable != null && (bitmap = ((BitmapDrawable) drawable).getBitmap()) != null) {
            this.bitmapShader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            int viewwidth = getWidth();
            int viewheight = getHeight();
            int drawablewidth = bitmap.getWidth();
            int drawableheight = bitmap.getHeight();
            float dx = 0.0f;
            float dy = 0.0f;
            boolean fits = (drawablewidth < 0 || viewwidth == drawablewidth) && (drawableheight < 0 || viewheight == drawableheight);
            int i = this.type;
            if (i != 0) {
                if (i == 1) {
                    scale = Math.max((viewwidth * 1.0f) / drawablewidth, (viewheight * 1.0f) / drawableheight);
                } else {
                    return;
                }
            } else {
                int size = Math.min(drawablewidth, drawableheight);
                scale = (this.width * 1.0f) / size;
            }
            if (drawablewidth <= 0 || drawableheight <= 0) {
                drawable.setBounds(0, 0, viewwidth, viewheight);
                this.matrix = null;
                if (ImageView.ScaleType.FIT_XY == getScaleType() && (matrix = this.matrix) != null) {
                    float scale1 = (viewwidth * 1.0f) / drawablewidth;
                    float scale22 = (viewheight * 1.0f) / drawableheight;
                    matrix.setScale(scale1, scale22);
                }
                this.bitmapShader.setLocalMatrix(this.matrix);
                this.paint.setShader(this.bitmapShader);
            }
            drawable.setBounds(0, 0, drawablewidth, drawableheight);
            if (ImageView.ScaleType.MATRIX == getScaleType()) {
                if (this.matrix.isIdentity()) {
                    this.matrix = null;
                }
            } else if (fits) {
                this.matrix = null;
            } else if (ImageView.ScaleType.CENTER == getScaleType()) {
                this.matrix.setTranslate(Math.round((viewwidth - drawablewidth) * 0.5f), Math.round((viewheight - drawableheight) * 0.5f));
            } else if (ImageView.ScaleType.CENTER_CROP == getScaleType()) {
                if (drawablewidth * viewheight > viewwidth * drawableheight) {
                    dx = (viewwidth - (drawablewidth * scale)) * 0.5f;
                } else {
                    dy = (viewheight - (drawableheight * scale)) * 0.5f;
                }
                this.matrix.setScale(scale, scale);
                this.matrix.postTranslate((int) (dx + 0.5f), (int) (0.5f + dy));
            } else if (ImageView.ScaleType.CENTER_INSIDE == getScaleType()) {
                if (drawablewidth <= viewwidth && drawableheight <= viewheight) {
                    scale2 = 1.0f;
                } else {
                    float scale3 = viewwidth;
                    scale2 = Math.min(scale3 / drawablewidth, viewheight / drawableheight);
                }
                float dx2 = Math.round((viewwidth - (drawablewidth * scale2)) * 0.5f);
                float dy2 = Math.round((viewheight - (drawableheight * scale2)) * 0.5f);
                this.matrix.setScale(scale2, scale2);
                this.matrix.postTranslate(dx2, dy2);
            } else {
                if (drawablewidth * viewheight > viewwidth * drawableheight) {
                    dx = (viewwidth - (drawablewidth * scale)) * 0.5f;
                } else {
                    dy = (viewheight - (drawableheight * scale)) * 0.5f;
                }
                this.matrix.setScale(scale, scale);
                this.matrix.postTranslate((int) (dx + 0.5f), (int) (0.5f + dy));
            }
            if (ImageView.ScaleType.FIT_XY == getScaleType()) {
                float scale12 = (viewwidth * 1.0f) / drawablewidth;
                float scale222 = (viewheight * 1.0f) / drawableheight;
                matrix.setScale(scale12, scale222);
            }
            this.bitmapShader.setLocalMatrix(this.matrix);
            this.paint.setShader(this.bitmapShader);
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        if (getDrawable() == null) {
            return;
        }
        this.paint.setAntiAlias(true);
        this.boder_paint.setAntiAlias(true);
        this.boder_paint.setStyle(Paint.Style.STROKE);
        this.boder_paint.setColor(this.border_color);
        this.boder_paint.setStrokeWidth(this.border_width);
        setBitmapShader();
        int i = this.type;
        if (i == 1) {
            RectF rectF = this.rectF;
            int i2 = this.borderRadius;
            canvas.drawRoundRect(rectF, i2, i2, this.paint);
            if (this.border_width > 0) {
                RectF rectF2 = this.rectF;
                int i3 = this.borderRadius;
                canvas.drawRoundRect(rectF2, i3, i3, this.boder_paint);
                return;
            }
            return;
        }
        if (i == 0) {
            int i4 = this.radius;
            canvas.drawCircle(i4, i4, i4, this.paint);
            if (this.border_width > 0) {
                int i5 = this.radius;
                canvas.drawCircle(i5, i5, i5 - (r0 / 2), this.boder_paint);
                return;
            }
            return;
        }
        getDrawable().draw(canvas);
    }

    public void setBorder_width(int border_width) {
        int px = dp2px(border_width);
        if (this.border_width != px) {
            this.border_width = px;
            invalidate();
        }
    }

    public void setBorder_color(int border_color) {
        if (this.border_color == border_color) {
            return;
        }
        this.border_color = border_color;
        this.boder_paint.setColor(border_color);
        invalidate();
    }

    public void setBorderRadius(int borderRadius) {
        int px = dp2px(borderRadius);
        if (this.borderRadius != px) {
            this.borderRadius = px;
            invalidate();
        }
    }

    public void setType(int type) {
        if (this.type != type) {
            this.type = type;
            if (type != 1 && type != 0) {
                this.type = -1;
            }
            requestLayout();
        }
    }

    public int dp2px(float dp) {
        return (int) TypedValue.applyDimension(1, dp, getResources().getDisplayMetrics());
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (this.type == 1) {
            int i = this.border_width;
            this.rectF = new RectF(i / 2, i / 2, getWidth() - (this.border_width / 2), getHeight() - (this.border_width / 2));
        }
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable(STATE_INSTANCE, super.onSaveInstanceState());
        bundle.putInt(STATE_TYPE, this.type);
        bundle.putInt(STATE_BORDER_RADIUS, this.borderRadius);
        bundle.putInt(STATE_BORDER_WIDTH, this.border_width);
        bundle.putInt(STATE_BORDER_COLOR, this.border_color);
        return bundle;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable state) {
        if (state instanceof Bundle) {
            Bundle bundle = (Bundle) state;
            super.onRestoreInstanceState(((Bundle) state).getParcelable(STATE_INSTANCE));
            this.type = bundle.getInt(STATE_TYPE);
            this.borderRadius = bundle.getInt(STATE_BORDER_RADIUS);
            this.border_width = bundle.getInt(STATE_BORDER_WIDTH);
            this.border_color = bundle.getInt(STATE_BORDER_COLOR);
            return;
        }
        super.onRestoreInstanceState(state);
    }
}
