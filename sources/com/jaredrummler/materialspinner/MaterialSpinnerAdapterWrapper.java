package com.jaredrummler.materialspinner;

import android.content.Context;
import android.widget.ListAdapter;

/* loaded from: classes2.dex */
final class MaterialSpinnerAdapterWrapper extends MaterialSpinnerBaseAdapter {
    private final ListAdapter listAdapter;

    public MaterialSpinnerAdapterWrapper(Context context, ListAdapter toWrap) {
        super(context);
        this.listAdapter = toWrap;
    }

    @Override // com.jaredrummler.materialspinner.MaterialSpinnerBaseAdapter, android.widget.Adapter
    public int getCount() {
        return this.listAdapter.getCount() - 1;
    }

    @Override // com.jaredrummler.materialspinner.MaterialSpinnerBaseAdapter, android.widget.Adapter
    public Object getItem(int position) {
        if (position >= getSelectedIndex()) {
            return this.listAdapter.getItem(position + 1);
        }
        return this.listAdapter.getItem(position);
    }

    @Override // com.jaredrummler.materialspinner.MaterialSpinnerBaseAdapter
    public Object get(int position) {
        return this.listAdapter.getItem(position);
    }
}
