package com.sun.org.apache.xml.internal.security.algorithms;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public abstract class Algorithm extends SignatureElementProxy {
    public Algorithm(Document document, String str) throws DOMException {
        super(document);
        setAlgorithmURI(str);
    }

    public Algorithm(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    public String getAlgorithmURI() {
        return this._constructionElement.getAttributeNS(null, "Algorithm");
    }

    protected void setAlgorithmURI(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Algorithm", str);
        }
    }
}
