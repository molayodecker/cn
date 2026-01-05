package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import en.openvem.standardv2.model.ReplenishmentModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class AdRecycleDataAdapter extends RecyclerView.Adapter<MyViewHolder> {
    private Context context;
    private List<ReplenishmentModel> data;

    public AdRecycleDataAdapter(Context context, List<ReplenishmentModel> data) {
        this.context = context;
        this.data = data;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.context).inflate(R.layout.item_lv_ad_data, parent, false);
        int h = parent.getHeight() / 5;
        view.getLayoutParams().height = h;
        MyViewHolder holder = new MyViewHolder(view);
        int height = parent.getHeight() / 5;
        parent.getWidth();
        return holder;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final MyViewHolder viewHolder, final int i) {
        boolean status = this.data.get(i).isClick();
        String ad_name = this.data.get(i).getName();
        String ad_unit = this.data.get(i).getAd_unit();
        viewHolder.imV_ad_data.setImageBitmap(this.data.get(i).getAd_image());
        if (status) {
            viewHolder.imV_ad_status.setImageResource(R.mipmap.radio_select);
        } else {
            viewHolder.imV_ad_status.setImageResource(R.mipmap.radio_unselect);
        }
        viewHolder.tv_ad_name.setText(ad_name);
        viewHolder.tv_ad_unit.setText(ad_unit);
        viewHolder.imV_ad_status.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.adapter.AdRecycleDataAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean status2 = ((ReplenishmentModel) AdRecycleDataAdapter.this.data.get(i)).isClick();
                if (status2) {
                    viewHolder.imV_ad_status.setImageResource(R.mipmap.radio_unselect);
                    ((ReplenishmentModel) AdRecycleDataAdapter.this.data.get(i)).setClick(false);
                } else {
                    viewHolder.imV_ad_status.setImageResource(R.mipmap.radio_select);
                    ((ReplenishmentModel) AdRecycleDataAdapter.this.data.get(i)).setClick(true);
                }
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.data.size();
    }

    public void addData(int position) {
    }

    public void removeData(int position) {
        this.data.remove(position);
        notifyItemRemoved(position);
        notifyDataSetChanged();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView imV_ad_data;
        ImageView imV_ad_status;
        TextView tv_ad_name;
        TextView tv_ad_unit;

        public MyViewHolder(View view) {
            super(view);
            this.imV_ad_data = (ImageView) view.findViewById(R.id.imV_ad_data);
            this.tv_ad_name = (TextView) view.findViewById(R.id.tv_ad_name);
            this.tv_ad_unit = (TextView) view.findViewById(R.id.tv_ad_unit);
            this.imV_ad_status = (ImageView) view.findViewById(R.id.imV_ad_status);
        }
    }
}
