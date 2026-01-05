package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.transforms.params.InclusiveNamespaces;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.InvalidAlgorithmParameterException;
import java.util.ArrayList;
import java.util.List;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.TransformException;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.ExcC14NParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;

/* loaded from: classes3.dex */
public final class DOMExcC14NMethod extends ApacheCanonicalizer {
    private void unmarshalParams(Element element) throws DOMException {
        String attributeNS = element.getAttributeNS(null, InclusiveNamespaces._ATT_EC_PREFIXLIST);
        this.inclusiveNamespaces = attributeNS;
        int iIndexOf = attributeNS.indexOf(32);
        ArrayList arrayList = new ArrayList();
        int i = 0;
        while (iIndexOf != -1) {
            arrayList.add(attributeNS.substring(i, iIndexOf));
            i = iIndexOf + 1;
            iIndexOf = attributeNS.indexOf(32, i);
        }
        if (i <= attributeNS.length()) {
            arrayList.add(attributeNS.substring(i));
        }
        this.params = new ExcC14NParameterSpec(arrayList);
    }

    public String getParamsNSURI() {
        return "http://www.w3.org/2001/10/xml-exc-c14n#";
    }

    @Override // org.jcp.xml.dsig.internal.dom.ApacheCanonicalizer
    public void init(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws DOMException, InvalidAlgorithmParameterException {
        super.init(xMLStructure, xMLCryptoContext);
        Element firstChildElement = DOMUtils.getFirstChildElement(this.transformElem);
        if (firstChildElement != null) {
            unmarshalParams(firstChildElement);
        } else {
            this.params = null;
            this.inclusiveNamespaces = null;
        }
    }

    public void init(TransformParameterSpec transformParameterSpec) throws InvalidAlgorithmParameterException {
        if (transformParameterSpec != null) {
            if (!(transformParameterSpec instanceof ExcC14NParameterSpec)) {
                throw new InvalidAlgorithmParameterException("params must be of type ExcC14NParameterSpec");
            }
            this.params = (C14NMethodParameterSpec) transformParameterSpec;
        }
    }

    @Override // org.jcp.xml.dsig.internal.dom.ApacheCanonicalizer
    public void marshalParams(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws MarshalException, DOMException {
        String string;
        super.marshalParams(xMLStructure, xMLCryptoContext);
        ExcC14NParameterSpec parameterSpec = getParameterSpec();
        if (parameterSpec == null) {
            return;
        }
        String nSPrefix = DOMUtils.getNSPrefix(xMLCryptoContext, "http://www.w3.org/2001/10/xml-exc-c14n#");
        Element elementCreateElement = DOMUtils.createElement(this.ownerDoc, InclusiveNamespaces._TAG_EC_INCLUSIVENAMESPACES, "http://www.w3.org/2001/10/xml-exc-c14n#", nSPrefix);
        if (nSPrefix == null || nSPrefix.length() == 0) {
            string = "xmlns";
        } else {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("xmlns:");
            stringBuffer.append(nSPrefix);
            string = stringBuffer.toString();
        }
        elementCreateElement.setAttributeNS(Constants.NamespaceSpecNS, string, "http://www.w3.org/2001/10/xml-exc-c14n#");
        StringBuffer stringBuffer2 = new StringBuffer("");
        List prefixList = parameterSpec.getPrefixList();
        int size = prefixList.size();
        for (int i = 0; i < size; i++) {
            stringBuffer2.append((String) prefixList.get(i));
            if (i < size - 1) {
                stringBuffer2.append(" ");
            }
        }
        DOMUtils.setAttribute(elementCreateElement, InclusiveNamespaces._ATT_EC_PREFIXLIST, stringBuffer2.toString());
        this.inclusiveNamespaces = stringBuffer2.toString();
        this.transformElem.appendChild(elementCreateElement);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.TransformException */
    public Data transform(Data data, XMLCryptoContext xMLCryptoContext) throws TransformException {
        if ((data instanceof DOMSubTreeData) && ((DOMSubTreeData) data).excludeComments()) {
            try {
                this.apacheCanonicalizer = Canonicalizer.getInstance("http://www.w3.org/2001/10/xml-exc-c14n#");
            } catch (InvalidCanonicalizerException e) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Couldn't find Canonicalizer for: http://www.w3.org/2001/10/xml-exc-c14n#: ");
                stringBuffer.append(e.getMessage());
                throw new TransformException(stringBuffer.toString(), e);
            }
        }
        return canonicalize(data, xMLCryptoContext);
    }
}
