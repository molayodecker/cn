package com.qiniu.android.http.request;

/* loaded from: classes2.dex */
class UploadRequestInfo {
    static final String RequestTypeBput = "bput";
    static final String RequestTypeForm = "form";
    static final String RequestTypeMkblk = "mkblk";
    static final String RequestTypeMkfile = "mkfile";
    static final String RequestTypeUCQuery = "uc_query";
    static final String RequestTypeUpLog = "uplog";
    String bucket;
    String currentRegionId;
    Long fileOffset;
    String key;
    String requestType;
    String targetRegionId;

    UploadRequestInfo() {
    }

    boolean shouldReportRequestLog() {
        return !this.requestType.equals(RequestTypeUpLog);
    }
}
