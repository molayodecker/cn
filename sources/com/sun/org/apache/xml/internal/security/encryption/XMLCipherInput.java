package com.sun.org.apache.xml.internal.security.encryption;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.TransformationException;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolver;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverException;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public class XMLCipherInput {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$encryption$XMLCipher;
    private static Logger logger;
    private CipherData _cipherData;
    private int _mode;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$encryption$XMLCipher;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.encryption.XMLCipher");
            class$com$sun$org$apache$xml$internal$security$encryption$XMLCipher = clsClass$;
        }
        logger = Logger.getLogger(clsClass$.getName());
    }

    public XMLCipherInput(CipherData cipherData) throws XMLEncryptionException {
        this._cipherData = cipherData;
        this._mode = 2;
        if (cipherData == null) {
            throw new XMLEncryptionException("CipherData is null");
        }
    }

    public XMLCipherInput(EncryptedType encryptedType) throws XMLEncryptionException {
        CipherData cipherData = encryptedType == null ? null : encryptedType.getCipherData();
        this._cipherData = cipherData;
        this._mode = 2;
        if (cipherData == null) {
            throw new XMLEncryptionException("CipherData is null");
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private byte[] getDecryptBytes() throws XMLEncryptionException {
        StringBuffer stringBuffer;
        String str;
        if (this._cipherData.getDataType() != 2) {
            if (this._cipherData.getDataType() != 1) {
                throw new XMLEncryptionException("CipherData.getDataType() returned unexpected value");
            }
            String value = this._cipherData.getCipherValue().getValue();
            Logger logger2 = logger;
            Level level = Level.FINE;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("Encrypted octets:\n");
            stringBuffer2.append(value);
            logger2.log(level, stringBuffer2.toString());
            try {
                return Base64.decode(value);
            } catch (Base64DecodingException e) {
                throw new XMLEncryptionException("empty", e);
            }
        }
        logger.log(Level.FINE, "Found a reference type CipherData");
        CipherReference cipherReference = this._cipherData.getCipherReference();
        Attr uRIAsAttr = cipherReference.getURIAsAttr();
        try {
            XMLSignatureInput xMLSignatureInputResolve = ResourceResolver.getInstance(uRIAsAttr, null).resolve(uRIAsAttr, null);
            Logger logger3 = logger;
            Level level2 = Level.FINE;
            if (xMLSignatureInputResolve != null) {
                stringBuffer = new StringBuffer();
                str = "Managed to resolve URI \"";
            } else {
                stringBuffer = new StringBuffer();
                str = "Failed to resolve URI \"";
            }
            stringBuffer.append(str);
            stringBuffer.append(cipherReference.getURI());
            stringBuffer.append("\"");
            logger3.log(level2, stringBuffer.toString());
            Transforms transforms = cipherReference.getTransforms();
            if (transforms != null) {
                logger.log(Level.FINE, "Have transforms in cipher reference");
                try {
                    xMLSignatureInputResolve = transforms.getDSTransforms().performTransforms(xMLSignatureInputResolve);
                } catch (TransformationException e2) {
                    throw new XMLEncryptionException("empty", e2);
                }
            }
            try {
                return xMLSignatureInputResolve.getBytes();
            } catch (CanonicalizationException e3) {
                throw new XMLEncryptionException("empty", e3);
            } catch (IOException e4) {
                throw new XMLEncryptionException("empty", e4);
            }
        } catch (ResourceResolverException e5) {
            throw new XMLEncryptionException("empty", e5);
        }
    }

    public byte[] getBytes() throws XMLEncryptionException {
        if (this._mode == 2) {
            return getDecryptBytes();
        }
        return null;
    }
}
