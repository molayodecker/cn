package com.sun.org.apache.xml.internal.security.transforms;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.IOException;
import java.io.OutputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/* loaded from: classes2.dex */
public class Transforms extends SignatureElementProxy {
    public static final String TRANSFORM_BASE64_DECODE = "http://www.w3.org/2000/09/xmldsig#base64";
    public static final String TRANSFORM_C14N11_OMIT_COMMENTS = "http://www.w3.org/2006/12/xml-c14n11";
    public static final String TRANSFORM_C14N11_WITH_COMMENTS = "http://www.w3.org/2006/12/xml-c14n11#WithComments";
    public static final String TRANSFORM_C14N_EXCL_OMIT_COMMENTS = "http://www.w3.org/2001/10/xml-exc-c14n#";
    public static final String TRANSFORM_C14N_EXCL_WITH_COMMENTS = "http://www.w3.org/2001/10/xml-exc-c14n#WithComments";
    public static final String TRANSFORM_C14N_OMIT_COMMENTS = "http://www.w3.org/TR/2001/REC-xml-c14n-20010315";
    public static final String TRANSFORM_C14N_WITH_COMMENTS = "http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments";
    public static final String TRANSFORM_ENVELOPED_SIGNATURE = "http://www.w3.org/2000/09/xmldsig#enveloped-signature";
    public static final String TRANSFORM_XPATH = "http://www.w3.org/TR/1999/REC-xpath-19991116";
    public static final String TRANSFORM_XPATH2FILTER = "http://www.w3.org/2002/06/xmldsig-filter2";
    public static final String TRANSFORM_XPATH2FILTER04 = "http://www.w3.org/2002/04/xmldsig-filter2";
    public static final String TRANSFORM_XPATHFILTERCHGP = "http://www.nue.et-inf.uni-siegen.de/~geuer-pollmann/#xpathFilter";
    public static final String TRANSFORM_XPOINTER = "http://www.w3.org/TR/2001/WD-xptr-20010108";
    public static final String TRANSFORM_XSLT = "http://www.w3.org/TR/1999/REC-xslt-19991116";
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$transforms$Transforms;
    static Logger log;
    Element[] transforms;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$transforms$Transforms;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.transforms.Transforms");
            class$com$sun$org$apache$xml$internal$security$transforms$Transforms = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    protected Transforms() {
    }

    public Transforms(Document document) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public Transforms(Element element, String str) throws DOMException, XMLSecurityException {
        super(element, str);
        if (getLength() == 0) {
            throw new TransformationException("xml.WrongContent", new Object[]{Constants._TAG_TRANSFORM, "Transforms"});
        }
    }

    private void addTransform(Transform transform) {
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Transforms.addTransform(");
        stringBuffer.append(transform.getURI());
        stringBuffer.append(")");
        logger.log(level, stringBuffer.toString());
        this._constructionElement.appendChild(transform.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public void addTransform(String str) throws TransformationException {
        try {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Transforms.addTransform(");
            stringBuffer.append(str);
            stringBuffer.append(")");
            logger.log(level, stringBuffer.toString());
            addTransform(Transform.getInstance(this._doc, str));
        } catch (InvalidTransformException e) {
            throw new TransformationException("empty", e);
        }
    }

    public void addTransform(String str, Element element) throws TransformationException {
        try {
            Logger logger = log;
            Level level = Level.FINE;
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Transforms.addTransform(");
            stringBuffer.append(str);
            stringBuffer.append(")");
            logger.log(level, stringBuffer.toString());
            addTransform(Transform.getInstance(this._doc, str, element));
        } catch (InvalidTransformException e) {
            throw new TransformationException("empty", e);
        }
    }

    public void addTransform(String str, NodeList nodeList) throws TransformationException {
        try {
            addTransform(Transform.getInstance(this._doc, str, nodeList));
        } catch (InvalidTransformException e) {
            throw new TransformationException("empty", e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return "Transforms";
    }

    public int getLength() {
        if (this.transforms == null) {
            this.transforms = XMLUtils.selectDsNodes(this._constructionElement.getFirstChild(), Constants._TAG_TRANSFORM);
        }
        return this.transforms.length;
    }

    public Transform item(int i) throws TransformationException {
        try {
            if (this.transforms == null) {
                this.transforms = XMLUtils.selectDsNodes(this._constructionElement.getFirstChild(), Constants._TAG_TRANSFORM);
            }
            return new Transform(this.transforms[i], this._baseURI);
        } catch (XMLSecurityException e) {
            throw new TransformationException("empty", e);
        }
    }

    public XMLSignatureInput performTransforms(XMLSignatureInput xMLSignatureInput) throws TransformationException {
        return performTransforms(xMLSignatureInput, null);
    }

    public XMLSignatureInput performTransforms(XMLSignatureInput xMLSignatureInput, OutputStream outputStream) throws TransformationException {
        try {
            int length = getLength() - 1;
            for (int i = 0; i < length; i++) {
                Transform transformItem = item(i);
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Perform the (");
                stringBuffer.append(i);
                stringBuffer.append(")th ");
                stringBuffer.append(transformItem.getURI());
                stringBuffer.append(" transform");
                logger.log(level, stringBuffer.toString());
                xMLSignatureInput = transformItem.performTransform(xMLSignatureInput);
            }
            return length >= 0 ? item(length).performTransform(xMLSignatureInput, outputStream) : xMLSignatureInput;
        } catch (CanonicalizationException e) {
            throw new TransformationException("empty", e);
        } catch (InvalidCanonicalizerException e2) {
            throw new TransformationException("empty", e2);
        } catch (IOException e3) {
            throw new TransformationException("empty", e3);
        }
    }
}
