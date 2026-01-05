package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.transforms.params.XPath2FilterContainer;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.InvalidAlgorithmParameterException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.crypto.dsig.spec.XPathFilter2ParameterSpec;
import javax.xml.crypto.dsig.spec.XPathType;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;

/* loaded from: classes3.dex */
public final class DOMXPathFilter2Transform extends ApacheTransform {
    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private void unmarshalParams(Element element) throws MarshalException, DOMException {
        XPathType.Filter filter;
        XPathType xPathType;
        ArrayList arrayList = new ArrayList();
        while (element != null) {
            String nodeValue = element.getFirstChild().getNodeValue();
            String attributeValue = DOMUtils.getAttributeValue(element, "Filter");
            if (attributeValue == null) {
                throw new MarshalException("filter cannot be null");
            }
            if (attributeValue.equals(XPath2FilterContainer.INTERSECT)) {
                filter = XPathType.Filter.INTERSECT;
            } else if (attributeValue.equals(XPath2FilterContainer.SUBTRACT)) {
                filter = XPathType.Filter.SUBTRACT;
            } else {
                if (!attributeValue.equals(XPath2FilterContainer.UNION)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("Unknown XPathType filter type");
                    stringBuffer.append(attributeValue);
                    throw new MarshalException(stringBuffer.toString());
                }
                filter = XPathType.Filter.UNION;
            }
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
                xPathType = new XPathType(nodeValue, filter, map);
            } else {
                xPathType = new XPathType(nodeValue, filter);
            }
            arrayList.add(xPathType);
            element = DOMUtils.getNextSiblingElement(element);
        }
        this.params = new XPathFilter2ParameterSpec(arrayList);
    }

    @Override // org.jcp.xml.dsig.internal.dom.ApacheTransform
    public void init(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws DOMException, InvalidAlgorithmParameterException {
        super.init(xMLStructure, xMLCryptoContext);
        try {
            unmarshalParams(DOMUtils.getFirstChildElement(this.transformElem));
        } catch (MarshalException e) {
            throw ((InvalidAlgorithmParameterException) new InvalidAlgorithmParameterException().initCause(e));
        }
    }

    public void init(TransformParameterSpec transformParameterSpec) throws InvalidAlgorithmParameterException {
        if (transformParameterSpec == null) {
            throw new InvalidAlgorithmParameterException("params are required");
        }
        if (!(transformParameterSpec instanceof XPathFilter2ParameterSpec)) {
            throw new InvalidAlgorithmParameterException("params must be of type XPathFilter2ParameterSpec");
        }
        this.params = transformParameterSpec;
    }

    @Override // org.jcp.xml.dsig.internal.dom.ApacheTransform
    public void marshalParams(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws MarshalException, DOMException {
        String string;
        super.marshalParams(xMLStructure, xMLCryptoContext);
        XPathFilter2ParameterSpec parameterSpec = getParameterSpec();
        String nSPrefix = DOMUtils.getNSPrefix(xMLCryptoContext, "http://www.w3.org/2002/06/xmldsig-filter2");
        if (nSPrefix == null || nSPrefix.length() == 0) {
            string = "xmlns";
        } else {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("xmlns:");
            stringBuffer.append(nSPrefix);
            string = stringBuffer.toString();
        }
        List xPathList = parameterSpec.getXPathList();
        int size = xPathList.size();
        for (int i = 0; i < size; i++) {
            XPathType xPathType = (XPathType) xPathList.get(i);
            Element elementCreateElement = DOMUtils.createElement(this.ownerDoc, "XPath", "http://www.w3.org/2002/06/xmldsig-filter2", nSPrefix);
            elementCreateElement.appendChild(this.ownerDoc.createTextNode(xPathType.getExpression()));
            DOMUtils.setAttribute(elementCreateElement, "Filter", xPathType.getFilter().toString());
            elementCreateElement.setAttributeNS(Constants.NamespaceSpecNS, string, "http://www.w3.org/2002/06/xmldsig-filter2");
            for (Map.Entry entry : xPathType.getNamespaceMap().entrySet()) {
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append("xmlns:");
                stringBuffer2.append((String) entry.getKey());
                elementCreateElement.setAttributeNS(Constants.NamespaceSpecNS, stringBuffer2.toString(), (String) entry.getValue());
            }
            this.transformElem.appendChild(elementCreateElement);
        }
    }
}
