package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.UnsyncBufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.Provider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.TransformException;
import javax.xml.crypto.dsig.XMLSignatureException;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMSignedInfo extends DOMStructure implements SignedInfo {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMSignedInfo;
    private static Logger log;
    private InputStream canonData;
    private CanonicalizationMethod canonicalizationMethod;
    private String id;
    private Element localSiElem;
    private Document ownerDoc;
    private List references;
    private SignatureMethod signatureMethod;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMSignedInfo == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMSignedInfo = class$("org.jcp.xml.dsig.internal.dom.DOMSignedInfo");
        }
        $assertionsDisabled = true;
        log = Logger.getLogger("org.jcp.xml.dsig.internal.dom");
    }

    public DOMSignedInfo(CanonicalizationMethod canonicalizationMethod, SignatureMethod signatureMethod, List list) {
        if (canonicalizationMethod == null || signatureMethod == null || list == null) {
            throw new NullPointerException();
        }
        this.canonicalizationMethod = canonicalizationMethod;
        this.signatureMethod = signatureMethod;
        List listUnmodifiableList = Collections.unmodifiableList(new ArrayList(list));
        this.references = listUnmodifiableList;
        if (listUnmodifiableList.isEmpty()) {
            throw new IllegalArgumentException("list of references must contain at least one entry");
        }
        int size = this.references.size();
        for (int i = 0; i < size; i++) {
            if (!(this.references.get(i) instanceof Reference)) {
                throw new ClassCastException("list of references contains an illegal type");
            }
        }
    }

    public DOMSignedInfo(CanonicalizationMethod canonicalizationMethod, SignatureMethod signatureMethod, List list, String str) {
        this(canonicalizationMethod, signatureMethod, list);
        this.id = str;
    }

    public DOMSignedInfo(Element element, XMLCryptoContext xMLCryptoContext, Provider provider) throws MarshalException {
        this.localSiElem = element;
        this.ownerDoc = element.getOwnerDocument();
        this.id = DOMUtils.getAttributeValue(element, "Id");
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        this.canonicalizationMethod = new DOMCanonicalizationMethod(firstChildElement, xMLCryptoContext, provider);
        Element nextSiblingElement = DOMUtils.getNextSiblingElement(firstChildElement);
        this.signatureMethod = DOMSignatureMethod.unmarshal(nextSiblingElement);
        ArrayList arrayList = new ArrayList(5);
        while (true) {
            nextSiblingElement = DOMUtils.getNextSiblingElement(nextSiblingElement);
            if (nextSiblingElement == null) {
                this.references = Collections.unmodifiableList(arrayList);
                return;
            }
            arrayList.add(new DOMReference(nextSiblingElement, xMLCryptoContext, provider));
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public void canonicalize(XMLCryptoContext xMLCryptoContext, ByteArrayOutputStream byteArrayOutputStream) throws XMLSignatureException {
        if (xMLCryptoContext == null) {
            throw new NullPointerException("context cannot be null");
        }
        UnsyncBufferedOutputStream unsyncBufferedOutputStream = new UnsyncBufferedOutputStream(byteArrayOutputStream);
        try {
            unsyncBufferedOutputStream.close();
        } catch (IOException e) {
        }
        try {
            ((DOMCanonicalizationMethod) this.canonicalizationMethod).canonicalize(new DOMSubTreeData(this.localSiElem, true), xMLCryptoContext, unsyncBufferedOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            if (log.isLoggable(Level.FINE)) {
                InputStreamReader inputStreamReader = new InputStreamReader(new ByteArrayInputStream(byteArray));
                char[] cArr = new char[byteArray.length];
                try {
                    inputStreamReader.read(cArr);
                    Logger logger = log;
                    Level level = Level.FINE;
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("Canonicalized SignedInfo:\n");
                    stringBuffer.append(new String(cArr));
                    logger.log(level, stringBuffer.toString());
                } catch (IOException e2) {
                    log.log(Level.FINE, "IOException reading SignedInfo bytes");
                }
                Logger logger2 = log;
                Level level2 = Level.FINE;
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append("Data to be signed/verified:");
                stringBuffer2.append(Base64.encode(byteArray));
                logger2.log(level2, stringBuffer2.toString());
            }
            this.canonData = new ByteArrayInputStream(byteArray);
        } catch (TransformException e3) {
            throw new XMLSignatureException(e3);
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SignedInfo)) {
            return false;
        }
        SignedInfo signedInfo = (SignedInfo) obj;
        String str = this.id;
        return this.canonicalizationMethod.equals(signedInfo.getCanonicalizationMethod()) && this.signatureMethod.equals(signedInfo.getSignatureMethod()) && this.references.equals(signedInfo.getReferences()) && (str == null ? signedInfo.getId() == null : str.equals(signedInfo.getId()));
    }

    public CanonicalizationMethod getCanonicalizationMethod() {
        return this.canonicalizationMethod;
    }

    public InputStream getCanonicalizedData() {
        return this.canonData;
    }

    public String getId() {
        return this.id;
    }

    public List getReferences() {
        return this.references;
    }

    public SignatureMethod getSignatureMethod() {
        return this.signatureMethod;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 59;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        this.ownerDoc = ownerDocument;
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_SIGNEDINFO, "http://www.w3.org/2000/09/xmldsig#", str);
        ((DOMCanonicalizationMethod) this.canonicalizationMethod).marshal(elementCreateElement, str, dOMCryptoContext);
        ((DOMSignatureMethod) this.signatureMethod).marshal(elementCreateElement, str, dOMCryptoContext);
        int size = this.references.size();
        for (int i = 0; i < size; i++) {
            ((DOMReference) this.references.get(i)).marshal(elementCreateElement, str, dOMCryptoContext);
        }
        DOMUtils.setAttributeID(elementCreateElement, "Id", this.id);
        node.appendChild(elementCreateElement);
        this.localSiElem = elementCreateElement;
    }
}
