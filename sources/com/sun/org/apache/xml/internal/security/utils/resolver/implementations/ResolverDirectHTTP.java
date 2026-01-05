package com.sun.org.apache.xml.internal.security.utils.resolver.implementations;

import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverException;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi;
import com.sun.org.apache.xml.internal.utils.URI;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public class ResolverDirectHTTP extends ResourceResolverSpi {
    private static final int HttpBasicPass = 5;
    private static final int HttpBasicUser = 4;
    private static final int HttpProxyHost = 0;
    private static final int HttpProxyPass = 3;
    private static final int HttpProxyPort = 1;
    private static final int HttpProxyUser = 2;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverDirectHTTP;
    static Logger log;
    private static final String[] properties;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverDirectHTTP;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.resolver.implementations.ResolverDirectHTTP");
            class$com$sun$org$apache$xml$internal$security$utils$resolver$implementations$ResolverDirectHTTP = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        properties = new String[]{"http.proxy.host", "http.proxy.port", "http.proxy.username", "http.proxy.password", "http.basic.username", "http.basic.password"};
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private URI getNewURI(String str, String str2) throws URI.MalformedURIException {
        return (str2 == null || "".equals(str2)) ? new URI(str) : new URI(new URI(str2), str);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineCanResolve(Attr attr, String str) {
        if (attr == null) {
            log.log(Level.FINE, "quick fail, uri == null");
            return false;
        }
        String nodeValue = attr.getNodeValue();
        if (nodeValue.equals("") || nodeValue.charAt(0) == '#') {
            log.log(Level.FINE, "quick fail for empty URIs and local ones");
            return false;
        }
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("I was asked whether I can resolve ");
        stringBuffer.append(nodeValue);
        logger.log(level, stringBuffer.toString());
        if (nodeValue.startsWith("http:") || (str != null && str.startsWith("http:"))) {
            Logger logger2 = log;
            Level level2 = Level.FINE;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("I state that I can resolve ");
            stringBuffer2.append(nodeValue);
            logger2.log(level2, stringBuffer2.toString());
            return true;
        }
        Logger logger3 = log;
        Level level3 = Level.FINE;
        StringBuffer stringBuffer3 = new StringBuffer();
        stringBuffer3.append("I state that I can't resolve ");
        stringBuffer3.append(nodeValue);
        logger3.log(level3, stringBuffer3.toString());
        return false;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public String[] engineGetPropertyKeys() {
        return (String[]) properties.clone();
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public boolean engineIsThreadSafe() {
        return true;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi
    public XMLSignatureInput engineResolve(Attr attr, String str) throws URI.MalformedURIException, IOException, ResourceResolverException {
        String str2;
        String str3;
        Attr attr2;
        String str4;
        String property;
        String property2;
        String property3;
        try {
            try {
                String[] strArr = properties;
                try {
                    String strEngineGetProperty = engineGetProperty(strArr[0]);
                    String strEngineGetProperty2 = engineGetProperty(strArr[1]);
                    boolean z = (strEngineGetProperty == null || strEngineGetProperty2 == null) ? false : true;
                    if (z) {
                        Logger logger = log;
                        Level level = Level.FINE;
                        StringBuffer stringBuffer = new StringBuffer();
                        stringBuffer.append("Use of HTTP proxy enabled: ");
                        stringBuffer.append(strEngineGetProperty);
                        stringBuffer.append(":");
                        stringBuffer.append(strEngineGetProperty2);
                        logger.log(level, stringBuffer.toString());
                        property = System.getProperty("http.proxySet");
                        property2 = System.getProperty("http.proxyHost");
                        property3 = System.getProperty("http.proxyPort");
                        System.setProperty("http.proxySet", ConfigData.CONFIG_TRUE);
                        System.setProperty("http.proxyHost", strEngineGetProperty);
                        System.setProperty("http.proxyPort", strEngineGetProperty2);
                    } else {
                        property = null;
                        property2 = null;
                        property3 = null;
                    }
                    boolean z2 = (property == null || property2 == null || property3 == null) ? false : true;
                    URI newURI = getNewURI(attr.getNodeValue(), str);
                    URI uri = new URI(newURI);
                    uri.setFragment((String) null);
                    URL url = new URL(uri.toString());
                    URLConnection uRLConnectionOpenConnection = url.openConnection();
                    String strEngineGetProperty3 = engineGetProperty(strArr[2]);
                    String strEngineGetProperty4 = engineGetProperty(strArr[3]);
                    if (strEngineGetProperty3 == null || strEngineGetProperty4 == null) {
                        str4 = "generic.EmptyMessage";
                    } else {
                        str4 = "generic.EmptyMessage";
                        try {
                            StringBuffer stringBuffer2 = new StringBuffer();
                            stringBuffer2.append(strEngineGetProperty3);
                            stringBuffer2.append(":");
                            stringBuffer2.append(strEngineGetProperty4);
                            uRLConnectionOpenConnection.setRequestProperty("Proxy-Authorization", Base64.encode(stringBuffer2.toString().getBytes()));
                        } catch (MalformedURLException e) {
                            e = e;
                            attr2 = attr;
                            str3 = str;
                            str2 = str4;
                            throw new ResourceResolverException(str2, e, attr2, str3);
                        } catch (IOException e2) {
                            e = e2;
                            throw new ResourceResolverException(str4, e, attr, str);
                        }
                    }
                    String headerField = uRLConnectionOpenConnection.getHeaderField("WWW-Authenticate");
                    if (headerField != null && headerField.startsWith("Basic")) {
                        String strEngineGetProperty5 = engineGetProperty(strArr[4]);
                        String strEngineGetProperty6 = engineGetProperty(strArr[5]);
                        if (strEngineGetProperty5 != null && strEngineGetProperty6 != null) {
                            uRLConnectionOpenConnection = url.openConnection();
                            StringBuffer stringBuffer3 = new StringBuffer();
                            stringBuffer3.append(strEngineGetProperty5);
                            stringBuffer3.append(":");
                            stringBuffer3.append(strEngineGetProperty6);
                            String strEncode = Base64.encode(stringBuffer3.toString().getBytes());
                            StringBuffer stringBuffer4 = new StringBuffer();
                            stringBuffer4.append("Basic ");
                            stringBuffer4.append(strEncode);
                            uRLConnectionOpenConnection.setRequestProperty("Authorization", stringBuffer4.toString());
                        }
                    }
                    String headerField2 = uRLConnectionOpenConnection.getHeaderField("Content-Type");
                    InputStream inputStream = uRLConnectionOpenConnection.getInputStream();
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[4096];
                    int i = 0;
                    while (true) {
                        int i2 = inputStream.read(bArr);
                        if (i2 < 0) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, 0, i2);
                        i += i2;
                    }
                    Logger logger2 = log;
                    Level level2 = Level.FINE;
                    StringBuffer stringBuffer5 = new StringBuffer();
                    stringBuffer5.append("Fetched ");
                    stringBuffer5.append(i);
                    stringBuffer5.append(" bytes from URI ");
                    stringBuffer5.append(newURI.toString());
                    logger2.log(level2, stringBuffer5.toString());
                    XMLSignatureInput xMLSignatureInput = new XMLSignatureInput(byteArrayOutputStream.toByteArray());
                    xMLSignatureInput.setSourceURI(newURI.toString());
                    xMLSignatureInput.setMIMEType(headerField2);
                    if (z && z2) {
                        System.setProperty("http.proxySet", property);
                        System.setProperty("http.proxyHost", property2);
                        System.setProperty("http.proxyPort", property3);
                    }
                    return xMLSignatureInput;
                } catch (MalformedURLException e3) {
                    e = e3;
                    attr2 = attr;
                    str2 = "generic.EmptyMessage";
                    str3 = str;
                }
            } catch (IOException e4) {
                e = e4;
                str4 = "generic.EmptyMessage";
            }
        } catch (MalformedURLException e5) {
            e = e5;
            str2 = "generic.EmptyMessage";
            str3 = str;
            attr2 = attr;
        }
    }
}
