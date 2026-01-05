package org.conscrypt;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Principal;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.cert.CRLException;
import java.security.cert.Certificate;
import java.security.cert.X509CRL;
import java.security.cert.X509CRLEntry;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.security.auth.x500.X500Principal;
import org.conscrypt.OpenSSLX509CertificateFactory;

/* loaded from: classes3.dex */
final class OpenSSLX509CRL extends X509CRL {
    private final long mContext;
    private final Date nextUpdate;
    private final Date thisUpdate;

    private OpenSSLX509CRL(long ctx) throws OpenSSLX509CertificateFactory.ParsingException {
        this.mContext = ctx;
        this.thisUpdate = toDate(NativeCrypto.X509_CRL_get_lastUpdate(ctx, this));
        this.nextUpdate = toDate(NativeCrypto.X509_CRL_get_nextUpdate(ctx, this));
    }

    static Date toDate(long asn1time) throws OpenSSLX509CertificateFactory.ParsingException {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.set(14, 0);
        NativeCrypto.ASN1_TIME_to_Calendar(asn1time, calendar);
        return calendar.getTime();
    }

    static OpenSSLX509CRL fromX509DerInputStream(InputStream is) throws OpenSSLX509CertificateFactory.ParsingException {
        OpenSSLBIOInputStream bis = new OpenSSLBIOInputStream(is, true);
        try {
            try {
                long crlCtx = NativeCrypto.d2i_X509_CRL_bio(bis.getBioContext());
                if (crlCtx == 0) {
                    return null;
                }
                return new OpenSSLX509CRL(crlCtx);
            } catch (Exception e) {
                throw new OpenSSLX509CertificateFactory.ParsingException(e);
            }
        } finally {
            bis.release();
        }
    }

    static List<OpenSSLX509CRL> fromPkcs7DerInputStream(InputStream is) throws OpenSSLX509CertificateFactory.ParsingException {
        OpenSSLBIOInputStream bis = new OpenSSLBIOInputStream(is, true);
        try {
            try {
                long[] certRefs = NativeCrypto.d2i_PKCS7_bio(bis.getBioContext(), 2);
                bis.release();
                List<OpenSSLX509CRL> certs = new ArrayList<>(certRefs.length);
                for (int i = 0; i < certRefs.length; i++) {
                    if (certRefs[i] != 0) {
                        certs.add(new OpenSSLX509CRL(certRefs[i]));
                    }
                }
                return certs;
            } catch (Exception e) {
                throw new OpenSSLX509CertificateFactory.ParsingException(e);
            }
        } catch (Throwable th) {
            bis.release();
            throw th;
        }
    }

    static OpenSSLX509CRL fromX509PemInputStream(InputStream is) throws OpenSSLX509CertificateFactory.ParsingException {
        OpenSSLBIOInputStream bis = new OpenSSLBIOInputStream(is, true);
        try {
            try {
                long crlCtx = NativeCrypto.PEM_read_bio_X509_CRL(bis.getBioContext());
                if (crlCtx == 0) {
                    return null;
                }
                return new OpenSSLX509CRL(crlCtx);
            } catch (Exception e) {
                throw new OpenSSLX509CertificateFactory.ParsingException(e);
            }
        } finally {
            bis.release();
        }
    }

    static List<OpenSSLX509CRL> fromPkcs7PemInputStream(InputStream is) throws OpenSSLX509CertificateFactory.ParsingException {
        OpenSSLBIOInputStream bis = new OpenSSLBIOInputStream(is, true);
        try {
            try {
                long[] certRefs = NativeCrypto.PEM_read_bio_PKCS7(bis.getBioContext(), 2);
                bis.release();
                List<OpenSSLX509CRL> certs = new ArrayList<>(certRefs.length);
                for (int i = 0; i < certRefs.length; i++) {
                    if (certRefs[i] != 0) {
                        certs.add(new OpenSSLX509CRL(certRefs[i]));
                    }
                }
                return certs;
            } catch (Exception e) {
                throw new OpenSSLX509CertificateFactory.ParsingException(e);
            }
        } catch (Throwable th) {
            bis.release();
            throw th;
        }
    }

    @Override // java.security.cert.X509Extension
    public Set<String> getCriticalExtensionOIDs() {
        String[] critOids = NativeCrypto.get_X509_CRL_ext_oids(this.mContext, this, 1);
        if (critOids.length == 0 && NativeCrypto.get_X509_CRL_ext_oids(this.mContext, this, 0).length == 0) {
            return null;
        }
        return new HashSet(Arrays.asList(critOids));
    }

