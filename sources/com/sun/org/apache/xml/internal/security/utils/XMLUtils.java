package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

/* loaded from: classes2.dex */
public class XMLUtils {
    static String dsPrefix;
    private static boolean ignoreLineBreaks;
    static Map namePrefixes;

    static {
        ignoreLineBreaks = false;
        try {
            ignoreLineBreaks = Boolean.getBoolean("com.sun.org.apache.xml.internal.security.ignoreLineBreaks");
        } catch (Exception e) {
        }
        dsPrefix = null;
        namePrefixes = new HashMap();
    }

    private XMLUtils() {
    }

    public static void addReturnBeforeChild(Element element, Node node) {
        if (ignoreLineBreaks) {
            return;
        }
        element.insertBefore(element.getOwnerDocument().createTextNode("\n"), node);
    }

    public static void addReturnToElement(Document document, HelperNodeList helperNodeList) throws IllegalArgumentException {
        if (ignoreLineBreaks) {
            return;
        }
        helperNodeList.appendChild(document.createTextNode("\n"));
    }

    public static void addReturnToElement(Element element) {
        if (ignoreLineBreaks) {
            return;
        }
        element.appendChild(element.getOwnerDocument().createTextNode("\n"));
    }

    public static void circumventBug2650(Document document) throws DOMException {
        Element documentElement = document.getDocumentElement();
        if (documentElement.getAttributeNodeNS(Constants.NamespaceSpecNS, "xmlns") == null) {
            documentElement.setAttributeNS(Constants.NamespaceSpecNS, "xmlns", "");
        }
        circumventBug2650internal(document);
    }

    private static void circumventBug2650internal(Node node) throws DOMException {
        Node parentNode = null;
        Node nextSibling = null;
        while (true) {
            switch (node.getNodeType()) {
                case 1:
                    Element element = (Element) node;
                    if (element.hasChildNodes()) {
                        if (element.hasAttributes()) {
                            NamedNodeMap attributes = element.getAttributes();
                            int length = attributes.getLength();
                            for (Node firstChild = element.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
                                if (firstChild.getNodeType() == 1) {
                                    Element element2 = (Element) firstChild;
                                    for (int i = 0; i < length; i++) {
                                        Attr attr = (Attr) attributes.item(i);
                                        if (Constants.NamespaceSpecNS == attr.getNamespaceURI() && !element2.hasAttributeNS(Constants.NamespaceSpecNS, attr.getLocalName())) {
                                            element2.setAttributeNS(Constants.NamespaceSpecNS, attr.getName(), attr.getNodeValue());
                                        }
                                    }
                                }
                            }
                        }
                        parentNode = node;
                        node = node.getFirstChild();
                        break;
                    }
                    node = nextSibling;
                    break;
                case 5:
                case 9:
                    parentNode = node;
                    node = node.getFirstChild();
                    break;
                default:
                    node = nextSibling;
                    break;
            }
            while (node == null && parentNode != null) {
                node = parentNode.getNextSibling();
                parentNode = parentNode.getParentNode();
            }
            if (node == null) {
                return;
            } else {
                nextSibling = node.getNextSibling();
            }
        }
    }

    public static Set convertNodelistToSet(NodeList nodeList) {
        if (nodeList == null) {
            return new HashSet();
        }
        int length = nodeList.getLength();
        HashSet hashSet = new HashSet(length);
        for (int i = 0; i < length; i++) {
            hashSet.add(nodeList.item(i));
        }
        return hashSet;
    }

    public static Element createDSctx(Document document, String str, String str2) throws DOMException {
        if (str == null || str.trim().length() == 0) {
            throw new IllegalArgumentException("You must supply a prefix");
        }
        Element elementCreateElementNS = document.createElementNS(null, "namespaceContext");
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("xmlns:");
        stringBuffer.append(str.trim());
        elementCreateElementNS.setAttributeNS(Constants.NamespaceSpecNS, stringBuffer.toString(), str2);
        return elementCreateElementNS;
    }

