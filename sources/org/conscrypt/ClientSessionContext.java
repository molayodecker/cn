package org.conscrypt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public final class ClientSessionContext extends AbstractSessionContext {
    private SSLClientSessionCache persistentCache;
    private final Map<HostAndPort, List<NativeSslSession>> sessionsByHostAndPort;

    ClientSessionContext() {
        super(10);
        this.sessionsByHostAndPort = new HashMap();
    }

    public void setPersistentCache(SSLClientSessionCache persistentCache) {
        this.persistentCache = persistentCache;
    }

    synchronized NativeSslSession getCachedSession(String hostName, int port, SSLParametersImpl sslParameters) {
        if (hostName == null) {
            return null;
        }
        NativeSslSession session = getSession(hostName, port);
        if (session == null) {
            return null;
        }
        String protocol = session.getProtocol();
        boolean protocolFound = false;
        String[] strArr = sslParameters.enabledProtocols;
        int length = strArr.length;
        int i = 0;
        int i2 = 0;
        while (true) {
            if (i2 >= length) {
                break;
            }
            String enabledProtocol = strArr[i2];
            if (!protocol.equals(enabledProtocol)) {
                i2++;
            } else {
                protocolFound = true;
                break;
            }
        }
        if (!protocolFound) {
            return null;
        }
        String cipherSuite = session.getCipherSuite();
        boolean cipherSuiteFound = false;
        String[] enabledCipherSuites = sslParameters.getEnabledCipherSuites();
        int length2 = enabledCipherSuites.length;
        while (true) {
            if (i >= length2) {
                break;
            }
            String enabledCipherSuite = enabledCipherSuites[i];
            if (!cipherSuite.equals(enabledCipherSuite)) {
                i++;
            } else {
                cipherSuiteFound = true;
                break;
            }
        }
        if (!cipherSuiteFound) {
            return null;
        }
        if (session.isSingleUse()) {
            removeSession(session);
        }
        return session;
    }

    int size() {
        int size = 0;
        synchronized (this.sessionsByHostAndPort) {
            for (List<NativeSslSession> sessions : this.sessionsByHostAndPort.values()) {
                size += sessions.size();
            }
        }
        return size;
    }

    private NativeSslSession getSession(String host, int port) {
        byte[] data;
        NativeSslSession session;
        if (host == null) {
            return null;
        }
        HostAndPort key = new HostAndPort(host, port);
        NativeSslSession session2 = null;
        synchronized (this.sessionsByHostAndPort) {
            List<NativeSslSession> sessions = this.sessionsByHostAndPort.get(key);
            if (sessions != null && sessions.size() > 0) {
                session2 = sessions.get(0);
            }
        }
        if (session2 != null && session2.isValid()) {
            return session2;
        }
        SSLClientSessionCache sSLClientSessionCache = this.persistentCache;
        if (sSLClientSessionCache == null || (data = sSLClientSessionCache.getSessionData(host, port)) == null || (session = NativeSslSession.newInstance(this, data, host, port)) == null || !session.isValid()) {
            return null;
        }
        putSession(key, session);
        return session;
    }

    private void putSession(HostAndPort key, NativeSslSession session) {
        synchronized (this.sessionsByHostAndPort) {
            List<NativeSslSession> sessions = this.sessionsByHostAndPort.get(key);
            if (sessions == null) {
                sessions = new ArrayList();
                this.sessionsByHostAndPort.put(key, sessions);
            }
            if (sessions.size() > 0 && sessions.get(0).isSingleUse() != session.isSingleUse()) {
                while (!sessions.isEmpty()) {
                    removeSession(sessions.get(0));
                }
                this.sessionsByHostAndPort.put(key, sessions);
            }
            sessions.add(session);
        }
    }

    private void removeSession(HostAndPort key, NativeSslSession session) {
        synchronized (this.sessionsByHostAndPort) {
            List<NativeSslSession> sessions = this.sessionsByHostAndPort.get(key);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    this.sessionsByHostAndPort.remove(key);
                }
            }
        }
    }

    @Override // org.conscrypt.AbstractSessionContext
    void onBeforeAddSession(NativeSslSession session) {
        byte[] data;
        String host = session.getPeerHost();
        int port = session.getPeerPort();
        if (host == null) {
            return;
        }
        HostAndPort key = new HostAndPort(host, port);
        putSession(key, session);
        if (this.persistentCache != null && !session.isSingleUse() && (data = session.toBytes()) != null) {
            this.persistentCache.putSessionData(session.toSSLSession(), data);
        }
    }

    @Override // org.conscrypt.AbstractSessionContext
    void onBeforeRemoveSession(NativeSslSession session) {
        String host = session.getPeerHost();
        if (host == null) {
            return;
        }
        int port = session.getPeerPort();
        HostAndPort hostAndPortKey = new HostAndPort(host, port);
        removeSession(hostAndPortKey, session);
    }

    @Override // org.conscrypt.AbstractSessionContext
    NativeSslSession getSessionFromPersistentCache(byte[] sessionId) {
        return null;
    }

    private static final class HostAndPort {
        final String host;
        final int port;

        HostAndPort(String host, int port) {
            this.host = host;
            this.port = port;
        }

        public int hashCode() {
            return (this.host.hashCode() * 31) + this.port;
        }

        public boolean equals(Object o) {
            if (!(o instanceof HostAndPort)) {
                return false;
            }
            HostAndPort lhs = (HostAndPort) o;
            return this.host.equals(lhs.host) && this.port == lhs.port;
        }
    }
}
