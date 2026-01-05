package com.sun.org.apache.xml.internal.security.signature;

import com.sun.org.apache.xml.internal.security.algorithms.SignatureAlgorithm;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.transforms.params.InclusiveNamespaces;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public class SignedInfo extends Manifest {
    private byte[] _c14nizedBytes;
    private SignatureAlgorithm _signatureAlgorithm;
    private Element c14nMethod;
    private Element signatureMethod;

    public SignedInfo(Document document) throws XMLSecurityException {
        this(document, "http://www.w3.org/2000/09/xmldsig#dsa-sha1", "http://www.w3.org/TR/2001/REC-xml-c14n-20010315");
    }

    public SignedInfo(Document document, String str, int i, String str2) throws DOMException, XMLSecurityException {
        super(document);
        this._signatureAlgorithm = null;
        this._c14nizedBytes = null;
        Element elementCreateElementInSignatureSpace = XMLUtils.createElementInSignatureSpace(this._doc, Constants._TAG_CANONICALIZATIONMETHOD);
        this.c14nMethod = elementCreateElementInSignatureSpace;
        elementCreateElementInSignatureSpace.setAttributeNS(null, "Algorithm", str2);
        this._constructionElement.appendChild(this.c14nMethod);
        XMLUtils.addReturnToElement(this._constructionElement);
        this._signatureAlgorithm = i > 0 ? new SignatureAlgorithm(this._doc, str, i) : new SignatureAlgorithm(this._doc, str);
        this.signatureMethod = this._signatureAlgorithm.getElement();
        this._constructionElement.appendChild(this.signatureMethod);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public SignedInfo(Document document, String str, String str2) throws XMLSecurityException {
        this(document, str, 0, str2);
    }

    public SignedInfo(Document document, Element element, Element element2) throws XMLSecurityException {
        super(document);
        this._signatureAlgorithm = null;
        this._c14nizedBytes = null;
        this.c14nMethod = element2;
        this._constructionElement.appendChild(this.c14nMethod);
        XMLUtils.addReturnToElement(this._constructionElement);
        SignatureAlgorithm signatureAlgorithm = new SignatureAlgorithm(element, (String) null);
        this._signatureAlgorithm = signatureAlgorithm;
        this.signatureMethod = signatureAlgorithm.getElement();
        this._constructionElement.appendChild(this.signatureMethod);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public SignedInfo(Element element, String str) throws SAXException, DOMException, IOException, XMLSecurityException {
        super(element, str);
        this._signatureAlgorithm = null;
        this._c14nizedBytes = null;
        this.c14nMethod = XMLUtils.getNextElement(element.getFirstChild());
        String canonicalizationMethodURI = getCanonicalizationMethodURI();
        if (!canonicalizationMethodURI.equals("http://www.w3.org/TR/2001/REC-xml-c14n-20010315") && !canonicalizationMethodURI.equals("http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments") && !canonicalizationMethodURI.equals("http://www.w3.org/2001/10/xml-exc-c14n#") && !canonicalizationMethodURI.equals("http://www.w3.org/2001/10/xml-exc-c14n#WithComments")) {
            try {
                this._c14nizedBytes = Canonicalizer.getInstance(getCanonicalizationMethodURI()).canonicalizeSubtree(this._constructionElement);
                DocumentBuilderFactory documentBuilderFactoryNewInstance = DocumentBuilderFactory.newInstance();
                documentBuilderFactoryNewInstance.setNamespaceAware(true);
                Node nodeImportNode = this._doc.importNode(documentBuilderFactoryNewInstance.newDocumentBuilder().parse(new ByteArrayInputStream(this._c14nizedBytes)).getDocumentElement(), true);
                this._constructionElement.getParentNode().replaceChild(nodeImportNode, this._constructionElement);
                this._constructionElement = (Element) nodeImportNode;
            } catch (IOException e) {
                throw new XMLSecurityException("empty", e);
            } catch (ParserConfigurationException e2) {
                throw new XMLSecurityException("empty", e2);
            } catch (SAXException e3) {
                throw new XMLSecurityException("empty", e3);
            }
        }
        this.signatureMethod = XMLUtils.getNextElement(this.c14nMethod.getNextSibling());
        this._signatureAlgorithm = new SignatureAlgorithm(this.signatureMethod, getBaseURI());
    }

    public SecretKey createSecretKey(byte[] bArr) {
        return new SecretKeySpec(bArr, this._signatureAlgorithm.getJCEAlgorithmString());
    }

    @Override // com.sun.org.apache.xml.internal.security.signature.Manifest, com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_SIGNEDINFO;
    }

    public String getCanonicalizationMethodURI() {
        return this.c14nMethod.getAttributeNS(null, "Algorithm");
    }

    public byte[] getCanonicalizedOctetStream() throws XMLSecurityException {
        if (this._c14nizedBytes == null) {
            this._c14nizedBytes = Canonicalizer.getInstance(getCanonicalizationMethodURI()).canonicalizeSubtree(this._constructionElement);
        }
        byte[] bArr = this._c14nizedBytes;
        int length = bArr.length;
        byte[] bArr2 = new byte[length];
        System.arraycopy(bArr, 0, bArr2, 0, length);
        return bArr2;
    }

    public String getInclusiveNamespaces() throws DOMException {
        Element nextElement;
        String attributeNS = this.c14nMethod.getAttributeNS(null, "Algorithm");
        if ((attributeNS.equals("http://www.w3.org/2001/10/xml-exc-c14n#") || attributeNS.equals("http://www.w3.org/2001/10/xml-exc-c14n#WithComments")) && (nextElement = XMLUtils.getNextElement(this.c14nMethod.getFirstChild())) != null) {
            try {
                return new InclusiveNamespaces(nextElement, "http://www.w3.org/2001/10/xml-exc-c14n#").getInclusiveNamespaces();
            } catch (XMLSecurityException e) {
            }
        }
        return null;
    }

    protected SignatureAlgorithm getSignatureAlgorithm() {
        return this._signatureAlgorithm;
    }

    public Element getSignatureMethodElement() {
        return this.signatureMethod;
    }

    public String getSignatureMethodURI() {
        Element signatureMethodElement = getSignatureMethodElement();
        if (signatureMethodElement != null) {
            return signatureMethodElement.getAttributeNS(null, "Algorithm");
        }
        return null;
    }

    public void signInOctectStream(OutputStream outputStream) throws DOMException, IOException, XMLSecurityException {
        byte[] bArr = this._c14nizedBytes;
        if (bArr != null) {
            try {
                outputStream.write(bArr);
                return;
            } catch (IOException e) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("");
                stringBuffer.append(e);
                throw new RuntimeException(stringBuffer.toString());
            }
        }
        Canonicalizer canonicalizer = Canonicalizer.getInstance(getCanonicalizationMethodURI());
        canonicalizer.setWriter(outputStream);
        String inclusiveNamespaces = getInclusiveNamespaces();
        if (inclusiveNamespaces == null) {
            canonicalizer.canonicalizeSubtree(this._constructionElement);
        } else {
            canonicalizer.canonicalizeSubtree(this._constructionElement, inclusiveNamespaces);
        }
    }

    public boolean verify() throws XMLSecurityException {
        return super.verifyReferences(false);
    }

    public boolean verify(boolean z) throws XMLSecurityException {
        return super.verifyReferences(z);
    }
}
