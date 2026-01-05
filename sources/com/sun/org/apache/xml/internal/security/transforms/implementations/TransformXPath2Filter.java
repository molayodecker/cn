package com.sun.org.apache.xml.internal.security.transforms.implementations;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.transforms.TransformSpi;
import com.sun.org.apache.xml.internal.security.transforms.TransformationException;
import com.sun.org.apache.xml.internal.security.transforms.params.XPath2FilterContainer;
import com.sun.org.apache.xml.internal.security.utils.CachedXPathAPIHolder;
import com.sun.org.apache.xml.internal.security.utils.CachedXPathFuncHereAPI;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public class TransformXPath2Filter extends TransformSpi {
    public static final String implementedTransformURI = "http://www.w3.org/2002/06/xmldsig-filter2";

    static Set convertNodeListToSet(List list) {
        HashSet hashSet = new HashSet();
        for (int i = 0; i < list.size(); i++) {
            NodeList nodeList = (NodeList) list.get(i);
            int length = nodeList.getLength();
            for (int i2 = 0; i2 < length; i2++) {
                hashSet.add(nodeList.item(i2));
            }
        }
        return hashSet;
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected String engineGetURI() {
        return "http://www.w3.org/2002/06/xmldsig-filter2";
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, Transform transform) throws TransformationException {
        CachedXPathAPIHolder.setDoc(transform.getElement().getOwnerDocument());
        try {
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            ArrayList arrayList3 = new ArrayList();
            CachedXPathFuncHereAPI cachedXPathFuncHereAPI = new CachedXPathFuncHereAPI(CachedXPathAPIHolder.getCachedXPathAPI());
            int length = XMLUtils.selectNodes(transform.getElement().getFirstChild(), "http://www.w3.org/2002/06/xmldsig-filter2", "XPath").length;
            if (length == 0) {
                throw new TransformationException("xml.WrongContent", new Object[]{"http://www.w3.org/2002/06/xmldsig-filter2", "XPath"});
            }
            Document ownerDocument = xMLSignatureInput.getSubNode() != null ? XMLUtils.getOwnerDocument(xMLSignatureInput.getSubNode()) : XMLUtils.getOwnerDocument(xMLSignatureInput.getNodeSet());
            for (int i = 0; i < length; i++) {
                XPath2FilterContainer xPath2FilterContainerNewInstance = XPath2FilterContainer.newInstance(XMLUtils.selectNode(transform.getElement().getFirstChild(), "http://www.w3.org/2002/06/xmldsig-filter2", "XPath", i), xMLSignatureInput.getSourceURI());
                NodeList nodeListSelectNodeList = cachedXPathFuncHereAPI.selectNodeList(ownerDocument, xPath2FilterContainerNewInstance.getXPathFilterTextNode(), CachedXPathFuncHereAPI.getStrFromNode(xPath2FilterContainerNewInstance.getXPathFilterTextNode()), xPath2FilterContainerNewInstance.getElement());
                if (xPath2FilterContainerNewInstance.isIntersect()) {
                    arrayList3.add(nodeListSelectNodeList);
                } else if (xPath2FilterContainerNewInstance.isSubtract()) {
                    arrayList2.add(nodeListSelectNodeList);
                } else if (xPath2FilterContainerNewInstance.isUnion()) {
                    arrayList.add(nodeListSelectNodeList);
                }
            }
            xMLSignatureInput.addNodeFilter(new XPath2NodeFilter(convertNodeListToSet(arrayList), convertNodeListToSet(arrayList2), convertNodeListToSet(arrayList3)));
            xMLSignatureInput.setNodeSet(true);
            return xMLSignatureInput;
        } catch (CanonicalizationException e) {
            throw new TransformationException("empty", e);
        } catch (InvalidCanonicalizerException e2) {
            throw new TransformationException("empty", e2);
        } catch (XMLSecurityException e3) {
            throw new TransformationException("empty", e3);
        } catch (IOException e4) {
            throw new TransformationException("empty", e4);
        } catch (ParserConfigurationException e5) {
            throw new TransformationException("empty", e5);
        } catch (TransformerException e6) {
            throw new TransformationException("empty", e6);
        } catch (DOMException e7) {
            throw new TransformationException("empty", e7);
        } catch (SAXException e8) {
            throw new TransformationException("empty", e8);
        }
    }
}
