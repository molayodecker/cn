package en.openvem.standardv2.widget;

import android.content.Context;
import android.util.AttributeSet;
import androidx.recyclerview.widget.RecyclerView;
import java.lang.ref.WeakReference;

/* loaded from: classes3.dex */
public class AutoRecyclerView extends RecyclerView {
    private static final long TIME_AUTO_POLL = 16;
    private final AutoPollTask autoPollTask;
    private boolean canRun;
    private boolean running;

    public AutoRecyclerView(Context context) {
        super(context);
        this.autoPollTask = new AutoPollTask(this);
    }

    public AutoRecyclerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.autoPollTask = new AutoPollTask(this);
    }

    public AutoRecyclerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.autoPollTask = new AutoPollTask(this);
    }

    private static class AutoPollTask implements Runnable {
        private final WeakReference<AutoRecyclerView> mReference;

        public AutoPollTask(AutoRecyclerView reference) {
            this.mReference = new WeakReference<>(reference);
        }

        @Override // java.lang.Runnable
        public void run() {
            AutoRecyclerView recyclerView = this.mReference.get();
            if (recyclerView != null && recyclerView.running && recyclerView.canRun) {
                recyclerView.scrollBy(2, 0);
                recyclerView.postOnAnimationDelayed(recyclerView.autoPollTask, 16L);
            }
        }
    }

    private void start() {
        if (this.running) {
            stop();
        }
        this.canRun = true;
        this.running = true;
        postDelayed(this.autoPollTask, 16L);
    }

    private void stop() {
        this.running = false;
        removeCallbacks(this.autoPollTask);
    }

    public void startAutoScrolling() {
        if (this.running) {
            return;
        }
        start();
    }

    public void stopAutoScrolling() {
        stop();
    }

    public boolean isAutoScrolling() {
        return this.running;
    }
}
