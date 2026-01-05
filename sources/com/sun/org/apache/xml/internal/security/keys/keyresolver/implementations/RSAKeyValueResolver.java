package com.sun.org.apache.xml.internal.security.keys.keyresolver.implementations;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.content.keyvalues.RSAKeyValue;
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
public class RSAKeyValueResolver extends KeyResolverSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$RSAKeyValueResolver;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$RSAKeyValueResolver;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.keys.keyresolver.implementations.RSAKeyValueResolver");
            class$com$sun$org$apache$xml$internal$security$keys$keyresolver$implementations$RSAKeyValueResolver = clsClass$;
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
    public PublicKey engineLookupAndResolvePublicKey(Element element, String str, StorageResolver storageResolver) {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Can I resolve ");
        stringBuffer.append(element.getTagName());
        logger.log(level, stringBuffer.toString());
        if (element == null) {
            return null;
        }
        if (XMLUtils.elementIsInSignatureSpace(element, Constants._TAG_KEYVALUE)) {
            element = XMLUtils.selectDsNode(element.getFirstChild(), Constants._TAG_RSAKEYVALUE, 0);
        } else if (!XMLUtils.elementIsInSignatureSpace(element, Constants._TAG_RSAKEYVALUE)) {
            element = null;
        }
        if (element == null) {
            return null;
        }
        try {
            return new RSAKeyValue(element, str).getPublicKey();
        } catch (XMLSecurityException e) {
            log.log(Level.FINE, "XMLSecurityException", (Throwable) e);
            return null;
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi
    public SecretKey engineLookupAndResolveSecretKey(Element element, String str, StorageResolver storageResolver) {
        return null;
    }

    @Override // com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi
    public X509Certificate engineLookupResolveX509Certificate(Element element, String str, StorageResolver storageResolver) {
        return null;
    }
}
