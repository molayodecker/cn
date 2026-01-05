package com.jet.sweettips.toast;

import android.view.WindowManager;

/* loaded from: classes2.dex */
public class SweetToastConfiguration {
    private WindowManager.LayoutParams mParams = null;
    private long duration = 0;

    public WindowManager.LayoutParams getParams() {
        return this.mParams;
    }

    public void setParams(WindowManager.LayoutParams mParams) {
        this.mParams = mParams;
    }

    public long getDuration() {
        return this.duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }
}
