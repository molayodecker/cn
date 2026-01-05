package org.jcp.xml.dsig.internal.dom;

import co.intella.net.Constant;
import com.sun.org.apache.xml.internal.security.signature.XMLSignature;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.XMLSignContext;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLValidateContext;
import javax.xml.crypto.dsig.spec.SignatureMethodParameterSpec;
import org.jcp.xml.dsig.internal.SignerOutputStream;
import org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public abstract class DOMSignatureMethod extends DOMStructure implements SignatureMethod {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final String HMAC_SHA256 = "http://www.w3.org/2001/04/xmldsig-more#hmac-sha256";
    static final String HMAC_SHA384 = "http://www.w3.org/2001/04/xmldsig-more#hmac-sha384";
    static final String HMAC_SHA512 = "http://www.w3.org/2001/04/xmldsig-more#hmac-sha512";
    static final String RSA_SHA256 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha256";
    static final String RSA_SHA384 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha384";
    static final String RSA_SHA512 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha512";
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMSignatureMethod;
    private static Logger log;
    private SignatureMethodParameterSpec params;
    private Signature signature;

    static final class SHA1withDSA extends DOMSignatureMethod {
        SHA1withDSA(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA1withDSA(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2000/09/xmldsig#dsa-sha1";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "SHA1withDSA";
        }
    }

    static final class SHA1withRSA extends DOMSignatureMethod {
        SHA1withRSA(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA1withRSA(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2000/09/xmldsig#rsa-sha1";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "SHA1withRSA";
        }
    }

    static final class SHA256withRSA extends DOMSignatureMethod {
        SHA256withRSA(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA256withRSA(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2001/04/xmldsig-more#rsa-sha256";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return Constant.SIGN_MODE;
        }
    }

    static final class SHA384withRSA extends DOMSignatureMethod {
        SHA384withRSA(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA384withRSA(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2001/04/xmldsig-more#rsa-sha384";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "SHA384withRSA";
        }
    }

    static final class SHA512withRSA extends DOMSignatureMethod {
        SHA512withRSA(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA512withRSA(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return "http://www.w3.org/2001/04/xmldsig-more#rsa-sha512";
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "SHA512withRSA";
        }
    }

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMSignatureMethod == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMSignatureMethod = class$("org.jcp.xml.dsig.internal.dom.DOMSignatureMethod");
        }
        $assertionsDisabled = true;
        log = Logger.getLogger("org.jcp.xml.dsig.internal.dom");
    }

    DOMSignatureMethod(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
        if (algorithmParameterSpec != null && !(algorithmParameterSpec instanceof SignatureMethodParameterSpec)) {
            throw new InvalidAlgorithmParameterException("params must be of type SignatureMethodParameterSpec");
        }
        SignatureMethodParameterSpec signatureMethodParameterSpec = (SignatureMethodParameterSpec) algorithmParameterSpec;
        checkParams(signatureMethodParameterSpec);
        this.params = signatureMethodParameterSpec;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    DOMSignatureMethod(Element element) throws MarshalException {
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

    private static byte[] convertASN1toXMLDSIG(byte[] bArr) throws IOException {
        byte b = bArr[3];
        int i = b;
        while (i > 0 && bArr[(b + 4) - i] == 0) {
            i--;
        }
        byte b2 = bArr[b + 5];
        int i2 = b2;
        while (i2 > 0 && bArr[((b + 6) + b2) - i2] == 0) {
            i2--;
        }
        if (bArr[0] == 48 && bArr[1] == bArr.length - 2 && bArr[2] == 2 && i <= 20) {
            int i3 = b + 4;
            if (bArr[i3] == 2 && i2 <= 20) {
                byte[] bArr2 = new byte[40];
                System.arraycopy(bArr, i3 - i, bArr2, 20 - i, i);
                System.arraycopy(bArr, ((b + 6) + b2) - i2, bArr2, 40 - i2, i2);
                return bArr2;
            }
        }
        throw new IOException("Invalid ASN.1 format of DSA signature");
    }

    private static byte[] convertXMLDSIGtoASN1(byte[] bArr) throws IOException {
        if (bArr.length != 40) {
            throw new IOException("Invalid XMLDSIG format of DSA signature");
        }
        int i = 20;
        int i2 = 20;
        while (i2 > 0 && bArr[20 - i2] == 0) {
            i2--;
        }
        int i3 = 20 - i2;
        int i4 = bArr[i3] < 0 ? i2 + 1 : i2;
        while (i > 0 && bArr[40 - i] == 0) {
            i--;
        }
        int i5 = 40 - i;
        int i6 = bArr[i5] < 0 ? i + 1 : i;
        int i7 = i4 + 6 + i6;
        byte[] bArr2 = new byte[i7];
        bArr2[0] = 48;
        int i8 = i4 + 4;
        bArr2[1] = (byte) (i8 + i6);
        bArr2[2] = 2;
        bArr2[3] = (byte) i4;
        System.arraycopy(bArr, i3, bArr2, i8 - i2, i2);
        bArr2[i8] = 2;
        bArr2[i4 + 5] = (byte) i6;
        System.arraycopy(bArr, i5, bArr2, i7 - i, i);
        return bArr2;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    static SignatureMethod unmarshal(Element element) throws MarshalException, DOMException {
        String attributeValue = DOMUtils.getAttributeValue(element, "Algorithm");
        if (attributeValue.equals("http://www.w3.org/2000/09/xmldsig#rsa-sha1")) {
            return new SHA1withRSA(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha256")) {
            return new SHA256withRSA(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha384")) {
            return new SHA384withRSA(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha512")) {
            return new SHA512withRSA(element);
        }
        if (attributeValue.equals("http://www.w3.org/2000/09/xmldsig#dsa-sha1")) {
            return new SHA1withDSA(element);
        }
        if (attributeValue.equals(XMLSignature.ALGO_ID_MAC_HMAC_SHA1)) {
            return new DOMHMACSignatureMethod.SHA1(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha256")) {
            return new DOMHMACSignatureMethod.SHA256(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha384")) {
            return new DOMHMACSignatureMethod.SHA384(element);
        }
        if (attributeValue.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha512")) {
            return new DOMHMACSignatureMethod.SHA512(element);
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("unsupported SignatureMethod algorithm: ");
        stringBuffer.append(attributeValue);
        throw new MarshalException(stringBuffer.toString());
    }

    void checkParams(SignatureMethodParameterSpec signatureMethodParameterSpec) throws InvalidAlgorithmParameterException {
        if (signatureMethodParameterSpec == null) {
            return;
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("no parameters should be specified for the ");
        stringBuffer.append(getSignatureAlgorithm());
        stringBuffer.append(" SignatureMethod algorithm");
        throw new InvalidAlgorithmParameterException(stringBuffer.toString());
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SignatureMethod)) {
            return false;
        }
        SignatureMethod signatureMethod = (SignatureMethod) obj;
        return getAlgorithm().equals(signatureMethod.getAlgorithm()) && paramsEqual(signatureMethod.getParameterSpec());
    }

    public final AlgorithmParameterSpec getParameterSpec() {
        return this.params;
    }

    abstract String getSignatureAlgorithm();

    public int hashCode() {
        if ($assertionsDisabled) {
            return 57;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException {
        Element elementCreateElement = DOMUtils.createElement(DOMUtils.getOwnerDocument(node), Constants._TAG_SIGNATUREMETHOD, "http://www.w3.org/2000/09/xmldsig#", str);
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
        stringBuffer.append(getSignatureAlgorithm());
        stringBuffer.append(" SignatureMethod algorithm");
        throw new MarshalException(stringBuffer.toString());
    }

    boolean paramsEqual(AlgorithmParameterSpec algorithmParameterSpec) {
        return getParameterSpec() == algorithmParameterSpec;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    byte[] sign(Key key, DOMSignedInfo dOMSignedInfo, XMLSignContext xMLSignContext) throws XMLSignatureException, InvalidKeyException {
        if (key == null || dOMSignedInfo == null) {
            throw new NullPointerException();
        }
        if (!(key instanceof PrivateKey)) {
            throw new InvalidKeyException("key must be PrivateKey");
        }
        if (this.signature == null) {
            try {
                Provider provider = (Provider) xMLSignContext.getProperty("org.jcp.xml.dsig.internal.dom.SignatureProvider");
                this.signature = provider == null ? Signature.getInstance(getSignatureAlgorithm()) : Signature.getInstance(getSignatureAlgorithm(), provider);
            } catch (NoSuchAlgorithmException e) {
                throw new XMLSignatureException(e);
            }
        }
        this.signature.initSign((PrivateKey) key);
        if (log.isLoggable(Level.FINE)) {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Signature provider:");
            stringBuffer.append(this.signature.getProvider());
            logger.log(level, stringBuffer.toString());
            Logger logger2 = log;
            Level level2 = Level.FINE;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("Signing with key: ");
            stringBuffer2.append(key);
            logger2.log(level2, stringBuffer2.toString());
        }
        dOMSignedInfo.canonicalize(xMLSignContext, new SignerOutputStream(this.signature));
        try {
            return getAlgorithm().equals("http://www.w3.org/2000/09/xmldsig#dsa-sha1") ? convertASN1toXMLDSIG(this.signature.sign()) : this.signature.sign();
        } catch (IOException e2) {
            throw new XMLSignatureException(e2);
        } catch (SignatureException e3) {
            throw new XMLSignatureException(e3);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    SignatureMethodParameterSpec unmarshalParams(Element element) throws MarshalException {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("no parameters should be specified for the ");
        stringBuffer.append(getSignatureAlgorithm());
        stringBuffer.append(" SignatureMethod algorithm");
        throw new MarshalException(stringBuffer.toString());
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    boolean verify(Key key, DOMSignedInfo dOMSignedInfo, byte[] bArr, XMLValidateContext xMLValidateContext) throws SignatureException, XMLSignatureException, InvalidKeyException {
        if (key == null || dOMSignedInfo == null || bArr == null) {
            throw new NullPointerException();
        }
        if (!(key instanceof PublicKey)) {
            throw new InvalidKeyException("key must be PublicKey");
        }
        if (this.signature == null) {
            try {
                Provider provider = (Provider) xMLValidateContext.getProperty("org.jcp.xml.dsig.internal.dom.SignatureProvider");
                this.signature = provider == null ? Signature.getInstance(getSignatureAlgorithm()) : Signature.getInstance(getSignatureAlgorithm(), provider);
            } catch (NoSuchAlgorithmException e) {
                throw new XMLSignatureException(e);
            }
        }
        this.signature.initVerify((PublicKey) key);
        if (log.isLoggable(Level.FINE)) {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Signature provider:");
            stringBuffer.append(this.signature.getProvider());
            logger.log(level, stringBuffer.toString());
            Logger logger2 = log;
            Level level2 = Level.FINE;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("verifying with key: ");
            stringBuffer2.append(key);
            logger2.log(level2, stringBuffer2.toString());
        }
        dOMSignedInfo.canonicalize(xMLValidateContext, new SignerOutputStream(this.signature));
        if (!getAlgorithm().equals("http://www.w3.org/2000/09/xmldsig#dsa-sha1")) {
            return this.signature.verify(bArr);
        }
        try {
            return this.signature.verify(convertXMLDSIGtoASN1(bArr));
        } catch (IOException e2) {
            throw new XMLSignatureException(e2);
        }
    }
}
