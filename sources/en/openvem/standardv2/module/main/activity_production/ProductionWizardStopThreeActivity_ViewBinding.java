package en.openvem.standardv2.module.main.activity_production;

import android.view.View;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ProductionWizardStopThreeActivity_ViewBinding implements Unbinder {
    private ProductionWizardStopThreeActivity target;

    public ProductionWizardStopThreeActivity_ViewBinding(ProductionWizardStopThreeActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ProductionWizardStopThreeActivity_ViewBinding(ProductionWizardStopThreeActivity target, View source) {
        this.target = target;
        target.production_wizard_step3_retest = (TextView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step3_retest, "field 'production_wizard_step3_retest'", TextView.class);
        target.production_wizard_step3_shipment_confirm = (TextView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step3_shipment_confirm, "field 'production_wizard_step3_shipment_confirm'", TextView.class);
        target.tv_production_wizard_step3_date = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_production_wizard_step3_date, "field 'tv_production_wizard_step3_date'", TextView.class);
        target.tv_production_wizard_step3_model = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_production_wizard_step3_model, "field 'tv_production_wizard_step3_model'", TextView.class);
        target.tv_production_wizard_step3_machine_name = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_production_wizard_step3_machine_name, "field 'tv_production_wizard_step3_machine_name'", TextView.class);
        target.tv_production_wizard_step3_machine_no = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_production_wizard_step3_machine_no, "field 'tv_production_wizard_step3_machine_no'", TextView.class);
        target.tv_production_wizard_step3_code_number = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_production_wizard_step3_code_number, "field 'tv_production_wizard_step3_code_number'", TextView.class);
        target.tv_production_wizard_step3_tem_status = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_production_wizard_step3_tem_status, "field 'tv_production_wizard_step3_tem_status'", TextView.class);
        target.tv_production_wizard_step3_hum_status = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_production_wizard_step3_hum_status, "field 'tv_production_wizard_step3_hum_status'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ProductionWizardStopThreeActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.production_wizard_step3_retest = null;
        target.production_wizard_step3_shipment_confirm = null;
        target.tv_production_wizard_step3_date = null;
        target.tv_production_wizard_step3_model = null;
        target.tv_production_wizard_step3_machine_name = null;
        target.tv_production_wizard_step3_machine_no = null;
        target.tv_production_wizard_step3_code_number = null;
        target.tv_production_wizard_step3_tem_status = null;
        target.tv_production_wizard_step3_hum_status = null;
    }
}
