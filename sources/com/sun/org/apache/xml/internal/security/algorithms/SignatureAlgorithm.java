package com.sun.org.apache.xml.internal.security.algorithms;

import com.sun.org.apache.xml.internal.security.algorithms.implementations.IntegrityHmac;
import com.sun.org.apache.xml.internal.security.exceptions.AlgorithmAlreadyRegisteredException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.Key;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class SignatureAlgorithm extends Algorithm {
    static HashMap _algorithmHash;
    static boolean _alreadyInitialized;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$algorithms$SignatureAlgorithm;
    static ThreadLocal instancesSigning;
    static ThreadLocal instancesVerify;
    static ThreadLocal keysSigning;
    static ThreadLocal keysVerify;
    static Logger log;
    protected SignatureAlgorithmSpi _signatureAlgorithm;
    private String algorithmURI;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$algorithms$SignatureAlgorithm;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm");
            class$com$sun$org$apache$xml$internal$security$algorithms$SignatureAlgorithm = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        _alreadyInitialized = false;
        _algorithmHash = null;
        instancesSigning = new ThreadLocal() { // from class: com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm.1
            @Override // java.lang.ThreadLocal
            protected Object initialValue() {
                return new HashMap();
            }
        };
        instancesVerify = new ThreadLocal() { // from class: com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm.2
            @Override // java.lang.ThreadLocal
            protected Object initialValue() {
                return new HashMap();
            }
        };
        keysSigning = new ThreadLocal() { // from class: com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm.3
            @Override // java.lang.ThreadLocal
            protected Object initialValue() {
                return new HashMap();
            }
        };
        keysVerify = new ThreadLocal() { // from class: com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm.4
            @Override // java.lang.ThreadLocal
            protected Object initialValue() {
                return new HashMap();
            }
        };
    }

    public SignatureAlgorithm(Document document, String str) throws XMLSecurityException {
        super(document, str);
        this._signatureAlgorithm = null;
        this.algorithmURI = str;
    }

    public SignatureAlgorithm(Document document, String str, int i) throws XMLSecurityException {
        this(document, str);
        this.algorithmURI = str;
        initializeAlgorithm(true);
        this._signatureAlgorithm.engineSetHMACOutputLength(i);
        ((IntegrityHmac) this._signatureAlgorithm).engineAddContextToElement(this._constructionElement);
    }

    public SignatureAlgorithm(Element element, String str) throws XMLSecurityException {
        super(element, str);
        this._signatureAlgorithm = null;
        this.algorithmURI = getURI();
    }

    private static SignatureAlgorithmSpi buildSigner(String str, SignatureAlgorithmSpi signatureAlgorithmSpi) throws XMLSignatureException {
        try {
            Class implementingClass = getImplementingClass(str);
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Create URI \"");
            stringBuffer.append(str);
            stringBuffer.append("\" class \"");
            stringBuffer.append(implementingClass);
            stringBuffer.append("\"");
            logger.log(level, stringBuffer.toString());
            return (SignatureAlgorithmSpi) implementingClass.newInstance();
        } catch (IllegalAccessException e) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{str, e.getMessage()}, e);
        } catch (InstantiationException e2) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{str, e2.getMessage()}, e2);
        } catch (NullPointerException e3) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{str, e3.getMessage()}, e3);
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private static Class getImplementingClass(String str) {
        HashMap map = _algorithmHash;
        if (map == null) {
            return null;
        }
        return (Class) map.get(str);
    }

    private static SignatureAlgorithmSpi getInstanceForSigning(String str) throws XMLSignatureException {
        SignatureAlgorithmSpi signatureAlgorithmSpi = (SignatureAlgorithmSpi) ((Map) instancesSigning.get()).get(str);
        if (signatureAlgorithmSpi != null) {
            signatureAlgorithmSpi.reset();
            return signatureAlgorithmSpi;
        }
        SignatureAlgorithmSpi signatureAlgorithmSpiBuildSigner = buildSigner(str, signatureAlgorithmSpi);
        ((Map) instancesSigning.get()).put(str, signatureAlgorithmSpiBuildSigner);
        return signatureAlgorithmSpiBuildSigner;
    }

    private static SignatureAlgorithmSpi getInstanceForVerify(String str) throws XMLSignatureException {
        SignatureAlgorithmSpi signatureAlgorithmSpi = (SignatureAlgorithmSpi) ((Map) instancesVerify.get()).get(str);
        if (signatureAlgorithmSpi != null) {
            signatureAlgorithmSpi.reset();
            return signatureAlgorithmSpi;
        }
        SignatureAlgorithmSpi signatureAlgorithmSpiBuildSigner = buildSigner(str, signatureAlgorithmSpi);
        ((Map) instancesVerify.get()).put(str, signatureAlgorithmSpiBuildSigner);
        return signatureAlgorithmSpiBuildSigner;
    }

    private void initializeAlgorithm(boolean z) throws XMLSignatureException {
        if (this._signatureAlgorithm != null) {
            return;
        }
        SignatureAlgorithmSpi instanceForSigning = z ? getInstanceForSigning(this.algorithmURI) : getInstanceForVerify(this.algorithmURI);
        this._signatureAlgorithm = instanceForSigning;
        instanceForSigning.engineGetContextFromElement(this._constructionElement);
    }

    public static void providerInit() throws Throwable {
        if (log == null) {
            Class clsClass$ = class$com$sun$org$apache$xml$internal$security$algorithms$SignatureAlgorithm;
            if (clsClass$ == null) {
                clsClass$ = class$("com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm");
                class$com$sun$org$apache$xml$internal$security$algorithms$SignatureAlgorithm = clsClass$;
            }
            log = Logger.getLogger(clsClass$.getName());
        }
        log.log(Level.FINE, "Init() called");
        if (_alreadyInitialized) {
            return;
        }
        _algorithmHash = new HashMap(10);
        _alreadyInitialized = true;
    }

    public static void register(String str, String str2) throws AlgorithmAlreadyRegisteredException, XMLSignatureException {
        String name;
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Try to register ");
        stringBuffer.append(str);
        stringBuffer.append(" ");
        stringBuffer.append(str2);
        logger.log(level, stringBuffer.toString());
        Class implementingClass = getImplementingClass(str);
        if (implementingClass != null && (name = implementingClass.getName()) != null && name.length() != 0) {
            throw new AlgorithmAlreadyRegisteredException("algorithm.alreadyRegistered", new Object[]{str, name});
        }
        try {
            _algorithmHash.put(str, Class.forName(str2));
        } catch (ClassNotFoundException e) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{str, e.getMessage()}, e);
        } catch (NullPointerException e2) {
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", new Object[]{str, e2.getMessage()}, e2);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_SIGNATUREMETHOD;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy, com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseNamespace() {
        return "http://www.w3.org/2000/09/xmldsig#";
    }

    public String getJCEAlgorithmString() {
        try {
            return getInstanceForVerify(this.algorithmURI).engineGetJCEAlgorithmString();
        } catch (XMLSignatureException e) {
            return null;
        }
    }

    public String getJCEProviderName() {
        try {
            return getInstanceForVerify(this.algorithmURI).engineGetJCEProviderName();
        } catch (XMLSignatureException e) {
            return null;
        }
    }

    public final String getURI() {
        return this._constructionElement.getAttributeNS(null, "Algorithm");
    }

    public void initSign(Key key) throws XMLSignatureException {
        initializeAlgorithm(true);
        Map map = (Map) keysSigning.get();
        if (map.get(this.algorithmURI) == key) {
            return;
        }
        map.put(this.algorithmURI, key);
        this._signatureAlgorithm.engineInitSign(key);
    }

    public void initSign(Key key, SecureRandom secureRandom) throws XMLSignatureException {
        initializeAlgorithm(true);
        this._signatureAlgorithm.engineInitSign(key, secureRandom);
    }

    public void initSign(Key key, AlgorithmParameterSpec algorithmParameterSpec) throws XMLSignatureException {
        initializeAlgorithm(true);
        this._signatureAlgorithm.engineInitSign(key, algorithmParameterSpec);
    }

    public void initVerify(Key key) throws XMLSignatureException {
        initializeAlgorithm(false);
        Map map = (Map) keysVerify.get();
        if (map.get(this.algorithmURI) == key) {
            return;
        }
        map.put(this.algorithmURI, key);
        this._signatureAlgorithm.engineInitVerify(key);
    }

    public void setParameter(AlgorithmParameterSpec algorithmParameterSpec) throws XMLSignatureException {
        this._signatureAlgorithm.engineSetParameter(algorithmParameterSpec);
    }

    public byte[] sign() throws XMLSignatureException {
        return this._signatureAlgorithm.engineSign();
    }

    public void update(byte b) throws XMLSignatureException {
        this._signatureAlgorithm.engineUpdate(b);
    }

    public void update(byte[] bArr) throws XMLSignatureException {
        this._signatureAlgorithm.engineUpdate(bArr);
    }

    public void update(byte[] bArr, int i, int i2) throws XMLSignatureException {
        this._signatureAlgorithm.engineUpdate(bArr, i, i2);
    }

    public boolean verify(byte[] bArr) throws XMLSignatureException {
        return this._signatureAlgorithm.engineVerify(bArr);
    }
}
