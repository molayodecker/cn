package com.sun.org.apache.xml.internal.security.transforms.params;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.transforms.TransformParam;
import com.sun.org.apache.xml.internal.security.utils.ElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes2.dex */
public class XPath2FilterContainer04 extends ElementProxy implements TransformParam {
    public static final String XPathFilter2NS = "http://www.w3.org/2002/04/xmldsig-filter2";
    private static final String _ATT_FILTER = "Filter";
    private static final String _ATT_FILTER_VALUE_INTERSECT = "intersect";
    private static final String _ATT_FILTER_VALUE_SUBTRACT = "subtract";
    private static final String _ATT_FILTER_VALUE_UNION = "union";
    public static final String _TAG_XPATH2 = "XPath";

    private XPath2FilterContainer04() {
    }

    private XPath2FilterContainer04(Document document, String str, String str2) throws DOMException {
        super(document);
        this._constructionElement.setAttributeNS(null, _ATT_FILTER, str2);
        if (str.length() <= 2 || Character.isWhitespace(str.charAt(0))) {
            this._constructionElement.appendChild(document.createTextNode(str));
            return;
        }
        XMLUtils.addReturnToElement(this._constructionElement);
        this._constructionElement.appendChild(document.createTextNode(str));
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    private XPath2FilterContainer04(Element element, String str) throws DOMException, XMLSecurityException {
        super(element, str);
        String attributeNS = this._constructionElement.getAttributeNS(null, _ATT_FILTER);
        if (!attributeNS.equals("intersect") && !attributeNS.equals("subtract") && !attributeNS.equals("union")) {
            throw new XMLSecurityException("attributeValueIllegal", new Object[]{_ATT_FILTER, attributeNS, "intersect, subtract or union"});
        }
    }

    public static XPath2FilterContainer04 newInstance(Element element, String str) throws XMLSecurityException {
        return new XPath2FilterContainer04(element, str);
    }

    public static XPath2FilterContainer04 newInstanceIntersect(Document document, String str) {
        return new XPath2FilterContainer04(document, str, "intersect");
    }

    public static XPath2FilterContainer04 newInstanceSubtract(Document document, String str) {
        return new XPath2FilterContainer04(document, str, "subtract");
    }

    public static XPath2FilterContainer04 newInstanceUnion(Document document, String str) {
        return new XPath2FilterContainer04(document, str, "union");
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public final String getBaseLocalName() {
        return "XPath";
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public final String getBaseNamespace() {
        return "http://www.w3.org/2002/04/xmldsig-filter2";
    }

    public String getXPathFilterStr() {
        return getTextFromTextChild();
    }

    public Node getXPathFilterTextNode() {
        NodeList childNodes = this._constructionElement.getChildNodes();
        int length = childNodes.getLength();
        for (int i = 0; i < length; i++) {
            if (childNodes.item(i).getNodeType() == 3) {
                return childNodes.item(i);
            }
        }
        return null;
    }

    public boolean isIntersect() {
        return this._constructionElement.getAttributeNS(null, _ATT_FILTER).equals("intersect");
    }

    public boolean isSubtract() {
        return this._constructionElement.getAttributeNS(null, _ATT_FILTER).equals("subtract");
    }

    public boolean isUnion() {
        return this._constructionElement.getAttributeNS(null, _ATT_FILTER).equals("union");
    }
}
