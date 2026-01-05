package com.shizhefei.view.indicator;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.widget.LinearLayout;
import android.widget.Scroller;
import androidx.core.view.ViewCompat;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.slidebar.ScrollBar;
import java.util.LinkedList;
import java.util.List;

/* loaded from: classes2.dex */
public class FixedIndicatorView extends LinearLayout implements Indicator {
    public static final int SPLITMETHOD_EQUALS = 0;
    public static final int SPLITMETHOD_WEIGHT = 1;
    public static final int SPLITMETHOD_WRAP = 2;
    private Bitmap cacheBitmap;
    private Canvas cacheCanvas;
    private Matrix cacheMatrix;
    private View centerView;
    private LinearLayout.LayoutParams centerViewLayoutParams;
    private Indicator.DataSetObserver dataSetObserver;
    private InRun inRun;
    private boolean itemClickable;
    private Indicator.IndicatorAdapter mAdapter;
    private int mPosition;
    private float mPositionOffset;
    private int mPositionOffsetPixels;
    private int mPreSelectedTabIndex;
    private int mSelectedTabIndex;
    private View.OnClickListener onClickListener;
    private Indicator.OnIndicatorItemClickListener onIndicatorItemClickListener;
    private Indicator.OnItemSelectedListener onItemSelectedListener;
    private Indicator.OnTransitionListener onTransitionListener;
    private int[] prePositions;
    private ScrollBar scrollBar;
    private int splitMethod;
    private int state;
    private List<ViewGroup> views;

