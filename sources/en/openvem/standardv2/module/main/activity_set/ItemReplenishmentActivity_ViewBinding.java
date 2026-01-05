package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewpager.widget.ViewPager;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.shizhefei.view.indicator.ScrollIndicatorView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemReplenishmentActivity_ViewBinding implements Unbinder {
    private ItemReplenishmentActivity target;

    public ItemReplenishmentActivity_ViewBinding(ItemReplenishmentActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemReplenishmentActivity_ViewBinding(ItemReplenishmentActivity target, View source) {
        this.target = target;
        target.item_replenishment_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_replenishment_app_exit, "field 'item_replenishment_app_exit'", LinearLayout.class);
        target.layer_one_key = (TextView) Utils.findRequiredViewAsType(source, R.id.layer_one_key, "field 'layer_one_key'", TextView.class);
        target.replenishment_sure = (TextView) Utils.findRequiredViewAsType(source, R.id.replenishment_sure, "field 'replenishment_sure'", TextView.class);
        target.ark_one_key = (TextView) Utils.findRequiredViewAsType(source, R.id.ark_one_key, "field 'ark_one_key'", TextView.class);
        target.scrollIndicatorView = (ScrollIndicatorView) Utils.findRequiredViewAsType(source, R.id.item_replenishment_layer_select, "field 'scrollIndicatorView'", ScrollIndicatorView.class);
        target.viewPager = (ViewPager) Utils.findRequiredViewAsType(source, R.id.moretab_viewPager, "field 'viewPager'", ViewPager.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemReplenishmentActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_replenishment_app_exit = null;
        target.layer_one_key = null;
        target.replenishment_sure = null;
        target.ark_one_key = null;
        target.scrollIndicatorView = null;
        target.viewPager = null;
    }
}
