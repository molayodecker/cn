package org.jcp.xml.dsig.internal.dom;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class Utils {
    private Utils() {
    }

    public static String parseIdFromSameDocumentURI(String str) {
        if (str.length() == 0) {
            return null;
        }
        String strSubstring = str.substring(1);
        if (strSubstring == null || !strSubstring.startsWith("xpointer(id(")) {
            return strSubstring;
        }
        int iIndexOf = strSubstring.indexOf(39) + 1;
        return strSubstring.substring(iIndexOf, strSubstring.indexOf(39, iIndexOf));
    }

    public static byte[] readBytesFromStream(InputStream inputStream) throws IOException {
        int i;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[1024];
        do {
            i = inputStream.read(bArr);
            if (i == -1) {
                break;
            }
            byteArrayOutputStream.write(bArr, 0, i);
        } while (i >= 1024);
        return byteArrayOutputStream.toByteArray();
    }

    public static boolean sameDocumentURI(String str) {
        if (str != null) {
            return str.length() == 0 || str.charAt(0) == '#';
        }
        return false;
    }

    static Set toNodeSet(Iterator it) {
        HashSet hashSet = new HashSet();
        while (it.hasNext()) {
            Node node = (Node) it.next();
            hashSet.add(node);
            if (node.getNodeType() == 1) {
                NamedNodeMap attributes = node.getAttributes();
                int length = attributes.getLength();
                for (int i = 0; i < length; i++) {
                    hashSet.add(attributes.item(i));
                }
            }
        }
        return hashSet;
    }
}
