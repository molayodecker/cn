package com.sun.org.apache.xml.internal.security.algorithms.implementations;

import com.sun.org.apache.xml.internal.security.algorithms.JCEMapper;
import com.sun.org.apache.xml.internal.security.algorithms.MessageDigestAlgorithm;
import com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi;
import com.sun.org.apache.xml.internal.security.signature.XMLSignature;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import en.openvem.standardv2.R2;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import kotlin.jvm.internal.ByteCompanionObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Text;

/* loaded from: classes2.dex */
public abstract class IntegrityHmac extends SignatureAlgorithmSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$algorithms$implementations$IntegrityHmac$IntegrityHmacSHA1;
    static /* synthetic */ Class class$javax$crypto$SecretKey;
    static Logger log;
    int _HMACOutputLength = 0;
    private boolean _HMACOutputLengthSet = false;
    private Mac _macAlgorithm;

    public static class IntegrityHmacMD5 extends IntegrityHmac {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_MAC_HMAC_NOT_RECOMMENDED_MD5;
        }

        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac
        int getDigestLength() {
            return 128;
        }
    }

    public static class IntegrityHmacRIPEMD160 extends IntegrityHmac {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_MAC_HMAC_RIPEMD160;
        }

        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac
        int getDigestLength() {
            return R2.attr.buttonBarStyle;
        }
    }

    public static class IntegrityHmacSHA1 extends IntegrityHmac {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA1;
        }

        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac
        int getDigestLength() {
            return R2.attr.buttonBarStyle;
        }
    }

    public static class IntegrityHmacSHA256 extends IntegrityHmac {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA256;
        }

        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac
        int getDigestLength() {
            return 256;
        }
    }

    public static class IntegrityHmacSHA384 extends IntegrityHmac {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA384;
        }

        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac
        int getDigestLength() {
            return 384;
        }
    }

    public static class IntegrityHmacSHA512 extends IntegrityHmac {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_MAC_HMAC_SHA512;
        }

        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac
        int getDigestLength() {
            return 512;
        }
    }

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$algorithms$implementations$IntegrityHmac$IntegrityHmacSHA1;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac$IntegrityHmacSHA1");
            class$com$sun$org$apache$xml$internal$security$algorithms$implementations$IntegrityHmac$IntegrityHmacSHA1 = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public IntegrityHmac() throws XMLSignatureException {
        this._macAlgorithm = null;
        String strTranslateURItoJCEID = JCEMapper.translateURItoJCEID(engineGetURI());
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Created IntegrityHmacSHA1 using ");
        stringBuffer.append(strTranslateURItoJCEID);
        logger.log(level, stringBuffer.toString());
        try {
            this._macAlgorithm = Mac.getInstance(strTranslateURItoJCEID);
        } catch (NoSuchAlgorithmException e) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{strTranslateURItoJCEID, e.getLocalizedMessage()});
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private static byte[] reduceBitLength(byte[] bArr, int i) {
        int i2 = i / 8;
        int i3 = i % 8;
        byte[] bArr2 = new byte[(i3 == 0 ? 0 : 1) + i2];
        System.arraycopy(bArr, 0, bArr2, 0, i2);
        if (i3 > 0) {
            bArr2[i2] = (byte) (bArr[i2] & new byte[]{0, ByteCompanionObject.MIN_VALUE, -64, -32, -16, -8, -4, -2}[i3]);
        }
        return bArr2;
    }

    public void engineAddContextToElement(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("null element");
        }
        if (this._HMACOutputLengthSet) {
            Document ownerDocument = element.getOwnerDocument();
            Element elementCreateElementInSignatureSpace = XMLUtils.createElementInSignatureSpace(ownerDocument, Constants._TAG_HMACOUTPUTLENGTH);
            elementCreateElementInSignatureSpace.appendChild(ownerDocument.createTextNode(new Integer(this._HMACOutputLength).toString()));
            XMLUtils.addReturnToElement(element);
            element.appendChild(elementCreateElementInSignatureSpace);
            XMLUtils.addReturnToElement(element);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineGetContextFromElement(Element element) {
        super.engineGetContextFromElement(element);
        if (element == null) {
            throw new IllegalArgumentException("element null");
        }
        Text textSelectDsNodeText = XMLUtils.selectDsNodeText(element.getFirstChild(), Constants._TAG_HMACOUTPUTLENGTH, 0);
        if (textSelectDsNodeText != null) {
            this._HMACOutputLength = Integer.parseInt(textSelectDsNodeText.getData());
            this._HMACOutputLengthSet = true;
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected String engineGetJCEAlgorithmString() {
        log.log(Level.FINE, "engineGetJCEAlgorithmString()");
        return this._macAlgorithm.getAlgorithm();
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected String engineGetJCEProviderName() {
        return this._macAlgorithm.getProvider().getName();
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    public abstract String engineGetURI();

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitSign(Key key) throws Throwable {
        if (key instanceof SecretKey) {
            try {
                this._macAlgorithm.init(key);
            } catch (InvalidKeyException e) {
                throw new XMLSignatureException("empty", e);
            }
        } else {
            String name = key.getClass().getName();
            Class clsClass$ = class$javax$crypto$SecretKey;
            if (clsClass$ == null) {
                clsClass$ = class$("javax.crypto.SecretKey");
                class$javax$crypto$SecretKey = clsClass$;
            }
            throw new XMLSignatureException("algorithms.WrongKeyForThisOperation", new Object[]{name, clsClass$.getName()});
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitSign(Key key, SecureRandom secureRandom) throws XMLSignatureException {
        throw new XMLSignatureException("algorithms.CannotUseSecureRandomOnMAC");
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitSign(Key key, AlgorithmParameterSpec algorithmParameterSpec) throws Throwable {
        if (key instanceof SecretKey) {
            try {
                this._macAlgorithm.init(key, algorithmParameterSpec);
                return;
            } catch (InvalidAlgorithmParameterException e) {
                throw new XMLSignatureException("empty", e);
            } catch (InvalidKeyException e2) {
                throw new XMLSignatureException("empty", e2);
            }
        }
        String name = key.getClass().getName();
        Class clsClass$ = class$javax$crypto$SecretKey;
        if (clsClass$ == null) {
            clsClass$ = class$("javax.crypto.SecretKey");
            class$javax$crypto$SecretKey = clsClass$;
        }
        throw new XMLSignatureException("algorithms.WrongKeyForThisOperation", new Object[]{name, clsClass$.getName()});
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitVerify(Key key) throws Throwable {
        if (!(key instanceof SecretKey)) {
            String name = key.getClass().getName();
            Class clsClass$ = class$javax$crypto$SecretKey;
            if (clsClass$ == null) {
                clsClass$ = class$("javax.crypto.SecretKey");
                class$javax$crypto$SecretKey = clsClass$;
            }
            throw new XMLSignatureException("algorithms.WrongKeyForThisOperation", new Object[]{name, clsClass$.getName()});
        }
        try {
            this._macAlgorithm.init(key);
        } catch (InvalidKeyException e) {
            Mac mac = this._macAlgorithm;
            try {
                this._macAlgorithm = Mac.getInstance(mac.getAlgorithm());
            } catch (Exception e2) {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Exception when reinstantiating Mac:");
                stringBuffer.append(e2);
                logger.log(level, stringBuffer.toString());
                this._macAlgorithm = mac;
            }
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineSetHMACOutputLength(int i) {
        this._HMACOutputLength = i;
        this._HMACOutputLengthSet = true;
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineSetParameter(AlgorithmParameterSpec algorithmParameterSpec) throws XMLSignatureException {
        throw new XMLSignatureException("empty");
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected byte[] engineSign() throws XMLSignatureException {
        try {
            if (this._HMACOutputLengthSet && this._HMACOutputLength < getDigestLength()) {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("HMACOutputLength must not be less than ");
                stringBuffer.append(getDigestLength());
                logger.log(level, stringBuffer.toString());
                throw new XMLSignatureException("algorithms.HMACOutputLengthMin", new Object[]{String.valueOf(getDigestLength())});
            }
            return this._macAlgorithm.doFinal();
        } catch (IllegalStateException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineUpdate(byte b) throws IllegalStateException, XMLSignatureException {
        try {
            this._macAlgorithm.update(b);
        } catch (IllegalStateException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineUpdate(byte[] bArr) throws IllegalStateException, XMLSignatureException {
        try {
            this._macAlgorithm.update(bArr);
        } catch (IllegalStateException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineUpdate(byte[] bArr, int i, int i2) throws IllegalStateException, XMLSignatureException {
        try {
            this._macAlgorithm.update(bArr, i, i2);
        } catch (IllegalStateException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected boolean engineVerify(byte[] bArr) throws XMLSignatureException {
        try {
            if (this._HMACOutputLengthSet && this._HMACOutputLength < getDigestLength()) {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("HMACOutputLength must not be less than ");
                stringBuffer.append(getDigestLength());
                logger.log(level, stringBuffer.toString());
                throw new XMLSignatureException("algorithms.HMACOutputLengthMin", new Object[]{String.valueOf(getDigestLength())});
            }
            return MessageDigestAlgorithm.isEqual(this._macAlgorithm.doFinal(), bArr);
        } catch (IllegalStateException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    abstract int getDigestLength();

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    public void reset() {
        this._HMACOutputLength = 0;
        this._HMACOutputLengthSet = false;
        this._macAlgorithm.reset();
    }
}
