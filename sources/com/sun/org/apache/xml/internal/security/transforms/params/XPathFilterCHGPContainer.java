package com.sun.org.apache.xml.internal.security.transforms.params;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.transforms.TransformParam;
import com.sun.org.apache.xml.internal.security.transforms.Transforms;
import com.sun.org.apache.xml.internal.security.utils.ElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class XPathFilterCHGPContainer extends ElementProxy implements TransformParam {
    public static final boolean ExcludeSlash = false;
    public static final boolean IncludeSlash = true;
    public static final String _ATT_INCLUDESLASH = "IncludeSlashPolicy";
    private static final String _TAG_EXCLUDE = "Exclude";
    private static final String _TAG_EXCLUDE_BUT_SEARCH = "ExcludeButSearch";
    private static final String _TAG_INCLUDE_BUT_SEARCH = "IncludeButSearch";
    public static final String _TAG_XPATHCHGP = "XPathAlternative";

    private XPathFilterCHGPContainer() {
    }

    private XPathFilterCHGPContainer(Document document, boolean z, String str, String str2, String str3) throws DOMException {
        Element element;
        String str4;
        super(document);
        if (z) {
            element = this._constructionElement;
            str4 = ConfigData.CONFIG_TRUE;
        } else {
            element = this._constructionElement;
            str4 = ConfigData.CONFIG_FALSE;
        }
        element.setAttributeNS(null, _ATT_INCLUDESLASH, str4);
        if (str != null && str.trim().length() > 0) {
            Element elementCreateElementForFamily = ElementProxy.createElementForFamily(document, getBaseNamespace(), _TAG_INCLUDE_BUT_SEARCH);
            elementCreateElementForFamily.appendChild(this._doc.createTextNode(indentXPathText(str)));
            XMLUtils.addReturnToElement(this._constructionElement);
            this._constructionElement.appendChild(elementCreateElementForFamily);
        }
        if (str2 != null && str2.trim().length() > 0) {
            Element elementCreateElementForFamily2 = ElementProxy.createElementForFamily(document, getBaseNamespace(), _TAG_EXCLUDE_BUT_SEARCH);
            elementCreateElementForFamily2.appendChild(this._doc.createTextNode(indentXPathText(str2)));
            XMLUtils.addReturnToElement(this._constructionElement);
            this._constructionElement.appendChild(elementCreateElementForFamily2);
        }
        if (str3 != null && str3.trim().length() > 0) {
            Element elementCreateElementForFamily3 = ElementProxy.createElementForFamily(document, getBaseNamespace(), _TAG_EXCLUDE);
            elementCreateElementForFamily3.appendChild(this._doc.createTextNode(indentXPathText(str3)));
            XMLUtils.addReturnToElement(this._constructionElement);
            this._constructionElement.appendChild(elementCreateElementForFamily3);
        }
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    private XPathFilterCHGPContainer(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    private Node getHereContextNode(String str) {
        if (length(getBaseNamespace(), str) != 1) {
            return null;
        }
        return XMLUtils.selectNodeText(this._constructionElement.getFirstChild(), getBaseNamespace(), str, 0);
    }

    public static XPathFilterCHGPContainer getInstance(Document document, boolean z, String str, String str2, String str3) {
        return new XPathFilterCHGPContainer(document, z, str, str2, str3);
    }

    public static XPathFilterCHGPContainer getInstance(Element element, String str) throws XMLSecurityException {
        return new XPathFilterCHGPContainer(element, str);
    }

    private String getXStr(String str) {
        return length(getBaseNamespace(), str) != 1 ? "" : XMLUtils.getFullTextChildrenFromElement(XMLUtils.selectNode(this._constructionElement.getFirstChild(), getBaseNamespace(), str, 0));
    }

    static String indentXPathText(String str) {
        if (str.length() <= 2 || Character.isWhitespace(str.charAt(0))) {
            return str;
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("\n");
        stringBuffer.append(str);
        stringBuffer.append("\n");
        return stringBuffer.toString();
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public final String getBaseLocalName() {
        return _TAG_XPATHCHGP;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public final String getBaseNamespace() {
        return Transforms.TRANSFORM_XPATHFILTERCHGP;
    }

    public String getExclude() {
        return getXStr(_TAG_EXCLUDE);
    }

    public String getExcludeButSearch() {
        return getXStr(_TAG_EXCLUDE_BUT_SEARCH);
    }

    public Node getHereContextNodeExclude() {
        return getHereContextNode(_TAG_EXCLUDE);
    }

    public Node getHereContextNodeExcludeButSearch() {
        return getHereContextNode(_TAG_EXCLUDE_BUT_SEARCH);
    }

    public Node getHereContextNodeIncludeButSearch() {
        return getHereContextNode(_TAG_INCLUDE_BUT_SEARCH);
    }

    public String getIncludeButSearch() {
        return getXStr(_TAG_INCLUDE_BUT_SEARCH);
    }

    public boolean getIncludeSlashPolicy() {
        return this._constructionElement.getAttributeNS(null, _ATT_INCLUDESLASH).equals(ConfigData.CONFIG_TRUE);
    }
}
