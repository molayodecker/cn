package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetAgeComActivity_ViewBinding implements Unbinder {
    private ItemSetAgeComActivity target;

    public ItemSetAgeComActivity_ViewBinding(ItemSetAgeComActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetAgeComActivity_ViewBinding(ItemSetAgeComActivity target, View source) {
        this.target = target;
        target.item_set_card_set_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_card_set_app_exit, "field 'item_set_card_set_app_exit'", LinearLayout.class);
        target.lv_item_card_set_screen = (ListView) Utils.findRequiredViewAsType(source, R.id.lv_item_card_set_screen, "field 'lv_item_card_set_screen'", ListView.class);
        target.com_title = (TextView) Utils.findRequiredViewAsType(source, R.id.com_title, "field 'com_title'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetAgeComActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_set_card_set_app_exit = null;
        target.lv_item_card_set_screen = null;
        target.com_title = null;
    }
}
