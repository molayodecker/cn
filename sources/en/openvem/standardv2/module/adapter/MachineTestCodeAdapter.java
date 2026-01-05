package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ListAdapter;
import en.openvem.standardv2.model.LayerCodeDataModel;
import en.openvem.standardv2.module.main.activity_initialization.DeviceInitializationThreeActivity;
import en.openvem.standardv2.module.main.activity_production.ProductionWizardStopTwoActivity;
import en.openvem.standardv2.module.main.activity_set.MachineTestActivity;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class MachineTestCodeAdapter extends BaseAdapter {
    private String TAG = "MachineTestCodeAdapter";
    private Context context;
    private int count;
    private List<LayerCodeDataModel> data;
    private MachineTestCodeGirdViewAdapter[] machineTestCodeGirdViewAdapters;

    public MachineTestCodeAdapter(Context context) {
        this.context = context;
    }

    public MachineTestCodeAdapter(Context context, List<LayerCodeDataModel> data) {
        this.context = context;
        this.data = data;
        int size = data.size();
        this.count = size;
        this.machineTestCodeGirdViewAdapters = new MachineTestCodeGirdViewAdapter[size];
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
        int height = viewGroup.getHeight() / this.count;
        int item_count = this.data.get(i).getGoodsDataModels().size();
        int width = (viewGroup.getWidth() / 12) * item_count;
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.machine_test_code_data_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.machine_test_code_data_item = (GridView) view.findViewById(R.id.machine_test_code_data_item);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        this.machineTestCodeGirdViewAdapters[i] = new MachineTestCodeGirdViewAdapter(this.context, this.data.get(i).getGoodsDataModels());
        viewHolder.machine_test_code_data_item.setAdapter((ListAdapter) this.machineTestCodeGirdViewAdapters[i]);
        viewHolder.machine_test_code_data_item.setNumColumns(item_count);
        viewHolder.machine_test_code_data_item.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.adapter.MachineTestCodeAdapter.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view2, int position, long id) {
                if (MachineTestCodeAdapter.this.context instanceof MachineTestActivity) {
                    ((MachineTestActivity) MachineTestCodeAdapter.this.context).startTimer(((LayerCodeDataModel) MachineTestCodeAdapter.this.data.get(i)).getGoodsDataModels().get(position).getCode());
                } else if (MachineTestCodeAdapter.this.context instanceof ProductionWizardStopTwoActivity) {
                    ((ProductionWizardStopTwoActivity) MachineTestCodeAdapter.this.context).startTimer(((LayerCodeDataModel) MachineTestCodeAdapter.this.data.get(i)).getGoodsDataModels().get(position).getCode());
                } else if (MachineTestCodeAdapter.this.context instanceof DeviceInitializationThreeActivity) {
                    ((DeviceInitializationThreeActivity) MachineTestCodeAdapter.this.context).startTimer(((LayerCodeDataModel) MachineTestCodeAdapter.this.data.get(i)).getGoodsDataModels().get(position).getCode());
                }
                Log.i(MachineTestCodeAdapter.this.TAG, "code:" + ((LayerCodeDataModel) MachineTestCodeAdapter.this.data.get(i)).getGoodsDataModels().get(position).getCode());
            }
        });
        AbsListView.LayoutParams params = (AbsListView.LayoutParams) view.getLayoutParams();
        if (params == null) {
            view.setLayoutParams(new AbsListView.LayoutParams(width, height));
        } else {
            params.height = height;
            params.width = width;
        }
        return view;
    }

    @Override // android.widget.BaseAdapter
    public void notifyDataSetChanged() {
        for (int i = 0; i < this.count; i++) {
            MachineTestCodeGirdViewAdapter[] machineTestCodeGirdViewAdapterArr = this.machineTestCodeGirdViewAdapters;
            if (machineTestCodeGirdViewAdapterArr[i] != null) {
                machineTestCodeGirdViewAdapterArr[i].notifyDataSetChanged();
            }
        }
    }

    class ViewHolder {
        GridView machine_test_code_data_item;

        ViewHolder() {
        }
    }
}
