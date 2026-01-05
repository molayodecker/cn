package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import en.openvem.standardv2.model.DataStatisticsModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class DataStatisticsItemAdapter extends BaseAdapter {
    private String TAG = "ScreenAdapter";
    private Context context;
    private List<DataStatisticsModel> data;

    public DataStatisticsItemAdapter(Context context) {
        this.context = context;
    }

    public DataStatisticsItemAdapter(Context context, List<DataStatisticsModel> data) {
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
        ViewHolder viewHolder;
        int height = viewGroup.getHeight() / 20;
        int width = viewGroup.getWidth();
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.data_statistics_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.data_statistics_item_code = (TextView) view.findViewById(R.id.data_statistics_item_code);
            viewHolder.data_statistics_item_name = (TextView) view.findViewById(R.id.data_statistics_item_name);
            viewHolder.data_statistics_item_num_today = (TextView) view.findViewById(R.id.data_statistics_item_num_today);
            viewHolder.data_statistics_item_num_month = (TextView) view.findViewById(R.id.data_statistics_item_num_month);
            viewHolder.data_statistics_item_price_month = (TextView) view.findViewById(R.id.data_statistics_item_price_month);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        viewHolder.data_statistics_item_code.setText(this.data.get(i).getDisplay_code());
        viewHolder.data_statistics_item_name.setText(this.data.get(i).getGoods_name());
        viewHolder.data_statistics_item_num_today.setText(this.context.getResources().getString(R.string.update_stock, Integer.valueOf(this.data.get(i).getNum_today())));
        viewHolder.data_statistics_item_num_month.setText(this.context.getResources().getString(R.string.update_stock, Integer.valueOf(this.data.get(i).getNum_month())));
        viewHolder.data_statistics_item_price_month.setText(this.data.get(i).getPrice_month());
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
        TextView data_statistics_item_code;
        TextView data_statistics_item_name;
        TextView data_statistics_item_num_month;
        TextView data_statistics_item_num_today;
        TextView data_statistics_item_price_month;

        ViewHolder() {
        }
    }
}
