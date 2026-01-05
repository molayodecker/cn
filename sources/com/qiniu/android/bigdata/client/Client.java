package com.qiniu.android.bigdata.client;

import com.facebook.common.util.UriUtil;
import com.qiniu.android.common.Constants;
import com.qiniu.android.http.CancellationHandler;
import com.qiniu.android.http.ProgressHandler;
import com.qiniu.android.http.ProxyConfiguration;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.UrlConverter;
import com.qiniu.android.http.UserAgent;
import com.qiniu.android.http.dns.Dns;
import com.qiniu.android.http.dns.DnsPrefetcher;
import com.qiniu.android.http.dns.IDnsNetworkAddress;
import com.qiniu.android.http.request.httpclient.CountingRequestBody;
import com.qiniu.android.http.request.httpclient.MultipartBody;
import com.qiniu.android.storage.UpCancellationSignal;
import com.qiniu.android.storage.UpToken;
import com.qiniu.android.utils.AsyncRun;
import com.qiniu.android.utils.StringMap;
import com.qiniu.android.utils.StringUtils;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class Client {
    public static final String ContentTypeHeader = "Content-Type";
    public static final String DefaultMime = "application/octet-stream";
    public static final String FormMime = "application/x-www-form-urlencoded";
    public static final String JsonMime = "application/json";
    private final UrlConverter converter;
    private OkHttpClient httpClient;

    public Client() {
        this(null, 10, 30, null, null);
    }

    public Client(ProxyConfiguration proxy, int connectTimeout, int responseTimeout, UrlConverter converter, Dns dns) {
        this.converter = converter;
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        if (proxy != null) {
            builder.proxy(proxy.proxy());
            if (proxy.user != null && proxy.password != null) {
                builder.proxyAuthenticator(proxy.authenticator());
            }
        }
        builder.dns(new okhttp3.Dns() { // from class: com.qiniu.android.bigdata.client.Client.1
            @Override // okhttp3.Dns
            public List<InetAddress> lookup(String hostname) throws UnknownHostException {
                InetAddress address;
                List<IDnsNetworkAddress> networkAddressList = DnsPrefetcher.getInstance().getInetAddressByHost(hostname);
                if (networkAddressList != null && networkAddressList.size() > 0) {
                    List<InetAddress> inetAddressList = new ArrayList<>();
                    for (IDnsNetworkAddress networkAddress : networkAddressList) {
                        if (networkAddress.getIpValue() != null && (address = InetAddress.getByName(networkAddress.getIpValue())) != null) {
                            inetAddressList.add(address);
                        }
                    }
                    if (inetAddressList.size() > 0) {
                        return inetAddressList;
                    }
                }
                return okhttp3.Dns.SYSTEM.lookup(hostname);
            }
        });
        builder.networkInterceptors().add(new Interceptor() { // from class: com.qiniu.android.bigdata.client.Client.2
            @Override // okhttp3.Interceptor
            public Response intercept(Interceptor.Chain chain) throws IOException {
                Request request = chain.request();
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
        builder.connectTimeout(connectTimeout, TimeUnit.SECONDS);
        builder.readTimeout(responseTimeout, TimeUnit.SECONDS);
        builder.writeTimeout(0L, TimeUnit.SECONDS);
        this.httpClient = builder.build();
    }

    private static String via(Response response) {
        String via = response.header("X-Via", "");
        if (!via.equals("")) {
            return via;
        }
        String via2 = response.header("X-Px", "");
        if (!via2.equals("")) {
            return via2;
        }
        String via3 = response.header("Fw-Via", "");
        return !via3.equals("") ? via3 : via3;
    }

    private static String ctype(Response response) {
        MediaType mediaType = response.body().get$contentType();
        if (mediaType == null) {
            return "";
        }
        return mediaType.type() + MqttTopic.TOPIC_LEVEL_SEPARATOR + mediaType.subtype();
    }

    private static JSONObject buildJsonResp(byte[] body) throws Exception {
        String str = new String(body, Constants.UTF_8);
        if (StringUtils.isNullOrEmpty(str)) {
            return new JSONObject();
        }
        return new JSONObject(str);
    }

    private static ResponseInfo buildResponseInfo(Response response, String ip, long duration, UpToken upToken, long totalSize) throws IOException {
        int code = response.code();
        String reqId = response.header("X-Reqid");
        if (reqId != null) {
            String str = reqId.trim().split(",")[0];
        }
        byte[] body = null;
        String error = null;
        try {
            body = response.body().bytes();
        } catch (IOException e) {
            error = e.getMessage();
        }
        JSONObject json = null;
        if (ctype(response).equals("application/json") && body != null) {
            try {
                json = buildJsonResp(body);
                if (response.code() != 200) {
                    String err = new String(body, Constants.UTF_8);
                    error = json.optString("error", err);
                }
            } catch (Exception e2) {
                if (response.code() < 300) {
                    error = e2.getMessage();
                }
            }
        } else {
            error = body == null ? "null body" : new String(body);
        }
        HashMap<String, String> responseHeader = new HashMap<>();
        int headerCount = response.headers().size();
        for (int i = 0; i < headerCount; i++) {
            String name = response.headers().name(i).toLowerCase();
            String value = response.headers().value(i);
            responseHeader.put(name, value);
        }
        return ResponseInfo.create(null, code, responseHeader, json, error);
    }

    private static long getContentLength(Response response) {
        try {
            RequestBody body = response.request().body();
            if (body == null) {
                return 0L;
            }
            return body.contentLength();
        } catch (Throwable th) {
            return -1L;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void onRet(Response response, String ip, long duration, UpToken upToken, long totalSize, final CompletionHandler complete) throws IOException {
        final ResponseInfo info = buildResponseInfo(response, ip, duration, upToken, totalSize);
        AsyncRun.runInMain(new Runnable() { // from class: com.qiniu.android.bigdata.client.Client.3
            @Override // java.lang.Runnable
            public void run() {
                CompletionHandler completionHandler = complete;
                ResponseInfo responseInfo = info;
                completionHandler.complete(responseInfo, responseInfo.response);
            }
        });
    }

    public void asyncSend(final Request.Builder requestBuilder, StringMap headers, final UpToken upToken, final long totalSize, final CompletionHandler complete) {
        if (headers != null) {
            headers.forEach(new StringMap.Consumer() { // from class: com.qiniu.android.bigdata.client.Client.4
                @Override // com.qiniu.android.utils.StringMap.Consumer
                public void accept(String key, Object value) {
                    requestBuilder.header(key, value.toString());
                }
            });
        }
        if (upToken != null) {
            requestBuilder.header("User-Agent", UserAgent.instance().getUa(upToken.accessKey));
        } else {
            requestBuilder.header("User-Agent", UserAgent.instance().getUa("pandora"));
        }
        ResponseTag tag = new ResponseTag();
        this.httpClient.newCall(requestBuilder.tag(tag).build()).enqueue(new Callback() { // from class: com.qiniu.android.bigdata.client.Client.5
            @Override // okhttp3.Callback
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                int statusCode = -1;
                String msg = e.getMessage();
                if (e instanceof CancellationHandler.CancellationException) {
                    statusCode = -2;
                } else if (e instanceof UnknownHostException) {
                    statusCode = ResponseInfo.UnknownHost;
                } else if (msg != null && msg.indexOf("Broken pipe") == 0) {
                    statusCode = ResponseInfo.NetworkConnectionLost;
                } else if (e instanceof SocketTimeoutException) {
                    statusCode = ResponseInfo.TimedOut;
                } else if (e instanceof ConnectException) {
                    statusCode = -1004;
                }
                ResponseInfo responseInfo = ResponseInfo.create(null, statusCode, null, null, e.getMessage());
                complete.complete(responseInfo, null);
            }

            @Override // okhttp3.Callback
            public void onResponse(Call call, Response response) throws IOException {
                ResponseTag tag2 = (ResponseTag) response.request().tag();
                Client.onRet(response, tag2.ip, tag2.duration, upToken, totalSize, complete);
            }
        });
    }

    public void asyncPost(String url, byte[] body, StringMap headers, UpToken upToken, long totalSize, ProgressHandler progressHandler, CompletionHandler completionHandler, UpCancellationSignal c) {
        asyncPost(url, body, 0, body.length, headers, upToken, totalSize, progressHandler, completionHandler, c);
    }

    public void asyncPost(String url, byte[] body, int offset, int size, StringMap headers, UpToken upToken, long totalSize, ProgressHandler progressHandler, CompletionHandler completionHandler, CancellationHandler c) {
        String url2;
        RequestBody rbody;
        Object ct;
        UrlConverter urlConverter = this.converter;
        if (urlConverter == null) {
            url2 = url;
        } else {
            url2 = urlConverter.convert(url);
        }
        if (body != null && body.length > 0) {
            MediaType t = MediaType.parse("application/octet-stream");
            if (headers != null && (ct = headers.get("Content-Type")) != null) {
                t = MediaType.parse(ct.toString());
            }
            rbody = RequestBody.create(t, body, offset, size);
        } else {
            rbody = RequestBody.create((MediaType) null, new byte[0]);
        }
        Request.Builder requestBuilder = new Request.Builder().url(url2).post((progressHandler == null && c == null) ? rbody : new CountingRequestBody(rbody, progressHandler, totalSize, c));
        asyncSend(requestBuilder, headers, upToken, totalSize, completionHandler);
    }

    public void asyncMultipartPost(String url, PostArgs args, UpToken upToken, ProgressHandler progressHandler, CompletionHandler completionHandler, CancellationHandler c) {
        RequestBody file;
        long totalSize;
        if (args.file != null) {
            file = RequestBody.create(MediaType.parse(args.mimeType), args.file);
            totalSize = args.file.length();
        } else {
            file = RequestBody.create(MediaType.parse(args.mimeType), args.data);
            totalSize = args.data.length;
        }
        asyncMultipartPost(url, args.params, upToken, totalSize, progressHandler, args.fileName, file, completionHandler, c);
    }

    private void asyncMultipartPost(String url, StringMap fields, UpToken upToken, long totalSize, ProgressHandler progressHandler, String fileName, RequestBody file, CompletionHandler completionHandler, CancellationHandler cancellationHandler) {
        String url2;
        UrlConverter urlConverter = this.converter;
        if (urlConverter == null) {
            url2 = url;
        } else {
            url2 = urlConverter.convert(url);
        }
        final MultipartBody.Builder mb = new MultipartBody.Builder();
        mb.addFormDataPart(UriUtil.LOCAL_FILE_SCHEME, fileName, file);
        fields.forEach(new StringMap.Consumer() { // from class: com.qiniu.android.bigdata.client.Client.6
            @Override // com.qiniu.android.utils.StringMap.Consumer
            public void accept(String key, Object value) {
                mb.addFormDataPart(key, value.toString());
            }
        });
        mb.setType(MediaType.parse("multipart/form-data"));
        RequestBody body = mb.build();
        Request.Builder requestBuilder = new Request.Builder().url(url2).post((progressHandler == null && cancellationHandler == null) ? body : new CountingRequestBody(body, progressHandler, totalSize, cancellationHandler));
        asyncSend(requestBuilder, null, upToken, totalSize, completionHandler);
    }

    public void asyncGet(String url, StringMap headers, UpToken upToken, CompletionHandler completionHandler) {
        Request.Builder requestBuilder = new Request.Builder().get().url(url);
        asyncSend(requestBuilder, headers, upToken, 0L, completionHandler);
    }

    public ResponseInfo syncGet(String url, StringMap headers) {
        Request.Builder requestBuilder = new Request.Builder().get().url(url);
        return send(requestBuilder, headers);
    }

    private ResponseInfo send(final Request.Builder requestBuilder, StringMap headers) {
        if (headers != null) {
            headers.forEach(new StringMap.Consumer() { // from class: com.qiniu.android.bigdata.client.Client.7
                @Override // com.qiniu.android.utils.StringMap.Consumer
                public void accept(String key, Object value) {
                    requestBuilder.header(key, value.toString());
                }
            });
        }
        requestBuilder.header("User-Agent", UserAgent.instance().getUa(""));
        System.currentTimeMillis();
        ResponseTag tag = new ResponseTag();
        Request req = requestBuilder.tag(tag).build();
        try {
            Response res = this.httpClient.newCall(req).execute();
            return buildResponseInfo(res, tag.ip, tag.duration, null, 0L);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseInfo.create(null, -1, null, null, e.getMessage());
        }
    }

    public ResponseInfo syncMultipartPost(String url, PostArgs args, UpToken upToken) {
        RequestBody file;
        long totalSize;
        if (args.file != null) {
            file = RequestBody.create(MediaType.parse(args.mimeType), args.file);
            totalSize = args.file.length();
        } else {
            file = RequestBody.create(MediaType.parse(args.mimeType), args.data);
            totalSize = args.data.length;
        }
        return syncMultipartPost(url, args.params, upToken, totalSize, args.fileName, file);
    }

    private ResponseInfo syncMultipartPost(String url, StringMap fields, UpToken upToken, long totalSize, String fileName, RequestBody file) {
        final MultipartBody.Builder mb = new MultipartBody.Builder();
        mb.addFormDataPart(UriUtil.LOCAL_FILE_SCHEME, fileName, file);
        fields.forEach(new StringMap.Consumer() { // from class: com.qiniu.android.bigdata.client.Client.8
            @Override // com.qiniu.android.utils.StringMap.Consumer
            public void accept(String key, Object value) {
                mb.addFormDataPart(key, value.toString());
            }
        });
        mb.setType(MediaType.parse("multipart/form-data"));
        RequestBody body = mb.build();
        Request.Builder requestBuilder = new Request.Builder().url(url).post(body);
        return syncSend(requestBuilder, null, upToken, totalSize);
    }

    public ResponseInfo syncSend(final Request.Builder requestBuilder, StringMap headers, UpToken upToken, long totalSize) {
        Request req;
        if (headers != null) {
            headers.forEach(new StringMap.Consumer() { // from class: com.qiniu.android.bigdata.client.Client.9
                @Override // com.qiniu.android.utils.StringMap.Consumer
                public void accept(String key, Object value) {
                    requestBuilder.header(key, value.toString());
                }
            });
        }
        requestBuilder.header("User-Agent", UserAgent.instance().getUa(upToken.accessKey));
        ResponseTag tag = new ResponseTag();
        try {
            req = requestBuilder.tag(tag).build();
        } catch (Exception e) {
            e = e;
        }
        try {
            Response response = this.httpClient.newCall(req).execute();
            return buildResponseInfo(response, tag.ip, tag.duration, upToken, totalSize);
        } catch (Exception e2) {
            e = e2;
            e.printStackTrace();
            int statusCode = -1;
            String msg = e.getMessage();
            if (e instanceof UnknownHostException) {
                statusCode = ResponseInfo.UnknownHost;
            } else if (msg != null && msg.indexOf("Broken pipe") == 0) {
                statusCode = ResponseInfo.NetworkConnectionLost;
            } else if (e instanceof SocketTimeoutException) {
                statusCode = ResponseInfo.TimedOut;
            } else if (e instanceof ConnectException) {
                statusCode = -1004;
            }
            return ResponseInfo.create(null, statusCode, null, null, e.getMessage());
        }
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
