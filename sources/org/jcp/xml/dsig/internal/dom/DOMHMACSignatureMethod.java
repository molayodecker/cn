package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.signature.XMLSignature;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import en.openvem.standardv2.R2;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dsig.XMLSignContext;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLValidateContext;
import javax.xml.crypto.dsig.spec.HMACParameterSpec;
import javax.xml.crypto.dsig.spec.SignatureMethodParameterSpec;
import org.jcp.xml.dsig.internal.MacOutputStream;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes3.dex */
public abstract class DOMHMACSignatureMethod extends DOMSignatureMethod {
    private static Logger log = Logger.getLogger("org.jcp.xml.dsig.internal.dom");
    private Mac hmac;
    private int outputLength;
    private boolean outputLengthSet;

    static final class SHA1 extends DOMHMACSignatureMethod {
        SHA1(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA1(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA1;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod
        int getDigestLength() {
            return R2.attr.buttonBarStyle;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "HmacSHA1";
        }
    }

    static final class SHA256 extends DOMHMACSignatureMethod {
        SHA256(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA256(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA256;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod
        int getDigestLength() {
            return 256;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "HmacSHA256";
        }
    }

    static final class SHA384 extends DOMHMACSignatureMethod {
        SHA384(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA384(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA384;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod
        int getDigestLength() {
            return 384;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "HmacSHA384";
        }
    }

    static final class SHA512 extends DOMHMACSignatureMethod {
        SHA512(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
            super(algorithmParameterSpec);
        }

        SHA512(Element element) throws MarshalException {
            super(element);
        }

        public String getAlgorithm() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA512;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod
        int getDigestLength() {
            return 512;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
        String getSignatureAlgorithm() {
            return "HmacSHA512";
        }
    }

    DOMHMACSignatureMethod(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidAlgorithmParameterException {
        super(algorithmParameterSpec);
    }

    DOMHMACSignatureMethod(Element element) throws MarshalException {
        super(element);
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
    void checkParams(SignatureMethodParameterSpec signatureMethodParameterSpec) throws InvalidAlgorithmParameterException {
        if (signatureMethodParameterSpec != null) {
            if (!(signatureMethodParameterSpec instanceof HMACParameterSpec)) {
                throw new InvalidAlgorithmParameterException("params must be of type HMACParameterSpec");
            }
            this.outputLength = ((HMACParameterSpec) signatureMethodParameterSpec).getOutputLength();
            this.outputLengthSet = true;
            if (log.isLoggable(Level.FINE)) {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Setting outputLength from HMACParameterSpec to: ");
                stringBuffer.append(this.outputLength);
                logger.log(level, stringBuffer.toString());
            }
        }
    }

    abstract int getDigestLength();

    @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
    void marshalParams(Element element, String str) throws MarshalException {
        Document ownerDocument = DOMUtils.getOwnerDocument(element);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_HMACOUTPUTLENGTH, "http://www.w3.org/2000/09/xmldsig#", str);
        elementCreateElement.appendChild(ownerDocument.createTextNode(String.valueOf(this.outputLength)));
        element.appendChild(elementCreateElement);
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
    boolean paramsEqual(AlgorithmParameterSpec algorithmParameterSpec) {
        if (getParameterSpec() == algorithmParameterSpec) {
            return true;
        }
        return (algorithmParameterSpec instanceof HMACParameterSpec) && this.outputLength == ((HMACParameterSpec) algorithmParameterSpec).getOutputLength();
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
    byte[] sign(Key key, DOMSignedInfo dOMSignedInfo, XMLSignContext xMLSignContext) throws XMLSignatureException, InvalidKeyException {
        if (key == null || dOMSignedInfo == null) {
            throw new NullPointerException();
        }
        if (!(key instanceof SecretKey)) {
            throw new InvalidKeyException("key must be SecretKey");
        }
        if (this.hmac == null) {
            try {
                this.hmac = Mac.getInstance(getSignatureAlgorithm());
            } catch (NoSuchAlgorithmException e) {
                throw new XMLSignatureException(e);
            }
        }
        if (!this.outputLengthSet || this.outputLength >= getDigestLength()) {
            this.hmac.init((SecretKey) key);
            dOMSignedInfo.canonicalize(xMLSignContext, new MacOutputStream(this.hmac));
            return this.hmac.doFinal();
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("HMACOutputLength must not be less than ");
        stringBuffer.append(getDigestLength());
        throw new XMLSignatureException(stringBuffer.toString());
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
    SignatureMethodParameterSpec unmarshalParams(Element element) throws MarshalException {
        this.outputLength = new Integer(element.getFirstChild().getNodeValue()).intValue();
        this.outputLengthSet = true;
        if (log.isLoggable(Level.FINE)) {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("unmarshalled outputLength: ");
            stringBuffer.append(this.outputLength);
            logger.log(level, stringBuffer.toString());
        }
        return new HMACParameterSpec(this.outputLength);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    @Override // org.jcp.xml.dsig.internal.dom.DOMSignatureMethod
    boolean verify(Key key, DOMSignedInfo dOMSignedInfo, byte[] bArr, XMLValidateContext xMLValidateContext) throws SignatureException, XMLSignatureException, InvalidKeyException {
        if (key == null || dOMSignedInfo == null || bArr == null) {
            throw new NullPointerException();
        }
        if (!(key instanceof SecretKey)) {
            throw new InvalidKeyException("key must be SecretKey");
        }
        if (this.hmac == null) {
            try {
                this.hmac = Mac.getInstance(getSignatureAlgorithm());
            } catch (NoSuchAlgorithmException e) {
                throw new XMLSignatureException(e);
            }
        }
        if (!this.outputLengthSet || this.outputLength >= getDigestLength()) {
            this.hmac.init((SecretKey) key);
            dOMSignedInfo.canonicalize(xMLValidateContext, new MacOutputStream(this.hmac));
            return MessageDigest.isEqual(bArr, this.hmac.doFinal());
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("HMACOutputLength must not be less than ");
        stringBuffer.append(getDigestLength());
        throw new XMLSignatureException(stringBuffer.toString());
    }
}
