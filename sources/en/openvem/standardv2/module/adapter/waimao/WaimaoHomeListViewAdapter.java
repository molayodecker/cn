package en.openvem.standardv2.module.adapter.waimao;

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
public class WaimaoHomeListViewAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<CategroyDataModel> data;

    public WaimaoHomeListViewAdapter(Context context) {
        this.context = context;
    }

    public WaimaoHomeListViewAdapter(Context context, List<CategroyDataModel> data) {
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
        int height = viewGroup.getHeight() / 10;
        int width = viewGroup.getWidth();
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height);
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.waimao_home_list_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.waimao_home_catyename = (TextView) view.findViewById(R.id.waimao_home_catyename);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        view.setLayoutParams(param);
        viewHolder.waimao_home_catyename.setText(this.data.get(i).getCategory_name());
        boolean select = this.data.get(i).isSelect();
        if (select) {
            viewHolder.waimao_home_catyename.setBackgroundResource(R.drawable.waimao_roundcorner13_full_dark_blue_press);
            viewHolder.waimao_home_catyename.setTextColor(this.context.getResources().getColor(R.color.w_textColor_blue));
        } else {
            viewHolder.waimao_home_catyename.setBackgroundResource(R.drawable.waimao_roundcorner13_full_white_press);
            viewHolder.waimao_home_catyename.setTextColor(this.context.getResources().getColor(R.color.w_textColor));
        }
        return view;
    }

    class ViewHolder {
        TextView waimao_home_catyename;

        ViewHolder() {
        }
    }
}
