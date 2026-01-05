package com.sun.org.apache.xml.internal.security.exceptions;

/* loaded from: classes2.dex */
public class AlgorithmAlreadyRegisteredException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public AlgorithmAlreadyRegisteredException() {
    }

    public AlgorithmAlreadyRegisteredException(String str) {
        super(str);
    }

    public AlgorithmAlreadyRegisteredException(String str, Exception exc) {
        super(str, exc);
    }

    public AlgorithmAlreadyRegisteredException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public AlgorithmAlreadyRegisteredException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
