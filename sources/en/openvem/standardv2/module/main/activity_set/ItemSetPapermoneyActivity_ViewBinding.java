package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetPapermoneyActivity_ViewBinding implements Unbinder {
    private ItemSetPapermoneyActivity target;

    public ItemSetPapermoneyActivity_ViewBinding(ItemSetPapermoneyActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetPapermoneyActivity_ViewBinding(ItemSetPapermoneyActivity target, View source) {
        this.target = target;
        target.lv_item_set_screen = (ListView) Utils.findRequiredViewAsType(source, R.id.lv_item_set_screen, "field 'lv_item_set_screen'", ListView.class);
        target.item_set_screen_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_screen_app_exit, "field 'item_set_screen_app_exit'", LinearLayout.class);
        target.button_Bill_Settings = (Button) Utils.findRequiredViewAsType(source, R.id.button_Bill_Settings, "field 'button_Bill_Settings'", Button.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetPapermoneyActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.lv_item_set_screen = null;
        target.item_set_screen_app_exit = null;
        target.button_Bill_Settings = null;
    }
}
