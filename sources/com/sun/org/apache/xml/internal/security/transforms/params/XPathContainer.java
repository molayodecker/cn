package com.sun.org.apache.xml.internal.security.transforms.params;

import com.sun.org.apache.xml.internal.security.transforms.TransformParam;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

/* loaded from: classes2.dex */
public class XPathContainer extends SignatureElementProxy implements TransformParam {
    public XPathContainer(Document document) {
        super(document);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return "XPath";
    }

    public String getXPath() {
        return getTextFromTextChild();
    }

    public void setXPath(String str) {
        if (this._constructionElement.getChildNodes() != null) {
            NodeList childNodes = this._constructionElement.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                this._constructionElement.removeChild(childNodes.item(i));
            }
        }
        this._constructionElement.appendChild(this._doc.createTextNode(str));
    }
}
