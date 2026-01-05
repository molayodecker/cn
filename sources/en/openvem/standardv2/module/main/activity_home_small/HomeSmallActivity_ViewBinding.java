package en.openvem.standardv2.module.main.activity_home_small;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class HomeSmallActivity_ViewBinding implements Unbinder {
    private HomeSmallActivity target;

    public HomeSmallActivity_ViewBinding(HomeSmallActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public HomeSmallActivity_ViewBinding(HomeSmallActivity target, View source) {
        this.target = target;
        target.home_small_content = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.home_small_content, "field 'home_small_content'", ConstraintLayout.class);
        target.tv_home_small_equipment_no = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_home_small_equipment_no, "field 'tv_home_small_equipment_no'", TextView.class);
        target.tv_home_small_equipment_name = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_home_small_equipment_name, "field 'tv_home_small_equipment_name'", TextView.class);
        target.tv_home_small_equipment_phone = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_home_small_equipment_phone, "field 'tv_home_small_equipment_phone'", TextView.class);
        target.home_tab_content_purchase = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.home_tab_content_purchase, "field 'home_tab_content_purchase'", LinearLayout.class);
        target.home_tab_content_pickup = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.home_tab_content_pickup, "field 'home_tab_content_pickup'", LinearLayout.class);
        target.home_tab_content_vip = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.home_tab_content_vip, "field 'home_tab_content_vip'", LinearLayout.class);
        target.home_order_cancel = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.home_order_cancel, "field 'home_order_cancel'", LinearLayout.class);
        target.order_cancel_gone = (TextView) Utils.findRequiredViewAsType(source, R.id.order_cancel_gone, "field 'order_cancel_gone'", TextView.class);
        target.order_cancel_doing = (TextView) Utils.findRequiredViewAsType(source, R.id.order_cancel_doing, "field 'order_cancel_doing'", TextView.class);
        target.tab_content = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.tab_content, "field 'tab_content'", ConstraintLayout.class);
        target.tv_seting_login = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_seting_login, "field 'tv_seting_login'", TextView.class);
        target.detailPlayer = (ListGSYVideoPlayer) Utils.findRequiredViewAsType(source, R.id.detail_player, "field 'detailPlayer'", ListGSYVideoPlayer.class);
        target.banner = (Banner) Utils.findRequiredViewAsType(source, R.id.home_banner, "field 'banner'", Banner.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        HomeSmallActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.home_small_content = null;
        target.tv_home_small_equipment_no = null;
        target.tv_home_small_equipment_name = null;
        target.tv_home_small_equipment_phone = null;
        target.home_tab_content_purchase = null;
        target.home_tab_content_pickup = null;
        target.home_tab_content_vip = null;
        target.home_order_cancel = null;
        target.order_cancel_gone = null;
        target.order_cancel_doing = null;
        target.tab_content = null;
        target.tv_seting_login = null;
        target.detailPlayer = null;
        target.banner = null;
    }
}
