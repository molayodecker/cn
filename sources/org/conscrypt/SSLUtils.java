package org.conscrypt;

import com.sun.org.apache.xml.internal.security.keys.content.x509.XMLX509Certificate;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLPeerUnverifiedException;
import kotlin.UByte;

/* loaded from: classes3.dex */
final class SSLUtils {
    private static final String KEY_TYPE_EC = "EC";
    private static final String KEY_TYPE_RSA = "RSA";
    private static final int MAX_ENCRYPTION_OVERHEAD_DIFF = 2147483561;
    private static final int MAX_ENCRYPTION_OVERHEAD_LENGTH = 86;
    private static final int MAX_PROTOCOL_LENGTH = 255;
    static final boolean USE_ENGINE_SOCKET_BY_DEFAULT = Boolean.parseBoolean(System.getProperty("org.conscrypt.useEngineSocketByDefault", ConfigData.CONFIG_FALSE));
    private static final Charset US_ASCII = Charset.forName("US-ASCII");

    enum SessionType {
        OPEN_SSL(1),
        OPEN_SSL_WITH_OCSP(2),
        OPEN_SSL_WITH_TLS_SCT(3);

        final int value;

        SessionType(int value) {
            this.value = value;
        }

        static boolean isSupportedType(int type) {
            return type == OPEN_SSL.value || type == OPEN_SSL_WITH_OCSP.value || type == OPEN_SSL_WITH_TLS_SCT.value;
        }
    }

    static final class EngineStates {
        static final int STATE_CLOSED = 8;
        static final int STATE_CLOSED_INBOUND = 6;
        static final int STATE_CLOSED_OUTBOUND = 7;
        static final int STATE_HANDSHAKE_COMPLETED = 3;
        static final int STATE_HANDSHAKE_STARTED = 2;
        static final int STATE_MODE_SET = 1;
        static final int STATE_NEW = 0;
        static final int STATE_READY = 5;
        static final int STATE_READY_HANDSHAKE_CUT_THROUGH = 4;

        private EngineStates() {
        }
    }

    static X509Certificate[] decodeX509CertificateChain(byte[][] certChain) throws CertificateException {
        CertificateFactory certificateFactory = getCertificateFactory();
        int numCerts = certChain.length;
        X509Certificate[] decodedCerts = new X509Certificate[numCerts];
        for (int i = 0; i < numCerts; i++) {
            decodedCerts[i] = decodeX509Certificate(certificateFactory, certChain[i]);
        }
        return decodedCerts;
    }

    private static CertificateFactory getCertificateFactory() {
        try {
            return CertificateFactory.getInstance(XMLX509Certificate.JCA_CERT_ID);
        } catch (CertificateException e) {
            return null;
        }
    }

    private static X509Certificate decodeX509Certificate(CertificateFactory certificateFactory, byte[] bytes) throws CertificateException {
        if (certificateFactory != null) {
            return (X509Certificate) certificateFactory.generateCertificate(new ByteArrayInputStream(bytes));
        }
        return OpenSSLX509Certificate.fromX509Der(bytes);
    }

    static String getServerX509KeyType(long sslCipherNative) throws SSLException {
        String kx_name = NativeCrypto.SSL_CIPHER_get_kx_name(sslCipherNative);
        if (kx_name.equals("RSA") || kx_name.equals("DHE_RSA") || kx_name.equals("ECDHE_RSA")) {
            return "RSA";
        }
        if (kx_name.equals("ECDHE_ECDSA")) {
            return KEY_TYPE_EC;
        }
        return null;
    }

    static String getClientKeyType(byte clientCertificateType) {
        switch (clientCertificateType) {
            case 1:
                return "RSA";
            case 64:
                return KEY_TYPE_EC;
            default:
                return null;
        }
    }

    static String getClientKeyTypeFromSignatureAlg(int signatureAlg) {
        switch (NativeCrypto.SSL_get_signature_algorithm_key_type(signatureAlg)) {
            case 6:
                return "RSA";
            case 408:
                return KEY_TYPE_EC;
            default:
                return null;
        }
    }

