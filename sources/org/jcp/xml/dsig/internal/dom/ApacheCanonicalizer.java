package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.security.InvalidAlgorithmParameterException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.NodeSetData;
import javax.xml.crypto.OctetStreamData;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.TransformException;
import javax.xml.crypto.dsig.TransformService;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes3.dex */
public abstract class ApacheCanonicalizer extends TransformService {
    private static Logger log;
    protected Canonicalizer apacheCanonicalizer;
    private Transform apacheTransform;
    protected String inclusiveNamespaces;
    protected Document ownerDoc;
    protected C14NMethodParameterSpec params;
    protected Element transformElem;

    static {
        Init.init();
        log = Logger.getLogger("org.jcp.xml.dsig.internal.dom");
    }

    public Data canonicalize(Data data, XMLCryptoContext xMLCryptoContext) throws TransformException {
        return canonicalize(data, xMLCryptoContext, null);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.TransformException */
    public Data canonicalize(Data data, XMLCryptoContext xMLCryptoContext, OutputStream outputStream) throws TransformException {
        Set nodeSet;
        if (this.apacheCanonicalizer == null) {
            try {
                this.apacheCanonicalizer = Canonicalizer.getInstance(getAlgorithm());
                if (log.isLoggable(Level.FINE)) {
                    Logger logger = log;
                    Level level = Level.FINE;
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("Created canonicalizer for algorithm: ");
                    stringBuffer.append(getAlgorithm());
                    logger.log(level, stringBuffer.toString());
                }
            } catch (InvalidCanonicalizerException e) {
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append("Couldn't find Canonicalizer for: ");
                stringBuffer2.append(getAlgorithm());
                stringBuffer2.append(": ");
                stringBuffer2.append(e.getMessage());
                throw new TransformException(stringBuffer2.toString(), e);
            }
        }
        Canonicalizer canonicalizer = this.apacheCanonicalizer;
        if (outputStream == null) {
            outputStream = new ByteArrayOutputStream();
        }
        canonicalizer.setWriter(outputStream);
        try {
            if (data instanceof ApacheData) {
                XMLSignatureInput xMLSignatureInput = ((ApacheData) data).getXMLSignatureInput();
                if (xMLSignatureInput.isElement()) {
                    return this.inclusiveNamespaces != null ? new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalizeSubtree(xMLSignatureInput.getSubNode(), this.inclusiveNamespaces))) : new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalizeSubtree(xMLSignatureInput.getSubNode())));
                }
                if (!xMLSignatureInput.isNodeSet()) {
                    return new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalize(Utils.readBytesFromStream(xMLSignatureInput.getOctetStream()))));
                }
                nodeSet = xMLSignatureInput.getNodeSet();
            } else {
                if (data instanceof DOMSubTreeData) {
                    DOMSubTreeData dOMSubTreeData = (DOMSubTreeData) data;
                    return this.inclusiveNamespaces != null ? new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalizeSubtree(dOMSubTreeData.getRoot(), this.inclusiveNamespaces))) : new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalizeSubtree(dOMSubTreeData.getRoot())));
                }
                if (!(data instanceof NodeSetData)) {
                    return new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalize(Utils.readBytesFromStream(((OctetStreamData) data).getOctetStream()))));
                }
                nodeSet = Utils.toNodeSet(((NodeSetData) data).iterator());
                if (log.isLoggable(Level.FINE)) {
                    Logger logger2 = log;
                    Level level2 = Level.FINE;
                    StringBuffer stringBuffer3 = new StringBuffer();
                    stringBuffer3.append("Canonicalizing ");
                    stringBuffer3.append(nodeSet.size());
                    stringBuffer3.append(" nodes");
                    logger2.log(level2, stringBuffer3.toString());
                }
            }
            return this.inclusiveNamespaces != null ? new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalizeXPathNodeSet(nodeSet, this.inclusiveNamespaces))) : new OctetStreamData(new ByteArrayInputStream(this.apacheCanonicalizer.canonicalizeXPathNodeSet(nodeSet)));
        } catch (Exception e2) {
            throw new TransformException(e2);
        }
    }

    public final AlgorithmParameterSpec getParameterSpec() {
        return this.params;
    }

    public void init(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws InvalidAlgorithmParameterException {
        if (xMLCryptoContext != null && !(xMLCryptoContext instanceof DOMCryptoContext)) {
            throw new ClassCastException("context must be of type DOMCryptoContext");
        }
        Element element = (Element) ((javax.xml.crypto.dom.DOMStructure) xMLStructure).getNode();
        this.transformElem = element;
        this.ownerDoc = DOMUtils.getOwnerDocument(element);
    }

    public final boolean isFeatureSupported(String str) {
        if (str != null) {
            return false;
        }
        throw new NullPointerException();
    }

    public void marshalParams(XMLStructure xMLStructure, XMLCryptoContext xMLCryptoContext) throws MarshalException {
        if (xMLCryptoContext != null && !(xMLCryptoContext instanceof DOMCryptoContext)) {
            throw new ClassCastException("context must be of type DOMCryptoContext");
        }
        Element element = (Element) ((javax.xml.crypto.dom.DOMStructure) xMLStructure).getNode();
        this.transformElem = element;
        this.ownerDoc = DOMUtils.getOwnerDocument(element);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.TransformException */
    public Data transform(Data data, XMLCryptoContext xMLCryptoContext, OutputStream outputStream) throws TransformException {
        XMLSignatureInput xMLSignatureInput;
        XMLSignatureInput xMLSignatureInput2;
        if (data == null) {
            throw new NullPointerException("data must not be null");
        }
        if (outputStream == null) {
            throw new NullPointerException("output stream must not be null");
        }
        Document document = this.ownerDoc;
        if (document == null) {
            throw new TransformException("transform must be marshalled");
        }
        if (this.apacheTransform == null) {
            try {
                Transform transform = Transform.getInstance(document, getAlgorithm(), this.transformElem.getChildNodes());
                this.apacheTransform = transform;
                transform.setElement(this.transformElem, xMLCryptoContext.getBaseURI());
                if (log.isLoggable(Level.FINE)) {
                    Logger logger = log;
                    Level level = Level.FINE;
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("Created transform for algorithm: ");
                    stringBuffer.append(getAlgorithm());
                    logger.log(level, stringBuffer.toString());
                }
            } catch (Exception e) {
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append("Couldn't find Transform for: ");
                stringBuffer2.append(getAlgorithm());
                throw new TransformException(stringBuffer2.toString(), e);
            }
        }
        if (data instanceof ApacheData) {
            if (log.isLoggable(Level.FINE)) {
                log.log(Level.FINE, "ApacheData = true");
            }
            xMLSignatureInput2 = ((ApacheData) data).getXMLSignatureInput();
        } else {
            if (data instanceof NodeSetData) {
                if (log.isLoggable(Level.FINE)) {
                    log.log(Level.FINE, "isNodeSet() = true");
                }
                if (data instanceof DOMSubTreeData) {
                    DOMSubTreeData dOMSubTreeData = (DOMSubTreeData) data;
                    xMLSignatureInput = new XMLSignatureInput(dOMSubTreeData.getRoot());
                    xMLSignatureInput.setExcludeComments(dOMSubTreeData.excludeComments());
                } else {
                    xMLSignatureInput = new XMLSignatureInput(Utils.toNodeSet(((NodeSetData) data).iterator()));
                }
            } else {
                if (log.isLoggable(Level.FINE)) {
                    log.log(Level.FINE, "isNodeSet() = false");
                }
                try {
                    xMLSignatureInput = new XMLSignatureInput(((OctetStreamData) data).getOctetStream());
                } catch (Exception e2) {
                    throw new TransformException(e2);
                }
            }
            xMLSignatureInput2 = xMLSignatureInput;
        }
        try {
            XMLSignatureInput xMLSignatureInputPerformTransform = this.apacheTransform.performTransform(xMLSignatureInput2, outputStream);
            if (xMLSignatureInputPerformTransform.isNodeSet() || xMLSignatureInputPerformTransform.isElement()) {
                return xMLSignatureInputPerformTransform.isOctetStream() ? new ApacheOctetStreamData(xMLSignatureInputPerformTransform) : new ApacheNodeSetData(xMLSignatureInputPerformTransform);
            }
            return null;
        } catch (Exception e3) {
            throw new TransformException(e3);
        }
    }
}
