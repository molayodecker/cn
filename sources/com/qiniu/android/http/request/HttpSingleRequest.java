package com.qiniu.android.http.request;

import com.qiniu.android.collect.ReportItem;
import com.qiniu.android.collect.UploadInfoReporter;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.dns.DnsPrefetcher;
import com.qiniu.android.http.metrics.UploadSingleRequestMetrics;
import com.qiniu.android.http.request.IRequestClient;
import com.qiniu.android.http.request.handler.CheckCancelHandler;
import com.qiniu.android.http.request.handler.RequestProgressHandler;
import com.qiniu.android.http.request.handler.RequestShouldRetryHandler;
import com.qiniu.android.http.request.httpclient.SystemHttpClient;
import com.qiniu.android.storage.Configuration;
import com.qiniu.android.storage.UpToken;
import com.qiniu.android.storage.UploadOptions;
import com.qiniu.android.utils.Utils;
import java.util.ArrayList;
import org.json.JSONObject;

/* loaded from: classes2.dex */
class HttpSingleRequest {
    private IRequestClient client;
    private final Configuration config;
    private int currentRetryTime = 1;
    private final UploadRequestInfo requestInfo;
    private ArrayList<UploadSingleRequestMetrics> requestMetricsList;
    private final UploadRequestState requestState;
    private final UpToken token;
    private final UploadOptions uploadOption;

    interface RequestCompleteHandler {
        void complete(ResponseInfo responseInfo, ArrayList<UploadSingleRequestMetrics> arrayList, JSONObject jSONObject);
    }

    static /* synthetic */ int access$412(HttpSingleRequest x0, int x1) {
        int i = x0.currentRetryTime + x1;
        x0.currentRetryTime = i;
        return i;
    }

    HttpSingleRequest(Configuration config, UploadOptions uploadOption, UpToken token, UploadRequestInfo requestInfo, UploadRequestState requestState) {
        this.config = config;
        this.uploadOption = uploadOption;
        this.token = token;
        this.requestInfo = requestInfo;
        this.requestState = requestState;
    }

