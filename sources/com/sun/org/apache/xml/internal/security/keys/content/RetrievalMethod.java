package com.sun.org.apache.xml.internal.security.keys.content;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureException;
import com.sun.org.apache.xml.internal.security.transforms.Transforms;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class RetrievalMethod extends SignatureElementProxy implements KeyInfoContent {
    public static final String TYPE_DSA = "http://www.w3.org/2000/09/xmldsig#DSAKeyValue";
    public static final String TYPE_MGMT = "http://www.w3.org/2000/09/xmldsig#MgmtData";
    public static final String TYPE_PGP = "http://www.w3.org/2000/09/xmldsig#PGPData";
    public static final String TYPE_RAWX509 = "http://www.w3.org/2000/09/xmldsig#rawX509Certificate";
    public static final String TYPE_RSA = "http://www.w3.org/2000/09/xmldsig#RSAKeyValue";
    public static final String TYPE_SPKI = "http://www.w3.org/2000/09/xmldsig#SPKIData";
    public static final String TYPE_X509 = "http://www.w3.org/2000/09/xmldsig#X509Data";

    public RetrievalMethod(Document document, String str, Transforms transforms, String str2) throws DOMException {
        super(document);
        this._constructionElement.setAttributeNS(null, "URI", str);
        if (str2 != null) {
            this._constructionElement.setAttributeNS(null, "Type", str2);
        }
        if (transforms != null) {
            this._constructionElement.appendChild(transforms.getElement());
            XMLUtils.addReturnToElement(this._constructionElement);
        }
    }

    public RetrievalMethod(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_RETRIEVALMETHOD;
    }

    public Transforms getTransforms() throws XMLSecurityException {
        try {
            Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), "Transforms", 0);
            if (elementSelectDsNode != null) {
                return new Transforms(elementSelectDsNode, this._baseURI);
            }
            return null;
        } catch (XMLSignatureException e) {
            throw new XMLSecurityException("empty", e);
        }
    }

    public String getType() {
        return this._constructionElement.getAttributeNS(null, "Type");
    }

    public String getURI() {
        return getURIAttr().getNodeValue();
    }

    public Attr getURIAttr() {
        return this._constructionElement.getAttributeNodeNS(null, "URI");
    }
}
