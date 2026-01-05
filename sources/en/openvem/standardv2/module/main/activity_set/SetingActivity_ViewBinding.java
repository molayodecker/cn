package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv2.widget.BaseViewPager;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class SetingActivity_ViewBinding implements Unbinder {
    private SetingActivity target;

    public SetingActivity_ViewBinding(SetingActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public SetingActivity_ViewBinding(SetingActivity target, View source) {
        this.target = target;
        target.mPager = (BaseViewPager) Utils.findRequiredViewAsType(source, R.id.viewpager, "field 'mPager'", BaseViewPager.class);
        target.mLlDot = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.ll_dot, "field 'mLlDot'", LinearLayout.class);
        target.ll_set_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.ll_set_exit, "field 'll_set_exit'", LinearLayout.class);
        target.tv_top_seting_machine_no = (TextView) Utils.findRequiredViewAsType(source, R.id.tv_top_seting_machine_no, "field 'tv_top_seting_machine_no'", TextView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        SetingActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.mPager = null;
        target.mLlDot = null;
        target.ll_set_exit = null;
        target.tv_top_seting_machine_no = null;
    }
}
