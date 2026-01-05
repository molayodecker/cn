package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import java.io.OutputStream;
import java.security.InvalidAlgorithmParameterException;
import java.security.spec.AlgorithmParameterSpec;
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
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes3.dex */
public abstract class ApacheTransform extends TransformService {
    private static Logger log;
    private Transform apacheTransform;
    protected Document ownerDoc;
    protected TransformParameterSpec params;
    protected Element transformElem;

    static {
        Init.init();
        log = Logger.getLogger("org.jcp.xml.dsig.internal.dom");
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.dsig.TransformException */
    private Data transformIt(Data data, XMLCryptoContext xMLCryptoContext, OutputStream outputStream) throws TransformException {
        XMLSignatureInput xMLSignatureInput;
        XMLSignatureInput xMLSignatureInput2;
        XMLSignatureInput xMLSignatureInputPerformTransform;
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
                    if (log.isLoggable(Level.FINE)) {
                        log.log(Level.FINE, "DOMSubTreeData = true");
                    }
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
            if (outputStream != null) {
                xMLSignatureInputPerformTransform = this.apacheTransform.performTransform(xMLSignatureInput2, outputStream);
                if (!xMLSignatureInputPerformTransform.isNodeSet() && !xMLSignatureInputPerformTransform.isElement()) {
                    return null;
                }
            } else {
                xMLSignatureInputPerformTransform = this.apacheTransform.performTransform(xMLSignatureInput2);
            }
            return xMLSignatureInputPerformTransform.isOctetStream() ? new ApacheOctetStreamData(xMLSignatureInputPerformTransform) : new ApacheNodeSetData(xMLSignatureInputPerformTransform);
        } catch (Exception e3) {
            throw new TransformException(e3);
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

    public Data transform(Data data, XMLCryptoContext xMLCryptoContext) throws TransformException {
        if (data != null) {
            return transformIt(data, xMLCryptoContext, (OutputStream) null);
        }
        throw new NullPointerException("data must not be null");
    }

    public Data transform(Data data, XMLCryptoContext xMLCryptoContext, OutputStream outputStream) throws TransformException {
        if (data == null) {
            throw new NullPointerException("data must not be null");
        }
        if (outputStream != null) {
            return transformIt(data, xMLCryptoContext, outputStream);
        }
        throw new NullPointerException("output stream must not be null");
    }
}
