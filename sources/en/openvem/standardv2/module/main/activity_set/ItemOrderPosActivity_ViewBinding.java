package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemOrderPosActivity_ViewBinding implements Unbinder {
    private ItemOrderPosActivity target;

    public ItemOrderPosActivity_ViewBinding(ItemOrderPosActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemOrderPosActivity_ViewBinding(ItemOrderPosActivity target, View source) {
        this.target = target;
        target.item_order_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_order_app_exit, "field 'item_order_app_exit'", LinearLayout.class);
        target.item_order_list_view = (RecyclerView) Utils.findRequiredViewAsType(source, R.id.item_order_list_view, "field 'item_order_list_view'", RecyclerView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemOrderPosActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_order_app_exit = null;
        target.item_order_list_view = null;
    }
}
