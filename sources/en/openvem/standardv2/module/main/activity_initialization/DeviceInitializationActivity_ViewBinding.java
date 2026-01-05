package en.openvem.standardv2.module.main.activity_initialization;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class DeviceInitializationActivity_ViewBinding implements Unbinder {
    private DeviceInitializationActivity target;

    public DeviceInitializationActivity_ViewBinding(DeviceInitializationActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public DeviceInitializationActivity_ViewBinding(DeviceInitializationActivity target, View source) {
        this.target = target;
        target.reboot = (TextView) Utils.findRequiredViewAsType(source, R.id.reboot, "field 'reboot'", TextView.class);
        target.shut_down = (TextView) Utils.findRequiredViewAsType(source, R.id.shut_down, "field 'shut_down'", TextView.class);
        target.device_initialization_qrcode = (ImageView) Utils.findRequiredViewAsType(source, R.id.device_initialization_qrcode, "field 'device_initialization_qrcode'", ImageView.class);
        target.tv_production_wizard_step3_date = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_date, "field 'tv_production_wizard_step3_date'", TextView.class);
        target.tv_production_wizard_step3_model = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_model, "field 'tv_production_wizard_step3_model'", TextView.class);
        target.tv_production_wizard_step3_machine_name = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_machine_name, "field 'tv_production_wizard_step3_machine_name'", TextView.class);
        target.tv_production_wizard_step3_machine_no = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_machine_no, "field 'tv_production_wizard_step3_machine_no'", TextView.class);
        target.tv_production_wizard_step3_code_number = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_code_number, "field 'tv_production_wizard_step3_code_number'", TextView.class);
        target.tv_production_wizard_step3_tem_status = (TextView) Utils.findRequiredViewAsType(source, R.id.device_initialization_tem_status, "field 'tv_production_wizard_step3_tem_status'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        DeviceInitializationActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.reboot = null;
        target.shut_down = null;
        target.device_initialization_qrcode = null;
        target.tv_production_wizard_step3_date = null;
        target.tv_production_wizard_step3_model = null;
        target.tv_production_wizard_step3_machine_name = null;
        target.tv_production_wizard_step3_machine_no = null;
        target.tv_production_wizard_step3_code_number = null;
        target.tv_production_wizard_step3_tem_status = null;
    }
}
