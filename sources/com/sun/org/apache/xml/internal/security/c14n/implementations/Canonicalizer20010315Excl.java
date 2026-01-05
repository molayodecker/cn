package com.sun.org.apache.xml.internal.security.c14n.implementations;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.helper.C14nHelper;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.params.InclusiveNamespaces;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.IOException;
import java.util.Iterator;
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
public abstract class Canonicalizer20010315Excl extends CanonicalizerBase {
    static final String XMLNS_URI = "http://www.w3.org/2000/xmlns/";
    TreeSet _inclusiveNSSet;
    final SortedSet result;

    public Canonicalizer20010315Excl(boolean z) {
        super(z);
        this._inclusiveNSSet = new TreeSet();
        this.result = new TreeSet(COMPARE);
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    void circumventBugIfNeeded(XMLSignatureInput xMLSignatureInput) throws CanonicalizationException, ParserConfigurationException, DOMException, SAXException, IOException {
        if (!xMLSignatureInput.isNeedsToBeExpanded() || this._inclusiveNSSet.isEmpty()) {
            return;
        }
        XMLUtils.circumventBug2650(xMLSignatureInput.getSubNode() != null ? XMLUtils.getOwnerDocument(xMLSignatureInput.getSubNode()) : XMLUtils.getOwnerDocument(xMLSignatureInput.getNodeSet()));
    }

    public byte[] engineCanonicalize(XMLSignatureInput xMLSignatureInput, String str) throws CanonicalizationException {
        this._inclusiveNSSet = (TreeSet) InclusiveNamespaces.prefixStr2Set(str);
        return super.engineCanonicalize(xMLSignatureInput);
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase, com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeSubTree(Node node) throws CanonicalizationException {
        return engineCanonicalizeSubTree(node, "", null);
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeSubTree(Node node, String str) throws CanonicalizationException {
        return engineCanonicalizeSubTree(node, str, null);
    }

    public byte[] engineCanonicalizeSubTree(Node node, String str, Node node2) throws CanonicalizationException {
        this._inclusiveNSSet = (TreeSet) InclusiveNamespaces.prefixStr2Set(str);
        return super.engineCanonicalizeSubTree(node, node2);
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeXPathNodeSet(Set set, String str) throws CanonicalizationException {
        this._inclusiveNSSet = (TreeSet) InclusiveNamespaces.prefixStr2Set(str);
        return super.engineCanonicalizeXPathNodeSet(set);
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    final Iterator handleAttributes(Element element, NameSpaceSymbTable nameSpaceSymbTable) throws CanonicalizationException, DOMException {
        NamedNodeMap attributes;
        int length;
        String prefix;
        Node nodeAddMappingAndRender;
        SortedSet sortedSet = this.result;
        sortedSet.clear();
        if (element.hasAttributes()) {
            attributes = element.getAttributes();
            length = attributes.getLength();
        } else {
            attributes = null;
            length = 0;
        }
        boolean z = isVisibleDO(element, nameSpaceSymbTable.getLevel()) == 1;
        Set set = z ? (Set) this._inclusiveNSSet.clone() : null;
        for (int i = 0; i < length; i++) {
            Attr attr = (Attr) attributes.item(i);
            if ("http://www.w3.org/2000/xmlns/" == attr.getNamespaceURI()) {
                String localName = attr.getLocalName();
                if (!z || isVisible(attr) || localName == "xmlns") {
                    String nodeValue = attr.getNodeValue();
                    if (!z && isVisible(attr) && this._inclusiveNSSet.contains(localName) && !nameSpaceSymbTable.removeMappingIfRender(localName) && (nodeAddMappingAndRender = nameSpaceSymbTable.addMappingAndRender(localName, nodeValue, attr)) != null) {
                        sortedSet.add(nodeAddMappingAndRender);
                        if (C14nHelper.namespaceIsRelative(attr)) {
                            throw new CanonicalizationException("c14n.Canonicalizer.RelativeNamespace", new Object[]{element.getTagName(), localName, attr.getNodeValue()});
                        }
                    }
                    if (nameSpaceSymbTable.addMapping(localName, nodeValue, attr) && C14nHelper.namespaceIsRelative(nodeValue)) {
                        throw new CanonicalizationException("c14n.Canonicalizer.RelativeNamespace", new Object[]{element.getTagName(), localName, attr.getNodeValue()});
                    }
                } else {
                    nameSpaceSymbTable.removeMappingIfNotRender(localName);
                }
            } else if (isVisible(attr) && z) {
                String prefix2 = attr.getPrefix();
                if (prefix2 != null && !prefix2.equals("xml") && !prefix2.equals("xmlns")) {
                    set.add(prefix2);
                }
                sortedSet.add(attr);
            }
        }
        if (z) {
            Attr attributeNodeNS = element.getAttributeNodeNS("http://www.w3.org/2000/xmlns/", "xmlns");
            if (attributeNodeNS != null && !isVisible(attributeNodeNS)) {
                nameSpaceSymbTable.addMapping("xmlns", "", nullNode);
            }
            if (element.getNamespaceURI() == null || (prefix = element.getPrefix()) == null || prefix.length() == 0) {
                set.add("xmlns");
            } else {
                set.add(prefix);
            }
            Iterator it = set.iterator();
            while (it.hasNext()) {
                Attr mapping = nameSpaceSymbTable.getMapping((String) it.next());
                if (mapping != null) {
                    sortedSet.add(mapping);
                }
            }
        }
        return sortedSet.iterator();
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    Iterator handleAttributesSubtree(Element element, NameSpaceSymbTable nameSpaceSymbTable) throws CanonicalizationException {
        NamedNodeMap attributes;
        int length;
        String prefix;
        SortedSet sortedSet = this.result;
        sortedSet.clear();
        if (element.hasAttributes()) {
            attributes = element.getAttributes();
            length = attributes.getLength();
        } else {
            attributes = null;
            length = 0;
        }
        SortedSet sortedSet2 = (SortedSet) this._inclusiveNSSet.clone();
        int i = 0;
        while (true) {
            String str = "xmlns";
            if (i >= length) {
                if (element.getNamespaceURI() != null && (prefix = element.getPrefix()) != null && prefix.length() != 0) {
                    str = prefix;
                }
                sortedSet2.add(str);
                Iterator it = sortedSet2.iterator();
                while (it.hasNext()) {
                    Attr mapping = nameSpaceSymbTable.getMapping((String) it.next());
                    if (mapping != null) {
                        sortedSet.add(mapping);
                    }
                }
                return sortedSet.iterator();
            }
            Attr attr = (Attr) attributes.item(i);
            if ("http://www.w3.org/2000/xmlns/" != attr.getNamespaceURI()) {
                String prefix2 = attr.getPrefix();
                if (prefix2 != null && !prefix2.equals("xml") && !prefix2.equals("xmlns")) {
                    sortedSet2.add(prefix2);
                }
                sortedSet.add(attr);
            } else {
                String localName = attr.getLocalName();
                String nodeValue = attr.getNodeValue();
                if (nameSpaceSymbTable.addMapping(localName, nodeValue, attr) && C14nHelper.namespaceIsRelative(nodeValue)) {
                    throw new CanonicalizationException("c14n.Canonicalizer.RelativeNamespace", new Object[]{element.getTagName(), localName, attr.getNodeValue()});
                }
            }
            i++;
        }
    }
}
