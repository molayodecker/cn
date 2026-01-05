package en.openvem.standardv2.module.waimaov3_smoke;

import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class SmokeWaimaoV3Home_ViewBinding implements Unbinder {
    private SmokeWaimaoV3Home target;

    public SmokeWaimaoV3Home_ViewBinding(SmokeWaimaoV3Home target) {
        this(target, target);
    }

    public SmokeWaimaoV3Home_ViewBinding(SmokeWaimaoV3Home target, View source) {
        this.target = target;
        target.waimaov3_catye = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.waimaov3_catye, "field 'waimaov3_catye'", ConstraintLayout.class);
        target.device166_reconnaissance = (TextView) Utils.findRequiredViewAsType(source, R.id.device166_reconnaissance, "field 'device166_reconnaissance'", TextView.class);
        target.waimao_home_catyename_all = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_catyename_all, "field 'waimao_home_catyename_all'", TextView.class);
        target.waimaov3_language = (TextView) Utils.findRequiredViewAsType(source, R.id.waimaov3_language, "field 'waimaov3_language'", TextView.class);
        target.waimaov3_key_code = (TextView) Utils.findRequiredViewAsType(source, R.id.waimaov3_key_code, "field 'waimaov3_key_code'", TextView.class);
        target.waimao_main_contact = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_main_contact, "field 'waimao_main_contact'", TextView.class);
        target.waimao_home_small_viewpager = (RecyclerView) Utils.findRequiredViewAsType(source, R.id.waimao_home_small_viewpager, "field 'waimao_home_small_viewpager'", RecyclerView.class);
        target.cart_home_total_num = (TextView) Utils.findRequiredViewAsType(source, R.id.waimaov3_cart_num, "field 'cart_home_total_num'", TextView.class);
        target.cart_price = (TextView) Utils.findRequiredViewAsType(source, R.id.waimaov3_total_price, "field 'cart_price'", TextView.class);
        target.cart_img = (ImageView) Utils.findRequiredViewAsType(source, R.id.waimaov3_cart, "field 'cart_img'", ImageView.class);
        target.waimao_home_check_out = (TextView) Utils.findRequiredViewAsType(source, R.id.waimaov3_check_out, "field 'waimao_home_check_out'", TextView.class);
        target.list_language = (ListView) Utils.findRequiredViewAsType(source, R.id.list_language, "field 'list_language'", ListView.class);
        target.list_box = (ListView) Utils.findRequiredViewAsType(source, R.id.list_box, "field 'list_box'", ListView.class);
        target.list_catye = (ListView) Utils.findRequiredViewAsType(source, R.id.list_catye, "field 'list_catye'", ListView.class);
        target.list_show = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.list_show, "field 'list_show'", ConstraintLayout.class);
        target.waimaov3_check_out_content = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.waimaov3_check_out_content, "field 'waimaov3_check_out_content'", ConstraintLayout.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        SmokeWaimaoV3Home target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.waimaov3_catye = null;
        target.device166_reconnaissance = null;
        target.waimao_home_catyename_all = null;
        target.waimaov3_language = null;
        target.waimaov3_key_code = null;
        target.waimao_main_contact = null;
        target.waimao_home_small_viewpager = null;
        target.cart_home_total_num = null;
        target.cart_price = null;
        target.cart_img = null;
        target.waimao_home_check_out = null;
        target.list_language = null;
        target.list_box = null;
        target.list_catye = null;
        target.list_show = null;
        target.waimaov3_check_out_content = null;
    }
}
