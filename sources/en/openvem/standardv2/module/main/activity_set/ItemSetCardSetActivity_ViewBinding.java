package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetCardSetActivity_ViewBinding implements Unbinder {
    private ItemSetCardSetActivity target;

    public ItemSetCardSetActivity_ViewBinding(ItemSetCardSetActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetCardSetActivity_ViewBinding(ItemSetCardSetActivity target, View source) {
        this.target = target;
        target.item_set_card_set_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_card_set_app_exit, "field 'item_set_card_set_app_exit'", LinearLayout.class);
        target.lv_item_card_set_screen = (ListView) Utils.findRequiredViewAsType(source, R.id.lv_item_card_set_screen, "field 'lv_item_card_set_screen'", ListView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetCardSetActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_set_card_set_app_exit = null;
        target.lv_item_card_set_screen = null;
    }
}