    @Override // java.security.cert.X509Extension
    public byte[] getExtensionValue(String oid) {
        return NativeCrypto.X509_CRL_get_ext_oid(this.mContext, this, oid);
    }

    @Override // java.security.cert.X509Extension
    public Set<String> getNonCriticalExtensionOIDs() {
        String[] nonCritOids = NativeCrypto.get_X509_CRL_ext_oids(this.mContext, this, 0);
        if (nonCritOids.length == 0 && NativeCrypto.get_X509_CRL_ext_oids(this.mContext, this, 1).length == 0) {
            return null;
        }
        return new HashSet(Arrays.asList(nonCritOids));
    }

    @Override // java.security.cert.X509Extension
    public boolean hasUnsupportedCriticalExtension() {
        String[] criticalOids = NativeCrypto.get_X509_CRL_ext_oids(this.mContext, this, 1);
        for (String oid : criticalOids) {
            long extensionRef = NativeCrypto.X509_CRL_get_ext(this.mContext, this, oid);
            if (NativeCrypto.X509_supported_extension(extensionRef) != 1) {
                return true;
            }
        }
        return false;
    }

    @Override // java.security.cert.X509CRL
    public byte[] getEncoded() throws CRLException {
        return NativeCrypto.i2d_X509_CRL(this.mContext, this);
    }

    private void verifyOpenSSL(OpenSSLKey pkey) throws SignatureException, NoSuchAlgorithmException, InvalidKeyException {
        try {
            NativeCrypto.X509_CRL_verify(this.mContext, this, pkey.getNativeRef());
        } catch (BadPaddingException | IllegalBlockSizeException e) {
            throw new SignatureException(e);
        }
    }

    private void verifyInternal(PublicKey key, String sigProvider) throws IllegalAccessException, NoSuchMethodException, NoSuchAlgorithmException, SignatureException, ClassNotFoundException, SecurityException, InvalidKeyException, IllegalArgumentException, CRLException, NoSuchProviderException, InvocationTargetException {
        Signature sig;
        String sigAlg = getSigAlgName();
        if (sigAlg == null) {
            sigAlg = getSigAlgOID();
        }
        if (sigProvider == null) {
            sig = Signature.getInstance(sigAlg);
        } else {
            sig = Signature.getInstance(sigAlg, sigProvider);
        }
        sig.initVerify(key);
        sig.update(getTBSCertList());
        if (!sig.verify(getSignature())) {
            throw new SignatureException("signature did not verify");
        }
    }

    @Override // java.security.cert.X509CRL
    public void verify(PublicKey key) throws IllegalAccessException, NoSuchMethodException, SignatureException, NoSuchAlgorithmException, InvalidKeyException, ClassNotFoundException, SecurityException, IllegalArgumentException, CRLException, NoSuchProviderException, InvocationTargetException {
        if (key instanceof OpenSSLKeyHolder) {
            OpenSSLKey pkey = ((OpenSSLKeyHolder) key).getOpenSSLKey();
            verifyOpenSSL(pkey);
        } else {
            verifyInternal(key, null);
        }
    }

    @Override // java.security.cert.X509CRL
    public void verify(PublicKey key, String sigProvider) throws IllegalAccessException, NoSuchMethodException, NoSuchAlgorithmException, SignatureException, ClassNotFoundException, SecurityException, InvalidKeyException, IllegalArgumentException, CRLException, NoSuchProviderException, InvocationTargetException {
        verifyInternal(key, sigProvider);
    }

    @Override // java.security.cert.X509CRL
    public int getVersion() {
        return ((int) NativeCrypto.X509_CRL_get_version(this.mContext, this)) + 1;
    }

    @Override // java.security.cert.X509CRL
    public Principal getIssuerDN() {
        return getIssuerX500Principal();
    }

    @Override // java.security.cert.X509CRL
    public X500Principal getIssuerX500Principal() {
        byte[] issuer = NativeCrypto.X509_CRL_get_issuer_name(this.mContext, this);
        return new X500Principal(issuer);
    }

    @Override // java.security.cert.X509CRL
    public Date getThisUpdate() {
        return (Date) this.thisUpdate.clone();
    }

    @Override // java.security.cert.X509CRL
    public Date getNextUpdate() {
        return (Date) this.nextUpdate.clone();
    }

