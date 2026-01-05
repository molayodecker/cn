package com.sun.org.apache.xml.internal.security.signature;

/* loaded from: classes2.dex */
public class MissingResourceFailureException extends XMLSignatureException {
    private static final long serialVersionUID = 1;
    Reference uninitializedReference;

    public MissingResourceFailureException(String str, Reference reference) {
        super(str);
        this.uninitializedReference = null;
        this.uninitializedReference = reference;
    }

    public MissingResourceFailureException(String str, Exception exc, Reference reference) {
        super(str, exc);
        this.uninitializedReference = null;
        this.uninitializedReference = reference;
    }

    public MissingResourceFailureException(String str, Object[] objArr, Reference reference) {
        super(str, objArr);
        this.uninitializedReference = null;
        this.uninitializedReference = reference;
    }

    public MissingResourceFailureException(String str, Object[] objArr, Exception exc, Reference reference) {
        super(str, objArr, exc);
        this.uninitializedReference = null;
        this.uninitializedReference = reference;
    }

    public Reference getReference() {
        return this.uninitializedReference;
    }

    public void setReference(Reference reference) {
        this.uninitializedReference = reference;
    }
}
