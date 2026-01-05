package en.openvem.standardv2.widget;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.viewpager.widget.ViewPager;

/* loaded from: classes3.dex */
public class BaseViewPager extends ViewPager {
    private int preX;

    public BaseViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.preX = 0;
    }

    public BaseViewPager(Context context) {
        super(context);
        this.preX = 0;
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) throws Resources.NotFoundException {
        boolean res = super.onInterceptTouchEvent(event);
        if (event.getAction() != 0 && Math.abs(event.getX() - this.preX) > 4.0f) {
            return true;
        }
        this.preX = (int) event.getX();
        return res;
    }
}
