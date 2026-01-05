package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.IdResolver;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolver;
import javax.xml.crypto.Data;
import javax.xml.crypto.URIDereferencer;
import javax.xml.crypto.URIReference;
import javax.xml.crypto.URIReferenceException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dom.DOMURIReference;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;

/* loaded from: classes3.dex */
public class DOMURIDereferencer implements URIDereferencer {
    static final URIDereferencer INSTANCE = new DOMURIDereferencer();

    private DOMURIDereferencer() {
        Init.init();
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.URIReferenceException */
    public Data dereference(URIReference uRIReference, XMLCryptoContext xMLCryptoContext) throws URIReferenceException {
        if (uRIReference == null) {
            throw new NullPointerException("uriRef cannot be null");
        }
        if (xMLCryptoContext == null) {
            throw new NullPointerException("context cannot be null");
        }
        Attr attr = (Attr) ((DOMURIReference) uRIReference).getHere();
        String uri = uRIReference.getURI();
        DOMCryptoContext dOMCryptoContext = (DOMCryptoContext) xMLCryptoContext;
        if (uri != null && uri.length() != 0 && uri.charAt(0) == '#') {
            String strSubstring = uri.substring(1);
            if (strSubstring.startsWith("xpointer(id(")) {
                int iIndexOf = strSubstring.indexOf(39) + 1;
                strSubstring = strSubstring.substring(iIndexOf, strSubstring.indexOf(39, iIndexOf));
            }
            Element elementById = dOMCryptoContext.getElementById(strSubstring);
            if (elementById != null) {
                IdResolver.registerElementById(elementById, strSubstring);
            }
        }
        try {
            String baseURI = xMLCryptoContext.getBaseURI();
            XMLSignatureInput xMLSignatureInputResolve = ResourceResolver.getInstance(attr, baseURI).resolve(attr, baseURI);
            return xMLSignatureInputResolve.isOctetStream() ? new ApacheOctetStreamData(xMLSignatureInputResolve) : new ApacheNodeSetData(xMLSignatureInputResolve);
        } catch (Exception e) {
            throw new URIReferenceException(e);
        }
    }
}
