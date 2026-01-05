package com.sun.org.apache.xml.internal.security.c14n;

import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public abstract class CanonicalizerSpi {
    protected boolean reset = false;

    public byte[] engineCanonicalize(byte[] bArr) throws CanonicalizationException, ParserConfigurationException, SAXException, IOException {
        InputSource inputSource = new InputSource(new ByteArrayInputStream(bArr));
        DocumentBuilderFactory documentBuilderFactoryNewInstance = DocumentBuilderFactory.newInstance();
        documentBuilderFactoryNewInstance.setNamespaceAware(true);
        return engineCanonicalizeSubTree(documentBuilderFactoryNewInstance.newDocumentBuilder().parse(inputSource));
    }

    public abstract byte[] engineCanonicalizeSubTree(Node node) throws CanonicalizationException;

    public abstract byte[] engineCanonicalizeSubTree(Node node, String str) throws CanonicalizationException;

    public abstract byte[] engineCanonicalizeXPathNodeSet(Set set) throws CanonicalizationException;

    public abstract byte[] engineCanonicalizeXPathNodeSet(Set set, String str) throws CanonicalizationException;

    public byte[] engineCanonicalizeXPathNodeSet(NodeList nodeList) throws CanonicalizationException {
        return engineCanonicalizeXPathNodeSet(XMLUtils.convertNodelistToSet(nodeList));
    }

    public byte[] engineCanonicalizeXPathNodeSet(NodeList nodeList, String str) throws CanonicalizationException {
        return engineCanonicalizeXPathNodeSet(XMLUtils.convertNodelistToSet(nodeList), str);
    }

    public abstract boolean engineGetIncludeComments();

    public abstract String engineGetURI();

    public abstract void setWriter(OutputStream outputStream);
}
