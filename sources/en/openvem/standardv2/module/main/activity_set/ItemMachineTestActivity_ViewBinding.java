package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemMachineTestActivity_ViewBinding implements Unbinder {
    private ItemMachineTestActivity target;

    public ItemMachineTestActivity_ViewBinding(ItemMachineTestActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemMachineTestActivity_ViewBinding(ItemMachineTestActivity target, View source) {
        this.target = target;
        target.item_Machine_test_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_Machine_test_app_exit, "field 'item_Machine_test_app_exit'", LinearLayout.class);
        target.item_machine_code_test = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_machine_code_test, "field 'item_machine_code_test'", LinearLayout.class);
        target.item_machine_platform_test = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_machine_platform_test, "field 'item_machine_platform_test'", LinearLayout.class);
        target.item_internet_test = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_internet_test, "field 'item_internet_test'", LinearLayout.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemMachineTestActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_Machine_test_app_exit = null;
        target.item_machine_code_test = null;
        target.item_machine_platform_test = null;
        target.item_internet_test = null;
    }
}
