package com.sun.org.apache.xml.internal.security.signature;

/* loaded from: classes2.dex */
public class InvalidSignatureValueException extends XMLSignatureException {
    private static final long serialVersionUID = 1;

    public InvalidSignatureValueException() {
    }

    public InvalidSignatureValueException(String str) {
        super(str);
    }

    public InvalidSignatureValueException(String str, Exception exc) {
        super(str, exc);
    }

    public InvalidSignatureValueException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public InvalidSignatureValueException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
