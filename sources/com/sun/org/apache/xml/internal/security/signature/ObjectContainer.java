package com.sun.org.apache.xml.internal.security.signature;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.IdResolver;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class ObjectContainer extends SignatureElementProxy {
    public ObjectContainer(Document document) {
        super(document);
    }

    public ObjectContainer(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    public Node appendChild(Node node) {
        return this._constructionElement.appendChild(node);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_OBJECT;
    }

    public String getEncoding() {
        return this._constructionElement.getAttributeNS(null, "Encoding");
    }

    public String getId() {
        return this._constructionElement.getAttributeNS(null, "Id");
    }

    public String getMimeType() {
        return this._constructionElement.getAttributeNS(null, "MimeType");
    }

    public void setEncoding(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Encoding", str);
        }
    }

    public void setId(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Id", str);
            IdResolver.registerElementById(this._constructionElement, str);
        }
    }

    public void setMimeType(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "MimeType", str);
        }
    }
}
