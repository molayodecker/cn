package com.sun.org.apache.xml.internal.security.utils.resolver.implementations;

import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public class ResolverAnonymous extends ResourceResolverSpi {
    private XMLSignatureInput _input;

    public ResolverAnonymous(InputStream inputStream) {
        this._input = null;
        this._input = new XMLSignatureInput(inputStream);
    }

    public ResolverAnonymous(String str) throws IOException {
        this._input = null;
        this._input = new XMLSignatureInput(new FileInputStream(str));
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineCanResolve(Attr attr, String str) {
        return attr == null;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public String[] engineGetPropertyKeys() {
        return new String[0];
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public XMLSignatureInput engineResolve(Attr attr, String str) {
        return this._input;
    }
}
