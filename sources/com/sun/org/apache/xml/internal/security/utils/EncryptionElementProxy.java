package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public abstract class EncryptionElementProxy extends ElementProxy {
    public EncryptionElementProxy(Document document) {
        super(document);
    }

    public EncryptionElementProxy(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public final String getBaseNamespace() {
        return EncryptionConstants.EncryptionSpecNS;
    }
}
