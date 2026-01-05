package en.openvem.standardv2.module.waimaov3_smoke.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class SmokeStandbyAdapter extends RecyclerView.Adapter<ViewHolder> implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(View view, int tag);
    }

    public SmokeStandbyAdapter(Context context, List<GoodsDataModel> datas) {
        this.context = context;
        this.data = datas;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.context).inflate(R.layout.smoke_waimaov3_standby_item, parent, false);
        view.getLayoutParams().height = parent.getHeight();
        view.getLayoutParams().width = parent.getWidth() / 3;
        if (this.context.getResources().getConfiguration().orientation == 2) {
            view.getLayoutParams().width = parent.getWidth() / 5;
        }
        ViewHolder vh = new ViewHolder(view);
        view.setOnClickListener(this);
        return vh;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        GoodsDataModel item = this.data.get(i);
        String sell_price = item.getDisplay_price();
        String img_url = item.getImage_url();
        Glide.with(viewHolder.itemView.getContext()).load(img_url).into(viewHolder.imV_home_small_goods_image);
        viewHolder.tv_home_small_goods_price.setText(ConfigUtil.currency + sell_price);
        viewHolder.itemView.setTag(Integer.valueOf(i));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.data.size();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        OnItemClickListener onItemClickListener = this.onItemClickListener;
        if (onItemClickListener != null) {
            onItemClickListener.onItemClick(view, ((Integer) view.getTag()).intValue());
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        SimpleDraweeView imV_home_small_goods_image;
        TextView tv_home_small_goods_price;

        public ViewHolder(View itemView) {
            super(itemView);
            this.imV_home_small_goods_image = (SimpleDraweeView) itemView.findViewById(R.id.imV_home_small_goods_image);
            this.tv_home_small_goods_price = (TextView) itemView.findViewById(R.id.tv_goods_price);
        }
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }
}
