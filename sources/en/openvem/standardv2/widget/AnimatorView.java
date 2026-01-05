package en.openvem.standardv2.widget;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.animation.LinearInterpolator;

/* loaded from: classes3.dex */
public class AnimatorView extends PercentTextView {
    public static final int STATE_PAUSE = 2;
    public static final int STATE_PLAYING = 1;
    public static final int STATE_STOP = 3;
    private ObjectAnimator objectAnimator;
    public int state;

    public AnimatorView(Context context) {
        super(context);
        init();
    }

    public AnimatorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AnimatorView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        this.state = 3;
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, "rotation", 0.0f, 360.0f);
        this.objectAnimator = objectAnimatorOfFloat;
        objectAnimatorOfFloat.setDuration(500L);
        this.objectAnimator.setInterpolator(new LinearInterpolator());
        this.objectAnimator.setRepeatCount(-1);
        this.objectAnimator.setRepeatMode(1);
    }

    public void playMusic() {
        int i = this.state;
        if (i == 3) {
            this.objectAnimator.start();
            this.state = 1;
        } else if (i == 2) {
            this.objectAnimator.resume();
            this.state = 1;
        } else if (i == 1) {
            this.objectAnimator.pause();
            this.state = 2;
        }
    }

    public void stopMusic() {
        this.objectAnimator.end();
        this.state = 3;
    }
}
