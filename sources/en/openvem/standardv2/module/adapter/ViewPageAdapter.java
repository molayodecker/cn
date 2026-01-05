package en.openvem.standardv2.module.adapter;

import android.view.View;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import java.util.List;

/* loaded from: classes3.dex */
public class ViewPageAdapter extends PagerAdapter {
    private List<View> mListViews;

    public ViewPageAdapter(List<View> mListViews) {
        this.mListViews = mListViews;
    }

    @Override // androidx.viewpager.widget.PagerAdapter
    public void destroyItem(View arg0, int arg1, Object arg2) {
        if (arg1 < this.mListViews.size()) {
            ((ViewPager) arg0).removeView(this.mListViews.get(arg1));
        }
    }

    @Override // androidx.viewpager.widget.PagerAdapter
    public int getCount() {
        return this.mListViews.size();
    }

    @Override // androidx.viewpager.widget.PagerAdapter
    public Object instantiateItem(View arg0, int arg1) {
        ((ViewPager) arg0).addView(this.mListViews.get(arg1), 0);
        return this.mListViews.get(arg1);
    }

    @Override // androidx.viewpager.widget.PagerAdapter
    public boolean isViewFromObject(View arg0, Object arg1) {
        return arg0 == arg1;
    }

    @Override // androidx.viewpager.widget.PagerAdapter
    public void startUpdate(View arg0) {
    }
}
