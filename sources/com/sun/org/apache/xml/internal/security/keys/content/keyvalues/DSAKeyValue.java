package com.sun.org.apache.xml.internal.security.keys.content.keyvalues;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.I18n;
import com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.math.BigInteger;
import java.security.Key;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.interfaces.DSAPublicKey;
import java.security.spec.DSAPublicKeySpec;
import java.security.spec.InvalidKeySpecException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class DSAKeyValue extends SignatureElementProxy implements KeyValueContent {
    public DSAKeyValue(Document document, BigInteger bigInteger, BigInteger bigInteger2, BigInteger bigInteger3, BigInteger bigInteger4) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        addBigIntegerElement(bigInteger, Constants._TAG_P);
        addBigIntegerElement(bigInteger2, Constants._TAG_Q);
        addBigIntegerElement(bigInteger3, Constants._TAG_G);
        addBigIntegerElement(bigInteger4, Constants._TAG_Y);
    }

    public DSAKeyValue(Document document, Key key) throws IllegalArgumentException {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        if (!(key instanceof DSAPublicKey)) {
            throw new IllegalArgumentException(I18n.translate("KeyValue.IllegalArgument", new Object[]{Constants._TAG_DSAKEYVALUE, key.getClass().getName()}));
        }
        DSAPublicKey dSAPublicKey = (DSAPublicKey) key;
        addBigIntegerElement(dSAPublicKey.getParams().getP(), Constants._TAG_P);
        addBigIntegerElement(dSAPublicKey.getParams().getQ(), Constants._TAG_Q);
        addBigIntegerElement(dSAPublicKey.getParams().getG(), Constants._TAG_G);
        addBigIntegerElement(dSAPublicKey.getY(), Constants._TAG_Y);
    }

    public DSAKeyValue(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_DSAKEYVALUE;
    }

    @Override // com.sun.org.apache.xml.internal.security.keys.content.keyvalues.KeyValueContent
    public PublicKey getPublicKey() throws XMLSecurityException {
        try {
            return KeyFactory.getInstance("DSA").generatePublic(new DSAPublicKeySpec(getBigIntegerFromChildElement(Constants._TAG_Y, "http://www.w3.org/2000/09/xmldsig#"), getBigIntegerFromChildElement(Constants._TAG_P, "http://www.w3.org/2000/09/xmldsig#"), getBigIntegerFromChildElement(Constants._TAG_Q, "http://www.w3.org/2000/09/xmldsig#"), getBigIntegerFromChildElement(Constants._TAG_G, "http://www.w3.org/2000/09/xmldsig#")));
        } catch (NoSuchAlgorithmException e) {
            throw new XMLSecurityException("empty", e);
        } catch (InvalidKeySpecException e2) {
            throw new XMLSecurityException("empty", e2);
        }
    }
}
