package com.sun.org.apache.xml.internal.security.transforms;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class TransformationException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public TransformationException() {
    }

    public TransformationException(String str) {
        super(str);
    }

    public TransformationException(String str, Exception exc) {
        super(str, exc);
    }

    public TransformationException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public TransformationException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
