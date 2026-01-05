package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509Certificate;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.io.ByteArrayInputStream;
import java.security.cert.CRLException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509CRL;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.security.auth.x500.X500Principal;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.crypto.dsig.keyinfo.X509IssuerSerial;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes3.dex */
public final class DOMX509Data extends DOMStructure implements X509Data {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMX509Data;
    private CertificateFactory cf;
    private final List content;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMX509Data == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMX509Data = class$("org.jcp.xml.dsig.internal.dom.DOMX509Data");
        }
        $assertionsDisabled = true;
    }

    public DOMX509Data(List list) {
        if (list == null) {
            throw new NullPointerException("content cannot be null");
        }
        ArrayList arrayList = new ArrayList(list);
        if (arrayList.isEmpty()) {
            throw new IllegalArgumentException("content cannot be empty");
        }
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            Object obj = arrayList.get(i);
            if (obj instanceof String) {
                new X500Principal((String) obj);
            } else if (!(obj instanceof byte[]) && !(obj instanceof X509Certificate) && !(obj instanceof X509CRL) && !(obj instanceof XMLStructure)) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("content[");
                stringBuffer.append(i);
                stringBuffer.append("] is not a valid X509Data type");
                throw new ClassCastException(stringBuffer.toString());
            }
        }
        this.content = Collections.unmodifiableList(arrayList);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    public DOMX509Data(Element element) throws MarshalException, DOMException {
        DOMX509IssuerSerial dOMStructure;
        Object objUnmarshalX509CRL;
        NodeList childNodes = element.getChildNodes();
        int length = childNodes.getLength();
        ArrayList arrayList = new ArrayList(length);
        for (int i = 0; i < length; i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 1) {
                Element element2 = (Element) nodeItem;
                String localName = element2.getLocalName();
                if (localName.equals(Constants._TAG_X509CERTIFICATE)) {
                    objUnmarshalX509CRL = unmarshalX509Certificate(element2);
                } else {
                    if (localName.equals(Constants._TAG_X509ISSUERSERIAL)) {
                        dOMStructure = new DOMX509IssuerSerial(element2);
                    } else if (localName.equals(Constants._TAG_X509SUBJECTNAME)) {
                        objUnmarshalX509CRL = element2.getFirstChild().getNodeValue();
                    } else if (localName.equals(Constants._TAG_X509SKI)) {
                        try {
                            arrayList.add(Base64.decode(element2));
                        } catch (Base64DecodingException e) {
                            throw new MarshalException("cannot decode X509SKI", e);
                        }
                    } else if (localName.equals(Constants._TAG_X509CRL)) {
                        objUnmarshalX509CRL = unmarshalX509CRL(element2);
                    } else {
                        dOMStructure = new javax.xml.crypto.dom.DOMStructure(element2);
                    }
                    arrayList.add(dOMStructure);
                }
                arrayList.add(objUnmarshalX509CRL);
            }
        }
        this.content = Collections.unmodifiableList(arrayList);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private void marshalCRL(X509CRL x509crl, Node node, Document document, String str) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(document, Constants._TAG_X509CRL, "http://www.w3.org/2000/09/xmldsig#", str);
        try {
            elementCreateElement.appendChild(document.createTextNode(Base64.encode(x509crl.getEncoded())));
            node.appendChild(elementCreateElement);
        } catch (CRLException e) {
            throw new MarshalException("Error encoding X509CRL", e);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private void marshalCert(X509Certificate x509Certificate, Node node, Document document, String str) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(document, Constants._TAG_X509CERTIFICATE, "http://www.w3.org/2000/09/xmldsig#", str);
        try {
            elementCreateElement.appendChild(document.createTextNode(Base64.encode(x509Certificate.getEncoded())));
            node.appendChild(elementCreateElement);
        } catch (CertificateEncodingException e) {
            throw new MarshalException("Error encoding X509Certificate", e);
        }
    }

    private void marshalSKI(byte[] bArr, Node node, Document document, String str) throws DOMException {
        Element elementCreateElement = DOMUtils.createElement(document, Constants._TAG_X509SKI, "http://www.w3.org/2000/09/xmldsig#", str);
        elementCreateElement.appendChild(document.createTextNode(Base64.encode(bArr)));
        node.appendChild(elementCreateElement);
    }

    private void marshalSubjectName(String str, Node node, Document document, String str2) throws DOMException {
        Element elementCreateElement = DOMUtils.createElement(document, Constants._TAG_X509SUBJECTNAME, "http://www.w3.org/2000/09/xmldsig#", str2);
        elementCreateElement.appendChild(document.createTextNode(str));
        node.appendChild(elementCreateElement);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private ByteArrayInputStream unmarshalBase64Binary(Element element) throws MarshalException {
        try {
            if (this.cf == null) {
                this.cf = CertificateFactory.getInstance(XMLX509Certificate.JCA_CERT_ID);
            }
            return new ByteArrayInputStream(Base64.decode(element));
        } catch (Base64DecodingException e) {
            throw new MarshalException("Cannot decode Base64-encoded val", e);
        } catch (CertificateException e2) {
            throw new MarshalException("Cannot create CertificateFactory", e2);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private X509CRL unmarshalX509CRL(Element element) throws MarshalException {
        try {
            return (X509CRL) this.cf.generateCRL(unmarshalBase64Binary(element));
        } catch (CRLException e) {
            throw new MarshalException("Cannot create X509CRL", e);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private X509Certificate unmarshalX509Certificate(Element element) throws MarshalException {
        try {
            return (X509Certificate) this.cf.generateCertificate(unmarshalBase64Binary(element));
        } catch (CertificateException e) {
            throw new MarshalException("Cannot create X509Certificate", e);
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof X509Data)) {
            return false;
        }
        List content = ((X509Data) obj).getContent();
        int size = this.content.size();
        if (size != content.size()) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            Object obj2 = this.content.get(i);
            Object obj3 = content.get(i);
            if (obj2 instanceof byte[]) {
                if (!(obj3 instanceof byte[]) || !Arrays.equals((byte[]) obj2, (byte[]) obj3)) {
                    return false;
                }
            } else if (!obj2.equals(obj3)) {
                return false;
            }
        }
        return true;
    }

    public List getContent() {
        return this.content;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 56;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_X509DATA, "http://www.w3.org/2000/09/xmldsig#", str);
        int size = this.content.size();
        for (int i = 0; i < size; i++) {
            Object obj = this.content.get(i);
            if (obj instanceof X509Certificate) {
                marshalCert((X509Certificate) obj, elementCreateElement, ownerDocument, str);
            } else if (obj instanceof XMLStructure) {
                if (obj instanceof X509IssuerSerial) {
                    ((DOMX509IssuerSerial) obj).marshal(elementCreateElement, str, dOMCryptoContext);
                } else {
                    DOMUtils.appendChild(elementCreateElement, ((javax.xml.crypto.dom.DOMStructure) obj).getNode());
                }
            } else if (obj instanceof byte[]) {
                marshalSKI((byte[]) obj, elementCreateElement, ownerDocument, str);
            } else if (obj instanceof String) {
                marshalSubjectName((String) obj, elementCreateElement, ownerDocument, str);
            } else if (obj instanceof X509CRL) {
                marshalCRL((X509CRL) obj, elementCreateElement, ownerDocument, str);
            }
        }
        node.appendChild(elementCreateElement);
    }
}
