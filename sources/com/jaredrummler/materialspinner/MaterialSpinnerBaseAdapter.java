package com.jaredrummler.materialspinner;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

/* loaded from: classes2.dex */
public abstract class MaterialSpinnerBaseAdapter<T> extends BaseAdapter {
    private final Context context;
    private int selectedIndex;
    private int textColor;

    public abstract T get(int i);

    @Override // android.widget.Adapter
    public abstract int getCount();

    @Override // android.widget.Adapter
    public abstract T getItem(int i);

    public MaterialSpinnerBaseAdapter(Context context) {
        this.context = context;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        TextView textView;
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(this.context);
            convertView = inflater.inflate(R.layout.ms__list_item, parent, false);
            textView = (TextView) convertView.findViewById(R.id.tv_tinted_spinner);
            textView.setTextColor(this.textColor);
            if (Build.VERSION.SDK_INT >= 17) {
                Configuration config = this.context.getResources().getConfiguration();
                if (config.getLayoutDirection() == 1) {
                    textView.setTextDirection(4);
                }
            }
            convertView.setTag(new ViewHolder(textView));
        } else {
            textView = ((ViewHolder) convertView.getTag()).textView;
        }
        textView.setText(getItem(position).toString());
        return convertView;
    }

    public int getSelectedIndex() {
        return this.selectedIndex;
    }

    public void notifyItemSelected(int index) {
        this.selectedIndex = index;
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    protected MaterialSpinnerBaseAdapter<T> setTextColor(int textColor) {
        this.textColor = textColor;
        return this;
    }

    private static class ViewHolder {
        private TextView textView;

        private ViewHolder(TextView textView) {
            this.textView = textView;
        }
    }
}
