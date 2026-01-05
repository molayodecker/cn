package com.sun.org.apache.xml.internal.security.transforms;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import java.io.IOException;
import java.io.OutputStream;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public abstract class TransformSpi {
    protected Transform _transformObject = null;

    protected abstract String engineGetURI();

    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput) throws CanonicalizationException, ParserConfigurationException, SAXException, IOException, InvalidCanonicalizerException, TransformationException {
        throw new UnsupportedOperationException();
    }

    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, Transform transform) throws CanonicalizationException, ParserConfigurationException, SAXException, TransformationException, IOException, InvalidCanonicalizerException {
        try {
            TransformSpi transformSpi = (TransformSpi) getClass().newInstance();
            transformSpi.setTransform(transform);
            return transformSpi.enginePerformTransform(xMLSignatureInput);
        } catch (IllegalAccessException e) {
            throw new TransformationException("", e);
        } catch (InstantiationException e2) {
            throw new TransformationException("", e2);
        }
    }

    protected XMLSignatureInput enginePerformTransform(XMLSignatureInput xMLSignatureInput, OutputStream outputStream, Transform transform) throws CanonicalizationException, ParserConfigurationException, SAXException, IOException, InvalidCanonicalizerException, TransformationException {
        return enginePerformTransform(xMLSignatureInput, transform);
    }

    protected void setTransform(Transform transform) {
        this._transformObject = transform;
    }
}
