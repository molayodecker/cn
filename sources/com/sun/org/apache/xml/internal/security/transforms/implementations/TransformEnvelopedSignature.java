package com.sun.org.apache.xml.internal.security.transforms.implementations;

import com.sun.org.apache.xml.internal.security.signature.NodeFilter;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.transforms.TransformSpi;
import com.sun.org.apache.xml.internal.security.transforms.TransformationException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class TransformEnvelopedSignature extends TransformSpi {
    public static final String implementedTransformURI = "http://www.w3.org/2000/09/xmldsig#enveloped-signature";

    static class EnvelopedNodeFilter implements NodeFilter {
        Node exclude;

        EnvelopedNodeFilter(Node node) {
            this.exclude = node;
        }

        @Override // com.sun.org.apache.xml.internal.security.signature.NodeFilter
        public int isNodeInclude(Node node) {
            Node node2 = this.exclude;
            return (node == node2 || XMLUtils.isDescendantOrSelf(node2, node)) ? -1 : 1;
        }

        @Override // com.sun.org.apache.xml.internal.security.signature.NodeFilter
        public int isNodeIncludeDO(Node node, int i) {
            return node == this.exclude ? -1 : 1;
        }
    }

    private static Node searchSignatureElement(Node node) throws TransformationException {
        boolean z;
        while (node != null && node.getNodeType() != 9) {
            Element element = (Element) node;
            if (element.getNamespaceURI().equals("http://www.w3.org/2000/09/xmldsig#") && element.getLocalName().equals(Constants._TAG_SIGNATURE)) {
                z = true;
                break;
            }
            node = node.getParentNode();
        }
        z = false;
        if (z) {
            return node;
        }
        throw new TransformationException("envelopedSignatureTransformNotInSignatureElement");
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected String engineGetURI() {
        return "http://www.w3.org/2000/09/xmldsig#enveloped-signature";
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, Transform transform) throws TransformationException {
        Node nodeSearchSignatureElement = searchSignatureElement(transform.getElement());
        xMLSignatureInput.setExcludeNode(nodeSearchSignatureElement);
        xMLSignatureInput.addNodeFilter(new EnvelopedNodeFilter(nodeSearchSignatureElement));
        return xMLSignatureInput;
    }
}
