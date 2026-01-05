package com.sun.org.apache.xml.internal.security.keys.content.x509;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.RFC2253Parser;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import java.security.cert.X509Certificate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class XMLX509SubjectName extends SignatureElementProxy implements XMLX509DataContent {
    public XMLX509SubjectName(Document document, String str) {
        super(document);
        addText(str);
    }

    public XMLX509SubjectName(Document document, X509Certificate x509Certificate) {
        this(document, RFC2253Parser.normalize(x509Certificate.getSubjectDN().getName()));
    }

    public XMLX509SubjectName(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    public boolean equals(Object obj) {
        if (obj == null || !getClass().getName().equals(obj.getClass().getName())) {
            return false;
        }
        return getSubjectName().equals(((XMLX509SubjectName) obj).getSubjectName());
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_X509SUBJECTNAME;
    }

    public String getSubjectName() {
        return RFC2253Parser.normalize(getTextFromTextChild());
    }

    public int hashCode() {
        return 52;
    }
}
