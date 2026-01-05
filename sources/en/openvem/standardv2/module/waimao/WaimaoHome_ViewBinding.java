package en.openvem.standardv2.module.waimao;

import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class WaimaoHome_ViewBinding implements Unbinder {
    private WaimaoHome target;

    public WaimaoHome_ViewBinding(WaimaoHome target) {
        this(target, target);
    }

    public WaimaoHome_ViewBinding(WaimaoHome target, View source) {
        this.target = target;
        target.waimao_home_key_code = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_key_code, "field 'waimao_home_key_code'", TextView.class);
        target.home_small_cart = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.home_small_cart, "field 'home_small_cart'", ConstraintLayout.class);
        target.cart_img = (ImageView) Utils.findRequiredViewAsType(source, R.id.cart_img, "field 'cart_img'", ImageView.class);
        target.cart_home_total_num = (TextView) Utils.findRequiredViewAsType(source, R.id.cart_home_total_num, "field 'cart_home_total_num'", TextView.class);
        target.cart_price = (TextView) Utils.findRequiredViewAsType(source, R.id.cart_price, "field 'cart_price'", TextView.class);
        target.cart_open = (TextView) Utils.findRequiredViewAsType(source, R.id.cart_open, "field 'cart_open'", TextView.class);
        target.waimao_home_small_viewpager = (GridView) Utils.findRequiredViewAsType(source, R.id.waimao_home_small_viewpager, "field 'waimao_home_small_viewpager'", GridView.class);
        target.waimao_home_lv_title = (ListView) Utils.findRequiredViewAsType(source, R.id.waimao_home_lv_title, "field 'waimao_home_lv_title'", ListView.class);
        target.waimao_home_catyename_all = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_catyename_all, "field 'waimao_home_catyename_all'", TextView.class);
        target.waimao_home_logo = (SimpleDraweeView) Utils.findRequiredViewAsType(source, R.id.waimao_home_logo, "field 'waimao_home_logo'", SimpleDraweeView.class);
        target.waimao_home_check_out = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_check_out, "field 'waimao_home_check_out'", TextView.class);
        target.waimao_home_tab = (TextView[]) Utils.arrayFilteringNull((TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_tab_english, "field 'waimao_home_tab'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_tab_traditional, "field 'waimao_home_tab'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_tab_espanol, "field 'waimao_home_tab'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_tab_japanese, "field 'waimao_home_tab'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_tab_french, "field 'waimao_home_tab'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_tab_de, "field 'waimao_home_tab'", TextView.class));
        target.waimao_home_ = (TextView[]) Utils.arrayFilteringNull((TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_1, "field 'waimao_home_'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_2, "field 'waimao_home_'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_3, "field 'waimao_home_'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_4, "field 'waimao_home_'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_5, "field 'waimao_home_'", TextView.class), (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_home_6, "field 'waimao_home_'", TextView.class));
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        WaimaoHome target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.waimao_home_key_code = null;
        target.home_small_cart = null;
        target.cart_img = null;
        target.cart_home_total_num = null;
        target.cart_price = null;
        target.cart_open = null;
        target.waimao_home_small_viewpager = null;
        target.waimao_home_lv_title = null;
        target.waimao_home_catyename_all = null;
        target.waimao_home_logo = null;
        target.waimao_home_check_out = null;
        target.waimao_home_tab = null;
        target.waimao_home_ = null;
    }
}
