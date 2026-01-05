package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetProductArrangementActivity_ViewBinding implements Unbinder {
    private ItemSetProductArrangementActivity target;

    public ItemSetProductArrangementActivity_ViewBinding(ItemSetProductArrangementActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetProductArrangementActivity_ViewBinding(ItemSetProductArrangementActivity target, View source) {
        this.target = target;
        target.lv_item_set_ProductArrangement = (ListView) Utils.findRequiredViewAsType(source, R.id.lv_item_set_product_arrangement, "field 'lv_item_set_ProductArrangement'", ListView.class);
        target.item_set_ProductArrangement_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_product_arrangement_app_exit, "field 'item_set_ProductArrangement_app_exit'", LinearLayout.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetProductArrangementActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.lv_item_set_ProductArrangement = null;
        target.item_set_ProductArrangement_app_exit = null;
    }
}
