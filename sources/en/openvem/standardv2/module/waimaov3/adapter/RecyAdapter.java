package en.openvem.standardv2.module.waimaov3.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class RecyAdapter extends RecyclerView.Adapter<ViewHolder> implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;
    private OnItemClickListener onItemClickListener;
    private RecyclerView recyclerView;

    public interface OnItemClickListener {
        void onItemClick(View view, int tag);
    }

    public RecyAdapter(Context context, List<GoodsDataModel> datas) {
        this.context = context;
        this.data = datas;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.recyclerView = recyclerView;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.context).inflate(R.layout.waimaov3_home_item, parent, false);
        view.findViewById(R.id.item_cart_click).setVisibility(0);
        TextView tv_home_small_goods_name_ = (TextView) view.findViewById(R.id.tv_home_small_goods_name);
        if (parent.getResources().getConfiguration().orientation == 2) {
            if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_5)) {
                view.getLayoutParams().height = parent.getHeight() / 2;
                view.getLayoutParams().width = parent.getWidth() / 5;
            }
        } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_3)) {
            Log.i("test", "RecyAdapter  parent.getHeight():" + parent.getHeight());
            view.getLayoutParams().height = parent.getHeight() / 2;
            view.getLayoutParams().width = parent.getWidth() / 3;
            Log.i("test", "RecyAdapter  2 parent.getHeight():" + parent.getHeight());
            Log.i("test", "RecyAdapter  view.getLayoutParams().height:" + view.getLayoutParams().height);
        } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_4_5)) {
            view.getLayoutParams().height = parent.getHeight() / 4;
            view.getLayoutParams().width = parent.getWidth() / 5;
            view.findViewById(R.id.item_cart_click).setVisibility(4);
            tv_home_small_goods_name_.setMaxLines(1);
        } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_5_5)) {
            view.getLayoutParams().height = parent.getHeight() / 5;
            view.getLayoutParams().width = parent.getWidth() / 5;
            view.findViewById(R.id.item_cart_click).setVisibility(4);
            tv_home_small_goods_name_.setMaxLines(1);
        }
        ViewHolder vh = new ViewHolder(view);
        view.setOnClickListener(this);
        return vh;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        try {
            GoodsDataModel item = this.data.get(i);
            String sell_price = item.getDisplay_price();
            String goods_name = item.getGoods_name();
            String display_code = item.getDisplay_code();
            boolean isHaveGone = item.isHaveGone();
            int status = item.getStatus();
            Glide.with(viewHolder.itemView.getContext()).load(item.getImage_url()).into(viewHolder.imV_home_small_goods_image);
            int i2 = 0;
            if (status == 1) {
                ConstraintLayout constraintLayout = viewHolder.home_page_code_status;
                if (!isHaveGone) {
                    i2 = 8;
                }
                constraintLayout.setVisibility(i2);
                if (isHaveGone) {
                    viewHolder.home_page_sale_status.setImageResource(R.mipmap.sold_out);
                }
            } else {
                viewHolder.home_page_code_status.setVisibility(0);
                viewHolder.home_page_sale_status.setImageResource(R.mipmap.suspended);
            }
            viewHolder.tv_home_small_goods_price.setText(ConfigUtil.currency + sell_price);
            viewHolder.tv_home_small_goods_code.setText(display_code);
            viewHolder.tv_home_small_goods_name.setText(goods_name);
            ViewGroup.LayoutParams layoutParams = viewHolder.itemView.getLayoutParams();
            RecyclerView recyclerView = this.recyclerView;
            if (recyclerView.getResources().getConfiguration().orientation == 2) {
                if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_5)) {
                    layoutParams.height = recyclerView.getHeight() / 2;
                    layoutParams.width = recyclerView.getWidth() / 5;
                }
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_3)) {
                Log.i("test", "RecyAdapter onBindViewHolder parent.getHeight():" + this.recyclerView.getHeight());
                layoutParams.height = this.recyclerView.getHeight() / 2;
                layoutParams.width = this.recyclerView.getWidth() / 3;
                Log.i("test", "RecyAdapter onBindViewHolder 2 parent.getHeight():" + this.recyclerView.getHeight());
                Log.i("test", "RecyAdapter onBindViewHolder view.getLayoutParams().height:" + layoutParams.height);
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_4_5)) {
                layoutParams.height = recyclerView.getHeight() / 4;
                layoutParams.width = recyclerView.getWidth() / 5;
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_5_5)) {
                layoutParams.height = recyclerView.getHeight() / 5;
                layoutParams.width = recyclerView.getWidth() / 5;
            }
            viewHolder.itemView.setLayoutParams(layoutParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        ConstraintLayout home_page_code_status;
        ImageView home_page_sale_status;
        SimpleDraweeView imV_home_small_goods_image;
        ImageView item_cart_click;
        TextView tv_home_small_goods_code;
        TextView tv_home_small_goods_name;
        TextView tv_home_small_goods_price;
        TextView tv_home_small_goods_unit;

        public ViewHolder(View itemView) {
            super(itemView);
            this.imV_home_small_goods_image = (SimpleDraweeView) itemView.findViewById(R.id.imV_home_small_goods_image);
            this.tv_home_small_goods_code = (TextView) itemView.findViewById(R.id.tv_home_small_goods_code);
            this.tv_home_small_goods_unit = (TextView) itemView.findViewById(R.id.tv_home_small_goods_unit);
            this.item_cart_click = (ImageView) itemView.findViewById(R.id.item_cart_click);
            this.tv_home_small_goods_price = (TextView) itemView.findViewById(R.id.tv_home_small_goods_price);
            this.tv_home_small_goods_name = (TextView) itemView.findViewById(R.id.tv_home_small_goods_name);
            this.home_page_code_status = (ConstraintLayout) itemView.findViewById(R.id.home_page_code_status);
            this.home_page_sale_status = (ImageView) itemView.findViewById(R.id.home_page_sale_status);
        }
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }
}
