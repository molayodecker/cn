package com.sun.org.apache.xml.internal.security.transforms;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.exceptions.AlgorithmAlreadyRegisteredException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.HelperNodeList;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public final class Transform extends SignatureElementProxy {
    static boolean _alreadyInitialized;
    static Map _transformHash;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$transforms$Transform;
    static HashMap classesHash;
    static Logger log;
    protected TransformSpi transformSpi;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$transforms$Transform;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.transforms.Transform");
            class$com$sun$org$apache$xml$internal$security$transforms$Transform = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        _alreadyInitialized = false;
        _transformHash = null;
        classesHash = new HashMap();
    }

    public Transform(Document document, String str, NodeList nodeList) throws DOMException, InvalidTransformException {
        super(document);
        this.transformSpi = null;
        this._constructionElement.setAttributeNS(null, "Algorithm", str);
        TransformSpi implementingClass = getImplementingClass(str);
        this.transformSpi = implementingClass;
        if (implementingClass == null) {
            throw new InvalidTransformException("signature.Transform.UnknownTransform", new Object[]{str});
        }
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Create URI \"");
        stringBuffer.append(str);
        stringBuffer.append("\" class \"");
        stringBuffer.append(this.transformSpi.getClass());
        stringBuffer.append("\"");
        logger.log(level, stringBuffer.toString());
        Logger logger2 = log;
        Level level2 = Level.FINE;
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append("The NodeList is ");
        stringBuffer2.append(nodeList);
        logger2.log(level2, stringBuffer2.toString());
        if (nodeList != null) {
            for (int i = 0; i < nodeList.getLength(); i++) {
                this._constructionElement.appendChild(nodeList.item(i).cloneNode(true));
            }
        }
    }

    public Transform(Element element, String str) throws DOMException, XMLSecurityException {
        super(element, str);
        this.transformSpi = null;
        String attributeNS = element.getAttributeNS(null, "Algorithm");
        if (attributeNS == null || attributeNS.length() == 0) {
            throw new TransformationException("xml.WrongContent", new Object[]{"Algorithm", Constants._TAG_TRANSFORM});
        }
        TransformSpi implementingClass = getImplementingClass(attributeNS);
        this.transformSpi = implementingClass;
        if (implementingClass == null) {
            throw new InvalidTransformException("signature.Transform.UnknownTransform", new Object[]{attributeNS});
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private static TransformSpi getImplementingClass(String str) throws InvalidTransformException {
        try {
            Object obj = classesHash.get(str);
            if (obj != null) {
                return (TransformSpi) obj;
            }
            Class cls = (Class) _transformHash.get(str);
            if (cls == null) {
                return null;
            }
            TransformSpi transformSpi = (TransformSpi) cls.newInstance();
            classesHash.put(str, transformSpi);
            return transformSpi;
        } catch (IllegalAccessException e) {
            throw new InvalidTransformException("signature.Transform.UnknownTransform", new Object[]{str}, e);
        } catch (InstantiationException e2) {
            throw new InvalidTransformException("signature.Transform.UnknownTransform", new Object[]{str}, e2);
        }
    }

    public static final Transform getInstance(Document document, String str) throws InvalidTransformException {
        return getInstance(document, str, (NodeList) null);
    }

    public static final Transform getInstance(Document document, String str, Element element) throws InvalidTransformException, IllegalArgumentException {
        HelperNodeList helperNodeList = new HelperNodeList();
        XMLUtils.addReturnToElement(document, helperNodeList);
        helperNodeList.appendChild(element);
        XMLUtils.addReturnToElement(document, helperNodeList);
        return getInstance(document, str, helperNodeList);
    }

    public static final Transform getInstance(Document document, String str, NodeList nodeList) throws InvalidTransformException {
        return new Transform(document, str, nodeList);
    }

    public static void init() {
        if (_alreadyInitialized) {
            return;
        }
        _transformHash = new HashMap(10);
        _alreadyInitialized = true;
    }

    public static void register(String str, String str2) throws AlgorithmAlreadyRegisteredException {
        try {
            TransformSpi implementingClass = getImplementingClass(str);
            if (implementingClass != null) {
                throw new AlgorithmAlreadyRegisteredException("algorithm.alreadyRegistered", new Object[]{str, implementingClass});
            }
            try {
                _transformHash.put(str, Class.forName(str2));
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
        } catch (InvalidTransformException e2) {
            throw new AlgorithmAlreadyRegisteredException("algorithm.alreadyRegistered", new Object[]{str, null});
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_TRANSFORM;
    }

    public final String getURI() {
        return this._constructionElement.getAttributeNS(null, "Algorithm");
    }

    public XMLSignatureInput performTransform(XMLSignatureInput xMLSignatureInput) throws CanonicalizationException, IOException, InvalidCanonicalizerException, TransformationException {
        try {
            return this.transformSpi.enginePerformTransform(xMLSignatureInput, this);
        } catch (ParserConfigurationException e) {
            throw new CanonicalizationException("signature.Transform.ErrorDuringTransform", new Object[]{getURI(), "ParserConfigurationException"}, e);
        } catch (SAXException e2) {
            throw new CanonicalizationException("signature.Transform.ErrorDuringTransform", new Object[]{getURI(), "SAXException"}, e2);
        }
    }

    public XMLSignatureInput performTransform(XMLSignatureInput xMLSignatureInput, OutputStream outputStream) throws CanonicalizationException, IOException, InvalidCanonicalizerException, TransformationException {
        try {
            return this.transformSpi.enginePerformTransform(xMLSignatureInput, outputStream, this);
        } catch (ParserConfigurationException e) {
            throw new CanonicalizationException("signature.Transform.ErrorDuringTransform", new Object[]{getURI(), "ParserConfigurationException"}, e);
        } catch (SAXException e2) {
            throw new CanonicalizationException("signature.Transform.ErrorDuringTransform", new Object[]{getURI(), "SAXException"}, e2);
        }
    }
}
