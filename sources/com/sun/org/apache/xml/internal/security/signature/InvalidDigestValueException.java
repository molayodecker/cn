package com.sun.org.apache.xml.internal.security.signature;

/* loaded from: classes2.dex */
public class InvalidDigestValueException extends XMLSignatureException {
    private static final long serialVersionUID = 1;

    public InvalidDigestValueException() {
    }

    public InvalidDigestValueException(String str) {
        super(str);
    }

    public InvalidDigestValueException(String str, Exception exc) {
        super(str, exc);
    }

    public InvalidDigestValueException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public InvalidDigestValueException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
