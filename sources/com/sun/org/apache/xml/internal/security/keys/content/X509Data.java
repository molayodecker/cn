package com.sun.org.apache.xml.internal.security.keys.content;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509CRL;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509Certificate;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509IssuerSerial;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509SKI;
import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509SubjectName;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.math.BigInteger;
import java.security.cert.X509Certificate;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class X509Data extends SignatureElementProxy implements KeyInfoContent {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$keys$content$X509Data;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$keys$content$X509Data;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.keys.content.X509Data");
            class$com$sun$org$apache$xml$internal$security$keys$content$X509Data = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public X509Data(Document document) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public X509Data(Element element, String str) throws XMLSecurityException {
        super(element, str);
        for (Node firstChild = this._constructionElement.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (firstChild.getNodeType() == 1) {
                return;
            }
        }
        throw new XMLSecurityException("xml.WrongContent", new Object[]{"Elements", Constants._TAG_X509DATA});
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public void add(XMLX509CRL xmlx509crl) {
        this._constructionElement.appendChild(xmlx509crl.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(XMLX509Certificate xMLX509Certificate) {
        this._constructionElement.appendChild(xMLX509Certificate.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(XMLX509IssuerSerial xMLX509IssuerSerial) {
        this._constructionElement.appendChild(xMLX509IssuerSerial.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(XMLX509SKI xmlx509ski) {
        this._constructionElement.appendChild(xmlx509ski.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void add(XMLX509SubjectName xMLX509SubjectName) {
        this._constructionElement.appendChild(xMLX509SubjectName.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void addCRL(byte[] bArr) {
        add(new XMLX509CRL(this._doc, bArr));
    }

    public void addCertificate(X509Certificate x509Certificate) throws XMLSecurityException {
        add(new XMLX509Certificate(this._doc, x509Certificate));
    }

    public void addCertificate(byte[] bArr) {
        add(new XMLX509Certificate(this._doc, bArr));
    }

    public void addIssuerSerial(String str, int i) {
        add(new XMLX509IssuerSerial(this._doc, str, i));
    }

    public void addIssuerSerial(String str, String str2) {
        add(new XMLX509IssuerSerial(this._doc, str, str2));
    }

    public void addIssuerSerial(String str, BigInteger bigInteger) {
        add(new XMLX509IssuerSerial(this._doc, str, bigInteger));
    }

    public void addSKI(X509Certificate x509Certificate) throws XMLSecurityException {
        add(new XMLX509SKI(this._doc, x509Certificate));
    }

    public void addSKI(byte[] bArr) {
        add(new XMLX509SKI(this._doc, bArr));
    }

    public void addSubjectName(String str) {
        add(new XMLX509SubjectName(this._doc, str));
    }

    public void addSubjectName(X509Certificate x509Certificate) {
        add(new XMLX509SubjectName(this._doc, x509Certificate));
    }

    public void addUnknownElement(Element element) {
        this._constructionElement.appendChild(element);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public boolean containsCRL() {
        return lengthCRL() > 0;
    }

    public boolean containsCertificate() {
        return lengthCertificate() > 0;
    }

    public boolean containsIssuerSerial() {
        return lengthIssuerSerial() > 0;
    }

    public boolean containsSKI() {
        return lengthSKI() > 0;
    }

    public boolean containsSubjectName() {
        return lengthSubjectName() > 0;
    }

    public boolean containsUnknownElement() {
        return lengthUnknownElement() > 0;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_X509DATA;
    }

    public XMLX509CRL itemCRL(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_X509CRL, i);
        if (elementSelectDsNode != null) {
            return new XMLX509CRL(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public XMLX509Certificate itemCertificate(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_X509CERTIFICATE, i);
        if (elementSelectDsNode != null) {
            return new XMLX509Certificate(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public XMLX509IssuerSerial itemIssuerSerial(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_X509ISSUERSERIAL, i);
        if (elementSelectDsNode != null) {
            return new XMLX509IssuerSerial(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public XMLX509SKI itemSKI(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_X509SKI, i);
        if (elementSelectDsNode != null) {
            return new XMLX509SKI(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public XMLX509SubjectName itemSubjectName(int i) throws XMLSecurityException {
        Element elementSelectDsNode = XMLUtils.selectDsNode(this._constructionElement.getFirstChild(), Constants._TAG_X509SUBJECTNAME, i);
        if (elementSelectDsNode != null) {
            return new XMLX509SubjectName(elementSelectDsNode, this._baseURI);
        }
        return null;
    }

    public Element itemUnknownElement(int i) {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("itemUnknownElement not implemented:");
        stringBuffer.append(i);
        logger.log(level, stringBuffer.toString());
        return null;
    }

    public int lengthCRL() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_X509CRL);
    }

    public int lengthCertificate() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_X509CERTIFICATE);
    }

    public int lengthIssuerSerial() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_X509ISSUERSERIAL);
    }

    public int lengthSKI() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_X509SKI);
    }

    public int lengthSubjectName() {
        return length("http://www.w3.org/2000/09/xmldsig#", Constants._TAG_X509SUBJECTNAME);
    }

    public int lengthUnknownElement() {
        int i = 0;
        for (Node firstChild = this._constructionElement.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (firstChild.getNodeType() == 1 && !firstChild.getNamespaceURI().equals("http://www.w3.org/2000/09/xmldsig#")) {
                i++;
            }
        }
        return i;
    }
}
