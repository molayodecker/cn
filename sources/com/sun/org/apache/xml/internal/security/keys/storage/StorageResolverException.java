package com.sun.org.apache.xml.internal.security.keys.storage;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class StorageResolverException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public StorageResolverException() {
    }

    public StorageResolverException(String str) {
        super(str);
    }

    public StorageResolverException(String str, Exception exc) {
        super(str, exc);
    }

    public StorageResolverException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public StorageResolverException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
