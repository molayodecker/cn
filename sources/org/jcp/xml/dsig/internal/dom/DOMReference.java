package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.UnsyncBufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.NodeSetData;
import javax.xml.crypto.OctetStreamData;
import javax.xml.crypto.URIDereferencer;
import javax.xml.crypto.URIReferenceException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dom.DOMURIReference;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.TransformException;
import javax.xml.crypto.dsig.TransformService;
import javax.xml.crypto.dsig.XMLSignContext;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLValidateContext;
import org.jcp.xml.dsig.internal.DigesterOutputStream;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMReference extends DOMStructure implements Reference, DOMURIReference {
    static final /* synthetic */ boolean $assertionsDisabled;
    static /* synthetic */ Class class$org$jcp$xml$dsig$internal$dom$DOMReference;
    private static Logger log;
    private static boolean useC14N11;
    private List allTransforms;
    private final Data appliedTransformData;
    private byte[] calcDigestValue;
    private Data derefData;
    private final DigestMethod digestMethod;
    private byte[] digestValue;
    private boolean digested;
    private InputStream dis;
    private Attr here;
    private final String id;
    private MessageDigest md;
    private Provider provider;
    private Element refElem;
    private final List transforms;
    private final String type;
    private final String uri;
    private boolean validated;
    private boolean validationStatus;

    static {
        if (class$org$jcp$xml$dsig$internal$dom$DOMReference == null) {
            class$org$jcp$xml$dsig$internal$dom$DOMReference = class$("org.jcp.xml.dsig.internal.dom.DOMReference");
        }
        $assertionsDisabled = true;
        useC14N11 = false;
        try {
            useC14N11 = Boolean.getBoolean("com.sun.org.apache.xml.internal.security.useC14N11");
        } catch (Exception e) {
        }
        log = Logger.getLogger("org.jcp.xml.dsig.internal.dom");
    }

    public DOMReference(String str, String str2, DigestMethod digestMethod, List list, String str3, Provider provider) {
        this(str, str2, digestMethod, null, null, list, str3, null, provider);
    }

    public DOMReference(String str, String str2, DigestMethod digestMethod, List list, Data data, List list2, String str3, Provider provider) {
        this(str, str2, digestMethod, list, data, list2, str3, null, provider);
    }

    public DOMReference(String str, String str2, DigestMethod digestMethod, List list, Data data, List list2, String str3, byte[] bArr, Provider provider) {
        this.digested = false;
        this.validated = false;
        if (digestMethod == null) {
            throw new NullPointerException("DigestMethod must be non-null");
        }
        this.allTransforms = new ArrayList();
        if (list != null) {
            ArrayList arrayList = new ArrayList(list);
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                if (!(arrayList.get(i) instanceof Transform)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("appliedTransforms[");
                    stringBuffer.append(i);
                    stringBuffer.append("] is not a valid type");
                    throw new ClassCastException(stringBuffer.toString());
                }
            }
            this.allTransforms = arrayList;
        }
        if (list2 == null) {
            this.transforms = Collections.EMPTY_LIST;
        } else {
            ArrayList arrayList2 = new ArrayList(list2);
            int size2 = arrayList2.size();
            for (int i2 = 0; i2 < size2; i2++) {
                if (!(arrayList2.get(i2) instanceof Transform)) {
                    StringBuffer stringBuffer2 = new StringBuffer();
                    stringBuffer2.append("transforms[");
                    stringBuffer2.append(i2);
                    stringBuffer2.append("] is not a valid type");
                    throw new ClassCastException(stringBuffer2.toString());
                }
            }
            this.transforms = arrayList2;
            this.allTransforms.addAll(arrayList2);
        }
        this.digestMethod = digestMethod;
        this.uri = str;
        if (str != null && !str.equals("")) {
            try {
                new URI(str);
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException(e.getMessage());
            }
        }
        this.type = str2;
        this.id = str3;
        if (bArr != null) {
            this.digestValue = (byte[]) bArr.clone();
            this.digested = true;
        }
        this.appliedTransformData = data;
        this.provider = provider;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    public DOMReference(Element element, XMLCryptoContext xMLCryptoContext, Provider provider) throws MarshalException {
        this.digested = false;
        this.validated = false;
        Element firstChildElement = DOMUtils.getFirstChildElement(element);
        ArrayList arrayList = new ArrayList(5);
        if (firstChildElement.getLocalName().equals("Transforms")) {
            for (Element firstChildElement2 = DOMUtils.getFirstChildElement(firstChildElement); firstChildElement2 != null; firstChildElement2 = DOMUtils.getNextSiblingElement(firstChildElement2)) {
                arrayList.add(new DOMTransform(firstChildElement2, xMLCryptoContext, provider));
            }
            firstChildElement = DOMUtils.getNextSiblingElement(firstChildElement);
        }
        this.digestMethod = DOMDigestMethod.unmarshal(firstChildElement);
        try {
            this.digestValue = Base64.decode(DOMUtils.getNextSiblingElement(firstChildElement));
            this.uri = DOMUtils.getAttributeValue(element, "URI");
            this.id = DOMUtils.getAttributeValue(element, "Id");
            this.type = DOMUtils.getAttributeValue(element, "Type");
            this.here = element.getAttributeNodeNS(null, "URI");
            this.refElem = element;
            this.transforms = arrayList;
            this.allTransforms = arrayList;
            this.appliedTransformData = null;
            this.provider = provider;
        } catch (Base64DecodingException e) {
            throw new MarshalException(e);
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private static Data copyDerefData(Data data) {
        Logger logger;
        Level level;
        StringBuffer stringBuffer;
        if (data instanceof ApacheData) {
            XMLSignatureInput xMLSignatureInput = ((ApacheData) data).getXMLSignatureInput();
            if (xMLSignatureInput.isNodeSet()) {
                try {
                    final Set nodeSet = xMLSignatureInput.getNodeSet();
                    return new NodeSetData() { // from class: org.jcp.xml.dsig.internal.dom.DOMReference.1
                        public Iterator iterator() {
                            return nodeSet.iterator();
                        }
                    };
                } catch (Exception e) {
                    e = e;
                    logger = log;
                    level = Level.WARNING;
                    stringBuffer = new StringBuffer();
                }
            } else {
                if (xMLSignatureInput.isElement()) {
                    return new DOMSubTreeData(xMLSignatureInput.getSubNode(), xMLSignatureInput.isExcludeComments());
                }
                if (xMLSignatureInput.isOctetStream() || xMLSignatureInput.isByteArray()) {
                    try {
                        return new OctetStreamData(xMLSignatureInput.getOctetStream(), xMLSignatureInput.getSourceURI(), xMLSignatureInput.getMIMEType());
                    } catch (IOException e2) {
                        e = e2;
                        logger = log;
                        level = Level.WARNING;
                        stringBuffer = new StringBuffer();
                    }
                }
            }
            stringBuffer.append("cannot cache dereferenced data: ");
            stringBuffer.append(e);
            logger.log(level, stringBuffer.toString());
            return null;
        }
        return data;
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    private Data dereference(XMLCryptoContext xMLCryptoContext) throws XMLSignatureException {
        URIDereferencer uRIDereferencer = xMLCryptoContext.getURIDereferencer();
        if (uRIDereferencer == null) {
            uRIDereferencer = DOMURIDereferencer.INSTANCE;
        }
        try {
            Data dataDereference = uRIDereferencer.dereference(this, xMLCryptoContext);
            if (log.isLoggable(Level.FINE)) {
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("URIDereferencer class name: ");
                stringBuffer.append(uRIDereferencer.getClass().getName());
                logger.log(level, stringBuffer.toString());
                Logger logger2 = log;
                Level level2 = Level.FINE;
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append("Data class name: ");
                stringBuffer2.append(dataDereference.getClass().getName());
                logger2.log(level2, stringBuffer2.toString());
            }
            return dataDereference;
        } catch (URIReferenceException e) {
            throw new XMLSignatureException(e);
        }
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    private byte[] transform(Data data, XMLCryptoContext xMLCryptoContext) throws MarshalException, XMLSignatureException, IOException {
        DigesterOutputStream digesterOutputStream;
        String str;
        TransformService transformService;
        XMLSignatureInput xMLSignatureInput;
        XMLSignatureInput xMLSignatureInput2;
        Element firstChildElement;
        if (this.md == null) {
            try {
                this.md = MessageDigest.getInstance(((DOMDigestMethod) this.digestMethod).getMessageDigestAlgorithm());
            } catch (NoSuchAlgorithmException e) {
                throw new XMLSignatureException(e);
            }
        }
        this.md.reset();
        Boolean bool = (Boolean) xMLCryptoContext.getProperty("javax.xml.crypto.dsig.cacheReference");
        if (bool == null || !bool.booleanValue()) {
            digesterOutputStream = new DigesterOutputStream(this.md);
        } else {
            this.derefData = copyDerefData(data);
            digesterOutputStream = new DigesterOutputStream(this.md, true);
        }
        UnsyncBufferedOutputStream unsyncBufferedOutputStream = new UnsyncBufferedOutputStream(digesterOutputStream);
        int size = this.transforms.size();
        boolean z = false;
        for (int i = 0; i < size; i++) {
            DOMTransform dOMTransform = (DOMTransform) this.transforms.get(i);
            if (i < size - 1) {
                try {
                    data = dOMTransform.transform(data, xMLCryptoContext);
                } catch (TransformException e2) {
                    throw new XMLSignatureException(e2);
                }
            } else {
                data = dOMTransform.transform(data, xMLCryptoContext, unsyncBufferedOutputStream);
            }
        }
        if (data != null) {
            try {
                boolean z2 = useC14N11;
                str = "http://www.w3.org/TR/2001/REC-xml-c14n-20010315";
                if (xMLCryptoContext instanceof XMLSignContext) {
                    if (z2) {
                        str = "http://www.w3.org/2006/12/xml-c14n11";
                    } else {
                        Boolean bool2 = (Boolean) xMLCryptoContext.getProperty("com.sun.org.apache.xml.internal.security.useC14N11");
                        if (bool2 != null && bool2.booleanValue()) {
                            z = true;
                        }
                        str = z ? "http://www.w3.org/2006/12/xml-c14n11" : "http://www.w3.org/TR/2001/REC-xml-c14n-20010315";
                        z2 = z;
                    }
                }
                if (data instanceof ApacheData) {
                    xMLSignatureInput2 = ((ApacheData) data).getXMLSignatureInput();
                } else {
                    if (data instanceof OctetStreamData) {
                        xMLSignatureInput = new XMLSignatureInput(((OctetStreamData) data).getOctetStream());
                    } else {
                        if (!(data instanceof NodeSetData)) {
                            throw new XMLSignatureException("unrecognized Data type");
                        }
                        try {
                            transformService = TransformService.getInstance(str, "DOM");
                        } catch (NoSuchAlgorithmException e3) {
                            transformService = TransformService.getInstance(str, "DOM", this.provider);
                        }
                        xMLSignatureInput = new XMLSignatureInput(transformService.transform(data, xMLCryptoContext).getOctetStream());
                    }
                    xMLSignatureInput2 = xMLSignatureInput;
                }
                if (!(xMLCryptoContext instanceof XMLSignContext) || !z2 || xMLSignatureInput2.isOctetStream() || xMLSignatureInput2.isOutputStreamSet()) {
                    xMLSignatureInput2.updateOutputStream(unsyncBufferedOutputStream);
                } else {
                    DOMTransform dOMTransform2 = new DOMTransform(TransformService.getInstance(str, "DOM"));
                    String signaturePrefix = DOMUtils.getSignaturePrefix(xMLCryptoContext);
                    if (this.allTransforms.isEmpty()) {
                        firstChildElement = DOMUtils.createElement(this.refElem.getOwnerDocument(), "Transforms", "http://www.w3.org/2000/09/xmldsig#", signaturePrefix);
                        Element element = this.refElem;
                        element.insertBefore(firstChildElement, DOMUtils.getFirstChildElement(element));
                    } else {
                        firstChildElement = DOMUtils.getFirstChildElement(this.refElem);
                    }
                    dOMTransform2.marshal(firstChildElement, signaturePrefix, (DOMCryptoContext) xMLCryptoContext);
                    this.allTransforms.add(dOMTransform2);
                    xMLSignatureInput2.updateOutputStream(unsyncBufferedOutputStream, true);
                }
            } catch (Exception e4) {
                throw new XMLSignatureException(e4);
            }
        }
        unsyncBufferedOutputStream.flush();
        if (bool != null && bool.booleanValue()) {
            this.dis = digesterOutputStream.getInputStream();
        }
        return digesterOutputStream.getDigestValue();
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.XMLSignatureException */
    public void digest(XMLSignContext xMLSignContext) throws MarshalException, DOMException, XMLSignatureException, IOException {
        Data dataDereference = this.appliedTransformData;
        if (dataDereference == null) {
            dataDereference = dereference(xMLSignContext);
        }
        byte[] bArrTransform = transform(dataDereference, xMLSignContext);
        this.digestValue = bArrTransform;
        String strEncode = Base64.encode(bArrTransform);
        if (log.isLoggable(Level.FINE)) {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Reference object uri = ");
            stringBuffer.append(this.uri);
            logger.log(level, stringBuffer.toString());
        }
        Element lastChildElement = DOMUtils.getLastChildElement(this.refElem);
        if (lastChildElement == null) {
            throw new XMLSignatureException("DigestValue element expected");
        }
        DOMUtils.removeAllChildren(lastChildElement);
        lastChildElement.appendChild(this.refElem.getOwnerDocument().createTextNode(strEncode));
        this.digested = true;
        if (log.isLoggable(Level.FINE)) {
            log.log(Level.FINE, "Reference digesting completed");
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Reference)) {
            return false;
        }
        Reference reference = (Reference) obj;
        String str = this.id;
        boolean zEquals = str == null ? reference.getId() == null : str.equals(reference.getId());
        String str2 = this.uri;
        boolean zEquals2 = str2 == null ? reference.getURI() == null : str2.equals(reference.getURI());
        String str3 = this.type;
        boolean zEquals3 = str3 == null ? reference.getType() == null : str3.equals(reference.getType());
        Arrays.equals(this.digestValue, reference.getDigestValue());
        return this.digestMethod.equals(reference.getDigestMethod()) && zEquals && zEquals2 && zEquals3 && this.allTransforms.equals(reference.getTransforms());
    }

    public byte[] getCalculatedDigestValue() {
        byte[] bArr = this.calcDigestValue;
        if (bArr == null) {
            return null;
        }
        return (byte[]) bArr.clone();
    }

    public Data getDereferencedData() {
        return this.derefData;
    }

    public InputStream getDigestInputStream() {
        return this.dis;
    }

    public DigestMethod getDigestMethod() {
        return this.digestMethod;
    }

    public byte[] getDigestValue() {
        byte[] bArr = this.digestValue;
        if (bArr == null) {
            return null;
        }
        return (byte[]) bArr.clone();
    }

    public Node getHere() {
        return this.here;
    }

    public String getId() {
        return this.id;
    }

    public List getTransforms() {
        return Collections.unmodifiableList(this.allTransforms);
    }

    public String getType() {
        return this.type;
    }

    public String getURI() {
        return this.uri;
    }

    public int hashCode() {
        if ($assertionsDisabled) {
            return 47;
        }
        throw new AssertionError("hashCode not designed");
    }

    boolean isDigested() {
        return this.digested;
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        if (log.isLoggable(Level.FINE)) {
            log.log(Level.FINE, "Marshalling Reference");
        }
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_REFERENCE, "http://www.w3.org/2000/09/xmldsig#", str);
        this.refElem = elementCreateElement;
        DOMUtils.setAttributeID(elementCreateElement, "Id", this.id);
        DOMUtils.setAttribute(this.refElem, "URI", this.uri);
        DOMUtils.setAttribute(this.refElem, "Type", this.type);
        if (!this.allTransforms.isEmpty()) {
            Element elementCreateElement2 = DOMUtils.createElement(ownerDocument, "Transforms", "http://www.w3.org/2000/09/xmldsig#", str);
            this.refElem.appendChild(elementCreateElement2);
            int size = this.allTransforms.size();
            for (int i = 0; i < size; i++) {
                ((DOMStructure) this.allTransforms.get(i)).marshal(elementCreateElement2, str, dOMCryptoContext);
            }
        }
        ((DOMDigestMethod) this.digestMethod).marshal(this.refElem, str, dOMCryptoContext);
        if (log.isLoggable(Level.FINE)) {
            log.log(Level.FINE, "Adding digestValueElem");
        }
        Element elementCreateElement3 = DOMUtils.createElement(ownerDocument, Constants._TAG_DIGESTVALUE, "http://www.w3.org/2000/09/xmldsig#", str);
        byte[] bArr = this.digestValue;
        if (bArr != null) {
            elementCreateElement3.appendChild(ownerDocument.createTextNode(Base64.encode(bArr)));
        }
        this.refElem.appendChild(elementCreateElement3);
        node.appendChild(this.refElem);
        this.here = this.refElem.getAttributeNodeNS(null, "URI");
    }

    public boolean validate(XMLValidateContext xMLValidateContext) throws XMLSignatureException {
        if (xMLValidateContext == null) {
            throw new NullPointerException("validateContext cannot be null");
        }
        if (this.validated) {
            return this.validationStatus;
        }
        this.calcDigestValue = transform(dereference(xMLValidateContext), xMLValidateContext);
        if (log.isLoggable(Level.FINE)) {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Expected digest: ");
            stringBuffer.append(Base64.encode(this.digestValue));
            logger.log(level, stringBuffer.toString());
            Logger logger2 = log;
            Level level2 = Level.FINE;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("Actual digest: ");
            stringBuffer2.append(Base64.encode(this.calcDigestValue));
            logger2.log(level2, stringBuffer2.toString());
        }
        boolean zEquals = Arrays.equals(this.digestValue, this.calcDigestValue);
        this.validationStatus = zEquals;
        this.validated = true;
        return zEquals;
    }
}
