package org.jcp.xml.dsig.internal.dom;

import co.intella.net.Constant;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.KeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.interfaces.DSAParams;
import java.security.interfaces.DSAPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.DSAPublicKeySpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.security.spec.RSAPublicKeySpec;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.keyinfo.KeyValue;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMKeyValue extends DOMStructure implements KeyValue {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMKeyValue;
    private KeyFactory dsakf;
    private DOMCryptoBinary exponent;
    private javax.xml.crypto.dom.DOMStructure externalPublicKey;
    private DOMCryptoBinary g;
    private DOMCryptoBinary j;
    private DOMCryptoBinary modulus;
    private DOMCryptoBinary p;
    private DOMCryptoBinary pgen;
    private PublicKey publicKey;
    private DOMCryptoBinary q;
    private KeyFactory rsakf;
    private DOMCryptoBinary seed;
    private DOMCryptoBinary y;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMKeyValue == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMKeyValue = class$("org.jcp.xml.dsig.internal.dom.DOMKeyValue");
        }
        $assertionsDisabled = true;
    }

    public DOMKeyValue(PublicKey publicKey) throws KeyException {
        if (publicKey == null) {
            throw new NullPointerException("key cannot be null");
        }
        this.publicKey = publicKey;
        if (publicKey instanceof DSAPublicKey) {
            DSAPublicKey dSAPublicKey = (DSAPublicKey) publicKey;
            DSAParams params = dSAPublicKey.getParams();
            this.p = new DOMCryptoBinary(params.getP());
            this.q = new DOMCryptoBinary(params.getQ());
            this.g = new DOMCryptoBinary(params.getG());
            this.y = new DOMCryptoBinary(dSAPublicKey.getY());
            return;
        }
        if (publicKey instanceof RSAPublicKey) {
            RSAPublicKey rSAPublicKey = (RSAPublicKey) publicKey;
            this.exponent = new DOMCryptoBinary(rSAPublicKey.getPublicExponent());
            this.modulus = new DOMCryptoBinary(rSAPublicKey.getModulus());
        } else {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("unsupported key algorithm: ");
            stringBuffer.append(publicKey.getAlgorithm());
            throw new KeyException(stringBuffer.toString());
        }
    }

    public DOMKeyValue(Element element) throws MarshalException {
        PublicKey publicKeyUnmarshalRSAKeyValue;
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        if (firstChildElement.getLocalName().equals(Constants._TAG_DSAKEYVALUE)) {
            publicKeyUnmarshalRSAKeyValue = unmarshalDSAKeyValue(firstChildElement);
        } else {
            if (!firstChildElement.getLocalName().equals(Constants._TAG_RSAKEYVALUE)) {
                this.publicKey = null;
                this.externalPublicKey = new javax.xml.crypto.dom.DOMStructure(firstChildElement);
                return;
            }
            publicKeyUnmarshalRSAKeyValue = unmarshalRSAKeyValue(firstChildElement);
        }
        this.publicKey = publicKeyUnmarshalRSAKeyValue;
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private PublicKey generatePublicKey(KeyFactory keyFactory, KeySpec keySpec) {
        try {
            return keyFactory.generatePublic(keySpec);
        } catch (InvalidKeySpecException e) {
            return null;
        }
    }

    private void marshalDSAPublicKey(Node node, Document document, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(document, Constants._TAG_DSAKEYVALUE, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement2 = DOMUtils.createElement(document, Constants._TAG_P, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement3 = DOMUtils.createElement(document, Constants._TAG_Q, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement4 = DOMUtils.createElement(document, Constants._TAG_G, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement5 = DOMUtils.createElement(document, Constants._TAG_Y, "http://www.w3.org/2000/09/xmldsig#", str);
        this.p.marshal(elementCreateElement2, str, dOMCryptoContext);
        this.q.marshal(elementCreateElement3, str, dOMCryptoContext);
        this.g.marshal(elementCreateElement4, str, dOMCryptoContext);
        this.y.marshal(elementCreateElement5, str, dOMCryptoContext);
        elementCreateElement.appendChild(elementCreateElement2);
        elementCreateElement.appendChild(elementCreateElement3);
        elementCreateElement.appendChild(elementCreateElement4);
        elementCreateElement.appendChild(elementCreateElement5);
        node.appendChild(elementCreateElement);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private void marshalPublicKey(Node node, Document document, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        PublicKey publicKey = this.publicKey;
        if (publicKey == null) {
            node.appendChild(this.externalPublicKey.getNode());
            return;
        }
        if (publicKey instanceof DSAPublicKey) {
            marshalDSAPublicKey(node, document, str, dOMCryptoContext);
        } else {
            if (publicKey instanceof RSAPublicKey) {
                marshalRSAPublicKey(node, document, str, dOMCryptoContext);
                return;
            }
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(this.publicKey.getAlgorithm());
            stringBuffer.append(" public key algorithm not supported");
            throw new MarshalException(stringBuffer.toString());
        }
    }

    private void marshalRSAPublicKey(Node node, Document document, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(document, Constants._TAG_RSAKEYVALUE, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement2 = DOMUtils.createElement(document, Constants._TAG_MODULUS, "http://www.w3.org/2000/09/xmldsig#", str);
        Element elementCreateElement3 = DOMUtils.createElement(document, Constants._TAG_EXPONENT, "http://www.w3.org/2000/09/xmldsig#", str);
        this.modulus.marshal(elementCreateElement2, str, dOMCryptoContext);
        this.exponent.marshal(elementCreateElement3, str, dOMCryptoContext);
        elementCreateElement.appendChild(elementCreateElement2);
        elementCreateElement.appendChild(elementCreateElement3);
        node.appendChild(elementCreateElement);
    }

    private DSAPublicKey unmarshalDSAKeyValue(Element element) throws MarshalException {
        if (this.dsakf == null) {
            try {
                this.dsakf = KeyFactory.getInstance("DSA");
            } catch (NoSuchAlgorithmException e) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("unable to create DSA KeyFactory: ");
                stringBuffer.append(e.getMessage());
                throw new RuntimeException(stringBuffer.toString());
            }
        }
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        if (firstChildElement.getLocalName().equals(Constants._TAG_P)) {
            this.p = new DOMCryptoBinary(firstChildElement.getFirstChild());
            Element nextSiblingElement = DOMUtils.getNextSiblingElement(firstChildElement);
            this.q = new DOMCryptoBinary(nextSiblingElement.getFirstChild());
            firstChildElement = DOMUtils.getNextSiblingElement(nextSiblingElement);
        }
        if (firstChildElement.getLocalName().equals(Constants._TAG_G)) {
            this.g = new DOMCryptoBinary(firstChildElement.getFirstChild());
            firstChildElement = DOMUtils.getNextSiblingElement(firstChildElement);
        }
        this.y = new DOMCryptoBinary(firstChildElement.getFirstChild());
        Element nextSiblingElement2 = DOMUtils.getNextSiblingElement(firstChildElement);
        if (nextSiblingElement2 != null && nextSiblingElement2.getLocalName().equals(Constants._TAG_J)) {
            this.j = new DOMCryptoBinary(nextSiblingElement2.getFirstChild());
            nextSiblingElement2 = DOMUtils.getNextSiblingElement(nextSiblingElement2);
        }
        if (nextSiblingElement2 != null) {
            this.seed = new DOMCryptoBinary(nextSiblingElement2.getFirstChild());
            this.pgen = new DOMCryptoBinary(DOMUtils.getNextSiblingElement(nextSiblingElement2).getFirstChild());
        }
        return (DSAPublicKey) generatePublicKey(this.dsakf, new DSAPublicKeySpec(this.y.getBigNum(), this.p.getBigNum(), this.q.getBigNum(), this.g.getBigNum()));
    }

    private RSAPublicKey unmarshalRSAKeyValue(Element element) throws MarshalException {
        if (this.rsakf == null) {
            try {
                this.rsakf = KeyFactory.getInstance(Constant.RSA);
            } catch (NoSuchAlgorithmException e) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("unable to create RSA KeyFactory: ");
                stringBuffer.append(e.getMessage());
                throw new RuntimeException(stringBuffer.toString());
            }
        }
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        this.modulus = new DOMCryptoBinary(firstChildElement.getFirstChild());
        this.exponent = new DOMCryptoBinary(DOMUtils.getNextSiblingElement(firstChildElement).getFirstChild());
        return (RSAPublicKey) generatePublicKey(this.rsakf, new RSAPublicKeySpec(this.modulus.getBigNum(), this.exponent.getBigNum()));
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof KeyValue)) {
            return false;
        }
        try {
            KeyValue keyValue = (KeyValue) obj;
            PublicKey publicKey = this.publicKey;
            if (publicKey == null) {
                if (keyValue.getPublicKey() != null) {
                    return false;
                }
            } else if (!publicKey.equals(keyValue.getPublicKey())) {
                return false;
            }
            return true;
        } catch (KeyException e) {
            return false;
        }
    }

    public PublicKey getPublicKey() throws KeyException {
        PublicKey publicKey = this.publicKey;
        if (publicKey != null) {
            return publicKey;
        }
        throw new KeyException("can't convert KeyValue to PublicKey");
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 45;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_KEYVALUE, "http://www.w3.org/2000/09/xmldsig#", str);
        marshalPublicKey(elementCreateElement, ownerDocument, str, dOMCryptoContext);
        node.appendChild(elementCreateElement);
    }
}
