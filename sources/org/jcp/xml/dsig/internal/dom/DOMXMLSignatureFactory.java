package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.algorithms.MessageDigestAlgorithm;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.List;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.URIDereferencer;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Manifest;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignatureProperties;
import javax.xml.crypto.dsig.SignatureProperty;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.TransformService;
import javax.xml.crypto.dsig.XMLObject;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.XMLValidateContext;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.DigestMethodParameterSpec;
import javax.xml.crypto.dsig.spec.SignatureMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod;
import org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes3.dex */
public final class DOMXMLSignatureFactory extends XMLSignatureFactory {
    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    private XMLSignature unmarshal(Node node, XMLValidateContext xMLValidateContext) throws MarshalException {
        Element documentElement;
        node.normalize();
        if (node.getNodeType() == 9) {
            documentElement = ((Document) node).getDocumentElement();
        } else {
            if (node.getNodeType() != 1) {
                throw new MarshalException("Signature element is not a proper Node");
            }
            documentElement = (Element) node;
        }
        String localName = documentElement.getLocalName();
        if (localName == null) {
            throw new MarshalException("Document implementation must support DOM Level 2 and be namespace aware");
        }
        if (localName.equals(Constants._TAG_SIGNATURE)) {
            return new DOMXMLSignature(documentElement, xMLValidateContext, getProvider());
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("invalid Signature tag: ");
        stringBuffer.append(localName);
        throw new MarshalException(stringBuffer.toString());
    }

    public URIDereferencer getURIDereferencer() {
        return DOMURIDereferencer.INSTANCE;
    }

    public boolean isFeatureSupported(String str) {
        if (str != null) {
            return false;
        }
        throw new NullPointerException();
    }

    public CanonicalizationMethod newCanonicalizationMethod(String str, XMLStructure xMLStructure) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService transformService;
        try {
            transformService = TransformService.getInstance(str, "DOM");
        } catch (NoSuchAlgorithmException e) {
            transformService = TransformService.getInstance(str, "DOM", getProvider());
        }
        if (xMLStructure == null) {
            transformService.init((TransformParameterSpec) null);
        } else {
            transformService.init(xMLStructure, (XMLCryptoContext) null);
        }
        return new DOMCanonicalizationMethod(transformService);
    }

