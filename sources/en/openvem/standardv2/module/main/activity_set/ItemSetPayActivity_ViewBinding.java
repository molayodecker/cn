package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.sevenheaven.iosswitch.ShSwitchView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetPayActivity_ViewBinding implements Unbinder {
    private ItemSetPayActivity target;

    public ItemSetPayActivity_ViewBinding(ItemSetPayActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetPayActivity_ViewBinding(ItemSetPayActivity target, View source) {
        this.target = target;
        target.item_set_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_pay_exit, "field 'item_set_app_exit'", LinearLayout.class);
        target.item_set_oly_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_oly_close_switch_view, "field 'item_set_oly_close_switch_view'", ShSwitchView.class);
        target.item_set_pos_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_pos_close_switch_view, "field 'item_set_pos_close_switch_view'", ShSwitchView.class);
        target.item_set_vip_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_vip_close_switch_view, "field 'item_set_vip_close_switch_view'", ShSwitchView.class);
        target.item_set_vip_old_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_vip_old_close_switch_view, "field 'item_set_vip_old_close_switch_view'", ShSwitchView.class);
        target.item_set_flb_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_flb_close_switch_view, "field 'item_set_flb_close_switch_view'", ShSwitchView.class);
        target.item_set_khqr_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_khqr_close_switch_view, "field 'item_set_khqr_close_switch_view'", ShSwitchView.class);
        target.item_set_sypay_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_sypay_close_switch_view, "field 'item_set_sypay_close_switch_view'", ShSwitchView.class);
        target.item_set_aba_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_aba_close_switch_view, "field 'item_set_aba_close_switch_view'", ShSwitchView.class);
        target.item_set_Fiserv_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_Fiserv_close_switch_view, "field 'item_set_Fiserv_close_switch_view'", ShSwitchView.class);
        target.item_set_PickupCode_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_PickupCode_close_switch_view, "field 'item_set_PickupCode_close_switch_view'", ShSwitchView.class);
        target.item_set_free_receive_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_free_receive_close_switch_view, "field 'item_set_free_receive_close_switch_view'", ShSwitchView.class);
        target.item_set_scan_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_scan_close_switch_view, "field 'item_set_scan_close_switch_view'", ShSwitchView.class);
        target.item_set_youyoucard_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_youyoucard_close_switch_view, "field 'item_set_youyoucard_close_switch_view'", ShSwitchView.class);
        target.item_set_cash_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_cash_close_switch_view, "field 'item_set_cash_close_switch_view'", ShSwitchView.class);
        target.item_set_MDB_zero_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_MDB_zero_switch_view, "field 'item_set_MDB_zero_switch_view'", ShSwitchView.class);
        target.item_set_yedpay_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_yedpay_close_switch_view, "field 'item_set_yedpay_close_switch_view'", ShSwitchView.class);
        target.item_set_Smartvend_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_Smartvend_close_switch_view, "field 'item_set_Smartvend_close_switch_view'", ShSwitchView.class);
        target.item_set_wave_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_wave_close_switch_view, "field 'item_set_wave_close_switch_view'", ShSwitchView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetPayActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_set_app_exit = null;
        target.item_set_oly_close_switch_view = null;
        target.item_set_pos_close_switch_view = null;
        target.item_set_vip_close_switch_view = null;
        target.item_set_vip_old_close_switch_view = null;
        target.item_set_flb_close_switch_view = null;
        target.item_set_khqr_close_switch_view = null;
        target.item_set_sypay_close_switch_view = null;
        target.item_set_aba_close_switch_view = null;
        target.item_set_Fiserv_close_switch_view = null;
        target.item_set_PickupCode_close_switch_view = null;
        target.item_set_free_receive_close_switch_view = null;
        target.item_set_scan_close_switch_view = null;
        target.item_set_youyoucard_close_switch_view = null;
        target.item_set_cash_close_switch_view = null;
        target.item_set_MDB_zero_switch_view = null;
        target.item_set_yedpay_close_switch_view = null;
        target.item_set_Smartvend_close_switch_view = null;
        target.item_set_wave_close_switch_view = null;
    }
}
