package com.qiniu.android.utils;

import android.os.Handler;
import android.os.Looper;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* loaded from: classes2.dex */
public final class AsyncRun {
    private static final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private static final ExecutorService executorService = Executors.newFixedThreadPool(3);

    public static void runInMain(Runnable r) {
        if (Looper.getMainLooper() == Looper.myLooper()) {
            r.run();
        } else {
            mainThreadHandler.post(r);
        }
    }

    public static void runInMain(int delay, final Runnable r) {
        delayTimerTask(delay, new TimerTask() { // from class: com.qiniu.android.utils.AsyncRun.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                AsyncRun.mainThreadHandler.post(r);
                cancel();
            }
        });
    }

    public static void runInBack(Runnable r) {
        executorService.submit(r);
    }

    public static void runInBack(int delay, final Runnable r) {
        delayTimerTask(delay, new TimerTask() { // from class: com.qiniu.android.utils.AsyncRun.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                AsyncRun.executorService.submit(r);
                cancel();
            }
        });
    }

    private static void delayTimerTask(int delay, TimerTask timerTask) {
        Timer timer = new Timer();
        timer.schedule(timerTask, delay);
    }
}
