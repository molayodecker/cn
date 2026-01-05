package org.conscrypt;

import java.util.Arrays;
import java.util.List;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSocket;

/* loaded from: classes3.dex */
final class ApplicationProtocolSelectorAdapter {
    private static final int NO_PROTOCOL_SELECTED = -1;
    private final SSLEngine engine;
    private final ApplicationProtocolSelector selector;
    private final SSLSocket socket;

    ApplicationProtocolSelectorAdapter(SSLEngine engine, ApplicationProtocolSelector selector) {
        this.engine = (SSLEngine) Preconditions.checkNotNull(engine, "engine");
        this.socket = null;
        this.selector = (ApplicationProtocolSelector) Preconditions.checkNotNull(selector, "selector");
    }

    ApplicationProtocolSelectorAdapter(SSLSocket socket, ApplicationProtocolSelector selector) {
        this.engine = null;
        this.socket = (SSLSocket) Preconditions.checkNotNull(socket, "socket");
        this.selector = (ApplicationProtocolSelector) Preconditions.checkNotNull(selector, "selector");
    }

    int selectApplicationProtocol(byte[] encodedProtocols) {
        String selected;
        if (encodedProtocols == null || encodedProtocols.length == 0) {
            return -1;
        }
        List<String> protocols = Arrays.asList(SSLUtils.decodeProtocols(encodedProtocols));
        SSLEngine sSLEngine = this.engine;
        if (sSLEngine != null) {
            selected = this.selector.selectApplicationProtocol(sSLEngine, protocols);
        } else {
            selected = this.selector.selectApplicationProtocol(this.socket, protocols);
        }
        if (selected == null || selected.isEmpty()) {
            return -1;
        }
        int offset = 0;
        for (String protocol : protocols) {
            if (selected.equals(protocol)) {
                return offset;
            }
            offset += protocol.length() + 1;
        }
        return -1;
    }
}
