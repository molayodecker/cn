package en.openvem.standardv2.module.main.activity_production;

import android.view.View;
import android.widget.GridView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.sevenheaven.iosswitch.ShSwitchView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ProductionWizardStepOneActivity_ViewBinding implements Unbinder {
    private ProductionWizardStepOneActivity target;

    public ProductionWizardStepOneActivity_ViewBinding(ProductionWizardStepOneActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ProductionWizardStepOneActivity_ViewBinding(ProductionWizardStepOneActivity target, View source) {
        this.target = target;
        target.install_confirm = (TextView) Utils.findRequiredViewAsType(source, R.id.install_confirm, "field 'install_confirm'", TextView.class);
        target.gv_production_driver_type = (GridView) Utils.findRequiredViewAsType(source, R.id.gv_production_driver_type, "field 'gv_production_driver_type'", GridView.class);
        target.gv_production_code_type = (GridView) Utils.findRequiredViewAsType(source, R.id.gv_production_code_type, "field 'gv_production_code_type'", GridView.class);
        target.gv_production_driver_error = (TextView) Utils.findRequiredViewAsType(source, R.id.gv_production_driver_error, "field 'gv_production_driver_error'", TextView.class);
        target.production_tem_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_tem_switch_view, "field 'production_tem_switch_view'", ShSwitchView.class);
        target.production_hum_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_hum_switch_view, "field 'production_hum_switch_view'", ShSwitchView.class);
        target.production_drop_shipment_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_drop_shipment_switch_view, "field 'production_drop_shipment_switch_view'", ShSwitchView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ProductionWizardStepOneActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.install_confirm = null;
        target.gv_production_driver_type = null;
        target.gv_production_code_type = null;
        target.gv_production_driver_error = null;
        target.production_tem_switch_view = null;
        target.production_hum_switch_view = null;
        target.production_drop_shipment_switch_view = null;
    }
}