    void request(Request request, boolean isAsync, boolean toSkipDns, RequestShouldRetryHandler shouldRetryHandler, RequestProgressHandler progressHandler, RequestCompleteHandler completeHandler) {
        this.currentRetryTime = 1;
        this.requestMetricsList = new ArrayList<>();
        retryRequest(request, isAsync, toSkipDns, shouldRetryHandler, progressHandler, completeHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void retryRequest(final Request request, final boolean isAsync, final boolean toSkipDns, final RequestShouldRetryHandler shouldRetryHandler, final RequestProgressHandler progressHandler, final RequestCompleteHandler completeHandler) {
        if (toSkipDns) {
            this.client = new SystemHttpClient();
        } else {
            this.client = new SystemHttpClient();
        }
        final CheckCancelHandler checkCancelHandler = new CheckCancelHandler() { // from class: com.qiniu.android.http.request.HttpSingleRequest.1
            @Override // com.qiniu.android.http.request.handler.CheckCancelHandler
            public boolean checkCancel() {
                boolean isCancelled = HttpSingleRequest.this.requestState.isUserCancel();
                if (!isCancelled && HttpSingleRequest.this.uploadOption.cancellationSignal != null) {
                    return HttpSingleRequest.this.uploadOption.cancellationSignal.isCancelled();
                }
                return isCancelled;
            }
        };
        this.client.request(request, isAsync, this.config.proxy, new IRequestClient.RequestClientProgress() { // from class: com.qiniu.android.http.request.HttpSingleRequest.2
            @Override // com.qiniu.android.http.request.IRequestClient.RequestClientProgress
            public void progress(long totalBytesWritten, long totalBytesExpectedToWrite) {
                if (checkCancelHandler.checkCancel()) {
                    HttpSingleRequest.this.requestState.setUserCancel(true);
                    if (HttpSingleRequest.this.client != null) {
                        HttpSingleRequest.this.client.cancel();
                        return;
                    }
                    return;
                }
                RequestProgressHandler requestProgressHandler = progressHandler;
                if (requestProgressHandler != null) {
                    requestProgressHandler.progress(totalBytesWritten, totalBytesExpectedToWrite);
                }
            }
        }, new IRequestClient.RequestClientCompleteHandler() { // from class: com.qiniu.android.http.request.HttpSingleRequest.3
            @Override // com.qiniu.android.http.request.IRequestClient.RequestClientCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadSingleRequestMetrics metrics, JSONObject response) throws InterruptedException {
                if (metrics != null) {
                    HttpSingleRequest.this.requestMetricsList.add(metrics);
                }
                RequestShouldRetryHandler requestShouldRetryHandler = shouldRetryHandler;
                if (requestShouldRetryHandler != null && requestShouldRetryHandler.shouldRetry(responseInfo, response) && HttpSingleRequest.this.currentRetryTime < HttpSingleRequest.this.config.retryMax && responseInfo.couldHostRetry()) {
                    HttpSingleRequest.access$412(HttpSingleRequest.this, 1);
                    try {
                        Thread.sleep(HttpSingleRequest.this.config.retryInterval);
                    } catch (InterruptedException e) {
                    }
                    HttpSingleRequest.this.retryRequest(request, isAsync, toSkipDns, shouldRetryHandler, progressHandler, completeHandler);
                    return;
                }
                HttpSingleRequest.this.completeAction(request, responseInfo, response, metrics, completeHandler);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void completeAction(Request request, ResponseInfo responseInfo, JSONObject response, UploadSingleRequestMetrics requestMetrics, RequestCompleteHandler completeHandler) {
        if (this.client == null) {
            return;
        }
        this.client = null;
        if (completeHandler != null) {
            completeHandler.complete(responseInfo, this.requestMetricsList, response);
        }
        reportRequest(responseInfo, request, requestMetrics);
    }

    private void reportRequest(ResponseInfo responseInfo, Request request, UploadSingleRequestMetrics requestMetrics) {
        UploadRequestInfo uploadRequestInfo = this.requestInfo;
        if (uploadRequestInfo == null || !uploadRequestInfo.shouldReportRequestLog() || requestMetrics == null) {
            return;
        }
        long currentTimestamp = Utils.currentTimestamp();
        ReportItem item = new ReportItem();
        item.setReport(ReportItem.LogTypeRequest, "log_type");
        item.setReport(Long.valueOf(currentTimestamp / 1000), "up_time");
        item.setReport(ReportItem.requestReportStatusCode(responseInfo), ReportItem.RequestKeyStatusCode);
        item.setReport(responseInfo != null ? responseInfo.reqId : null, ReportItem.RequestKeyRequestId);
        item.setReport(request != null ? request.host : null, ReportItem.RequestKeyHost);
        item.setReport(requestMetrics.remoteAddress, ReportItem.RequestKeyRemoteIp);
        item.setReport(requestMetrics.remotePort, "port");
        item.setReport(this.requestInfo.bucket, "target_bucket");
        item.setReport(this.requestInfo.key, "target_key");
        item.setReport(Long.valueOf(requestMetrics.totalElapsedTime()), "total_elapsed_time");
        item.setReport(Long.valueOf(requestMetrics.totalDnsTime()), ReportItem.RequestKeyDnsElapsedTime);
        item.setReport(Long.valueOf(requestMetrics.totalConnectTime()), ReportItem.RequestKeyConnectElapsedTime);
        item.setReport(Long.valueOf(requestMetrics.totalSecureConnectTime()), ReportItem.RequestKeyTLSConnectElapsedTime);
        item.setReport(Long.valueOf(requestMetrics.totalRequestTime()), ReportItem.RequestKeyRequestElapsedTime);
        item.setReport(Long.valueOf(requestMetrics.totalWaitTime()), ReportItem.RequestKeyWaitElapsedTime);
        item.setReport(Long.valueOf(requestMetrics.totalWaitTime()), ReportItem.RequestKeyResponseElapsedTime);
        item.setReport(Long.valueOf(requestMetrics.totalResponseTime()), ReportItem.RequestKeyResponseElapsedTime);
        item.setReport(this.requestInfo.fileOffset, ReportItem.RequestKeyFileOffset);
        item.setReport(requestMetrics.bytesSend(), "bytes_sent");
        item.setReport(Long.valueOf(requestMetrics.totalBytes()), ReportItem.RequestKeyBytesTotal);
        item.setReport(Utils.getCurrentProcessID(), "pid");
        item.setReport(Utils.getCurrentThreadID(), "tid");
        item.setReport(this.requestInfo.targetRegionId, "target_region_id");
        item.setReport(this.requestInfo.currentRegionId, "current_region_id");
        String errorType = ReportItem.requestReportErrorType(responseInfo);
        item.setReport(errorType, ReportItem.RequestKeyErrorType);
        String errorDesc = null;
        if (responseInfo != null && errorType != null) {
            errorDesc = responseInfo.error != null ? responseInfo.error : responseInfo.message;
        }
        item.setReport(errorDesc, ReportItem.RequestKeyErrorDescription);
        item.setReport(this.requestInfo.requestType, ReportItem.RequestKeyUpType);
        item.setReport(Utils.systemName(), ReportItem.RequestKeyOsName);
        item.setReport(Utils.systemVersion(), ReportItem.RequestKeyOsVersion);
        item.setReport(Utils.sdkLanguage(), ReportItem.RequestKeySDKName);
        item.setReport(Utils.sdkVerion(), ReportItem.RequestKeySDKVersion);
        item.setReport(Long.valueOf(currentTimestamp), "client_time");
        item.setReport(Utils.getCurrentNetworkType(), ReportItem.RequestKeyNetworkType);
        item.setReport(Utils.getCurrentSignalStrength(), ReportItem.RequestKeySignalStrength);
        item.setReport(request.uploadServer.getSource(), ReportItem.RequestKeyPrefetchedDnsSource);
        if (request.uploadServer.getIpPrefetchedTime() != null) {
            Long prefetchTime = Long.valueOf(request.uploadServer.getIpPrefetchedTime().longValue() - currentTimestamp);
            item.setReport(prefetchTime, ReportItem.RequestKeyPrefetchedBefore);
        }
        item.setReport(DnsPrefetcher.getInstance().lastPrefetchErrorMessage, ReportItem.RequestKeyPrefetchedErrorMessage);
        UploadInfoReporter.getInstance().report(item, this.token.token);
    }
}
