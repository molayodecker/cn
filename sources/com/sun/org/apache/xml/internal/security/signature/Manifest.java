package com.sun.org.apache.xml.internal.security.signature;

import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.transforms.Transforms;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.I18n;
import com.sun.org.apache.xml.internal.security.utils.IdResolver;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolver;
import com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolverSpi;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public class Manifest extends SignatureElementProxy {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$signature$Manifest;
    static Logger log;
    List _perManifestResolvers;
    List _references;
    Element[] _referencesEl;
    HashMap _resolverProperties;
    private boolean[] verificationResults;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$signature$Manifest;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.signature.Manifest");
            class$com$sun$org$apache$xml$internal$security$signature$Manifest = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public Manifest(Document document) {
        super(document);
        this.verificationResults = null;
        this._resolverProperties = null;
        this._perManifestResolvers = null;
        XMLUtils.addReturnToElement(this._constructionElement);
        this._references = new ArrayList();
    }

    public Manifest(Element element, String str) throws XMLSecurityException {
        super(element, str);
        this.verificationResults = null;
        this._resolverProperties = null;
        this._perManifestResolvers = null;
        Element[] elementArrSelectDsNodes = XMLUtils.selectDsNodes(this._constructionElement.getFirstChild(), Constants._TAG_REFERENCE);
        this._referencesEl = elementArrSelectDsNodes;
        int length = elementArrSelectDsNodes.length;
        if (length == 0) {
            throw new DOMException((short) 4, I18n.translate("xml.WrongContent", new Object[]{Constants._TAG_REFERENCE, Constants._TAG_MANIFEST}));
        }
        this._references = new ArrayList(length);
        for (int i = 0; i < length; i++) {
            this._references.add(null);
        }
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private void setVerificationResult(int i, boolean z) {
        if (this.verificationResults == null) {
            this.verificationResults = new boolean[getLength()];
        }
        this.verificationResults[i] = z;
    }

    public void addDocument(String str, String str2, Transforms transforms, String str3, String str4, String str5) throws XMLSignatureException {
        Reference reference = new Reference(this._doc, str, str2, this, transforms, str3);
        if (str4 != null) {
            reference.setId(str4);
        }
        if (str5 != null) {
            reference.setType(str5);
        }
        this._references.add(reference);
        this._constructionElement.appendChild(reference.getElement());
        XMLUtils.addReturnToElement(this._constructionElement);
    }

    public void addResourceResolver(ResourceResolver resourceResolver) {
        if (resourceResolver == null) {
            return;
        }
        if (this._perManifestResolvers == null) {
            this._perManifestResolvers = new ArrayList();
        }
        this._perManifestResolvers.add(resourceResolver);
    }

    public void addResourceResolver(ResourceResolverSpi resourceResolverSpi) {
        if (resourceResolverSpi == null) {
            return;
        }
        if (this._perManifestResolvers == null) {
            this._perManifestResolvers = new ArrayList();
        }
        this._perManifestResolvers.add(new ResourceResolver(resourceResolverSpi));
    }

    public void generateDigestValues() throws XMLSignatureException {
        for (int i = 0; i < getLength(); i++) {
            ((Reference) this._references.get(i)).generateDigestValue();
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_MANIFEST;
    }

    public String getId() {
        return this._constructionElement.getAttributeNS(null, "Id");
    }

    public int getLength() {
        return this._references.size();
    }

    public XMLSignatureInput getReferencedContentAfterTransformsItem(int i) throws XMLSecurityException {
        return item(i).getContentsAfterTransformation();
    }

    public XMLSignatureInput getReferencedContentBeforeTransformsItem(int i) throws XMLSecurityException {
        return item(i).getContentsBeforeTransformation();
    }

    public String getResolverProperty(String str) {
        return (String) this._resolverProperties.get(str);
    }

    public byte[] getSignedContentItem(int i) throws XMLSignatureException {
        try {
            return getReferencedContentAfterTransformsItem(i).getBytes();
        } catch (CanonicalizationException e) {
            throw new XMLSignatureException("empty", e);
        } catch (InvalidCanonicalizerException e2) {
            throw new XMLSignatureException("empty", e2);
        } catch (XMLSecurityException e3) {
            throw new XMLSignatureException("empty", e3);
        } catch (IOException e4) {
            throw new XMLSignatureException("empty", e4);
        }
    }

    public int getSignedContentLength() {
        return getLength();
    }

    public boolean getVerificationResult(int i) throws XMLSecurityException {
        if (i < 0 || i > getLength() - 1) {
            throw new XMLSecurityException("generic.EmptyMessage", new IndexOutOfBoundsException(I18n.translate("signature.Verification.IndexOutOfBounds", new Object[]{Integer.toString(i), Integer.toString(getLength())})));
        }
        if (this.verificationResults == null) {
            try {
                verifyReferences();
            } catch (Exception e) {
                throw new XMLSecurityException("generic.EmptyMessage", e);
            }
        }
        return this.verificationResults[i];
    }

    public Reference item(int i) throws XMLSecurityException {
        if (this._references.get(i) == null) {
            this._references.set(i, new Reference(this._referencesEl[i], this._baseURI, this));
        }
        return (Reference) this._references.get(i);
    }

    public void setId(String str) throws DOMException {
        if (str != null) {
            this._constructionElement.setAttributeNS(null, "Id", str);
            IdResolver.registerElementById(this._constructionElement, str);
        }
    }

    public void setResolverProperty(String str, String str2) {
        if (this._resolverProperties == null) {
            this._resolverProperties = new HashMap(10);
        }
        this._resolverProperties.put(str, str2);
    }

    public boolean verifyReferences() throws XMLSecurityException {
        return verifyReferences(false);
    }

    public boolean verifyReferences(boolean z) throws XMLSecurityException {
        if (this._referencesEl == null) {
            this._referencesEl = XMLUtils.selectDsNodes(this._constructionElement.getFirstChild(), Constants._TAG_REFERENCE);
        }
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("verify ");
        stringBuffer.append(this._referencesEl.length);
        stringBuffer.append(" References");
        logger.log(level, stringBuffer.toString());
        Logger logger2 = log;
        Level level2 = Level.FINE;
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append("I am ");
        stringBuffer2.append(z ? "" : "not");
        stringBuffer2.append(" requested to follow nested Manifests");
        logger2.log(level2, stringBuffer2.toString());
        Element[] elementArr = this._referencesEl;
        if (elementArr.length == 0) {
            throw new XMLSecurityException("empty");
        }
        this.verificationResults = new boolean[elementArr.length];
        boolean z2 = true;
        for (int i = 0; i < this._referencesEl.length; i++) {
            Reference reference = new Reference(this._referencesEl[i], this._baseURI, this);
            this._references.set(i, reference);
            try {
                boolean zVerify = reference.verify();
                setVerificationResult(i, zVerify);
                if (!zVerify) {
                    z2 = false;
                }
                Logger logger3 = log;
                Level level3 = Level.FINE;
                StringBuffer stringBuffer3 = new StringBuffer();
                stringBuffer3.append("The Reference has Type ");
                stringBuffer3.append(reference.getType());
                logger3.log(level3, stringBuffer3.toString());
                if (z2 && z && reference.typeIsReferenceToManifest()) {
                    log.log(Level.FINE, "We have to follow a nested Manifest");
                    Manifest manifest = null;
                    try {
                        XMLSignatureInput xMLSignatureInputDereferenceURIandPerformTransforms = reference.dereferenceURIandPerformTransforms(null);
                        Iterator it = xMLSignatureInputDereferenceURIandPerformTransforms.getNodeSet().iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                break;
                            }
                            Node node = (Node) it.next();
                            if (node.getNodeType() == 1 && ((Element) node).getNamespaceURI().equals("http://www.w3.org/2000/09/xmldsig#") && ((Element) node).getLocalName().equals(Constants._TAG_MANIFEST)) {
                                try {
                                    manifest = new Manifest((Element) node, xMLSignatureInputDereferenceURIandPerformTransforms.getSourceURI());
                                    break;
                                } catch (XMLSecurityException e) {
                                }
                            }
                        }
                        if (manifest == null) {
                            throw new MissingResourceFailureException("empty", reference);
                        }
                        manifest._perManifestResolvers = this._perManifestResolvers;
                        manifest._resolverProperties = this._resolverProperties;
                        if (manifest.verifyReferences(z)) {
                            log.log(Level.FINE, "The nested Manifest was valid (good)");
                        } else {
                            log.log(Level.WARNING, "The nested Manifest was invalid (bad)");
                            z2 = false;
                        }
                    } catch (IOException e2) {
                        throw new ReferenceNotInitializedException("empty", e2);
                    } catch (ParserConfigurationException e3) {
                        throw new ReferenceNotInitializedException("empty", e3);
                    } catch (SAXException e4) {
                        throw new ReferenceNotInitializedException("empty", e4);
                    }
                }
            } catch (ReferenceNotInitializedException e5) {
                throw new MissingResourceFailureException("signature.Verification.Reference.NoInput", new Object[]{reference.getURI()}, e5, reference);
            }
        }
        return z2;
    }
}
