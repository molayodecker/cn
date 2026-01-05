package com.qiniu.android.http.request;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public class Request {
    public static final String HttpMethodGet = "GET";
    public static final String HttpMethodPOST = "POST";
    public final Map<String, String> allHeaders;
    public String host;
    public byte[] httpBody;
    public final String httpMethod;
    public String ip;
    public final int timeout;
    protected IUploadServer uploadServer;
    public final String urlString;

    public Request(String urlString, String httpMethod, Map<String, String> allHeaders, byte[] httpBody, int timeout) {
        this.urlString = urlString;
        this.httpMethod = httpMethod != null ? httpMethod : "GET";
        this.allHeaders = allHeaders != null ? allHeaders : new HashMap<>();
        this.httpBody = httpBody != null ? httpBody : new byte[0];
        this.timeout = timeout;
    }

    public InetAddress getInetAddress() throws UnknownHostException {
        IUploadServer iUploadServer;
        if (this.host == null || (iUploadServer = this.uploadServer) == null || iUploadServer.getIp() == null) {
            return null;
        }
        try {
            InetAddress ipAddress = InetAddress.getByName(this.uploadServer.getIp());
            return InetAddress.getByAddress(this.host, ipAddress.getAddress());
        } catch (Exception e) {
            return null;
        }
    }

    protected boolean isValid() {
        return this.urlString == null || this.httpMethod == null;
    }
}
