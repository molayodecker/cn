package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.sevenheaven.iosswitch.ShSwitchView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetActivity_ViewBinding implements Unbinder {
    private ItemSetActivity target;

    public ItemSetActivity_ViewBinding(ItemSetActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetActivity_ViewBinding(ItemSetActivity target, View source) {
        this.target = target;
        target.item_set_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_app_exit, "field 'item_set_app_exit'", LinearLayout.class);
        target.production_cart_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_cart_switch_view, "field 'production_cart_switch_view'", ShSwitchView.class);
        target.production_standby_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_standby_switch_view, "field 'production_standby_switch_view'", ShSwitchView.class);
        target.production_shipment_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_shipment_switch_view, "field 'production_shipment_switch_view'", ShSwitchView.class);
        target.production_wxpay_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_wxpay_switch_view, "field 'production_wxpay_switch_view'", ShSwitchView.class);
        target.item_catye_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_catye_switch_view, "field 'item_catye_switch_view'", ShSwitchView.class);
        target.production_navigation_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.production_navigation_switch_view, "field 'production_navigation_switch_view'", ShSwitchView.class);
        target.item_set_automatic_scrolling_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_automatic_scrolling_close_switch_view, "field 'item_set_automatic_scrolling_close_switch_view'", ShSwitchView.class);
        target.item_set_product_scrolling_vertical_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_product_scrolling_vertical_close_switch_view, "field 'item_set_product_scrolling_vertical_close_switch_view'", ShSwitchView.class);
        target.item_set_age_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_age_close_switch_view, "field 'item_set_age_close_switch_view'", ShSwitchView.class);
        target.item_set_age_show18 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_age_show18_close, "field 'item_set_age_show18'", ConstraintLayout.class);
        target.item_set_age_show21 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_age_show21_close, "field 'item_set_age_show21'", ConstraintLayout.class);
        target.item_set_language_show = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_language_show, "field 'item_set_language_show'", ConstraintLayout.class);
        target.item_set_age_show18_close = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_age_close_show18_switch_view, "field 'item_set_age_show18_close'", ShSwitchView.class);
        target.item_set_age_show21_close = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_age_close_show21_switch_view, "field 'item_set_age_show21_close'", ShSwitchView.class);
        target.item_set_age_reminder_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_age_reminder_close_switch_view, "field 'item_set_age_reminder_close_switch_view'", ShSwitchView.class);
        target.item_set_age_reminder_show18 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_age_reminder_show18_close, "field 'item_set_age_reminder_show18'", ConstraintLayout.class);
        target.item_set_age_reminder_show21 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_age_reminder_show21_close, "field 'item_set_age_reminder_show21'", ConstraintLayout.class);
        target.item_set_age_reminder_show18_close = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_age_reminder_close_show18_switch_view, "field 'item_set_age_reminder_show18_close'", ShSwitchView.class);
        target.item_set_age_reminder_show21_close = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_age_reminder_close_show21_switch_view, "field 'item_set_age_reminder_show21_close'", ShSwitchView.class);
        target.item_set_adult_verification_function_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_adult_verification_function_switch, "field 'item_set_adult_verification_function_switch'", ShSwitchView.class);
        target.item_set_adult_verification_function18 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_adult_verification_function18, "field 'item_set_adult_verification_function18'", ConstraintLayout.class);
        target.item_set_adult_verification_function18_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_adult_verification_function18_switch, "field 'item_set_adult_verification_function18_switch'", ShSwitchView.class);
        target.item_set_adult_verification_function21 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_adult_verification_function21, "field 'item_set_adult_verification_function21'", ConstraintLayout.class);
        target.item_set_adult_verification_function21_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_adult_verification_function21_switch, "field 'item_set_adult_verification_function21_switch'", ShSwitchView.class);
        target.item_set_drpass_age_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_drpass_age_switch, "field 'item_set_drpass_age_switch'", ShSwitchView.class);
        target.item_set_drpass_age_showphoto_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_drpass_age_showphoto_switch, "field 'item_set_drpass_age_showphoto_switch'", ShSwitchView.class);
        target.item_set_drpass_age_defaultpass_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_drpass_age_defaultpass_switch, "field 'item_set_drpass_age_defaultpass_switch'", ShSwitchView.class);
        target.item_set_ocr_age_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_ocr_age_switch, "field 'item_set_ocr_age_switch'", ShSwitchView.class);
        target.item_set_ocr_age_function18 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_ocr_age_function18, "field 'item_set_ocr_age_function18'", ConstraintLayout.class);
        target.item_set_ocr_age18_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_ocr_age18_switch, "field 'item_set_ocr_age18_switch'", ShSwitchView.class);
        target.item_set_ocr_age_function21 = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_ocr_age_function21, "field 'item_set_ocr_age_function21'", ConstraintLayout.class);
        target.item_set_ocr_age21_switch = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_ocr_age21_switch, "field 'item_set_ocr_age21_switch'", ShSwitchView.class);
        target.item_set_discount_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_discount_close_switch_view, "field 'item_set_discount_close_switch_view'", ShSwitchView.class);
        target.item_set_commodity_music_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_commodity_music_close_switch_view, "field 'item_set_commodity_music_close_switch_view'", ShSwitchView.class);
        target.item_set_finished_music_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_finished_music_close_switch_view, "field 'item_set_finished_music_close_switch_view'", ShSwitchView.class);
        target.item_set_yoti_age_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_yoti_age_close_switch_view, "field 'item_set_yoti_age_close_switch_view'", ShSwitchView.class);
        target.item_set_discount_code_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_discount_code_close_switch_view, "field 'item_set_discount_code_close_switch_view'", ShSwitchView.class);
        target.item_set_blind_box_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_blind_box_close_switch_view, "field 'item_set_blind_box_close_switch_view'", ShSwitchView.class);
        target.item_set_standby_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_set_standby_close_switch_view, "field 'item_set_standby_close_switch_view'", ShSwitchView.class);
        target.item_buy_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_buy_close_switch_view, "field 'item_buy_close_switch_view'", ShSwitchView.class);
        target.item_numericKeypad_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_numericKeypad_close_switch_view, "field 'item_numericKeypad_close_switch_view'", ShSwitchView.class);
        target.item_coinRestriction_close_switch_view = (ShSwitchView) Utils.findRequiredViewAsType(source, R.id.item_coinRestriction_close_switch_view, "field 'item_coinRestriction_close_switch_view'", ShSwitchView.class);
        target.itemViews = Utils.listFilteringNull((ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_shipping_way, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_clean, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_screen, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_driver_serial, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_reset, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_error_goods_clean, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_card_set, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_language, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_product_arrangement, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_pay, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_age_com_set, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_coins, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_papermoney, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_coins_balance, "field 'itemViews'", ConstraintLayout.class), (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.item_set_shopping_cart_max_num, "field 'itemViews'", ConstraintLayout.class));
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_set_app_exit = null;
        target.production_cart_switch_view = null;
        target.production_standby_switch_view = null;
        target.production_shipment_switch_view = null;
        target.production_wxpay_switch_view = null;
        target.item_catye_switch_view = null;
        target.production_navigation_switch_view = null;
        target.item_set_automatic_scrolling_close_switch_view = null;
        target.item_set_product_scrolling_vertical_close_switch_view = null;
        target.item_set_age_close_switch_view = null;
        target.item_set_age_show18 = null;
        target.item_set_age_show21 = null;
        target.item_set_language_show = null;
        target.item_set_age_show18_close = null;
        target.item_set_age_show21_close = null;
        target.item_set_age_reminder_close_switch_view = null;
        target.item_set_age_reminder_show18 = null;
        target.item_set_age_reminder_show21 = null;
        target.item_set_age_reminder_show18_close = null;
        target.item_set_age_reminder_show21_close = null;
        target.item_set_adult_verification_function_switch = null;
        target.item_set_adult_verification_function18 = null;
        target.item_set_adult_verification_function18_switch = null;
        target.item_set_adult_verification_function21 = null;
        target.item_set_adult_verification_function21_switch = null;
        target.item_set_drpass_age_switch = null;
        target.item_set_drpass_age_showphoto_switch = null;
        target.item_set_drpass_age_defaultpass_switch = null;
        target.item_set_ocr_age_switch = null;
        target.item_set_ocr_age_function18 = null;
        target.item_set_ocr_age18_switch = null;
        target.item_set_ocr_age_function21 = null;
        target.item_set_ocr_age21_switch = null;
        target.item_set_discount_close_switch_view = null;
        target.item_set_commodity_music_close_switch_view = null;
        target.item_set_finished_music_close_switch_view = null;
        target.item_set_yoti_age_close_switch_view = null;
        target.item_set_discount_code_close_switch_view = null;
        target.item_set_blind_box_close_switch_view = null;
        target.item_set_standby_close_switch_view = null;
        target.item_buy_close_switch_view = null;
        target.item_numericKeypad_close_switch_view = null;
        target.item_coinRestriction_close_switch_view = null;
        target.itemViews = null;
    }
}
