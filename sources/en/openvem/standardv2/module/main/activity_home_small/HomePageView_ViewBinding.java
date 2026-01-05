package en.openvem.standardv2.module.main.activity_home_small;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv2.widget.BaseViewPager;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class HomePageView_ViewBinding implements Unbinder {
    private HomePageView target;

    public HomePageView_ViewBinding(HomePageView target) {
        this(target, target);
    }

    public HomePageView_ViewBinding(HomePageView target, View source) {
        this.target = target;
        target.mPager = (BaseViewPager) Utils.findRequiredViewAsType(source, R.id.home_small_viewpager, "field 'mPager'", BaseViewPager.class);
        target.mLlDot = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.ll_home_small_dot, "field 'mLlDot'", LinearLayout.class);
        target.home_small_cart = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.home_small_cart, "field 'home_small_cart'", ConstraintLayout.class);
        target.cart_home_total_num = (TextView) Utils.findRequiredViewAsType(source, R.id.cart_home_total_num, "field 'cart_home_total_num'", TextView.class);
        target.cart_price = (TextView) Utils.findRequiredViewAsType(source, R.id.cart_price, "field 'cart_price'", TextView.class);
        target.cart_open = (TextView) Utils.findRequiredViewAsType(source, R.id.cart_open, "field 'cart_open'", TextView.class);
        target.cart_img = (ImageView) Utils.findRequiredViewAsType(source, R.id.cart_img, "field 'cart_img'", ImageView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        HomePageView target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.mPager = null;
        target.mLlDot = null;
        target.home_small_cart = null;
        target.cart_home_total_num = null;
        target.cart_price = null;
        target.cart_open = null;
        target.cart_img = null;
    }
}