    public FixedIndicatorView(Context context) {
        super(context);
        this.mSelectedTabIndex = -1;
        this.splitMethod = 0;
        this.state = 0;
        this.itemClickable = true;
        this.mPreSelectedTabIndex = -1;
        this.views = new LinkedList();
        this.dataSetObserver = new Indicator.DataSetObserver() { // from class: com.shizhefei.view.indicator.FixedIndicatorView.1
            @Override // com.shizhefei.view.indicator.Indicator.DataSetObserver
            public void onChange() {
                View temp;
                if (!FixedIndicatorView.this.inRun.isFinished()) {
                    FixedIndicatorView.this.inRun.stop();
                }
                int count = FixedIndicatorView.this.getTabCountInLayout();
                int newCount = FixedIndicatorView.this.mAdapter.getCount();
                FixedIndicatorView.this.views.clear();
                for (int i = 0; i < count && i < newCount; i++) {
                    FixedIndicatorView.this.views.add((ViewGroup) FixedIndicatorView.this.getItemOutView(i));
                }
                FixedIndicatorView.this.removeAllViews();
                int size = FixedIndicatorView.this.views.size();
                int i2 = 0;
                while (i2 < newCount) {
                    LinearLayout result = new LinearLayout(FixedIndicatorView.this.getContext());
                    if (i2 < size) {
                        View temp2 = ((ViewGroup) FixedIndicatorView.this.views.get(i2)).getChildAt(0);
                        ((ViewGroup) FixedIndicatorView.this.views.get(i2)).removeView(temp2);
                        temp = FixedIndicatorView.this.mAdapter.getView(i2, temp2, result);
                    } else {
                        temp = FixedIndicatorView.this.mAdapter.getView(i2, null, result);
                    }
                    if (FixedIndicatorView.this.onTransitionListener != null) {
                        FixedIndicatorView.this.onTransitionListener.onTransition(temp, i2, i2 == FixedIndicatorView.this.mSelectedTabIndex ? 1.0f : 0.0f);
                    }
                    result.addView(temp);
                    result.setOnClickListener(FixedIndicatorView.this.onClickListener);
                    result.setTag(Integer.valueOf(i2));
                    FixedIndicatorView.this.addView(result, new LinearLayout.LayoutParams(-2, -1));
                    i2++;
                }
                if (FixedIndicatorView.this.centerView != null) {
                    FixedIndicatorView fixedIndicatorView = FixedIndicatorView.this;
                    fixedIndicatorView.setCenterView(fixedIndicatorView.centerView, FixedIndicatorView.this.centerViewLayoutParams);
                }
                FixedIndicatorView.this.mPreSelectedTabIndex = -1;
                FixedIndicatorView fixedIndicatorView2 = FixedIndicatorView.this;
                fixedIndicatorView2.setCurrentItem(fixedIndicatorView2.mSelectedTabIndex, false);
                FixedIndicatorView.this.measureTabs();
            }
        };
        this.onClickListener = new View.OnClickListener() { // from class: com.shizhefei.view.indicator.FixedIndicatorView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (FixedIndicatorView.this.itemClickable) {
                    int i = ((Integer) v.getTag()).intValue();
                    ViewGroup parent = (ViewGroup) v;
                    View itemView = parent.getChildAt(0);
                    if (FixedIndicatorView.this.onIndicatorItemClickListener == null || !FixedIndicatorView.this.onIndicatorItemClickListener.onItemClick(itemView, i)) {
                        FixedIndicatorView.this.setCurrentItem(i);
                        if (FixedIndicatorView.this.onItemSelectedListener != null) {
                            FixedIndicatorView.this.onItemSelectedListener.onItemSelected(parent.getChildAt(0), i, FixedIndicatorView.this.mPreSelectedTabIndex);
                        }
                    }
                }
            }
        };
        this.cacheMatrix = new Matrix();
        this.cacheCanvas = new Canvas();
        this.prePositions = new int[]{-1, -1};
        init();
    }

    public FixedIndicatorView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mSelectedTabIndex = -1;
        this.splitMethod = 0;
        this.state = 0;
        this.itemClickable = true;
        this.mPreSelectedTabIndex = -1;
        this.views = new LinkedList();
        this.dataSetObserver = new Indicator.DataSetObserver() { // from class: com.shizhefei.view.indicator.FixedIndicatorView.1
            @Override // com.shizhefei.view.indicator.Indicator.DataSetObserver
            public void onChange() {
                View temp;
                if (!FixedIndicatorView.this.inRun.isFinished()) {
                    FixedIndicatorView.this.inRun.stop();
                }
                int count = FixedIndicatorView.this.getTabCountInLayout();
                int newCount = FixedIndicatorView.this.mAdapter.getCount();
                FixedIndicatorView.this.views.clear();
                for (int i = 0; i < count && i < newCount; i++) {
                    FixedIndicatorView.this.views.add((ViewGroup) FixedIndicatorView.this.getItemOutView(i));
                }
                FixedIndicatorView.this.removeAllViews();
                int size = FixedIndicatorView.this.views.size();
                int i2 = 0;
                while (i2 < newCount) {
                    LinearLayout result = new LinearLayout(FixedIndicatorView.this.getContext());
                    if (i2 < size) {
                        View temp2 = ((ViewGroup) FixedIndicatorView.this.views.get(i2)).getChildAt(0);
                        ((ViewGroup) FixedIndicatorView.this.views.get(i2)).removeView(temp2);
                        temp = FixedIndicatorView.this.mAdapter.getView(i2, temp2, result);
                    } else {
                        temp = FixedIndicatorView.this.mAdapter.getView(i2, null, result);
                    }
                    if (FixedIndicatorView.this.onTransitionListener != null) {
                        FixedIndicatorView.this.onTransitionListener.onTransition(temp, i2, i2 == FixedIndicatorView.this.mSelectedTabIndex ? 1.0f : 0.0f);
                    }
                    result.addView(temp);
                    result.setOnClickListener(FixedIndicatorView.this.onClickListener);
                    result.setTag(Integer.valueOf(i2));
                    FixedIndicatorView.this.addView(result, new LinearLayout.LayoutParams(-2, -1));
                    i2++;
                }
                if (FixedIndicatorView.this.centerView != null) {
                    FixedIndicatorView fixedIndicatorView = FixedIndicatorView.this;
                    fixedIndicatorView.setCenterView(fixedIndicatorView.centerView, FixedIndicatorView.this.centerViewLayoutParams);
                }
                FixedIndicatorView.this.mPreSelectedTabIndex = -1;
                FixedIndicatorView fixedIndicatorView2 = FixedIndicatorView.this;
                fixedIndicatorView2.setCurrentItem(fixedIndicatorView2.mSelectedTabIndex, false);
                FixedIndicatorView.this.measureTabs();
            }
        };
        this.onClickListener = new View.OnClickListener() { // from class: com.shizhefei.view.indicator.FixedIndicatorView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (FixedIndicatorView.this.itemClickable) {
                    int i = ((Integer) v.getTag()).intValue();
                    ViewGroup parent = (ViewGroup) v;
                    View itemView = parent.getChildAt(0);
                    if (FixedIndicatorView.this.onIndicatorItemClickListener == null || !FixedIndicatorView.this.onIndicatorItemClickListener.onItemClick(itemView, i)) {
                        FixedIndicatorView.this.setCurrentItem(i);
                        if (FixedIndicatorView.this.onItemSelectedListener != null) {
                            FixedIndicatorView.this.onItemSelectedListener.onItemSelected(parent.getChildAt(0), i, FixedIndicatorView.this.mPreSelectedTabIndex);
                        }
                    }
                }
            }
        };
        this.cacheMatrix = new Matrix();
        this.cacheCanvas = new Canvas();
        this.prePositions = new int[]{-1, -1};
        init();
    }

    public FixedIndicatorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mSelectedTabIndex = -1;
        this.splitMethod = 0;
        this.state = 0;
        this.itemClickable = true;
        this.mPreSelectedTabIndex = -1;
        this.views = new LinkedList();
        this.dataSetObserver = new Indicator.DataSetObserver() { // from class: com.shizhefei.view.indicator.FixedIndicatorView.1
            @Override // com.shizhefei.view.indicator.Indicator.DataSetObserver
            public void onChange() {
                View temp;
                if (!FixedIndicatorView.this.inRun.isFinished()) {
                    FixedIndicatorView.this.inRun.stop();
                }
                int count = FixedIndicatorView.this.getTabCountInLayout();
                int newCount = FixedIndicatorView.this.mAdapter.getCount();
                FixedIndicatorView.this.views.clear();
                for (int i = 0; i < count && i < newCount; i++) {
                    FixedIndicatorView.this.views.add((ViewGroup) FixedIndicatorView.this.getItemOutView(i));
                }
                FixedIndicatorView.this.removeAllViews();
                int size = FixedIndicatorView.this.views.size();
                int i2 = 0;
                while (i2 < newCount) {
                    LinearLayout result = new LinearLayout(FixedIndicatorView.this.getContext());
                    if (i2 < size) {
                        View temp2 = ((ViewGroup) FixedIndicatorView.this.views.get(i2)).getChildAt(0);
                        ((ViewGroup) FixedIndicatorView.this.views.get(i2)).removeView(temp2);
                        temp = FixedIndicatorView.this.mAdapter.getView(i2, temp2, result);
                    } else {
                        temp = FixedIndicatorView.this.mAdapter.getView(i2, null, result);
                    }
                    if (FixedIndicatorView.this.onTransitionListener != null) {
                        FixedIndicatorView.this.onTransitionListener.onTransition(temp, i2, i2 == FixedIndicatorView.this.mSelectedTabIndex ? 1.0f : 0.0f);
                    }
                    result.addView(temp);
                    result.setOnClickListener(FixedIndicatorView.this.onClickListener);
                    result.setTag(Integer.valueOf(i2));
                    FixedIndicatorView.this.addView(result, new LinearLayout.LayoutParams(-2, -1));
                    i2++;
                }
                if (FixedIndicatorView.this.centerView != null) {
                    FixedIndicatorView fixedIndicatorView = FixedIndicatorView.this;
                    fixedIndicatorView.setCenterView(fixedIndicatorView.centerView, FixedIndicatorView.this.centerViewLayoutParams);
                }
                FixedIndicatorView.this.mPreSelectedTabIndex = -1;
                FixedIndicatorView fixedIndicatorView2 = FixedIndicatorView.this;
                fixedIndicatorView2.setCurrentItem(fixedIndicatorView2.mSelectedTabIndex, false);
                FixedIndicatorView.this.measureTabs();
            }
        };
        this.onClickListener = new View.OnClickListener() { // from class: com.shizhefei.view.indicator.FixedIndicatorView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (FixedIndicatorView.this.itemClickable) {
                    int i = ((Integer) v.getTag()).intValue();
                    ViewGroup parent = (ViewGroup) v;
                    View itemView = parent.getChildAt(0);
                    if (FixedIndicatorView.this.onIndicatorItemClickListener == null || !FixedIndicatorView.this.onIndicatorItemClickListener.onItemClick(itemView, i)) {
                        FixedIndicatorView.this.setCurrentItem(i);
                        if (FixedIndicatorView.this.onItemSelectedListener != null) {
                            FixedIndicatorView.this.onItemSelectedListener.onItemSelected(parent.getChildAt(0), i, FixedIndicatorView.this.mPreSelectedTabIndex);
                        }
                    }
                }
            }
        };
        this.cacheMatrix = new Matrix();
        this.cacheCanvas = new Canvas();
        this.prePositions = new int[]{-1, -1};
        init();
    }

    private void init() {
        this.inRun = new InRun();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.inRun.stop();
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setAdapter(Indicator.IndicatorAdapter adapter) {
        Indicator.IndicatorAdapter indicatorAdapter = this.mAdapter;
        if (indicatorAdapter != null) {
            indicatorAdapter.unRegistDataSetObserver(this.dataSetObserver);
        }
        this.mAdapter = adapter;
        adapter.registDataSetObserver(this.dataSetObserver);
        adapter.notifyDataSetChanged();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        int count = getChildCount();
        if (count == 1) {
            View childAt = getChildAt(0);
            this.centerView = childAt;
            this.centerViewLayoutParams = (LinearLayout.LayoutParams) childAt.getLayoutParams();
        }
    }

    public ScrollBar getScrollBar() {
        return this.scrollBar;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnItemSelectListener(Indicator.OnItemSelectedListener onItemSelectedListener) {
        this.onItemSelectedListener = onItemSelectedListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.IndicatorAdapter getIndicatorAdapter() {
        return this.mAdapter;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setCurrentItem(int item) {
        setCurrentItem(item, true);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setItemClickable(boolean clickable) {
        this.itemClickable = clickable;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public boolean isItemClickable() {
        return this.itemClickable;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setCurrentItem(int item, boolean anim) {
        int i;
        int count = getCount();
        if (count == 0) {
            return;
        }
        if (item < 0) {
            item = 0;
        } else if (item > count - 1) {
            item = count - 1;
        }
        int i2 = this.mSelectedTabIndex;
        if (i2 != item) {
            this.mPreSelectedTabIndex = i2;
            this.mSelectedTabIndex = item;
            if (!this.inRun.isFinished()) {
                this.inRun.stop();
            }
            if (this.state == 0) {
                updateTabSelectState(item);
                if (anim && getMeasuredWidth() != 0 && getItemOutView(item).getMeasuredWidth() != 0 && (i = this.mPreSelectedTabIndex) >= 0 && i < getTabCountInLayout()) {
                    int sx = getItemOutView(this.mPreSelectedTabIndex).getLeft();
                    int ex = getItemOutView(item).getLeft();
                    float pageDelta = Math.abs(ex - sx) / getItemOutView(item).getMeasuredWidth();
                    int duration = (int) ((1.0f + pageDelta) * 100.0f);
                    this.inRun.startScroll(sx, ex, Math.min(duration, 600));
                    return;
                }
                notifyPageScrolled(item, 0.0f, 0);
                return;
            }
            if (this.onTransitionListener == null) {
                updateTabSelectState(item);
            }
        }
    }

    private void updateTabSelectState(int selectItem) {
        Indicator.IndicatorAdapter indicatorAdapter = this.mAdapter;
        if (indicatorAdapter == null) {
            return;
        }
        int count = indicatorAdapter.getCount();
        int i = 0;
        while (i < count) {
            View selectView = getItemViewUnCheck(i);
            if (selectView != null) {
                selectView.setSelected(selectItem == i);
            }
            i++;
        }
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public int getCurrentItem() {
        return this.mSelectedTabIndex;
    }

    public void setSplitMethod(int splitMethod) {
        this.splitMethod = splitMethod;
        measureTabs();
    }

    public int getSplitMethod() {
        return this.splitMethod;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setScrollBar(ScrollBar scrollBar) {
        int paddingBottom = getPaddingBottom();
        int paddingTop = getPaddingTop();
        if (this.scrollBar != null) {
            switch (AnonymousClass3.$SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[this.scrollBar.getGravity().ordinal()]) {
                case 1:
                    paddingBottom -= scrollBar.getHeight(getHeight());
                    break;
                case 2:
                    paddingTop -= scrollBar.getHeight(getHeight());
                    break;
            }
        }
        this.scrollBar = scrollBar;
        switch (AnonymousClass3.$SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[this.scrollBar.getGravity().ordinal()]) {
            case 1:
                paddingBottom += scrollBar.getHeight(getHeight());
                break;
            case 2:
                paddingTop += scrollBar.getHeight(getHeight());
                break;
        }
        setPadding(getPaddingLeft(), paddingTop, getPaddingRight(), paddingBottom);
    }

    private class InRun implements Runnable {
        private final Interpolator sInterpolator;
        private Scroller scroller;
        private int updateTime = 20;

        public InRun() {
            Interpolator interpolator = new Interpolator() { // from class: com.shizhefei.view.indicator.FixedIndicatorView.InRun.1
                @Override // android.animation.TimeInterpolator
                public float getInterpolation(float t) {
                    float t2 = t - 1.0f;
                    return (t2 * t2 * t2 * t2 * t2) + 1.0f;
                }
            };
            this.sInterpolator = interpolator;
            this.scroller = new Scroller(FixedIndicatorView.this.getContext(), interpolator);
        }

        public void startScroll(int startX, int endX, int dration) {
            this.scroller.startScroll(startX, 0, endX - startX, 0, dration);
            ViewCompat.postInvalidateOnAnimation(FixedIndicatorView.this);
            FixedIndicatorView.this.post(this);
        }

        public boolean isFinished() {
            return this.scroller.isFinished();
        }

        public boolean computeScrollOffset() {
            return this.scroller.computeScrollOffset();
        }

        public int getCurrentX() {
            return this.scroller.getCurrX();
        }

        public void stop() {
            if (this.scroller.isFinished()) {
                this.scroller.abortAnimation();
            }
            FixedIndicatorView.this.removeCallbacks(this);
        }

        @Override // java.lang.Runnable
        public void run() {
            ViewCompat.postInvalidateOnAnimation(FixedIndicatorView.this);
            if (!this.scroller.isFinished()) {
                FixedIndicatorView.this.postDelayed(this, this.updateTime);
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        ScrollBar scrollBar = this.scrollBar;
        if (scrollBar != null && scrollBar.getGravity() == ScrollBar.Gravity.CENTENT_BACKGROUND) {
            drawSlideBar(canvas);
        }
        super.dispatchDraw(canvas);
        ScrollBar scrollBar2 = this.scrollBar;
        if (scrollBar2 != null && scrollBar2.getGravity() != ScrollBar.Gravity.CENTENT_BACKGROUND) {
            drawSlideBar(canvas);
        }
    }

    private void drawSlideBar(Canvas canvas) {
        float offsetY;
        int tabWidth;
        float offsetX;
        Indicator.IndicatorAdapter indicatorAdapter = this.mAdapter;
        if (indicatorAdapter == null || this.scrollBar == null) {
            this.inRun.stop();
            return;
        }
        int count = indicatorAdapter.getCount();
        if (count == 0) {
            this.inRun.stop();
            return;
        }
        if (getCurrentItem() >= count) {
            setCurrentItem(count - 1);
            this.inRun.stop();
            return;
        }
        switch (this.scrollBar.getGravity()) {
            case TOP_FLOAT:
            case TOP:
                offsetY = 0.0f;
                break;
            case CENTENT_BACKGROUND:
            case CENTENT:
                offsetY = (getHeight() - this.scrollBar.getHeight(getHeight())) / 2;
                break;
            default:
                offsetY = getHeight() - this.scrollBar.getHeight(getHeight());
                break;
        }
        View currentView = null;
        if (this.inRun.isFinished() || !this.inRun.computeScrollOffset()) {
            if (this.state != 0) {
                View currentView2 = getItemOutView(this.mPosition);
                int width = currentView2.getWidth();
                float left = currentView2.getLeft();
                float f = this.mPositionOffset;
                float offsetX2 = left + (width * f);
                notifyPageScrolled(this.mPosition, f, this.mPositionOffsetPixels);
                tabWidth = measureScrollBar(this.mPosition, this.mPositionOffset, true);
                offsetX = offsetX2;
            } else {
                tabWidth = measureScrollBar(this.mSelectedTabIndex, 0.0f, true);
                View currentView3 = getItemOutView(this.mSelectedTabIndex);
                if (currentView3 == null) {
                    return;
                } else {
                    offsetX = currentView3.getLeft();
                }
            }
        } else {
            offsetX = this.inRun.getCurrentX();
            int position = 0;
            int i = 0;
            while (true) {
                if (i < count) {
                    currentView = getItemOutView(i);
                    if (currentView.getLeft() > offsetX || offsetX >= currentView.getRight()) {
                        i++;
                    } else {
                        position = i;
                    }
                }
            }
            int width2 = currentView.getWidth();
            int positionOffsetPixels = (int) (offsetX - currentView.getLeft());
            float positionOffset = (offsetX - currentView.getLeft()) / width2;
            notifyPageScrolled(position, positionOffset, positionOffsetPixels);
            tabWidth = measureScrollBar(position, positionOffset, true);
        }
        int scrollBarHeight = this.scrollBar.getSlideView().getHeight();
        int scrollBarWidth = this.scrollBar.getSlideView().getWidth();
        float offsetX3 = offsetX + ((tabWidth - scrollBarWidth) / 2);
        int saveCount = canvas.save();
        int indicatorWidth = getMeasuredWidth();
        int indicatorHeight = getMeasuredHeight();
        if (this.mAdapter.isLoop() && scrollBarWidth + offsetX3 > indicatorWidth) {
            Bitmap bitmap = this.cacheBitmap;
            if (bitmap == null || bitmap.getWidth() < scrollBarWidth || this.cacheBitmap.getWidth() < scrollBarHeight) {
                Bitmap bitmapCreateBitmap = Bitmap.createBitmap(indicatorWidth, indicatorHeight, Bitmap.Config.ARGB_8888);
                this.cacheBitmap = bitmapCreateBitmap;
                this.cacheCanvas.setBitmap(bitmapCreateBitmap);
            }
            float unDraw = (scrollBarWidth + offsetX3) - indicatorWidth;
            this.cacheCanvas.save();
            this.cacheCanvas.clipRect(0, 0, scrollBarWidth, scrollBarHeight);
            this.cacheCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
            this.scrollBar.getSlideView().draw(this.cacheCanvas);
            this.cacheCanvas.restore();
            int saveCount2 = canvas.save();
            canvas.translate(offsetX3, offsetY);
            canvas.clipRect(0, 0, scrollBarWidth, scrollBarHeight);
            canvas.drawBitmap(this.cacheBitmap, 0.0f, 0.0f, (Paint) null);
            canvas.restoreToCount(saveCount2);
            canvas.clipRect(0.0f, 0.0f, unDraw, scrollBarHeight);
            this.cacheMatrix.setTranslate(unDraw - tabWidth, 0.0f);
            canvas.drawBitmap(this.cacheBitmap, this.cacheMatrix, null);
        } else {
            canvas.translate(offsetX3, offsetY);
            canvas.clipRect(0, 0, scrollBarWidth, scrollBarHeight);
            this.scrollBar.getSlideView().draw(canvas);
        }
        canvas.restoreToCount(saveCount);
    }

    private void notifyPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        View view;
        if (position < 0 || position > getCount() - 1) {
            return;
        }
        ScrollBar scrollBar = this.scrollBar;
        if (scrollBar != null) {
            scrollBar.onPageScrolled(position, positionOffset, positionOffsetPixels);
        }
        if (this.onTransitionListener != null) {
            for (int i : this.prePositions) {
                if (i != position && i != position + 1 && (view = getItemView(i)) != null) {
                    this.onTransitionListener.onTransition(view, i, 0.0f);
                }
            }
            int[] iArr = this.prePositions;
            iArr[0] = position;
            iArr[1] = position + 1;
            View view2 = getItemView(this.mPreSelectedTabIndex);
            if (view2 != null) {
                this.onTransitionListener.onTransition(view2, this.mPreSelectedTabIndex, 0.0f);
            }
            View view3 = getItemView(position);
            if (view3 != null) {
                this.onTransitionListener.onTransition(view3, position, 1.0f - positionOffset);
            }
            View view4 = getItemView(position + 1);
            if (view4 != null) {
                this.onTransitionListener.onTransition(view4, position + 1, positionOffset);
            }
        }
    }

    private int measureScrollBar(int position, float selectPercent, boolean needChange) {
        View unSelectV;
        ScrollBar scrollBar = this.scrollBar;
        if (scrollBar == null || this.mAdapter == null) {
            return 0;
        }
        View view = scrollBar.getSlideView();
        if (view.isLayoutRequested() || needChange) {
            View selectV = getItemOutView(position);
            if (position + 1 < this.mAdapter.getCount()) {
                unSelectV = getItemOutView(position + 1);
            } else {
                unSelectV = getItemOutView(0);
            }
            if (selectV != null) {
                int tabWidth = (int) ((selectV.getWidth() * (1.0f - selectPercent)) + (unSelectV == null ? 0.0f : unSelectV.getWidth() * selectPercent));
                int width = this.scrollBar.getWidth(tabWidth);
                int height = this.scrollBar.getHeight(getHeight());
                view.measure(width, height);
                view.layout(0, 0, width, height);
                return tabWidth;
            }
        }
        return this.scrollBar.getSlideView().getWidth();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void measureTabs() {
        int count = getTabCountInLayout();
        switch (this.splitMethod) {
            case 0:
                for (int i = 0; i < count; i++) {
                    View view = getItemOutView(i);
                    LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
                    layoutParams.width = 0;
                    layoutParams.weight = 1.0f;
                    view.setLayoutParams(layoutParams);
                }
                break;
            case 1:
                for (int i2 = 0; i2 < count; i2++) {
                    View view2 = getItemOutView(i2);
                    LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) view2.getLayoutParams();
                    layoutParams2.width = -2;
                    layoutParams2.weight = 1.0f;
                    view2.setLayoutParams(layoutParams2);
                }
                break;
            case 2:
                for (int i3 = 0; i3 < count; i3++) {
                    View view3 = getItemOutView(i3);
                    LinearLayout.LayoutParams layoutParams3 = (LinearLayout.LayoutParams) view3.getLayoutParams();
                    layoutParams3.width = -2;
                    layoutParams3.weight = 0.0f;
                    view3.setLayoutParams(layoutParams3);
                }
                break;
        }
    }

    public int getCount() {
        Indicator.IndicatorAdapter indicatorAdapter = this.mAdapter;
        if (indicatorAdapter == null) {
            return 0;
        }
        return indicatorAdapter.getCount();
    }

    @Override // android.view.ViewGroup
    protected void measureChildren(int widthMeasureSpec, int heightMeasureSpec) {
        super.measureChildren(widthMeasureSpec, heightMeasureSpec);
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        measureScrollBar(this.mSelectedTabIndex, 1.0f, true);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        this.mPosition = position;
        this.mPositionOffset = positionOffset;
        this.mPositionOffsetPixels = positionOffsetPixels;
        if (this.scrollBar != null) {
            ViewCompat.postInvalidateOnAnimation(this);
        } else {
            notifyPageScrolled(position, positionOffset, positionOffsetPixels);
        }
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void onPageScrollStateChanged(int state) {
        this.state = state;
        if (state == 0) {
            updateTabSelectState(this.mSelectedTabIndex);
        }
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnTransitionListener(Indicator.OnTransitionListener onTransitionListener) {
        this.onTransitionListener = onTransitionListener;
        updateTabSelectState(this.mSelectedTabIndex);
        if (this.mAdapter != null) {
            int i = 0;
            while (i < this.mAdapter.getCount()) {
                View tab = getItemView(i);
                if (tab != null) {
                    onTransitionListener.onTransition(tab, i, this.mSelectedTabIndex == i ? 1.0f : 0.0f);
                }
                i++;
            }
        }
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public View getItemView(int position) {
        if (this.mAdapter != null && position >= 0 && position <= r0.getCount() - 1) {
            return getItemViewUnCheck(position);
        }
        return null;
    }

    private View getItemViewUnCheck(int position) {
        ViewGroup group = (ViewGroup) getItemOutView(position);
        if (group == null) {
            return null;
        }
        return group.getChildAt(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View getItemOutView(int position) {
        if (this.centerView != null && position >= (getChildCount() - 1) / 2) {
            position++;
        }
        return getChildAt(position);
    }

    public void setCenterView(View centerView, int width, int height) {
        this.centerView = centerView;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(width, height);
        layoutParams.gravity = 16;
        setCenterView(centerView, layoutParams);
    }

    public void setCenterView(View centerTabView) {
        setCenterView(centerTabView, centerTabView.getLayoutParams());
    }

    public void setCenterView(View centerView, ViewGroup.LayoutParams layoutParams) {
        LinearLayout.LayoutParams params;
        removeCenterView();
        if (layoutParams == null) {
            params = new LinearLayout.LayoutParams(-2, -1);
        } else {
            params = generateLayoutParams(layoutParams);
        }
        this.centerViewLayoutParams = params;
        this.centerView = centerView;
        int index = getChildCount() / 2;
        addView(centerView, index, params);
    }

    public View getCenterView() {
        return this.centerView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getTabCountInLayout() {
        if (this.centerView != null) {
            return getChildCount() - 1;
        }
        return getChildCount();
    }

    public void removeCenterView() {
        View view = this.centerView;
        if (view != null) {
            removeView(view);
            this.centerView = null;
        }
        this.centerViewLayoutParams = null;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnItemSelectedListener getOnItemSelectListener() {
        return this.onItemSelectedListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnIndicatorItemClickListener(Indicator.OnIndicatorItemClickListener onIndicatorItemClickListener) {
        this.onIndicatorItemClickListener = onIndicatorItemClickListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnIndicatorItemClickListener getOnIndicatorItemClickListener() {
        return this.onIndicatorItemClickListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnTransitionListener getOnTransitionListener() {
        return this.onTransitionListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public int getPreSelectItem() {
        return this.mPreSelectedTabIndex;
    }
}
