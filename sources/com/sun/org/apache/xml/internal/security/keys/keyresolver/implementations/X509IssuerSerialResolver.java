package com.sun.org.apache.xml.internal.security.keys.keyresolver.implementations;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.content.X509Data;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509IssuerSerial;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverException;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi;
import com.sun.org.apache.xml.internal.security.keys.storage.StorageResolver;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.SecretKey;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class X509IssuerSerialResolver extends KeyResolverSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$X509IssuerSerialResolver;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$X509IssuerSerialResolver;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.keys.keyresolver.implementations.X509IssuerSerialResolver");
            class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$X509IssuerSerialResolver = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi
    public PublicKey engineLookupAndResolvePublicKey(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        X509Certificate x509CertificateEngineLookupResolveX509Certificate = engineLookupResolveX509Certificate(element, str, storageResolver);
        if (x509CertificateEngineLookupResolveX509Certificate != null) {
            return x509CertificateEngineLookupResolveX509Certificate.getPublicKey();
        }
        return null;
    }

    @Override // com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi
    public SecretKey engineLookupAndResolveSecretKey(Element element, String str, StorageResolver storageResolver) {
        return null;
    }

    @Override // com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi
    public X509Certificate engineLookupResolveX509Certificate(Element element, String str, StorageResolver storageResolver) throws KeyResolverException {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Can I resolve ");
        stringBuffer.append(element.getTagName());
        stringBuffer.append("?");
        logger.log(level, stringBuffer.toString());
        try {
            X509Data x509Data = new X509Data(element, str);
            if (!x509Data.containsIssuerSerial()) {
                return null;
            }
            try {
                if (storageResolver == null) {
                    KeyResolverException keyResolverException = new KeyResolverException("KeyResolver.needStorageResolver", new Object[]{Constants._TAG_X509ISSUERSERIAL});
                    log.log(Level.INFO, "", (Throwable) keyResolverException);
                    throw keyResolverException;
                }
                int iLengthIssuerSerial = x509Data.lengthIssuerSerial();
                while (storageResolver.hasNext()) {
                    X509Certificate next = storageResolver.next();
                    XMLX509IssuerSerial xMLX509IssuerSerial = new XMLX509IssuerSerial(element.getOwnerDocument(), next);
                    Logger logger2 = log;
                    Level level2 = Level.FINE;
                    StringBuffer stringBuffer2 = new StringBuffer();
                    stringBuffer2.append("Found Certificate Issuer: ");
                    stringBuffer2.append(xMLX509IssuerSerial.getIssuerName());
                    logger2.log(level2, stringBuffer2.toString());
                    Logger logger3 = log;
                    Level level3 = Level.FINE;
                    StringBuffer stringBuffer3 = new StringBuffer();
                    stringBuffer3.append("Found Certificate Serial: ");
                    stringBuffer3.append(xMLX509IssuerSerial.getSerialNumber().toString());
                    logger3.log(level3, stringBuffer3.toString());
                    for (int i = 0; i < iLengthIssuerSerial; i++) {
                        XMLX509IssuerSerial xMLX509IssuerSerialItemIssuerSerial = x509Data.itemIssuerSerial(i);
                        Logger logger4 = log;
                        Level level4 = Level.FINE;
                        StringBuffer stringBuffer4 = new StringBuffer();
                        stringBuffer4.append("Found Element Issuer:     ");
                        stringBuffer4.append(xMLX509IssuerSerialItemIssuerSerial.getIssuerName());
                        logger4.log(level4, stringBuffer4.toString());
                        Logger logger5 = log;
                        Level level5 = Level.FINE;
                        StringBuffer stringBuffer5 = new StringBuffer();
                        stringBuffer5.append("Found Element Serial:     ");
                        stringBuffer5.append(xMLX509IssuerSerialItemIssuerSerial.getSerialNumber().toString());
                        logger5.log(level5, stringBuffer5.toString());
                        if (xMLX509IssuerSerial.equals(xMLX509IssuerSerialItemIssuerSerial)) {
                            log.log(Level.FINE, "match !!! ");
                            return next;
                        }
                        log.log(Level.FINE, "no match...");
                    }
                }
                return null;
            } catch (XMLSecurityException e) {
                log.log(Level.FINE, "XMLSecurityException", (Throwable) e);
                throw new KeyResolverException("generic.EmptyMessage", e);
            }
        } catch (XMLSignatureException | XMLSecurityException e2) {
            log.log(Level.FINE, "I can't");
            return null;
        }
    }
}
