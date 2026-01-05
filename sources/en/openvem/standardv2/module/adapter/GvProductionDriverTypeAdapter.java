package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import en.openvem.standardv2.model.DriverTypeModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class GvProductionDriverTypeAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private int count;
    private List<DriverTypeModel> data;

    public GvProductionDriverTypeAdapter(Context context) {
        this.context = context;
    }

    public GvProductionDriverTypeAdapter(Context context, List<DriverTypeModel> data) {
        this.context = context;
        this.data = data;
        this.count = data.size();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.count;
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
        int i2 = this.count;
        int i3 = i2 % 3;
        int h = i2 / 3;
        if (i3 != 0) {
            h++;
        }
        int height = viewGroup.getHeight() / h;
        int width = viewGroup.getWidth() / 3;
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.item_gv_production_driver_type, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.gv_production_driver_type_name = (TextView) view.findViewById(R.id.gv_production_driver_type_name);
            view.setTag(viewHolder);
            if (i == 0) {
                viewHolder.gv_production_driver_type_name.setBackgroundResource(R.color.mSlantedBackgroundColor);
                viewHolder.gv_production_driver_type_name.setTextColor(-1);
            }
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        viewHolder.gv_production_driver_type_name.setText(this.data.get(i).getTemplate_name());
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
        TextView gv_production_driver_type_name;

        ViewHolder() {
        }
    }
}