    static Set<String> getSupportedClientKeyTypes(byte[] clientCertificateTypes, int[] signatureAlgs) {
        Set<String> fromClientCerts = new HashSet<>(clientCertificateTypes.length);
        for (byte keyTypeCode : clientCertificateTypes) {
            String keyType = getClientKeyType(keyTypeCode);
            if (keyType != null) {
                fromClientCerts.add(keyType);
            }
        }
        Set<String> fromSigAlgs = new LinkedHashSet<>(signatureAlgs.length);
        for (int signatureAlg : signatureAlgs) {
            String keyType2 = getClientKeyTypeFromSignatureAlg(signatureAlg);
            if (keyType2 != null) {
                fromSigAlgs.add(keyType2);
            }
        }
        if (clientCertificateTypes.length > 0 && signatureAlgs.length > 0) {
            fromSigAlgs.retainAll(fromClientCerts);
            return fromSigAlgs;
        }
        if (signatureAlgs.length > 0) {
            return fromSigAlgs;
        }
        return fromClientCerts;
    }

    static byte[][] encodeSubjectX509Principals(X509Certificate[] certificates) throws CertificateEncodingException {
        byte[][] principalBytes = new byte[certificates.length][];
        for (int i = 0; i < certificates.length; i++) {
            principalBytes[i] = certificates[i].getSubjectX500Principal().getEncoded();
        }
        return principalBytes;
    }

    static javax.security.cert.X509Certificate[] toCertificateChain(X509Certificate[] certificates) throws SSLPeerUnverifiedException {
        try {
            javax.security.cert.X509Certificate[] chain = new javax.security.cert.X509Certificate[certificates.length];
            for (int i = 0; i < certificates.length; i++) {
                byte[] encoded = certificates[i].getEncoded();
                chain[i] = javax.security.cert.X509Certificate.getInstance(encoded);
            }
            return chain;
        } catch (CertificateEncodingException e) {
            SSLPeerUnverifiedException sSLPeerUnverifiedException = new SSLPeerUnverifiedException(e.getMessage());
            sSLPeerUnverifiedException.initCause(sSLPeerUnverifiedException);
            throw sSLPeerUnverifiedException;
        } catch (javax.security.cert.CertificateException e2) {
            SSLPeerUnverifiedException sSLPeerUnverifiedException2 = new SSLPeerUnverifiedException(e2.getMessage());
            sSLPeerUnverifiedException2.initCause(sSLPeerUnverifiedException2);
            throw sSLPeerUnverifiedException2;
        }
    }

    static int calculateOutNetBufSize(int pendingBytes) {
        return Math.min(16709, Math.min(MAX_ENCRYPTION_OVERHEAD_DIFF, pendingBytes) + 86);
    }

    static SSLHandshakeException toSSLHandshakeException(Throwable e) {
        if (e instanceof SSLHandshakeException) {
            return (SSLHandshakeException) e;
        }
        return (SSLHandshakeException) new SSLHandshakeException(e.getMessage()).initCause(e);
    }

    static SSLException toSSLException(Throwable e) {
        if (e instanceof SSLException) {
            return (SSLException) e;
        }
        return new SSLException(e);
    }

    static String toProtocolString(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        return new String(bytes, US_ASCII);
    }

    static byte[] toProtocolBytes(String protocol) {
        if (protocol == null) {
            return null;
        }
        return protocol.getBytes(US_ASCII);
    }

    static String[] decodeProtocols(byte[] protocols) {
        String str;
        String string;
        if (protocols.length == 0) {
            return EmptyArray.STRING;
        }
        int numProtocols = 0;
        int i = 0;
        while (i < protocols.length) {
            int protocolLength = protocols[i];
            if (protocolLength < 0 || protocolLength > protocols.length - i) {
                StringBuilder sb = new StringBuilder();
                sb.append("Protocol has invalid length (");
                sb.append(protocolLength);
                sb.append(" at position ");
                sb.append(i);
                sb.append("): ");
                if (protocols.length < 50) {
                    string = Arrays.toString(protocols);
                } else {
                    string = protocols.length + " byte array";
                }
                sb.append(string);
                throw new IllegalArgumentException(sb.toString());
            }
            numProtocols++;
            i += protocolLength + 1;
        }
        String[] decoded = new String[numProtocols];
        int i2 = 0;
        int d = 0;
        while (i2 < protocols.length) {
            int protocolLength2 = protocols[i2];
            int d2 = d + 1;
            if (protocolLength2 > 0) {
                str = new String(protocols, i2 + 1, protocolLength2, US_ASCII);
            } else {
                str = "";
            }
            decoded[d] = str;
            i2 += protocolLength2 + 1;
            d = d2;
        }
        return decoded;
    }

