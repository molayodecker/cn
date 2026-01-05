package com.sun.org.apache.xml.internal.security.keys.keyresolver.implementations;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509SubjectName;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverException;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi;
import com.sun.org.apache.xml.internal.security.keys.storage.StorageResolver;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.SecretKey;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class X509SubjectNameResolver extends KeyResolverSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$X509SubjectNameResolver;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$X509SubjectNameResolver;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.keys.keyresolver.implementations.X509SubjectNameResolver");
            class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$X509SubjectNameResolver = clsClass$;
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
        Element[] elementArrSelectDsNodes;
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Can I resolve ");
        stringBuffer.append(element.getTagName());
        stringBuffer.append("?");
        logger.log(level, stringBuffer.toString());
        if (!XMLUtils.elementIsInSignatureSpace(element, Constants._TAG_X509DATA) || (elementArrSelectDsNodes = XMLUtils.selectDsNodes(element.getFirstChild(), Constants._TAG_X509SUBJECTNAME)) == null || elementArrSelectDsNodes.length <= 0) {
            log.log(Level.FINE, "I can't");
            return null;
        }
        try {
            if (storageResolver == null) {
                KeyResolverException keyResolverException = new KeyResolverException("KeyResolver.needStorageResolver", new Object[]{Constants._TAG_X509SUBJECTNAME});
                log.log(Level.INFO, "", (Throwable) keyResolverException);
                throw keyResolverException;
            }
            int length = elementArrSelectDsNodes.length;
            XMLX509SubjectName[] xMLX509SubjectNameArr = new XMLX509SubjectName[length];
            for (int i = 0; i < elementArrSelectDsNodes.length; i++) {
                xMLX509SubjectNameArr[i] = new XMLX509SubjectName(elementArrSelectDsNodes[i], str);
            }
            while (storageResolver.hasNext()) {
                X509Certificate next = storageResolver.next();
                XMLX509SubjectName xMLX509SubjectName = new XMLX509SubjectName(element.getOwnerDocument(), next);
                Logger logger2 = log;
                Level level2 = Level.FINE;
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append("Found Certificate SN: ");
                stringBuffer2.append(xMLX509SubjectName.getSubjectName());
                logger2.log(level2, stringBuffer2.toString());
                for (int i2 = 0; i2 < length; i2++) {
                    Logger logger3 = log;
                    Level level3 = Level.FINE;
                    StringBuffer stringBuffer3 = new StringBuffer();
                    stringBuffer3.append("Found Element SN:     ");
                    stringBuffer3.append(xMLX509SubjectNameArr[i2].getSubjectName());
                    logger3.log(level3, stringBuffer3.toString());
                    if (xMLX509SubjectName.equals(xMLX509SubjectNameArr[i2])) {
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
    }
}
