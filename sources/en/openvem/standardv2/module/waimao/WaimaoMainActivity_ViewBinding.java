package en.openvem.standardv2.module.waimao;

import android.view.View;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class WaimaoMainActivity_ViewBinding implements Unbinder {
    private WaimaoMainActivity target;

    public WaimaoMainActivity_ViewBinding(WaimaoMainActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public WaimaoMainActivity_ViewBinding(WaimaoMainActivity target, View source) {
        this.target = target;
        target.waimao_home_content = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.waimao_home_content, "field 'waimao_home_content'", ConstraintLayout.class);
        target.detailPlayer = (ListGSYVideoPlayer) Utils.findRequiredViewAsType(source, R.id.detail_player, "field 'detailPlayer'", ListGSYVideoPlayer.class);
        target.banner = (Banner) Utils.findRequiredViewAsType(source, R.id.home_banner, "field 'banner'", Banner.class);
        target.waimao_main_id = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_main_id, "field 'waimao_main_id'", TextView.class);
        target.waimao_main_name = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_main_name, "field 'waimao_main_name'", TextView.class);
        target.waimao_main_contact = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_main_contact, "field 'waimao_main_contact'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        WaimaoMainActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.waimao_home_content = null;
        target.detailPlayer = null;
        target.banner = null;
        target.waimao_main_id = null;
        target.waimao_main_name = null;
        target.waimao_main_contact = null;
    }
}
