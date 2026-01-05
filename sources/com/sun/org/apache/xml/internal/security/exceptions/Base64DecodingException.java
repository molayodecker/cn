package com.sun.org.apache.xml.internal.security.exceptions;

/* loaded from: classes2.dex */
public class Base64DecodingException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public Base64DecodingException() {
    }

    public Base64DecodingException(String str) {
        super(str);
    }

    public Base64DecodingException(String str, Exception exc) {
        super(str, exc);
    }

    public Base64DecodingException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public Base64DecodingException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
