package com.sun.org.apache.xml.internal.security.c14n.helper;

import java.io.Serializable;
import java.util.Comparator;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public class AttrCompare implements Comparator, Serializable {
    private static final int ATTR0_BEFORE_ATTR1 = -1;
    private static final int ATTR1_BEFORE_ATTR0 = 1;
    private static final String XMLNS = "http://www.w3.org/2000/xmlns/";
    private static final long serialVersionUID = -7113259629930576230L;

    @Override // java.util.Comparator
    public int compare(Object obj, Object obj2) {
        String localName;
        String localName2;
        Attr attr = (Attr) obj;
        Attr attr2 = (Attr) obj2;
        String namespaceURI = attr.getNamespaceURI();
        String namespaceURI2 = attr2.getNamespaceURI();
        boolean z = "http://www.w3.org/2000/xmlns/" == namespaceURI;
        boolean z2 = "http://www.w3.org/2000/xmlns/" == namespaceURI2;
        if (z) {
            if (!z2) {
                return -1;
            }
            String localName3 = attr.getLocalName();
            String localName4 = attr2.getLocalName();
            if (localName3.equals("xmlns")) {
                localName3 = "";
            }
            if (localName4.equals("xmlns")) {
                localName4 = "";
            }
            return localName3.compareTo(localName4);
        }
        if (z2) {
            return 1;
        }
        if (namespaceURI == null) {
            if (namespaceURI2 != null) {
                return -1;
            }
            localName = attr.getName();
            localName2 = attr2.getName();
        } else {
            if (namespaceURI2 == null) {
                return 1;
            }
            int iCompareTo = namespaceURI.compareTo(namespaceURI2);
            if (iCompareTo != 0) {
                return iCompareTo;
            }
            localName = attr.getLocalName();
            localName2 = attr2.getLocalName();
        }
        return localName.compareTo(localName2);
    }
}
