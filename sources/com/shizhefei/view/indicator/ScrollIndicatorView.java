package com.shizhefei.view.indicator;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.slidebar.ScrollBar;

/* loaded from: classes2.dex */
public class ScrollIndicatorView extends HorizontalScrollView implements Indicator {
    private Drawable customShadowDrawable;
    private Indicator.DataSetObserver dataSetObserver;
    private Paint defaultShadowPaint;
    private SFixedIndicatorView fixedIndicatorView;
    private boolean isPinnedTabView;
    private boolean mActionDownHappened;
    private Runnable mTabSelector;
    private Drawable pinnedTabBgDrawable;
    private View pinnedTabView;
    private float positionOffset;
    private final ProxyOnItemSelectListener proxyOnItemSelectListener;
    private int shadowWidth;
    private int state;
    private int unScrollPosition;

    public ScrollIndicatorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.isPinnedTabView = false;
        this.defaultShadowPaint = null;
        this.state = 0;
        this.dataSetObserver = new Indicator.DataSetObserver() { // from class: com.shizhefei.view.indicator.ScrollIndicatorView.1
            @Override // com.shizhefei.view.indicator.Indicator.DataSetObserver
            public void onChange() {
                if (ScrollIndicatorView.this.mTabSelector != null) {
                    ScrollIndicatorView scrollIndicatorView = ScrollIndicatorView.this;
                    scrollIndicatorView.removeCallbacks(scrollIndicatorView.mTabSelector);
                }
                ScrollIndicatorView.this.positionOffset = 0.0f;
                ScrollIndicatorView scrollIndicatorView2 = ScrollIndicatorView.this;
                scrollIndicatorView2.setCurrentItem(scrollIndicatorView2.fixedIndicatorView.getCurrentItem(), false);
                if (ScrollIndicatorView.this.isPinnedTabView && ScrollIndicatorView.this.fixedIndicatorView.getChildCount() > 0) {
                    ScrollIndicatorView scrollIndicatorView3 = ScrollIndicatorView.this;
                    scrollIndicatorView3.pinnedTabView = scrollIndicatorView3.fixedIndicatorView.getChildAt(0);
                }
            }
        };
        this.unScrollPosition = -1;
        SFixedIndicatorView sFixedIndicatorView = new SFixedIndicatorView(context);
        this.fixedIndicatorView = sFixedIndicatorView;
        addView(sFixedIndicatorView, new FrameLayout.LayoutParams(-2, -1));
        setHorizontalScrollBarEnabled(false);
        setSplitAuto(true);
        Paint paint = new Paint();
        this.defaultShadowPaint = paint;
        paint.setAntiAlias(true);
        this.defaultShadowPaint.setColor(866822826);
        int iDipToPix = dipToPix(3.0f);
        this.shadowWidth = iDipToPix;
        this.defaultShadowPaint.setShadowLayer(iDipToPix, 0.0f, 0.0f, ViewCompat.MEASURED_STATE_MASK);
        if (Build.VERSION.SDK_INT >= 11) {
            setLayerType(1, null);
        }
        SFixedIndicatorView sFixedIndicatorView2 = this.fixedIndicatorView;
        ProxyOnItemSelectListener proxyOnItemSelectListener = new ProxyOnItemSelectListener();
        this.proxyOnItemSelectListener = proxyOnItemSelectListener;
        sFixedIndicatorView2.setOnItemSelectListener(proxyOnItemSelectListener);
    }

    public void setSplitAuto(boolean splitAuto) {
        setFillViewport(splitAuto);
        this.fixedIndicatorView.setSplitAuto(splitAuto);
    }

    public boolean isSplitAuto() {
        return this.fixedIndicatorView.isSplitAuto();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setAdapter(Indicator.IndicatorAdapter adapter) {
        if (getIndicatorAdapter() != null) {
            getIndicatorAdapter().unRegistDataSetObserver(this.dataSetObserver);
        }
        this.fixedIndicatorView.setAdapter(adapter);
        adapter.registDataSetObserver(this.dataSetObserver);
        this.dataSetObserver.onChange();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnItemSelectListener(Indicator.OnItemSelectedListener onItemSelectedListener) {
        this.proxyOnItemSelectListener.setOnItemSelectedListener(onItemSelectedListener);
    }

    private class ProxyOnItemSelectListener implements Indicator.OnItemSelectedListener {
        private Indicator.OnItemSelectedListener onItemSelectedListener;

        private ProxyOnItemSelectListener() {
        }

        public void setOnItemSelectedListener(Indicator.OnItemSelectedListener onItemSelectedListener) {
            this.onItemSelectedListener = onItemSelectedListener;
        }

        public Indicator.OnItemSelectedListener getOnItemSelectedListener() {
            return this.onItemSelectedListener;
        }

        @Override // com.shizhefei.view.indicator.Indicator.OnItemSelectedListener
        public void onItemSelected(View selectItemView, int select, int preSelect) {
            if (ScrollIndicatorView.this.state == 0) {
                ScrollIndicatorView.this.animateToTab(select);
            }
            Indicator.OnItemSelectedListener onItemSelectedListener = this.onItemSelectedListener;
            if (onItemSelectedListener != null) {
                onItemSelectedListener.onItemSelected(selectItemView, select, preSelect);
            }
        }
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.IndicatorAdapter getIndicatorAdapter() {
        return this.fixedIndicatorView.getIndicatorAdapter();
    }

    public void setPinnedTabView(boolean isPinnedTabView) {
        this.isPinnedTabView = isPinnedTabView;
        if (isPinnedTabView && this.fixedIndicatorView.getChildCount() > 0) {
            this.pinnedTabView = this.fixedIndicatorView.getChildAt(0);
        }
        ViewCompat.postInvalidateOnAnimation(this);
    }

    public void setPinnedShadow(Drawable shadowDrawable, int shadowWidth) {
        this.customShadowDrawable = shadowDrawable;
        this.shadowWidth = shadowWidth;
        ViewCompat.postInvalidateOnAnimation(this);
    }

    public void setPinnedTabBg(Drawable pinnedTabBgDrawable) {
        this.pinnedTabBgDrawable = pinnedTabBgDrawable;
        ViewCompat.postInvalidateOnAnimation(this);
    }

    public void setPinnedTabBgColor(int color) {
        setPinnedTabBg(new ColorDrawable(color));
    }

    public void setPinnedTabBgId(int pinnedTabBgDrawableId) {
        setPinnedTabBg(ContextCompat.getDrawable(getContext(), pinnedTabBgDrawableId));
    }

    public void setPinnedShadow(int shadowDrawableId, int shadowWidth) {
        setPinnedShadow(ContextCompat.getDrawable(getContext(), shadowDrawableId), shadowWidth);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        Runnable runnable = this.mTabSelector;
        if (runnable != null) {
            post(runnable);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Runnable runnable = this.mTabSelector;
        if (runnable != null) {
            removeCallbacks(runnable);
        }
    }

    @Override // android.widget.HorizontalScrollView, android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (this.fixedIndicatorView.getCount() > 0) {
            animateToTab(this.fixedIndicatorView.getCurrentItem());
        }
    }

    @Override // android.widget.HorizontalScrollView, android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        View tabView;
        int scrollPos;
        super.onLayout(changed, l, t, r, b);
        int i = this.unScrollPosition;
        if (i != -1 && (tabView = this.fixedIndicatorView.getChildAt(i)) != null && (scrollPos = tabView.getLeft() - ((getMeasuredWidth() - tabView.getMeasuredWidth()) / 2)) >= 0) {
            smoothScrollTo(scrollPos, 0);
            this.unScrollPosition = -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateToTab(int position) {
        if (position < 0 || position > this.fixedIndicatorView.getCount() - 1) {
            return;
        }
        final View tabView = this.fixedIndicatorView.getChildAt(position);
        Runnable runnable = this.mTabSelector;
        if (runnable != null) {
            removeCallbacks(runnable);
        }
        Runnable runnable2 = new Runnable() { // from class: com.shizhefei.view.indicator.ScrollIndicatorView.2
            @Override // java.lang.Runnable
            public void run() {
                int scrollPos = tabView.getLeft() - ((ScrollIndicatorView.this.getWidth() - tabView.getWidth()) / 2);
                ScrollIndicatorView.this.smoothScrollTo(scrollPos, 0);
                ScrollIndicatorView.this.mTabSelector = null;
            }
        };
        this.mTabSelector = runnable2;
        post(runnable2);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setCurrentItem(int item) {
        setCurrentItem(item, true);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setCurrentItem(int item, boolean anim) {
        int count = this.fixedIndicatorView.getCount();
        if (count == 0) {
            return;
        }
        if (item < 0) {
            item = 0;
        } else if (item > count - 1) {
            item = count - 1;
        }
        this.unScrollPosition = -1;
        if (this.state == 0) {
            if (anim) {
                animateToTab(item);
            } else {
                View tabView = this.fixedIndicatorView.getChildAt(item);
                int scrollPos = tabView.getLeft() - ((getWidth() - tabView.getWidth()) / 2);
                scrollTo(scrollPos, 0);
                this.unScrollPosition = item;
            }
        }
        this.fixedIndicatorView.setCurrentItem(item, anim);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (this.isPinnedTabView) {
            float x = ev.getX();
            float y = ev.getY();
            if (this.pinnedTabView != null && y >= r2.getTop() && y <= this.pinnedTabView.getBottom() && x > this.pinnedTabView.getLeft() && x < this.pinnedTabView.getRight()) {
                if (ev.getAction() == 0) {
                    this.mActionDownHappened = true;
                } else if (ev.getAction() == 1 && this.mActionDownHappened) {
                    this.pinnedTabView.performClick();
                    invalidate(new Rect(0, 0, this.pinnedTabView.getMeasuredWidth(), this.pinnedTabView.getMeasuredHeight()));
                    this.mActionDownHappened = false;
                }
                return true;
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public int getCurrentItem() {
        return this.fixedIndicatorView.getCurrentItem();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnItemSelectedListener getOnItemSelectListener() {
        return this.proxyOnItemSelectListener.getOnItemSelectedListener();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnIndicatorItemClickListener(Indicator.OnIndicatorItemClickListener onIndicatorItemClickListener) {
        this.fixedIndicatorView.setOnIndicatorItemClickListener(onIndicatorItemClickListener);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnIndicatorItemClickListener getOnIndicatorItemClickListener() {
        return this.fixedIndicatorView.getOnIndicatorItemClickListener();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnTransitionListener(Indicator.OnTransitionListener onPageScrollListener) {
        this.fixedIndicatorView.setOnTransitionListener(onPageScrollListener);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnTransitionListener getOnTransitionListener() {
        return this.fixedIndicatorView.getOnTransitionListener();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setScrollBar(ScrollBar scrollBar) {
        this.fixedIndicatorView.setScrollBar(scrollBar);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        this.positionOffset = positionOffset;
        View tabView = this.fixedIndicatorView.getChildAt(position);
        if (tabView == null) {
            return;
        }
        View tabView2 = this.fixedIndicatorView.getChildAt(position + 1);
        float offset = ((tabView.getWidth() + (tabView2 == null ? tabView.getWidth() : tabView2.getWidth())) / 2) * positionOffset;
        int scrollPos = (int) ((tabView.getLeft() - ((getWidth() - tabView.getWidth()) / 2)) + offset);
        scrollTo(scrollPos, 0);
        this.fixedIndicatorView.onPageScrolled(position, positionOffset, positionOffsetPixels);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void onPageScrollStateChanged(int state) {
        this.state = state;
        this.fixedIndicatorView.onPageScrollStateChanged(state);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setItemClickable(boolean clickable) {
        this.fixedIndicatorView.setItemClickable(clickable);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public boolean isItemClickable() {
        return this.fixedIndicatorView.isItemClickable();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public int getPreSelectItem() {
        return this.fixedIndicatorView.getPreSelectItem();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public View getItemView(int item) {
        return this.fixedIndicatorView.getItemView(item);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (this.isPinnedTabView) {
            int scrollX = getScrollX();
            if (this.pinnedTabView != null && scrollX > 0) {
                int saveCount = canvas.save();
                canvas.translate(getPaddingLeft() + scrollX, getPaddingTop());
                Drawable drawable = this.pinnedTabBgDrawable;
                if (drawable != null) {
                    drawable.setBounds(0, 0, this.pinnedTabView.getWidth(), this.pinnedTabView.getHeight());
                    this.pinnedTabBgDrawable.draw(canvas);
                }
                ScrollBar scrollBar = this.fixedIndicatorView.getScrollBar();
                if (scrollBar != null && scrollBar.getGravity() == ScrollBar.Gravity.CENTENT_BACKGROUND) {
                    drawScrollBar(canvas);
                }
                this.pinnedTabView.draw(canvas);
                if (scrollBar != null && scrollBar.getGravity() != ScrollBar.Gravity.CENTENT_BACKGROUND) {
                    drawScrollBar(canvas);
                }
                int x = this.pinnedTabView.getWidth();
                canvas.translate(x, 0.0f);
                int shadowHeight = (getHeight() - getPaddingTop()) - getPaddingBottom();
                Drawable drawable2 = this.customShadowDrawable;
                if (drawable2 != null) {
                    drawable2.setBounds(0, 0, this.shadowWidth, shadowHeight);
                    this.customShadowDrawable.draw(canvas);
                } else {
                    canvas.clipRect(0, 0, this.shadowWidth + dipToPix(1.0f), shadowHeight);
                    canvas.drawRect(0.0f, 0.0f, dipToPix(1.0f), shadowHeight, this.defaultShadowPaint);
                }
                canvas.restoreToCount(saveCount);
            }
        }
    }

    private void drawScrollBar(Canvas canvas) {
        int offsetY;
        ScrollBar scrollBar = this.fixedIndicatorView.getScrollBar();
        if (scrollBar != null && this.fixedIndicatorView.getCurrentItem() == 0) {
            int drawScrollBarCount = canvas.save();
            switch (AnonymousClass3.$SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[scrollBar.getGravity().ordinal()]) {
                case 1:
                case 2:
                    offsetY = (getHeight() - scrollBar.getHeight(getHeight())) / 2;
                    break;
                case 3:
                case 4:
                    offsetY = 0;
                    break;
                default:
                    offsetY = getHeight() - scrollBar.getHeight(getHeight());
                    break;
            }
            int scrollBarWidth = scrollBar.getWidth(this.pinnedTabView.getWidth());
            int scrollBarHeight = scrollBar.getHeight(this.pinnedTabView.getHeight());
            scrollBar.getSlideView().measure(scrollBarWidth, scrollBarHeight);
            scrollBar.getSlideView().layout(0, 0, scrollBarWidth, scrollBarHeight);
            int offsetX = (this.pinnedTabView.getWidth() - scrollBarWidth) / 2;
            canvas.translate(offsetX, offsetY);
            canvas.clipRect(0, 0, scrollBarWidth, scrollBarHeight);
            scrollBar.getSlideView().draw(canvas);
            canvas.restoreToCount(drawScrollBarCount);
        }
    }

    /* renamed from: com.shizhefei.view.indicator.ScrollIndicatorView$3, reason: invalid class name */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity;

        static {
            int[] iArr = new int[ScrollBar.Gravity.values().length];
            $SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity = iArr;
            try {
                iArr[ScrollBar.Gravity.CENTENT_BACKGROUND.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[ScrollBar.Gravity.CENTENT.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[ScrollBar.Gravity.TOP.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[ScrollBar.Gravity.TOP_FLOAT.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[ScrollBar.Gravity.BOTTOM.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[ScrollBar.Gravity.BOTTOM_FLOAT.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
        }
    }

    private static class SFixedIndicatorView extends FixedIndicatorView {
        private boolean isAutoSplit;

        public SFixedIndicatorView(Context context) {
            super(context);
        }

        public boolean isSplitAuto() {
            return this.isAutoSplit;
        }

        public void setSplitAuto(boolean isAutoSplit) {
            if (this.isAutoSplit != isAutoSplit) {
                this.isAutoSplit = isAutoSplit;
                if (!isAutoSplit) {
                    setSplitMethod(2);
                }
                requestLayout();
                invalidate();
            }
        }

        @Override // android.widget.LinearLayout, android.view.View
        protected void onMeasure(int widthSpec, int heightSpec) {
            ScrollIndicatorView group;
            int layoutWidth;
            if (this.isAutoSplit && (layoutWidth = (group = (ScrollIndicatorView) getParent()).getMeasuredWidth()) != 0) {
                int totalWidth = 0;
                int count = getChildCount();
                int maxCellWidth = 0;
                for (int i = 0; i < count; i++) {
                    int width = measureChildWidth(getChildAt(i), widthSpec, heightSpec);
                    maxCellWidth = maxCellWidth < width ? width : maxCellWidth;
                    totalWidth += width;
                }
                if (totalWidth > layoutWidth) {
                    group.setFillViewport(false);
                    setSplitMethod(2);
                } else if (maxCellWidth * count > layoutWidth) {
                    group.setFillViewport(true);
                    setSplitMethod(1);
                } else {
                    group.setFillViewport(true);
                    setSplitMethod(0);
                }
            }
            super.onMeasure(widthSpec, heightSpec);
        }

        private int measureChildWidth(View view, int widthSpec, int heightSpec) {
            LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) view.getLayoutParams();
            int childWidthSpec = ViewGroup.getChildMeasureSpec(widthSpec, getPaddingLeft() + getPaddingRight(), -2);
            int childHeightSpec = ViewGroup.getChildMeasureSpec(heightSpec, getPaddingTop() + getPaddingBottom(), p.height);
            view.measure(childWidthSpec, childHeightSpec);
            return view.getMeasuredWidth() + p.leftMargin + p.rightMargin;
        }
    }

    private int dipToPix(float dip) {
        int size = (int) TypedValue.applyDimension(1, dip, getResources().getDisplayMetrics());
        return size;
    }
}
