package com.sun.org.apache.xml.internal.security.signature;

import com.sun.org.apache.xml.internal.security.algorithms.MessageDigestAlgorithm;
import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.transforms.InvalidTransformException;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.transforms.TransformationException;
import com.sun.org.apache.xml.internal.security.transforms.Transforms;
import com.sun.org.apache.xml.internal.security.transforms.params.InclusiveNamespaces;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.DigesterOutputStream;
import com.sun.org.apache.xml.internal.security.utils.IdResolver;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.UnsyncBufferedOutputStream;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolver;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class Reference extends SignatureElementProxy {
    public static final boolean CacheSignedNodes = false;
    public static final String MANIFEST_URI = "http://www.w3.org/2000/09/xmldsig#Manifest";
    public static final String OBJECT_URI = "http://www.w3.org/2000/09/xmldsig#Object";
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$signature$Reference;
    static Logger log;
    private static boolean useC14N11;
    Manifest _manifest;
    XMLSignatureInput _transformsOutput;
    private Element digestMethodElem;
    private Element digestValueElement;
    private Transforms transforms;

    static {
        useC14N11 = false;
        try {
            useC14N11 = Boolean.getBoolean("com.sun.org.apache.xml.internal.security.useC14N11");
        } catch (Exception e) {
        }
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$signature$Reference;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.signature.Reference");
            class$com$sun$org$apache$xml$internal$security$signature$Reference = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    protected Reference(Document document, String str, String str2, Manifest manifest, Transforms transforms, String str3) throws DOMException, XMLSignatureException {
        super(document);
        this._manifest = null;
        XMLUtils.addReturnToElement(this._constructionElement);
        this._baseURI = str;
        this._manifest = manifest;
        setURI(str2);
        if (transforms != null) {
            this.transforms = transforms;
            this._constructionElement.appendChild(transforms.getElement());
            XMLUtils.addReturnToElement(this._constructionElement);
        }
        this.digestMethodElem = MessageDigestAlgorithm.getInstance(this._doc, str3).getElement();
        this._constructionElement.appendChild(this.digestMethodElem);
        XMLUtils.addReturnToElement(this._constructionElement);
        this.digestValueElement = XMLUtils.createElementInSignatureSpace(this._doc, Constants._TAG_DIGESTVALUE);
        this._constructionElement.appendChild(this.digestValueElement);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    protected Reference(Element element, String str, Manifest manifest) throws XMLSecurityException {
        super(element, str);
        this._manifest = null;
        this._baseURI = str;
        Element nextElement = XMLUtils.getNextElement(element.getFirstChild());
        if ("Transforms".equals(nextElement.getLocalName()) && "http://www.w3.org/2000/09/xmldsig#".equals(nextElement.getNamespaceURI())) {
            this.transforms = new Transforms(nextElement, this._baseURI);
            nextElement = XMLUtils.getNextElement(nextElement.getNextSibling());
        }
        this.digestMethodElem = nextElement;
        this.digestValueElement = XMLUtils.getNextElement(nextElement.getNextSibling());
        this._manifest = manifest;
    }

    private byte[] calculateDigest(boolean z) throws IOException, XMLSignatureException {
        try {
            MessageDigestAlgorithm messageDigestAlgorithm = getMessageDigestAlgorithm();
            messageDigestAlgorithm.reset();
            DigesterOutputStream digesterOutputStream = new DigesterOutputStream(messageDigestAlgorithm);
            UnsyncBufferedOutputStream unsyncBufferedOutputStream = new UnsyncBufferedOutputStream(digesterOutputStream);
            XMLSignatureInput xMLSignatureInputDereferenceURIandPerformTransforms = dereferenceURIandPerformTransforms(unsyncBufferedOutputStream);
            if (!useC14N11 || z || xMLSignatureInputDereferenceURIandPerformTransforms.isOutputStreamSet() || xMLSignatureInputDereferenceURIandPerformTransforms.isOctetStream()) {
                xMLSignatureInputDereferenceURIandPerformTransforms.updateOutputStream(unsyncBufferedOutputStream);
            } else {
                if (this.transforms == null) {
                    this.transforms = new Transforms(this._doc);
                    this._constructionElement.insertBefore(this.transforms.getElement(), this.digestMethodElem);
                }
                this.transforms.addTransform("http://www.w3.org/2006/12/xml-c14n11");
                xMLSignatureInputDereferenceURIandPerformTransforms.updateOutputStream(unsyncBufferedOutputStream, true);
            }
            unsyncBufferedOutputStream.flush();
            return digesterOutputStream.getDigestValue();
        } catch (XMLSecurityException e) {
            throw new ReferenceNotInitializedException("empty", e);
        } catch (IOException e2) {
            throw new ReferenceNotInitializedException("empty", e2);
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private XMLSignatureInput getContentsAfterTransformation(XMLSignatureInput xMLSignatureInput, OutputStream outputStream) throws XMLSignatureException {
        try {
            Transforms transforms = getTransforms();
            if (transforms == null) {
                return xMLSignatureInput;
            }
            XMLSignatureInput xMLSignatureInputPerformTransforms = transforms.performTransforms(xMLSignatureInput, outputStream);
            this._transformsOutput = xMLSignatureInputPerformTransforms;
            return xMLSignatureInputPerformTransforms;
        } catch (CanonicalizationException e) {
            throw new XMLSignatureException("empty", e);
        } catch (InvalidCanonicalizerException e2) {
            throw new XMLSignatureException("empty", e2);
        } catch (TransformationException e3) {
            throw new XMLSignatureException("empty", e3);
        } catch (ResourceResolverException e4) {
            throw new XMLSignatureException("empty", e4);
        } catch (XMLSecurityException e5) {
            throw new XMLSignatureException("empty", e5);
        }
    }

    private void setDigestValueElement(byte[] bArr) {
        for (Node firstChild = this.digestValueElement.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            this.digestValueElement.removeChild(firstChild);
        }
        this.digestValueElement.appendChild(this._doc.createTextNode(Base64.encode(bArr)));
    }

    protected XMLSignatureInput dereferenceURIandPerformTransforms(OutputStream outputStream) throws XMLSignatureException {
        try {
            XMLSignatureInput contentsAfterTransformation = getContentsAfterTransformation(getContentsBeforeTransformation(), outputStream);
            this._transformsOutput = contentsAfterTransformation;
            return contentsAfterTransformation;
        } catch (XMLSecurityException e) {
            throw new ReferenceNotInitializedException("empty", e);
        }
    }

    public void generateDigestValue() throws XMLSignatureException {
        setDigestValueElement(calculateDigest(false));
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_REFERENCE;
    }

    public XMLSignatureInput getContentsAfterTransformation() throws XMLSignatureException {
        return getContentsAfterTransformation(getContentsBeforeTransformation(), null);
    }

    public XMLSignatureInput getContentsBeforeTransformation() throws DOMException, ReferenceNotInitializedException {
        try {
            String nodeValue = null;
            Attr attributeNodeNS = this._constructionElement.getAttributeNodeNS(null, "URI");
            if (attributeNodeNS != null) {
                nodeValue = attributeNodeNS.getNodeValue();
            }
            ResourceResolver resourceResolver = ResourceResolver.getInstance(attributeNodeNS, this._baseURI, this._manifest._perManifestResolvers);
            if (resourceResolver == null) {
                throw new ReferenceNotInitializedException("signature.Verification.Reference.NoInput", new Object[]{nodeValue});
            }
            resourceResolver.addProperties(this._manifest._resolverProperties);
            return resourceResolver.resolve(attributeNodeNS, this._baseURI);
        } catch (ResourceResolverException e) {
            throw new ReferenceNotInitializedException("empty", e);
        } catch (XMLSecurityException e2) {
            throw new ReferenceNotInitializedException("empty", e2);
        }
    }

    public byte[] getDigestValue() throws XMLSecurityException {
        Element element = this.digestValueElement;
        if (element != null) {
            return Base64.decode(element);
        }
        throw new XMLSecurityException("signature.Verification.NoSignatureElement", new Object[]{Constants._TAG_DIGESTVALUE, "http://www.w3.org/2000/09/xmldsig#"});
    }

    public String getHTMLRepresentation() throws DOMException, XMLSignatureException {
        try {
            XMLSignatureInput nodesetBeforeFirstCanonicalization = getNodesetBeforeFirstCanonicalization();
            Set hashSet = new HashSet();
            Transforms transforms = getTransforms();
            Transform transform = null;
            if (transforms != null) {
                for (int i = 0; i < transforms.getLength(); i++) {
                    Transform transformItem = transforms.item(i);
                    String uri = transformItem.getURI();
                    if (!uri.equals("http://www.w3.org/2001/10/xml-exc-c14n#") && !uri.equals("http://www.w3.org/2001/10/xml-exc-c14n#WithComments")) {
                    }
                    transform = transformItem;
                }
            }
            if (transform != null && transform.length("http://www.w3.org/2001/10/xml-exc-c14n#", InclusiveNamespaces._TAG_EC_INCLUSIVENAMESPACES) == 1) {
                hashSet = InclusiveNamespaces.prefixStr2Set(new InclusiveNamespaces(XMLUtils.selectNode(transform.getElement().getFirstChild(), "http://www.w3.org/2001/10/xml-exc-c14n#", InclusiveNamespaces._TAG_EC_INCLUSIVENAMESPACES, 0), getBaseURI()).getInclusiveNamespaces());
            }
            return nodesetBeforeFirstCanonicalization.getHTMLRepresentation(hashSet);
        } catch (InvalidTransformException e) {
            throw new XMLSignatureException("empty", e);
        } catch (TransformationException e2) {
            throw new XMLSignatureException("empty", e2);
        } catch (XMLSecurityException e3) {
            throw new XMLSignatureException("empty", e3);
        }
    }

    public String getId() {
        return this._constructionElement.getAttributeNS(null, "Id");
    }

    public MessageDigestAlgorithm getMessageDigestAlgorithm() throws XMLSignatureException {
        String attributeNS;
        Element element = this.digestMethodElem;
        if (element == null || (attributeNS = element.getAttributeNS(null, "Algorithm")) == null) {
            return null;
        }
        return MessageDigestAlgorithm.getInstance(this._doc, attributeNS);
    }

    public XMLSignatureInput getNodesetBeforeFirstCanonicalization() throws DOMException, XMLSignatureException {
        try {
            XMLSignatureInput contentsBeforeTransformation = getContentsBeforeTransformation();
            Transforms transforms = getTransforms();
            if (transforms == null) {
                return contentsBeforeTransformation;
            }
            XMLSignatureInput xMLSignatureInputPerformTransform = contentsBeforeTransformation;
            for (int i = 0; i < transforms.getLength(); i++) {
                Transform transformItem = transforms.item(i);
                String uri = transformItem.getURI();
                if (uri.equals("http://www.w3.org/2001/10/xml-exc-c14n#") || uri.equals("http://www.w3.org/2001/10/xml-exc-c14n#WithComments") || uri.equals("http://www.w3.org/TR/2001/REC-xml-c14n-20010315") || uri.equals("http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments")) {
                    break;
                }
                xMLSignatureInputPerformTransform = transformItem.performTransform(xMLSignatureInputPerformTransform, null);
            }
            xMLSignatureInputPerformTransform.setSourceURI(contentsBeforeTransformation.getSourceURI());
            return xMLSignatureInputPerformTransform;
        } catch (CanonicalizationException e) {
            throw new XMLSignatureException("empty", e);
        } catch (InvalidCanonicalizerException e2) {
            throw new XMLSignatureException("empty", e2);
        } catch (TransformationException e3) {
            throw new XMLSignatureException("empty", e3);
        } catch (ResourceResolverException e4) {
            throw new XMLSignatureException("empty", e4);
        } catch (XMLSecurityException e5) {
            throw new XMLSignatureException("empty", e5);
        } catch (IOException e6) {
            throw new XMLSignatureException("empty", e6);
        }
    }

    public byte[] getReferencedBytes() throws XMLSignatureException {
        try {
            return dereferenceURIandPerformTransforms(null).getBytes();
        } catch (CanonicalizationException e) {
            throw new ReferenceNotInitializedException("empty", e);
        } catch (IOException e2) {
            throw new ReferenceNotInitializedException("empty", e2);
        }
    }

    public Transforms getTransforms() throws XMLSecurityException {
        return this.transforms;
    }

    public XMLSignatureInput getTransformsInput() throws DOMException, ReferenceNotInitializedException {
        XMLSignatureInput contentsBeforeTransformation = getContentsBeforeTransformation();
        try {
            XMLSignatureInput xMLSignatureInput = new XMLSignatureInput(contentsBeforeTransformation.getBytes());
            xMLSignatureInput.setSourceURI(contentsBeforeTransformation.getSourceURI());
            return xMLSignatureInput;
        } catch (CanonicalizationException e) {
            throw new ReferenceNotInitializedException("empty", e);
        } catch (IOException e2) {
            throw new ReferenceNotInitializedException("empty", e2);
        }
    }

    public XMLSignatureInput getTransformsOutput() {
        return this._transformsOutput;
    }

    public String getType() {
        return this._constructionElement.getAttributeNS(null, "Type");
    }

    public String getURI() {
        return this._constructionElement.getAttributeNS(null, "URI");
    }

    public void setId(String str) {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Id", str);
            IdResolver.registerElementById(this._constructionElement, str);
        }
    }

    public void setType(String str) {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Type", str);
        }
    }

    public void setURI(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "URI", str);
        }
    }

    public boolean typeIsReferenceToManifest() {
        return MANIFEST_URI.equals(getType());
    }

    public boolean typeIsReferenceToObject() {
        return OBJECT_URI.equals(getType());
    }

    public boolean verify() throws XMLSecurityException {
        byte[] digestValue = getDigestValue();
        byte[] bArrCalculateDigest = calculateDigest(true);
        boolean zIsEqual = MessageDigestAlgorithm.isEqual(digestValue, bArrCalculateDigest);
        if (zIsEqual) {
            Logger logger = log;
            Level level = Level.INFO;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Verification successful for URI \"");
            stringBuffer.append(getURI());
            stringBuffer.append("\"");
            logger.log(level, stringBuffer.toString());
        } else {
            Logger logger2 = log;
            Level level2 = Level.WARNING;
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("Verification failed for URI \"");
            stringBuffer2.append(getURI());
            stringBuffer2.append("\"");
            logger2.log(level2, stringBuffer2.toString());
            Logger logger3 = log;
            Level level3 = Level.WARNING;
            StringBuffer stringBuffer3 = new StringBuffer();
            stringBuffer3.append("Expected Digest: ");
            stringBuffer3.append(Base64.encode(digestValue));
            logger3.log(level3, stringBuffer3.toString());
            Logger logger4 = log;
            Level level4 = Level.WARNING;
            StringBuffer stringBuffer4 = new StringBuffer();
            stringBuffer4.append("Actual Digest: ");
            stringBuffer4.append(Base64.encode(bArrCalculateDigest));
            logger4.log(level4, stringBuffer4.toString());
        }
        return zIsEqual;
    }
}
