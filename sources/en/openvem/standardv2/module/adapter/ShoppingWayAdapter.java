package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import en.openvem.standardv2.model.ShoppingWayModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class ShoppingWayAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<ShoppingWayModel> data;

    public ShoppingWayAdapter(Context context) {
        this.context = context;
    }

    public ShoppingWayAdapter(Context context, List<ShoppingWayModel> data) {
        this.context = context;
        this.data = data;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.data.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.data.get(i);
    }

    public void select(int position) {
        if (!this.data.get(position).isSelected()) {
            this.data.get(position).setSelected(true);
            for (int i = 0; i < this.data.size(); i++) {
                if (i != position) {
                    this.data.get(i).setSelected(false);
                }
            }
        }
        notifyDataSetChanged();
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        int height = viewGroup.getHeight() / 20;
        int width = viewGroup.getWidth();
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.shopping_way_listview_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.rb_shopping_way = (ImageView) view.findViewById(R.id.rb_shopping_way);
            viewHolder.tv_shopping_way = (TextView) view.findViewById(R.id.tv_shopping_way);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        viewHolder.tv_shopping_way.setText(this.data.get(i).getTemplate_name());
        if (this.data.get(i).isSelected()) {
            viewHolder.rb_shopping_way.setImageResource(R.mipmap.radio_select);
        } else {
            viewHolder.rb_shopping_way.setImageResource(R.mipmap.radio_unselect);
        }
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
        ImageView rb_shopping_way;
        TextView tv_shopping_way;

        ViewHolder() {
        }
    }
}
