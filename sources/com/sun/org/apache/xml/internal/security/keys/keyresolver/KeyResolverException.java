package com.sun.org.apache.xml.internal.security.keys.keyresolver;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class KeyResolverException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public KeyResolverException() {
    }

    public KeyResolverException(String str) {
        super(str);
    }

    public KeyResolverException(String str, Exception exc) {
        super(str, exc);
    }

    public KeyResolverException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public KeyResolverException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
