package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class MachineTestActivity_ViewBinding implements Unbinder {
    private MachineTestActivity target;

    public MachineTestActivity_ViewBinding(MachineTestActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public MachineTestActivity_ViewBinding(MachineTestActivity target, View source) {
        this.target = target;
        target.item_machine_test_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_machine_test_exit, "field 'item_machine_test_exit'", LinearLayout.class);
        target.machine_test_stop = (TextView) Utils.findRequiredViewAsType(source, R.id.machine_test_stop, "field 'machine_test_stop'", TextView.class);
        target.machine_test_add = (ImageView) Utils.findRequiredViewAsType(source, R.id.machine_test_add, "field 'machine_test_add'", ImageView.class);
        target.machine_test_reduce = (ImageView) Utils.findRequiredViewAsType(source, R.id.machine_test_reduce, "field 'machine_test_reduce'", ImageView.class);
        target.machine_test_time = (TextView) Utils.findRequiredViewAsType(source, R.id.machine_test_time, "field 'machine_test_time'", TextView.class);
        target.machine_test_one_key = (TextView) Utils.findRequiredViewAsType(source, R.id.machine_test_one_key, "field 'machine_test_one_key'", TextView.class);
        target.machine_test_code_data = (ListView) Utils.findRequiredViewAsType(source, R.id.machine_test_code_data, "field 'machine_test_code_data'", ListView.class);
        target.machine_test_layer = (ListView) Utils.findRequiredViewAsType(source, R.id.machine_test_layer, "field 'machine_test_layer'", ListView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        MachineTestActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_machine_test_exit = null;
        target.machine_test_stop = null;
        target.machine_test_add = null;
        target.machine_test_reduce = null;
        target.machine_test_time = null;
        target.machine_test_one_key = null;
        target.machine_test_code_data = null;
        target.machine_test_layer = null;
    }
}
