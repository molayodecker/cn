package com.sun.org.apache.xml.internal.security.transforms.implementations;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityRuntimeException;
import com.sun.org.apache.xml.internal.security.signature.NodeFilter;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.transforms.TransformSpi;
import com.sun.org.apache.xml.internal.security.transforms.TransformationException;
import com.sun.org.apache.xml.internal.security.utils.CachedXPathAPIHolder;
import com.sun.org.apache.xml.internal.security.utils.CachedXPathFuncHereAPI;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import com.sun.org.apache.xml.internal.utils.PrefixResolver;
import com.sun.org.apache.xml.internal.utils.PrefixResolverDefault;
import javax.xml.transform.TransformerException;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class TransformXPath extends TransformSpi {
    public static final String implementedTransformURI = "http://www.w3.org/TR/1999/REC-xpath-19991116";

    static class XPathNodeFilter implements NodeFilter {
        PrefixResolverDefault prefixResolver;
        String str;
        CachedXPathFuncHereAPI xPathFuncHereAPI = new CachedXPathFuncHereAPI(CachedXPathAPIHolder.getCachedXPathAPI());
        Node xpathnode;

        XPathNodeFilter(Element element, Node node, String str) {
            this.xpathnode = node;
            this.str = str;
            this.prefixResolver = new PrefixResolverDefault(element);
        }

        @Override // com.sun.org.apache.xml.internal.security.signature.NodeFilter
        public int isNodeInclude(Node node) {
            try {
                return this.xPathFuncHereAPI.eval(node, this.xpathnode, this.str, (PrefixResolver) this.prefixResolver).bool() ? 1 : 0;
            } catch (TransformerException e) {
                throw new XMLSecurityRuntimeException("signature.Transform.node", new Object[]{node}, e);
            } catch (Exception e2) {
                throw new XMLSecurityRuntimeException("signature.Transform.nodeAndType", new Object[]{node, new Short(node.getNodeType())}, e2);
            }
        }

        @Override // com.sun.org.apache.xml.internal.security.signature.NodeFilter
        public int isNodeIncludeDO(Node node, int i) {
            return isNodeInclude(node);
        }
    }

    private boolean needsCircunvent(String str) {
        return (str.indexOf("namespace") == -1 && str.indexOf("name()") == -1) ? false : true;
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected String engineGetURI() {
        return "http://www.w3.org/TR/1999/REC-xpath-19991116";
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, Transform transform) throws TransformationException {
        try {
            CachedXPathAPIHolder.setDoc(transform.getElement().getOwnerDocument());
            Element elementSelectDsNode = XMLUtils.selectDsNode(transform.getElement().getFirstChild(), "XPath", 0);
            if (elementSelectDsNode == null) {
                throw new TransformationException("xml.WrongContent", new Object[]{"ds:XPath", Constants._TAG_TRANSFORM});
            }
            Node nodeItem = elementSelectDsNode.getChildNodes().item(0);
            String strFromNode = CachedXPathFuncHereAPI.getStrFromNode(nodeItem);
            xMLSignatureInput.setNeedsToBeExpanded(needsCircunvent(strFromNode));
            if (nodeItem == null) {
                throw new DOMException((short) 3, "Text must be in ds:Xpath");
            }
            xMLSignatureInput.addNodeFilter(new XPathNodeFilter(elementSelectDsNode, nodeItem, strFromNode));
            xMLSignatureInput.setNodeSet(true);
            return xMLSignatureInput;
        } catch (DOMException e) {
            throw new TransformationException("empty", e);
        }
    }
}
