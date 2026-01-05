package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.keyinfo.KeyName;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMKeyName extends DOMStructure implements KeyName {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMKeyName;
    private final String name;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMKeyName == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMKeyName = class$("org.jcp.xml.dsig.internal.dom.DOMKeyName");
        }
        $assertionsDisabled = true;
    }

    public DOMKeyName(String str) {
        if (str == null) {
            throw new NullPointerException("name cannot be null");
        }
        this.name = str;
    }

    public DOMKeyName(Element element) {
        this.name = element.getFirstChild().getNodeValue();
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
        if (obj instanceof KeyName) {
            return this.name.equals(((KeyName) obj).getName());
        }
        return false;
    }

    public String getName() {
        return this.name;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 44;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_KEYNAME, "http://www.w3.org/2000/09/xmldsig#", str);
        elementCreateElement.appendChild(ownerDocument.createTextNode(this.name));
        node.appendChild(elementCreateElement);
    }
}
