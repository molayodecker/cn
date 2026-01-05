package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv2.widget.InterView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetInterTestActivity_ViewBinding implements Unbinder {
    private ItemSetInterTestActivity target;

    public ItemSetInterTestActivity_ViewBinding(ItemSetInterTestActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetInterTestActivity_ViewBinding(ItemSetInterTestActivity target, View source) {
        this.target = target;
        target.item_set_inter_test_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_inter_test_app_exit, "field 'item_set_inter_test_app_exit'", LinearLayout.class);
        target.inV_inter_view = (InterView) Utils.findRequiredViewAsType(source, R.id.inV_inter_view, "field 'inV_inter_view'", InterView.class);
        target.tv_inter_restart = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_inter_restart, "field 'tv_inter_restart'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetInterTestActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_set_inter_test_app_exit = null;
        target.inV_inter_view = null;
        target.tv_inter_restart = null;
    }
}
