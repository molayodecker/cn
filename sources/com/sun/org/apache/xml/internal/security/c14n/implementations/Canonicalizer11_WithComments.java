package com.sun.org.apache.xml.internal.security.c14n.implementations;

/* loaded from: classes2.dex */
public class Canonicalizer11_WithComments extends Canonicalizer11 {
    public Canonicalizer11_WithComments() {
        super(true);
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public final boolean engineGetIncludeComments() {
        return true;
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public final String engineGetURI() {
        return "http://www.w3.org/2006/12/xml-c14n11#WithComments";
    }
}
