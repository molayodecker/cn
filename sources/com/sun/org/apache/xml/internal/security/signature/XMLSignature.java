package com.sun.org.apache.xml.internal.security.signature;

import com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm;
import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.KeyInfo;
import com.sun.org.apache.xml.internal.security.keys.content.X509Data;
import com.sun.org.apache.xml.internal.security.transforms.Transforms;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.I18n;
import com.sun.org.apache.xml.internal.security.utils.IdResolver;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.SignerOutputStream;
import com.sun.org.apache.xml.internal.security.utils.UnsyncBufferedOutputStream;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolver;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi;
import java.io.IOException;
import java.security.Key;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.SecretKey;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public final class XMLSignature extends SignatureElementProxy {
    public static final String ALGO_ID_MAC_HMAC_NOT_RECOMMENDED_MD5 = "http://www.w3.org/2001/04/xmldsig-more#hmac-md5";
    public static final String ALGO_ID_MAC_HMAC_RIPEMD160 = "http://www.w3.org/2001/04/xmldsig-more#hmac-ripemd160";
    public static final String ALGO_ID_MAC_HMAC_SHA1 = "http://www.w3.org/2000/09/xmldsig#hmac-sha1";
    public static final String ALGO_ID_MAC_HMAC_SHA256 = "http://www.w3.org/2001/04/xmldsig-more#hmac-sha256";
    public static final String ALGO_ID_MAC_HMAC_SHA384 = "http://www.w3.org/2001/04/xmldsig-more#hmac-sha384";
    public static final String ALGO_ID_MAC_HMAC_SHA512 = "http://www.w3.org/2001/04/xmldsig-more#hmac-sha512";
    public static final String ALGO_ID_SIGNATURE_DSA = "http://www.w3.org/2000/09/xmldsig#dsa-sha1";
    public static final String ALGO_ID_SIGNATURE_ECDSA_SHA1 = "http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha1";
    public static final String ALGO_ID_SIGNATURE_NOT_RECOMMENDED_RSA_MD5 = "http://www.w3.org/2001/04/xmldsig-more#rsa-md5";
    public static final String ALGO_ID_SIGNATURE_RSA = "http://www.w3.org/2000/09/xmldsig#rsa-sha1";
    public static final String ALGO_ID_SIGNATURE_RSA_RIPEMD160 = "http://www.w3.org/2001/04/xmldsig-more#rsa-ripemd160";
    public static final String ALGO_ID_SIGNATURE_RSA_SHA1 = "http://www.w3.org/2000/09/xmldsig#rsa-sha1";
    public static final String ALGO_ID_SIGNATURE_RSA_SHA256 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha256";
    public static final String ALGO_ID_SIGNATURE_RSA_SHA384 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha384";
    public static final String ALGO_ID_SIGNATURE_RSA_SHA512 = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha512";
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$signature$XMLSignature;
    static Logger log;
    private boolean _followManifestsDuringValidation;
    private KeyInfo _keyInfo;
    private SignedInfo _signedInfo;
    private Element signatureValueElement;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$signature$XMLSignature;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.signature.XMLSignature");
            class$com$sun$org$apache$xml$internal$security$signature$XMLSignature = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public XMLSignature(Document document, String str, String str2) throws XMLSecurityException {
        this(document, str, str2, 0, "http://www.w3.org/TR/2001/REC-xml-c14n-20010315");
    }

    public XMLSignature(Document document, String str, String str2, int i) throws XMLSecurityException {
        this(document, str, str2, i, "http://www.w3.org/TR/2001/REC-xml-c14n-20010315");
    }

    public XMLSignature(Document document, String str, String str2, int i, String str3) throws DOMException, XMLSecurityException {
        super(document);
        this._signedInfo = null;
        this._keyInfo = null;
        this._followManifestsDuringValidation = false;
        String defaultPrefixBindings = getDefaultPrefixBindings("http://www.w3.org/2000/09/xmldsig#");
        if (defaultPrefixBindings == null) {
            this._constructionElement.setAttributeNS(Constants.NamespaceSpecNS, "xmlns", "http://www.w3.org/2000/09/xmldsig#");
        } else {
            this._constructionElement.setAttributeNS(Constants.NamespaceSpecNS, defaultPrefixBindings, "http://www.w3.org/2000/09/xmldsig#");
        }
        XMLUtils.addReturnToElement(this._constructionElement);
        this._baseURI = str;
        this._signedInfo = new SignedInfo(this._doc, str2, i, str3);
        this._constructionElement.appendChild(this._signedInfo.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
        this.signatureValueElement = XMLUtils.createElementInSignatureSpace(this._doc, Constants._TAG_SIGNATUREVALUE);
        this._constructionElement.appendChild(this.signatureValueElement);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public XMLSignature(Document document, String str, String str2, String str3) throws XMLSecurityException {
        this(document, str, str2, 0, str3);
    }

    public XMLSignature(Document document, String str, Element element, Element element2) throws DOMException, XMLSecurityException {
        super(document);
        this._signedInfo = null;
        this._keyInfo = null;
        this._followManifestsDuringValidation = false;
        String defaultPrefixBindings = getDefaultPrefixBindings("http://www.w3.org/2000/09/xmldsig#");
        if (defaultPrefixBindings == null) {
            this._constructionElement.setAttributeNS(Constants.NamespaceSpecNS, "xmlns", "http://www.w3.org/2000/09/xmldsig#");
        } else {
            this._constructionElement.setAttributeNS(Constants.NamespaceSpecNS, defaultPrefixBindings, "http://www.w3.org/2000/09/xmldsig#");
        }
        XMLUtils.addReturnToElement(this._constructionElement);
        this._baseURI = str;
        this._signedInfo = new SignedInfo(this._doc, element, element2);
        this._constructionElement.appendChild(this._signedInfo.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
        this.signatureValueElement = XMLUtils.createElementInSignatureSpace(this._doc, Constants._TAG_SIGNATUREVALUE);
        this._constructionElement.appendChild(this.signatureValueElement);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public XMLSignature(Element element, String str) throws XMLSecurityException {
        super(element, str);
        this._signedInfo = null;
        this._keyInfo = null;
        this._followManifestsDuringValidation = false;
        Element nextElement = XMLUtils.getNextElement(element.getFirstChild());
        if (nextElement == null) {
            throw new XMLSignatureException("xml.WrongContent", new Object[]{Constants._TAG_SIGNEDINFO, Constants._TAG_SIGNATURE});
        }
        this._signedInfo = new SignedInfo(nextElement, str);
        Element nextElement2 = XMLUtils.getNextElement(nextElement.getNextSibling());
        this.signatureValueElement = nextElement2;
        if (nextElement2 == null) {
            throw new XMLSignatureException("xml.WrongContent", new Object[]{Constants._TAG_SIGNATUREVALUE, Constants._TAG_SIGNATURE});
        }
        Element nextElement3 = XMLUtils.getNextElement(nextElement2.getNextSibling());
        if (nextElement3 != null && nextElement3.getNamespaceURI().equals("http://www.w3.org/2000/09/xmldsig#") && nextElement3.getLocalName().equals(Constants._TAG_KEYINFO)) {
            this._keyInfo = new KeyInfo(nextElement3, str);
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private void setSignatureValueElement(byte[] bArr) {
        while (this.signatureValueElement.hasChildNodes()) {
            Element element = this.signatureValueElement;
            element.removeChild(element.getFirstChild());
        }
        String strEncode = Base64.encode(bArr);
        if (strEncode.length() > 76 && !XMLUtils.ignoreLineBreaks()) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("\n");
            stringBuffer.append(strEncode);
            stringBuffer.append("\n");
            strEncode = stringBuffer.toString();
        }
        this.signatureValueElement.appendChild(this._doc.createTextNode(strEncode));
    }

    public void addDocument(String str) throws XMLSignatureException {
        this._signedInfo.addDocument(this._baseURI, str, null, "http://www.w3.org/2000/09/xmldsig#sha1", null, null);
    }

    public void addDocument(String str, Transforms transforms) throws XMLSignatureException {
        this._signedInfo.addDocument(this._baseURI, str, transforms, "http://www.w3.org/2000/09/xmldsig#sha1", null, null);
    }

    public void addDocument(String str, Transforms transforms, String str2) throws XMLSignatureException {
        this._signedInfo.addDocument(this._baseURI, str, transforms, str2, null, null);
    }

    public void addDocument(String str, Transforms transforms, String str2, String str3, String str4) throws XMLSignatureException {
        this._signedInfo.addDocument(this._baseURI, str, transforms, str2, str3, str4);
    }

    public void addKeyInfo(PublicKey publicKey) {
        getKeyInfo().add(publicKey);
    }

    public void addKeyInfo(X509Certificate x509Certificate) throws XMLSecurityException {
        X509Data x509Data = new X509Data(this._doc);
        x509Data.addCertificate(x509Certificate);
        getKeyInfo().add(x509Data);
    }

    public void addResourceResolver(ResourceResolver resourceResolver) {
        getSignedInfo().addResourceResolver(resourceResolver);
    }

    public void addResourceResolver(ResourceResolverSpi resourceResolverSpi) {
        getSignedInfo().addResourceResolver(resourceResolverSpi);
    }

    public void appendObject(ObjectContainer objectContainer) throws XMLSignatureException {
        this._constructionElement.appendChild(objectContainer.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public boolean checkSignatureValue(Key key) throws DOMException, IOException, XMLSignatureException {
        if (key == null) {
            throw new XMLSignatureException("empty", new Object[]{"Didn't get a key"});
        }
        try {
            SignedInfo signedInfo = getSignedInfo();
            SignatureAlgorithm signatureAlgorithm = signedInfo.getSignatureAlgorithm();
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("SignatureMethodURI = ");
            stringBuffer.append(signatureAlgorithm.getAlgorithmURI());
            logger.log(level, stringBuffer.toString());
            Logger logger2 = log;
            Level level2 = Level.FINE;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("jceSigAlgorithm    = ");
            stringBuffer2.append(signatureAlgorithm.getJCEAlgorithmString());
            logger2.log(level2, stringBuffer2.toString());
            Logger logger3 = log;
            Level level3 = Level.FINE;
            StringBuffer stringBuffer3 = new StringBuffer();
            stringBuffer3.append("jceSigProvider     = ");
            stringBuffer3.append(signatureAlgorithm.getJCEProviderName());
            logger3.log(level3, stringBuffer3.toString());
            Logger logger4 = log;
            Level level4 = Level.FINE;
            StringBuffer stringBuffer4 = new StringBuffer();
            stringBuffer4.append("PublicKey = ");
            stringBuffer4.append(key);
            logger4.log(level4, stringBuffer4.toString());
            signatureAlgorithm.initVerify(key);
            UnsyncBufferedOutputStream unsyncBufferedOutputStream = new UnsyncBufferedOutputStream(new SignerOutputStream(signatureAlgorithm));
            signedInfo.signInOctectStream(unsyncBufferedOutputStream);
            try {
                unsyncBufferedOutputStream.close();
            } catch (IOException e) {
            }
            if (signatureAlgorithm.verify(getSignatureValue())) {
                return signedInfo.verify(this._followManifestsDuringValidation);
            }
            log.log(Level.WARNING, "Signature verification failed.");
            return false;
        } catch (XMLSignatureException e2) {
            throw e2;
        } catch (XMLSecurityException e3) {
            throw new XMLSignatureException("empty", e3);
        }
    }

    public boolean checkSignatureValue(X509Certificate x509Certificate) throws XMLSignatureException {
        if (x509Certificate != null) {
            return checkSignatureValue(x509Certificate.getPublicKey());
        }
        throw new XMLSignatureException("empty", new Object[]{"Didn't get a certificate"});
    }

    public SecretKey createSecretKey(byte[] bArr) {
        return getSignedInfo().createSecretKey(bArr);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_SIGNATURE;
    }

    public String getId() {
        return this._constructionElement.getAttributeNS(null, "Id");
    }

    public KeyInfo getKeyInfo() {
        if (this._keyInfo == null) {
            KeyInfo keyInfo = new KeyInfo(this._doc);
            this._keyInfo = keyInfo;
            Element element = keyInfo.getElement();
            Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_OBJECT, 0);
            if (elementSelectDsNode != null) {
                this._constructionElement.insertBefore(element, elementSelectDsNode);
                XMLUtils.addReturnBeforeChild(this._constructionElement, elementSelectDsNode);
            } else {
                this._constructionElement.appendChild(element);
                XMLUtils.addReturnToElement(this._constructionElement);
            }
        }
        return this._keyInfo;
    }

    public ObjectContainer getObjectItem(int i) {
        try {
            return new ObjectContainer(XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_OBJECT, i), this._baseURI);
        } catch (XMLSecurityException e) {
            return null;
        }
    }

    public int getObjectLength() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_OBJECT);
    }

    public byte[] getSignatureValue() throws XMLSignatureException {
        try {
            return Base64.decode(this.signatureValueElement);
        } catch (Base64DecodingException e) {
            throw new XMLSignatureException("empty", e);
        }
    }

    public SignedInfo getSignedInfo() {
        return this._signedInfo;
    }

    public void setFollowNestedManifests(boolean z) {
        this._followManifestsDuringValidation = z;
    }

    public void setId(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Id", str);
            IdResolver.registerElementById(this._constructionElement, str);
        }
    }

    public void sign(Key key) throws DOMException, IOException, XMLSignatureException {
        if (key instanceof PublicKey) {
            throw new IllegalArgumentException(I18n.translate("algorithms.operationOnlyVerification"));
        }
        try {
            SignedInfo signedInfo = getSignedInfo();
            SignatureAlgorithm signatureAlgorithm = signedInfo.getSignatureAlgorithm();
            signatureAlgorithm.initSign(key);
            signedInfo.generateDigestValues();
            UnsyncBufferedOutputStream unsyncBufferedOutputStream = new UnsyncBufferedOutputStream(new SignerOutputStream(signatureAlgorithm));
            try {
                unsyncBufferedOutputStream.close();
            } catch (IOException e) {
            }
            signedInfo.signInOctectStream(unsyncBufferedOutputStream);
            setSignatureValueElement(signatureAlgorithm.sign());
        } catch (CanonicalizationException e2) {
            throw new XMLSignatureException("empty", e2);
        } catch (InvalidCanonicalizerException e3) {
            throw new XMLSignatureException("empty", e3);
        } catch (XMLSignatureException e4) {
            throw e4;
        } catch (XMLSecurityException e5) {
            throw new XMLSignatureException("empty", e5);
        }
    }
}
