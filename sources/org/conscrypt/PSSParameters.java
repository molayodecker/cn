package org.conscrypt;

import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509Certificate;
import java.io.IOException;
import java.security.AlgorithmParametersSpi;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.InvalidParameterSpecException;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;

/* loaded from: classes3.dex */
public class PSSParameters extends AlgorithmParametersSpi {
    private PSSParameterSpec spec = PSSParameterSpec.DEFAULT;

    @Override // java.security.AlgorithmParametersSpi
    protected void engineInit(AlgorithmParameterSpec algorithmParameterSpec) throws InvalidParameterSpecException {
        if (algorithmParameterSpec instanceof PSSParameterSpec) {
            this.spec = (PSSParameterSpec) algorithmParameterSpec;
            return;
        }
        throw new InvalidParameterSpecException("Only PSSParameterSpec is supported");
    }

    @Override // java.security.AlgorithmParametersSpi
    protected void engineInit(byte[] bytes) throws Throwable {
        long readRef;
        long readRef2 = 0;
        long seqRef = 0;
        try {
            readRef2 = NativeCrypto.asn1_read_init(bytes);
            seqRef = NativeCrypto.asn1_read_sequence(readRef2);
            int saltLength = 20;
            String hash = OAEPParameters.readHash(seqRef);
            String mgfHash = OAEPParameters.readMgfHash(seqRef);
            if (NativeCrypto.asn1_read_next_tag_is(seqRef, 2)) {
                readRef = 0;
                try {
                    readRef = NativeCrypto.asn1_read_tagged(seqRef);
                    saltLength = (int) NativeCrypto.asn1_read_uint64(readRef);
                    NativeCrypto.asn1_read_free(readRef);
                } finally {
                }
            }
            if (NativeCrypto.asn1_read_next_tag_is(seqRef, 3)) {
                long readRef3 = 0;
                try {
                    readRef3 = NativeCrypto.asn1_read_tagged(seqRef);
                    long trailerField = (int) NativeCrypto.asn1_read_uint64(readRef3);
                    NativeCrypto.asn1_read_free(readRef3);
                    if (trailerField != 1) {
                        throw new IOException("Error reading ASN.1 encoding");
                    }
                } finally {
                }
            }
            try {
                if (!NativeCrypto.asn1_read_is_empty(seqRef) || !NativeCrypto.asn1_read_is_empty(readRef2)) {
                    throw new IOException("Error reading ASN.1 encoding");
                }
                this.spec = new PSSParameterSpec(hash, "MGF1", new MGF1ParameterSpec(mgfHash), saltLength, 1);
                NativeCrypto.asn1_read_free(seqRef);
                NativeCrypto.asn1_read_free(readRef2);
            } catch (Throwable th) {
                th = th;
                NativeCrypto.asn1_read_free(seqRef);
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            NativeCrypto.asn1_read_free(seqRef);
            throw th;
        }
    }

    @Override // java.security.AlgorithmParametersSpi
    protected void engineInit(byte[] bytes, String format) throws Throwable {
        if (format == null || format.equals("ASN.1") || format.equals(XMLX509Certificate.JCA_CERT_ID)) {
            engineInit(bytes);
            return;
        }
        throw new IOException("Unsupported format: " + format);
    }

    @Override // java.security.AlgorithmParametersSpi
    protected <T extends AlgorithmParameterSpec> T engineGetParameterSpec(Class<T> aClass) throws InvalidParameterSpecException {
        if (aClass != null && aClass == PSSParameterSpec.class) {
            return this.spec;
        }
        throw new InvalidParameterSpecException("Unsupported class: " + aClass);
    }

    @Override // java.security.AlgorithmParametersSpi
    protected byte[] engineGetEncoded() throws IOException {
        long cbbRef = 0;
        long seqRef = 0;
        try {
            try {
                cbbRef = NativeCrypto.asn1_write_init();
                seqRef = NativeCrypto.asn1_write_sequence(cbbRef);
                OAEPParameters.writeHashAndMgfHash(seqRef, this.spec.getDigestAlgorithm(), (MGF1ParameterSpec) this.spec.getMGFParameters());
                if (this.spec.getSaltLength() != 20) {
                    long tagRef = 0;
                    try {
                        tagRef = NativeCrypto.asn1_write_tag(seqRef, 2);
                        NativeCrypto.asn1_write_uint64(tagRef, this.spec.getSaltLength());
                        NativeCrypto.asn1_write_flush(seqRef);
                        NativeCrypto.asn1_write_free(tagRef);
                    } catch (Throwable th) {
                        NativeCrypto.asn1_write_flush(seqRef);
                        NativeCrypto.asn1_write_free(tagRef);
                        throw th;
                    }
                }
                return NativeCrypto.asn1_write_finish(cbbRef);
            } catch (IOException e) {
                NativeCrypto.asn1_write_cleanup(cbbRef);
                throw e;
            }
        } finally {
            NativeCrypto.asn1_write_free(seqRef);
            NativeCrypto.asn1_write_free(cbbRef);
        }
    }

    @Override // java.security.AlgorithmParametersSpi
    protected byte[] engineGetEncoded(String format) throws IOException {
        if (format == null || format.equals("ASN.1") || format.equals(XMLX509Certificate.JCA_CERT_ID)) {
            return engineGetEncoded();
        }
        throw new IOException("Unsupported format: " + format);
    }

    @Override // java.security.AlgorithmParametersSpi
    protected String engineToString() {
        return "Conscrypt PSS AlgorithmParameters";
    }
}
