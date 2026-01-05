package com.jet.sweettips.toast;

import android.os.Handler;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.jet.sweettips.R;
import java.util.LinkedList;

/* loaded from: classes2.dex */
public final class SweetToastManager {
    private static LinkedList<SweetToast> queue = new LinkedList<>();
    private static Handler queueHandler = new Handler();
    private static Runnable mShowNext = new Runnable() { // from class: com.jet.sweettips.toast.SweetToastManager.1
        @Override // java.lang.Runnable
        public void run() {
            try {
                if (SweetToastManager.queue.size() > 0) {
                    SweetToast previous = SweetToastManager.poll();
                    previous.handleHide();
                    if (SweetToastManager.queue.size() > 0) {
                        SweetToast current = SweetToastManager.peek();
                        current.handleShow();
                        long delay = (current.getConfiguration().getDuration() == 1 || current.getConfiguration().getDuration() == 1) ? SweetToast.LONG_DELAY : (current.getConfiguration().getDuration() == 0 || current.getConfiguration().getDuration() == 0) ? 2000L : current.getConfiguration().getDuration();
                        SweetToastManager.queueHandler.postDelayed(SweetToastManager.mShowNext, delay);
                    }
                }
            } catch (Exception e) {
                Log.e("幻海流心", "e:" + e.getLocalizedMessage());
            }
        }
    };
    private static SweetToast singleToast = null;
    private static Handler singleHandler = new Handler();
    private static long singleHideTimeMillis = 0;

    private static void offer(SweetToast sweetToast) {
        try {
            LinkedList<SweetToast> linkedList = queue;
            if (linkedList != null) {
                linkedList.offer(sweetToast);
            }
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static SweetToast poll() {
        try {
            if (queue.size() > 0) {
                return queue.poll();
            }
            return null;
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static SweetToast peek() {
        try {
            if (queue.size() > 0) {
                return queue.peek();
            }
            return null;
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
            return null;
        }
    }

    private static void clear() {
        try {
            if (queue.size() > 0) {
                while (queue.peek() != null) {
                    SweetToast item = queue.poll();
                    item.setHideEnabled(true);
                    item.handleHide();
                }
            }
            SweetToast sweetToast = singleToast;
            if (sweetToast != null) {
                sweetToast.setHideEnabled(true);
                singleToast.handleHide();
                singleToast = null;
            }
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    private static void clearQueue() {
        try {
            if (queue.size() > 0) {
                while (queue.peek() != null) {
                    SweetToast item = queue.poll();
                    item.setHideEnabled(true);
                    item.handleHide();
                }
            }
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    protected static void show(SweetToast current) {
        try {
            if (queue.size() <= 0) {
                clear();
                offer(current);
                current.handleShow();
                long delay = (current.getConfiguration().getDuration() == 1 || current.getConfiguration().getDuration() == 1) ? SweetToast.LONG_DELAY : (current.getConfiguration().getDuration() == 0 || current.getConfiguration().getDuration() == 0) ? 2000L : current.getConfiguration().getDuration();
                queueHandler.postDelayed(mShowNext, delay);
                return;
            }
            offer(current);
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    protected static void showByPrevious(SweetToast current) {
        try {
            clearQueue();
            Runnable r = new Runnable() { // from class: com.jet.sweettips.toast.SweetToastManager.2
                @Override // java.lang.Runnable
                public void run() {
                    if (System.currentTimeMillis() >= SweetToastManager.singleHideTimeMillis && SweetToastManager.singleToast != null) {
                        SweetToastManager.singleToast.setHideEnabled(true);
                        SweetToastManager.singleToast.handleHide();
                    }
                }
            };
            SweetToast sweetToast = singleToast;
            if (sweetToast != null && sweetToast.isShowing()) {
                singleToast.setHideEnabled(false);
                if ((singleToast.getContentView() instanceof LinearLayout) && singleToast.getContentView().findViewById(R.id.message) != null && (current.getContentView() instanceof LinearLayout) && current.getContentView().findViewById(R.id.message) != null) {
                    singleToast.setConfiguration(current.getConfiguration());
                    TextView textView = (TextView) singleToast.getContentView().findViewById(R.id.message);
                    TextView content = (TextView) current.getContentView().findViewById(R.id.message);
                    textView.setText(content.getText());
                }
            } else {
                singleToast = null;
                singleToast = current;
                current.setHideEnabled(false);
                singleToast.handleShow();
            }
            long delay = (current.getConfiguration().getDuration() == 1 || current.getConfiguration().getDuration() == 1) ? SweetToast.LONG_DELAY : (current.getConfiguration().getDuration() == 0 || current.getConfiguration().getDuration() == 0) ? 2000L : current.getConfiguration().getDuration();
            singleHideTimeMillis = System.currentTimeMillis() + delay;
            singleHandler.postDelayed(r, delay);
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }

    protected static void showImmediate(SweetToast current) {
        try {
            clear();
            show(current);
        } catch (Exception e) {
            Log.e("幻海流心", "e:" + e.getLocalizedMessage());
        }
    }
}
