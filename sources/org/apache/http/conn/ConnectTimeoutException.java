package org.apache.http.conn;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.InetAddress;
import java.util.Arrays;
import org.apache.http.HttpHost;

/* loaded from: classes3.dex */
public class ConnectTimeoutException extends InterruptedIOException {
    private static final long serialVersionUID = -4816682903149535989L;
    private final HttpHost host;

    public ConnectTimeoutException() {
        this.host = null;
    }

    public ConnectTimeoutException(String message) {
        super(message);
        this.host = null;
    }

    public ConnectTimeoutException(IOException cause, HttpHost host, InetAddress... remoteAddresses) {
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
            str2 = " timed out";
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
