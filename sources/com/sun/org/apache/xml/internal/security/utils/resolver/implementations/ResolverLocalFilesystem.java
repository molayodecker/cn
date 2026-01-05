package com.sun.org.apache.xml.internal.security.utils.resolver.implementations;

import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverException;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi;
import com.sun.org.apache.xml.internal.utils.URI;
import java.io.FileInputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.http.message.TokenParser;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public class ResolverLocalFilesystem extends ResourceResolverSpi {
    private static int FILE_URI_LENGTH;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverLocalFilesystem;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverLocalFilesystem;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.resolver.implementations.ResolverLocalFilesystem");
            class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverLocalFilesystem = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        FILE_URI_LENGTH = "file:/".length();
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private static URI getNewURI(String str, String str2) throws URI.MalformedURIException {
        return (str2 == null || "".equals(str2)) ? new URI(str) : new URI(new URI(str2), str);
    }

    private static String translateUriToFilename(String str) {
        int iIndexOf;
        String strSubstring = str.substring(FILE_URI_LENGTH);
        if (strSubstring.indexOf("%20") > -1) {
            int i = 0;
            StringBuffer stringBuffer = new StringBuffer(strSubstring.length());
            do {
                iIndexOf = strSubstring.indexOf("%20", i);
                if (iIndexOf == -1) {
                    stringBuffer.append(strSubstring.substring(i));
                } else {
                    stringBuffer.append(strSubstring.substring(i, iIndexOf));
                    stringBuffer.append(TokenParser.SP);
                    i = iIndexOf + 3;
                }
            } while (iIndexOf != -1);
            strSubstring = stringBuffer.toString();
        }
        if (strSubstring.charAt(1) == ':') {
            return strSubstring;
        }
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append(MqttTopic.TOPIC_LEVEL_SEPARATOR);
        stringBuffer2.append(strSubstring);
        return stringBuffer2.toString();
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineCanResolve(Attr attr, String str) {
        if (attr == null) {
            return false;
        }
        String nodeValue = attr.getNodeValue();
        if (!nodeValue.equals("") && nodeValue.charAt(0) != '#' && !nodeValue.startsWith("http:")) {
            try {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("I was asked whether I can resolve ");
                stringBuffer.append(nodeValue);
                logger.log(level, stringBuffer.toString());
                if (nodeValue.startsWith("file:") || str.startsWith("file:")) {
                    Logger logger2 = log;
                    Level level2 = Level.FINE;
                    StringBuffer stringBuffer2 = new StringBuffer();
                    stringBuffer2.append("I state that I can resolve ");
                    stringBuffer2.append(nodeValue);
                    logger2.log(level2, stringBuffer2.toString());
                    return true;
                }
            } catch (Exception e) {
            }
            log.log(Level.FINE, "But I can't");
        }
        return false;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineIsThreadSafe() {
        return true;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public XMLSignatureInput engineResolve(Attr attr, String str) throws URI.MalformedURIException, ResourceResolverException {
        try {
            URI newURI = getNewURI(attr.getNodeValue(), str);
            URI uri = new URI(newURI);
            uri.setFragment((String) null);
            XMLSignatureInput xMLSignatureInput = new XMLSignatureInput(new FileInputStream(translateUriToFilename(uri.toString())));
            xMLSignatureInput.setSourceURI(newURI.toString());
            return xMLSignatureInput;
        } catch (Exception e) {
            throw new ResourceResolverException("generic.EmptyMessage", e, attr, str);
        }
    }
}
