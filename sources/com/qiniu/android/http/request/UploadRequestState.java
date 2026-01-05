package com.qiniu.android.http.request;

/* loaded from: classes2.dex */
class UploadRequestState {
    private boolean isUserCancel;

    UploadRequestState() {
    }

    boolean isUserCancel() {
        return this.isUserCancel;
    }

    void setUserCancel(boolean isUserCancel) {
        this.isUserCancel = isUserCancel;
    }
}
