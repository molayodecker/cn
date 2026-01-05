package com.sun.org.apache.xml.internal.security.keys;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;

/* loaded from: classes2.dex */
public class ContentHandlerAlreadyRegisteredException extends XMLSecurityException {
    private static final long serialVersionUID = 1;

    public ContentHandlerAlreadyRegisteredException() {
    }

    public ContentHandlerAlreadyRegisteredException(String str) {
        super(str);
    }

    public ContentHandlerAlreadyRegisteredException(String str, Exception exc) {
        super(str, exc);
    }

    public ContentHandlerAlreadyRegisteredException(String str, Object[] objArr) {
        super(str, objArr);
    }

    public ContentHandlerAlreadyRegisteredException(String str, Object[] objArr, Exception exc) {
        super(str, objArr, exc);
    }
}
