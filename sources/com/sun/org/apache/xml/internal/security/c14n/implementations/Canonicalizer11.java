package com.sun.org.apache.xml.internal.security.c14n.implementations;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.helper.C14nHelper;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.ParserConfigurationException;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public abstract class Canonicalizer11 extends CanonicalizerBase {
    static final String XMLNS_URI = "http://www.w3.org/2000/xmlns/";
    static final String XML_LANG_URI = "http://www.w3.org/XML/1998/namespace";
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$c14n$implementations$Canonicalizer11;
    static Logger log;
    boolean firstCall;
    final SortedSet result;
    XmlAttrStack xmlattrStack;

    static class XmlAttrStack {
        XmlsStackElement cur;
        int currentLevel = 0;
        int lastlevel = 0;
        List levels = new ArrayList();

        static class XmlsStackElement {
            int level;
            boolean rendered = false;
            List nodes = new ArrayList();

            XmlsStackElement() {
            }
        }

        XmlAttrStack() {
        }

        void addXmlnsAttr(Attr attr) {
            if (this.cur == null) {
                XmlsStackElement xmlsStackElement = new XmlsStackElement();
                this.cur = xmlsStackElement;
                xmlsStackElement.level = this.currentLevel;
                this.levels.add(this.cur);
                this.lastlevel = this.currentLevel;
            }
            this.cur.nodes.add(attr);
        }

        /* JADX WARN: Removed duplicated region for block: B:7:0x0027  */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        void getXmlnsAttr(java.util.Collection r13) throws java.net.URISyntaxException, org.w3c.dom.DOMException {
            /*
                Method dump skipped, instructions count: 276
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer11.XmlAttrStack.getXmlnsAttr(java.util.Collection):void");
        }

        void push(int i) {
            this.currentLevel = i;
            if (i == -1) {
                return;
            }
            this.cur = null;
            while (this.lastlevel >= this.currentLevel) {
                this.levels.remove(r2.size() - 1);
                if (this.levels.size() == 0) {
                    this.lastlevel = 0;
                    return;
                } else {
                    this.lastlevel = ((XmlsStackElement) this.levels.get(r2.size() - 1)).level;
                }
            }
        }
    }

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$c14n$implementations$Canonicalizer11;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer11");
            class$com$sun$org$apache$xml$internal$security$c14n$implementations$Canonicalizer11 = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public Canonicalizer11(boolean z) {
        super(z);
        this.firstCall = true;
        this.result = new TreeSet(COMPARE);
        this.xmlattrStack = new XmlAttrStack();
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String joinURI(String str, String str2) throws URISyntaxException {
        String strRemoveDotSegments;
        Object scheme;
        String authority;
        String query;
        String strRemoveDotSegments2;
        String str3;
        String strRemoveDotSegments3;
        String str4;
        String str5;
        if (str != null) {
            if (str.endsWith("..")) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append(str);
                stringBuffer.append(MqttTopic.TOPIC_LEVEL_SEPARATOR);
                str = stringBuffer.toString();
            }
            URI uri = new URI(str);
            scheme = uri.getScheme();
            authority = uri.getAuthority();
            strRemoveDotSegments = uri.getPath();
            query = uri.getQuery();
            uri.getFragment();
        } else {
            strRemoveDotSegments = "";
            scheme = null;
            authority = null;
            query = null;
        }
        URI uri2 = new URI(str2);
        String scheme2 = uri2.getScheme();
        String authority2 = uri2.getAuthority();
        String path = uri2.getPath();
        String query2 = uri2.getQuery();
        String str6 = (scheme2 == null || !scheme2.equals(scheme)) ? scheme2 : null;
        if (str6 != null) {
            strRemoveDotSegments3 = removeDotSegments(path);
            str3 = str6;
            str4 = query2;
            str5 = authority2;
        } else {
            if (authority2 != null) {
                strRemoveDotSegments2 = removeDotSegments(path);
                authority = authority2;
            } else {
                if (path.length() == 0) {
                    if (query2 != null) {
                    }
                    strRemoveDotSegments2 = strRemoveDotSegments;
                    query2 = query;
                } else {
                    if (!path.startsWith(MqttTopic.TOPIC_LEVEL_SEPARATOR)) {
                        if (authority == null || strRemoveDotSegments.length() != 0) {
                            int iLastIndexOf = strRemoveDotSegments.lastIndexOf(47);
                            if (iLastIndexOf != -1) {
                                StringBuffer stringBuffer2 = new StringBuffer();
                                stringBuffer2.append(strRemoveDotSegments.substring(0, iLastIndexOf + 1));
                                stringBuffer2.append(path);
                                path = stringBuffer2.toString();
                            }
                        } else {
                            StringBuffer stringBuffer3 = new StringBuffer();
                            stringBuffer3.append(MqttTopic.TOPIC_LEVEL_SEPARATOR);
                            stringBuffer3.append(path);
                            path = stringBuffer3.toString();
                        }
                    }
                    strRemoveDotSegments = removeDotSegments(path);
                }
                query = query2;
                strRemoveDotSegments2 = strRemoveDotSegments;
                query2 = query;
            }
            str3 = scheme;
            strRemoveDotSegments3 = strRemoveDotSegments2;
            str4 = query2;
            str5 = authority;
        }
        return new URI(str3, str5, strRemoveDotSegments3, str4, null).toString();
    }

    private static void printStep(String str, String str2, String str3) {
        Logger logger;
        Level level;
        StringBuffer stringBuffer;
        String str4;
        Logger logger2 = log;
        Level level2 = Level.FINE;
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append(" ");
        stringBuffer2.append(str);
        stringBuffer2.append(":   ");
        stringBuffer2.append(str2);
        logger2.log(level2, stringBuffer2.toString());
        if (str2.length() == 0) {
            logger = log;
            level = Level.FINE;
            stringBuffer = new StringBuffer();
            str4 = "\t\t\t\t";
        } else {
            logger = log;
            level = Level.FINE;
            stringBuffer = new StringBuffer();
            str4 = "\t\t\t";
        }
        stringBuffer.append(str4);
        stringBuffer.append(str3);
        logger.log(level, stringBuffer.toString());
    }

    /* JADX WARN: Removed duplicated region for block: B:32:0x00ad A[PHI: r14
      0x00ad: PHI (r14v13 java.lang.String) = (r14v12 java.lang.String), (r14v20 java.lang.String) binds: [B:31:0x00ab, B:49:0x0102] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:35:0x00bb A[PHI: r14
      0x00bb: PHI (r14v14 java.lang.String) = (r14v12 java.lang.String), (r14v20 java.lang.String) binds: [B:34:0x00b9, B:52:0x010d] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00c9 A[PHI: r14
      0x00c9: PHI (r14v15 java.lang.String) = (r14v12 java.lang.String), (r14v20 java.lang.String) binds: [B:37:0x00c7, B:55:0x0118] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:43:0x00de A[PHI: r0 r14
      0x00de: PHI (r0v6 java.lang.StringBuffer) = (r0v5 java.lang.StringBuffer), (r0v9 java.lang.StringBuffer) binds: [B:42:0x00dc, B:60:0x012a] A[DONT_GENERATE, DONT_INLINE]
      0x00de: PHI (r14v16 java.lang.String) = (r14v12 java.lang.String), (r14v20 java.lang.String) binds: [B:42:0x00dc, B:60:0x012a] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00e3 A[PHI: r7 r14
      0x00e3: PHI (r7v13 int) = (r7v10 int), (r7v17 int) binds: [B:40:0x00d1, B:58:0x011f] A[DONT_GENERATE, DONT_INLINE]
      0x00e3: PHI (r14v19 java.lang.String) = (r14v12 java.lang.String), (r14v20 java.lang.String) binds: [B:40:0x00d1, B:58:0x011f] A[DONT_GENERATE, DONT_INLINE]] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.String removeDotSegments(java.lang.String r14) {
        /*
            Method dump skipped, instructions count: 416
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer11.removeDotSegments(java.lang.String):java.lang.String");
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    void circumventBugIfNeeded(XMLSignatureInput xMLSignatureInput) throws CanonicalizationException, ParserConfigurationException, DOMException, SAXException, IOException {
        if (xMLSignatureInput.isNeedsToBeExpanded()) {
            XMLUtils.circumventBug2650(xMLSignatureInput.getSubNode() != null ? XMLUtils.getOwnerDocument(xMLSignatureInput.getSubNode()) : XMLUtils.getOwnerDocument(xMLSignatureInput.getNodeSet()));
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeSubTree(Node node, String str) throws CanonicalizationException {
        throw new CanonicalizationException("c14n.Canonicalizer.UnsupportedOperation");
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeXPathNodeSet(Set set, String str) throws CanonicalizationException {
        throw new CanonicalizationException("c14n.Canonicalizer.UnsupportedOperation");
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x0063  */
    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    java.util.Iterator handleAttributes(org.w3c.dom.Element r17, com.sun.org.apache.xml.internal.security.c14n.implementations.NameSpaceSymbTable r18) throws com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException, org.w3c.dom.DOMException, java.net.URISyntaxException {
        /*
            Method dump skipped, instructions count: 246
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.c14n.implementations.Canonicalizer11.handleAttributes(org.w3c.dom.Element, com.sun.org.apache.xml.internal.security.c14n.implementations.NameSpaceSymbTable):java.util.Iterator");
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    Iterator handleAttributesSubtree(Element element, NameSpaceSymbTable nameSpaceSymbTable) throws CanonicalizationException, URISyntaxException, DOMException {
        Node nodeAddMappingAndRender;
        if (!element.hasAttributes() && !this.firstCall) {
            return null;
        }
        SortedSet sortedSet = this.result;
        sortedSet.clear();
        NamedNodeMap attributes = element.getAttributes();
        int length = attributes.getLength();
        for (int i = 0; i < length; i++) {
            Attr attr = (Attr) attributes.item(i);
            if ("http://www.w3.org/2000/xmlns/" != attr.getNamespaceURI()) {
                sortedSet.add(attr);
            } else {
                String localName = attr.getLocalName();
                String value = attr.getValue();
                if ((!"xml".equals(localName) || !"http://www.w3.org/XML/1998/namespace".equals(value)) && (nodeAddMappingAndRender = nameSpaceSymbTable.addMappingAndRender(localName, value, attr)) != null) {
                    sortedSet.add(nodeAddMappingAndRender);
                    if (C14nHelper.namespaceIsRelative(attr)) {
                        throw new CanonicalizationException("c14n.Canonicalizer.RelativeNamespace", new Object[]{element.getTagName(), localName, attr.getNodeValue()});
                    }
                }
            }
        }
        if (this.firstCall) {
            nameSpaceSymbTable.getUnrenderedNodes(sortedSet);
            this.xmlattrStack.getXmlnsAttr(sortedSet);
            this.firstCall = false;
        }
        return sortedSet.iterator();
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase
    void handleParent(Element element, NameSpaceSymbTable nameSpaceSymbTable) {
        if (element.hasAttributes()) {
            this.xmlattrStack.push(-1);
            NamedNodeMap attributes = element.getAttributes();
            int length = attributes.getLength();
            for (int i = 0; i < length; i++) {
                Attr attr = (Attr) attributes.item(i);
                if ("http://www.w3.org/2000/xmlns/" == attr.getNamespaceURI()) {
                    String localName = attr.getLocalName();
                    String nodeValue = attr.getNodeValue();
                    if (!"xml".equals(localName) || !"http://www.w3.org/XML/1998/namespace".equals(nodeValue)) {
                        nameSpaceSymbTable.addMapping(localName, nodeValue, attr);
                    }
                } else if ("http://www.w3.org/XML/1998/namespace" == attr.getNamespaceURI()) {
                    this.xmlattrStack.addXmlnsAttr(attr);
                }
            }
        }
    }
}
