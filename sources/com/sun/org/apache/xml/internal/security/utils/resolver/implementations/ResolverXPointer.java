package com.sun.org.apache.xml.internal.security.utils.resolver.implementations;

import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.IdResolver;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverException;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class ResolverXPointer extends ResourceResolverSpi {
    private static final String XP = "#xpointer(id(";
    private static final int XP_LENGTH;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverXPointer;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverXPointer;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.resolver.implementations.ResolverXPointer");
            class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverXPointer = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        XP_LENGTH = XP.length();
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private static String getXPointerId(String str) {
        if (!str.startsWith(XP) || !str.endsWith("))")) {
            return null;
        }
        String strSubstring = str.substring(XP_LENGTH, str.length() - 2);
        int length = strSubstring.length() - 1;
        if ((strSubstring.charAt(0) == '\"' && strSubstring.charAt(length) == '\"') || (strSubstring.charAt(0) == '\'' && strSubstring.charAt(length) == '\'')) {
            return strSubstring.substring(1, length);
        }
        return null;
    }

    private static boolean isXPointerId(String str) {
        if (str.startsWith(XP) && str.endsWith("))")) {
            String strSubstring = str.substring(XP_LENGTH, str.length() - 2);
            int length = strSubstring.length() - 1;
            if ((strSubstring.charAt(0) == '\"' && strSubstring.charAt(length) == '\"') || (strSubstring.charAt(0) == '\'' && strSubstring.charAt(length) == '\'')) {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Id=");
                stringBuffer.append(strSubstring.substring(1, length));
                logger.log(level, stringBuffer.toString());
                return true;
            }
        }
        return false;
    }

    private static boolean isXPointerSlash(String str) {
        return str.equals("#xpointer(/)");
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineCanResolve(Attr attr, String str) {
        if (attr == null) {
            return false;
        }
        String nodeValue = attr.getNodeValue();
        return isXPointerSlash(nodeValue) || isXPointerId(nodeValue);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineIsThreadSafe() {
        return true;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public XMLSignatureInput engineResolve(Attr attr, String str) throws ResourceResolverException {
        Document ownerDocument = attr.getOwnerElement().getOwnerDocument();
        String nodeValue = attr.getNodeValue();
        Node node = ownerDocument;
        if (!isXPointerSlash(nodeValue)) {
            if (isXPointerId(nodeValue)) {
                String xPointerId = getXPointerId(nodeValue);
                Node elementById = IdResolver.getElementById(ownerDocument, xPointerId);
                node = elementById;
                if (elementById == null) {
                    throw new ResourceResolverException("signature.Verification.MissingID", new Object[]{xPointerId}, attr, str);
                }
            } else {
                node = null;
            }
        }
        XMLSignatureInput xMLSignatureInput = new XMLSignatureInput(node);
        xMLSignatureInput.setMIMEType("text/xml");
        xMLSignatureInput.setSourceURI((str == null || str.length() <= 0) ? attr.getNodeValue() : str.concat(attr.getNodeValue()));
        return xMLSignatureInput;
    }
}
