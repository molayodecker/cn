package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.utils.ElementCheckerImpl;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

/* loaded from: classes2.dex */
public abstract class ElementProxy {
    static HashMap _prefixMappings;
    static HashMap _prefixMappingsBindings;
    static ElementChecker checker;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$ElementProxy;
    static Logger log;
    protected String _baseURI;
    protected Element _constructionElement;
    protected Document _doc;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$ElementProxy;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.ElementProxy");
            class$com$sun$org$apache$xml$internal$security$utils$ElementProxy = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        checker = new ElementCheckerImpl.InternedNsChecker();
        _prefixMappings = new HashMap();
        _prefixMappingsBindings = new HashMap();
    }

    public ElementProxy() {
        this._constructionElement = null;
        this._baseURI = null;
        this._doc = null;
    }

    public ElementProxy(Document document) {
        this._constructionElement = null;
        this._baseURI = null;
        this._doc = null;
        if (document == null) {
            throw new RuntimeException("Document is null");
        }
        this._doc = document;
        this._constructionElement = createElementForFamilyLocal(document, getBaseNamespace(), getBaseLocalName());
    }

    public ElementProxy(Element element, String str) throws XMLSecurityException {
        this._constructionElement = null;
        this._baseURI = null;
        this._doc = null;
        if (element == null) {
            throw new XMLSecurityException("ElementProxy.nullElement");
        }
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("setElement(\"");
        stringBuffer.append(element.getTagName());
        stringBuffer.append("\", \"");
        stringBuffer.append(str);
        stringBuffer.append("\")");
        logger.log(level, stringBuffer.toString());
        this._doc = element.getOwnerDocument();
        this._constructionElement = element;
        this._baseURI = str;
        guaranteeThatElementInCorrectSpace();
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public static Element createElementForFamily(Document document, String str, String str2) throws DOMException {
        Element elementCreateElementNS;
        String defaultPrefixBindings;
        String defaultPrefix = getDefaultPrefix(str);
        if (str == null) {
            return document.createElementNS(null, str2);
        }
        if (defaultPrefix == null || defaultPrefix.length() == 0) {
            elementCreateElementNS = document.createElementNS(str, str2);
            defaultPrefixBindings = "xmlns";
        } else {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(defaultPrefix);
            stringBuffer.append(":");
            stringBuffer.append(str2);
            elementCreateElementNS = document.createElementNS(str, stringBuffer.toString());
            defaultPrefixBindings = getDefaultPrefixBindings(str);
        }
        elementCreateElementNS.setAttributeNS(Constants.NamespaceSpecNS, defaultPrefixBindings, str);
        return elementCreateElementNS;
    }

    public static String getDefaultPrefix(String str) {
        return (String) _prefixMappings.get(str);
    }

    public static String getDefaultPrefixBindings(String str) {
        return (String) _prefixMappingsBindings.get(str);
    }

    public static void setDefaultPrefix(String str, String str2) throws XMLSecurityException {
        if (_prefixMappings.containsValue(str2)) {
            Object obj = _prefixMappings.get(str);
            if (!obj.equals(str2)) {
                throw new XMLSecurityException("prefix.AlreadyAssigned", new Object[]{str2, str, obj});
            }
        }
        if ("http://www.w3.org/2000/09/xmldsig#".equals(str)) {
            XMLUtils.dsPrefix = str2;
        }
        _prefixMappings.put(str, str2.intern());
        if (str2.length() == 0) {
            _prefixMappingsBindings.put(str, "xmlns");
            return;
        }
        HashMap map = _prefixMappingsBindings;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("xmlns:");
        stringBuffer.append(str2);
        map.put(str, stringBuffer.toString().intern());
    }

    public void addBase64Element(byte[] bArr, String str) {
        if (bArr != null) {
            this._constructionElement.appendChild(Base64.encodeToElement(this._doc, str, bArr));
            if (XMLUtils.ignoreLineBreaks()) {
                return;
            }
            this._constructionElement.appendChild(this._doc.createTextNode("\n"));
        }
    }

    public void addBase64Text(byte[] bArr) {
        Document document;
        String string;
        if (bArr != null) {
            if (XMLUtils.ignoreLineBreaks()) {
                document = this._doc;
                string = Base64.encode(bArr);
            } else {
                document = this._doc;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("\n");
                stringBuffer.append(Base64.encode(bArr));
                stringBuffer.append("\n");
                string = stringBuffer.toString();
            }
            this._constructionElement.appendChild(document.createTextNode(string));
        }
    }

    public void addBigIntegerElement(BigInteger bigInteger, String str) {
        if (bigInteger != null) {
            Element elementCreateElementInSignatureSpace = XMLUtils.createElementInSignatureSpace(this._doc, str);
            Base64.fillElementWithBigInteger(elementCreateElementInSignatureSpace, bigInteger);
            this._constructionElement.appendChild(elementCreateElementInSignatureSpace);
            XMLUtils.addReturnToElement(this._constructionElement);
        }
    }

    public void addText(String str) {
        if (str != null) {
            this._constructionElement.appendChild(this._doc.createTextNode(str));
        }
    }

    public void addTextElement(String str, String str2) {
        Element elementCreateElementInSignatureSpace = XMLUtils.createElementInSignatureSpace(this._doc, str2);
        elementCreateElementInSignatureSpace.appendChild(this._doc.createTextNode(str));
        this._constructionElement.appendChild(elementCreateElementInSignatureSpace);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    protected Element createElementForFamilyLocal(Document document, String str, String str2) throws DOMException {
        if (str == null) {
            return document.createElementNS(null, str2);
        }
        String baseNamespace = getBaseNamespace();
        String defaultPrefix = getDefaultPrefix(baseNamespace);
        if (defaultPrefix == null || defaultPrefix.length() == 0) {
            Element elementCreateElementNS = document.createElementNS(str, str2);
            elementCreateElementNS.setAttributeNS(Constants.NamespaceSpecNS, "xmlns", str);
            return elementCreateElementNS;
        }
        String defaultPrefixBindings = getDefaultPrefixBindings(baseNamespace);
        StringBuffer stringBuffer = new StringBuffer(defaultPrefix);
        stringBuffer.append(':');
        stringBuffer.append(str2);
        Element elementCreateElementNS2 = document.createElementNS(str, stringBuffer.toString());
        elementCreateElementNS2.setAttributeNS(Constants.NamespaceSpecNS, defaultPrefixBindings, str);
        return elementCreateElementNS2;
    }

    public abstract String getBaseLocalName();

    public abstract String getBaseNamespace();

    public String getBaseURI() {
        return this._baseURI;
    }

    public BigInteger getBigIntegerFromChildElement(String str, String str2) throws Base64DecodingException {
        return Base64.decodeBigIntegerFromText(XMLUtils.selectNodeText(this._constructionElement.getFirstChild(), str2, str, 0));
    }

    public byte[] getBytesFromChildElement(String str, String str2) throws XMLSecurityException {
        return Base64.decode(XMLUtils.selectNode(this._constructionElement.getFirstChild(), str2, str, 0));
    }

    public byte[] getBytesFromTextChild() throws XMLSecurityException {
        return Base64.decode(XMLUtils.getFullTextChildrenFromElement(this._constructionElement));
    }

    public Document getDocument() {
        return this._doc;
    }

    public final Element getElement() {
        return this._constructionElement;
    }

    public final NodeList getElementPlusReturns() throws IllegalArgumentException {
        HelperNodeList helperNodeList = new HelperNodeList();
        helperNodeList.appendChild(this._doc.createTextNode("\n"));
        helperNodeList.appendChild(getElement());
        helperNodeList.appendChild(this._doc.createTextNode("\n"));
        return helperNodeList;
    }

    public String getTextFromChildElement(String str, String str2) {
        return ((Text) XMLUtils.selectNode(this._constructionElement.getFirstChild(), str2, str, 0).getFirstChild()).getData();
    }

    public String getTextFromTextChild() {
        return XMLUtils.getFullTextChildrenFromElement(this._constructionElement);
    }

    void guaranteeThatElementInCorrectSpace() throws XMLSecurityException {
        checker.guaranteeThatElementInCorrectSpace(this, this._constructionElement);
    }

    public int length(String str, String str2) {
        int i = 0;
        for (Node firstChild = this._constructionElement.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (str2.equals(firstChild.getLocalName()) && str == firstChild.getNamespaceURI()) {
                i++;
            }
        }
        return i;
    }

    public void setElement(Element element, String str) throws XMLSecurityException {
        if (element == null) {
            throw new XMLSecurityException("ElementProxy.nullElement");
        }
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("setElement(");
        stringBuffer.append(element.getTagName());
        stringBuffer.append(", \"");
        stringBuffer.append(str);
        stringBuffer.append("\"");
        logger.log(level, stringBuffer.toString());
        this._doc = element.getOwnerDocument();
        this._constructionElement = element;
        this._baseURI = str;
    }

    public void setXPathNamespaceContext(String str, String str2) throws DOMException, XMLSecurityException {
        if (str == null || str.length() == 0) {
            throw new XMLSecurityException("defaultNamespaceCannotBeSetHere");
        }
        if (str.equals("xmlns")) {
            throw new XMLSecurityException("defaultNamespaceCannotBeSetHere");
        }
        if (!str.startsWith("xmlns:")) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("xmlns:");
            stringBuffer.append(str);
            str = stringBuffer.toString();
        }
        Attr attributeNodeNS = this._constructionElement.getAttributeNodeNS(Constants.NamespaceSpecNS, str);
        if (attributeNodeNS == null) {
            this._constructionElement.setAttributeNS(Constants.NamespaceSpecNS, str, str2);
        } else if (!attributeNodeNS.getNodeValue().equals(str2)) {
            throw new XMLSecurityException("namespacePrefixAlreadyUsedByOtherURI", new Object[]{str, this._constructionElement.getAttributeNS(null, str)});
        }
    }
}
