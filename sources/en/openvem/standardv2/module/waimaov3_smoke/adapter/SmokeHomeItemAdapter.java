package en.openvem.standardv2.module.waimaov3_smoke.adapter;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class SmokeHomeItemAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;
    private int size;

    public SmokeHomeItemAdapter(Context context) {
        this.context = context;
    }

    public SmokeHomeItemAdapter(Context context, List<GoodsDataModel> data) {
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
        View view2;
        int height = viewGroup.getHeight() / 2;
        int width = viewGroup.getWidth() / 3;
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height);
        if (view == null) {
            View view3 = LayoutInflater.from(this.context).inflate(R.layout.waimaov3_home_item, (ViewGroup) null);
            ViewHolder viewHolder2 = new ViewHolder();
            viewHolder2.imV_home_small_goods_image = (SimpleDraweeView) view3.findViewById(R.id.imV_home_small_goods_image);
            viewHolder2.tv_home_small_goods_code = (TextView) view3.findViewById(R.id.tv_home_small_goods_code);
            viewHolder2.tv_home_small_goods_unit = (TextView) view3.findViewById(R.id.tv_home_small_goods_unit);
            viewHolder2.item_cart_click = (ImageView) view3.findViewById(R.id.item_cart_click);
            viewHolder2.tv_home_small_goods_price = (TextView) view3.findViewById(R.id.tv_home_small_goods_price);
            viewHolder2.tv_home_small_goods_name = (TextView) view3.findViewById(R.id.tv_home_small_goods_name);
            viewHolder2.home_page_code_status = (ConstraintLayout) view3.findViewById(R.id.home_page_code_status);
            viewHolder2.home_page_sale_status = (ImageView) view3.findViewById(R.id.home_page_sale_status);
            view3.setTag(viewHolder2);
            viewHolder = viewHolder2;
            view2 = view3;
        } else {
            viewHolder = (ViewHolder) view.getTag();
            view2 = view;
        }
        try {
            String sell_price = this.data.get(i).getSell_price();
            String goods_name = this.data.get(i).getGoods_name();
            String display_code = this.data.get(i).getDisplay_code();
            int stock = this.data.get(i).getStock();
            String img_url = this.data.get(i).getImage_url();
            Uri url = Uri.parse(img_url);
            viewHolder.imV_home_small_goods_image.setImageURI(url);
            String stock_en = Language.getProperties_3("stock_" + ConfigUtil.select_Language);
            TextView textView = viewHolder.tv_home_small_goods_unit;
            StringBuilder sb = new StringBuilder();
            sb.append(stock_en);
            try {
                sb.append(":");
                sb.append(stock);
                textView.setText(sb.toString());
                String http_image_url = this.data.get(i).getImage_url();
                Uri.parse(http_image_url);
                boolean isHaveGone = this.data.get(i).isHaveGone();
                int status = this.data.get(i).getStatus();
                try {
                    if (status == 1) {
                        if (isHaveGone) {
                            viewHolder.home_page_code_status.setVisibility(0);
                            viewHolder.home_page_sale_status.setImageResource(R.mipmap.sold_out);
                        } else {
                            viewHolder.home_page_code_status.setVisibility(8);
                        }
                    } else {
                        viewHolder.home_page_code_status.setVisibility(0);
                        viewHolder.home_page_sale_status.setImageResource(R.mipmap.suspended);
                    }
                    viewHolder.tv_home_small_goods_price.setText(ConfigUtil.currency + sell_price);
                    Language.getProperties_3("code_" + ConfigUtil.select_Language);
                    viewHolder.tv_home_small_goods_code.setText(display_code);
                    viewHolder.tv_home_small_goods_name.setText(goods_name);
                    Log.e(this.TAG, goods_name);
                } catch (Exception e) {
                    e = e;
                    e.printStackTrace();
                    view2.setLayoutParams(param);
                    return view2;
                }
            } catch (Exception e2) {
                e = e2;
            }
        } catch (Exception e3) {
            e = e3;
        }
        view2.setLayoutParams(param);
        return view2;
    }

    class ViewHolder {
        ConstraintLayout home_page_code_status;
        ImageView home_page_sale_status;
        SimpleDraweeView imV_home_small_goods_image;
        ImageView item_cart_click;
        TextView tv_home_small_goods_code;
        TextView tv_home_small_goods_name;
        TextView tv_home_small_goods_price;
        TextView tv_home_small_goods_unit;

        ViewHolder() {
        }
    }
}
