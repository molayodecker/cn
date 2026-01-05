package org.conscrypt;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.ssl.SSLSocketFactory;

/* loaded from: classes3.dex */
public abstract class BaseOpenSSLSocketAdapterFactory extends SSLSocketFactory {
    private final OpenSSLSocketFactoryImpl delegate;

    protected abstract Socket wrap(OpenSSLSocketImpl openSSLSocketImpl) throws IOException;

    protected BaseOpenSSLSocketAdapterFactory(OpenSSLSocketFactoryImpl delegate) {
        this.delegate = delegate;
    }

    @Override // javax.net.ssl.SSLSocketFactory
    public String[] getDefaultCipherSuites() {
        return this.delegate.getDefaultCipherSuites();
    }

    @Override // javax.net.ssl.SSLSocketFactory
    public String[] getSupportedCipherSuites() {
        return this.delegate.getSupportedCipherSuites();
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket() throws IOException {
        return wrap((OpenSSLSocketImpl) this.delegate.createSocket());
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(String hostname, int port) throws IOException {
        return wrap((OpenSSLSocketImpl) this.delegate.createSocket(hostname, port));
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(String hostname, int port, InetAddress localHost, int localPort) throws IOException {
        return wrap((OpenSSLSocketImpl) this.delegate.createSocket(hostname, port, localHost, localPort));
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(InetAddress address, int port) throws IOException {
        return wrap((OpenSSLSocketImpl) this.delegate.createSocket(address, port));
    }

    @Override // javax.net.SocketFactory
    public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
        return wrap((OpenSSLSocketImpl) this.delegate.createSocket(address, port, localAddress, localPort));
    }

    @Override // javax.net.ssl.SSLSocketFactory
    public Socket createSocket(Socket s, String hostname, int port, boolean autoClose) throws IOException {
        return wrap((OpenSSLSocketImpl) this.delegate.createSocket(s, hostname, port, autoClose));
    }
}
