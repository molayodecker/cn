package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.Provider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.XMLObject;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes3.dex */
public final class DOMXMLObject extends DOMStructure implements XMLObject {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMXMLObject;
    private final List content;
    private final String encoding;
    private final String id;
    private final String mimeType;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMXMLObject == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMXMLObject = class$("org.jcp.xml.dsig.internal.dom.DOMXMLObject");
        }
        $assertionsDisabled = true;
    }

    public DOMXMLObject(List list, String str, String str2, String str3) {
        List listUnmodifiableList;
        if (list == null || list.isEmpty()) {
            listUnmodifiableList = Collections.EMPTY_LIST;
        } else {
            ArrayList arrayList = new ArrayList(list);
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                if (!(arrayList.get(i) instanceof XMLStructure)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("content[");
                    stringBuffer.append(i);
                    stringBuffer.append("] is not a valid type");
                    throw new ClassCastException(stringBuffer.toString());
                }
            }
            listUnmodifiableList = Collections.unmodifiableList(arrayList);
        }
        this.content = listUnmodifiableList;
        this.id = str;
        this.mimeType = str2;
        this.encoding = str3;
    }

    public DOMXMLObject(Element element, XMLCryptoContext xMLCryptoContext, Provider provider) throws MarshalException {
        X509Data dOMX509Data;
        this.encoding = DOMUtils.getAttributeValue(element, "Encoding");
        this.id = DOMUtils.getAttributeValue(element, "Id");
        this.mimeType = DOMUtils.getAttributeValue(element, "MimeType");
        NodeList childNodes = element.getChildNodes();
        int length = childNodes.getLength();
        ArrayList arrayList = new ArrayList(length);
        for (int i = 0; i < length; i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 1) {
                Element element2 = (Element) nodeItem;
                String localName = element2.getLocalName();
                if (localName.equals(Constants._TAG_MANIFEST)) {
                    dOMX509Data = new DOMManifest(element2, xMLCryptoContext, provider);
                } else if (localName.equals(Constants._TAG_SIGNATUREPROPERTIES)) {
                    dOMX509Data = new DOMSignatureProperties(element2);
                } else {
                    if (localName.equals(Constants._TAG_X509DATA)) {
                        dOMX509Data = new DOMX509Data(element2);
                    }
                    arrayList.add(new javax.xml.crypto.dom.DOMStructure(nodeItem));
                }
                arrayList.add(dOMX509Data);
            } else {
                arrayList.add(new javax.xml.crypto.dom.DOMStructure(nodeItem));
            }
        }
        this.content = arrayList.isEmpty() ? Collections.EMPTY_LIST : Collections.unmodifiableList(arrayList);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private boolean equalsContent(List list) {
        if (this.content.size() != list.size()) {
            return false;
        }
        int size = list.size();
        for (int i = 0; i < size; i++) {
            javax.xml.crypto.dom.DOMStructure dOMStructure = (XMLStructure) list.get(i);
            javax.xml.crypto.dom.DOMStructure dOMStructure2 = (XMLStructure) this.content.get(i);
            if (dOMStructure instanceof javax.xml.crypto.dom.DOMStructure) {
                if (!(dOMStructure2 instanceof javax.xml.crypto.dom.DOMStructure)) {
                    return false;
                }
                if (!DOMUtils.nodesEqual(dOMStructure2.getNode(), dOMStructure.getNode())) {
                    return false;
                }
            } else if (!dOMStructure2.equals(dOMStructure)) {
                return false;
            }
        }
        return true;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof XMLObject)) {
            return false;
        }
        XMLObject xMLObject = (XMLObject) obj;
        String str = this.id;
        boolean zEquals = str == null ? xMLObject.getId() == null : str.equals(xMLObject.getId());
        String str2 = this.encoding;
        boolean zEquals2 = str2 == null ? xMLObject.getEncoding() == null : str2.equals(xMLObject.getEncoding());
        String str3 = this.mimeType;
        return zEquals && zEquals2 && (str3 == null ? xMLObject.getMimeType() == null : str3.equals(xMLObject.getMimeType())) && equalsContent(xMLObject.getContent());
    }

    public List getContent() {
        return this.content;
    }

    public String getEncoding() {
        return this.encoding;
    }

    public String getId() {
        return this.id;
    }

    public String getMimeType() {
        return this.mimeType;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 53;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(DOMUtils.getOwnerDocument(node), Constants._TAG_OBJECT, "http://www.w3.org/2000/09/xmldsig#", str);
        DOMUtils.setAttributeID(elementCreateElement, "Id", this.id);
        DOMUtils.setAttribute(elementCreateElement, "MimeType", this.mimeType);
        DOMUtils.setAttribute(elementCreateElement, "Encoding", this.encoding);
        int size = this.content.size();
        for (int i = 0; i < size; i++) {
            javax.xml.crypto.dom.DOMStructure dOMStructure = (XMLStructure) this.content.get(i);
            if (dOMStructure instanceof DOMStructure) {
                ((DOMStructure) dOMStructure).marshal(elementCreateElement, str, dOMCryptoContext);
            } else {
                DOMUtils.appendChild(elementCreateElement, dOMStructure.getNode());
            }
        }
        node.appendChild(elementCreateElement);
    }
}
