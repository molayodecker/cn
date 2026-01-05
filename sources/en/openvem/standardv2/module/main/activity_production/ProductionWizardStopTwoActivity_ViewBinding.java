package en.openvem.standardv2.module.main.activity_production;

import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ProductionWizardStopTwoActivity_ViewBinding implements Unbinder {
    private ProductionWizardStopTwoActivity target;

    public ProductionWizardStopTwoActivity_ViewBinding(ProductionWizardStopTwoActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ProductionWizardStopTwoActivity_ViewBinding(ProductionWizardStopTwoActivity target, View source) {
        this.target = target;
        target.production_wizard_step2_skip = (TextView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_skip, "field 'production_wizard_step2_skip'", TextView.class);
        target.production_wizard_step2_stop = (TextView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_stop, "field 'production_wizard_step2_stop'", TextView.class);
        target.machine_test_code_data = (ListView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_data, "field 'machine_test_code_data'", ListView.class);
        target.machine_test_layer = (ListView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_layer, "field 'machine_test_layer'", ListView.class);
        target.machine_test_time = (TextView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_time, "field 'machine_test_time'", TextView.class);
        target.production_wizard_step2_add = (ImageView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_add, "field 'production_wizard_step2_add'", ImageView.class);
        target.production_wizard_step2_reduce = (ImageView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_reduce, "field 'production_wizard_step2_reduce'", ImageView.class);
        target.production_wizard_step2_one_key = (TextView) Utils.findRequiredViewAsType(source, R.id.production_wizard_step2_one_key, "field 'production_wizard_step2_one_key'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ProductionWizardStopTwoActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.production_wizard_step2_skip = null;
        target.production_wizard_step2_stop = null;
        target.machine_test_code_data = null;
        target.machine_test_layer = null;
        target.machine_test_time = null;
        target.production_wizard_step2_add = null;
        target.production_wizard_step2_reduce = null;
        target.production_wizard_step2_one_key = null;
    }
}