    @Override // java.security.cert.X509CRL
    public X509CRLEntry getRevokedCertificate(BigInteger serialNumber) {
        long revokedRef = NativeCrypto.X509_CRL_get0_by_serial(this.mContext, this, serialNumber.toByteArray());
        if (revokedRef == 0) {
            return null;
        }
        try {
            return new OpenSSLX509CRLEntry(NativeCrypto.X509_REVOKED_dup(revokedRef));
        } catch (OpenSSLX509CertificateFactory.ParsingException e) {
            return null;
        }
    }

    @Override // java.security.cert.X509CRL
    public X509CRLEntry getRevokedCertificate(X509Certificate certificate) {
        if (certificate instanceof OpenSSLX509Certificate) {
            OpenSSLX509Certificate osslCert = (OpenSSLX509Certificate) certificate;
            long x509RevokedRef = NativeCrypto.X509_CRL_get0_by_cert(this.mContext, this, osslCert.getContext(), osslCert);
            if (x509RevokedRef == 0) {
                return null;
            }
            try {
                return new OpenSSLX509CRLEntry(NativeCrypto.X509_REVOKED_dup(x509RevokedRef));
            } catch (OpenSSLX509CertificateFactory.ParsingException e) {
                return null;
            }
        }
        return getRevokedCertificate(certificate.getSerialNumber());
    }

    @Override // java.security.cert.X509CRL
    public Set<? extends X509CRLEntry> getRevokedCertificates() {
        long[] entryRefs = NativeCrypto.X509_CRL_get_REVOKED(this.mContext, this);
        if (entryRefs == null || entryRefs.length == 0) {
            return null;
        }
        Set<OpenSSLX509CRLEntry> crlSet = new HashSet<>();
        for (long entryRef : entryRefs) {
            try {
                crlSet.add(new OpenSSLX509CRLEntry(entryRef));
            } catch (OpenSSLX509CertificateFactory.ParsingException e) {
            }
        }
        return crlSet;
    }

    @Override // java.security.cert.X509CRL
    public byte[] getTBSCertList() throws CRLException {
        return NativeCrypto.get_X509_CRL_crl_enc(this.mContext, this);
    }

    @Override // java.security.cert.X509CRL
    public byte[] getSignature() {
        return NativeCrypto.get_X509_CRL_signature(this.mContext, this);
    }

    @Override // java.security.cert.X509CRL
    public String getSigAlgName() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        String oid = getSigAlgOID();
        String algName = OidData.oidToAlgorithmName(oid);
        if (algName != null) {
            return algName;
        }
        String algName2 = Platform.oidToAlgorithmName(oid);
        if (algName2 != null) {
            return algName2;
        }
        return oid;
    }

    @Override // java.security.cert.X509CRL
    public String getSigAlgOID() {
        return NativeCrypto.get_X509_CRL_sig_alg_oid(this.mContext, this);
    }

    @Override // java.security.cert.X509CRL
    public byte[] getSigAlgParams() {
        return NativeCrypto.get_X509_CRL_sig_alg_parameter(this.mContext, this);
    }

    @Override // java.security.cert.CRL
    public boolean isRevoked(Certificate cert) {
        OpenSSLX509Certificate osslCert;
        if (!(cert instanceof X509Certificate)) {
            return false;
        }
        if (cert instanceof OpenSSLX509Certificate) {
            osslCert = (OpenSSLX509Certificate) cert;
        } else {
            try {
                osslCert = OpenSSLX509Certificate.fromX509DerInputStream(new ByteArrayInputStream(cert.getEncoded()));
            } catch (Exception e) {
                throw new RuntimeException("cannot convert certificate", e);
            }
        }
        long x509RevokedRef = NativeCrypto.X509_CRL_get0_by_cert(this.mContext, this, osslCert.getContext(), osslCert);
        return x509RevokedRef != 0;
    }

    @Override // java.security.cert.CRL
    public String toString() {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        long bioCtx = NativeCrypto.create_BIO_OutputStream(os);
        try {
            NativeCrypto.X509_CRL_print(bioCtx, this.mContext, this);
            return os.toString();
        } finally {
            NativeCrypto.BIO_free_all(bioCtx);
        }
    }

    protected void finalize() throws Throwable {
        try {
            long j = this.mContext;
            if (j != 0) {
                NativeCrypto.X509_CRL_free(j, this);
            }
        } finally {
            super.finalize();
        }
    }
}
