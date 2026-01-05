package com.sun.org.apache.xml.internal.security.algorithms.implementations;

import com.sun.org.apache.xml.internal.security.algorithms.JCEMapper;
import com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi;
import com.sun.org.apache.xml.internal.security.signature.XMLSignature;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.logging.Level;
import java.util.logging.Logger;

/* loaded from: classes2.dex */
public abstract class SignatureBaseRSA extends SignatureAlgorithmSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$algorithms$implementations$SignatureBaseRSA;
    static /* synthetic */ Class class$java$security$PrivateKey;
    static /* synthetic */ Class class$java$security$PublicKey;
    static Logger log;
    private Signature _signatureAlgorithm;

    public static class SignatureRSAMD5 extends SignatureBaseRSA {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureBaseRSA, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_SIGNATURE_NOT_RECOMMENDED_RSA_MD5;
        }
    }

    public static class SignatureRSARIPEMD160 extends SignatureBaseRSA {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureBaseRSA, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_SIGNATURE_RSA_RIPEMD160;
        }
    }

    public static class SignatureRSASHA1 extends SignatureBaseRSA {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureBaseRSA, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return "http://www.w3.org/2000/09/xmldsig#rsa-sha1";
        }
    }

    public static class SignatureRSASHA256 extends SignatureBaseRSA {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureBaseRSA, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_SIGNATURE_RSA_SHA256;
        }
    }

    public static class SignatureRSASHA384 extends SignatureBaseRSA {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureBaseRSA, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_SIGNATURE_RSA_SHA384;
        }
    }

    public static class SignatureRSASHA512 extends SignatureBaseRSA {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureBaseRSA, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_SIGNATURE_RSA_SHA512;
        }
    }

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$algorithms$implementations$SignatureBaseRSA;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureBaseRSA");
            class$com$sun$org$apache$xml$internal$security$algorithms$implementations$SignatureBaseRSA = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public SignatureBaseRSA() throws XMLSignatureException {
        this._signatureAlgorithm = null;
        String strTranslateURItoJCEID = JCEMapper.translateURItoJCEID(engineGetURI());
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Created SignatureRSA using ");
        stringBuffer.append(strTranslateURItoJCEID);
        logger.log(level, stringBuffer.toString());
        String providerId = JCEMapper.getProviderId();
        try {
            this._signatureAlgorithm = providerId == null ? Signature.getInstance(strTranslateURItoJCEID) : Signature.getInstance(strTranslateURItoJCEID, providerId);
        } catch (NoSuchAlgorithmException e) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{strTranslateURItoJCEID, e.getLocalizedMessage()});
        } catch (NoSuchProviderException e2) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{strTranslateURItoJCEID, e2.getLocalizedMessage()});
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected String engineGetJCEAlgorithmString() {
        return this._signatureAlgorithm.getAlgorithm();
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected String engineGetJCEProviderName() {
        return this._signatureAlgorithm.getProvider().getName();
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    public abstract String engineGetURI();

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitSign(Key key) throws Throwable {
        if (key instanceof PrivateKey) {
            try {
                this._signatureAlgorithm.initSign((PrivateKey) key);
            } catch (InvalidKeyException e) {
                throw new XMLSignatureException("empty", e);
            }
        } else {
            String name = key.getClass().getName();
            Class clsClass$ = class$java$security$PrivateKey;
            if (clsClass$ == null) {
                clsClass$ = class$("java.security.PrivateKey");
                class$java$security$PrivateKey = clsClass$;
            }
            throw new XMLSignatureException("algorithms.WrongKeyForThisOperation", new Object[]{name, clsClass$.getName()});
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitSign(Key key, SecureRandom secureRandom) throws Throwable {
        if (key instanceof PrivateKey) {
            try {
                this._signatureAlgorithm.initSign((PrivateKey) key, secureRandom);
            } catch (InvalidKeyException e) {
                throw new XMLSignatureException("empty", e);
            }
        } else {
            String name = key.getClass().getName();
            Class clsClass$ = class$java$security$PrivateKey;
            if (clsClass$ == null) {
                clsClass$ = class$("java.security.PrivateKey");
                class$java$security$PrivateKey = clsClass$;
            }
            throw new XMLSignatureException("algorithms.WrongKeyForThisOperation", new Object[]{name, clsClass$.getName()});
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitSign(Key key, AlgorithmParameterSpec algorithmParameterSpec) throws XMLSignatureException {
        throw new XMLSignatureException("algorithms.CannotUseAlgorithmParameterSpecOnRSA");
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineInitVerify(Key key) throws Throwable {
        if (!(key instanceof PublicKey)) {
            String name = key.getClass().getName();
            Class clsClass$ = class$java$security$PublicKey;
            if (clsClass$ == null) {
                clsClass$ = class$("java.security.PublicKey");
                class$java$security$PublicKey = clsClass$;
            }
            throw new XMLSignatureException("algorithms.WrongKeyForThisOperation", new Object[]{name, clsClass$.getName()});
        }
        try {
            this._signatureAlgorithm.initVerify((PublicKey) key);
        } catch (InvalidKeyException e) {
            Signature signature = this._signatureAlgorithm;
            try {
                this._signatureAlgorithm = Signature.getInstance(signature.getAlgorithm());
            } catch (Exception e2) {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Exception when reinstantiating Signature:");
                stringBuffer.append(e2);
                logger.log(level, stringBuffer.toString());
                this._signatureAlgorithm = signature;
            }
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineSetHMACOutputLength(int i) throws XMLSignatureException {
        throw new XMLSignatureException("algorithms.HMACOutputLengthOnlyForHMAC");
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineSetParameter(AlgorithmParameterSpec algorithmParameterSpec) throws XMLSignatureException, InvalidAlgorithmParameterException {
        try {
            this._signatureAlgorithm.setParameter(algorithmParameterSpec);
        } catch (InvalidAlgorithmParameterException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected byte[] engineSign() throws XMLSignatureException {
        try {
            return this._signatureAlgorithm.sign();
        } catch (SignatureException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineUpdate(byte b) throws SignatureException, XMLSignatureException {
        try {
            this._signatureAlgorithm.update(b);
        } catch (SignatureException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineUpdate(byte[] bArr) throws SignatureException, XMLSignatureException {
        try {
            this._signatureAlgorithm.update(bArr);
        } catch (SignatureException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected void engineUpdate(byte[] bArr, int i, int i2) throws SignatureException, XMLSignatureException {
        try {
            this._signatureAlgorithm.update(bArr, i, i2);
        } catch (SignatureException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
    protected boolean engineVerify(byte[] bArr) throws XMLSignatureException {
        try {
            return this._signatureAlgorithm.verify(bArr);
        } catch (SignatureException e) {
            throw new XMLSignatureException("empty", e);
        }
    }
}
