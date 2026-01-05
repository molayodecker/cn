package org.conscrypt;

import java.io.FileDescriptor;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.net.SocketException;
import java.nio.channels.SocketChannel;
import java.security.PrivateKey;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;

/* loaded from: classes3.dex */
public class PreKitKatPlatformOpenSSLSocketImplAdapter extends org.apache.harmony.xnet.provider.jsse.OpenSSLSocketImpl {
    private final AbstractConscryptSocket delegate;

    public PreKitKatPlatformOpenSSLSocketImplAdapter(AbstractConscryptSocket delegate) throws IOException {
        super((org.apache.harmony.xnet.provider.jsse.SSLParametersImpl) null);
        this.delegate = delegate;
    }

    public void close() throws IOException {
        this.delegate.close();
    }

    public InputStream getInputStream() throws IOException {
        return this.delegate.getInputStream();
    }

    public int getLocalPort() {
        return this.delegate.getLocalPort();
    }

    public OutputStream getOutputStream() throws IOException {
        return this.delegate.getOutputStream();
    }

    public int getPort() {
        return this.delegate.getPort();
    }

    public void connect(SocketAddress sockaddr, int timeout) throws IOException {
        this.delegate.connect(sockaddr, timeout);
    }

    public void connect(SocketAddress sockaddr) throws IOException {
        this.delegate.connect(sockaddr);
    }

    public void bind(SocketAddress sockaddr) throws IOException {
        this.delegate.bind(sockaddr);
    }

    public SocketAddress getRemoteSocketAddress() {
        return this.delegate.getRemoteSocketAddress();
    }

    public SocketAddress getLocalSocketAddress() {
        return this.delegate.getLocalSocketAddress();
    }

    public InetAddress getLocalAddress() {
        return this.delegate.getLocalAddress();
    }

    public InetAddress getInetAddress() {
        return this.delegate.getInetAddress();
    }

    public String toString() {
        return this.delegate.toString();
    }

    public void setSoLinger(boolean on, int linger) throws SocketException {
        this.delegate.setSoLinger(on, linger);
    }

    public void setTcpNoDelay(boolean on) throws SocketException {
        this.delegate.setTcpNoDelay(on);
    }

    public void setReuseAddress(boolean on) throws SocketException {
        this.delegate.setReuseAddress(on);
    }

    public void setKeepAlive(boolean on) throws SocketException {
        this.delegate.setKeepAlive(on);
    }

    public void setTrafficClass(int tos) throws SocketException {
        this.delegate.setTrafficClass(tos);
    }

    public void setSoTimeout(int to) throws SocketException {
        this.delegate.setSoTimeout(to);
    }

    public void setSendBufferSize(int size) throws SocketException {
        this.delegate.setSendBufferSize(size);
    }

    public void setReceiveBufferSize(int size) throws SocketException {
        this.delegate.setReceiveBufferSize(size);
    }

    public boolean getTcpNoDelay() throws SocketException {
        return this.delegate.getTcpNoDelay();
    }

    public boolean getReuseAddress() throws SocketException {
        return this.delegate.getReuseAddress();
    }

    public boolean getKeepAlive() throws SocketException {
        return this.delegate.getKeepAlive();
    }

    public int getSoTimeout() throws SocketException {
        return this.delegate.getSoTimeout();
    }

    public int getSoLinger() throws SocketException {
        return this.delegate.getSoLinger();
    }

    public int getSendBufferSize() throws SocketException {
        return this.delegate.getSendBufferSize();
    }

    public int getReceiveBufferSize() throws SocketException {
        return this.delegate.getReceiveBufferSize();
    }

    public boolean isConnected() {
        return this.delegate.isConnected();
    }

    public boolean isClosed() {
        return this.delegate.isClosed();
    }

    public boolean isBound() {
        return this.delegate.isBound();
    }

    public boolean isOutputShutdown() {
        return this.delegate.isOutputShutdown();
    }

    public boolean isInputShutdown() {
        return this.delegate.isInputShutdown();
    }

    public void shutdownInput() throws IOException {
        this.delegate.shutdownInput();
    }

    public void shutdownOutput() throws IOException {
        this.delegate.shutdownOutput();
    }

    public void setOOBInline(boolean oobinline) throws SocketException {
        this.delegate.setOOBInline(oobinline);
    }

    public boolean getOOBInline() throws SocketException {
        return this.delegate.getOOBInline();
    }

    public int getTrafficClass() throws SocketException {
        return this.delegate.getTrafficClass();
    }

