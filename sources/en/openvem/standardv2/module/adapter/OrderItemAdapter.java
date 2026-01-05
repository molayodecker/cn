package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.OrderModel;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class OrderItemAdapter extends BaseAdapter {
    private String TAG = "OrderItemAdapter";
    private Context context;
    private List<OrderModel> data;

    public OrderItemAdapter(Context context) {
        this.context = context;
    }

    public OrderItemAdapter(Context context, List<OrderModel> data) {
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
        int height = viewGroup.getHeight() / 20;
        int width = viewGroup.getWidth();
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.item_order_list_view_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.tv_order_no = (TextView) view.findViewById(R.id.tv_order_no);
            viewHolder.tv_code = (TextView) view.findViewById(R.id.tv_code);
            viewHolder.tv_goods = (TextView) view.findViewById(R.id.tv_goods);
            viewHolder.tv_goods_number = (TextView) view.findViewById(R.id.tv_goods_number);
            viewHolder.tv_order_price = (TextView) view.findViewById(R.id.tv_order_price);
            viewHolder.tv_order_pay = (TextView) view.findViewById(R.id.tv_order_pay);
            viewHolder.tv_shipment_status = (TextView) view.findViewById(R.id.tv_shipment_status);
            viewHolder.tv_update_status = (TextView) view.findViewById(R.id.tv_update_status);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        int pos = i + 1;
        viewHolder.tv_order_no.setText(pos + "");
        viewHolder.tv_code.setText(this.data.get(i).getGoods_code());
        viewHolder.tv_goods.setText(this.data.get(i).getGoods_name());
        viewHolder.tv_goods_number.setText(this.data.get(i).getGoods_number() + "");
        viewHolder.tv_order_price.setText(this.data.get(i).getGoods_price());
        String pay_status = this.data.get(i).getPay_status();
        switch (pay_status) {
            case "alipay_wechat":
                viewHolder.tv_order_pay.setText(this.context.getResources().getText(R.string.scan_pay));
                break;
            case "balance":
                viewHolder.tv_order_pay.setText("Member Card");
                break;
            case "cash":
                viewHolder.tv_order_pay.setText("Cash");
                break;
            case "coin":
                viewHolder.tv_order_pay.setText("Coin");
                break;
            case "pickup":
                viewHolder.tv_order_pay.setText("PickUp");
                break;
            case "voucher":
                viewHolder.tv_order_pay.setText("Voucher");
                break;
            case "OLPay":
                viewHolder.tv_order_pay.setText(ConfigUtil.PAY_INTELLA_OLPAY);
                break;
            case "Payment":
                viewHolder.tv_order_pay.setText(ConfigUtil.PAY_INTELLA_PAYMENT);
                break;
            default:
                viewHolder.tv_order_pay.setText("null");
                break;
        }
        int deliver_status = this.data.get(i).getDeliver_status();
        if (deliver_status == 1) {
            viewHolder.tv_shipment_status.setText("Shipped");
            viewHolder.tv_shipment_status.setTextColor(Color.parseColor("#0099FF"));
        } else {
            viewHolder.tv_shipment_status.setText("Unshipped");
            viewHolder.tv_shipment_status.setTextColor(Color.parseColor("#FA513A"));
        }
        int update_status = this.data.get(i).getUpdate_status();
        if (update_status == 1) {
            viewHolder.tv_update_status.setText("Update Failed");
            viewHolder.tv_update_status.setTextColor(Color.parseColor("#FA513A"));
        } else {
            viewHolder.tv_update_status.setText("Updated");
            viewHolder.tv_update_status.setTextColor(Color.parseColor("#0099FF"));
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
        TextView tv_code;
        TextView tv_goods;
        TextView tv_goods_number;
        TextView tv_order_no;
        TextView tv_order_pay;
        TextView tv_order_price;
        TextView tv_shipment_status;
        TextView tv_update_status;

        ViewHolder() {
        }
    }
}
