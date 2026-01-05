package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import en.openvem.standardv2.model.SetModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class SetGridViewItemAdapter extends BaseAdapter {
    private String TAG = "SetGridViewItemAdapter";
    private Context context;
    private int curIndex;
    List<SetModel> data;
    private int pageSize;

    public SetGridViewItemAdapter(Context context) {
        this.context = context;
    }

    public SetGridViewItemAdapter(Context context, List<SetModel> data, int curIndex, int pageSize) {
        this.context = context;
        this.data = data;
        this.curIndex = curIndex;
        this.pageSize = pageSize;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        int size = this.data.size();
        int i = this.curIndex + 1;
        int i2 = this.pageSize;
        return size > i * i2 ? i2 : this.data.size() - (this.curIndex * this.pageSize);
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.data.get((this.curIndex * this.pageSize) + i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return (this.curIndex * this.pageSize) + i;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        int height = viewGroup.getHeight() / 3;
        int width = viewGroup.getWidth() / 3;
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.set_gridview_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.imV_set_item = (ImageView) view.findViewById(R.id.imV_set_item);
            viewHolder.tv_set_item = (TextView) view.findViewById(R.id.tv_set_item);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        int pos = (this.curIndex * this.pageSize) + i;
        viewHolder.imV_set_item.setImageResource(this.data.get(pos).getImageId());
        viewHolder.tv_set_item.setText(this.data.get(pos).getText());
        AbsListView.LayoutParams params = (AbsListView.LayoutParams) view.getLayoutParams();
        if (params == null) {
            view.setLayoutParams(new AbsListView.LayoutParams(width, height));
        } else {
            params.height = height;
            params.width = width;
        }
        return view;
    }

    class ViewHolder {
        ImageView imV_set_item;
        TextView tv_set_item;

        ViewHolder() {
        }
    }
}
