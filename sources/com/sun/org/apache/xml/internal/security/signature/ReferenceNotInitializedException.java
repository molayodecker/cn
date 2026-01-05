package com.sun.org.apache.xml.internal.security.signature;

/* loaded from: classes2.dex */
public class ReferenceNotInitializedException extends XMLSignatureException {
    private static final long serialVersionUID = 1;

    public ReferenceNotInitializedException() {
    }

    public ReferenceNotInitializedException(String str) {
        super(str);
    }

    public ReferenceNotInitializedException(String str, Exception exc) {
        super(str, exc);
    }

    public ReferenceNotInitializedException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public ReferenceNotInitializedException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
