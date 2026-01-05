package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public class VipRechageAdapter extends BaseAdapter {
    private String TAG = "VipRechageAdapter";
    private Context context;
    private List<Map<String, Object>> data;

    public VipRechageAdapter(Context context) {
        this.context = context;
    }

    public VipRechageAdapter(Context context, List<Map<String, Object>> data) {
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
        int height = viewGroup.getHeight() / 2;
        int width = viewGroup.getWidth() / 4;
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.vip_content_racharge_gridview_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.rechage_number = (TextView) view.findViewById(R.id.rechage_number);
            view.setTag(viewHolder);
            Log.e(this.TAG, "i:" + i);
            if (i == 0) {
                viewHolder.rechage_number.setBackgroundResource(R.drawable.roundcorner_2);
                viewHolder.rechage_number.setTextColor(-1);
            }
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        String text = this.context.getString(R.string.money_recharge, (String) this.data.get(i).get("amount"), (String) this.data.get(i).get("give_amount"));
        viewHolder.rechage_number.setText(text);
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
        TextView rechage_number;

        ViewHolder() {
        }
    }
}
