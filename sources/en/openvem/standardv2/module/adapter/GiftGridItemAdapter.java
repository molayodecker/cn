package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.widget.SlantedTextView;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class GiftGridItemAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;

    public GiftGridItemAdapter(Context context) {
        this.context = context;
    }

    public GiftGridItemAdapter(Context context, List<GoodsDataModel> data) {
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
        int height = viewGroup.getHeight() / 5;
        int width = viewGroup.getWidth() / 4;
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.gift_gridview_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.gift_goods_code = (TextView) view.findViewById(R.id.gift_goods_code);
            viewHolder.gift_goods_image = (SimpleDraweeView) view.findViewById(R.id.gift_goods_image);
            viewHolder.gift_goods_price = (SlantedTextView) view.findViewById(R.id.gift_goods_price);
            viewHolder.gift_goods_error = (ImageView) view.findViewById(R.id.gift_goods_error);
            viewHolder.gift_goods_error_show = (ConstraintLayout) view.findViewById(R.id.gift_goods_error_show);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        if (i < this.data.size()) {
            this.data.get(i).getCode();
            String price = "￥" + this.data.get(i).getSell_price();
            int stock = this.data.get(i).getStock();
            int status = this.data.get(i).getStatus();
            String uri = this.data.get(i).getImage_url();
            Uri url = Uri.parse(uri);
            String display_code = this.data.get(i).getDisplay_code();
            viewHolder.gift_goods_code.setText(display_code);
            viewHolder.gift_goods_image.setImageURI(url);
            viewHolder.gift_goods_price.setText(price);
            if (status != 1) {
                viewHolder.gift_goods_error_show.setVisibility(0);
                viewHolder.gift_goods_error.setImageResource(R.mipmap.gift_error);
            } else if (stock < 1) {
                viewHolder.gift_goods_error_show.setVisibility(0);
                viewHolder.gift_goods_error.setImageResource(R.mipmap.gift_none);
            } else {
                viewHolder.gift_goods_error_show.setVisibility(8);
            }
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
        TextView gift_goods_code;
        ImageView gift_goods_error;
        ConstraintLayout gift_goods_error_show;
        SimpleDraweeView gift_goods_image;
        SlantedTextView gift_goods_price;

        ViewHolder() {
        }
    }
}
