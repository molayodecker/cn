package en.openvem.standardv2.module.waimaov3_smoke.adapter;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.facebook.common.util.UriUtil;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public class SmokeWaimaoDeliverListViewAdapter extends BaseAdapter {
    private String TAG;
    private Context context;
    private List<Map<String, Object>> data;
    private int deliver_failure_color;
    private int deliver_success_color;

    public SmokeWaimaoDeliverListViewAdapter(Context context) {
        this.TAG = getClass().getSimpleName();
        this.context = context;
    }

    public SmokeWaimaoDeliverListViewAdapter(Context context, List<Map<String, Object>> data) {
        this.TAG = getClass().getSimpleName();
        this.context = context;
        this.deliver_success_color = Color.parseColor("#A6FFFFFF");
        this.deliver_failure_color = Color.parseColor("#FFFF4038");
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
        int width = viewGroup.getWidth();
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height);
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.smoke_waimao_deliver_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.waimao_home_settlement_goods_image = (SimpleDraweeView) view.findViewById(R.id.waimao_home_settlement_goods_image);
            viewHolder.waimao_home_settlement_goods_code = (TextView) view.findViewById(R.id.waimao_home_settlement_goods_code);
            viewHolder.waimao_home_settlement_goods_name = (TextView) view.findViewById(R.id.waimao_home_settlement_goods_name);
            viewHolder.waimao_home_settlement_goods_price = (TextView) view.findViewById(R.id.waimao_home_settlement_goods_price);
            viewHolder.waimao_home_settlement_deliver_status = (TextView) view.findViewById(R.id.waimao_home_settlement_deliver_status);
            viewHolder.waimao_home_settlement_deliver_content = (TextView) view.findViewById(R.id.waimao_home_settlement_deliver_content);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        view.setLayoutParams(param);
        Uri url = Uri.parse((String) this.data.get(i).get(GoodsData.IMAGEURL));
        viewHolder.waimao_home_settlement_goods_price.setText(ConfigUtil.currency + ((String) this.data.get(i).get(GoodsData.SHELLPRICE)));
        viewHolder.waimao_home_settlement_goods_image.setImageURI(url);
        viewHolder.waimao_home_settlement_goods_name.setText((String) this.data.get(i).get("goods_name"));
        viewHolder.waimao_home_settlement_goods_code.setText((String) this.data.get(i).get("display_code"));
        int deliver_status = ((Integer) this.data.get(i).get("deliver_status")).intValue();
        viewHolder.waimao_home_settlement_deliver_content.setText((String) this.data.get(i).get(UriUtil.LOCAL_CONTENT_SCHEME));
        if (deliver_status == 1) {
            viewHolder.waimao_home_settlement_deliver_content.setText("Successful delivery");
            viewHolder.waimao_home_settlement_deliver_content.setTextColor(this.deliver_success_color);
            viewHolder.waimao_home_settlement_deliver_content.setText("");
        } else {
            viewHolder.waimao_home_settlement_deliver_content.setText("Delivery failure");
            viewHolder.waimao_home_settlement_deliver_content.setTextColor(this.deliver_failure_color);
        }
        return view;
    }

    class ViewHolder {
        TextView waimao_home_settlement_deliver_content;
        TextView waimao_home_settlement_deliver_status;
        TextView waimao_home_settlement_goods_code;
        SimpleDraweeView waimao_home_settlement_goods_image;
        TextView waimao_home_settlement_goods_name;
        TextView waimao_home_settlement_goods_price;

        ViewHolder() {
        }
    }
}
