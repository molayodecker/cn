package en.openvem.standardv2.module.adapter.waimao;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class WaimaoSettlementListViewAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;
    private double item_w;

    public WaimaoSettlementListViewAdapter(Context context, double item_w) {
        this.item_w = 0.0d;
        this.context = context;
        this.item_w = item_w;
    }

    public WaimaoSettlementListViewAdapter(Context context, List<GoodsDataModel> data, double item_w) {
        this.item_w = 0.0d;
        this.context = context;
        this.data = data;
        this.item_w = item_w;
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
        double height = viewGroup.getHeight();
        double d = this.item_w;
        Double.isNaN(height);
        int height2 = (int) (height * d);
        int width = viewGroup.getWidth();
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height2);
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.waimao_settlement_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.waimao_home_settlement_goods_image = (SimpleDraweeView) view.findViewById(R.id.waimao_home_settlement_goods_image);
            viewHolder.waimao_home_settlement_goods_code = (TextView) view.findViewById(R.id.waimao_home_settlement_goods_code);
            viewHolder.waimao_home_settlement_goods_name = (TextView) view.findViewById(R.id.waimao_home_settlement_goods_name);
            viewHolder.waimao_home_settlement_goods_num = (TextView) view.findViewById(R.id.waimao_home_settlement_goods_num);
            viewHolder.waimao_home_settlement_goods_price = (TextView) view.findViewById(R.id.waimao_home_settlement_goods_price);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        view.setLayoutParams(param);
        Uri url = Uri.parse(this.data.get(i).getImage_url());
        viewHolder.waimao_home_settlement_goods_price.setText(ConfigUtil.currency + this.data.get(i).getDisplay_price());
        viewHolder.waimao_home_settlement_goods_image.setImageURI(url);
        viewHolder.waimao_home_settlement_goods_name.setText(this.data.get(i).getGoods_name());
        viewHolder.waimao_home_settlement_goods_code.setText(this.data.get(i).getDisplay_code());
        viewHolder.waimao_home_settlement_goods_num.setText("x" + this.data.get(i).getGoods_num());
        return view;
    }

    class ViewHolder {
        TextView waimao_home_settlement_goods_code;
        SimpleDraweeView waimao_home_settlement_goods_image;
        TextView waimao_home_settlement_goods_name;
        TextView waimao_home_settlement_goods_num;
        TextView waimao_home_settlement_goods_price;

        ViewHolder() {
        }
    }

    public void updateData(List<GoodsDataModel> newData) {
        this.data = newData;
        notifyDataSetChanged();
    }
}
