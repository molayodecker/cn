package com.qiniu.android.http.request;

import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.metrics.UploadSingleRequestMetrics;
import com.qiniu.android.http.request.HttpSingleRequest;
import com.qiniu.android.http.request.handler.RequestProgressHandler;
import com.qiniu.android.http.request.handler.RequestShouldRetryHandler;
import com.qiniu.android.storage.Configuration;
import com.qiniu.android.storage.UpToken;
import com.qiniu.android.storage.UploadOptions;
import java.util.ArrayList;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes2.dex */
class HttpRegionRequest {
    private final Configuration config;
    private IUploadServer currentServer;
    private boolean isUseOldServer;
    private final IUploadRegion region;
    private final UploadRequestInfo requestInfo;
    private UploadRegionRequestMetrics requestMetrics;
    private HttpSingleRequest singleRequest;
    private final UpToken token;
    private final UploadOptions uploadOption;

    interface RequestCompleteHandler {
        void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics uploadRegionRequestMetrics, JSONObject jSONObject);
    }

    HttpRegionRequest(Configuration config, UploadOptions uploadOption, UpToken token, IUploadRegion region, UploadRequestInfo requestInfo, UploadRequestState requestState) {
        this.config = config;
        this.uploadOption = uploadOption;
        this.token = token;
        this.region = region;
        this.requestInfo = requestInfo;
        this.singleRequest = new HttpSingleRequest(config, uploadOption, token, requestInfo, requestState);
    }

    void get(String action, boolean isAsync, Map<String, String> header, RequestShouldRetryHandler shouldRetryHandler, RequestCompleteHandler completeHandler) {
        this.requestMetrics = new UploadRegionRequestMetrics(this.region);
        performRequest(getNextServer(null), action, isAsync, null, header, "GET", shouldRetryHandler, null, completeHandler);
    }

    void post(String action, boolean isAsync, byte[] data, Map<String, String> header, RequestShouldRetryHandler shouldRetryHandler, RequestProgressHandler progressHandler, RequestCompleteHandler completeHandler) {
        this.requestMetrics = new UploadRegionRequestMetrics(this.region);
        performRequest(getNextServer(null), action, isAsync, data, header, "POST", shouldRetryHandler, progressHandler, completeHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performRequest(IUploadServer server, final String action, final boolean isAsync, byte[] data, final Map<String, String> header, final String method, final RequestShouldRetryHandler shouldRetryHandler, final RequestProgressHandler progressHandler, final RequestCompleteHandler completeHandler) {
        String serverHost;
        String serverIP;
        boolean toSkipDns;
        if (server == null || server.getHost() == null || server.getHost().length() == 0) {
            ResponseInfo responseInfo = ResponseInfo.noUsableHostError("server error");
            completeAction(responseInfo, null, completeHandler);
            return;
        }
        String serverHost2 = server.getHost();
        String serverIP2 = server.getIp();
        if (this.config.urlConverter == null) {
            serverHost = serverHost2;
            serverIP = serverIP2;
        } else {
            serverHost = this.config.urlConverter.convert(serverHost2);
            serverIP = null;
        }
        this.currentServer = server;
        String scheme = this.config.useHttps ? "https://" : "http://";
        StringBuilder sb = new StringBuilder();
        sb.append(scheme);
        sb.append(serverHost);
        sb.append(action != null ? action : "");
        String urlString = sb.toString();
        if (serverIP != null && serverIP.length() > 0) {
            toSkipDns = false;
        } else {
            toSkipDns = true;
        }
        final Request request = new Request(urlString, method, header, data, this.config.connectTimeout);
        request.host = serverHost;
        request.ip = serverIP;
        request.uploadServer = server;
        this.singleRequest.request(request, isAsync, toSkipDns, shouldRetryHandler, progressHandler, new HttpSingleRequest.RequestCompleteHandler() { // from class: com.qiniu.android.http.request.HttpRegionRequest.1
            @Override // com.qiniu.android.http.request.HttpSingleRequest.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo2, ArrayList<UploadSingleRequestMetrics> requestMetricsList, JSONObject response) {
                HttpRegionRequest.this.requestMetrics.addMetricsList(requestMetricsList);
                if (shouldRetryHandler.shouldRetry(responseInfo2, response) && HttpRegionRequest.this.config.allowBackupHost && responseInfo2.couldRegionRetry()) {
                    IUploadServer newServer = HttpRegionRequest.this.getNextServer(responseInfo2);
                    if (newServer != null) {
                        HttpRegionRequest.this.performRequest(newServer, action, isAsync, request.httpBody, header, method, shouldRetryHandler, progressHandler, completeHandler);
                        request.httpBody = null;
                        return;
                    } else {
                        request.httpBody = null;
                        HttpRegionRequest.this.completeAction(responseInfo2, response, completeHandler);
                        return;
                    }
                }
                request.httpBody = null;
                HttpRegionRequest.this.completeAction(responseInfo2, response, completeHandler);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void completeAction(ResponseInfo responseInfo, JSONObject response, RequestCompleteHandler completeHandler) {
        this.singleRequest = null;
        if (completeHandler != null) {
            completeHandler.complete(responseInfo, this.requestMetrics, response);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public IUploadServer getNextServer(ResponseInfo responseInfo) {
        if (responseInfo != null && responseInfo.isTlsError()) {
            this.isUseOldServer = true;
        }
        return this.region.getNextServer(this.isUseOldServer, responseInfo, this.currentServer);
    }
}
