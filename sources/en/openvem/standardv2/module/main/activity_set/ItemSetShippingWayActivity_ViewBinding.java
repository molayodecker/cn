package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetShippingWayActivity_ViewBinding implements Unbinder {
    private ItemSetShippingWayActivity target;

    public ItemSetShippingWayActivity_ViewBinding(ItemSetShippingWayActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetShippingWayActivity_ViewBinding(ItemSetShippingWayActivity target, View source) {
        this.target = target;
        target.lv_item_set_shopping_way = (ListView) Utils.findRequiredViewAsType(source, R.id.lv_item_set_shopping_way, "field 'lv_item_set_shopping_way'", ListView.class);
        target.item_set_shopping_way_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_shopping_way_app_exit, "field 'item_set_shopping_way_app_exit'", LinearLayout.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetShippingWayActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.lv_item_set_shopping_way = null;
        target.item_set_shopping_way_app_exit = null;
    }
}
