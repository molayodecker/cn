package en.openvem.standardv2.module.main.activity_initialization;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class DeviceInitializationThreeActivity_ViewBinding implements Unbinder {
    private DeviceInitializationThreeActivity target;

    public DeviceInitializationThreeActivity_ViewBinding(DeviceInitializationThreeActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public DeviceInitializationThreeActivity_ViewBinding(DeviceInitializationThreeActivity target, View source) {
        this.target = target;
        target.device_initialization_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.device_initialization_exit, "field 'device_initialization_exit'", LinearLayout.class);
        target.device_initialization_skip = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_skip, "field 'device_initialization_skip'", TextView.class);
        target.production_wizard_step2_stop = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_stop, "field 'production_wizard_step2_stop'", TextView.class);
        target.machine_test_code_data = (ListView) Utils.findRequiredViewAsType(source, R.id.device_initialization_data, "field 'machine_test_code_data'", ListView.class);
        target.machine_test_layer = (ListView) Utils.findRequiredViewAsType(source, R.id.device_initialization_layer, "field 'machine_test_layer'", ListView.class);
        target.machine_test_time = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_time, "field 'machine_test_time'", TextView.class);
        target.production_wizard_step2_add = (ImageView) Utils.findRequiredViewAsType(source, R.id.device_initialization_add, "field 'production_wizard_step2_add'", ImageView.class);
        target.production_wizard_step2_reduce = (ImageView) Utils.findRequiredViewAsType(source, R.id.device_initialization_reduce, "field 'production_wizard_step2_reduce'", ImageView.class);
        target.production_wizard_step2_one_key = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_test_one_key, "field 'production_wizard_step2_one_key'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        DeviceInitializationThreeActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.device_initialization_exit = null;
        target.device_initialization_skip = null;
        target.production_wizard_step2_stop = null;
        target.machine_test_code_data = null;
        target.machine_test_layer = null;
        target.machine_test_time = null;
        target.production_wizard_step2_add = null;
        target.production_wizard_step2_reduce = null;
        target.production_wizard_step2_one_key = null;
    }
}
