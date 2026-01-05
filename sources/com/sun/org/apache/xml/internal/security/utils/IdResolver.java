package com.sun.org.apache.xml.internal.security.utils;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.List;
import java.util.WeakHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class IdResolver {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$IdResolver;
    private static WeakHashMap docMap;
    private static Logger log;
    private static List names;
    private static int namesLength;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$IdResolver;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.IdResolver");
            class$com$sun$org$apache$xml$internal$security$utils$IdResolver = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        docMap = new WeakHashMap();
        List listAsList = Arrays.asList("http://www.w3.org/2000/09/xmldsig#", EncryptionConstants.EncryptionSpecNS, "http://schemas.xmlsoap.org/soap/security/2000-12", "http://www.w3.org/2002/03/xkms#", "urn:oasis:names:tc:SAML:1.0:assertion", "urn:oasis:names:tc:SAML:1.0:protocol");
        names = listAsList;
        namesLength = listAsList.size();
    }

    private IdResolver() {
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private static int getEl(Node node, String str, Element[] elementArr) {
        Node parentNode = null;
        Node nextSibling = null;
        while (true) {
            switch (node.getNodeType()) {
                case 1:
                    Element element = (Element) node;
                    if (isElement(element, str, elementArr) != 1) {
                        Node firstChild = node.getFirstChild();
                        if (firstChild != null) {
                            parentNode = element;
                        } else if (parentNode != null) {
                            node = node.getNextSibling();
                            break;
                        }
                        node = firstChild;
                        break;
                    } else {
                        return 1;
                    }
                case 9:
                case 11:
                    node = node.getFirstChild();
                    break;
                default:
                    node = nextSibling;
                    break;
            }
            while (node == null && parentNode != null) {
                node = parentNode.getNextSibling();
                parentNode = parentNode.getParentNode();
                if (!(parentNode instanceof Element)) {
                    parentNode = null;
                }
            }
            if (node == null) {
                return 1;
            }
            nextSibling = node.getNextSibling();
        }
    }

    public static Element getElementById(Document document, String str) {
        Logger logger;
        Level level;
        StringBuffer stringBuffer;
        String str2;
        Element elementByIdType = getElementByIdType(document, str);
        if (elementByIdType != null) {
            logger = log;
            level = Level.FINE;
            stringBuffer = new StringBuffer();
            str2 = "I could find an Element using the simple getElementByIdType method: ";
        } else {
            elementByIdType = getElementByIdUsingDOM(document, str);
            if (elementByIdType == null) {
                Element elementBySearching = getElementBySearching(document, str);
                if (elementBySearching == null) {
                    return null;
                }
                registerElementById(elementBySearching, str);
                return elementBySearching;
            }
            logger = log;
            level = Level.FINE;
            stringBuffer = new StringBuffer();
            str2 = "I could find an Element using the simple getElementByIdUsingDOM method: ";
        }
        stringBuffer.append(str2);
        stringBuffer.append(elementByIdType.getTagName());
        logger.log(level, stringBuffer.toString());
        return elementByIdType;
    }

    private static Element getElementByIdType(Document document, String str) {
        WeakHashMap weakHashMap;
        WeakReference weakReference;
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("getElementByIdType() Search for ID ");
        stringBuffer.append(str);
        logger.log(level, stringBuffer.toString());
        synchronized (docMap) {
            weakHashMap = (WeakHashMap) docMap.get(document);
        }
        if (weakHashMap == null || (weakReference = (WeakReference) weakHashMap.get(str)) == null) {
            return null;
        }
        return (Element) weakReference.get();
    }

    private static Element getElementByIdUsingDOM(Document document, String str) {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("getElementByIdUsingDOM() Search for ID ");
        stringBuffer.append(str);
        logger.log(level, stringBuffer.toString());
        return document.getElementById(str);
    }

    private static Element getElementBySearching(Node node, String str) {
        int i = namesLength + 1;
        Element[] elementArr = new Element[i];
        getEl(node, str, elementArr);
        for (int i2 = 0; i2 < i; i2++) {
            if (elementArr[i2] != null) {
                return elementArr[i2];
            }
        }
        return null;
    }

    public static int isElement(Element element, String str, Element[] elementArr) {
        if (!element.hasAttributes()) {
            return 0;
        }
        NamedNodeMap attributes = element.getAttributes();
        int iIndexOf = names.indexOf(element.getNamespaceURI());
        if (iIndexOf < 0) {
            iIndexOf = namesLength;
        }
        int length = attributes.getLength();
        for (int i = 0; i < length; i++) {
            Attr attr = (Attr) attributes.item(i);
            int iIndexOf2 = attr.getNamespaceURI() == null ? iIndexOf : names.indexOf(attr.getNamespaceURI());
            if (iIndexOf2 < 0) {
                iIndexOf2 = namesLength;
            }
            String localName = attr.getLocalName();
            if (localName.length() <= 2) {
                String nodeValue = attr.getNodeValue();
                if (localName.charAt(0) == 'I') {
                    char cCharAt = localName.charAt(1);
                    if (cCharAt == 'd' && nodeValue.equals(str)) {
                        elementArr[iIndexOf2] = element;
                        if (iIndexOf2 == 0) {
                            return 1;
                        }
                    } else if (cCharAt == 'D' && nodeValue.endsWith(str)) {
                        if (iIndexOf2 != 3) {
                            iIndexOf2 = namesLength;
                        }
                        elementArr[iIndexOf2] = element;
                    }
                } else if ("id".equals(localName) && nodeValue.equals(str)) {
                    if (iIndexOf2 != 2) {
                        iIndexOf2 = namesLength;
                    }
                    elementArr[iIndexOf2] = element;
                }
            }
        }
        if (iIndexOf == 3 && (element.getAttribute("OriginalRequestID").equals(str) || element.getAttribute("RequestID").equals(str) || element.getAttribute("ResponseID").equals(str))) {
            elementArr[3] = element;
        } else if (iIndexOf == 4 && element.getAttribute("AssertionID").equals(str)) {
            elementArr[4] = element;
        } else if (iIndexOf == 5 && (element.getAttribute("RequestID").equals(str) || element.getAttribute("ResponseID").equals(str))) {
            elementArr[5] = element;
        }
        return 0;
    }

    public static void registerElementById(Element element, String str) {
        WeakHashMap weakHashMap;
        Document ownerDocument = element.getOwnerDocument();
        synchronized (docMap) {
            weakHashMap = (WeakHashMap) docMap.get(ownerDocument);
        }
        if (weakHashMap == null) {
            weakHashMap = new WeakHashMap();
            synchronized (docMap) {
                docMap.put(ownerDocument, weakHashMap);
            }
        }
        weakHashMap.put(str, new WeakReference(element));
    }

    public static void registerElementById(Element element, Attr attr) {
        registerElementById(element, attr.getNodeValue());
    }
}
