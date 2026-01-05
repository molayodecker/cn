package org.apache.http.conn;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.util.Arrays;
import org.apache.http.HttpHost;

/* loaded from: classes3.dex */
public class HttpHostConnectException extends ConnectException {
    private static final long serialVersionUID = -3194482710275220224L;
    private final HttpHost host;

    @Deprecated
    public HttpHostConnectException(HttpHost host, ConnectException cause) {
        this(cause, host, (InetAddress[]) null);
    }

    public HttpHostConnectException(IOException cause, HttpHost host, InetAddress... remoteAddresses) {
        String str;
        String str2;
        StringBuilder sb = new StringBuilder();
        sb.append("Connect to ");
        sb.append(host != null ? host.toHostString() : "remote host");
        if (remoteAddresses == null || remoteAddresses.length <= 0) {
            str = "";
        } else {
            str = " " + Arrays.asList(remoteAddresses);
        }
        sb.append(str);
        if (cause == null || cause.getMessage() == null) {
            str2 = " refused";
        } else {
            str2 = " failed: " + cause.getMessage();
        }
        sb.append(str2);
        super(sb.toString());
        this.host = host;
        initCause(cause);
    }

    public HttpHost getHost() {
        return this.host;
    }
}
