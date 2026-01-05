package com.sun.org.apache.xml.internal.security.transforms;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class InvalidTransformException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public InvalidTransformException() {
    }

    public InvalidTransformException(String str) {
        super(str);
    }

    public InvalidTransformException(String str, Exception exc) {
        super(str, exc);
    }

    public InvalidTransformException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public InvalidTransformException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
