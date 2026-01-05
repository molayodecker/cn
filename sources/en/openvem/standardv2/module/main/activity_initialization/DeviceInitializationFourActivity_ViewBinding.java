package en.openvem.standardv2.module.main.activity_initialization;

import android.view.View;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class DeviceInitializationFourActivity_ViewBinding implements Unbinder {
    private DeviceInitializationFourActivity target;

    public DeviceInitializationFourActivity_ViewBinding(DeviceInitializationFourActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public DeviceInitializationFourActivity_ViewBinding(DeviceInitializationFourActivity target, View source) {
        this.target = target;
        target.device_initialization_previous = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_previous, "field 'device_initialization_previous'", TextView.class);
        target.device_initialization_complete = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_complete, "field 'device_initialization_complete'", TextView.class);
        target.tv_production_wizard_step3_date = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_date, "field 'tv_production_wizard_step3_date'", TextView.class);
        target.tv_production_wizard_step3_model = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_model, "field 'tv_production_wizard_step3_model'", TextView.class);
        target.tv_production_wizard_step3_machine_name = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_machine_name, "field 'tv_production_wizard_step3_machine_name'", TextView.class);
        target.tv_production_wizard_step3_machine_no = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_machine_no, "field 'tv_production_wizard_step3_machine_no'", TextView.class);
        target.tv_production_wizard_step3_code_number = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_code_number, "field 'tv_production_wizard_step3_code_number'", TextView.class);
        target.tv_production_wizard_step3_tem_status = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_tem_status, "field 'tv_production_wizard_step3_tem_status'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        DeviceInitializationFourActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.device_initialization_previous = null;
        target.device_initialization_complete = null;
        target.tv_production_wizard_step3_date = null;
        target.tv_production_wizard_step3_model = null;
        target.tv_production_wizard_step3_machine_name = null;
        target.tv_production_wizard_step3_machine_no = null;
        target.tv_production_wizard_step3_code_number = null;
        target.tv_production_wizard_step3_tem_status = null;
    }
}
