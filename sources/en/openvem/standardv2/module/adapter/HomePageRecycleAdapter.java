package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;

/* loaded from: classes3.dex */
public class HomePageRecycleAdapter extends RecyclerView.Adapter<HomePageViewHolder> implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private int curIndex;
    private List<GoodsDataModel> data;
    private OnItemClickListener mItemClickListener;
    private int pageSize;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public HomePageRecycleAdapter(Context context, List<GoodsDataModel> data, int curIndex, int pageSize) {
        this.data = data;
        this.curIndex = curIndex;
        this.pageSize = pageSize;
        this.context = context;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        int size = this.data.size();
        int i = this.curIndex + 1;
        int size2 = this.pageSize;
        if (size <= i * size2) {
            size2 = this.data.size() - (this.curIndex * this.pageSize);
        }
        int ret = size2;
        Log.i(this.TAG, "ret:::" + ret);
        return ret;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public HomePageViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(this.context).inflate(R.layout.home_small_page_item, viewGroup, false);
        v.getLayoutParams().height = viewGroup.getHeight() / 4;
        HomePageViewHolder ret = new HomePageViewHolder(v);
        v.setOnClickListener(this);
        return ret;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(HomePageViewHolder viewHolder, int i) throws IOException {
        int i2;
        int pos = i + (this.curIndex * this.pageSize);
        boolean cart_status = this.data.get(pos).getCart_status();
        this.data.get(pos).getCode();
        String display_code = this.data.get(pos).getDisplay_code();
        String goods_name = this.data.get(pos).getGoods_name();
        String sell_price = this.data.get(pos).getSell_price();
        int is_skill = this.data.get(pos).getIs_seckill();
        int stock = this.data.get(pos).getStock();
        int status = this.data.get(pos).getStatus();
        String unit = this.data.get(pos).getGoods_unit_name();
        String http_image_url = this.data.get(pos).getImage_url();
        Log.i(this.TAG, "http_image_url:" + http_image_url + "pos " + pos);
        Uri uri = Uri.parse(http_image_url);
        viewHolder.imV_home_small_goods_image.setImageURI(uri);
        viewHolder.tv_home_small_goods_code.setText(display_code);
        viewHolder.tv_home_small_goods_name.setText(goods_name);
        viewHolder.itemView.setTag(Integer.valueOf(pos));
        if (!TextUtils.isEmpty(unit)) {
            viewHolder.tv_home_small_goods_unit.setText(this.context.getResources().getString(R.string.goods_unit, unit));
        }
        viewHolder.tv_home_small_goods_price.setText(ConfigUtil.currency + sell_price);
        if (is_skill != 1) {
            viewHolder.home_small_slantedTextView.setVisibility(8);
        } else {
            viewHolder.home_small_slantedTextView.setVisibility(0);
            String flash_sale = Language.getProperties_3("flash_sale_" + ConfigUtil.select_Language);
            viewHolder.home_small_slantedTextView.setText(flash_sale);
        }
        if (status == 1) {
            if (stock >= 1) {
                viewHolder.home_page_code_status.setVisibility(8);
                i2 = 0;
            } else {
                viewHolder.home_page_code_status.setVisibility(0);
                viewHolder.home_page_sale_status.setImageResource(R.mipmap.sale_gone);
                i2 = 0;
            }
        } else {
            i2 = 0;
            viewHolder.home_page_code_status.setVisibility(0);
            viewHolder.home_page_sale_status.setImageResource(R.mipmap.sale_error);
        }
        if (!cart_status) {
            viewHolder.imV_home_small_goods_add.setVisibility(8);
        } else {
            viewHolder.imV_home_small_goods_add.setVisibility(i2);
        }
        viewHolder.setPosition(pos, uri);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        OnItemClickListener onItemClickListener = this.mItemClickListener;
        if (onItemClickListener != null) {
            onItemClickListener.onItemClick(((Integer) view.getTag()).intValue());
        }
    }

    public void setItemClickListener(OnItemClickListener itemClickListener) {
        this.mItemClickListener = itemClickListener;
    }
}
