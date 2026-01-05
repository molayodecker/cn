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
public class ResolverFragment extends ResourceResolverSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverFragment;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverFragment;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.resolver.implementations.ResolverFragment");
            class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverFragment = clsClass$;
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

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineCanResolve(Attr attr, String str) {
        if (attr == null) {
            log.log(Level.FINE, "Quick fail for null uri");
            return false;
        }
        String nodeValue = attr.getNodeValue();
        if (nodeValue.equals("") || (nodeValue.charAt(0) == '#' && !(nodeValue.charAt(1) == 'x' && nodeValue.startsWith("#xpointer(")))) {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("State I can resolve reference: \"");
            stringBuffer.append(nodeValue);
            stringBuffer.append("\"");
            logger.log(level, stringBuffer.toString());
            return true;
        }
        Logger logger2 = log;
        Level level2 = Level.FINE;
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append("Do not seem to be able to resolve reference: \"");
        stringBuffer2.append(nodeValue);
        stringBuffer2.append("\"");
        logger2.log(level2, stringBuffer2.toString());
        return false;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineIsThreadSafe() {
        return true;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public XMLSignatureInput engineResolve(Attr attr, String str) throws ResourceResolverException {
        Node node;
        String nodeValue = attr.getNodeValue();
        Document ownerDocument = attr.getOwnerElement().getOwnerDocument();
        if (nodeValue.equals("")) {
            log.log(Level.FINE, "ResolverFragment with empty URI (means complete document)");
            node = ownerDocument;
        } else {
            String strSubstring = nodeValue.substring(1);
            Node elementById = IdResolver.getElementById(ownerDocument, strSubstring);
            if (elementById == null) {
                throw new ResourceResolverException("signature.Verification.MissingID", new Object[]{strSubstring}, attr, str);
            }
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Try to catch an Element with ID ");
            stringBuffer.append(strSubstring);
            stringBuffer.append(" and Element was ");
            stringBuffer.append(elementById);
            logger.log(level, stringBuffer.toString());
            node = elementById;
        }
        XMLSignatureInput xMLSignatureInput = new XMLSignatureInput(node);
        xMLSignatureInput.setExcludeComments(true);
        xMLSignatureInput.setMIMEType("text/xml");
        String nodeValue2 = attr.getNodeValue();
        if (str != null) {
            nodeValue2 = str.concat(nodeValue2);
        }
        xMLSignatureInput.setSourceURI(nodeValue2);
        return xMLSignatureInput;
    }
}