    public static Element createElementInSignatureSpace(Document document, String str) {
        if (document == null) {
            throw new RuntimeException("Document is null");
        }
        String str2 = dsPrefix;
        if (str2 == null || str2.length() == 0) {
            return document.createElementNS("http://www.w3.org/2000/09/xmldsig#", str);
        }
        String string = (String) namePrefixes.get(str);
        if (string == null) {
            StringBuffer stringBuffer = new StringBuffer(dsPrefix);
            stringBuffer.append(':');
            stringBuffer.append(str);
            string = stringBuffer.toString();
            namePrefixes.put(str, string);
        }
        return document.createElementNS("http://www.w3.org/2000/09/xmldsig#", string);
    }

    public static boolean elementIsInEncryptionSpace(Element element, String str) {
        return ElementProxy.checker.isNamespaceElement(element, str, EncryptionConstants.EncryptionSpecNS);
    }

    public static boolean elementIsInSignatureSpace(Element element, String str) {
        return ElementProxy.checker.isNamespaceElement(element, str, "http://www.w3.org/2000/09/xmldsig#");
    }

    public static Set excludeNodeFromSet(Node node, Set set) {
        HashSet hashSet = new HashSet();
        Iterator it = set.iterator();
        while (it.hasNext()) {
            Node node2 = (Node) it.next();
            if (!isDescendantOrSelf(node, node2)) {
                hashSet.add(node2);
            }
        }
        return hashSet;
    }

