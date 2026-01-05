package org.conscrypt;

import java.security.InvalidKeyException;
import java.security.InvalidParameterException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SignatureException;
import java.security.SignatureSpi;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

/* loaded from: classes3.dex */
public final class OpenSSLSignatureRawRSA extends SignatureSpi {
    private byte[] inputBuffer;
    private boolean inputIsTooLong;
    private int inputOffset;
    private OpenSSLKey key;

    @Override // java.security.SignatureSpi
    protected void engineUpdate(byte input) {
        int oldOffset = this.inputOffset;
        int i = oldOffset + 1;
        this.inputOffset = i;
        byte[] bArr = this.inputBuffer;
        if (i > bArr.length) {
            this.inputIsTooLong = true;
        } else {
            bArr[oldOffset] = input;
        }
    }

    @Override // java.security.SignatureSpi
    protected void engineUpdate(byte[] input, int offset, int len) {
        int oldOffset = this.inputOffset;
        int i = this.inputOffset + len;
        this.inputOffset = i;
        byte[] bArr = this.inputBuffer;
        if (i > bArr.length) {
            this.inputIsTooLong = true;
        } else {
            System.arraycopy(input, offset, bArr, oldOffset, len);
        }
    }

    @Override // java.security.SignatureSpi
    protected Object engineGetParameter(String param) throws InvalidParameterException {
        return null;
    }

    @Override // java.security.SignatureSpi
    protected void engineInitSign(PrivateKey privateKey) throws InvalidKeyException {
        if (privateKey instanceof OpenSSLRSAPrivateKey) {
            OpenSSLRSAPrivateKey rsaPrivateKey = (OpenSSLRSAPrivateKey) privateKey;
            this.key = rsaPrivateKey.getOpenSSLKey();
        } else if (privateKey instanceof RSAPrivateCrtKey) {
            RSAPrivateCrtKey rsaPrivateKey2 = (RSAPrivateCrtKey) privateKey;
            this.key = OpenSSLRSAPrivateCrtKey.getInstance(rsaPrivateKey2);
        } else if (privateKey instanceof RSAPrivateKey) {
            RSAPrivateKey rsaPrivateKey3 = (RSAPrivateKey) privateKey;
            this.key = OpenSSLRSAPrivateKey.getInstance(rsaPrivateKey3);
        } else {
            throw new InvalidKeyException("Need RSA private key");
        }
        int maxSize = NativeCrypto.RSA_size(this.key.getNativeRef());
        this.inputBuffer = new byte[maxSize];
        this.inputOffset = 0;
    }

    @Override // java.security.SignatureSpi
    protected void engineInitVerify(PublicKey publicKey) throws InvalidKeyException {
        if (publicKey instanceof OpenSSLRSAPublicKey) {
            OpenSSLRSAPublicKey rsaPublicKey = (OpenSSLRSAPublicKey) publicKey;
            this.key = rsaPublicKey.getOpenSSLKey();
        } else if (publicKey instanceof RSAPublicKey) {
            RSAPublicKey rsaPublicKey2 = (RSAPublicKey) publicKey;
            this.key = OpenSSLRSAPublicKey.getInstance(rsaPublicKey2);
        } else {
            throw new InvalidKeyException("Need RSA public key");
        }
        int maxSize = NativeCrypto.RSA_size(this.key.getNativeRef());
        this.inputBuffer = new byte[maxSize];
        this.inputOffset = 0;
    }

    @Override // java.security.SignatureSpi
    protected void engineSetParameter(String param, Object value) throws InvalidParameterException {
    }

    @Override // java.security.SignatureSpi
    protected byte[] engineSign() throws SignatureException {
        OpenSSLKey openSSLKey = this.key;
        if (openSSLKey == null) {
            throw new SignatureException("Need RSA private key");
        }
        if (this.inputIsTooLong) {
            throw new SignatureException("input length " + this.inputOffset + " != " + this.inputBuffer.length + " (modulus size)");
        }
        byte[] bArr = this.inputBuffer;
        byte[] outputBuffer = new byte[bArr.length];
        try {
            try {
                NativeCrypto.RSA_private_encrypt(this.inputOffset, bArr, outputBuffer, openSSLKey.getNativeRef(), 1);
                return outputBuffer;
            } catch (Exception ex) {
                throw new SignatureException(ex);
            }
        } finally {
            this.inputOffset = 0;
        }
    }

    @Override // java.security.SignatureSpi
    protected boolean engineVerify(byte[] sigBytes) throws SignatureException {
        OpenSSLKey openSSLKey = this.key;
        if (openSSLKey == null) {
            throw new SignatureException("Need RSA public key");
        }
        if (this.inputIsTooLong) {
            return false;
        }
        int length = sigBytes.length;
        byte[] bArr = this.inputBuffer;
        if (length > bArr.length) {
            throw new SignatureException("Input signature length is too large: " + sigBytes.length + " > " + this.inputBuffer.length);
        }
        byte[] outputBuffer = new byte[bArr.length];
        try {
            try {
                try {
                    boolean z = true;
                    int resultSize = NativeCrypto.RSA_public_decrypt(sigBytes.length, sigBytes, outputBuffer, openSSLKey.getNativeRef(), 1);
                    if (resultSize != this.inputOffset) {
                        z = false;
                    }
                    boolean matches = z;
                    for (int i = 0; i < resultSize; i++) {
                        if (this.inputBuffer[i] != outputBuffer[i]) {
                            matches = false;
                        }
                    }
                    return matches;
                } finally {
                    this.inputOffset = 0;
                }
            } catch (SignatureException e) {
                throw e;
            } catch (Exception e2) {
                return false;
            }
        } catch (Exception ex) {
            throw new SignatureException(ex);
        }
    }
}
