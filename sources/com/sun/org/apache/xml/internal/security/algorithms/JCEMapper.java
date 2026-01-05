package com.sun.org.apache.xml.internal.security.algorithms;

import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class JCEMapper {
    private static Map algorithmsMap;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$algorithms$JCEMapper;
    static Logger log;
    private static String providerName;
    private static Map uriToJCEName;

    public static class Algorithm {
        String algorithmClass;
        String keyLength;
        String requiredKey;

        public Algorithm(Element element) {
            this.algorithmClass = element.getAttribute("AlgorithmClass");
            this.keyLength = element.getAttribute("KeyLength");
            this.requiredKey = element.getAttribute("RequiredKey");
        }
    }

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$algorithms$JCEMapper;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.algorithms.JCEMapper");
            class$com$sun$org$apache$xml$internal$security$algorithms$JCEMapper = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        providerName = null;
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public static String getAlgorithmClassFromURI(String str) {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Request for URI ");
        stringBuffer.append(str);
        logger.log(level, stringBuffer.toString());
        return ((Algorithm) algorithmsMap.get(str)).algorithmClass;
    }

    static Algorithm getAlgorithmMapping(String str) {
        return (Algorithm) algorithmsMap.get(str);
    }

    public static String getJCEKeyAlgorithmFromURI(String str) {
        return ((Algorithm) algorithmsMap.get(str)).requiredKey;
    }

    public static int getKeyLengthFromURI(String str) {
        return Integer.parseInt(((Algorithm) algorithmsMap.get(str)).keyLength);
    }

    public static String getProviderId() {
        return providerName;
    }

    public static void init(Element element) throws Exception {
        loadAlgorithms((Element) element.getElementsByTagName("Algorithms").item(0));
    }

    static void loadAlgorithms(Element element) {
        Element[] elementArrSelectNodes = XMLUtils.selectNodes(element.getFirstChild(), Init.CONF_NS, "Algorithm");
        uriToJCEName = new HashMap(elementArrSelectNodes.length * 2);
        algorithmsMap = new HashMap(elementArrSelectNodes.length * 2);
        for (Element element2 : elementArrSelectNodes) {
            String attribute = element2.getAttribute("URI");
            uriToJCEName.put(attribute, element2.getAttribute("JCEName"));
            algorithmsMap.put(attribute, new Algorithm(element2));
        }
    }

    public static void setProviderId(String str) {
        providerName = str;
    }

    public static String translateURItoJCEID(String str) {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Request for URI ");
        stringBuffer.append(str);
        logger.log(level, stringBuffer.toString());
        return (String) uriToJCEName.get(str);
    }
}
