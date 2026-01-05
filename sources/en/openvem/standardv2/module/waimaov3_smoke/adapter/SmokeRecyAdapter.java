package en.openvem.standardv2.module.waimaov3_smoke.adapter;

import android.content.Context;
import android.text.TextUtils;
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
public class SmokeRecyAdapter extends RecyclerView.Adapter<ViewHolder> implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;
    private OnItemClickListener onItemClickListener;
    private RecyclerView recyclerView;

    public interface OnItemClickListener {
        void onItemClick(View view, int tag);
    }

    public SmokeRecyAdapter(Context context, List<GoodsDataModel> datas) {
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
        View view = LayoutInflater.from(this.context).inflate(R.layout.waimaov3_smoke_home_item, parent, false);
        if (parent.getResources().getConfiguration().orientation == 2) {
            if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_5)) {
                view.getLayoutParams().height = parent.getHeight() / 2;
                view.getLayoutParams().width = parent.getWidth() / 5;
            }
        } else {
            view.findViewById(R.id.smoke_item_buy).setVisibility(0);
            TextView tv_home_small_goods_name_ = (TextView) view.findViewById(R.id.tv_home_small_goods_name);
            if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_3)) {
                view.getLayoutParams().height = parent.getHeight() / 2;
                view.getLayoutParams().width = parent.getWidth() / 3;
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_4_5)) {
                view.getLayoutParams().height = parent.getHeight() / 4;
                view.getLayoutParams().width = parent.getWidth() / 5;
                view.findViewById(R.id.smoke_item_buy).setVisibility(4);
                tv_home_small_goods_name_.setMaxLines(1);
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_5_5)) {
                view.getLayoutParams().height = parent.getHeight() / 5;
                view.getLayoutParams().width = parent.getWidth() / 5;
                view.findViewById(R.id.smoke_item_buy).setVisibility(4);
                tv_home_small_goods_name_.setMaxLines(1);
            }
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
            String limit_age = item.getLimit_age();
            String img_url = item.getImage_url();
            Glide.with(viewHolder.itemView.getContext()).load(img_url).into(viewHolder.imV_home_small_goods_image);
            handleLimitAge(viewHolder, limit_age);
            handleStockStatus(viewHolder, item);
            viewHolder.tv_home_small_goods_price.setText(ConfigUtil.currency + sell_price);
            viewHolder.tv_home_small_goods_code.setText(display_code);
            viewHolder.tv_home_small_goods_name.setText(goods_name);
            viewHolder.itemView.setTag(Integer.valueOf(i));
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
    }

    private void handleLimitAge(ViewHolder viewHolder, String limit_age) {
        int ageResId;
        if (TextUtils.isEmpty(limit_age)) {
            viewHolder.smoke_age.setVisibility(8);
            return;
        }
        switch (limit_age) {
            case "15":
                ageResId = R.drawable.smoke_15;
                break;
            case "16":
                ageResId = R.drawable.smoke_16;
                break;
            case "17":
                ageResId = R.drawable.smoke_17;
                break;
            case "18":
                ageResId = R.drawable.smoke_18;
                break;
            case "19":
                ageResId = R.drawable.smoke_19;
                break;
            case "20":
                ageResId = R.drawable.smoke_20;
                break;
            case "21":
                ageResId = R.drawable.smoke_21;
                break;
            case "22":
                ageResId = R.drawable.smoke_22;
                break;
            default:
                ageResId = 0;
                break;
        }
        if (ageResId != 0) {
            viewHolder.smoke_age.setImageResource(ageResId);
            viewHolder.smoke_age.setVisibility(0);
        } else {
            viewHolder.smoke_age.setVisibility(8);
        }
    }

    private void handleStockStatus(ViewHolder viewHolder, GoodsDataModel item) {
        boolean isHaveGone = item.isHaveGone();
        int status = item.getStatus();
        if (status != 1) {
            viewHolder.home_page_code_status.setVisibility(0);
            viewHolder.home_page_sale_status.setImageResource(R.mipmap.smoke_suspended);
        } else if (isHaveGone) {
            viewHolder.home_page_code_status.setVisibility(0);
            viewHolder.home_page_sale_status.setImageResource(R.mipmap.smoke_slod_out);
        } else {
            viewHolder.home_page_code_status.setVisibility(8);
        }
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
        ImageView smoke_age;
        TextView tv_home_small_goods_code;
        TextView tv_home_small_goods_name;
        TextView tv_home_small_goods_price;
        TextView tv_home_small_goods_unit;

        public ViewHolder(View itemView) {
            super(itemView);
            this.imV_home_small_goods_image = (SimpleDraweeView) itemView.findViewById(R.id.imV_home_small_goods_image);
            this.tv_home_small_goods_code = (TextView) itemView.findViewById(R.id.tv_home_small_goods_code);
            this.tv_home_small_goods_unit = (TextView) itemView.findViewById(R.id.tv_home_small_goods_unit);
            this.tv_home_small_goods_price = (TextView) itemView.findViewById(R.id.tv_home_small_goods_price);
            this.tv_home_small_goods_name = (TextView) itemView.findViewById(R.id.tv_home_small_goods_name);
            this.home_page_code_status = (ConstraintLayout) itemView.findViewById(R.id.home_page_code_status);
            this.home_page_sale_status = (ImageView) itemView.findViewById(R.id.home_page_sale_status);
            this.smoke_age = (ImageView) itemView.findViewById(R.id.smoke_age);
        }
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }
}