    public static String getFullTextChildrenFromElement(Element element) {
        StringBuffer stringBuffer = new StringBuffer();
        NodeList childNodes = element.getChildNodes();
        int length = childNodes.getLength();
        for (int i = 0; i < length; i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 3) {
                stringBuffer.append(((Text) nodeItem).getData());
            }
        }
        return stringBuffer.toString();
    }

    public static Element getNextElement(Node node) {
        while (node != null && node.getNodeType() != 1) {
            node = node.getNextSibling();
        }
        return (Element) node;
    }

    public static Document getOwnerDocument(Set set) {
        Iterator it = set.iterator();
        NullPointerException e = null;
        while (it.hasNext()) {
            Node node = (Node) it.next();
            short nodeType = node.getNodeType();
            if (nodeType == 9) {
                return (Document) node;
            }
            try {
                return nodeType == 2 ? ((Attr) node).getOwnerElement().getOwnerDocument() : node.getOwnerDocument();
            } catch (NullPointerException e2) {
                e = e2;
            }
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(I18n.translate("endorsed.jdk1.4.0"));
        stringBuffer.append(" Original message was \"");
        stringBuffer.append(e == null ? "" : e.getMessage());
        stringBuffer.append("\"");
        throw new NullPointerException(stringBuffer.toString());
    }

    public static Document getOwnerDocument(Node node) {
        if (node.getNodeType() == 9) {
            return (Document) node;
        }
        try {
            return node.getOwnerDocument();
        } catch (NullPointerException e) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(I18n.translate("endorsed.jdk1.4.0"));
            stringBuffer.append(" Original message was \"");
            stringBuffer.append(e.getMessage());
            stringBuffer.append("\"");
            throw new NullPointerException(stringBuffer.toString());
        }
    }

    public static void getSet(Node node, Set set, Node node2, boolean z) {
        if (node2 == null || !isDescendantOrSelf(node2, node)) {
            getSetRec(node, set, node2, z);
        }
    }

    static final void getSetRec(Node node, Set set, Node node2, boolean z) {
        if (node == node2) {
            return;
        }
        switch (node.getNodeType()) {
            case 1:
                set.add(node);
                Element element = (Element) node;
                if (element.hasAttributes()) {
                    NamedNodeMap attributes = element.getAttributes();
                    for (int i = 0; i < attributes.getLength(); i++) {
                        set.add(attributes.item(i));
                    }
                    break;
                }
                break;
            case 8:
                if (z) {
                    set.add(node);
                    return;
                }
                return;
            case 9:
                break;
            case 10:
                return;
            default:
                set.add(node);
                return;
        }
        Node firstChild = node.getFirstChild();
        while (firstChild != null) {
            if (firstChild.getNodeType() == 3) {
                set.add(firstChild);
                while (firstChild != null && firstChild.getNodeType() == 3) {
                    firstChild = firstChild.getNextSibling();
                }
                if (firstChild == null) {
                    return;
                }
            }
            getSetRec(firstChild, set, node2, z);
            firstChild = firstChild.getNextSibling();
        }
    }

    public static boolean ignoreLineBreaks() {
        return ignoreLineBreaks;
    }

    public static boolean isDescendantOrSelf(Node node, Node node2) {
        if (node == node2) {
            return true;
        }
        while (node2 != null) {
            if (node2 == node) {
                return true;
            }
            node2 = node2.getNodeType() == 2 ? ((Attr) node2).getOwnerElement() : node2.getParentNode();
        }
        return false;
    }

    public static void outputDOM(Node node, OutputStream outputStream) throws IOException {
        outputDOM(node, outputStream, false);
    }

    public static void outputDOM(Node node, OutputStream outputStream, boolean z) throws IOException {
        if (z) {
            try {
                outputStream.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n".getBytes());
            } catch (CanonicalizationException e) {
                e.printStackTrace();
                return;
            } catch (InvalidCanonicalizerException e2) {
                e2.printStackTrace();
                return;
            } catch (IOException e3) {
                return;
            }
        }
        outputStream.write(Canonicalizer.getInstance("http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments").canonicalizeSubtree(node));
    }

    public static void outputDOMc14nWithComments(Node node, OutputStream outputStream) throws IOException {
        try {
            outputStream.write(Canonicalizer.getInstance("http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments").canonicalizeSubtree(node));
        } catch (CanonicalizationException e) {
        } catch (InvalidCanonicalizerException e2) {
        } catch (IOException e3) {
        }
    }

    public static Element selectDsNode(Node node, String str, int i) {
        while (node != null) {
            if (ElementProxy.checker.isNamespaceElement(node, str, "http://www.w3.org/2000/09/xmldsig#")) {
                if (i == 0) {
                    return (Element) node;
                }
                i--;
            }
            node = node.getNextSibling();
        }
        return null;
    }

    public static Text selectDsNodeText(Node node, String str, int i) {
        Element elementSelectDsNode = selectDsNode(node, str, i);
        if (elementSelectDsNode == null) {
            return null;
        }
        Node firstChild = elementSelectDsNode.getFirstChild();
        while (firstChild != null && firstChild.getNodeType() != 3) {
            firstChild = firstChild.getNextSibling();
        }
        return (Text) firstChild;
    }

    public static Element[] selectDsNodes(Node node, String str) {
        return selectNodes(node, "http://www.w3.org/2000/09/xmldsig#", str);
    }

    public static Element selectNode(Node node, String str, String str2, int i) {
        while (node != null) {
            if (ElementProxy.checker.isNamespaceElement(node, str2, str)) {
                if (i == 0) {
                    return (Element) node;
                }
                i--;
            }
            node = node.getNextSibling();
        }
        return null;
    }

    public static Text selectNodeText(Node node, String str, String str2, int i) {
        Element elementSelectNode = selectNode(node, str, str2, i);
        if (elementSelectNode == null) {
            return null;
        }
        Node firstChild = elementSelectNode.getFirstChild();
        while (firstChild != null && firstChild.getNodeType() != 3) {
            firstChild = firstChild.getNextSibling();
        }
        return (Text) firstChild;
    }

    public static Element[] selectNodes(Node node, String str, String str2) {
        int i = 20;
        Element[] elementArr = new Element[20];
        int i2 = 0;
        while (node != null) {
            if (ElementProxy.checker.isNamespaceElement(node, str2, str)) {
                int i3 = i2 + 1;
                elementArr[i2] = (Element) node;
                if (i <= i3) {
                    int i4 = i << 2;
                    Element[] elementArr2 = new Element[i4];
                    System.arraycopy(elementArr, 0, elementArr2, 0, i);
                    i = i4;
                    i2 = i3;
                    elementArr = elementArr2;
                } else {
                    i2 = i3;
                }
            }
            node = node.getNextSibling();
        }
        Element[] elementArr3 = new Element[i2];
        System.arraycopy(elementArr, 0, elementArr3, 0, i2);
        return elementArr3;
    }

    public static Element selectXencNode(Node node, String str, int i) {
        while (node != null) {
            if (ElementProxy.checker.isNamespaceElement(node, str, EncryptionConstants.EncryptionSpecNS)) {
                if (i == 0) {
                    return (Element) node;
                }
                i--;
            }
            node = node.getNextSibling();
        }
        return null;
    }
}
