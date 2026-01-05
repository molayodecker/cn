package org.conscrypt;

import java.io.ByteArrayOutputStream;
import java.security.InvalidKeyException;
import java.security.InvalidParameterException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SignatureException;
import java.security.SignatureSpi;

/* loaded from: classes3.dex */
public class OpenSSLSignatureRawECDSA extends SignatureSpi {
    private ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private OpenSSLKey key;

    @Override // java.security.SignatureSpi
    protected void engineUpdate(byte input) {
        this.buffer.write(input);
    }

    @Override // java.security.SignatureSpi
    protected void engineUpdate(byte[] input, int offset, int len) {
        this.buffer.write(input, offset, len);
    }

    @Override // java.security.SignatureSpi
    protected Object engineGetParameter(String param) throws InvalidParameterException {
        return null;
    }

    private static OpenSSLKey verifyKey(OpenSSLKey key) throws InvalidKeyException {
        int pkeyType = NativeCrypto.EVP_PKEY_type(key.getNativeRef());
        if (pkeyType != 408) {
            throw new InvalidKeyException("Non-EC key used to initialize EC signature.");
        }
        return key;
    }

    @Override // java.security.SignatureSpi
    protected void engineInitSign(PrivateKey privateKey) throws InvalidKeyException {
        this.key = verifyKey(OpenSSLKey.fromPrivateKey(privateKey));
    }

    @Override // java.security.SignatureSpi
    protected void engineInitVerify(PublicKey publicKey) throws InvalidKeyException {
        this.key = verifyKey(OpenSSLKey.fromPublicKey(publicKey));
    }

    @Override // java.security.SignatureSpi
    protected void engineSetParameter(String param, Object value) throws InvalidParameterException {
    }

    @Override // java.security.SignatureSpi
    protected byte[] engineSign() throws SignatureException {
        OpenSSLKey openSSLKey = this.key;
        if (openSSLKey == null) {
            throw new SignatureException("No key provided");
        }
        int output_size = NativeCrypto.ECDSA_size(openSSLKey.getNativeRef());
        byte[] outputBuffer = new byte[output_size];
        try {
            try {
                int bytes_written = NativeCrypto.ECDSA_sign(this.buffer.toByteArray(), outputBuffer, this.key.getNativeRef());
                if (bytes_written < 0) {
                    throw new SignatureException("Could not compute signature.");
                }
                if (bytes_written != output_size) {
                    byte[] newBuffer = new byte[bytes_written];
                    System.arraycopy(outputBuffer, 0, newBuffer, 0, bytes_written);
                    outputBuffer = newBuffer;
                }
                return outputBuffer;
            } catch (Exception ex) {
                throw new SignatureException(ex);
            }
        } finally {
            this.buffer.reset();
        }
    }

    @Override // java.security.SignatureSpi
    protected boolean engineVerify(byte[] sigBytes) throws SignatureException {
        if (this.key == null) {
            throw new SignatureException("No key provided");
        }
        try {
            try {
                int result = NativeCrypto.ECDSA_verify(this.buffer.toByteArray(), sigBytes, this.key.getNativeRef());
                if (result == -1) {
                    throw new SignatureException("Could not verify signature.");
                }
                return result == 1;
            } catch (Exception ex) {
                throw new SignatureException(ex);
            }
        } finally {
            this.buffer.reset();
        }
    }
}
