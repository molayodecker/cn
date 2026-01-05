package com.sun.org.apache.xml.internal.security.c14n;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class InvalidCanonicalizerException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public InvalidCanonicalizerException() {
    }

    public InvalidCanonicalizerException(String str) {
        super(str);
    }

    public InvalidCanonicalizerException(String str, Exception exc) {
        super(str, exc);
    }

    public InvalidCanonicalizerException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public InvalidCanonicalizerException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
