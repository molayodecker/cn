package en.openvem.standardv2.module.waimao;

import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class WaimaoSettlement_ViewBinding implements Unbinder {
    private WaimaoSettlement target;

    public WaimaoSettlement_ViewBinding(WaimaoSettlement target) {
        this(target, target);
    }

    public WaimaoSettlement_ViewBinding(WaimaoSettlement target, View source) {
        this.target = target;
        target.waimao_settlement_exit = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_exit, "field 'waimao_settlement_exit'", ConstraintLayout.class);
        target.waimao_settlement_total_price = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_total_price, "field 'waimao_settlement_total_price'", TextView.class);
        target.waimao_settlement_total_items = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_total_items, "field 'waimao_settlement_total_items'", TextView.class);
        target.waimao_settlement_payment_method = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_method, "field 'waimao_settlement_payment_method'", TextView.class);
        target.waimao_settlement_goods_list = (ListView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_goods_list, "field 'waimao_settlement_goods_list'", ListView.class);
        target.waimao_settlement_payment_time_font = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_time_font, "field 'waimao_settlement_payment_time_font'", TextView.class);
        target.waimao_settlement_cart_subtotal = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_cart_subtotal, "field 'waimao_settlement_cart_subtotal'", TextView.class);
        target.include_waimao_settlement_cash = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.include_waimao_settlement_cash, "field 'include_waimao_settlement_cash'", ConstraintLayout.class);
        target.waimao_settlement_back_text = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_back_text, "field 'waimao_settlement_back_text'", TextView.class);
        target.waimao_settlement_shopping_list = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_shopping_list, "field 'waimao_settlement_shopping_list'", TextView.class);
        target.reppel_total_product_amount = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_total_product_amount, "field 'reppel_total_product_amount'", TextView.class);
        target.reppel_total_pay_amount = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_total_pay_amount, "field 'reppel_total_pay_amount'", TextView.class);
        target.reppel_total_pay = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_total_pay, "field 'reppel_total_pay'", TextView.class);
        target.reppel_total_pay_he = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_total_pay_he, "field 'reppel_total_pay_he'", TextView.class);
        target.reppel_total_pay_amount_he = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_total_pay_amount_he, "field 'reppel_total_pay_amount_he'", TextView.class);
        target.reppel_total_product = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_total_product, "field 'reppel_total_product'", TextView.class);
        target.reppel_discount_amount = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_discount_amount, "field 'reppel_discount_amount'", TextView.class);
        target.reppel_enter_discount_amount = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_enter_discount_amount, "field 'reppel_enter_discount_amount'", TextView.class);
        target.reppel_discount_code = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_discount_code, "field 'reppel_discount_code'", TextView.class);
        target.reppel_discount_ = (TextView) Utils.findRequiredViewAsType(source, R.id.reppel_discount_, "field 'reppel_discount_'", TextView.class);
        target.rappel_add = (ImageView) Utils.findRequiredViewAsType(source, R.id.rappel_add, "field 'rappel_add'", ImageView.class);
        target.waimao_settlement_payment = (TextView[]) Utils.arrayFilteringNull((TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_cash_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_credit_card_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_olpay_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_qr_code_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_easy_card_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_yedpay_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_pos_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_vip_old, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_flb_old, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_khqr_old, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_PickupCode_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_free_receive_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_Fiserv_old, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_aba_old, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_sypay_old, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_smartvend_, "field 'waimao_settlement_payment'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_settlement_payment_wave_, "field 'waimao_settlement_payment'", TextView.class));
        target.waimao_settlement_payment_tv = (TextView[]) Utils.arrayFilteringNull((TextView) Utils.findRequiredViewAsType(source, R.id.tv3, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv4, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv5, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv6, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv7, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv8, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv9, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv10, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv11, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv2, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv1, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv12, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv13, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv14, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv15, "field 'waimao_settlement_payment_tv'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.tv16, "field 'waimao_settlement_payment_tv'", TextView.class));
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        WaimaoSettlement target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.waimao_settlement_exit = null;
        target.waimao_settlement_total_price = null;
        target.waimao_settlement_total_items = null;
        target.waimao_settlement_payment_method = null;
        target.waimao_settlement_goods_list = null;
        target.waimao_settlement_payment_time_font = null;
        target.waimao_settlement_cart_subtotal = null;
        target.include_waimao_settlement_cash = null;
        target.waimao_settlement_back_text = null;
        target.waimao_settlement_shopping_list = null;
        target.reppel_total_product_amount = null;
        target.reppel_total_pay_amount = null;
        target.reppel_total_pay = null;
        target.reppel_total_pay_he = null;
        target.reppel_total_pay_amount_he = null;
        target.reppel_total_product = null;
        target.reppel_discount_amount = null;
        target.reppel_enter_discount_amount = null;
        target.reppel_discount_code = null;
        target.reppel_discount_ = null;
        target.rappel_add = null;
        target.waimao_settlement_payment = null;
        target.waimao_settlement_payment_tv = null;
    }
}
