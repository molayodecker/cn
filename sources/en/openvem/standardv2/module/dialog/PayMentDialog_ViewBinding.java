package en.openvem.standardv2.module.dialog;

import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.airbnb.lottie.LottieAnimationView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class PayMentDialog_ViewBinding implements Unbinder {
    private PayMentDialog target;
    private View view7f090640;

    public PayMentDialog_ViewBinding(PayMentDialog target) {
        this(target, target.getWindow().getDecorView());
    }

    public PayMentDialog_ViewBinding(final PayMentDialog target, View source) {
        this.target = target;
        View view = Utils.findRequiredView(source, R.id.youyoucard_confirm, "field 'youyoucard_confirm' and method 'onTouch'");
        target.youyoucard_confirm = (TextView) Utils.castView(view, R.id.youyoucard_confirm, "field 'youyoucard_confirm'", TextView.class);
        this.view7f090640 = view;
        view.setOnTouchListener(new View.OnTouchListener() { // from class: en.openvem.standardv2.module.dialog.PayMentDialog_ViewBinding.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View p0, MotionEvent p1) {
                return target.onTouch(p0, p1);
            }
        });
        target.pay_loading = (LottieAnimationView) Utils.findRequiredViewAsType(source, R.id.pay_loading, "field 'pay_loading'", LottieAnimationView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        PayMentDialog target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.youyoucard_confirm = null;
        target.pay_loading = null;
        this.view7f090640.setOnTouchListener(null);
        this.view7f090640 = null;
    }
}
