package com.sun.org.apache.xml.internal.security.keys.keyresolver;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class InvalidKeyResolverException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public InvalidKeyResolverException() {
    }

    public InvalidKeyResolverException(String str) {
        super(str);
    }

    public InvalidKeyResolverException(String str, Exception exc) {
        super(str, exc);
    }

    public InvalidKeyResolverException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public InvalidKeyResolverException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
