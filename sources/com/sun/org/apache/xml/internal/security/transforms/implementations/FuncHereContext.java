package com.sun.org.apache.xml.internal.security.transforms.implementations;

import com.sun.org.apache.xml.internal.dtm.DTMManager;
import com.sun.org.apache.xml.internal.security.utils.I18n;
import com.sun.org.apache.xpath.internal.CachedXPathAPI;
import com.sun.org.apache.xpath.internal.XPathContext;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class FuncHereContext extends XPathContext {
    private FuncHereContext() {
    }

    public FuncHereContext(Node node) {
        super(node);
    }

    public FuncHereContext(Node node, DTMManager dTMManager) {
        super(node);
        try {
            ((XPathContext) this).m_dtmManager = dTMManager;
        } catch (IllegalAccessError e) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(I18n.translate("endorsed.jdk1.4.0"));
            stringBuffer.append(" Original message was \"");
            stringBuffer.append(e.getMessage());
            stringBuffer.append("\"");
            throw new IllegalAccessError(stringBuffer.toString());
        }
    }

    public FuncHereContext(Node node, CachedXPathAPI cachedXPathAPI) {
        super(node);
        try {
            ((XPathContext) this).m_dtmManager = cachedXPathAPI.getXPathContext().getDTMManager();
        } catch (IllegalAccessError e) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(I18n.translate("endorsed.jdk1.4.0"));
            stringBuffer.append(" Original message was \"");
            stringBuffer.append(e.getMessage());
            stringBuffer.append("\"");
            throw new IllegalAccessError(stringBuffer.toString());
        }
    }

    public FuncHereContext(Node node, XPathContext xPathContext) {
        super(node);
        try {
            ((XPathContext) this).m_dtmManager = xPathContext.getDTMManager();
        } catch (IllegalAccessError e) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(I18n.translate("endorsed.jdk1.4.0"));
            stringBuffer.append(" Original message was \"");
            stringBuffer.append(e.getMessage());
            stringBuffer.append("\"");
            throw new IllegalAccessError(stringBuffer.toString());
        }
    }
}
