package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class ViewPageListViewItemAdapter extends BaseAdapter {
    private String TAG = "ViewPageListViewItemAdapter";
    private Context context;
    private List<GoodsDataModel> data;

    public ViewPageListViewItemAdapter(Context context) {
        this.context = context;
    }

    public ViewPageListViewItemAdapter(Context context, List<GoodsDataModel> data) {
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

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        View view2;
        final ViewHolder viewHolder;
        int height = viewGroup.getHeight() / 8;
        int width = viewGroup.getWidth();
        if (view == null) {
            View view3 = LayoutInflater.from(this.context).inflate(R.layout.view_pager_listview_item, (ViewGroup) null);
            ViewHolder viewHolder2 = new ViewHolder();
            viewHolder2.view_pager_item_code = (TextView) view3.findViewById(R.id.view_pager_item_code);
            viewHolder2.view_pager_item_image = (SimpleDraweeView) view3.findViewById(R.id.view_pager_item_image);
            viewHolder2.view_pager_item_name = (TextView) view3.findViewById(R.id.view_pager_item_name);
            viewHolder2.view_pager_item_stock = (TextView) view3.findViewById(R.id.view_pager_item_stock);
            viewHolder2.view_pager_item_time = (TextView) view3.findViewById(R.id.view_pager_item_time);
            viewHolder2.view_pager_item_volume = (TextView) view3.findViewById(R.id.view_pager_item_volume);
            viewHolder2.view_pager_item_add = (ImageView) view3.findViewById(R.id.view_pager_item_add);
            viewHolder2.view_pager_item_reduce = (ImageView) view3.findViewById(R.id.view_pager_item_reduce);
            viewHolder2.view_pager_item_update_stock = (TextView) view3.findViewById(R.id.view_pager_item_update_stock);
            viewHolder2.view_pager_item_o_stock = (TextView) view3.findViewById(R.id.view_pager_item_o_stock);
            viewHolder2.view_pager_item_r_num = (TextView) view3.findViewById(R.id.view_pager_item_r_num);
            view3.setTag(viewHolder2);
            view2 = view3;
            viewHolder = viewHolder2;
        } else {
            view2 = view;
            viewHolder = (ViewHolder) view.getTag();
        }
        this.data.get(i).getCode();
        String display_code = this.data.get(i).getDisplay_code();
        String goods_name = this.data.get(i).getGoods_name();
        final int stock = this.data.get(i).getStock();
        int o_stock = this.data.get(i).getOriginal_stock();
        final int volume = this.data.get(i).getVolume();
        String image_url = this.data.get(i).getImage_url();
        int update_stock = this.data.get(i).getUpdate_stock();
        Uri url = Uri.parse(image_url);
        viewHolder.view_pager_item_code.setText(display_code);
        viewHolder.view_pager_item_image.setImageURI(url);
        viewHolder.view_pager_item_name.setText(goods_name);
        viewHolder.view_pager_item_stock.setText(this.context.getString(R.string.o_stock, Integer.valueOf(stock)));
        viewHolder.view_pager_item_o_stock.setText(this.context.getString(R.string.r_stock, Integer.valueOf(o_stock)));
        int r_num = stock - o_stock;
        viewHolder.view_pager_item_r_num.setText(this.context.getString(R.string.r_num, Integer.valueOf(r_num)));
        viewHolder.view_pager_item_volume.setText(this.context.getString(R.string.r_volume, Integer.valueOf(volume)));
        viewHolder.view_pager_item_update_stock.setText(this.context.getString(R.string.update_stock, Integer.valueOf(update_stock)));
        viewHolder.view_pager_item_reduce.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.adapter.ViewPageListViewItemAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int update_stock2 = ((GoodsDataModel) ViewPageListViewItemAdapter.this.data.get(i)).getUpdate_stock();
                int stock_after = stock + update_stock2;
                if (stock_after <= 0) {
                    ToastUtil.showToast(ViewPageListViewItemAdapter.this.context, "You can't go below 0 minus inventory");
                    return;
                }
                int update_stock3 = update_stock2 - 1;
                ((GoodsDataModel) ViewPageListViewItemAdapter.this.data.get(i)).setUpdate_stock(update_stock3);
                viewHolder.view_pager_item_update_stock.setText(ViewPageListViewItemAdapter.this.context.getString(R.string.update_stock, Integer.valueOf(update_stock3)));
            }
        });
        final ViewHolder viewHolder3 = viewHolder;
        viewHolder.view_pager_item_add.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.adapter.ViewPageListViewItemAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int update_stock2 = ((GoodsDataModel) ViewPageListViewItemAdapter.this.data.get(i)).getUpdate_stock();
                int stock_after = stock + update_stock2;
                if (stock_after >= volume) {
                    ToastUtil.showToast(ViewPageListViewItemAdapter.this.context, "Inventory cannot exceed capacity");
                    return;
                }
                int update_stock3 = update_stock2 + 1;
                ((GoodsDataModel) ViewPageListViewItemAdapter.this.data.get(i)).setUpdate_stock(update_stock3);
                viewHolder3.view_pager_item_update_stock.setText(ViewPageListViewItemAdapter.this.context.getString(R.string.update_stock, Integer.valueOf(update_stock3)));
            }
        });
        AbsListView.LayoutParams params = (AbsListView.LayoutParams) view2.getLayoutParams();
        if (params == null) {
            view2.setLayoutParams(new AbsListView.LayoutParams(width, height));
        } else {
            params.height = height;
            params.width = width;
        }
        return view2;
    }

    class ViewHolder {
        ImageView view_pager_item_add;
        TextView view_pager_item_code;
        SimpleDraweeView view_pager_item_image;
        TextView view_pager_item_name;
        TextView view_pager_item_o_stock;
        TextView view_pager_item_r_num;
        ImageView view_pager_item_reduce;
        TextView view_pager_item_stock;
        TextView view_pager_item_time;
        TextView view_pager_item_update_stock;
        TextView view_pager_item_volume;

        ViewHolder() {
        }
    }
}
