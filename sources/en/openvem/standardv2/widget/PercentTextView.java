package en.openvem.standardv2.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.WindowManager;
import androidx.appcompat.widget.AppCompatTextView;
import en.openvem.standardv2.R;
import en.openvem.standardv2.R2;

/* loaded from: classes3.dex */
public class PercentTextView extends AppCompatTextView {
    private static final String TAG = PercentTextView.class.getSimpleName();
    private static int baseScreenHeight = R2.attr.passwordToggleEnabled;
    private float mTextSizePercent;

    public PercentTextView(Context context) {
        super(context);
        this.mTextSizePercent = 1.0f;
        setDefaultPercent(context);
        setTextSize(getTextSize());
    }

    public PercentTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mTextSizePercent = 1.0f;
        getAttrs(context, attrs);
        setDefaultPercent(context);
        setTextSize(getTextSize());
    }

    public PercentTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mTextSizePercent = 1.0f;
        getAttrs(context, attrs);
        setDefaultPercent(context);
        setTextSize(getTextSize());
    }

    @Override // androidx.appcompat.widget.AppCompatTextView, android.widget.TextView
    public void setTextSize(int unit, float size) {
        super.setTextSize(unit, (int) (this.mTextSizePercent * size));
    }

    @Override // android.widget.TextView
    public void setPaintFlags(int flags) {
        super.setPaintFlags(flags);
    }

    @Override // android.widget.TextView
    public void setTextSize(float size) {
        setTextSize(0, size);
    }

    public float getTextSizePercent() {
        return this.mTextSizePercent;
    }

    public void setTextSizePercent(int unit, float textSizePercent) {
        this.mTextSizePercent = textSizePercent;
        setTextSize(unit, getTextSize());
    }

    public void setTextSizePercent(float textSizePercent) {
        this.mTextSizePercent = textSizePercent;
        setTextSize(0, getTextSize());
    }

    private void getAttrs(Context context, AttributeSet attrs) {
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.PercentTextView);
        baseScreenHeight = ta.getInt(0, baseScreenHeight);
        ta.recycle();
    }

    public static int getScreenHeight(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService("window");
        int height = wm.getDefaultDisplay().getHeight();
        return height;
    }

    private void setDefaultPercent(Context context) {
        float screenHeight = getScreenHeight(context);
        this.mTextSizePercent = screenHeight / baseScreenHeight;
    }
}
