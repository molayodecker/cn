package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.InvalidAlgorithmParameterException;
import java.security.spec.AlgorithmParameterSpec;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.spec.DigestMethodParameterSpec;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public abstract class DOMDigestMethod extends DOMStructure implements DigestMethod {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final String SHA384 = "http://www.w3.org/2001/04/xmldsig-more#sha384";
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMDigestMethod;
    private DigestMethodParameterSpec params;

    static final class SHA1 extends DOMDigestMethod {
        SHA1(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA1(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2000/09/xmldsig#sha1";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMDigestMethod
        String getMessageDigestAlgorithm() {
            return MessageDigestAlgorithms.SHA_1;
        }
    }

    static final class SHA256 extends DOMDigestMethod {
        SHA256(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA256(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2001/04/xmlenc#sha256";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMDigestMethod
        String getMessageDigestAlgorithm() {
            return MessageDigestAlgorithms.SHA_256;
        }
    }

    static final class SHA384 extends DOMDigestMethod {
        SHA384(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA384(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2001/04/xmldsig-more#sha384";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMDigestMethod
        String getMessageDigestAlgorithm() {
            return MessageDigestAlgorithms.SHA_384;
        }
    }

    static final class SHA512 extends DOMDigestMethod {
        SHA512(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA512(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2001/04/xmlenc#sha512";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMDigestMethod
        String getMessageDigestAlgorithm() {
            return MessageDigestAlgorithms.SHA_512;
        }
    }

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMDigestMethod == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMDigestMethod = class$("org.jcp.xml.dsig.internal.dom.DOMDigestMethod");
        }
        $assertionsDisabled = true;
    }

    DOMDigestMethod(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
        if (algorithmParameterSpec != null && !(algorithmParameterSpec instanceof DigestMethodParameterSpec)) {
            throw new InvalidAlgorithmParameterException("params must be of type DigestMethodParameterSpec");
        }
        DigestMethodParameterSpec digestMethodParameterSpec = (DigestMethodParameterSpec) algorithmParameterSpec;
        checkParams(digestMethodParameterSpec);
        this.params = digestMethodParameterSpec;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    DOMDigestMethod(Element element) throws MarshalException {
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        if (firstChildElement != null) {
            this.params = unmarshalParams(firstChildElement);
        }
        try {
            checkParams(this.params);
        } catch (InvalidAlgorithmParameterException e) {
            throw new MarshalException(e);
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    static DigestMethod unmarshal(Element element) throws MarshalException, DOMException {
        String attributeValue = DOMUtils.getAttributeValue(element, "Algorithm");
        if (attributeValue.equals("http://www.w3.org/2000/09/xmldsig#sha1")) {
            return new SHA1(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmlenc#sha256")) {
            return new SHA256(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmldsig-more#sha384")) {
            return new SHA384(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmlenc#sha512")) {
            return new SHA512(element);
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("unsupported DigestMethod algorithm: ");
        stringBuffer.append(attributeValue);
        throw new MarshalException(stringBuffer.toString());
    }

    void checkParams(DigestMethodParameterSpec digestMethodParameterSpec) throws InvalidAlgorithmParameterException {
        if (digestMethodParameterSpec == null) {
            return;
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("no parameters should be specified for the ");
        stringBuffer.append(getMessageDigestAlgorithm());
        stringBuffer.append(" DigestMethod algorithm");
        throw new InvalidAlgorithmParameterException(stringBuffer.toString());
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DigestMethod)) {
            return false;
        }
        DigestMethod digestMethod = (DigestMethod) obj;
        DigestMethodParameterSpec digestMethodParameterSpec = this.params;
        return getAlgorithm().equals(digestMethod.getAlgorithm()) && (digestMethodParameterSpec == null ? digestMethod.getParameterSpec() == null : digestMethodParameterSpec.equals(digestMethod.getParameterSpec()));
    }

    abstract String getMessageDigestAlgorithm();

    public final AlgorithmParameterSpec getParameterSpec() {
        return this.params;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 51;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(DOMUtils.getOwnerDocument(node), Constants._TAG_DIGESTMETHOD, "http://www.w3.org/2000/09/xmldsig#", str);
        DOMUtils.setAttribute(elementCreateElement, "Algorithm", getAlgorithm());
        if (this.params != null) {
            marshalParams(elementCreateElement, str);
        }
        node.appendChild(elementCreateElement);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    void marshalParams(Element element, String str) throws MarshalException {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("no parameters should be specified for the ");
        stringBuffer.append(getMessageDigestAlgorithm());
        stringBuffer.append(" DigestMethod algorithm");
        throw new MarshalException(stringBuffer.toString());
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    DigestMethodParameterSpec unmarshalParams(Element element) throws MarshalException {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("no parameters should be specified for the ");
        stringBuffer.append(getMessageDigestAlgorithm());
        stringBuffer.append(" DigestMethod algorithm");
        throw new MarshalException(stringBuffer.toString());
    }
}