    public CanonicalizationMethod newCanonicalizationMethod(String str, C14NMethodParameterSpec c14NMethodParameterSpec) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService transformService;
        try {
            transformService = TransformService.getInstance(str, "DOM");
        } catch (NoSuchAlgorithmException e) {
            transformService = TransformService.getInstance(str, "DOM", getProvider());
        }
        transformService.init(c14NMethodParameterSpec);
        return new DOMCanonicalizationMethod(transformService);
    }

    public DigestMethod newDigestMethod(String str, DigestMethodParameterSpec digestMethodParameterSpec) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        if (str == null) {
            throw new NullPointerException();
        }
        if (str.equals("http://www.w3.org/2000/09/xmldsig#sha1")) {
            return new DOMDigestMethod.SHA1((AlgorithmParameterSpec) digestMethodParameterSpec);
        }
        if (str.equals("http://www.w3.org/2001/04/xmlenc#sha256")) {
            return new DOMDigestMethod.SHA256((AlgorithmParameterSpec) digestMethodParameterSpec);
        }
        if (str.equals(MessageDigestAlgorithm.ALGO_ID_DIGEST_SHA384)) {
            return new DOMDigestMethod.SHA384((AlgorithmParameterSpec) digestMethodParameterSpec);
        }
        if (str.equals("http://www.w3.org/2001/04/xmlenc#sha512")) {
            return new DOMDigestMethod.SHA512((AlgorithmParameterSpec) digestMethodParameterSpec);
        }
        throw new NoSuchAlgorithmException("unsupported algorithm");
    }

    public Manifest newManifest(List list) {
        return newManifest(list, null);
    }

    public Manifest newManifest(List list, String str) {
        return new DOMManifest(list, str);
    }

    public Reference newReference(String str, DigestMethod digestMethod) {
        return newReference(str, digestMethod, null, null, null);
    }

    public Reference newReference(String str, DigestMethod digestMethod, List list, String str2, String str3) {
        return new DOMReference(str, str2, digestMethod, list, str3, getProvider());
    }

    public Reference newReference(String str, DigestMethod digestMethod, List list, String str2, String str3, byte[] bArr) {
        if (bArr != null) {
            return new DOMReference(str, str2, digestMethod, null, null, list, str3, bArr, getProvider());
        }
        throw new NullPointerException("digestValue cannot be null");
    }

    public Reference newReference(String str, DigestMethod digestMethod, List list, Data data, List list2, String str2, String str3) {
        if (list == null) {
            throw new NullPointerException("appliedTransforms cannot be null");
        }
        if (list.isEmpty()) {
            throw new NullPointerException("appliedTransforms cannot be empty");
        }
        if (data != null) {
            return new DOMReference(str, str2, digestMethod, list, data, list2, str3, getProvider());
        }
        throw new NullPointerException("result cannot be null");
    }

    public SignatureMethod newSignatureMethod(String str, SignatureMethodParameterSpec signatureMethodParameterSpec) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        if (str == null) {
            throw new NullPointerException();
        }
        if (str.equals("http://www.w3.org/2000/09/xmldsig#rsa-sha1")) {
            return new DOMSignatureMethod.SHA1withRSA((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals(com.sun.org.apache.xml.internal.security.signature.XMLSignature.ALGO_ID_SIGNATURE_RSA_SHA256)) {
            return new DOMSignatureMethod.SHA256withRSA((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals(com.sun.org.apache.xml.internal.security.signature.XMLSignature.ALGO_ID_SIGNATURE_RSA_SHA384)) {
            return new DOMSignatureMethod.SHA384withRSA((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals(com.sun.org.apache.xml.internal.security.signature.XMLSignature.ALGO_ID_SIGNATURE_RSA_SHA512)) {
            return new DOMSignatureMethod.SHA512withRSA((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals("http://www.w3.org/2000/09/xmldsig#dsa-sha1")) {
            return new DOMSignatureMethod.SHA1withDSA((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals(com.sun.org.apache.xml.internal.security.signature.XMLSignature.ALGO_ID_MAC_HMAC_SHA1)) {
            return new DOMHMACSignatureMethod.SHA1((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals(com.sun.org.apache.xml.internal.security.signature.XMLSignature.ALGO_ID_MAC_HMAC_SHA256)) {
            return new DOMHMACSignatureMethod.SHA256((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals(com.sun.org.apache.xml.internal.security.signature.XMLSignature.ALGO_ID_MAC_HMAC_SHA384)) {
            return new DOMHMACSignatureMethod.SHA384((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        if (str.equals(com.sun.org.apache.xml.internal.security.signature.XMLSignature.ALGO_ID_MAC_HMAC_SHA512)) {
            return new DOMHMACSignatureMethod.SHA512((AlgorithmParameterSpec) signatureMethodParameterSpec);
        }
        throw new NoSuchAlgorithmException("unsupported algorithm");
    }

    public SignatureProperties newSignatureProperties(List list, String str) {
        return new DOMSignatureProperties(list, str);
    }

    public SignatureProperty newSignatureProperty(List list, String str, String str2) {
        return new DOMSignatureProperty(list, str, str2);
    }

    public SignedInfo newSignedInfo(CanonicalizationMethod canonicalizationMethod, SignatureMethod signatureMethod, List list) {
        return newSignedInfo(canonicalizationMethod, signatureMethod, list, null);
    }

    public SignedInfo newSignedInfo(CanonicalizationMethod canonicalizationMethod, SignatureMethod signatureMethod, List list, String str) {
        return new DOMSignedInfo(canonicalizationMethod, signatureMethod, list, str);
    }

    public Transform newTransform(String str, XMLStructure xMLStructure) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService transformService;
        try {
            transformService = TransformService.getInstance(str, "DOM");
        } catch (NoSuchAlgorithmException e) {
            transformService = TransformService.getInstance(str, "DOM", getProvider());
        }
        if (xMLStructure == null) {
            transformService.init((TransformParameterSpec) null);
        } else {
            transformService.init(xMLStructure, (XMLCryptoContext) null);
        }
        return new DOMTransform(transformService);
    }

    public Transform newTransform(String str, TransformParameterSpec transformParameterSpec) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService transformService;
        try {
            transformService = TransformService.getInstance(str, "DOM");
        } catch (NoSuchAlgorithmException e) {
            transformService = TransformService.getInstance(str, "DOM", getProvider());
        }
        transformService.init(transformParameterSpec);
        return new DOMTransform(transformService);
    }

    public XMLObject newXMLObject(List list, String str, String str2, String str3) {
        return new DOMXMLObject(list, str, str2, str3);
    }

    public XMLSignature newXMLSignature(SignedInfo signedInfo, KeyInfo keyInfo) {
        return new DOMXMLSignature(signedInfo, keyInfo, null, null, null);
    }

    public XMLSignature newXMLSignature(SignedInfo signedInfo, KeyInfo keyInfo, List list, String str, String str2) {
        return new DOMXMLSignature(signedInfo, keyInfo, list, str, str2);
    }

    public XMLSignature unmarshalXMLSignature(XMLStructure xMLStructure) throws MarshalException {
        if (xMLStructure != null) {
            return unmarshal(((javax.xml.crypto.dom.DOMStructure) xMLStructure).getNode(), null);
        }
        throw new NullPointerException("xmlStructure cannot be null");
    }

    public XMLSignature unmarshalXMLSignature(XMLValidateContext xMLValidateContext) throws MarshalException {
        if (xMLValidateContext != null) {
            return unmarshal(((DOMValidateContext) xMLValidateContext).getNode(), xMLValidateContext);
        }
        throw new NullPointerException("context cannot be null");
    }
}
