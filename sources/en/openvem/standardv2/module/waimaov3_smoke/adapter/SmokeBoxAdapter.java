package en.openvem.standardv2.module.waimaov3_smoke.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class SmokeBoxAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<CategroyDataModel> data;
    private int size;

    public SmokeBoxAdapter(Context context) {
        this.context = context;
    }

    public SmokeBoxAdapter(Context context, List<CategroyDataModel> data) {
        this.context = context;
        this.data = data;
        this.size = data.size();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.size;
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
        int width = viewGroup.getWidth();
        int height = (width / 23) * 7;
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height);
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.waimaov3_language_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.item_language = (TextView) view.findViewById(R.id.item_language);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        viewHolder.item_language.setText(this.data.get(i).getCategory_name());
        view.setLayoutParams(param);
        return view;
    }

    class ViewHolder {
        TextView item_language;

        ViewHolder() {
        }
    }
}
