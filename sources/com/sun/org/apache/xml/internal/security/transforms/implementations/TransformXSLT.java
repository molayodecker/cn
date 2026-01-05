package com.sun.org.apache.xml.internal.security.transforms.implementations;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.transforms.TransformSpi;
import com.sun.org.apache.xml.internal.security.transforms.TransformationException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class TransformXSLT extends TransformSpi {
    static final String XSLTSTYLESHEET = "stylesheet";
    static final String XSLTSpecNS = "http://www.w3.org/1999/XSL/Transform";
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$transforms$implementations$TransformXSLT = null;
    static /* synthetic */ Class class$java$lang$String = null;
    static final String defaultXSLTSpecNSprefix = "xslt";
    public static final String implementedTransformURI = "http://www.w3.org/TR/1999/REC-xslt-19991116";
    static Logger log;
    private static Class xClass;

    static {
        xClass = null;
        try {
            xClass = Class.forName("javax.xml.XMLConstants");
        } catch (Exception e) {
        }
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$transforms$implementations$TransformXSLT;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.transforms.implementations.TransformXSLT");
            class$com$sun$org$apache$xml$internal$security$transforms$implementations$TransformXSLT = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected String engineGetURI() {
        return "http://www.w3.org/TR/1999/REC-xslt-19991116";
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, Transform transform) throws IOException, TransformationException {
        return enginePerformTransform(xMLSignatureInput, null, transform);
    }

    @Override // com.sun.org.apache.xml.internal.security.transforms.TransformSpi
    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, OutputStream outputStream, Transform transform) throws Throwable {
        if (xClass == null) {
            throw new TransformationException("generic.EmptyMessage", new Object[]{"SECURE_PROCESSING_FEATURE not supported"});
        }
        try {
            Element elementSelectNode = XMLUtils.selectNode(transform.getElement().getFirstChild(), XSLTSpecNS, XSLTSTYLESHEET, 0);
            if (elementSelectNode == null) {
                throw new TransformationException("xml.WrongContent", new Object[]{"xslt:stylesheet", Constants._TAG_TRANSFORM});
            }
            TransformerFactory transformerFactoryNewInstance = TransformerFactory.newInstance();
            Class<?> cls = transformerFactoryNewInstance.getClass();
            Class<?>[] clsArr = new Class[2];
            Class<?> clsClass$ = class$java$lang$String;
            if (clsClass$ == null) {
                clsClass$ = class$("java.lang.String");
                class$java$lang$String = clsClass$;
            }
            clsArr[0] = clsClass$;
            clsArr[1] = Boolean.TYPE;
            cls.getMethod("setFeature", clsArr).invoke(transformerFactoryNewInstance, "http://javax.xml.XMLConstants/feature/secure-processing", Boolean.TRUE);
            StreamSource streamSource = new StreamSource(new ByteArrayInputStream(xMLSignatureInput.getBytes()));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            transformerFactoryNewInstance.newTransformer().transform(new DOMSource(elementSelectNode), new StreamResult(byteArrayOutputStream));
            Transformer transformerNewTransformer = transformerFactoryNewInstance.newTransformer(new StreamSource(new ByteArrayInputStream(byteArrayOutputStream.toByteArray())));
            try {
                transformerNewTransformer.setOutputProperty("{http://xml.apache.org/xalan}line-separator", "\n");
            } catch (Exception e) {
                Logger logger = log;
                Level level = Level.WARNING;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("Unable to set Xalan line-separator property: ");
                stringBuffer.append(e.getMessage());
                logger.log(level, stringBuffer.toString());
            }
            if (outputStream == null) {
                ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
                transformerNewTransformer.transform(streamSource, new StreamResult(byteArrayOutputStream2));
                return new XMLSignatureInput(byteArrayOutputStream2.toByteArray());
            }
            transformerNewTransformer.transform(streamSource, new StreamResult(outputStream));
            XMLSignatureInput xMLSignatureInput2 = new XMLSignatureInput((byte[]) null);
            xMLSignatureInput2.setOutputStream(outputStream);
            return xMLSignatureInput2;
        } catch (XMLSecurityException e2) {
            throw new TransformationException("generic.EmptyMessage", new Object[]{e2.getMessage()}, e2);
        } catch (IllegalAccessException e3) {
            throw new TransformationException("generic.EmptyMessage", new Object[]{e3.getMessage()}, e3);
        } catch (NoSuchMethodException e4) {
            throw new TransformationException("generic.EmptyMessage", new Object[]{e4.getMessage()}, e4);
        } catch (InvocationTargetException e5) {
            throw new TransformationException("generic.EmptyMessage", new Object[]{e5.getMessage()}, e5);
        } catch (TransformerConfigurationException e6) {
            throw new TransformationException("generic.EmptyMessage", new Object[]{e6.getMessage()}, e6);
        } catch (TransformerException e7) {
            throw new TransformationException("generic.EmptyMessage", new Object[]{e7.getMessage()}, e7);
        }
    }
}
