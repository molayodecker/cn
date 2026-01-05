package com.sun.org.apache.xml.internal.security.utils.resolver;

import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public abstract class ResourceResolverSpi {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$resolver$ResourceResolverSpi;
    static Logger log;
    protected Map _properties = null;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$resolver$ResourceResolverSpi;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi");
            class$com$sun$org$apache$xml$internal$security$utils$resolver$ResourceResolverSpi = clsClass$;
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

    public static String fixURI(String str) {
        char upperCase;
        String strReplace = str.replace(File.separatorChar, '/');
        if (strReplace.length() >= 4) {
            char upperCase2 = Character.toUpperCase(strReplace.charAt(0));
            if ('A' <= upperCase2 && upperCase2 <= 'Z' && strReplace.charAt(1) == ':' && strReplace.charAt(2) == '/' && strReplace.charAt(3) != '/') {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Found DOS filename: ");
                stringBuffer.append(strReplace);
                logger.log(level, stringBuffer.toString());
            }
        }
        if (strReplace.length() < 2 || strReplace.charAt(1) != ':' || 'A' > (upperCase = Character.toUpperCase(strReplace.charAt(0))) || upperCase > 'Z') {
            return strReplace;
        }
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append(MqttTopic.TOPIC_LEVEL_SEPARATOR);
        stringBuffer2.append(strReplace);
        return stringBuffer2.toString();
    }

    public void engineAddProperies(Map map) {
        if (map != null) {
            if (this._properties == null) {
                this._properties = new HashMap();
            }
            this._properties.putAll(map);
        }
    }

    public abstract boolean engineCanResolve(Attr attr, String str);

    public String engineGetProperty(String str) {
        Map map = this._properties;
        if (map == null) {
            return null;
        }
        return (String) map.get(str);
    }

    public String[] engineGetPropertyKeys() {
        return new String[0];
    }

    public boolean engineIsThreadSafe() {
        return false;
    }

    public abstract XMLSignatureInput engineResolve(Attr attr, String str) throws ResourceResolverException;

    public void engineSetProperty(String str, String str2) {
        if (this._properties == null) {
            this._properties = new HashMap();
        }
        this._properties.put(str, str2);
    }

    public boolean understandsProperty(String str) {
        String[] strArrEngineGetPropertyKeys = engineGetPropertyKeys();
        if (strArrEngineGetPropertyKeys != null) {
            for (String str2 : strArrEngineGetPropertyKeys) {
                if (str2.equals(str)) {
                    return true;
                }
            }
        }
        return false;
    }
}
