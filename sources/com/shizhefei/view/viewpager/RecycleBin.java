package com.shizhefei.view.viewpager;

import android.os.Build;
import android.util.SparseArray;
import android.view.View;

/* loaded from: classes2.dex */
public class RecycleBin {
    private SparseArray<View> currentScrapViews;
    private SparseArray<View>[] scrapViews;
    private int viewTypeCount;
    private View[] activeViews = new View[0];
    private int[] activeViewTypes = new int[0];

    public void setViewTypeCount(int viewTypeCount) {
        if (viewTypeCount < 1) {
            throw new IllegalArgumentException("Can't have a viewTypeCount < 1");
        }
        SparseArray<View>[] scrapViews = new SparseArray[viewTypeCount];
        for (int i = 0; i < viewTypeCount; i++) {
            scrapViews[i] = new SparseArray<>();
        }
        this.viewTypeCount = viewTypeCount;
        this.currentScrapViews = scrapViews[0];
        this.scrapViews = scrapViews;
    }

    protected boolean shouldRecycleViewType(int viewType) {
        return viewType >= 0;
    }

    View getScrapView(int position, int viewType) {
        if (this.viewTypeCount == 1) {
            return retrieveFromScrap(this.currentScrapViews, position);
        }
        if (viewType < 0) {
            return null;
        }
        SparseArray<View>[] sparseArrayArr = this.scrapViews;
        if (viewType < sparseArrayArr.length) {
            return retrieveFromScrap(sparseArrayArr[viewType], position);
        }
        return null;
    }

    void addScrapView(View scrap, int position, int viewType) {
        if (this.viewTypeCount == 1) {
            this.currentScrapViews.put(position, scrap);
        } else {
            this.scrapViews[viewType].put(position, scrap);
        }
        if (Build.VERSION.SDK_INT >= 14) {
            scrap.setAccessibilityDelegate(null);
        }
    }

    void scrapActiveViews() {
        View[] activeViews = this.activeViews;
        int[] activeViewTypes = this.activeViewTypes;
        boolean multipleScraps = this.viewTypeCount > 1;
        SparseArray<View> scrapViews = this.currentScrapViews;
        int count = activeViews.length;
        for (int i = count - 1; i >= 0; i--) {
            View victim = activeViews[i];
            if (victim != null) {
                int whichScrap = activeViewTypes[i];
                activeViews[i] = null;
                activeViewTypes[i] = -1;
                if (shouldRecycleViewType(whichScrap)) {
                    if (multipleScraps) {
                        scrapViews = this.scrapViews[whichScrap];
                    }
                    scrapViews.put(i, victim);
                    if (Build.VERSION.SDK_INT >= 14) {
                        victim.setAccessibilityDelegate(null);
                    }
                }
            }
        }
        pruneScrapViews();
    }

    private void pruneScrapViews() {
        int maxViews = this.activeViews.length;
        int viewTypeCount = this.viewTypeCount;
        SparseArray<View>[] scrapViews = this.scrapViews;
        for (int i = 0; i < viewTypeCount; i++) {
            SparseArray<View> scrapPile = scrapViews[i];
            int size = scrapPile.size();
            int extras = size - maxViews;
            int size2 = size - 1;
            int j = 0;
            while (j < extras) {
                scrapPile.remove(scrapPile.keyAt(size2));
                j++;
                size2--;
            }
        }
    }

    static View retrieveFromScrap(SparseArray<View> scrapViews, int position) {
        int size = scrapViews.size();
        if (size > 0) {
            for (int i = 0; i < size; i++) {
                int fromPosition = scrapViews.keyAt(i);
                View view = scrapViews.get(fromPosition);
                if (fromPosition == position) {
                    scrapViews.remove(fromPosition);
                    return view;
                }
            }
            int i2 = size - 1;
            View r = scrapViews.valueAt(i2);
            scrapViews.remove(scrapViews.keyAt(i2));
            return r;
        }
        return null;
    }
}
