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
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes3.dex */
public final class DOMKeyInfo extends DOMStructure implements KeyInfo {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMKeyInfo;
    private final String id;
    private final List keyInfoTypes;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMKeyInfo == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMKeyInfo = class$("org.jcp.xml.dsig.internal.dom.DOMKeyInfo");
        }
        $assertionsDisabled = true;
    }

    public DOMKeyInfo(List list, String str) {
        if (list == null) {
            throw new NullPointerException("content cannot be null");
        }
        ArrayList arrayList = new ArrayList(list);
        if (arrayList.isEmpty()) {
            throw new IllegalArgumentException("content cannot be empty");
        }
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            if (!(arrayList.get(i) instanceof XMLStructure)) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("content[");
                stringBuffer.append(i);
                stringBuffer.append("] is not a valid KeyInfo type");
                throw new ClassCastException(stringBuffer.toString());
            }
        }
        this.keyInfoTypes = Collections.unmodifiableList(arrayList);
        this.id = str;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    public DOMKeyInfo(Element element, XMLCryptoContext xMLCryptoContext, Provider provider) throws MarshalException {
        this.id = DOMUtils.getAttributeValue(element, "Id");
        NodeList childNodes = element.getChildNodes();
        int length = childNodes.getLength();
        if (length < 1) {
            throw new MarshalException("KeyInfo must contain at least one type");
        }
        ArrayList arrayList = new ArrayList(length);
        for (int i = 0; i < length; i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 1) {
                Element element2 = (Element) nodeItem;
                String localName = element2.getLocalName();
                arrayList.add(localName.equals(Constants._TAG_X509DATA) ? new DOMX509Data(element2) : localName.equals(Constants._TAG_KEYNAME) ? new DOMKeyName(element2) : localName.equals(Constants._TAG_KEYVALUE) ? new DOMKeyValue(element2) : localName.equals(Constants._TAG_RETRIEVALMETHOD) ? new DOMRetrievalMethod(element2, xMLCryptoContext, provider) : localName.equals(Constants._TAG_PGPDATA) ? new DOMPGPData(element2) : new javax.xml.crypto.dom.DOMStructure(element2));
            }
        }
        this.keyInfoTypes = Collections.unmodifiableList(arrayList);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private void marshal(Node node, Element element, Node node2, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        int size = this.keyInfoTypes.size();
        for (int i = 0; i < size; i++) {
            javax.xml.crypto.dom.DOMStructure dOMStructure = (XMLStructure) this.keyInfoTypes.get(i);
            if (dOMStructure instanceof DOMStructure) {
                ((DOMStructure) dOMStructure).marshal(element, str, dOMCryptoContext);
            } else {
                DOMUtils.appendChild(element, dOMStructure.getNode());
            }
        }
        DOMUtils.setAttributeID(element, "Id", this.id);
        node.insertBefore(element, node2);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof KeyInfo)) {
            return false;
        }
        KeyInfo keyInfo = (KeyInfo) obj;
        String str = this.id;
        return this.keyInfoTypes.equals(keyInfo.getContent()) && (str == null ? keyInfo.getId() == null : str.equals(keyInfo.getId()));
    }

    public List getContent() {
        return this.keyInfoTypes;
    }

    public String getId() {
        return this.id;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 43;
        }
        throw new AssertionError("hashCode not designed");
    }

    public void marshal(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws MarshalException, DOMException {
        String string;
        if (xMLStructure == null) {
            throw new NullPointerException("parent is null");
        }
        Node node = ((javax.xml.crypto.dom.DOMStructure) xMLStructure).getNode();
        String signaturePrefix = DOMUtils.getSignaturePrefix(xMLCryptoContext);
        Element elementCreateElement = DOMUtils.createElement(DOMUtils.getOwnerDocument(node), Constants._TAG_KEYINFO, "http://www.w3.org/2000/09/xmldsig#", signaturePrefix);
        if (signaturePrefix == null || signaturePrefix.length() == 0) {
            string = "xmlns";
        } else {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("xmlns:");
            stringBuffer.append(signaturePrefix);
            string = stringBuffer.toString();
        }
        elementCreateElement.setAttributeNS(Constants.NamespaceSpecNS, string, "http://www.w3.org/2000/09/xmldsig#");
        marshal(node, elementCreateElement, null, signaturePrefix, (DOMCryptoContext) xMLCryptoContext);
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        marshal(node, null, str, dOMCryptoContext);
    }

    public void marshal(Node node, Node node2, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        marshal(node, DOMUtils.createElement(DOMUtils.getOwnerDocument(node), Constants._TAG_KEYINFO, "http://www.w3.org/2000/09/xmldsig#", str), node2, str, dOMCryptoContext);
    }
}
