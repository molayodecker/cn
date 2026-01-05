package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.SignatureProperties;
import javax.xml.crypto.dsig.SignatureProperty;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes3.dex */
public final class DOMSignatureProperties extends DOMStructure implements SignatureProperties {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMSignatureProperties;
    private final String id;
    private final List properties;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMSignatureProperties == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMSignatureProperties = class$("org.jcp.xml.dsig.internal.dom.DOMSignatureProperties");
        }
        $assertionsDisabled = true;
    }

    public DOMSignatureProperties(List list, String str) {
        if (list == null) {
            throw new NullPointerException("properties cannot be null");
        }
        if (list.isEmpty()) {
            throw new IllegalArgumentException("properties cannot be empty");
        }
        ArrayList arrayList = new ArrayList(list);
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            if (!(arrayList.get(i) instanceof SignatureProperty)) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("properties[");
                stringBuffer.append(i);
                stringBuffer.append("] is not a valid type");
                throw new ClassCastException(stringBuffer.toString());
            }
        }
        this.properties = Collections.unmodifiableList(arrayList);
        this.id = str;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    public DOMSignatureProperties(Element element) throws MarshalException {
        this.id = DOMUtils.getAttributeValue(element, "Id");
        NodeList childNodes = element.getChildNodes();
        int length = childNodes.getLength();
        ArrayList arrayList = new ArrayList(length);
        for (int i = 0; i < length; i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 1) {
                arrayList.add(new DOMSignatureProperty((Element) nodeItem));
            }
        }
        if (arrayList.isEmpty()) {
            throw new MarshalException("properties cannot be empty");
        }
        this.properties = Collections.unmodifiableList(arrayList);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SignatureProperties)) {
            return false;
        }
        SignatureProperties signatureProperties = (SignatureProperties) obj;
        String str = this.id;
        return this.properties.equals(signatureProperties.getProperties()) && (str == null ? signatureProperties.getId() == null : str.equals(signatureProperties.getId()));
    }

    public String getId() {
        return this.id;
    }

    public List getProperties() {
        return this.properties;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 49;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(DOMUtils.getOwnerDocument(node), Constants._TAG_SIGNATUREPROPERTIES, "http://www.w3.org/2000/09/xmldsig#", str);
        DOMUtils.setAttributeID(elementCreateElement, "Id", this.id);
        int size = this.properties.size();
        for (int i = 0; i < size; i++) {
            ((DOMSignatureProperty) this.properties.get(i)).marshal(elementCreateElement, str, dOMCryptoContext);
        }
        node.appendChild(elementCreateElement);
    }
}
