package com.sun.org.apache.xml.internal.security.keys.keyresolver;

import com.sun.org.apache.xml.internal.security.keys.storage.StorageResolver;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public abstract class KeyResolverSpi {
    protected Map _properties = null;
    protected boolean globalResolver = false;

    private KeyResolverSpi cloneIfNeeded() throws KeyResolverException {
        if (!this.globalResolver) {
            return this;
        }
        try {
            return (KeyResolverSpi) getClass().newInstance();
        } catch (IllegalAccessException e) {
            throw new KeyResolverException("", e);
        } catch (InstantiationException e2) {
            throw new KeyResolverException("", e2);
        }
    }

    public boolean engineCanResolve(Element element, String str, StorageResolver storageResolver) {
        throw new UnsupportedOperationException();
    }

    public String engineGetProperty(String str) {
        Map map = this._properties;
        if (map == null) {
            return null;
        }
        return (String) map.get(str);
    }

    public PublicKey engineLookupAndResolvePublicKey(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        KeyResolverSpi keyResolverSpiCloneIfNeeded = cloneIfNeeded();
        if (keyResolverSpiCloneIfNeeded.engineCanResolve(element, str, storageResolver)) {
            return keyResolverSpiCloneIfNeeded.engineResolvePublicKey(element, str, storageResolver);
        }
        return null;
    }

    public SecretKey engineLookupAndResolveSecretKey(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        KeyResolverSpi keyResolverSpiCloneIfNeeded = cloneIfNeeded();
        if (keyResolverSpiCloneIfNeeded.engineCanResolve(element, str, storageResolver)) {
            return keyResolverSpiCloneIfNeeded.engineResolveSecretKey(element, str, storageResolver);
        }
        return null;
    }

    public X509Certificate engineLookupResolveX509Certificate(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        KeyResolverSpi keyResolverSpiCloneIfNeeded = cloneIfNeeded();
        if (keyResolverSpiCloneIfNeeded.engineCanResolve(element, str, storageResolver)) {
            return keyResolverSpiCloneIfNeeded.engineResolveX509Certificate(element, str, storageResolver);
        }
        return null;
    }

    public PublicKey engineResolvePublicKey(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        throw new UnsupportedOperationException();
    }

    public SecretKey engineResolveSecretKey(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        throw new UnsupportedOperationException();
    }

    public X509Certificate engineResolveX509Certificate(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        throw new UnsupportedOperationException();
    }

    public void engineSetProperty(String str, String str2) {
        if (this._properties == null) {
            this._properties = new HashMap();
        }
        this._properties.put(str, str2);
    }

    public void setGlobalResolver(boolean z) {
        this.globalResolver = z;
    }

    public boolean understandsProperty(String str) {
        Map map = this._properties;
        return (map == null || map.get(str) == null) ? false : true;
    }
}
