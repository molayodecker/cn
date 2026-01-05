package com.sun.org.apache.xml.internal.security.transforms.implementations;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.transforms.TransformSpi;
import com.sun.org.apache.xml.internal.security.transforms.TransformationException;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.OutputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.Text;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public class TransformBase64Decode extends TransformSpi {
    public static final String implementedTransformURI = "http://www.w3.org/2000/09/xmldsig#base64";

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected String engineGetURI() {
        return "http://www.w3.org/2000/09/xmldsig#base64";
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, Transform transform) throws CanonicalizationException, IOException, TransformationException {
        return enginePerformTransform(xMLSignatureInput, null, transform);
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, OutputStream outputStream, Transform transform) throws CanonicalizationException, IOException, TransformationException {
        try {
            if (xMLSignatureInput.isElement()) {
                Node subNode = xMLSignatureInput.getSubNode();
                if (xMLSignatureInput.getSubNode().getNodeType() == 3) {
                    subNode = subNode.getParentNode();
                }
                StringBuffer stringBuffer = new StringBuffer();
                traverseElement((Element) subNode, stringBuffer);
                if (outputStream == null) {
                    return new XMLSignatureInput(Base64.decode(stringBuffer.toString()));
                }
                Base64.decode(stringBuffer.toString(), outputStream);
                XMLSignatureInput xMLSignatureInput2 = new XMLSignatureInput((byte[]) null);
                xMLSignatureInput2.setOutputStream(outputStream);
                return xMLSignatureInput2;
            }
            if (!xMLSignatureInput.isOctetStream() && !xMLSignatureInput.isNodeSet()) {
                try {
                    try {
                        Element documentElement = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xMLSignatureInput.getOctetStream()).getDocumentElement();
                        StringBuffer stringBuffer2 = new StringBuffer();
                        traverseElement(documentElement, stringBuffer2);
                        return new XMLSignatureInput(Base64.decode(stringBuffer2.toString()));
                    } catch (ParserConfigurationException e) {
                        throw new TransformationException("c14n.Canonicalizer.Exception", e);
                    }
                } catch (SAXException e2) {
                    throw new TransformationException("SAX exception", e2);
                }
            }
            if (outputStream == null) {
                return new XMLSignatureInput(Base64.decode(xMLSignatureInput.getBytes()));
            }
            if (xMLSignatureInput.isByteArray() || xMLSignatureInput.isNodeSet()) {
                Base64.decode(xMLSignatureInput.getBytes(), outputStream);
            } else {
                Base64.decode(new BufferedInputStream(xMLSignatureInput.getOctetStreamReal()), outputStream);
            }
            XMLSignatureInput xMLSignatureInput3 = new XMLSignatureInput((byte[]) null);
            xMLSignatureInput3.setOutputStream(outputStream);
            return xMLSignatureInput3;
        } catch (Base64DecodingException e3) {
            throw new TransformationException("Base64Decoding", e3);
        }
    }

    void traverseElement(Element element, StringBuffer stringBuffer) {
        for (Node firstChild = element.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            switch (firstChild.getNodeType()) {
                case 1:
                    traverseElement((Element) firstChild, stringBuffer);
                    break;
                case 3:
                    stringBuffer.append(((Text) firstChild).getData());
                    break;
            }
        }
    }
}
