package com.shizhefei.view.indicator;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.slidebar.ScrollBar;

/* loaded from: classes2.dex */
public class RecyclerIndicatorView extends RecyclerView implements Indicator {
    private Indicator.IndicatorAdapter adapter;
    private boolean itemClickable;
    private LinearLayoutManager linearLayoutManager;
    private Indicator.OnIndicatorItemClickListener onIndicatorItemClickListener;
    private Indicator.OnItemSelectedListener onItemSelectedListener;
    private Indicator.OnTransitionListener onTransitionListener;
    private int pageScrollPosition;
    private int pageScrollState;
    private float positionOffset;
    private int positionOffsetPixels;
    private int[] prePositions;
    private int preSelectItem;
    private ProxyAdapter proxyAdapter;
    private ScrollBar scrollBar;
    private int selectItem;
    private int unScrollPosition;

    public RecyclerIndicatorView(Context context) {
        super(context);
        this.unScrollPosition = -1;
        this.prePositions = new int[]{-1, -1};
        this.itemClickable = true;
        init();
    }

    public RecyclerIndicatorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.unScrollPosition = -1;
        this.prePositions = new int[]{-1, -1};
        this.itemClickable = true;
        init();
    }

    public RecyclerIndicatorView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.unScrollPosition = -1;
        this.prePositions = new int[]{-1, -1};
        this.itemClickable = true;
        init();
    }

    private void init() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), 0, false);
        this.linearLayoutManager = linearLayoutManager;
        setLayoutManager(linearLayoutManager);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setAdapter(Indicator.IndicatorAdapter adapter) {
        this.adapter = adapter;
        ProxyAdapter proxyAdapter = new ProxyAdapter(adapter);
        this.proxyAdapter = proxyAdapter;
        setAdapter(proxyAdapter);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnItemSelectListener(Indicator.OnItemSelectedListener onItemSelectedListener) {
        this.onItemSelectedListener = onItemSelectedListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnItemSelectedListener getOnItemSelectListener() {
        return this.onItemSelectedListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnTransitionListener(Indicator.OnTransitionListener onTransitionListener) {
        this.onTransitionListener = onTransitionListener;
        updateSelectTab(this.selectItem);
        updateTabTransition(this.selectItem);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnTransitionListener getOnTransitionListener() {
        return null;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setScrollBar(ScrollBar scrollBar) {
        this.scrollBar = scrollBar;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.IndicatorAdapter getIndicatorAdapter() {
        return this.adapter;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setCurrentItem(int item) {
        setCurrentItem(item, true);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setCurrentItem(int item, boolean anim) {
        this.preSelectItem = this.selectItem;
        this.selectItem = item;
        if (this.pageScrollState == 0) {
            scrollToTab(item, 0.0f);
            updateSelectTab(item);
            this.unScrollPosition = item;
        } else if (this.onItemSelectedListener == null) {
            updateSelectTab(item);
        }
        Indicator.OnItemSelectedListener onItemSelectedListener = this.onItemSelectedListener;
        if (onItemSelectedListener != null) {
            onItemSelectedListener.onItemSelected(getItemView(item), this.selectItem, this.preSelectItem);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView, android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        Indicator.IndicatorAdapter indicatorAdapter = this.adapter;
        if (indicatorAdapter != null && indicatorAdapter.getCount() > 0) {
            scrollToTab(this.selectItem, 0.0f);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        int i = this.unScrollPosition;
        if (i != -1) {
            this.linearLayoutManager.findViewByPosition(i);
            scrollToTab(this.unScrollPosition, 0.0f);
            this.unScrollPosition = -1;
        }
    }

    private void smoothScrollToPosition(int position, final int offeset) {
        LinearSmoothScroller linearSmoothScroller = new LinearSmoothScroller(getContext()) { // from class: com.shizhefei.view.indicator.RecyclerIndicatorView.1
            @Override // androidx.recyclerview.widget.RecyclerView.SmoothScroller
            public PointF computeScrollVectorForPosition(int targetPosition) {
                PointF pointF = RecyclerIndicatorView.this.linearLayoutManager.computeScrollVectorForPosition(targetPosition);
                pointF.x += offeset;
                return pointF;
            }
        };
        linearSmoothScroller.setTargetPosition(position);
        this.linearLayoutManager.startSmoothScroll(linearSmoothScroller);
    }

    private void updateSelectTab(int selectItem) {
        View preview = getItemView(this.preSelectItem);
        if (preview != null) {
            preview.setSelected(false);
        }
        View selectView = getItemView(selectItem);
        if (selectView != null) {
            selectView.setSelected(true);
        }
    }

    private void updateTabTransition(int position) {
        if (this.onTransitionListener == null) {
            return;
        }
        View preview = getItemView(this.preSelectItem);
        if (preview != null) {
            this.onTransitionListener.onTransition(preview, this.preSelectItem, 0.0f);
        }
        View currentView = getItemView(position);
        if (currentView != null) {
            this.onTransitionListener.onTransition(currentView, position, 1.0f);
        }
    }

    protected void scrollToTab(int position, float positionOffset) {
        int scrollOffset = 0;
        View selectedView = this.linearLayoutManager.findViewByPosition(position);
        View nextView = this.linearLayoutManager.findViewByPosition(position + 1);
        if (selectedView != null) {
            int width = getMeasuredWidth();
            float scroll1 = (width / 2.0f) - (selectedView.getMeasuredWidth() / 2.0f);
            if (nextView != null) {
                float scroll2 = (width / 2.0f) - (nextView.getMeasuredWidth() / 2.0f);
                float scroll = (selectedView.getMeasuredWidth() - scroll2) + scroll1;
                float dx = scroll * positionOffset;
                scrollOffset = (int) (scroll1 - dx);
            } else {
                scrollOffset = (int) scroll1;
            }
        }
        if (this.onTransitionListener != null) {
            for (int i : this.prePositions) {
                View view = getItemView(i);
                if (i != position && i != position + 1 && view != null) {
                    this.onTransitionListener.onTransition(view, i, 0.0f);
                }
            }
            View view2 = getItemView(this.preSelectItem);
            if (view2 != null) {
                this.onTransitionListener.onTransition(view2, this.preSelectItem, 0.0f);
            }
            this.linearLayoutManager.scrollToPositionWithOffset(position, scrollOffset);
            View view3 = getItemView(position);
            if (view3 != null) {
                this.onTransitionListener.onTransition(view3, position, 1.0f - positionOffset);
                this.prePositions[0] = position;
            }
            View view4 = getItemView(position + 1);
            if (view4 != null) {
                this.onTransitionListener.onTransition(view4, position + 1, positionOffset);
                this.prePositions[1] = position + 1;
            }
        }
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public View getItemView(int item) {
        LinearLayout linearLayout = (LinearLayout) this.linearLayoutManager.findViewByPosition(item);
        if (linearLayout != null) {
            return linearLayout.getChildAt(0);
        }
        return linearLayout;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public int getCurrentItem() {
        return this.selectItem;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public int getPreSelectItem() {
        return this.preSelectItem;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        this.positionOffsetPixels = positionOffsetPixels;
        this.pageScrollPosition = position;
        this.positionOffset = positionOffset;
        ScrollBar scrollBar = this.scrollBar;
        if (scrollBar != null) {
            scrollBar.onPageScrolled(position, positionOffset, positionOffsetPixels);
        }
        scrollToTab(position, positionOffset);
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void onPageScrollStateChanged(int state) {
        this.pageScrollState = state;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public void setItemClickable(boolean clickable) {
        this.itemClickable = clickable;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public boolean isItemClickable() {
        return this.itemClickable;
    }

    private class ProxyAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private Indicator.IndicatorAdapter adapter;
        private View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.shizhefei.view.indicator.RecyclerIndicatorView.ProxyAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (RecyclerIndicatorView.this.itemClickable) {
                    int position = ((Integer) v.getTag()).intValue();
                    if (RecyclerIndicatorView.this.onIndicatorItemClickListener == null || !RecyclerIndicatorView.this.onIndicatorItemClickListener.onItemClick(RecyclerIndicatorView.this.getItemView(position), position)) {
                        RecyclerIndicatorView.this.setCurrentItem(position, true);
                    }
                }
            }
        };

        public ProxyAdapter(Indicator.IndicatorAdapter adapter) {
            this.adapter = adapter;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemViewType(int position) {
            return 1;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LinearLayout linearLayout = new LinearLayout(parent.getContext());
            linearLayout.setLayoutParams(new RecyclerView.LayoutParams(-2, -1));
            return new RecyclerView.ViewHolder(linearLayout) { // from class: com.shizhefei.view.indicator.RecyclerIndicatorView.ProxyAdapter.1
            };
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            LinearLayout linearLayout = (LinearLayout) holder.itemView;
            View itemView = linearLayout.getChildAt(0);
            linearLayout.removeAllViews();
            linearLayout.addView(this.adapter.getView(position, itemView, linearLayout));
            linearLayout.setTag(Integer.valueOf(position));
            linearLayout.setOnClickListener(this.onClickListener);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onViewAttachedToWindow(RecyclerView.ViewHolder holder) {
            super.onViewAttachedToWindow(holder);
            int position = holder.getLayoutPosition();
            LinearLayout l = (LinearLayout) holder.itemView;
            View itemView = l.getChildAt(0);
            itemView.setSelected(RecyclerIndicatorView.this.selectItem == position);
            if (RecyclerIndicatorView.this.onTransitionListener != null) {
                if (RecyclerIndicatorView.this.selectItem == position) {
                    RecyclerIndicatorView.this.onTransitionListener.onTransition(itemView, position, 1.0f);
                } else {
                    RecyclerIndicatorView.this.onTransitionListener.onTransition(itemView, position, 0.0f);
                }
            }
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            Indicator.IndicatorAdapter indicatorAdapter = this.adapter;
            if (indicatorAdapter == null) {
                return 0;
            }
            return indicatorAdapter.getCount();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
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
        int offsetY;
        int tabWidth;
        float offsetX;
        ProxyAdapter proxyAdapter = this.proxyAdapter;
        if (proxyAdapter == null || this.scrollBar == null) {
            return;
        }
        int count = proxyAdapter.getItemCount();
        if (count == 0) {
            return;
        }
        switch (AnonymousClass2.$SwitchMap$com$shizhefei$view$indicator$slidebar$ScrollBar$Gravity[this.scrollBar.getGravity().ordinal()]) {
            case 1:
            case 2:
                offsetY = (getHeight() - this.scrollBar.getHeight(getHeight())) / 2;
                break;
            case 3:
            case 4:
                offsetY = 0;
                break;
            default:
                offsetY = getHeight() - this.scrollBar.getHeight(getHeight());
                break;
        }
        if (this.pageScrollState == 0) {
            View view = this.linearLayoutManager.findViewByPosition(this.selectItem);
            tabWidth = measureScrollBar(this.selectItem, 0.0f, true);
            if (view != null) {
                offsetX = view.getLeft();
            } else {
                return;
            }
        } else {
            View view2 = this.linearLayoutManager.findViewByPosition(this.pageScrollPosition);
            tabWidth = measureScrollBar(this.pageScrollPosition, this.positionOffset, true);
            if (view2 != null) {
                offsetX = view2.getLeft() + (view2.getMeasuredWidth() * this.positionOffset);
            } else {
                return;
            }
        }
        int width = this.scrollBar.getSlideView().getWidth();
        int saveCount = canvas.save();
        canvas.translate(offsetX + ((tabWidth - width) / 2), offsetY);
        canvas.clipRect(0, 0, width, this.scrollBar.getSlideView().getHeight());
        this.scrollBar.getSlideView().draw(canvas);
        canvas.restoreToCount(saveCount);
    }

    /* renamed from: com.shizhefei.view.indicator.RecyclerIndicatorView$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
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

    private int measureScrollBar(int position, float selectPercent, boolean needChange) {
        ScrollBar scrollBar = this.scrollBar;
        if (scrollBar == null) {
            return 0;
        }
        View view = scrollBar.getSlideView();
        if (view.isLayoutRequested() || needChange) {
            View selectV = this.linearLayoutManager.findViewByPosition(position);
            View unSelectV = this.linearLayoutManager.findViewByPosition(position + 1);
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

    @Override // com.shizhefei.view.indicator.Indicator
    public void setOnIndicatorItemClickListener(Indicator.OnIndicatorItemClickListener onIndicatorItemClickListener) {
        this.onIndicatorItemClickListener = onIndicatorItemClickListener;
    }

    @Override // com.shizhefei.view.indicator.Indicator
    public Indicator.OnIndicatorItemClickListener getOnIndicatorItemClickListener() {
        return this.onIndicatorItemClickListener;
    }
}
