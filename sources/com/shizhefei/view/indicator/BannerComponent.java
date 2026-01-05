package com.shizhefei.view.indicator;

import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import androidx.viewpager.widget.ViewPager;
import com.shizhefei.view.indicator.Indicator;
import com.shizhefei.view.indicator.IndicatorViewPager;
import com.shizhefei.view.viewpager.DurationScroller;
import com.shizhefei.view.viewpager.SViewPager;
import java.lang.reflect.Field;

/* loaded from: classes2.dex */
public class BannerComponent extends IndicatorViewPager {
    private final Handler handler;
    private boolean isRunning;
    private IndicatorViewPager.LoopAdapter mAdapter;
    private View.OnTouchListener onTouchListener;
    private DurationScroller scroller;
    private long time;

    public BannerComponent(Indicator indicator, ViewPager viewPager, boolean indicatorClickable) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        super(indicator, viewPager, indicatorClickable);
        this.time = 3000L;
        this.onTouchListener = new View.OnTouchListener() { // from class: com.shizhefei.view.indicator.BannerComponent.3
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case 0:
                        BannerComponent.this.handler.removeCallbacksAndMessages(null);
                        break;
                    case 1:
                    case 3:
                        if (BannerComponent.this.isRunning) {
                            BannerComponent.this.handler.removeCallbacksAndMessages(null);
                            BannerComponent.this.handler.sendEmptyMessageDelayed(1, BannerComponent.this.time);
                            break;
                        }
                        break;
                }
                return false;
            }
        };
        this.handler = new AutoPlayHandler(Looper.getMainLooper());
        viewPager.setOnTouchListener(this.onTouchListener);
        initViewPagerScroll();
    }

    private void initViewPagerScroll() throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        try {
            Field mScroller = ViewPager.class.getDeclaredField("mScroller");
            mScroller.setAccessible(true);
            this.scroller = new DurationScroller(this.viewPager.getContext());
            mScroller.set(this.viewPager, this.scroller);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e2) {
            e2.printStackTrace();
        } catch (NoSuchFieldException e3) {
            e3.printStackTrace();
        }
    }

    public void setScrollDuration(int scrollDuration) {
        DurationScroller durationScroller = this.scroller;
        if (durationScroller != null) {
            durationScroller.setScrollDuration(scrollDuration);
        }
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager
    protected void iniOnItemSelectedListener() {
        this.indicatorView.setOnItemSelectListener(new Indicator.OnItemSelectedListener() { // from class: com.shizhefei.view.indicator.BannerComponent.1
            @Override // com.shizhefei.view.indicator.Indicator.OnItemSelectedListener
            public void onItemSelected(View selectItemView, int select, int preSelect) throws Resources.NotFoundException {
                if (BannerComponent.this.viewPager instanceof SViewPager) {
                    BannerComponent bannerComponent = BannerComponent.this;
                    bannerComponent.setCurrentItem(select, ((SViewPager) bannerComponent.viewPager).isCanScroll());
                } else {
                    BannerComponent.this.setCurrentItem(select, true);
                }
            }
        });
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager
    protected void iniOnPageChangeListener() {
        this.viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.shizhefei.view.indicator.BannerComponent.2
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int position) {
                BannerComponent.this.indicatorView.setCurrentItem(BannerComponent.this.mAdapter.getRealPosition(position), true);
                if (BannerComponent.this.onIndicatorPageChangeListener != null) {
                    BannerComponent.this.onIndicatorPageChangeListener.onIndicatorPageChange(BannerComponent.this.indicatorView.getPreSelectItem(), BannerComponent.this.mAdapter.getRealPosition(position));
                }
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                BannerComponent.this.indicatorView.onPageScrolled(BannerComponent.this.mAdapter.getRealPosition(position), positionOffset, positionOffsetPixels);
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int state) {
                BannerComponent.this.indicatorView.onPageScrollStateChanged(state);
            }
        });
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager
    public void setCurrentItem(int item, boolean anim) throws Resources.NotFoundException {
        int add;
        int count = this.mAdapter.getCount();
        if (count > 0) {
            int current = this.viewPager.getCurrentItem();
            int pp = this.mAdapter.getRealPosition(current);
            if (item > pp) {
                add = (item - pp) % count;
            } else {
                int add2 = pp - item;
                add = -(add2 % count);
            }
            if (Math.abs(add) > this.viewPager.getOffscreenPageLimit() && this.viewPager.getOffscreenPageLimit() != count) {
                this.viewPager.setOffscreenPageLimit(count);
            }
            this.viewPager.setCurrentItem(current + add, anim);
            this.indicatorView.setCurrentItem(item, anim);
        }
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager
    public void setAdapter(IndicatorViewPager.IndicatorPagerAdapter adapter) throws Resources.NotFoundException {
        if (!(adapter instanceof IndicatorViewPager.LoopAdapter)) {
            throw new RuntimeException("请设置继承于IndicatorViewPagerAdapter或者IndicatorViewPagerAdapter的adapter");
        }
        IndicatorViewPager.LoopAdapter loopAdapter = (IndicatorViewPager.LoopAdapter) adapter;
        this.mAdapter = loopAdapter;
        loopAdapter.setLoop(true);
        super.setAdapter(adapter);
        int count = this.mAdapter.getCount();
        int center = count > 0 ? 1073741823 - (1073741823 % count) : 1073741823;
        this.viewPager.setCurrentItem(center, false);
    }

    public void setAutoPlayTime(long time) {
        this.time = time;
    }

    public void startAutoPlay() {
        this.isRunning = true;
        this.handler.removeCallbacksAndMessages(null);
        this.handler.sendEmptyMessageDelayed(1, this.time);
    }

    public void stopAutoPlay() {
        this.isRunning = false;
        this.handler.removeCallbacksAndMessages(null);
    }

    private class AutoPlayHandler extends Handler {
        public AutoPlayHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws Resources.NotFoundException {
            super.handleMessage(msg);
            int current = BannerComponent.this.viewPager.getCurrentItem();
            BannerComponent.this.viewPager.setCurrentItem(current + 1, true);
            if (BannerComponent.this.isRunning) {
                BannerComponent.this.handler.sendEmptyMessageDelayed(1, BannerComponent.this.time);
            }
        }
    }
}
