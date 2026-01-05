package com.qiniu.android.utils;

import java.util.concurrent.CountDownLatch;

/* loaded from: classes2.dex */
public class Wait {
    final CountDownLatch completeSingle = new CountDownLatch(1);

    public void startWait() throws InterruptedException {
        while (this.completeSingle.getCount() > 0) {
            try {
                this.completeSingle.await();
                return;
            } catch (InterruptedException e) {
            }
        }
    }

    public void stopWait() {
        this.completeSingle.countDown();
    }
}
