package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import en.openvem.standardv2.model.GoodsCodeDataModel;
import en.openvem.standardv2.widget.AnimatorView;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class MachineTestCodeGirdViewAdapter extends BaseAdapter {
    private String TAG = "MachineTestCodeGirdViewAdapter";
    private Context context;
    private List<GoodsCodeDataModel> data;

    public MachineTestCodeGirdViewAdapter(Context context) {
        this.context = context;
    }

    public MachineTestCodeGirdViewAdapter(Context context, List<GoodsCodeDataModel> data) {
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
        int height = viewGroup.getHeight();
        int width = viewGroup.getWidth() / this.data.size();
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.machine_test_code_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.machine_test_code_item = (AnimatorView) view.findViewById(R.id.machine_test_code_item);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        String display_code = this.data.get(i).getDisplay_code();
        viewHolder.machine_test_code_item.setText(display_code);
        int status = this.data.get(i).getStatus();
        switch (status) {
            case 0:
                viewHolder.machine_test_code_item.setBackgroundResource(R.drawable.machine_test_code_press);
                viewHolder.machine_test_code_item.stopMusic();
                break;
            case 1:
                viewHolder.machine_test_code_item.setBackgroundResource(R.drawable.machine_test_code_running_press);
                viewHolder.machine_test_code_item.playMusic();
                break;
            case 2:
                viewHolder.machine_test_code_item.stopMusic();
                viewHolder.machine_test_code_item.setBackgroundResource(R.drawable.machine_test_code_error_press);
                break;
            case 3:
                viewHolder.machine_test_code_item.setBackgroundResource(R.drawable.machine_test_code_running_press);
                viewHolder.machine_test_code_item.stopMusic();
                break;
            case 4:
                viewHolder.machine_test_code_item.setBackgroundResource(R.drawable.machine_test_code_error_press);
                viewHolder.machine_test_code_item.stopMusic();
                break;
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
        AnimatorView machine_test_code_item;

        ViewHolder() {
        }
    }
}
