package com.sun.org.apache.xml.internal.security.utils.resolver;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public class ResourceResolverException extends XMLSecurityException {
    private static final long serialVersionUID = 1;
    String _BaseURI;
    Attr _uri;

    public ResourceResolverException(String str, Exception exc, Attr attr, String str2) {
        super(str, exc);
        this._uri = null;
        this._uri = attr;
        this._BaseURI = str2;
    }

    public ResourceResolverException(String str, Attr attr, String str2) {
        super(str);
        this._uri = null;
        this._uri = attr;
        this._BaseURI = str2;
    }

    public ResourceResolverException(String str, Object[] objArr, Exception exc, Attr attr, String str2) {
        super(str, objArr, exc);
        this._uri = null;
        this._uri = attr;
        this._BaseURI = str2;
    }

    public ResourceResolverException(String str, Object[] objArr, Attr attr, String str2) {
        super(str, objArr);
        this._uri = null;
        this._uri = attr;
        this._BaseURI = str2;
    }

    public String getBaseURI() {
        return this._BaseURI;
    }

    public Attr getURI() {
        return this._uri;
    }

    public void setBaseURI(String str) {
        this._BaseURI = str;
    }

    public void setURI(Attr attr) {
        this._uri = attr;
    }
}
