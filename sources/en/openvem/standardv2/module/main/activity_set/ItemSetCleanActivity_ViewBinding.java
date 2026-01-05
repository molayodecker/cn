package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemSetCleanActivity_ViewBinding implements Unbinder {
    private ItemSetCleanActivity target;

    public ItemSetCleanActivity_ViewBinding(ItemSetCleanActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemSetCleanActivity_ViewBinding(ItemSetCleanActivity target, View source) {
        this.target = target;
        target.item_set_clean_app_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_set_clean_app_exit, "field 'item_set_clean_app_exit'", LinearLayout.class);
        target.ll_ad_data_clean = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.ll_ad_data_clean, "field 'll_ad_data_clean'", LinearLayout.class);
        target.ll_ad_data_clean_size = (TextView) Utils.findRequiredViewAsType(source, R.id.ll_ad_data_clean_size, "field 'll_ad_data_clean_size'", TextView.class);
        target.ll_ad_photo_clean = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.ll_ad_photo_clean, "field 'll_ad_photo_clean'", LinearLayout.class);
        target.ll_goods_photo_clean = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.ll_goods_photo_clean, "field 'll_goods_photo_clean'", LinearLayout.class);
        target.ll_log_clean = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.ll_log_clean, "field 'll_log_clean'", LinearLayout.class);
        target.ll_log_clean_size = (TextView) Utils.findRequiredViewAsType(source, R.id.ll_log_clean_size, "field 'll_log_clean_size'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemSetCleanActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_set_clean_app_exit = null;
        target.ll_ad_data_clean = null;
        target.ll_ad_data_clean_size = null;
        target.ll_ad_photo_clean = null;
        target.ll_goods_photo_clean = null;
        target.ll_log_clean = null;
        target.ll_log_clean_size = null;
    }
}
