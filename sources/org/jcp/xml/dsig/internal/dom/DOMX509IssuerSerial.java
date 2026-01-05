package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.math.BigInteger;
import javax.security.auth.x500.X500Principal;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.keyinfo.X509IssuerSerial;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMX509IssuerSerial extends DOMStructure implements X509IssuerSerial {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMX509IssuerSerial;
    private final String issuerName;
    private final BigInteger serialNumber;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMX509IssuerSerial == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMX509IssuerSerial = class$("org.jcp.xml.dsig.internal.dom.DOMX509IssuerSerial");
        }
        $assertionsDisabled = true;
    }

    public DOMX509IssuerSerial(String str, BigInteger bigInteger) {
        if (str == null) {
            throw new NullPointerException("issuerName cannot be null");
        }
        if (bigInteger == null) {
            throw new NullPointerException("serialNumber cannot be null");
        }
        new X500Principal(str);
        this.issuerName = str;
        this.serialNumber = bigInteger;
    }

    public DOMX509IssuerSerial(Element element) {
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        Element nextSiblingElement = DOMUtils.getNextSiblingElement(firstChildElement);
        this.issuerName = firstChildElement.getFirstChild().getNodeValue();
        this.serialNumber = new BigInteger(nextSiblingElement.getFirstChild().getNodeValue());
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof X509IssuerSerial)) {
            return false;
        }
        X509IssuerSerial x509IssuerSerial = (X509IssuerSerial) obj;
        return this.issuerName.equals(x509IssuerSerial.getIssuerName()) && this.serialNumber.equals(x509IssuerSerial.getSerialNumber());
    }

    public String getIssuerName() {
        return this.issuerName;
    }

    public BigInteger getSerialNumber() {
        return this.serialNumber;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 52;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_X509ISSUERSERIAL, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement2 = DOMUtils.createElement(ownerDocument, Constants._TAG_X509ISSUERNAME, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement3 = DOMUtils.createElement(ownerDocument, Constants._TAG_X509SERIALNUMBER, "http://www.w3.org/2000/09/xmldsig#", str);
        elementCreateElement2.appendChild(ownerDocument.createTextNode(this.issuerName));
        elementCreateElement3.appendChild(ownerDocument.createTextNode(this.serialNumber.toString()));
        elementCreateElement.appendChild(elementCreateElement2);
        elementCreateElement.appendChild(elementCreateElement3);
        node.appendChild(elementCreateElement);
    }
}
