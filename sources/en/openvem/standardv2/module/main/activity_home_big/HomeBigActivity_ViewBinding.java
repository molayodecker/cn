package en.openvem.standardv2.module.main.activity_home_big;

import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class HomeBigActivity_ViewBinding implements Unbinder {
    private HomeBigActivity target;

    public HomeBigActivity_ViewBinding(HomeBigActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public HomeBigActivity_ViewBinding(HomeBigActivity target, View source) {
        this.target = target;
        target.detailPlayer = (ListGSYVideoPlayer) Utils.findRequiredViewAsType(source, R.id.detail_player, "field 'detailPlayer'", ListGSYVideoPlayer.class);
        target.banner = (Banner) Utils.findRequiredViewAsType(source, R.id.home_banner, "field 'banner'", Banner.class);
        target.home_big_internet = (ImageView) Utils.findRequiredViewAsType(source, R.id.home_big_internet, "field 'home_big_internet'", ImageView.class);
        target.home_gridview = (GridView) Utils.findRequiredViewAsType(source, R.id.home_gridview, "field 'home_gridview'", GridView.class);
        target.linear1 = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.linear1, "field 'linear1'", LinearLayout.class);
        target.gift_lucky = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.gift_lucky, "field 'gift_lucky'", LinearLayout.class);
        target.gift_help = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.gift_help, "field 'gift_help'", LinearLayout.class);
        target.gift_pickup_goods = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.gift_pickup_goods, "field 'gift_pickup_goods'", LinearLayout.class);
        target.home_big_tem = (TextView) Utils.findRequiredViewAsType(source, R.id.home_big_tem, "field 'home_big_tem'", TextView.class);
        target.home_big_hum = (TextView) Utils.findRequiredViewAsType(source, R.id.home_big_hum, "field 'home_big_hum'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        HomeBigActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.detailPlayer = null;
        target.banner = null;
        target.home_big_internet = null;
        target.home_gridview = null;
        target.linear1 = null;
        target.gift_lucky = null;
        target.gift_help = null;
        target.gift_pickup_goods = null;
        target.home_big_tem = null;
        target.home_big_hum = null;
    }
}
