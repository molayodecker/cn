package com.sun.org.apache.xml.internal.security.keys;

import com.sun.org.apache.xml.internal.security.encryption.EncryptedKey;
import com.sun.org.apache.xml.internal.security.encryption.XMLCipher;
import com.sun.org.apache.xml.internal.security.encryption.XMLEncryptionException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.content.KeyName;
import com.sun.org.apache.xml.internal.security.keys.content.KeyValue;
import com.sun.org.apache.xml.internal.security.keys.content.MgmtData;
import com.sun.org.apache.xml.internal.security.keys.content.PGPData;
import com.sun.org.apache.xml.internal.security.keys.content.RetrievalMethod;
import com.sun.org.apache.xml.internal.security.keys.content.SPKIData;
import com.sun.org.apache.xml.internal.security.keys.content.X509Data;
import com.sun.org.apache.xml.internal.security.keys.content.keyvalues.DSAKeyValue;
import com.sun.org.apache.xml.internal.security.keys.content.keyvalues.RSAKeyValue;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolver;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverException;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolverSpi;
import com.sun.org.apache.xml.internal.security.keys.storage.StorageResolver;
import com.sun.org.apache.xml.internal.security.transforms.Transforms;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.EncryptionConstants;
import com.sun.org.apache.xml.internal.security.utils.IdResolver;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.SecretKey;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes2.dex */
public class KeyInfo extends SignatureElementProxy {
    static boolean _alreadyInitialized;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$keys$KeyInfo;
    static Logger log;
    static final List nullList;
    List _internalKeyResolvers;
    List _storageResolvers;
    List encryptedKeys;
    List x509Datas;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$keys$KeyInfo;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.keys.KeyInfo");
            class$com$sun$org$apache$xml$internal$security$keys$KeyInfo = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        ArrayList arrayList = new ArrayList();
        arrayList.add(null);
        nullList = Collections.unmodifiableList(arrayList);
        _alreadyInitialized = false;
    }

    public KeyInfo(Document document) {
        super(document);
        this.x509Datas = null;
        this.encryptedKeys = null;
        this._internalKeyResolvers = null;
        this._storageResolvers = nullList;
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public KeyInfo(Element element, String str) throws XMLSecurityException {
        super(element, str);
        this.x509Datas = null;
        this.encryptedKeys = null;
        this._internalKeyResolvers = null;
        this._storageResolvers = nullList;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v1, types: [org.w3c.dom.Node] */
    private X509Certificate applyCurrentResolver(String str, int i, KeyResolverSpi keyResolverSpi) throws KeyResolverException {
        for (Element firstChild = this._constructionElement.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (firstChild.getNodeType() == 1) {
                for (int i2 = 0; i2 < i; i2++) {
                    X509Certificate x509CertificateEngineLookupResolveX509Certificate = keyResolverSpi.engineLookupResolveX509Certificate(firstChild, str, (StorageResolver) this._storageResolvers.get(i2));
                    if (x509CertificateEngineLookupResolveX509Certificate != null) {
                        return x509CertificateEngineLookupResolveX509Certificate;
                    }
                }
            }
        }
        return null;
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public static void init() throws Throwable {
        if (_alreadyInitialized) {
            return;
        }
        if (log == null) {
            Class clsClass$ = class$com$sun$org$apache$xml$internal$security$keys$KeyInfo;
            if (clsClass$ == null) {
                clsClass$ = class$("com.sun.org.apache.xml.internal.security.keys.KeyInfo");
                class$com$sun$org$apache$xml$internal$security$keys$KeyInfo = clsClass$;
            }
            Logger logger = Logger.getLogger(clsClass$.getName());
            log = logger;
            logger.log(Level.SEVERE, "Had to assign log in the init() function");
        }
        _alreadyInitialized = true;
    }

    public void add(EncryptedKey encryptedKey) throws XMLEncryptionException {
        if (this.encryptedKeys == null) {
            this.encryptedKeys = new ArrayList();
        }
        this.encryptedKeys.add(encryptedKey);
        this._constructionElement.appendChild(XMLCipher.getInstance().martial(encryptedKey));
    }

    public void add(KeyName keyName) {
        this._constructionElement.appendChild(keyName.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(KeyValue keyValue) {
        this._constructionElement.appendChild(keyValue.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(MgmtData mgmtData) {
        this._constructionElement.appendChild(mgmtData.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(PGPData pGPData) {
        this._constructionElement.appendChild(pGPData.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(RetrievalMethod retrievalMethod) {
        this._constructionElement.appendChild(retrievalMethod.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(SPKIData sPKIData) {
        this._constructionElement.appendChild(sPKIData.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(X509Data x509Data) {
        if (this.x509Datas == null) {
            this.x509Datas = new ArrayList();
        }
        this.x509Datas.add(x509Data);
        this._constructionElement.appendChild(x509Data.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(DSAKeyValue dSAKeyValue) {
        add(new KeyValue(this._doc, dSAKeyValue));
    }

    public void add(RSAKeyValue rSAKeyValue) {
        add(new KeyValue(this._doc, rSAKeyValue));
    }

    public void add(PublicKey publicKey) {
        add(new KeyValue(this._doc, publicKey));
    }

    public void addKeyName(String str) {
        add(new KeyName(this._doc, str));
    }

    public void addKeyValue(PublicKey publicKey) {
        add(new KeyValue(this._doc, publicKey));
    }

    public void addKeyValue(Element element) {
        add(new KeyValue(this._doc, element));
    }

    public void addMgmtData(String str) {
        add(new MgmtData(this._doc, str));
    }

    public void addRetrievalMethod(String str, Transforms transforms, String str2) {
        add(new RetrievalMethod(this._doc, str, transforms, str2));
    }

    public void addStorageResolver(StorageResolver storageResolver) {
        if (this._storageResolvers == nullList) {
            this._storageResolvers = new ArrayList();
        }
        this._storageResolvers.add(storageResolver);
    }

    public void addUnknownElement(Element element) {
        this._constructionElement.appendChild(element);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public boolean containsKeyName() {
        return lengthKeyName() > 0;
    }

    public boolean containsKeyValue() {
        return lengthKeyValue() > 0;
    }

    public boolean containsMgmtData() {
        return lengthMgmtData() > 0;
    }

    public boolean containsPGPData() {
        return lengthPGPData() > 0;
    }

    public boolean containsRetrievalMethod() {
        return lengthRetrievalMethod() > 0;
    }

    public boolean containsSPKIData() {
        return lengthSPKIData() > 0;
    }

    public boolean containsUnknownElement() {
        return lengthUnknownElement() > 0;
    }

    public boolean containsX509Data() {
        return lengthX509Data() > 0;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_KEYINFO;
    }

    public String getId() {
        return this._constructionElement.getAttributeNS(null, "Id");
    }

    public PublicKey getPublicKey() throws KeyResolverException {
        PublicKey publicKeyFromInternalResolvers = getPublicKeyFromInternalResolvers();
        if (publicKeyFromInternalResolvers != null) {
            log.log(Level.FINE, "I could find a key using the per-KeyInfo key resolvers");
            return publicKeyFromInternalResolvers;
        }
        log.log(Level.FINE, "I couldn't find a key using the per-KeyInfo key resolvers");
        PublicKey publicKeyFromStaticResolvers = getPublicKeyFromStaticResolvers();
        if (publicKeyFromStaticResolvers != null) {
            log.log(Level.FINE, "I could find a key using the system-wide key resolvers");
            return publicKeyFromStaticResolvers;
        }
        log.log(Level.FINE, "I couldn't find a key using the system-wide key resolvers");
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r5v2, types: [org.w3c.dom.Node] */
    PublicKey getPublicKeyFromInternalResolvers() throws KeyResolverException {
        int iLengthInternalKeyResolver = lengthInternalKeyResolver();
        int size = this._storageResolvers.size();
        for (int i = 0; i < iLengthInternalKeyResolver; i++) {
            KeyResolverSpi keyResolverSpiItemInternalKeyResolver = itemInternalKeyResolver(i);
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Try ");
            stringBuffer.append(keyResolverSpiItemInternalKeyResolver.getClass().getName());
            logger.log(level, stringBuffer.toString());
            ?? firstChild = this._constructionElement.getFirstChild();
            String baseURI = getBaseURI();
            for (Element nextSibling = firstChild; nextSibling != null; nextSibling = nextSibling.getNextSibling()) {
                if (nextSibling.getNodeType() == 1) {
                    for (int i2 = 0; i2 < size; i2++) {
                        PublicKey publicKeyEngineLookupAndResolvePublicKey = keyResolverSpiItemInternalKeyResolver.engineLookupAndResolvePublicKey(nextSibling, baseURI, (StorageResolver) this._storageResolvers.get(i2));
                        if (publicKeyEngineLookupAndResolvePublicKey != null) {
                            return publicKeyEngineLookupAndResolvePublicKey;
                        }
                    }
                }
            }
        }
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v1, types: [org.w3c.dom.Node] */
    PublicKey getPublicKeyFromStaticResolvers() throws KeyResolverException {
        int length = KeyResolver.length();
        int size = this._storageResolvers.size();
        Iterator it = KeyResolver.iterator();
        for (int i = 0; i < length; i++) {
            KeyResolverSpi keyResolverSpi = (KeyResolverSpi) it.next();
            ?? firstChild = this._constructionElement.getFirstChild();
            String baseURI = getBaseURI();
            for (Element nextSibling = firstChild; nextSibling != null; nextSibling = nextSibling.getNextSibling()) {
                if (nextSibling.getNodeType() == 1) {
                    for (int i2 = 0; i2 < size; i2++) {
                        PublicKey publicKeyEngineLookupAndResolvePublicKey = keyResolverSpi.engineLookupAndResolvePublicKey(nextSibling, baseURI, (StorageResolver) this._storageResolvers.get(i2));
                        if (publicKeyEngineLookupAndResolvePublicKey != null) {
                            KeyResolver.hit(it);
                            return publicKeyEngineLookupAndResolvePublicKey;
                        }
                    }
                }
            }
        }
        return null;
    }

    public SecretKey getSecretKey() throws KeyResolverException {
        SecretKey secretKeyFromInternalResolvers = getSecretKeyFromInternalResolvers();
        if (secretKeyFromInternalResolvers != null) {
            log.log(Level.FINE, "I could find a secret key using the per-KeyInfo key resolvers");
            return secretKeyFromInternalResolvers;
        }
        log.log(Level.FINE, "I couldn't find a secret key using the per-KeyInfo key resolvers");
        SecretKey secretKeyFromStaticResolvers = getSecretKeyFromStaticResolvers();
        if (secretKeyFromStaticResolvers != null) {
            log.log(Level.FINE, "I could find a secret key using the system-wide key resolvers");
            return secretKeyFromStaticResolvers;
        }
        log.log(Level.FINE, "I couldn't find a secret key using the system-wide key resolvers");
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v2, types: [org.w3c.dom.Node] */
    SecretKey getSecretKeyFromInternalResolvers() throws KeyResolverException {
        int size = this._storageResolvers.size();
        for (int i = 0; i < lengthInternalKeyResolver(); i++) {
            KeyResolverSpi keyResolverSpiItemInternalKeyResolver = itemInternalKeyResolver(i);
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Try ");
            stringBuffer.append(keyResolverSpiItemInternalKeyResolver.getClass().getName());
            logger.log(level, stringBuffer.toString());
            ?? firstChild = this._constructionElement.getFirstChild();
            String baseURI = getBaseURI();
            for (Element nextSibling = firstChild; nextSibling != null; nextSibling = nextSibling.getNextSibling()) {
                if (nextSibling.getNodeType() == 1) {
                    for (int i2 = 0; i2 < size; i2++) {
                        SecretKey secretKeyEngineLookupAndResolveSecretKey = keyResolverSpiItemInternalKeyResolver.engineLookupAndResolveSecretKey(nextSibling, baseURI, (StorageResolver) this._storageResolvers.get(i2));
                        if (secretKeyEngineLookupAndResolveSecretKey != null) {
                            return secretKeyEngineLookupAndResolveSecretKey;
                        }
                    }
                }
            }
        }
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v1, types: [org.w3c.dom.Node] */
    SecretKey getSecretKeyFromStaticResolvers() throws KeyResolverException {
        int length = KeyResolver.length();
        int size = this._storageResolvers.size();
        Iterator it = KeyResolver.iterator();
        for (int i = 0; i < length; i++) {
            KeyResolverSpi keyResolverSpi = (KeyResolverSpi) it.next();
            ?? firstChild = this._constructionElement.getFirstChild();
            String baseURI = getBaseURI();
            for (Element nextSibling = firstChild; nextSibling != null; nextSibling = nextSibling.getNextSibling()) {
                if (nextSibling.getNodeType() == 1) {
                    for (int i2 = 0; i2 < size; i2++) {
                        SecretKey secretKeyEngineLookupAndResolveSecretKey = keyResolverSpi.engineLookupAndResolveSecretKey(nextSibling, baseURI, (StorageResolver) this._storageResolvers.get(i2));
                        if (secretKeyEngineLookupAndResolveSecretKey != null) {
                            return secretKeyEngineLookupAndResolveSecretKey;
                        }
                    }
                }
            }
        }
        return null;
    }

    public X509Certificate getX509Certificate() throws KeyResolverException {
        X509Certificate x509CertificateFromInternalResolvers = getX509CertificateFromInternalResolvers();
        if (x509CertificateFromInternalResolvers != null) {
            log.log(Level.FINE, "I could find a X509Certificate using the per-KeyInfo key resolvers");
            return x509CertificateFromInternalResolvers;
        }
        log.log(Level.FINE, "I couldn't find a X509Certificate using the per-KeyInfo key resolvers");
        X509Certificate x509CertificateFromStaticResolvers = getX509CertificateFromStaticResolvers();
        if (x509CertificateFromStaticResolvers != null) {
            log.log(Level.FINE, "I could find a X509Certificate using the system-wide key resolvers");
            return x509CertificateFromStaticResolvers;
        }
        log.log(Level.FINE, "I couldn't find a X509Certificate using the system-wide key resolvers");
        return null;
    }

    X509Certificate getX509CertificateFromInternalResolvers() throws KeyResolverException {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Start getX509CertificateFromInternalResolvers() with ");
        stringBuffer.append(lengthInternalKeyResolver());
        stringBuffer.append(" resolvers");
        logger.log(level, stringBuffer.toString());
        String baseURI = getBaseURI();
        int size = this._storageResolvers.size();
        for (int i = 0; i < lengthInternalKeyResolver(); i++) {
            KeyResolverSpi keyResolverSpiItemInternalKeyResolver = itemInternalKeyResolver(i);
            Logger logger2 = log;
            Level level2 = Level.FINE;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("Try ");
            stringBuffer2.append(keyResolverSpiItemInternalKeyResolver.getClass().getName());
            logger2.log(level2, stringBuffer2.toString());
            X509Certificate x509CertificateApplyCurrentResolver = applyCurrentResolver(baseURI, size, keyResolverSpiItemInternalKeyResolver);
            if (x509CertificateApplyCurrentResolver != null) {
                return x509CertificateApplyCurrentResolver;
            }
        }
        return null;
    }

    X509Certificate getX509CertificateFromStaticResolvers() throws KeyResolverException {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Start getX509CertificateFromStaticResolvers() with ");
        stringBuffer.append(KeyResolver.length());
        stringBuffer.append(" resolvers");
        logger.log(level, stringBuffer.toString());
        String baseURI = getBaseURI();
        int length = KeyResolver.length();
        int size = this._storageResolvers.size();
        Iterator it = KeyResolver.iterator();
        for (int i = 0; i < length; i++) {
            X509Certificate x509CertificateApplyCurrentResolver = applyCurrentResolver(baseURI, size, (KeyResolverSpi) it.next());
            if (x509CertificateApplyCurrentResolver != null) {
                KeyResolver.hit(it);
                return x509CertificateApplyCurrentResolver;
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return this._constructionElement.getFirstChild() == null;
    }

    public EncryptedKey itemEncryptedKey(int i) throws XMLSecurityException {
        List list = this.encryptedKeys;
        if (list != null) {
            return (EncryptedKey) list.get(i);
        }
        Element elementSelectXencNode = XMLUtils.selectXencNode(this._constructionElement.getFirstChild(), EncryptionConstants._TAG_ENCRYPTEDKEY, i);
        if (elementSelectXencNode == null) {
            return null;
        }
        XMLCipher xMLCipher = XMLCipher.getInstance();
        xMLCipher.init(4, null);
        return xMLCipher.loadEncryptedKey(elementSelectXencNode);
    }

    KeyResolverSpi itemInternalKeyResolver(int i) {
        return (KeyResolverSpi) this._internalKeyResolvers.get(i);
    }

    public KeyName itemKeyName(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_KEYNAME, i);
        if (elementSelectDsNode != null) {
            return new KeyName(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public KeyValue itemKeyValue(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_KEYVALUE, i);
        if (elementSelectDsNode != null) {
            return new KeyValue(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public MgmtData itemMgmtData(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_MGMTDATA, i);
        if (elementSelectDsNode != null) {
            return new MgmtData(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public PGPData itemPGPData(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_PGPDATA, i);
        if (elementSelectDsNode != null) {
            return new PGPData(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public RetrievalMethod itemRetrievalMethod(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_RETRIEVALMETHOD, i);
        if (elementSelectDsNode != null) {
            return new RetrievalMethod(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public SPKIData itemSPKIData(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_SPKIDATA, i);
        if (elementSelectDsNode != null) {
            return new SPKIData(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public Element itemUnknownElement(int i) {
        NodeList childNodes = this._constructionElement.getChildNodes();
        int i2 = 0;
        for (int i3 = 0; i3 < childNodes.getLength(); i3++) {
            Node nodeItem = childNodes.item(i3);
            if (nodeItem.getNodeType() == 1 && nodeItem.getNamespaceURI().equals("http://www.w3.org/2000/09/xmldsig#") && (i2 = i2 + 1) == i) {
                return (Element) nodeItem;
            }
        }
        return null;
    }

    public X509Data itemX509Data(int i) throws XMLSecurityException {
        List list = this.x509Datas;
        if (list != null) {
            return (X509Data) list.get(i);
        }
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_X509DATA, i);
        if (elementSelectDsNode != null) {
            return new X509Data(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    int lengthInternalKeyResolver() {
        List list = this._internalKeyResolvers;
        if (list == null) {
            return 0;
        }
        return list.size();
    }

    public int lengthKeyName() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_KEYNAME);
    }

    public int lengthKeyValue() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_KEYVALUE);
    }

    public int lengthMgmtData() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_MGMTDATA);
    }

    public int lengthPGPData() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_PGPDATA);
    }

    public int lengthRetrievalMethod() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_RETRIEVALMETHOD);
    }

    public int lengthSPKIData() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_SPKIDATA);
    }

    public int lengthUnknownElement() {
        NodeList childNodes = this._constructionElement.getChildNodes();
        int i = 0;
        for (int i2 = 0; i2 < childNodes.getLength(); i2++) {
            Node nodeItem = childNodes.item(i2);
            if (nodeItem.getNodeType() == 1 && nodeItem.getNamespaceURI().equals("http://www.w3.org/2000/09/xmldsig#")) {
                i++;
            }
        }
        return i;
    }

    public int lengthX509Data() {
        List list = this.x509Datas;
        return list != null ? list.size() : length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_X509DATA);
    }

    public void registerInternalKeyResolver(KeyResolverSpi keyResolverSpi) {
        if (this._internalKeyResolvers == null) {
            this._internalKeyResolvers = new ArrayList();
        }
        this._internalKeyResolvers.add(keyResolverSpi);
    }

    public void setId(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Id", str);
            IdResolver.registerElementById(this._constructionElement, str);
        }
    }
}
