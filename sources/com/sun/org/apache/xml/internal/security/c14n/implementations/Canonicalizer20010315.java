package com.sun.org.apache.xml.internal.security.c14n.implementations;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.helper.C14nHelper;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public abstract class Canonicalizer20010315 extends CanonicalizerBase {
    static final String XMLNS_URI = "http://www.w3.org/2000/xmlns/";
    static final String XML_LANG_URI = "http://www.w3.org/XML/1998/namespace";
    boolean firstCall;
    final SortedSet result;
    XmlAttrStack xmlattrStack;

    static class XmlAttrStack {
        XmlsStackElement cur;
        int currentLevel = 0;
        int lastlevel = 0;
        List levels = new ArrayList();

        static class XmlsStackElement {
            int level;
            boolean rendered = false;
            List nodes = new ArrayList();

            XmlsStackElement() {
            }
        }

        XmlAttrStack() {
        }

        void addXmlnsAttr(Attr attr) {
            if (this.cur == null) {
                XmlsStackElement xmlsStackElement = new XmlsStackElement();
                this.cur = xmlsStackElement;
                xmlsStackElement.level = this.currentLevel;
                this.levels.add(this.cur);
                this.lastlevel = this.currentLevel;
            }
            this.cur.nodes.add(attr);
        }

        /* JADX WARN: Removed duplicated region for block: B:7:0x0026  */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        void getXmlnsAttr(java.util.Collection r7) {
            /*
                r6 = this;
                java.util.List r0 = r6.levels
                int r0 = r0.size()
                r1 = 1
                int r0 = r0 - r1
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r2 = r6.cur
                if (r2 != 0) goto L22
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r2 = new com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement
                r2.<init>()
                r6.cur = r2
                int r3 = r6.currentLevel
                r2.level = r3
                int r2 = r6.currentLevel
                r6.lastlevel = r2
                java.util.List r2 = r6.levels
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r3 = r6.cur
                r2.add(r3)
            L22:
                r2 = 0
                r3 = -1
                if (r0 != r3) goto L28
            L26:
                r2 = 1
                goto L3c
            L28:
                java.util.List r3 = r6.levels
                java.lang.Object r3 = r3.get(r0)
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r3 = (com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315.XmlAttrStack.XmlsStackElement) r3
                boolean r4 = r3.rendered
                if (r4 == 0) goto L3c
                int r3 = r3.level
                int r3 = r3 + r1
                int r4 = r6.currentLevel
                if (r3 != r4) goto L3c
                goto L26
            L3c:
                if (r2 == 0) goto L4a
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r0 = r6.cur
                java.util.List r0 = r0.nodes
                r7.addAll(r0)
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r7 = r6.cur
                r7.rendered = r1
                return
            L4a:
                java.util.HashMap r2 = new java.util.HashMap
                r2.<init>()
            L4f:
                if (r0 < 0) goto L80
                java.util.List r3 = r6.levels
                java.lang.Object r3 = r3.get(r0)
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r3 = (com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315.XmlAttrStack.XmlsStackElement) r3
                java.util.List r3 = r3.nodes
                java.util.Iterator r3 = r3.iterator()
            L5f:
                boolean r4 = r3.hasNext()
                if (r4 == 0) goto L7d
                java.lang.Object r4 = r3.next()
                org.w3c.dom.Attr r4 = (org.w3c.dom.Attr) r4
                java.lang.String r5 = r4.getName()
                boolean r5 = r2.containsKey(r5)
                if (r5 != 0) goto L5f
                java.lang.String r5 = r4.getName()
                r2.put(r5, r4)
                goto L5f
            L7d:
                int r0 = r0 + (-1)
                goto L4f
            L80:
                com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315$XmlAttrStack$XmlsStackElement r0 = r6.cur
                r0.rendered = r1
                java.util.Collection r0 = r2.values()
                r7.addAll(r0)
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer20010315.XmlAttrStack.getXmlnsAttr(java.util.Collection):void");
        }

        void push(int i) {
            this.currentLevel = i;
            if (i == -1) {
                return;
            }
            this.cur = null;
            while (this.lastlevel >= this.currentLevel) {
                this.levels.remove(r2.size() - 1);
                if (this.levels.size() == 0) {
                    this.lastlevel = 0;
                    return;
                } else {
                    this.lastlevel = ((XmlsStackElement) this.levels.get(r2.size() - 1)).level;
                }
            }
        }
    }

    public Canonicalizer20010315(boolean z) {
        super(z);
        this.firstCall = true;
        this.result = new TreeSet(COMPARE);
        this.xmlattrStack = new XmlAttrStack();
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    void circumventBugIfNeeded(XMLSignatureInput xMLSignatureInput) throws CanonicalizationException, ParserConfigurationException, DOMException, SAXException, IOException {
        if (xMLSignatureInput.isNeedsToBeExpanded()) {
            XMLUtils.circumventBug2650(xMLSignatureInput.getSubNode() != null ? XMLUtils.getOwnerDocument(xMLSignatureInput.getSubNode()) : XMLUtils.getOwnerDocument(xMLSignatureInput.getNodeSet()));
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeSubTree(Node node, String str) throws CanonicalizationException {
        throw new CanonicalizationException("c14n.Canonicalizer.UnsupportedOperation");
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeXPathNodeSet(Set set, String str) throws CanonicalizationException {
        throw new CanonicalizationException("c14n.Canonicalizer.UnsupportedOperation");
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    Iterator handleAttributes(Element element, NameSpaceSymbTable nameSpaceSymbTable) throws CanonicalizationException, DOMException {
        NamedNodeMap attributes;
        int length;
        Node nodeAddMappingAndRender;
        this.xmlattrStack.push(nameSpaceSymbTable.getLevel());
        boolean z = isVisibleDO(element, nameSpaceSymbTable.getLevel()) == 1;
        if (element.hasAttributes()) {
            attributes = element.getAttributes();
            length = attributes.getLength();
        } else {
            attributes = null;
            length = 0;
        }
        SortedSet sortedSet = this.result;
        sortedSet.clear();
        for (int i = 0; i < length; i++) {
            Attr attr = (Attr) attributes.item(i);
            String namespaceURI = attr.getNamespaceURI();
            if ("http://www.w3.org/2000/xmlns/" == namespaceURI) {
                String localName = attr.getLocalName();
                String value = attr.getValue();
                if (!"xml".equals(localName) || !"http://www.w3.org/XML/1998/namespace".equals(value)) {
                    if (isVisible(attr)) {
                        if ((z || !nameSpaceSymbTable.removeMappingIfRender(localName)) && (nodeAddMappingAndRender = nameSpaceSymbTable.addMappingAndRender(localName, value, attr)) != null) {
                            sortedSet.add(nodeAddMappingAndRender);
                            if (C14nHelper.namespaceIsRelative(attr)) {
                                throw new CanonicalizationException("c14n.Canonicalizer.RelativeNamespace", new Object[]{element.getTagName(), localName, attr.getNodeValue()});
                            }
                        }
                    } else if (!z || localName == "xmlns") {
                        nameSpaceSymbTable.addMapping(localName, value, attr);
                    } else {
                        nameSpaceSymbTable.removeMapping(localName);
                    }
                }
            } else if ("http://www.w3.org/XML/1998/namespace" == namespaceURI) {
                this.xmlattrStack.addXmlnsAttr(attr);
            } else if (z) {
                sortedSet.add(attr);
            }
        }
        if (z) {
            Node attributeNodeNS = element.getAttributeNodeNS("http://www.w3.org/2000/xmlns/", "xmlns");
            Node mapping = attributeNodeNS == null ? nameSpaceSymbTable.getMapping("xmlns") : !isVisible(attributeNodeNS) ? nameSpaceSymbTable.addMappingAndRender("xmlns", "", nullNode) : null;
            if (mapping != null) {
                sortedSet.add(mapping);
            }
            this.xmlattrStack.getXmlnsAttr(sortedSet);
            nameSpaceSymbTable.getUnrenderedNodes(sortedSet);
        }
        return sortedSet.iterator();
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    Iterator handleAttributesSubtree(Element element, NameSpaceSymbTable nameSpaceSymbTable) throws CanonicalizationException {
        Node nodeAddMappingAndRender;
        if (!element.hasAttributes() && !this.firstCall) {
            return null;
        }
        SortedSet sortedSet = this.result;
        sortedSet.clear();
        NamedNodeMap attributes = element.getAttributes();
        int length = attributes.getLength();
        for (int i = 0; i < length; i++) {
            Attr attr = (Attr) attributes.item(i);
            if ("http://www.w3.org/2000/xmlns/" != attr.getNamespaceURI()) {
                sortedSet.add(attr);
            } else {
                String localName = attr.getLocalName();
                String value = attr.getValue();
                if ((!"xml".equals(localName) || !"http://www.w3.org/XML/1998/namespace".equals(value)) && (nodeAddMappingAndRender = nameSpaceSymbTable.addMappingAndRender(localName, value, attr)) != null) {
                    sortedSet.add(nodeAddMappingAndRender);
                    if (C14nHelper.namespaceIsRelative(attr)) {
                        throw new CanonicalizationException("c14n.Canonicalizer.RelativeNamespace", new Object[]{element.getTagName(), localName, attr.getNodeValue()});
                    }
                }
            }
        }
        if (this.firstCall) {
            nameSpaceSymbTable.getUnrenderedNodes(sortedSet);
            this.xmlattrStack.getXmlnsAttr(sortedSet);
            this.firstCall = false;
        }
        return sortedSet.iterator();
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    void handleParent(Element element, NameSpaceSymbTable nameSpaceSymbTable) {
        if (element.hasAttributes()) {
            this.xmlattrStack.push(-1);
            NamedNodeMap attributes = element.getAttributes();
            int length = attributes.getLength();
            for (int i = 0; i < length; i++) {
                Attr attr = (Attr) attributes.item(i);
                if ("http://www.w3.org/2000/xmlns/" == attr.getNamespaceURI()) {
                    String localName = attr.getLocalName();
                    String nodeValue = attr.getNodeValue();
                    if (!"xml".equals(localName) || !"http://www.w3.org/XML/1998/namespace".equals(nodeValue)) {
                        nameSpaceSymbTable.addMapping(localName, nodeValue, attr);
                    }
                } else if ("http://www.w3.org/XML/1998/namespace" == attr.getNamespaceURI()) {
                    this.xmlattrStack.addXmlnsAttr(attr);
                }
            }
        }
    }
}