    public void sendUrgentData(int value) throws IOException {
        this.delegate.sendUrgentData(value);
    }

    public SocketChannel getChannel() {
        return this.delegate.getChannel();
    }

    public FileDescriptor getFileDescriptor$() {
        return this.delegate.getFileDescriptor$();
    }

    public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {
        this.delegate.setPerformancePreferences(connectionTime, latency, bandwidth);
    }

    public String[] getSupportedCipherSuites() {
        return this.delegate.getSupportedCipherSuites();
    }

    public String[] getEnabledCipherSuites() {
        return this.delegate.getEnabledCipherSuites();
    }

    public void setEnabledCipherSuites(String[] suites) {
        this.delegate.setEnabledCipherSuites(suites);
    }

    public String[] getSupportedProtocols() {
        return this.delegate.getSupportedProtocols();
    }

    public String[] getEnabledProtocols() {
        return this.delegate.getEnabledProtocols();
    }

    public void setEnabledProtocols(String[] protocols) {
        this.delegate.setEnabledProtocols(protocols);
    }

    public SSLSession getSession() {
        return this.delegate.getSession();
    }

    public void addHandshakeCompletedListener(HandshakeCompletedListener listener) {
        this.delegate.addHandshakeCompletedListener(listener);
    }

    public void removeHandshakeCompletedListener(HandshakeCompletedListener listener) {
        this.delegate.removeHandshakeCompletedListener(listener);
    }

    public void startHandshake() throws IOException {
        this.delegate.startHandshake();
    }

    public void setUseClientMode(boolean mode) {
        this.delegate.setUseClientMode(mode);
    }

    public boolean getUseClientMode() {
        return this.delegate.getUseClientMode();
    }

    public void setNeedClientAuth(boolean need) {
        this.delegate.setNeedClientAuth(need);
    }

    public void setWantClientAuth(boolean want) {
        this.delegate.setWantClientAuth(want);
    }

    public boolean getNeedClientAuth() {
        return this.delegate.getNeedClientAuth();
    }

    public boolean getWantClientAuth() {
        return this.delegate.getWantClientAuth();
    }

    public void setEnableSessionCreation(boolean flag) {
        this.delegate.setEnableSessionCreation(flag);
    }

    public boolean getEnableSessionCreation() {
        return this.delegate.getEnableSessionCreation();
    }

    public SSLParameters getSSLParameters() {
        return this.delegate.getSSLParameters();
    }

    public void setSSLParameters(SSLParameters p) {
        this.delegate.setSSLParameters(p);
    }

    public void clientCertificateRequested(byte[] keyTypeBytes, byte[][] asn1DerEncodedPrincipals) throws SSLException, CertificateEncodingException {
        throw new RuntimeException("Shouldn't be here!");
    }

    public void handshakeCompleted() {
        throw new RuntimeException("Shouldn't be here!");
    }

    public void verifyCertificateChain(byte[][] bytes, String authMethod) throws CertificateException {
        throw new RuntimeException("Shouldn't be here!");
    }

    public void setUseSessionTickets(boolean useSessionTickets) {
        this.delegate.setUseSessionTickets(useSessionTickets);
    }

    public void setHostname(String hostname) {
        this.delegate.setHostname(hostname);
    }

    public void setChannelIdEnabled(boolean enabled) {
        this.delegate.setChannelIdEnabled(enabled);
    }

    public byte[] getChannelId() throws SSLException {
        return this.delegate.getChannelId();
    }

    public void setChannelIdPrivateKey(PrivateKey privateKey) {
        this.delegate.setChannelIdPrivateKey(privateKey);
    }

    public void setSoWriteTimeout(int writeTimeoutMilliseconds) throws SocketException {
        this.delegate.setSoWriteTimeout(writeTimeoutMilliseconds);
    }

    public int getSoWriteTimeout() throws SocketException {
        return this.delegate.getSoWriteTimeout();
    }

    public void setHandshakeTimeout(int handshakeTimeoutMilliseconds) throws SocketException {
        this.delegate.setHandshakeTimeout(handshakeTimeoutMilliseconds);
    }

    public byte[] getNpnSelectedProtocol() {
        return this.delegate.getNpnSelectedProtocol();
    }

    public void setNpnProtocols(byte[] npnProtocols) {
        this.delegate.setNpnProtocols(npnProtocols);
    }

    public byte[] getAlpnSelectedProtocol() {
        return this.delegate.getAlpnSelectedProtocol();
    }

    public void setAlpnProtocols(byte[] alpnProtocols) {
        this.delegate.setAlpnProtocols(alpnProtocols);
    }
}
