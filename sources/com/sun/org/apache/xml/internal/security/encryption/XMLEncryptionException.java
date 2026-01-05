package com.sun.org.apache.xml.internal.security.encryption;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class XMLEncryptionException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public XMLEncryptionException() {
    }

    public XMLEncryptionException(String str) {
        super(str);
    }

    public XMLEncryptionException(String str, Exception exc) {
        super(str, exc);
    }

    public XMLEncryptionException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public XMLEncryptionException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
