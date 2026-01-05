package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.Provider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.crypto.KeySelector;
import javax.xml.crypto.KeySelectorException;
import javax.xml.crypto.KeySelectorResult;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.Manifest;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLObject;
import javax.xml.crypto.dsig.XMLSignContext;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLValidateContext;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMXMLSignature extends DOMStructure implements XMLSignature {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMXMLSignature;
    private static Logger log;
    private String id;
    private KeyInfo ki;
    private KeySelectorResult ksr;
    private Element localSigElem;
    private List objects;
    private Document ownerDoc;
    private SignedInfo si;
    private Element sigElem;
    private HashMap signatureIdMap;
    private XMLSignature.SignatureValue sv;
    private boolean validated;
    private boolean validationStatus;

    public class DOMSignatureValue extends DOMStructure implements XMLSignature.SignatureValue {
        private String id;
        private Element sigValueElem;
        private boolean validated = false;
        private boolean validationStatus;
        private byte[] value;
        private String valueBase64;

        DOMSignatureValue(String str) {
            this.id = str;
        }

        /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
        DOMSignatureValue(Element element) throws MarshalException {
            try {
                this.value = Base64.decode(element);
                this.id = DOMUtils.getAttributeValue(element, "Id");
                this.sigValueElem = element;
            } catch (Base64DecodingException e) {
                throw new MarshalException(e);
            }
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof XMLSignature.SignatureValue)) {
                return false;
            }
            String str = this.id;
            String id = ((XMLSignature.SignatureValue) obj).getId();
            return str == null ? id == null : str.equals(id);
        }

        public String getId() {
            return this.id;
        }

        public byte[] getValue() {
            byte[] bArr = this.value;
            if (bArr == null) {
                return null;
            }
            return (byte[]) bArr.clone();
        }

        public int hashCode() {
            return 55;
        }

        @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
        public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
            Element elementCreateElement = DOMUtils.createElement(DOMXMLSignature.this.ownerDoc, Constants._TAG_SIGNATUREVALUE, "http://www.w3.org/2000/09/xmldsig#", str);
            this.sigValueElem = elementCreateElement;
            if (this.valueBase64 != null) {
                elementCreateElement.appendChild(DOMXMLSignature.this.ownerDoc.createTextNode(this.valueBase64));
            }
            DOMUtils.setAttributeID(this.sigValueElem, "Id", this.id);
            node.appendChild(this.sigValueElem);
        }

        void setValue(byte[] bArr) {
            this.value = bArr;
            this.valueBase64 = Base64.encode(bArr);
            this.sigValueElem.appendChild(DOMXMLSignature.this.ownerDoc.createTextNode(this.valueBase64));
        }

        /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
        public boolean validate(XMLValidateContext xMLValidateContext) throws XMLSignatureException {
            if (xMLValidateContext == null) {
                throw new NullPointerException("context cannot be null");
            }
            if (this.validated) {
                return this.validationStatus;
            }
            SignatureMethod signatureMethod = DOMXMLSignature.this.si.getSignatureMethod();
            try {
                KeySelectorResult keySelectorResultSelect = xMLValidateContext.getKeySelector().select(DOMXMLSignature.this.ki, KeySelector.Purpose.VERIFY, signatureMethod, xMLValidateContext);
                Key key = keySelectorResultSelect.getKey();
                if (key == null) {
                    throw new XMLSignatureException("the keyselector did not find a validation key");
                }
                try {
                    this.validationStatus = ((DOMSignatureMethod) signatureMethod).verify(key, (DOMSignedInfo) DOMXMLSignature.this.si, this.value, xMLValidateContext);
                    this.validated = true;
                    DOMXMLSignature.this.ksr = keySelectorResultSelect;
                    return this.validationStatus;
                } catch (Exception e) {
                    throw new XMLSignatureException(e);
                }
            } catch (KeySelectorException e2) {
                throw new XMLSignatureException("cannot find validation key", e2);
            }
        }
    }

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMXMLSignature == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMXMLSignature = class$("org.jcp.xml.dsig.internal.dom.DOMXMLSignature");
        }
        $assertionsDisabled = true;
        log = Logger.getLogger("org.jcp.xml.dsig.internal.dom");
        Init.init();
    }

    public DOMXMLSignature(SignedInfo signedInfo, KeyInfo keyInfo, List list, String str, String str2) {
        List listUnmodifiableList;
        this.ownerDoc = null;
        this.localSigElem = null;
        this.sigElem = null;
        this.validated = false;
        if (signedInfo == null) {
            throw new NullPointerException("signedInfo cannot be null");
        }
        this.si = signedInfo;
        this.id = str;
        this.sv = new DOMSignatureValue(str2);
        if (list == null) {
            listUnmodifiableList = Collections.EMPTY_LIST;
        } else {
            ArrayList arrayList = new ArrayList(list);
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                if (!(arrayList.get(i) instanceof XMLObject)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("objs[");
                    stringBuffer.append(i);
                    stringBuffer.append("] is not an XMLObject");
                    throw new ClassCastException(stringBuffer.toString());
                }
            }
            listUnmodifiableList = Collections.unmodifiableList(arrayList);
        }
        this.objects = listUnmodifiableList;
        this.ki = keyInfo;
    }

    public DOMXMLSignature(Element element, XMLCryptoContext xMLCryptoContext, Provider provider) throws MarshalException {
        List listUnmodifiableList;
        this.ownerDoc = null;
        this.localSigElem = null;
        this.sigElem = null;
        this.validated = false;
        this.localSigElem = element;
        this.ownerDoc = element.getOwnerDocument();
        this.id = DOMUtils.getAttributeValue(this.localSigElem, "Id");
        Element firstChildElement = DOMUtils.getFirstChildElement(this.localSigElem);
        this.si = new DOMSignedInfo(firstChildElement, xMLCryptoContext, provider);
        Element nextSiblingElement = DOMUtils.getNextSiblingElement(firstChildElement);
        this.sv = new DOMSignatureValue(nextSiblingElement);
        Element nextSiblingElement2 = DOMUtils.getNextSiblingElement(nextSiblingElement);
        if (nextSiblingElement2 != null && nextSiblingElement2.getLocalName().equals(Constants._TAG_KEYINFO)) {
            this.ki = new DOMKeyInfo(nextSiblingElement2, xMLCryptoContext, provider);
            nextSiblingElement2 = DOMUtils.getNextSiblingElement(nextSiblingElement2);
        }
        if (nextSiblingElement2 == null) {
            listUnmodifiableList = Collections.EMPTY_LIST;
        } else {
            ArrayList arrayList = new ArrayList();
            while (nextSiblingElement2 != null) {
                arrayList.add(new DOMXMLObject(nextSiblingElement2, xMLCryptoContext, provider));
                nextSiblingElement2 = DOMUtils.getNextSiblingElement(nextSiblingElement2);
            }
            listUnmodifiableList = Collections.unmodifiableList(arrayList);
        }
        this.objects = listUnmodifiableList;
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private void digestReference(DOMReference dOMReference, XMLSignContext xMLSignContext) throws MarshalException, DOMException, XMLSignatureException, IOException {
        if (dOMReference.isDigested()) {
            return;
        }
        String uri = dOMReference.getURI();
        if (Utils.sameDocumentURI(uri)) {
            String idFromSameDocumentURI = Utils.parseIdFromSameDocumentURI(uri);
            if (idFromSameDocumentURI != null && this.signatureIdMap.containsKey(idFromSameDocumentURI)) {
                Object obj = this.signatureIdMap.get(idFromSameDocumentURI);
                if (obj instanceof DOMReference) {
                    digestReference((DOMReference) obj, xMLSignContext);
                } else if (obj instanceof Manifest) {
                    List references = ((Manifest) obj).getReferences();
                    int size = references.size();
                    for (int i = 0; i < size; i++) {
                        digestReference((DOMReference) references.get(i), xMLSignContext);
                    }
                }
            }
            if (uri.length() == 0) {
                List transforms = dOMReference.getTransforms();
                int size2 = transforms.size();
                for (int i2 = 0; i2 < size2; i2++) {
                    String algorithm = ((Transform) transforms.get(i2)).getAlgorithm();
                    if (algorithm.equals("http://www.w3.org/TR/1999/REC-xpath-19991116") || algorithm.equals("http://www.w3.org/2002/06/xmldsig-filter2")) {
                        return;
                    }
                }
            }
        }
        dOMReference.digest(xMLSignContext);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof XMLSignature)) {
            return false;
        }
        XMLSignature xMLSignature = (XMLSignature) obj;
        String str = this.id;
        boolean zEquals = str == null ? xMLSignature.getId() == null : str.equals(xMLSignature.getId());
        KeyInfo keyInfo = this.ki;
        return zEquals && (keyInfo == null ? xMLSignature.getKeyInfo() == null : keyInfo.equals(xMLSignature.getKeyInfo())) && this.sv.equals(xMLSignature.getSignatureValue()) && this.si.equals(xMLSignature.getSignedInfo()) && this.objects.equals(xMLSignature.getObjects());
    }

    public String getId() {
        return this.id;
    }

    public KeyInfo getKeyInfo() {
        return this.ki;
    }

    public KeySelectorResult getKeySelectorResult() {
        return this.ksr;
    }

    public List getObjects() {
        return this.objects;
    }

    public XMLSignature.SignatureValue getSignatureValue() {
        return this.sv;
    }

    public SignedInfo getSignedInfo() {
        return this.si;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 54;
        }
        throw new AssertionError("hashCode not designed");
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        marshal(node, null, str, dOMCryptoContext);
    }

    public void marshal(Node node, Node node2, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Element element;
        String string;
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        this.ownerDoc = ownerDocument;
        this.sigElem = DOMUtils.createElement(ownerDocument, Constants._TAG_SIGNATURE, "http://www.w3.org/2000/09/xmldsig#", str);
        if (str == null || str.length() == 0) {
            element = this.sigElem;
            string = "xmlns";
        } else {
            element = this.sigElem;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("xmlns:");
            stringBuffer.append(str);
            string = stringBuffer.toString();
        }
        element.setAttributeNS(Constants.NamespaceSpecNS, string, "http://www.w3.org/2000/09/xmldsig#");
        ((DOMSignedInfo) this.si).marshal(this.sigElem, str, dOMCryptoContext);
        ((DOMSignatureValue) this.sv).marshal(this.sigElem, str, dOMCryptoContext);
        KeyInfo keyInfo = this.ki;
        if (keyInfo != null) {
            ((DOMKeyInfo) keyInfo).marshal(this.sigElem, null, str, dOMCryptoContext);
        }
        int size = this.objects.size();
        for (int i = 0; i < size; i++) {
            ((DOMXMLObject) this.objects.get(i)).marshal(this.sigElem, str, dOMCryptoContext);
        }
        DOMUtils.setAttributeID(this.sigElem, "Id", this.id);
        node.insertBefore(this.sigElem, node2);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    public void sign(XMLSignContext xMLSignContext) throws MarshalException, DOMException, XMLSignatureException, IOException {
        if (xMLSignContext == null) {
            throw new NullPointerException("signContext cannot be null");
        }
        DOMSignContext dOMSignContext = (DOMSignContext) xMLSignContext;
        if (dOMSignContext != null) {
            marshal(dOMSignContext.getParent(), dOMSignContext.getNextSibling(), DOMUtils.getSignaturePrefix(dOMSignContext), dOMSignContext);
        }
        ArrayList arrayList = new ArrayList(this.si.getReferences());
        HashMap map = new HashMap();
        this.signatureIdMap = map;
        map.put(this.id, this);
        this.signatureIdMap.put(this.si.getId(), this.si);
        List references = this.si.getReferences();
        int size = references.size();
        for (int i = 0; i < size; i++) {
            Reference reference = (Reference) references.get(i);
            this.signatureIdMap.put(reference.getId(), reference);
        }
        int size2 = this.objects.size();
        for (int i2 = 0; i2 < size2; i2++) {
            XMLObject xMLObject = (XMLObject) this.objects.get(i2);
            this.signatureIdMap.put(xMLObject.getId(), xMLObject);
            List content = xMLObject.getContent();
            int size3 = content.size();
            for (int i3 = 0; i3 < size3; i3++) {
                Manifest manifest = (XMLStructure) content.get(i3);
                if (manifest instanceof Manifest) {
                    Manifest manifest2 = manifest;
                    this.signatureIdMap.put(manifest2.getId(), manifest2);
                    List references2 = manifest2.getReferences();
                    int size4 = references2.size();
                    for (int i4 = 0; i4 < size4; i4++) {
                        Reference reference2 = (Reference) references2.get(i4);
                        arrayList.add(reference2);
                        this.signatureIdMap.put(reference2.getId(), reference2);
                    }
                }
            }
        }
        int size5 = arrayList.size();
        for (int i5 = 0; i5 < size5; i5++) {
            digestReference((DOMReference) arrayList.get(i5), xMLSignContext);
        }
        int size6 = arrayList.size();
        for (int i6 = 0; i6 < size6; i6++) {
            DOMReference dOMReference = (DOMReference) arrayList.get(i6);
            if (!dOMReference.isDigested()) {
                dOMReference.digest(xMLSignContext);
            }
        }
        try {
            KeySelectorResult keySelectorResultSelect = xMLSignContext.getKeySelector().select(this.ki, KeySelector.Purpose.SIGN, this.si.getSignatureMethod(), xMLSignContext);
            Key key = keySelectorResultSelect.getKey();
            if (key == null) {
                throw new XMLSignatureException("the keySelector did not find a signing key");
            }
            try {
                byte[] bArrSign = ((DOMSignatureMethod) this.si.getSignatureMethod()).sign(key, (DOMSignedInfo) this.si, xMLSignContext);
                if (log.isLoggable(Level.FINE)) {
                    Logger logger = log;
                    Level level = Level.FINE;
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("SignatureValue = ");
                    stringBuffer.append(bArrSign);
                    logger.log(level, stringBuffer.toString());
                }
                ((DOMSignatureValue) this.sv).setValue(bArrSign);
                this.localSigElem = this.sigElem;
                this.ksr = keySelectorResultSelect;
            } catch (InvalidKeyException e) {
                throw new XMLSignatureException(e);
            }
        } catch (KeySelectorException e2) {
            throw new XMLSignatureException("cannot find signing key", e2);
        }
    }

    public boolean validate(XMLValidateContext xMLValidateContext) throws XMLSignatureException {
        boolean z;
        int i;
        XMLValidateContext xMLValidateContext2 = xMLValidateContext;
        if (xMLValidateContext2 == null) {
            throw new NullPointerException("validateContext is null");
        }
        if (!(xMLValidateContext2 instanceof DOMValidateContext)) {
            throw new ClassCastException("validateContext must be of type DOMValidateContext");
        }
        if (this.validated) {
            return this.validationStatus;
        }
        if (this.sv.validate(xMLValidateContext2)) {
            List references = this.si.getReferences();
            int size = references.size();
            boolean z2 = true;
            for (int i2 = 0; z2 && i2 < size; i2++) {
                Reference reference = (Reference) references.get(i2);
                boolean zValidate = reference.validate(xMLValidateContext2);
                if (log.isLoggable(Level.FINE)) {
                    Logger logger = log;
                    Level level = Level.FINE;
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("Reference[");
                    stringBuffer.append(reference.getURI());
                    stringBuffer.append("] is valid: ");
                    stringBuffer.append(zValidate);
                    logger.log(level, stringBuffer.toString());
                }
                z2 &= zValidate;
            }
            if (z2) {
                if (Boolean.TRUE.equals(xMLValidateContext2.getProperty("org.jcp.xml.dsig.validateManifests"))) {
                    int size2 = this.objects.size();
                    z = true;
                    int i3 = 0;
                    while (z && i3 < size2) {
                        List content = ((XMLObject) this.objects.get(i3)).getContent();
                        int size3 = content.size();
                        int i4 = 0;
                        while (z && i4 < size3) {
                            Manifest manifest = (XMLStructure) content.get(i4);
                            if (manifest instanceof Manifest) {
                                if (log.isLoggable(Level.FINE)) {
                                    log.log(Level.FINE, "validating manifest");
                                }
                                List references2 = manifest.getReferences();
                                int size4 = references2.size();
                                int i5 = 0;
                                while (z && i5 < size4) {
                                    Reference reference2 = (Reference) references2.get(i5);
                                    boolean zValidate2 = reference2.validate(xMLValidateContext2);
                                    if (log.isLoggable(Level.FINE)) {
                                        Logger logger2 = log;
                                        Level level2 = Level.FINE;
                                        StringBuffer stringBuffer2 = new StringBuffer();
                                        i = size2;
                                        stringBuffer2.append("Manifest ref[");
                                        stringBuffer2.append(reference2.getURI());
                                        stringBuffer2.append("] is valid: ");
                                        stringBuffer2.append(zValidate2);
                                        logger2.log(level2, stringBuffer2.toString());
                                    } else {
                                        i = size2;
                                    }
                                    z &= zValidate2;
                                    i5++;
                                    xMLValidateContext2 = xMLValidateContext;
                                    size2 = i;
                                }
                            }
                            i4++;
                            xMLValidateContext2 = xMLValidateContext;
                            size2 = size2;
                        }
                        i3++;
                        xMLValidateContext2 = xMLValidateContext;
                        size2 = size2;
                    }
                } else {
                    z = true;
                }
                this.validationStatus = z;
                this.validated = true;
                return z;
            }
            if (log.isLoggable(Level.FINE)) {
                log.log(Level.FINE, "Couldn't validate the References");
            }
        }
        this.validationStatus = false;
        this.validated = true;
        return false;
    }
}
