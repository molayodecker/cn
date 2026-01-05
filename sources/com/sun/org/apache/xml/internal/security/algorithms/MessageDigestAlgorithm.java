package com.sun.org.apache.xml.internal.security.algorithms;

import com.sun.org.apache.xml.internal.security.signature.XMLSignatureException;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.security.DigestException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.util.HashMap;
import java.util.Map;
import org.w3c.dom.Document;

/* loaded from: classes2.dex */
public class MessageDigestAlgorithm extends Algorithm {
    public static final String ALGO_ID_DIGEST_NOT_RECOMMENDED_MD5 = "http://www.w3.org/2001/04/xmldsig-more#md5";
    public static final String ALGO_ID_DIGEST_RIPEMD160 = "http://www.w3.org/2001/04/xmlenc#ripemd160";
    public static final String ALGO_ID_DIGEST_SHA1 = "http://www.w3.org/2000/09/xmldsig#sha1";
    public static final String ALGO_ID_DIGEST_SHA256 = "http://www.w3.org/2001/04/xmlenc#sha256";
    public static final String ALGO_ID_DIGEST_SHA384 = "http://www.w3.org/2001/04/xmldsig-more#sha384";
    public static final String ALGO_ID_DIGEST_SHA512 = "http://www.w3.org/2001/04/xmlenc#sha512";
    static ThreadLocal instances = new ThreadLocal() { // from class: com.sun.org.apache.xml.internal.security.algorithms.MessageDigestAlgorithm.1
        @Override // java.lang.ThreadLocal
        protected Object initialValue() {
            return new HashMap();
        }
    };
    MessageDigest algorithm;

    private MessageDigestAlgorithm(Document document, MessageDigest messageDigest, String str) {
        super(document, str);
        this.algorithm = null;
        this.algorithm = messageDigest;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v10, types: [java.lang.Object, java.security.MessageDigest] */
    /* JADX WARN: Type inference failed for: r0v12 */
    /* JADX WARN: Type inference failed for: r0v13 */
    /* JADX WARN: Type inference failed for: r0v5, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r0v7 */
    /* JADX WARN: Type inference failed for: r0v8 */
    /* JADX WARN: Type inference failed for: r1v0 */
    /* JADX WARN: Type inference failed for: r1v2 */
    /* JADX WARN: Type inference failed for: r1v3 */
    /* JADX WARN: Type inference failed for: r1v6, types: [java.util.Map] */
    /* JADX WARN: Type inference failed for: r1v7 */
    /* JADX WARN: Type inference failed for: r3v1, types: [java.lang.Object[]] */
    /* JADX WARN: Type inference failed for: r3v2, types: [java.lang.Object[]] */
    private static MessageDigest getDigestInstance(String str) throws XMLSignatureException {
        MessageDigest messageDigest = (MessageDigest) ((Map) instances.get()).get(str);
        if (messageDigest != null) {
            return messageDigest;
        }
        ?? TranslateURItoJCEID = JCEMapper.translateURItoJCEID(str);
        ?? r1 = 0;
        r1 = 0;
        if (TranslateURItoJCEID == 0) {
            throw new XMLSignatureException("algorithms.NoSuchMap", new Object[]{str});
        }
        String providerId = JCEMapper.getProviderId();
        try {
            TranslateURItoJCEID = providerId == null ? MessageDigest.getInstance(TranslateURItoJCEID) : MessageDigest.getInstance((String) TranslateURItoJCEID, providerId);
            r1 = (Map) instances.get();
            r1.put(str, TranslateURItoJCEID);
            return TranslateURItoJCEID;
        } catch (NoSuchAlgorithmException e) {
            ?? r3 = new Object[2];
            r3[r1] = TranslateURItoJCEID;
            r3[1] = e.getLocalizedMessage();
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", (Object[]) r3);
        } catch (NoSuchProviderException e2) {
            ?? r32 = new Object[2];
            r32[r1] = TranslateURItoJCEID;
            r32[1] = e2.getLocalizedMessage();
            throw new XMLSignatureException("algorithms.NoSuchAlgorithm", (Object[]) r32);
        }
    }

    public static MessageDigestAlgorithm getInstance(Document document, String str) throws XMLSignatureException {
        return new MessageDigestAlgorithm(document, getDigestInstance(str), str);
    }

    public static boolean isEqual(byte[] bArr, byte[] bArr2) {
        return MessageDigest.isEqual(bArr, bArr2);
    }

    public int digest(byte[] bArr, int i, int i2) throws DigestException {
        return this.algorithm.digest(bArr, i, i2);
    }

    public byte[] digest() {
        return this.algorithm.digest();
    }

    public byte[] digest(byte[] bArr) {
        return this.algorithm.digest(bArr);
    }

    public MessageDigest getAlgorithm() {
        return this.algorithm;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseLocalName() {
        return Constants._TAG_DIGESTMETHOD;
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.SignatureElementProxy, com.sun.org.apache.xml.internal.security.utils.ElementProxy
    public String getBaseNamespace() {
        return "http://www.w3.org/2000/09/xmldsig#";
    }

    public int getDigestLength() {
        return this.algorithm.getDigestLength();
    }

    public String getJCEAlgorithmString() {
        return this.algorithm.getAlgorithm();
    }

    public Provider getJCEProvider() {
        return this.algorithm.getProvider();
    }

    public void reset() {
        this.algorithm.reset();
    }

    public void update(byte b) {
        this.algorithm.update(b);
    }

    public void update(byte[] bArr) {
        this.algorithm.update(bArr);
    }

    public void update(byte[] bArr, int i, int i2) {
        this.algorithm.update(bArr, i, i2);
    }
}
