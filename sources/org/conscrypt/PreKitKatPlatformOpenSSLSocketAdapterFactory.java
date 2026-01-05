package org.conscrypt;

import java.io.IOException;
import java.net.Socket;

/* loaded from: classes3.dex */
public class PreKitKatPlatformOpenSSLSocketAdapterFactory extends BaseOpenSSLSocketAdapterFactory {
    public PreKitKatPlatformOpenSSLSocketAdapterFactory(OpenSSLSocketFactoryImpl delegate) {
        super(delegate);
    }

    @Override // org.conscrypt.BaseOpenSSLSocketAdapterFactory
    protected Socket wrap(OpenSSLSocketImpl socket) throws IOException {
        return new PreKitKatPlatformOpenSSLSocketImplAdapter(socket);
    }
}
