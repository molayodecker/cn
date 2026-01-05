package en.openvem.standardv2.module.adapter.order;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import en.openvem.standardv2.module.adapter.order.SecondaryListAdapter;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderGoodsEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class OrderRecyclerAdapter extends SecondaryListAdapter<GroupItemViewHolder, SubItemViewHolder> {
    private Context context;
    private String TAG = getClass().getSimpleName();
    private List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> dts = new ArrayList();

    public OrderRecyclerAdapter(Context context) {
        this.context = context;
    }

    public void setData(List datas) {
        this.dts = datas;
        notifyNewData(datas);
    }

    @Override // en.openvem.standardv2.module.adapter.order.SecondaryListAdapter
    public RecyclerView.ViewHolder groupItemViewHolder(ViewGroup parent) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_list_view_item, parent, false);
        return new GroupItemViewHolder(v);
    }

    @Override // en.openvem.standardv2.module.adapter.order.SecondaryListAdapter
    public RecyclerView.ViewHolder subItemViewHolder(ViewGroup parent) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_list_view_item, parent, false);
        return new SubItemViewHolder(v);
    }

    @Override // en.openvem.standardv2.module.adapter.order.SecondaryListAdapter
    public void onGroupItemBindViewHolder(RecyclerView.ViewHolder holder, int groupItemIndex) {
        String id = (groupItemIndex + 1) + "";
        ((GroupItemViewHolder) holder).tv_order_no.setText(id);
        ((GroupItemViewHolder) holder).tv_code.setText(this.dts.get(groupItemIndex).getGroupItem().getOrder_no());
        String number = this.dts.get(groupItemIndex).getGroupItem().getOrder_number() + "";
        ((GroupItemViewHolder) holder).tv_goods.setText(number);
        String is_cart = this.dts.get(groupItemIndex).getGroupItem().getIs_cart() == 1 ? "yes" : "no";
        ((GroupItemViewHolder) holder).tv_goods_number.setText(is_cart);
        ((GroupItemViewHolder) holder).tv_order_price.setText(this.dts.get(groupItemIndex).getGroupItem().getGoods_pay_price());
        ((GroupItemViewHolder) holder).tv_order_pay.setText(this.dts.get(groupItemIndex).getGroupItem().getPay_status());
        ((GroupItemViewHolder) holder).tv_shipment_status.setText(this.dts.get(groupItemIndex).getGroupItem().getOrder_detailed_time());
        String update_status = this.dts.get(groupItemIndex).getGroupItem().getUpdate_status() == 2 ? "success" : "failure";
        ((GroupItemViewHolder) holder).tv_update_status.setText(update_status);
    }

    @Override // en.openvem.standardv2.module.adapter.order.SecondaryListAdapter
    public void onSubItemBindViewHolder(RecyclerView.ViewHolder holder, int groupItemIndex, int subItemIndex) {
        String id = (groupItemIndex + 1) + "." + (subItemIndex + 1) + "";
        ((SubItemViewHolder) holder).tv_order_no.setText(id);
        String goods_id = this.dts.get(groupItemIndex).getSubItems().get(subItemIndex).getGoods_id() + "";
        ((SubItemViewHolder) holder).tv_code.setText(goods_id);
        String goods_code = this.dts.get(groupItemIndex).getSubItems().get(subItemIndex).getGoods_code();
        ((SubItemViewHolder) holder).tv_goods.setText(goods_code);
        String display_code = this.dts.get(groupItemIndex).getSubItems().get(subItemIndex).getDisplay_code();
        ((SubItemViewHolder) holder).tv_goods_number.setText(display_code);
        String goods_name = this.dts.get(groupItemIndex).getSubItems().get(subItemIndex).getGoods_name();
        ((SubItemViewHolder) holder).tv_order_price.setText(goods_name);
        String goods_price = this.dts.get(groupItemIndex).getSubItems().get(subItemIndex).getGoods_price();
        ((SubItemViewHolder) holder).tv_order_pay.setText(goods_price);
        String goods_number = this.dts.get(groupItemIndex).getSubItems().get(subItemIndex).getGoods_number() + "";
        ((SubItemViewHolder) holder).tv_shipment_status.setText(goods_number);
        String deliver_status = this.dts.get(groupItemIndex).getSubItems().get(subItemIndex).getDeliver_status() == 1 ? "success" : "failure";
        ((SubItemViewHolder) holder).tv_update_status.setText(deliver_status);
    }

    @Override // en.openvem.standardv2.module.adapter.order.SecondaryListAdapter
    public void onGroupItemClick(Boolean isExpand, GroupItemViewHolder holder, int groupItemIndex) {
        Log.i(this.TAG, "group item " + String.valueOf(groupItemIndex) + " is expand " + String.valueOf(isExpand));
    }

    @Override // en.openvem.standardv2.module.adapter.order.SecondaryListAdapter
    public void onSubItemClick(SubItemViewHolder holder, int groupItemIndex, int subItemIndex) {
        Log.i(this.TAG, "sub item " + String.valueOf(subItemIndex) + " in group item " + String.valueOf(groupItemIndex));
    }

    public static class GroupItemViewHolder extends RecyclerView.ViewHolder {
        TextView tv_code;
        TextView tv_goods;
        TextView tv_goods_number;
        TextView tv_order_no;
        TextView tv_order_pay;
        TextView tv_order_price;
        TextView tv_shipment_status;
        TextView tv_update_status;

        public GroupItemViewHolder(View itemView) {
            super(itemView);
            this.tv_order_no = (TextView) itemView.findViewById(R.id.tv_order_no);
            this.tv_code = (TextView) itemView.findViewById(R.id.tv_code);
            this.tv_goods = (TextView) itemView.findViewById(R.id.tv_goods);
            this.tv_goods_number = (TextView) itemView.findViewById(R.id.tv_goods_number);
            this.tv_order_price = (TextView) itemView.findViewById(R.id.tv_order_price);
            this.tv_order_pay = (TextView) itemView.findViewById(R.id.tv_order_pay);
            this.tv_shipment_status = (TextView) itemView.findViewById(R.id.tv_shipment_status);
            this.tv_update_status = (TextView) itemView.findViewById(R.id.tv_update_status);
        }
    }

    public static class SubItemViewHolder extends RecyclerView.ViewHolder {
        TextView tv_code;
        TextView tv_goods;
        TextView tv_goods_number;
        TextView tv_order_no;
        TextView tv_order_pay;
        TextView tv_order_price;
        TextView tv_shipment_status;
        TextView tv_update_status;

        public SubItemViewHolder(View itemView) {
            super(itemView);
            this.tv_order_no = (TextView) itemView.findViewById(R.id.tv_order_no);
            this.tv_code = (TextView) itemView.findViewById(R.id.tv_code);
            this.tv_goods = (TextView) itemView.findViewById(R.id.tv_goods);
            this.tv_goods_number = (TextView) itemView.findViewById(R.id.tv_goods_number);
            this.tv_order_price = (TextView) itemView.findViewById(R.id.tv_order_price);
            this.tv_order_pay = (TextView) itemView.findViewById(R.id.tv_order_pay);
            this.tv_shipment_status = (TextView) itemView.findViewById(R.id.tv_shipment_status);
            this.tv_update_status = (TextView) itemView.findViewById(R.id.tv_update_status);
        }
    }
}
