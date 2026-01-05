package com.sun.org.apache.xml.internal.security.keys.content.keyvalues;

import co.intella.net.Constant;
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
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class RSAKeyValue extends SignatureElementProxy implements KeyValueContent {
    public RSAKeyValue(Document document, BigInteger bigInteger, BigInteger bigInteger2) {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        addBigIntegerElement(bigInteger, Constants._TAG_MODULUS);
        addBigIntegerElement(bigInteger2, Constants._TAG_EXPONENT);
    }

    public RSAKeyValue(Document document, Key key) throws IllegalArgumentException {
        super(document);
        XMLUtils.addReturnToElement(this._constructionElement);
        if (!(key instanceof RSAPublicKey)) {
            throw new IllegalArgumentException(I18n.translate("KeyValue.IllegalArgument", new Object[]{Constants._TAG_RSAKEYVALUE, key.getClass().getName()}));
        }
        RSAPublicKey rSAPublicKey = (RSAPublicKey) key;
        addBigIntegerElement(rSAPublicKey.getModulus(), Constants._TAG_MODULUS);
        addBigIntegerElement(rSAPublicKey.getPublicExponent(), Constants._TAG_EXPONENT);
    }

    public RSAKeyValue(Element element, String str) throws XMLSecurityException {
        super(element, str);
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_RSAKEYVALUE;
    }

    @Override // com.sun.org.apache.xml.internal.security.keys.content.keyvalues.KeyValueContent
    public PublicKey getPublicKey() throws XMLSecurityException {
        try {
            return KeyFactory.getInstance(Constant.RSA).generatePublic(new RSAPublicKeySpec(getBigIntegerFromChildElement(Constants._TAG_MODULUS, "http://www.w3.org/2000/09/xmldsig#"), getBigIntegerFromChildElement(Constants._TAG_EXPONENT, "http://www.w3.org/2000/09/xmldsig#")));
        } catch (NoSuchAlgorithmException e) {
            throw new XMLSecurityException("empty", e);
        } catch (InvalidKeySpecException e2) {
            throw new XMLSecurityException("empty", e2);
        }
    }
}
