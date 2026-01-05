package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import en.openvem.standardv2.model.LayerCodeDataModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class MachineTestCodeLayerAdapter extends BaseAdapter {
    private String TAG = "MachineTestCodeLayerAdapter";
    private Context context;
    private int count;
    private List<LayerCodeDataModel> data;

    public MachineTestCodeLayerAdapter(Context context) {
        this.context = context;
    }

    public MachineTestCodeLayerAdapter(Context context, List<LayerCodeDataModel> data) {
        this.context = context;
        this.data = data;
        this.count = data.size();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.data.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return Integer.valueOf(this.count);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        int height = viewGroup.getHeight() / this.count;
        int width = viewGroup.getWidth();
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.machine_test_code_layer_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.machine_test_code_layer_item = (TextView) view.findViewById(R.id.machine_test_code_layer_item);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        viewHolder.machine_test_code_layer_item.setText(this.context.getString(R.string.r_layer_code, Integer.valueOf(this.data.get(i).getLayer())));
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
        TextView machine_test_code_layer_item;

        ViewHolder() {
        }
    }
}
