package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv3.R;
import java.util.List;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes3.dex */
public class HomeGridViewAdapter extends BaseAdapter {
    private Context context;
    private List<GoodsDataModel> data;

    public HomeGridViewAdapter(Context context) {
        this.context = context;
    }

    public HomeGridViewAdapter(Context context, List<GoodsDataModel> data) {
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
        StringBuilder sb;
        int height = viewGroup.getHeight() / 4;
        int width = viewGroup.getWidth() / 8;
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height);
        if (view == null) {
            view2 = LayoutInflater.from(this.context).inflate(R.layout.home_gridview_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            view2.setTag(viewHolder);
            viewHolder.home_goods_image = (SimpleDraweeView) view2.findViewById(R.id.home_goods_image);
            viewHolder.home_goods_price = (TextView) view2.findViewById(R.id.home_goods_price);
            viewHolder.price_home = (ConstraintLayout) view2.findViewById(R.id.price_home);
            viewHolder.error_big_show = (TextView) view2.findViewById(R.id.error_big_show);
            viewHolder.tv_flash = (TextView) view2.findViewById(R.id.tv_flash);
        } else {
            viewHolder = (ViewHolder) view.getTag();
            view2 = view;
        }
        view2.setLayoutParams(param);
        if (i < this.data.size()) {
            Uri uri = Uri.parse(this.data.get(i).getImage_url());
            viewHolder.home_goods_image.setImageURI(uri);
            int status = this.data.get(i).getStatus();
            int is_seckill = this.data.get(i).getIs_seckill();
            if (is_seckill == 1) {
                viewHolder.tv_flash.setVisibility(0);
            } else {
                viewHolder.tv_flash.setVisibility(8);
            }
            if (status == 1) {
                viewHolder.price_home.setVisibility(0);
                viewHolder.error_big_show.setVisibility(8);
                String goods_unit_name = this.data.get(i).getGoods_unit_name();
                if (TextUtils.isEmpty(goods_unit_name)) {
                    sb = new StringBuilder();
                    sb.append("$");
                    sb.append(this.data.get(i).getSell_price());
                } else {
                    sb = new StringBuilder();
                    sb.append("$");
                    sb.append(this.data.get(i).getSell_price());
                    sb.append(MqttTopic.TOPIC_LEVEL_SEPARATOR);
                    sb.append(goods_unit_name);
                }
                String unit = sb.toString();
                viewHolder.home_goods_price.setText(unit);
            } else {
                viewHolder.price_home.setVisibility(8);
                viewHolder.error_big_show.setVisibility(0);
                viewHolder.error_big_show.setText("Stop using");
            }
            int stock = this.data.get(i).getStock();
            if (stock < 1) {
                viewHolder.price_home.setVisibility(8);
                viewHolder.error_big_show.setVisibility(0);
                viewHolder.error_big_show.setText("Has gone");
            }
        }
        return view2;
    }

    class ViewHolder {
        TextView error_big_show;
        SimpleDraweeView home_goods_image;
        TextView home_goods_price;
        ConstraintLayout price_home;
        TextView tv_flash;

        ViewHolder() {
        }
    }
}