    static byte[] encodeProtocols(String[] protocols) {
        if (protocols == null) {
            throw new IllegalArgumentException("protocols array must be non-null");
        }
        if (protocols.length == 0) {
            return EmptyArray.BYTE;
        }
        int length = 0;
        for (int i = 0; i < protocols.length; i++) {
            if (protocols[i] == null) {
                throw new IllegalArgumentException("protocol[" + i + "] is null");
            }
            int protocolLength = protocols[i].length();
            if (protocolLength == 0 || protocolLength > 255) {
                throw new IllegalArgumentException("protocol[" + i + "] has invalid length: " + protocolLength);
            }
            length += protocolLength + 1;
        }
        byte[] data = new byte[length];
        int dataIndex = 0;
        int i2 = 0;
        while (i2 < protocols.length) {
            String protocol = protocols[i2];
            int protocolLength2 = protocol.length();
            int dataIndex2 = dataIndex + 1;
            data[dataIndex] = (byte) protocolLength2;
            int ci = 0;
            while (ci < protocolLength2) {
                char c = protocol.charAt(ci);
                if (c <= 127) {
                    data[dataIndex2] = (byte) c;
                    ci++;
                    dataIndex2++;
                } else {
                    throw new IllegalArgumentException("Protocol contains invalid character: " + c + "(protocol=" + protocol + ")");
                }
            }
            i2++;
            dataIndex = dataIndex2;
        }
        return data;
    }

    static int getEncryptedPacketLength(ByteBuffer[] buffers, int offset) {
        ByteBuffer buffer = buffers[offset];
        if (buffer.remaining() >= 5) {
            return getEncryptedPacketLength(buffer);
        }
        ByteBuffer tmp = ByteBuffer.allocate(5);
        while (true) {
            int offset2 = offset + 1;
            ByteBuffer buffer2 = buffers[offset];
            int pos = buffer2.position();
            int limit = buffer2.limit();
            if (buffer2.remaining() > tmp.remaining()) {
                buffer2.limit(tmp.remaining() + pos);
            }
            try {
                tmp.put(buffer2);
                buffer2.limit(limit);
                buffer2.position(pos);
                if (tmp.hasRemaining()) {
                    offset = offset2;
                } else {
                    tmp.flip();
                    return getEncryptedPacketLength(tmp);
                }
            } catch (Throwable th) {
                buffer2.limit(limit);
                buffer2.position(pos);
                throw th;
            }
        }
    }

    private static int getEncryptedPacketLength(ByteBuffer buffer) {
        int pos = buffer.position();
        switch (unsignedByte(buffer.get(pos))) {
            case 20:
            case 21:
            case 22:
            case 23:
                int majorVersion = unsignedByte(buffer.get(pos + 1));
                if (majorVersion == 3 && (packetLength = unsignedShort(buffer.getShort(pos + 3)) + 5) > 5) {
                }
                break;
        }
        return -1;
    }

    private static short unsignedByte(byte b) {
        return (short) (b & UByte.MAX_VALUE);
    }

    private static int unsignedShort(short s) {
        return 65535 & s;
    }

    static String[] concat(String[]... arrays) {
        int resultLength = 0;
        for (String[] strArr : arrays) {
            resultLength += strArr.length;
        }
        String[] result = new String[resultLength];
        int resultOffset = 0;
        for (String[] array : arrays) {
            System.arraycopy(array, 0, result, resultOffset, array.length);
            resultOffset += array.length;
        }
        return result;
    }

    private SSLUtils() {
    }
}
