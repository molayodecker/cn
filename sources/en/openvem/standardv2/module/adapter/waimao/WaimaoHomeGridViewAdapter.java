package en.openvem.standardv2.module.adapter.waimao;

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
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class WaimaoHomeGridViewAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;

    public WaimaoHomeGridViewAdapter(Context context) {
        this.context = context;
    }

    public WaimaoHomeGridViewAdapter(Context context, List<GoodsDataModel> data) {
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
        View view2;
        int height = viewGroup.getHeight() / 4;
        int width = viewGroup.getWidth() / 4;
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height);
        if (view == null) {
            view2 = LayoutInflater.from(this.context).inflate(R.layout.waimao_home_page_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            view2.setTag(viewHolder);
            viewHolder.waimao_home_small_goods_image = (SimpleDraweeView) view2.findViewById(R.id.waimao_home_small_goods_image);
            viewHolder.waimao_home_item_goods_code = (TextView) view2.findViewById(R.id.waimao_home_item_goods_code);
            viewHolder.waimao_home_small_goods_name = (TextView) view2.findViewById(R.id.waimao_home_small_goods_name);
            viewHolder.waimao_home_small_goods_price = (TextView) view2.findViewById(R.id.waimao_home_small_goods_price);
            viewHolder.home_page_code_status = (ConstraintLayout) view2.findViewById(R.id.home_page_code_status);
            viewHolder.home_page_sale_status = (ImageView) view2.findViewById(R.id.home_page_sale_status);
        } else {
            viewHolder = (ViewHolder) view.getTag();
            view2 = view;
        }
        view2.setLayoutParams(param);
        String display_code = this.data.get(i).getDisplay_code();
        String goods_name = this.data.get(i).getGoods_name();
        String display_price = this.data.get(i).getDisplay_price();
        String http_image_url = this.data.get(i).getImage_url();
        Log.i(this.TAG, "http_image_url:" + http_image_url + "pos " + i);
        Uri uri = Uri.parse(http_image_url);
        viewHolder.waimao_home_small_goods_image.setImageURI(uri);
        viewHolder.waimao_home_item_goods_code.setText(display_code);
        viewHolder.waimao_home_small_goods_name.setText(goods_name);
        viewHolder.waimao_home_small_goods_price.setText(ConfigUtil.currency + display_price);
        this.data.get(i).getStock();
        boolean isHaveGone = this.data.get(i).isHaveGone();
        int status = this.data.get(i).getStatus();
        if (status == 1) {
            if (isHaveGone) {
                viewHolder.home_page_code_status.setVisibility(0);
                viewHolder.home_page_sale_status.setImageResource(R.mipmap.sale_gone);
            } else {
                viewHolder.home_page_code_status.setVisibility(8);
            }
        } else {
            viewHolder.home_page_code_status.setVisibility(0);
            viewHolder.home_page_sale_status.setImageResource(R.mipmap.sale_error);
        }
        return view2;
    }

    class ViewHolder {
        ConstraintLayout home_page_code_status;
        ImageView home_page_sale_status;
        TextView waimao_home_item_goods_code;
        SimpleDraweeView waimao_home_small_goods_image;
        TextView waimao_home_small_goods_name;
        TextView waimao_home_small_goods_price;

        ViewHolder() {
        }
    }
}
