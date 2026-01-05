package en.openvem.standardv2.ui;

import en.openvem.standardv2.module.adapter.order.SecondaryListAdapter;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderGoodsEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import java.util.List;

/* loaded from: classes3.dex */
public interface ItemOrderView {
    void hide_List_View();

    void initView(String[] names);

    void orderIndicatorViewNotifyDataSetChanged();

    void setItem_order_list_view(List<SecondaryListAdapter.DataTree<OrderMainEnBean, OrderGoodsEnBean>> dts);
}
