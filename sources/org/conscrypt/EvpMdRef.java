package org.conscrypt;

import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;

/* loaded from: classes3.dex */
final class EvpMdRef {
    static final String MGF1_ALGORITHM_NAME = "MGF1";
    static final String MGF1_OID = "1.2.840.113549.1.1.8";

    static String getJcaDigestAlgorithmStandardName(String algorithm) {
        String algorithmUpper = algorithm.toUpperCase(Locale.US);
        if (MessageDigestAlgorithms.SHA_256.equals(algorithmUpper) || "2.16.840.1.101.3.4.2.1".equals(algorithmUpper)) {
            return MessageDigestAlgorithms.SHA_256;
        }
        if (MessageDigestAlgorithms.SHA_512.equals(algorithmUpper) || "2.16.840.1.101.3.4.2.3".equals(algorithmUpper)) {
            return MessageDigestAlgorithms.SHA_512;
        }
        if (MessageDigestAlgorithms.SHA_1.equals(algorithmUpper) || "1.3.14.3.2.26".equals(algorithmUpper)) {
            return MessageDigestAlgorithms.SHA_1;
        }
        if (MessageDigestAlgorithms.SHA_384.equals(algorithmUpper) || "2.16.840.1.101.3.4.2.2".equals(algorithmUpper)) {
            return MessageDigestAlgorithms.SHA_384;
        }
        if ("SHA-224".equals(algorithmUpper) || "2.16.840.1.101.3.4.2.4".equals(algorithmUpper)) {
            return "SHA-224";
        }
        return null;
    }

    static long getEVP_MDByJcaDigestAlgorithmStandardName(String algorithm) throws NoSuchAlgorithmException {
        String algorithmUpper = algorithm.toUpperCase(Locale.US);
        if (MessageDigestAlgorithms.SHA_256.equals(algorithmUpper)) {
            return SHA256.EVP_MD;
        }
        if (MessageDigestAlgorithms.SHA_512.equals(algorithmUpper)) {
            return SHA512.EVP_MD;
        }
        if (MessageDigestAlgorithms.SHA_1.equals(algorithmUpper)) {
            return SHA1.EVP_MD;
        }
        if (MessageDigestAlgorithms.SHA_384.equals(algorithmUpper)) {
            return SHA384.EVP_MD;
        }
        if ("SHA-224".equals(algorithmUpper)) {
            return SHA224.EVP_MD;
        }
        throw new NoSuchAlgorithmException("Unsupported algorithm: " + algorithm);
    }

    static int getDigestSizeBytesByJcaDigestAlgorithmStandardName(String algorithm) throws NoSuchAlgorithmException {
        String algorithmUpper = algorithm.toUpperCase(Locale.US);
        if (MessageDigestAlgorithms.SHA_256.equals(algorithmUpper)) {
            return SHA256.SIZE_BYTES;
        }
        if (MessageDigestAlgorithms.SHA_512.equals(algorithmUpper)) {
            return SHA512.SIZE_BYTES;
        }
        if (MessageDigestAlgorithms.SHA_1.equals(algorithmUpper)) {
            return SHA1.SIZE_BYTES;
        }
        if (MessageDigestAlgorithms.SHA_384.equals(algorithmUpper)) {
            return SHA384.SIZE_BYTES;
        }
        if ("SHA-224".equals(algorithmUpper)) {
            return SHA224.SIZE_BYTES;
        }
        throw new NoSuchAlgorithmException("Unsupported algorithm: " + algorithm);
    }

    static String getJcaDigestAlgorithmStandardNameFromEVP_MD(long evpMdRef) {
        if (evpMdRef == MD5.EVP_MD) {
            return MessageDigestAlgorithms.MD5;
        }
        if (evpMdRef == SHA1.EVP_MD) {
            return MessageDigestAlgorithms.SHA_1;
        }
        if (evpMdRef == SHA224.EVP_MD) {
            return "SHA-224";
        }
        if (evpMdRef == SHA256.EVP_MD) {
            return MessageDigestAlgorithms.SHA_256;
        }
        if (evpMdRef == SHA384.EVP_MD) {
            return MessageDigestAlgorithms.SHA_384;
        }
        if (evpMdRef == SHA512.EVP_MD) {
            return MessageDigestAlgorithms.SHA_512;
        }
        throw new IllegalArgumentException("Unknown EVP_MD reference");
    }

    static final class MD5 {
        static final long EVP_MD;
        static final String JCA_NAME = "MD5";
        static final String OID = "1.2.840.113549.2.5";
        static final int SIZE_BYTES;

        static {
            long jEVP_get_digestbyname = NativeCrypto.EVP_get_digestbyname("md5");
            EVP_MD = jEVP_get_digestbyname;
            SIZE_BYTES = NativeCrypto.EVP_MD_size(jEVP_get_digestbyname);
        }

        private MD5() {
        }
    }

    static final class SHA1 {
        static final long EVP_MD;
        static final String JCA_NAME = "SHA-1";
        static final String OID = "1.3.14.3.2.26";
        static final int SIZE_BYTES;

        static {
            long jEVP_get_digestbyname = NativeCrypto.EVP_get_digestbyname("sha1");
            EVP_MD = jEVP_get_digestbyname;
            SIZE_BYTES = NativeCrypto.EVP_MD_size(jEVP_get_digestbyname);
        }

        private SHA1() {
        }
    }

    static final class SHA224 {
        static final long EVP_MD;
        static final String JCA_NAME = "SHA-224";
        static final String OID = "2.16.840.1.101.3.4.2.4";
        static final int SIZE_BYTES;

        static {
            long jEVP_get_digestbyname = NativeCrypto.EVP_get_digestbyname("sha224");
            EVP_MD = jEVP_get_digestbyname;
            SIZE_BYTES = NativeCrypto.EVP_MD_size(jEVP_get_digestbyname);
        }

        private SHA224() {
        }
    }

    static final class SHA256 {
        static final long EVP_MD;
        static final String JCA_NAME = "SHA-256";
        static final String OID = "2.16.840.1.101.3.4.2.1";
        static final int SIZE_BYTES;

        static {
            long jEVP_get_digestbyname = NativeCrypto.EVP_get_digestbyname("sha256");
            EVP_MD = jEVP_get_digestbyname;
            SIZE_BYTES = NativeCrypto.EVP_MD_size(jEVP_get_digestbyname);
        }

        private SHA256() {
        }
    }

    static final class SHA384 {
        static final long EVP_MD;
        static final String JCA_NAME = "SHA-384";
        static final String OID = "2.16.840.1.101.3.4.2.2";
        static final int SIZE_BYTES;

        static {
            long jEVP_get_digestbyname = NativeCrypto.EVP_get_digestbyname("sha384");
            EVP_MD = jEVP_get_digestbyname;
            SIZE_BYTES = NativeCrypto.EVP_MD_size(jEVP_get_digestbyname);
        }

        private SHA384() {
        }
    }

    static final class SHA512 {
        static final long EVP_MD;
        static final String JCA_NAME = "SHA-512";
        static final String OID = "2.16.840.1.101.3.4.2.3";
        static final int SIZE_BYTES;

        static {
            long jEVP_get_digestbyname = NativeCrypto.EVP_get_digestbyname("sha512");
            EVP_MD = jEVP_get_digestbyname;
            SIZE_BYTES = NativeCrypto.EVP_MD_size(jEVP_get_digestbyname);
        }

        private SHA512() {
        }
    }

    private EvpMdRef() {
    }
}
