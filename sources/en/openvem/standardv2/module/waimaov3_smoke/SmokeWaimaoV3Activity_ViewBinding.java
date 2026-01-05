package en.openvem.standardv2.module.waimaov3_smoke;

import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.facebook.drawee.view.SimpleDraweeView;
import com.shuyu.gsyvideoplayer.video.ListGSYVideoPlayer;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class SmokeWaimaoV3Activity_ViewBinding implements Unbinder {
    private SmokeWaimaoV3Activity target;

    public SmokeWaimaoV3Activity_ViewBinding(SmokeWaimaoV3Activity target) {
        this(target, target.getWindow().getDecorView());
    }

    public SmokeWaimaoV3Activity_ViewBinding(SmokeWaimaoV3Activity target, View source) {
        this.target = target;
        target.waimao_home_content = (ConstraintLayout) Utils.findRequiredViewAsType(source, R.id.waimao_home_content, "field 'waimao_home_content'", ConstraintLayout.class);
        target.include_home_small_video = (RelativeLayout) Utils.findRequiredViewAsType(source, R.id.include_home_small_video, "field 'include_home_small_video'", RelativeLayout.class);
        target.detailPlayer = (ListGSYVideoPlayer) Utils.findRequiredViewAsType(source, R.id.detail_player, "field 'detailPlayer'", ListGSYVideoPlayer.class);
        target.banner = (Banner) Utils.findRequiredViewAsType(source, R.id.home_banner, "field 'banner'", Banner.class);
        target.main_background = (SimpleDraweeView) Utils.findRequiredViewAsType(source, R.id.main_background, "field 'main_background'", SimpleDraweeView.class);
        target.waimao_main_id = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_main_id, "field 'waimao_main_id'", TextView.class);
        target.waimao_main_name = (TextView) Utils.findRequiredViewAsType(source, R.id.waimao_main_name, "field 'waimao_main_name'", TextView.class);
        target.waimao_home_logo = (SimpleDraweeView) Utils.findRequiredViewAsType(source, R.id.waimao_home_logo, "field 'waimao_home_logo'", SimpleDraweeView.class);
        target.card_bind_input = (EditText) Utils.findRequiredViewAsType(source, R.id.card_bind_input, "field 'card_bind_input'", EditText.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        SmokeWaimaoV3Activity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.waimao_home_content = null;
        target.include_home_small_video = null;
        target.detailPlayer = null;
        target.banner = null;
        target.main_background = null;
        target.waimao_main_id = null;
        target.waimao_main_name = null;
        target.waimao_home_logo = null;
        target.card_bind_input = null;
    }
}
