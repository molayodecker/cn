package com.sun.org.apache.xml.internal.security.keys.content;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.content.keyvalues.DSAKeyValue;
import com.sun.org.apache.xml.internal.security.keys.content.keyvalues.RSAKeyValue;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.security.PublicKey;
import java.security.interfaces.DSAPublicKey;
import java.security.interfaces.RSAPublicKey;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class KeyValue extends SignatureElementProxy implements KeyInfoContent {
    public KeyValue(Document document, DSAKeyValue dSAKeyValue) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        this._constructionElement.appendChild(dSAKeyValue.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public KeyValue(Document document, RSAKeyValue rSAKeyValue) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        this._constructionElement.appendChild(rSAKeyValue.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public KeyValue(Document document, PublicKey publicKey) {
        Element element;
        Element element2;
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        if (publicKey instanceof DSAPublicKey) {
            DSAKeyValue dSAKeyValue = new DSAKeyValue(this._doc, publicKey);
            element = this._constructionElement;
            element2 = dSAKeyValue.getElement();
        } else {
            if (!(publicKey instanceof RSAPublicKey)) {
                return;
            }
            RSAKeyValue rSAKeyValue = new RSAKeyValue(this._doc, publicKey);
            element = this._constructionElement;
            element2 = rSAKeyValue.getElement();
        }
        element.appendChild(element2);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public KeyValue(Document document, Element element) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        this._constructionElement.appendChild(element);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public KeyValue(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_KEYVALUE;
    }

    public PublicKey getPublicKey() throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_RSAKEYVALUE, 0);
        if (elementSelectDsNode != null) {
            return new RSAKeyValue(elementSelectDsNode, this._baseURI).getPublicKey();
        }
        Element elementSelectDsNode2 = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_DSAKEYVALUE, 0);
        if (elementSelectDsNode2 != null) {
            return new DSAKeyValue(elementSelectDsNode2, this._baseURI).getPublicKey();
        }
        return null;
    }
}
