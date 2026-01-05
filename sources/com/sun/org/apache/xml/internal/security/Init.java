package com.sun.org.apache.xml.internal.security;

import com.sun.org.apache.xml.internal.security.algorithms.JCEMapper;
import com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import com.sun.org.apache.xml.internal.security.keys.KeyInfo;
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolver;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.ElementProxy;
import com.sun.org.apache.xml.internal.security.utils.I18n;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolver;
import java.io.InputStream;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class Init {
    public static final String CONF_NS = "http://www.xmlsecurity.org/NS/#configuration";
    private static boolean _alreadyInitialized;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$Init;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$Init;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.Init");
            class$com$sun$org$apache$xml$internal$security$Init = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        _alreadyInitialized = false;
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public static synchronized void init() {
        long jCurrentTimeMillis;
        long jCurrentTimeMillis2;
        long jCurrentTimeMillis3;
        long jCurrentTimeMillis4;
        Document document;
        long jCurrentTimeMillis5;
        long jCurrentTimeMillis6;
        long j;
        long jCurrentTimeMillis7;
        long j2;
        long j3;
        long j4;
        Logger logger;
        Level level;
        String strTranslate;
        long j5;
        Element[] elementArr;
        if (_alreadyInitialized) {
            return;
        }
        _alreadyInitialized = true;
        try {
            jCurrentTimeMillis = System.currentTimeMillis();
            jCurrentTimeMillis2 = System.currentTimeMillis();
            jCurrentTimeMillis3 = System.currentTimeMillis();
            jCurrentTimeMillis4 = System.currentTimeMillis();
            DocumentBuilderFactory documentBuilderFactoryNewInstance = DocumentBuilderFactory.newInstance();
            documentBuilderFactoryNewInstance.setNamespaceAware(true);
            documentBuilderFactoryNewInstance.setValidating(false);
            document = documentBuilderFactoryNewInstance.newDocumentBuilder().parse((InputStream) AccessController.doPrivileged(new PrivilegedAction() { // from class: com.sun.org.apache.xml.internal.security.Init.1
                @Override // java.security.PrivilegedAction
                public Object run() {
                    String property = System.getProperty("com.sun.org.apache.xml.internal.security.resource.config");
                    Class<?> cls = getClass();
                    if (property == null) {
                        property = "resource/config.xml";
                    }
                    return cls.getResourceAsStream(property);
                }
            }));
            jCurrentTimeMillis5 = System.currentTimeMillis();
            jCurrentTimeMillis6 = System.currentTimeMillis();
        } catch (Exception e) {
            log.log(Level.SEVERE, "Bad: ", (Throwable) e);
            e.printStackTrace();
        }
        try {
            KeyInfo.init();
            long jCurrentTimeMillis8 = System.currentTimeMillis();
            Node firstChild = document.getFirstChild();
            while (firstChild != null && !"Configuration".equals(firstChild.getLocalName())) {
                firstChild = firstChild.getNextSibling();
            }
            Node firstChild2 = firstChild.getFirstChild();
            long j6 = 0;
            long jCurrentTimeMillis9 = 0;
            long jCurrentTimeMillis10 = 0;
            long jCurrentTimeMillis11 = 0;
            long jCurrentTimeMillis12 = 0;
            long jCurrentTimeMillis13 = 0;
            long jCurrentTimeMillis14 = 0;
            long jCurrentTimeMillis15 = 0;
            long jCurrentTimeMillis16 = 0;
            long j7 = 0;
            long jCurrentTimeMillis17 = 0;
            long jCurrentTimeMillis18 = 0;
            long jCurrentTimeMillis19 = 0;
            long jCurrentTimeMillis20 = 0;
            long jCurrentTimeMillis21 = 0;
            long jCurrentTimeMillis22 = 0;
            while (firstChild2 != null) {
                long j8 = jCurrentTimeMillis6;
                if (firstChild2 instanceof Element) {
                    String localName = firstChild2.getLocalName();
                    long j9 = j6;
                    if (localName.equals("ResourceBundles")) {
                        jCurrentTimeMillis9 = System.currentTimeMillis();
                        Element element = (Element) firstChild2;
                        Attr attributeNode = element.getAttributeNode("defaultLanguageCode");
                        j = jCurrentTimeMillis4;
                        Attr attributeNode2 = element.getAttributeNode("defaultCountryCode");
                        I18n.init(attributeNode == null ? null : attributeNode.getNodeValue(), attributeNode2 == null ? null : attributeNode2.getNodeValue());
                        jCurrentTimeMillis7 = System.currentTimeMillis();
                    } else {
                        j = jCurrentTimeMillis4;
                        jCurrentTimeMillis7 = j9;
                    }
                    if (localName.equals("CanonicalizationMethods")) {
                        jCurrentTimeMillis11 = System.currentTimeMillis();
                        Canonicalizer.init();
                        j3 = jCurrentTimeMillis7;
                        Element[] elementArrSelectNodes = XMLUtils.selectNodes(firstChild2.getFirstChild(), CONF_NS, Constants._TAG_CANONICALIZATIONMETHOD);
                        int i = 0;
                        while (i < elementArrSelectNodes.length) {
                            long j10 = jCurrentTimeMillis5;
                            String attributeNS = elementArrSelectNodes[i].getAttributeNS(null, "URI");
                            String attributeNS2 = elementArrSelectNodes[i].getAttributeNS(null, "JAVACLASS");
                            try {
                                Class.forName(attributeNS2);
                                Logger logger2 = log;
                                Level level2 = Level.FINE;
                                elementArr = elementArrSelectNodes;
                                try {
                                    StringBuffer stringBuffer = new StringBuffer();
                                    j5 = jCurrentTimeMillis2;
                                    try {
                                        stringBuffer.append("Canonicalizer.register(");
                                        stringBuffer.append(attributeNS);
                                        stringBuffer.append(", ");
                                        stringBuffer.append(attributeNS2);
                                        stringBuffer.append(")");
                                        logger2.log(level2, stringBuffer.toString());
                                        Canonicalizer.register(attributeNS, attributeNS2);
                                    } catch (ClassNotFoundException e2) {
                                        log.log(Level.SEVERE, I18n.translate("algorithm.classDoesNotExist", new Object[]{attributeNS, attributeNS2}));
                                        i++;
                                        elementArrSelectNodes = elementArr;
                                        jCurrentTimeMillis5 = j10;
                                        jCurrentTimeMillis2 = j5;
                                    }
                                } catch (ClassNotFoundException e3) {
                                    j5 = jCurrentTimeMillis2;
                                }
                            } catch (ClassNotFoundException e4) {
                                j5 = jCurrentTimeMillis2;
                                elementArr = elementArrSelectNodes;
                            }
                            i++;
                            elementArrSelectNodes = elementArr;
                            jCurrentTimeMillis5 = j10;
                            jCurrentTimeMillis2 = j5;
                        }
                        j2 = jCurrentTimeMillis2;
                        j4 = jCurrentTimeMillis5;
                        jCurrentTimeMillis10 = System.currentTimeMillis();
                    } else {
                        j2 = jCurrentTimeMillis2;
                        j3 = jCurrentTimeMillis7;
                        j4 = jCurrentTimeMillis5;
                    }
                    if (localName.equals("TransformAlgorithms")) {
                        jCurrentTimeMillis22 = System.currentTimeMillis();
                        Transform.init();
                        Element[] elementArrSelectNodes2 = XMLUtils.selectNodes(firstChild2.getFirstChild(), CONF_NS, "TransformAlgorithm");
                        for (int i2 = 0; i2 < elementArrSelectNodes2.length; i2++) {
                            String attributeNS3 = elementArrSelectNodes2[i2].getAttributeNS(null, "URI");
                            String attributeNS4 = elementArrSelectNodes2[i2].getAttributeNS(null, "JAVACLASS");
                            try {
                                Class.forName(attributeNS4);
                                Logger logger3 = log;
                                Level level3 = Level.FINE;
                                StringBuffer stringBuffer2 = new StringBuffer();
                                stringBuffer2.append("Transform.register(");
                                stringBuffer2.append(attributeNS3);
                                stringBuffer2.append(", ");
                                stringBuffer2.append(attributeNS4);
                                stringBuffer2.append(")");
                                logger3.log(level3, stringBuffer2.toString());
                                Transform.register(attributeNS3, attributeNS4);
                            } catch (ClassNotFoundException e5) {
                                Object[] objArr = {attributeNS3, attributeNS4};
                                logger = log;
                                level = Level.SEVERE;
                                strTranslate = I18n.translate("algorithm.classDoesNotExist", objArr);
                                logger.log(level, strTranslate);
                            } catch (NoClassDefFoundError e6) {
                                logger = log;
                                level = Level.WARNING;
                                strTranslate = "Not able to found dependecies for algorithm, I'm keep working.";
                                logger.log(level, strTranslate);
                            }
                        }
                        jCurrentTimeMillis21 = System.currentTimeMillis();
                    }
                    if ("JCEAlgorithmMappings".equals(localName)) {
                        jCurrentTimeMillis13 = System.currentTimeMillis();
                        JCEMapper.init((Element) firstChild2);
                        jCurrentTimeMillis12 = System.currentTimeMillis();
                    }
                    if (localName.equals("SignatureAlgorithms")) {
                        jCurrentTimeMillis20 = System.currentTimeMillis();
                        SignatureAlgorithm.providerInit();
                        Element[] elementArrSelectNodes3 = XMLUtils.selectNodes(firstChild2.getFirstChild(), CONF_NS, "SignatureAlgorithm");
                        for (int i3 = 0; i3 < elementArrSelectNodes3.length; i3++) {
                            String attributeNS5 = elementArrSelectNodes3[i3].getAttributeNS(null, "URI");
                            String attributeNS6 = elementArrSelectNodes3[i3].getAttributeNS(null, "JAVACLASS");
                            try {
                                Class.forName(attributeNS6);
                                Logger logger4 = log;
                                Level level4 = Level.FINE;
                                StringBuffer stringBuffer3 = new StringBuffer();
                                stringBuffer3.append("SignatureAlgorithm.register(");
                                stringBuffer3.append(attributeNS5);
                                stringBuffer3.append(", ");
                                stringBuffer3.append(attributeNS6);
                                stringBuffer3.append(")");
                                logger4.log(level4, stringBuffer3.toString());
                                SignatureAlgorithm.register(attributeNS5, attributeNS6);
                            } catch (ClassNotFoundException e7) {
                                log.log(Level.SEVERE, I18n.translate("algorithm.classDoesNotExist", new Object[]{attributeNS5, attributeNS6}));
                            }
                        }
                        jCurrentTimeMillis19 = System.currentTimeMillis();
                    }
                    if (localName.equals("ResourceResolvers")) {
                        jCurrentTimeMillis18 = System.currentTimeMillis();
                        ResourceResolver.init();
                        Element[] elementArrSelectNodes4 = XMLUtils.selectNodes(firstChild2.getFirstChild(), CONF_NS, "Resolver");
                        for (int i4 = 0; i4 < elementArrSelectNodes4.length; i4++) {
                            String attributeNS7 = elementArrSelectNodes4[i4].getAttributeNS(null, "JAVACLASS");
                            String attributeNS8 = elementArrSelectNodes4[i4].getAttributeNS(null, "DESCRIPTION");
                            if (attributeNS8 == null || attributeNS8.length() <= 0) {
                                Logger logger5 = log;
                                Level level5 = Level.FINE;
                                StringBuffer stringBuffer4 = new StringBuffer();
                                stringBuffer4.append("Register Resolver: ");
                                stringBuffer4.append(attributeNS7);
                                stringBuffer4.append(": For unknown purposes");
                                logger5.log(level5, stringBuffer4.toString());
                            } else {
                                Logger logger6 = log;
                                Level level6 = Level.FINE;
                                StringBuffer stringBuffer5 = new StringBuffer();
                                stringBuffer5.append("Register Resolver: ");
                                stringBuffer5.append(attributeNS7);
                                stringBuffer5.append(": ");
                                stringBuffer5.append(attributeNS8);
                                logger6.log(level6, stringBuffer5.toString());
                            }
                            try {
                                ResourceResolver.register(attributeNS7);
                            } catch (Throwable th) {
                                Logger logger7 = log;
                                Level level7 = Level.WARNING;
                                StringBuffer stringBuffer6 = new StringBuffer();
                                stringBuffer6.append("Cannot register:");
                                stringBuffer6.append(attributeNS7);
                                stringBuffer6.append(" perhaps some needed jars are not installed");
                                logger7.log(level7, stringBuffer6.toString(), th);
                            }
                            jCurrentTimeMillis17 = System.currentTimeMillis();
                        }
                    }
                    if (localName.equals("KeyResolver")) {
                        jCurrentTimeMillis15 = System.currentTimeMillis();
                        KeyResolver.init();
                        Element[] elementArrSelectNodes5 = XMLUtils.selectNodes(firstChild2.getFirstChild(), CONF_NS, "Resolver");
                        for (int i5 = 0; i5 < elementArrSelectNodes5.length; i5++) {
                            String attributeNS9 = elementArrSelectNodes5[i5].getAttributeNS(null, "JAVACLASS");
                            String attributeNS10 = elementArrSelectNodes5[i5].getAttributeNS(null, "DESCRIPTION");
                            if (attributeNS10 == null || attributeNS10.length() <= 0) {
                                Logger logger8 = log;
                                Level level8 = Level.FINE;
                                StringBuffer stringBuffer7 = new StringBuffer();
                                stringBuffer7.append("Register Resolver: ");
                                stringBuffer7.append(attributeNS9);
                                stringBuffer7.append(": For unknown purposes");
                                logger8.log(level8, stringBuffer7.toString());
                            } else {
                                Logger logger9 = log;
                                Level level9 = Level.FINE;
                                StringBuffer stringBuffer8 = new StringBuffer();
                                stringBuffer8.append("Register Resolver: ");
                                stringBuffer8.append(attributeNS9);
                                stringBuffer8.append(": ");
                                stringBuffer8.append(attributeNS10);
                                logger9.log(level9, stringBuffer8.toString());
                            }
                            KeyResolver.register(attributeNS9);
                        }
                        jCurrentTimeMillis14 = System.currentTimeMillis();
                    }
                    if (localName.equals("PrefixMappings")) {
                        long jCurrentTimeMillis23 = System.currentTimeMillis();
                        log.log(Level.FINE, "Now I try to bind prefixes:");
                        Element[] elementArrSelectNodes6 = XMLUtils.selectNodes(firstChild2.getFirstChild(), CONF_NS, "PrefixMapping");
                        int i6 = 0;
                        while (i6 < elementArrSelectNodes6.length) {
                            String attributeNS11 = elementArrSelectNodes6[i6].getAttributeNS(null, "namespace");
                            String attributeNS12 = elementArrSelectNodes6[i6].getAttributeNS(null, "prefix");
                            Logger logger10 = log;
                            Level level10 = Level.FINE;
                            StringBuffer stringBuffer9 = new StringBuffer();
                            stringBuffer9.append("Now I try to bind ");
                            stringBuffer9.append(attributeNS12);
                            stringBuffer9.append(" to ");
                            stringBuffer9.append(attributeNS11);
                            logger10.log(level10, stringBuffer9.toString());
                            ElementProxy.setDefaultPrefix(attributeNS11, attributeNS12);
                            i6++;
                            jCurrentTimeMillis23 = jCurrentTimeMillis23;
                        }
                        j7 = jCurrentTimeMillis23;
                        j6 = j3;
                        jCurrentTimeMillis16 = System.currentTimeMillis();
                    } else {
                        j6 = j3;
                    }
                } else {
                    j2 = jCurrentTimeMillis2;
                    j = jCurrentTimeMillis4;
                    j4 = jCurrentTimeMillis5;
                }
                firstChild2 = firstChild2.getNextSibling();
                jCurrentTimeMillis6 = j8;
                jCurrentTimeMillis4 = j;
                jCurrentTimeMillis5 = j4;
                jCurrentTimeMillis2 = j2;
            }
            long j11 = jCurrentTimeMillis2;
            long j12 = jCurrentTimeMillis4;
            long jCurrentTimeMillis24 = System.currentTimeMillis();
            Logger logger11 = log;
            Level level11 = Level.FINE;
            StringBuffer stringBuffer10 = new StringBuffer();
            stringBuffer10.append("XX_init                             ");
            stringBuffer10.append((int) (jCurrentTimeMillis24 - jCurrentTimeMillis));
            stringBuffer10.append(" ms");
            logger11.log(level11, stringBuffer10.toString());
            Logger logger12 = log;
            Level level12 = Level.FINE;
            StringBuffer stringBuffer11 = new StringBuffer();
            stringBuffer11.append("  XX_prng                           ");
            stringBuffer11.append((int) (jCurrentTimeMillis3 - j11));
            stringBuffer11.append(" ms");
            logger12.log(level12, stringBuffer11.toString());
            Logger logger13 = log;
            Level level13 = Level.FINE;
            StringBuffer stringBuffer12 = new StringBuffer();
            stringBuffer12.append("  XX_parsing                        ");
            stringBuffer12.append((int) (jCurrentTimeMillis5 - j12));
            stringBuffer12.append(" ms");
            logger13.log(level13, stringBuffer12.toString());
            Logger logger14 = log;
            Level level14 = Level.FINE;
            StringBuffer stringBuffer13 = new StringBuffer();
            stringBuffer13.append("  XX_configure_i18n                 ");
            stringBuffer13.append((int) (j6 - jCurrentTimeMillis9));
            stringBuffer13.append(" ms");
            logger14.log(level14, stringBuffer13.toString());
            Logger logger15 = log;
            Level level15 = Level.FINE;
            StringBuffer stringBuffer14 = new StringBuffer();
            stringBuffer14.append("  XX_configure_reg_c14n             ");
            stringBuffer14.append((int) (jCurrentTimeMillis10 - jCurrentTimeMillis11));
            stringBuffer14.append(" ms");
            logger15.log(level15, stringBuffer14.toString());
            Logger logger16 = log;
            Level level16 = Level.FINE;
            StringBuffer stringBuffer15 = new StringBuffer();
            stringBuffer15.append("  XX_configure_reg_jcemapper        ");
            stringBuffer15.append((int) (jCurrentTimeMillis12 - jCurrentTimeMillis13));
            stringBuffer15.append(" ms");
            logger16.log(level16, stringBuffer15.toString());
            Logger logger17 = log;
            Level level17 = Level.FINE;
            StringBuffer stringBuffer16 = new StringBuffer();
            stringBuffer16.append("  XX_configure_reg_keyInfo          ");
            stringBuffer16.append((int) (jCurrentTimeMillis8 - jCurrentTimeMillis6));
            stringBuffer16.append(" ms");
            logger17.log(level17, stringBuffer16.toString());
            Logger logger18 = log;
            Level level18 = Level.FINE;
            StringBuffer stringBuffer17 = new StringBuffer();
            stringBuffer17.append("  XX_configure_reg_keyResolver      ");
            stringBuffer17.append((int) (jCurrentTimeMillis14 - jCurrentTimeMillis15));
            stringBuffer17.append(" ms");
            logger18.log(level18, stringBuffer17.toString());
            Logger logger19 = log;
            Level level19 = Level.FINE;
            StringBuffer stringBuffer18 = new StringBuffer();
            stringBuffer18.append("  XX_configure_reg_prefixes         ");
            stringBuffer18.append((int) (jCurrentTimeMillis16 - j7));
            stringBuffer18.append(" ms");
            logger19.log(level19, stringBuffer18.toString());
            Logger logger20 = log;
            Level level20 = Level.FINE;
            StringBuffer stringBuffer19 = new StringBuffer();
            stringBuffer19.append("  XX_configure_reg_resourceresolver ");
            stringBuffer19.append((int) (jCurrentTimeMillis17 - jCurrentTimeMillis18));
            stringBuffer19.append(" ms");
            logger20.log(level20, stringBuffer19.toString());
            Logger logger21 = log;
            Level level21 = Level.FINE;
            StringBuffer stringBuffer20 = new StringBuffer();
            stringBuffer20.append("  XX_configure_reg_sigalgos         ");
            stringBuffer20.append((int) (jCurrentTimeMillis19 - jCurrentTimeMillis20));
            stringBuffer20.append(" ms");
            logger21.log(level21, stringBuffer20.toString());
            Logger logger22 = log;
            Level level22 = Level.FINE;
            StringBuffer stringBuffer21 = new StringBuffer();
            stringBuffer21.append("  XX_configure_reg_transforms       ");
            stringBuffer21.append((int) (jCurrentTimeMillis21 - jCurrentTimeMillis22));
            stringBuffer21.append(" ms");
            logger22.log(level22, stringBuffer21.toString());
        } catch (Exception e8) {
            e8.printStackTrace();
            throw e8;
        }
    }

    public static final boolean isInitialized() {
        return _alreadyInitialized;
    }
}
