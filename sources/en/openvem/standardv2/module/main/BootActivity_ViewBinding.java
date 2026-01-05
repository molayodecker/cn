package en.openvem.standardv2.module.main;

import android.view.View;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;
import me.wangyuwei.particleview.ParticleView;

/* loaded from: classes3.dex */
public class BootActivity_ViewBinding implements Unbinder {
    private BootActivity target;

    public BootActivity_ViewBinding(BootActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public BootActivity_ViewBinding(BootActivity target, View source) {
        this.target = target;
        target.mParticleView = (ParticleView) Utils.findRequiredViewAsType(source, R.id.mParticleView, "field 'mParticleView'", ParticleView.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        BootActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.mParticleView = null;
    }
}
