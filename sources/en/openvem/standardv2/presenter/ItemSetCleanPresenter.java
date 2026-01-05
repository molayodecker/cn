package en.openvem.standardv2.presenter;

import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.ui.ItemSetCleanView;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes3.dex */
public class ItemSetCleanPresenter {
    private ItemSetCleanView itemSetCleanView;
    private String TAG = getClass().getSimpleName();
    private Timer timer = null;
    private Handler handler = new Handler(Looper.myLooper());

    public ItemSetCleanPresenter(ItemSetCleanView itemSetCleanView) {
        this.itemSetCleanView = itemSetCleanView;
    }

    public void adDataClean() {
        this.itemSetCleanView.showCleanDialog("cleaning");
        String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.MOVE;
        startDismissDialogTimer(move);
    }

    public void logDataClean() {
        this.itemSetCleanView.showCleanDialog("cleaning");
        String move = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.ERROR;
        startDismissDialogTimer(move);
    }

    private void startDismissDialogTimer(final String move) {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.ItemSetCleanPresenter.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                ItemSetCleanPresenter.this.itemSetCleanView.cleanMediaData(move);
                ItemSetCleanPresenter.this.dismissDialog("Clean up the complete");
            }
        }, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissDialog(final String msg) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemSetCleanPresenter.2
            @Override // java.lang.Runnable
            public void run() {
                ItemSetCleanPresenter.this.itemSetCleanView.showCleanResultDialog(msg);
                ItemSetCleanPresenter.this.itemSetCleanView.initMediaData();
            }
        });
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.ItemSetCleanPresenter.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                ItemSetCleanPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemSetCleanPresenter.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ItemSetCleanPresenter.this.itemSetCleanView.dismissCleanDialog();
                    }
                });
            }
        }, 1000L);
    }

    public void clearData() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
    }
}
