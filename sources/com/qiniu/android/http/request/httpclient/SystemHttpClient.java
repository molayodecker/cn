package com.qiniu.android.http.request.httpclient;

import com.qiniu.android.common.Constants;
import com.qiniu.android.http.CancellationHandler;
import com.qiniu.android.http.ProgressHandler;
import com.qiniu.android.http.ProxyConfiguration;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.dns.SystemDns;
import com.qiniu.android.http.metrics.UploadSingleRequestMetrics;
import com.qiniu.android.http.request.IRequestClient;
import com.qiniu.android.http.request.Request;
import com.qiniu.android.utils.AndroidNetwork;
import com.qiniu.android.utils.AsyncRun;
import com.qiniu.android.utils.StringUtils;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ProtocolException;
import java.net.Proxy;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Connection;
import okhttp3.ConnectionPool;
import okhttp3.Dns;
import okhttp3.EventListener;
import okhttp3.Handshake;
import okhttp3.Headers;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class SystemHttpClient implements IRequestClient {
    public static final String ContentTypeHeader = "Content-Type";
    public static final String DefaultMime = "application/octet-stream";
    public static final String FormMime = "application/x-www-form-urlencoded";
    public static final String JsonMime = "application/json";
    private static ConnectionPool pool;
    private Call call;
    private IRequestClient.RequestClientCompleteHandler completeHandler;
    private Request currentRequest;
    private OkHttpClient httpClient;
    private UploadSingleRequestMetrics metrics;
    private IRequestClient.RequestClientProgress requestProgress;

    @Override // com.qiniu.android.http.request.IRequestClient
    public void request(Request request, boolean isAsync, ProxyConfiguration connectionProxy, IRequestClient.RequestClientProgress progress, IRequestClient.RequestClientCompleteHandler complete) {
        UploadSingleRequestMetrics uploadSingleRequestMetrics = new UploadSingleRequestMetrics();
        this.metrics = uploadSingleRequestMetrics;
        uploadSingleRequestMetrics.setRequest(request);
        this.currentRequest = request;
        this.httpClient = createHttpClient(connectionProxy);
        this.requestProgress = progress;
        this.completeHandler = complete;
        Request.Builder requestBuilder = createRequestBuilder(progress);
        if (requestBuilder == null) {
            ResponseInfo responseInfo = ResponseInfo.invalidArgument("invalid http request");
            handleError(request, responseInfo.statusCode, responseInfo.message, complete);
            return;
        }
        ResponseTag tag = new ResponseTag();
        Call callNewCall = this.httpClient.newCall(requestBuilder.tag(tag).build());
        this.call = callNewCall;
        if (isAsync) {
            callNewCall.enqueue(new Callback() { // from class: com.qiniu.android.http.request.httpclient.SystemHttpClient.1
                @Override // okhttp3.Callback
                public void onFailure(Call call, IOException e) {
                    e.printStackTrace();
                    String msg = e.getMessage();
                    int status = SystemHttpClient.this.getStatusCodeByException(e);
                    if (call.isCanceled()) {
                        status = -2;
                        msg = "user cancelled";
                    }
                    SystemHttpClient systemHttpClient = SystemHttpClient.this;
                    systemHttpClient.handleError(systemHttpClient.currentRequest, status, msg, SystemHttpClient.this.completeHandler);
                }

                @Override // okhttp3.Callback
                public void onResponse(Call call, final Response response) throws IOException {
                    AsyncRun.runInBack(new Runnable() { // from class: com.qiniu.android.http.request.httpclient.SystemHttpClient.1.1
                        @Override // java.lang.Runnable
                        public void run() throws Exception {
                            SystemHttpClient.this.handleResponse(SystemHttpClient.this.currentRequest, response, SystemHttpClient.this.completeHandler);
                        }
                    });
                }
            });
            return;
        }
        try {
            Response response = callNewCall.execute();
            handleResponse(request, response, complete);
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage();
            int status = getStatusCodeByException(e);
            if (this.call.isCanceled()) {
                status = -2;
                msg = "user cancelled";
            }
            handleError(request, status, msg, complete);
        }
    }

    @Override // com.qiniu.android.http.request.IRequestClient
    public synchronized void cancel() {
        Call call = this.call;
        if (call != null && !call.isCanceled()) {
            this.call.cancel();
        }
    }

    private OkHttpClient createHttpClient(ProxyConfiguration connectionProxy) {
        if (this.currentRequest == null) {
            return null;
        }
        OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder();
        if (connectionProxy != null) {
            clientBuilder.proxy(connectionProxy.proxy());
            if (connectionProxy.user != null && connectionProxy.password != null) {
                clientBuilder.proxyAuthenticator(connectionProxy.authenticator());
            }
        }
        clientBuilder.eventListener(createEventLister());
        clientBuilder.dns(new Dns() { // from class: com.qiniu.android.http.request.httpclient.SystemHttpClient.2
            @Override // okhttp3.Dns
            public List<InetAddress> lookup(String s) throws UnknownHostException {
                if (SystemHttpClient.this.currentRequest.getInetAddress() != null && s.equals(SystemHttpClient.this.currentRequest.host)) {
                    List<InetAddress> inetAddressList = new ArrayList<>();
                    inetAddressList.add(SystemHttpClient.this.currentRequest.getInetAddress());
                    return inetAddressList;
                }
                return new SystemDns().lookupInetAddress(s);
            }
        });
        clientBuilder.connectionPool(getConnectPool());
        clientBuilder.networkInterceptors().add(new Interceptor() { // from class: com.qiniu.android.http.request.httpclient.SystemHttpClient.3
            @Override // okhttp3.Interceptor
            public Response intercept(Interceptor.Chain chain) throws IOException {
                okhttp3.Request request = chain.getRequest();
                long before = System.currentTimeMillis();
                Response response = chain.proceed(request);
                long after = System.currentTimeMillis();
                ResponseTag tag = (ResponseTag) request.tag();
                String ip = "";
                try {
                    ip = chain.connection().socket().getRemoteSocketAddress().toString();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                tag.ip = ip;
                tag.duration = after - before;
                return response;
            }
        });
        clientBuilder.connectTimeout(this.currentRequest.timeout, TimeUnit.SECONDS);
        clientBuilder.readTimeout(this.currentRequest.timeout, TimeUnit.SECONDS);
        clientBuilder.writeTimeout(60L, TimeUnit.SECONDS);
        return clientBuilder.build();
    }

    private static synchronized ConnectionPool getConnectPool() {
        if (pool == null) {
            pool = new ConnectionPool(5, 10L, TimeUnit.MINUTES);
        }
        return pool;
    }

    private Request.Builder createRequestBuilder(final IRequestClient.RequestClientProgress progress) {
        RequestBody rbody;
        com.qiniu.android.http.request.Request request = this.currentRequest;
        if (request == null) {
            return null;
        }
        Headers allHeaders = Headers.of(request.allHeaders);
        if (this.currentRequest.httpMethod.equals("GET")) {
            Request.Builder requestBuilder = new Request.Builder().get().url(this.currentRequest.urlString);
            for (String key : this.currentRequest.allHeaders.keySet()) {
                String value = this.currentRequest.allHeaders.get(key);
                requestBuilder.header(key, value);
            }
            return requestBuilder;
        }
        if (!this.currentRequest.httpMethod.equals("POST")) {
            return null;
        }
        Request.Builder requestBuilder2 = new Request.Builder().url(this.currentRequest.urlString);
        Request.Builder requestBuilder3 = requestBuilder2.headers(allHeaders);
        if (this.currentRequest.httpBody.length > 0) {
            MediaType type = MediaType.parse("application/octet-stream");
            String contentType = this.currentRequest.allHeaders.get("Content-Type");
            if (contentType != null) {
                type = MediaType.parse(contentType);
            }
            rbody = new ByteBody(type, this.currentRequest.httpBody);
        } else {
            rbody = new ByteBody(null, new byte[0]);
        }
        return requestBuilder3.post(new CountingRequestBody(rbody, new ProgressHandler() { // from class: com.qiniu.android.http.request.httpclient.SystemHttpClient.4
            @Override // com.qiniu.android.http.ProgressHandler
            public void onProgress(long bytesWritten, long totalSize) {
                IRequestClient.RequestClientProgress requestClientProgress = progress;
                if (requestClientProgress != null) {
                    requestClientProgress.progress(bytesWritten, totalSize);
                }
            }
        }, this.currentRequest.httpBody.length, null));
    }

    private EventListener createEventLister() {
        return new EventListener() { // from class: com.qiniu.android.http.request.httpclient.SystemHttpClient.5
            @Override // okhttp3.EventListener
            public void callStart(Call call) {
                SystemHttpClient.this.metrics.startDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void dnsStart(Call call, String domainName) {
                SystemHttpClient.this.metrics.domainLookupStartDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void dnsEnd(Call call, String domainName, List<InetAddress> inetAddressList) {
                SystemHttpClient.this.metrics.domainLookupEndDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void connectStart(Call call, InetSocketAddress inetSocketAddress, Proxy proxy) {
                SystemHttpClient.this.metrics.connectStartDate = new Date();
                SystemHttpClient.this.metrics.remoteAddress = inetSocketAddress.getAddress().getHostAddress();
                SystemHttpClient.this.metrics.remotePort = Integer.valueOf(inetSocketAddress.getPort());
                SystemHttpClient.this.metrics.localAddress = AndroidNetwork.getHostIP();
            }

            @Override // okhttp3.EventListener
            public void secureConnectStart(Call call) {
                SystemHttpClient.this.metrics.connectEndDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void secureConnectEnd(Call call, Handshake handshake) {
                SystemHttpClient.this.metrics.secureConnectionStartDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void connectEnd(Call call, InetSocketAddress inetSocketAddress, Proxy proxy, Protocol protocol) {
                SystemHttpClient.this.metrics.secureConnectionEndDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void connectFailed(Call call, InetSocketAddress inetSocketAddress, Proxy proxy, Protocol protocol, IOException ioe) {
                SystemHttpClient.this.metrics.connectEndDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void connectionAcquired(Call call, Connection connection) {
            }

            @Override // okhttp3.EventListener
            public void connectionReleased(Call call, Connection connection) {
            }

            @Override // okhttp3.EventListener
            public void requestHeadersStart(Call call) {
                SystemHttpClient.this.metrics.requestStartDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void requestHeadersEnd(Call call, okhttp3.Request request) {
                SystemHttpClient.this.metrics.countOfRequestHeaderBytesSent = request.headers().toString().length();
            }

            @Override // okhttp3.EventListener
            public void requestBodyStart(Call call) {
            }

            @Override // okhttp3.EventListener
            public void requestBodyEnd(Call call, long byteCount) {
                SystemHttpClient.this.metrics.requestEndDate = new Date();
                SystemHttpClient.this.metrics.countOfRequestBodyBytesSent = byteCount;
            }

            @Override // okhttp3.EventListener
            public void requestFailed(Call call, IOException ioe) {
                SystemHttpClient.this.metrics.requestEndDate = new Date();
                SystemHttpClient.this.metrics.countOfRequestBodyBytesSent = 0L;
            }

            @Override // okhttp3.EventListener
            public void responseHeadersStart(Call call) {
                SystemHttpClient.this.metrics.responseStartDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void responseHeadersEnd(Call call, Response response) {
            }

            @Override // okhttp3.EventListener
            public void responseBodyStart(Call call) {
            }

            @Override // okhttp3.EventListener
            public void responseBodyEnd(Call call, long byteCount) {
                SystemHttpClient.this.metrics.responseEndDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void responseFailed(Call call, IOException ioe) {
                SystemHttpClient.this.metrics.responseEndDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void callEnd(Call call) {
                SystemHttpClient.this.metrics.endDate = new Date();
            }

            @Override // okhttp3.EventListener
            public void callFailed(Call call, IOException ioe) {
                SystemHttpClient.this.metrics.endDate = new Date();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void handleError(com.qiniu.android.http.request.Request request, int responseCode, String errorMsg, IRequestClient.RequestClientCompleteHandler complete) {
        UploadSingleRequestMetrics uploadSingleRequestMetrics = this.metrics;
        if (uploadSingleRequestMetrics != null && uploadSingleRequestMetrics.response == null) {
            ResponseInfo info = ResponseInfo.create(request, responseCode, null, null, errorMsg);
            this.metrics.response = info;
            this.metrics.response = null;
            this.metrics.request = null;
            complete.complete(info, this.metrics, info.response);
            releaseResource();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void handleResponse(com.qiniu.android.http.request.Request request, Response response, IRequestClient.RequestClientCompleteHandler complete) throws Exception {
        UploadSingleRequestMetrics uploadSingleRequestMetrics = this.metrics;
        if (uploadSingleRequestMetrics != null && uploadSingleRequestMetrics.response == null) {
            int statusCode = response.code();
            HashMap<String, String> responseHeader = new HashMap<>();
            int headerCount = response.headers().size();
            for (int i = 0; i < headerCount; i++) {
                String name = response.headers().name(i).toLowerCase();
                String value = response.headers().value(i);
                responseHeader.put(name, value);
            }
            byte[] responseBody = null;
            JSONObject responseJson = null;
            String errorMessage = null;
            try {
                responseBody = response.body().bytes();
            } catch (IOException e) {
                errorMessage = e.getMessage();
            }
            if (responseBody == null) {
                errorMessage = response.message();
            } else if (responseContentType(response) != "application/json") {
                String responseString = new String(responseBody);
                if (responseString.length() > 0) {
                    try {
                        responseJson = new JSONObject(responseString);
                    } catch (Exception e2) {
                    }
                }
            } else {
                try {
                    responseJson = buildJsonResp(responseBody);
                } catch (Exception e3) {
                    statusCode = -1015;
                    errorMessage = e3.getMessage();
                }
            }
            ResponseInfo info = ResponseInfo.create(request, statusCode, responseHeader, responseJson, errorMessage);
            this.metrics.response = info;
            complete.complete(info, this.metrics, info.response);
            releaseResource();
        }
    }

    private void releaseResource() {
        this.currentRequest = null;
        this.requestProgress = null;
        this.completeHandler = null;
        this.metrics = null;
        this.httpClient = null;
        this.call = null;
    }

    private static String responseContentType(Response response) {
        MediaType mediaType = response.body().get$contentType();
        if (mediaType == null) {
            return "";
        }
        return mediaType.type() + MqttTopic.TOPIC_LEVEL_SEPARATOR + mediaType.subtype();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getStatusCodeByException(Exception e) {
        String msg = e.getMessage();
        if ((msg != null && msg.contains("Canceled")) || (e instanceof CancellationHandler.CancellationException)) {
            return -2;
        }
        if (e instanceof UnknownHostException) {
            return ResponseInfo.UnknownHost;
        }
        if (msg != null && msg.indexOf("Broken pipe") == 0) {
            return ResponseInfo.NetworkConnectionLost;
        }
        if (e instanceof SocketTimeoutException) {
            return ResponseInfo.TimedOut;
        }
        if (e instanceof ConnectException) {
            return -1004;
        }
        if (e instanceof ProtocolException) {
            return 100;
        }
        if (!(e instanceof SSLException)) {
            return -1;
        }
        return ResponseInfo.NetworkSSLError;
    }

    private static JSONObject buildJsonResp(byte[] body) throws Exception {
        String str = new String(body, Constants.UTF_8);
        if (StringUtils.isNullOrEmpty(str)) {
            return new JSONObject();
        }
        return new JSONObject(str);
    }

    private static class ResponseTag {
        public long duration;
        public String ip;

        private ResponseTag() {
            this.ip = "";
            this.duration = -1L;
        }
    }
}
