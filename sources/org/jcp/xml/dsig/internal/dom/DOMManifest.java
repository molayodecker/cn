package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.Provider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.Manifest;
import javax.xml.crypto.dsig.Reference;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMManifest extends DOMStructure implements Manifest {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMManifest;
    private final String id;
    private final List references;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMManifest == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMManifest = class$("org.jcp.xml.dsig.internal.dom.DOMManifest");
        }
        $assertionsDisabled = true;
    }

    public DOMManifest(List list, String str) {
        if (list == null) {
            throw new NullPointerException("references cannot be null");
        }
        ArrayList arrayList = new ArrayList(list);
        if (arrayList.isEmpty()) {
            throw new IllegalArgumentException("list of references must contain at least one entry");
        }
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            if (!(arrayList.get(i) instanceof Reference)) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("references[");
                stringBuffer.append(i);
                stringBuffer.append("] is not a valid type");
                throw new ClassCastException(stringBuffer.toString());
            }
        }
        this.references = Collections.unmodifiableList(arrayList);
        this.id = str;
    }

    public DOMManifest(Element element, XMLCryptoContext xMLCryptoContext, Provider provider) throws MarshalException {
        this.id = DOMUtils.getAttributeValue(element, "Id");
        ArrayList arrayList = new ArrayList();
        for (Element firstChildElement = DOMUtils.getFirstChildElement(element); firstChildElement != null; firstChildElement = DOMUtils.getNextSiblingElement(firstChildElement)) {
            arrayList.add(new DOMReference(firstChildElement, xMLCryptoContext, provider));
        }
        this.references = Collections.unmodifiableList(arrayList);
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
        if (!(obj instanceof Manifest)) {
            return false;
        }
        Manifest manifest = (Manifest) obj;
        String str = this.id;
        return (str == null ? manifest.getId() == null : str.equals(manifest.getId())) && this.references.equals(manifest.getReferences());
    }

    public String getId() {
        return this.id;
    }

    public List getReferences() {
        return this.references;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 46;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Element elementCreateElement = DOMUtils.createElement(DOMUtils.getOwnerDocument(node), Constants._TAG_MANIFEST, "http://www.w3.org/2000/09/xmldsig#", str);
        DOMUtils.setAttributeID(elementCreateElement, "Id", this.id);
        int size = this.references.size();
        for (int i = 0; i < size; i++) {
            ((DOMReference) this.references.get(i)).marshal(elementCreateElement, str, dOMCryptoContext);
        }
        node.appendChild(elementCreateElement);
    }
}
