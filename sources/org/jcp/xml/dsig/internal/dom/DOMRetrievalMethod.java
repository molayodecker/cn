package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.Provider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.URIDereferencer;
import javax.xml.crypto.URIReferenceException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dom.DOMURIReference;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.TransformException;
import javax.xml.crypto.dsig.keyinfo.RetrievalMethod;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMRetrievalMethod extends DOMStructure implements RetrievalMethod, DOMURIReference {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMRetrievalMethod;
    private Attr here;
    private final List transforms;
    private String type;
    private String uri;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMRetrievalMethod == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMRetrievalMethod = class$("org.jcp.xml.dsig.internal.dom.DOMRetrievalMethod");
        }
        $assertionsDisabled = true;
    }

    public DOMRetrievalMethod(String str, String str2, List list) {
        List listUnmodifiableList;
        if (str == null) {
            throw new NullPointerException("uri cannot be null");
        }
        if (list == null || list.isEmpty()) {
            listUnmodifiableList = Collections.EMPTY_LIST;
        } else {
            ArrayList arrayList = new ArrayList(list);
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                if (!(arrayList.get(i) instanceof Transform)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("transforms[");
                    stringBuffer.append(i);
                    stringBuffer.append("] is not a valid type");
                    throw new ClassCastException(stringBuffer.toString());
                }
            }
            listUnmodifiableList = Collections.unmodifiableList(arrayList);
        }
        this.transforms = listUnmodifiableList;
        this.uri = str;
        if (str != null && !str.equals("")) {
            try {
                new URI(str);
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException(e.getMessage());
            }
        }
        this.type = str2;
    }

    public DOMRetrievalMethod(Element element, XMLCryptoContext xMLCryptoContext, Provider provider) throws MarshalException {
        this.uri = DOMUtils.getAttributeValue(element, "URI");
        this.type = DOMUtils.getAttributeValue(element, "Type");
        this.here = element.getAttributeNodeNS(null, "URI");
        ArrayList arrayList = new ArrayList();
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        if (firstChildElement != null) {
            for (Element firstChildElement2 = DOMUtils.getFirstChildElement(firstChildElement); firstChildElement2 != null; firstChildElement2 = DOMUtils.getNextSiblingElement(firstChildElement2)) {
                arrayList.add(new DOMTransform(firstChildElement2, xMLCryptoContext, provider));
            }
        }
        this.transforms = arrayList.isEmpty() ? Collections.EMPTY_LIST : Collections.unmodifiableList(arrayList);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.URIReferenceException */
    public Data dereference(XMLCryptoContext xMLCryptoContext) throws TransformException, URIReferenceException {
        if (xMLCryptoContext == null) {
            throw new NullPointerException("context cannot be null");
        }
        URIDereferencer uRIDereferencer = xMLCryptoContext.getURIDereferencer();
        if (uRIDereferencer == null) {
            uRIDereferencer = DOMURIDereferencer.INSTANCE;
        }
        Data dataDereference = uRIDereferencer.dereference(this, xMLCryptoContext);
        try {
            int size = this.transforms.size();
            for (int i = 0; i < size; i++) {
                dataDereference = ((DOMTransform) ((Transform) this.transforms.get(i))).transform(dataDereference, xMLCryptoContext);
            }
            return dataDereference;
        } catch (Exception e) {
            throw new URIReferenceException(e);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.URIReferenceException */
    public XMLStructure dereferenceAsXMLStructure(XMLCryptoContext xMLCryptoContext) throws URIReferenceException {
        try {
            ApacheData apacheData = (ApacheData) dereference(xMLCryptoContext);
            DocumentBuilderFactory documentBuilderFactoryNewInstance = DocumentBuilderFactory.newInstance();
            documentBuilderFactoryNewInstance.setNamespaceAware(true);
            Element documentElement = documentBuilderFactoryNewInstance.newDocumentBuilder().parse(new ByteArrayInputStream(apacheData.getXMLSignatureInput().getBytes())).getDocumentElement();
            if (documentElement.getLocalName().equals(Constants._TAG_X509DATA)) {
                return new DOMX509Data(documentElement);
            }
            return null;
        } catch (Exception e) {
            throw new URIReferenceException(e);
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof RetrievalMethod)) {
            return false;
        }
        RetrievalMethod retrievalMethod = (RetrievalMethod) obj;
        String str = this.type;
        return this.uri.equals(retrievalMethod.getURI()) && this.transforms.equals(retrievalMethod.getTransforms()) && (str == null ? retrievalMethod.getType() == null : str.equals(retrievalMethod.getType()));
    }

    public Node getHere() {
        return this.here;
    }

    public List getTransforms() {
        return this.transforms;
    }

    public String getType() {
        return this.type;
    }

    public String getURI() {
        return this.uri;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 48;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_RETRIEVALMETHOD, "http://www.w3.org/2000/09/xmldsig#", str);
        DOMUtils.setAttribute(elementCreateElement, "URI", this.uri);
        DOMUtils.setAttribute(elementCreateElement, "Type", this.type);
        if (!this.transforms.isEmpty()) {
            Element elementCreateElement2 = DOMUtils.createElement(ownerDocument, "Transforms", "http://www.w3.org/2000/09/xmldsig#", str);
            elementCreateElement.appendChild(elementCreateElement2);
            int size = this.transforms.size();
            for (int i = 0; i < size; i++) {
                ((DOMTransform) this.transforms.get(i)).marshal(elementCreateElement2, str, dOMCryptoContext);
            }
        }
        node.appendChild(elementCreateElement);
        this.here = elementCreateElement.getAttributeNodeNS(null, "URI");
    }
}
