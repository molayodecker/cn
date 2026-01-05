package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemAdActivity_ViewBinding implements Unbinder {
    private ItemAdActivity target;

    public ItemAdActivity_ViewBinding(ItemAdActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemAdActivity_ViewBinding(ItemAdActivity target, View source) {
        this.target = target;
        target.item_ad_update_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_ad_update_exit, "field 'item_ad_update_exit'", LinearLayout.class);
        target.lv_ad_data = (RecyclerView) Utils.findRequiredViewAsType(source, R.id.lv_ad_data, "field 'lv_ad_data'", RecyclerView.class);
        target.btn_ad_delete = (TextView) Utils.findRequiredViewAsType(source, R.id.btn_ad_delete, "field 'btn_ad_delete'", TextView.class);
        target.btn_ad_add = (TextView) Utils.findRequiredViewAsType(source, R.id.btn_ad_add, "field 'btn_ad_add'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemAdActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_ad_update_exit = null;
        target.lv_ad_data = null;
        target.btn_ad_delete = null;
        target.btn_ad_add = null;
    }
}
