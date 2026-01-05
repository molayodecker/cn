package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.InvalidAlgorithmParameterException;
import java.util.HashMap;
import java.util.Map;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.crypto.dsig.spec.XPathFilterParameterSpec;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;

/* loaded from: classes3.dex */
public final class DOMXPathTransform extends ApacheTransform {
    private void unmarshalParams(Element element) throws DOMException {
        XPathFilterParameterSpec xPathFilterParameterSpec;
        String nodeValue = element.getFirstChild().getNodeValue();
        NamedNodeMap attributes = element.getAttributes();
        if (attributes != null) {
            int length = attributes.getLength();
            HashMap map = new HashMap(length);
            for (int i = 0; i < length; i++) {
                Attr attr = (Attr) attributes.item(i);
                String prefix = attr.getPrefix();
                if (prefix != null && prefix.equals("xmlns")) {
                    map.put(attr.getLocalName(), attr.getValue());
                }
            }
            xPathFilterParameterSpec = new XPathFilterParameterSpec(nodeValue, map);
        } else {
            xPathFilterParameterSpec = new XPathFilterParameterSpec(nodeValue);
        }
        this.params = xPathFilterParameterSpec;
    }

    @Override // org.jcp.xml.dsig.internal.dom.ApacheTransform
    public void init(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws DOMException, InvalidAlgorithmParameterException {
        super.init(xMLStructure, xMLCryptoContext);
        unmarshalParams(DOMUtils.getFirstChildElement(this.transformElem));
    }

    public void init(TransformParameterSpec transformParameterSpec) throws InvalidAlgorithmParameterException {
        if (transformParameterSpec == null) {
            throw new InvalidAlgorithmParameterException("params are required");
        }
        if (!(transformParameterSpec instanceof XPathFilterParameterSpec)) {
            throw new InvalidAlgorithmParameterException("params must be of type XPathFilterParameterSpec");
        }
        this.params = transformParameterSpec;
    }

    @Override // org.jcp.xml.dsig.internal.dom.ApacheTransform
    public void marshalParams(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws MarshalException, DOMException {
        super.marshalParams(xMLStructure, xMLCryptoContext);
        XPathFilterParameterSpec parameterSpec = getParameterSpec();
        Element elementCreateElement = DOMUtils.createElement(this.ownerDoc, "XPath", "http://www.w3.org/2000/09/xmldsig#", DOMUtils.getSignaturePrefix(xMLCryptoContext));
        elementCreateElement.appendChild(this.ownerDoc.createTextNode(parameterSpec.getXPath()));
        for (Map.Entry entry : parameterSpec.getNamespaceMap().entrySet()) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("xmlns:");
            stringBuffer.append((String) entry.getKey());
            elementCreateElement.setAttributeNS(Constants.NamespaceSpecNS, stringBuffer.toString(), (String) entry.getValue());
        }
        this.transformElem.appendChild(elementCreateElement);
    }
}
