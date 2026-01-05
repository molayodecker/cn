package com.sun.org.apache.xml.internal.security.keys.content.x509;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.RFC2253Parser;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.math.BigInteger;
import java.security.cert.X509Certificate;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class XMLX509IssuerSerial extends SignatureElementProxy implements XMLX509DataContent {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$keys$content$x509$XMLX509IssuerSerial;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$keys$content$x509$XMLX509IssuerSerial;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509IssuerSerial");
            class$com$sun$org$apache$xml$internal$security$keys$content$x509$XMLX509IssuerSerial = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public XMLX509IssuerSerial(Document document, String str, int i) {
        this(document, str, new BigInteger(Integer.toString(i)));
    }

    public XMLX509IssuerSerial(Document document, String str, String str2) {
        this(document, str, new BigInteger(str2));
    }

    public XMLX509IssuerSerial(Document document, String str, BigInteger bigInteger) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        addTextElement(str, Constants._TAG_X509ISSUERNAME);
        addTextElement(bigInteger.toString(), Constants._TAG_X509SERIALNUMBER);
    }

    public XMLX509IssuerSerial(Document document, X509Certificate x509Certificate) {
        this(document, RFC2253Parser.normalize(x509Certificate.getIssuerDN().getName()), x509Certificate.getSerialNumber());
    }

    public XMLX509IssuerSerial(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public boolean equals(Object obj) {
        if (obj == null || !getClass().getName().equals(obj.getClass().getName())) {
            return false;
        }
        XMLX509IssuerSerial xMLX509IssuerSerial = (XMLX509IssuerSerial) obj;
        return getSerialNumber().equals(xMLX509IssuerSerial.getSerialNumber()) && getIssuerName().equals(xMLX509IssuerSerial.getIssuerName());
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_X509ISSUERSERIAL;
    }

    public String getIssuerName() {
        return RFC2253Parser.normalize(getTextFromChildElement(Constants._TAG_X509ISSUERNAME, "http://www.w3.org/2000/09/xmldsig#"));
    }

    public BigInteger getSerialNumber() {
        String textFromChildElement = getTextFromChildElement(Constants._TAG_X509SERIALNUMBER, "http://www.w3.org/2000/09/xmldsig#");
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("X509SerialNumber text: ");
        stringBuffer.append(textFromChildElement);
        logger.log(level, stringBuffer.toString());
        return new BigInteger(textFromChildElement);
    }

    public int getSerialNumberInteger() {
        return getSerialNumber().intValue();
    }

    public int hashCode() {
        return 82;
    }
}
