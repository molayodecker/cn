package com.sun.org.apache.xml.internal.security.algorithms.implementations;

import com.sun.org.apache.xml.internal.security.algorithms.JCEMapper;
import com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi;
import com.sun.org.apache.xml.internal.security.signature.XMLSignature;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureException;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import java.io.IOException;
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
public abstract class SignatureECDSA extends SignatureAlgorithmSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$algorithms$implementations$SignatureECDSA;
    static /* synthetic */ Class class$java$security$PrivateKey;
    static /* synthetic */ Class class$java$security$PublicKey;
    static Logger log;
    private Signature _signatureAlgorithm;

    public static class SignatureECDSASHA1 extends SignatureECDSA {
        @Override // com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureECDSA, com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithmSpi
        public String engineGetURI() {
            return XMLSignature.ALGO_ID_SIGNATURE_ECDSA_SHA1;
        }
    }

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$algorithms$implementations$SignatureECDSA;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.algorithms.implementations.SignatureECDSA");
            class$com$sun$org$apache$xml$internal$security$algorithms$implementations$SignatureECDSA = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public SignatureECDSA() throws XMLSignatureException {
        this._signatureAlgorithm = null;
        String strTranslateURItoJCEID = JCEMapper.translateURItoJCEID(engineGetURI());
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Created SignatureECDSA using ");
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
        if (bArr[0] == 48 && bArr[1] == bArr.length - 2 && bArr[2] == 2 && i <= 24) {
            int i3 = b + 4;
            if (bArr[i3] == 2 && i2 <= 24) {
                byte[] bArr2 = new byte[48];
                System.arraycopy(bArr, i3 - i, bArr2, 24 - i, i);
                System.arraycopy(bArr, ((b + 6) + b2) - i2, bArr2, 48 - i2, i2);
                return bArr2;
            }
        }
        throw new IOException("Invalid ASN.1 format of ECDSA signature");
    }

    private static byte[] convertXMLDSIGtoASN1(byte[] bArr) throws IOException {
        if (bArr.length != 48) {
            throw new IOException("Invalid XMLDSIG format of ECDSA signature");
        }
        int i = 24;
        int i2 = 24;
        while (i2 > 0 && bArr[24 - i2] == 0) {
            i2--;
        }
        int i3 = 24 - i2;
        int i4 = bArr[i3] < 0 ? i2 + 1 : i2;
        while (i > 0 && bArr[48 - i] == 0) {
            i--;
        }
        int i5 = 48 - i;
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
            return convertASN1toXMLDSIG(this._signatureAlgorithm.sign());
        } catch (IOException e) {
            throw new XMLSignatureException("empty", e);
        } catch (SignatureException e2) {
            throw new XMLSignatureException("empty", e2);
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
            byte[] bArrConvertXMLDSIGtoASN1 = convertXMLDSIGtoASN1(bArr);
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Called ECDSA.verify() on ");
            stringBuffer.append(Base64.encode(bArr));
            logger.log(level, stringBuffer.toString());
            return this._signatureAlgorithm.verify(bArrConvertXMLDSIGtoASN1);
        } catch (IOException e) {
            throw new XMLSignatureException("empty", e);
        } catch (SignatureException e2) {
            throw new XMLSignatureException("empty", e2);
        }
    }
}
