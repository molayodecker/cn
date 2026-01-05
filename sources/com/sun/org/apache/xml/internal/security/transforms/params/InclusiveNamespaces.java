package com.sun.org.apache.xml.internal.security.transforms.params;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.transforms.TransformParam;
import com.sun.org.apache.xml.internal.security.utils.ElementProxy;
import java.util.Set;
import java.util.SortedSet;
import java.util.StringTokenizer;
import java.util.TreeSet;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class InclusiveNamespaces extends ElementProxy implements TransformParam {
    public static final String ExclusiveCanonicalizationNamespace = "http://www.w3.org/2001/10/xml-exc-c14n#";
    public static final String _ATT_EC_PREFIXLIST = "PrefixList";
    public static final String _TAG_EC_INCLUSIVENAMESPACES = "InclusiveNamespaces";

    public InclusiveNamespaces(Document document, String str) {
        this(document, prefixStr2Set(str));
    }

    public InclusiveNamespaces(Document document, Set set) throws DOMException {
        String string;
        super(document);
        StringBuffer stringBuffer = new StringBuffer();
        for (String str : new TreeSet(set)) {
            if (str.equals("xmlns")) {
                string = "#default ";
            } else {
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append(str);
                stringBuffer2.append(" ");
                string = stringBuffer2.toString();
            }
            stringBuffer.append(string);
        }
        this._constructionElement.setAttributeNS(null, _ATT_EC_PREFIXLIST, stringBuffer.toString().trim());
    }

    public InclusiveNamespaces(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    public static SortedSet prefixStr2Set(String str) {
        TreeSet treeSet = new TreeSet();
        if (str != null && str.length() != 0) {
            StringTokenizer stringTokenizer = new StringTokenizer(str, " \t\r\n");
            while (stringTokenizer.hasMoreTokens()) {
                String strNextToken = stringTokenizer.nextToken();
                if (strNextToken.equals("#default")) {
                    strNextToken = "xmlns";
                }
                treeSet.add(strNextToken);
            }
        }
        return treeSet;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return _TAG_EC_INCLUSIVENAMESPACES;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseNamespace() {
        return "http://www.w3.org/2001/10/xml-exc-c14n#";
    }

    public String getInclusiveNamespaces() {
        return this._constructionElement.getAttributeNS(null, _ATT_EC_PREFIXLIST);
    }
}
