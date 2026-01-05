package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemAppUpdateActivity_ViewBinding implements Unbinder {
    private ItemAppUpdateActivity target;

    public ItemAppUpdateActivity_ViewBinding(ItemAppUpdateActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemAppUpdateActivity_ViewBinding(ItemAppUpdateActivity target, View source) {
        this.target = target;
        target.item_app_update_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_app_update_exit, "field 'item_app_update_exit'", LinearLayout.class);
        target.tv_app_update_version = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_app_update_version, "field 'tv_app_update_version'", TextView.class);
        target.tv_app_update_date_sure = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_app_update_date_sure, "field 'tv_app_update_date_sure'", TextView.class);
        target.tv_app_update_date = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_app_update_date, "field 'tv_app_update_date'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemAppUpdateActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_app_update_exit = null;
        target.tv_app_update_version = null;
        target.tv_app_update_date_sure = null;
        target.tv_app_update_date = null;
    }
}
