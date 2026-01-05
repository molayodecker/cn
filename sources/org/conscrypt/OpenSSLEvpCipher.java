package org.conscrypt;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import org.conscrypt.NativeRef;
import org.conscrypt.OpenSSLCipher;

/* loaded from: classes3.dex */
public abstract class OpenSSLEvpCipher extends OpenSSLCipher {
    private boolean calledUpdate;
    private final NativeRef.EVP_CIPHER_CTX cipherCtx;
    private int modeBlockSize;

    abstract String getCipherName(int i, OpenSSLCipher.Mode mode);

    public OpenSSLEvpCipher(OpenSSLCipher.Mode mode, OpenSSLCipher.Padding padding) {
        super(mode, padding);
        this.cipherCtx = new NativeRef.EVP_CIPHER_CTX(NativeCrypto.EVP_CIPHER_CTX_new());
    }

    @Override // org.conscrypt.OpenSSLCipher
    void engineInitInternal(byte[] encodedKey, AlgorithmParameterSpec params, SecureRandom random) throws InvalidKeyException, InvalidAlgorithmParameterException {
        byte[] iv;
        if (params instanceof IvParameterSpec) {
            IvParameterSpec ivParams = (IvParameterSpec) params;
            iv = ivParams.getIV();
        } else {
            iv = null;
        }
        long cipherType = NativeCrypto.EVP_get_cipherbyname(getCipherName(encodedKey.length, this.mode));
        if (cipherType == 0) {
            throw new InvalidAlgorithmParameterException("Cannot find name for key length = " + (encodedKey.length * 8) + " and mode = " + this.mode);
        }
        boolean encrypting = isEncrypting();
        int expectedIvLength = NativeCrypto.EVP_CIPHER_iv_length(cipherType);
        if (iv == null && expectedIvLength != 0) {
            if (!encrypting) {
                throw new InvalidAlgorithmParameterException("IV must be specified in " + this.mode + " mode");
            }
            iv = new byte[expectedIvLength];
            if (random != null) {
                random.nextBytes(iv);
            } else {
                NativeCrypto.RAND_bytes(iv);
            }
        } else {
            if (expectedIvLength == 0 && iv != null) {
                throw new InvalidAlgorithmParameterException("IV not used in " + this.mode + " mode");
            }
            if (iv != null && iv.length != expectedIvLength) {
                throw new InvalidAlgorithmParameterException("expected IV length of " + expectedIvLength + " but was " + iv.length);
            }
        }
        byte[] iv2 = iv;
        this.iv = iv2;
        if (!supportsVariableSizeKey()) {
            NativeCrypto.EVP_CipherInit_ex(this.cipherCtx, cipherType, encodedKey, iv2, encrypting);
        } else {
            NativeCrypto.EVP_CipherInit_ex(this.cipherCtx, cipherType, null, null, encrypting);
            NativeCrypto.EVP_CIPHER_CTX_set_key_length(this.cipherCtx, encodedKey.length);
            NativeCrypto.EVP_CipherInit_ex(this.cipherCtx, 0L, encodedKey, iv2, isEncrypting());
        }
        NativeCrypto.EVP_CIPHER_CTX_set_padding(this.cipherCtx, getPadding() == OpenSSLCipher.Padding.PKCS5PADDING);
        this.modeBlockSize = NativeCrypto.EVP_CIPHER_CTX_block_size(this.cipherCtx);
        this.calledUpdate = false;
    }

    @Override // org.conscrypt.OpenSSLCipher
    int updateInternal(byte[] input, int inputOffset, int inputLen, byte[] output, int outputOffset, int maximumLen) throws ShortBufferException {
        int bytesLeft = output.length - outputOffset;
        if (bytesLeft < maximumLen) {
            throw new ShortBufferException("output buffer too small during update: " + bytesLeft + " < " + maximumLen);
        }
        int outputOffset2 = outputOffset + NativeCrypto.EVP_CipherUpdate(this.cipherCtx, output, outputOffset, input, inputOffset, inputLen);
        this.calledUpdate = true;
        return outputOffset2 - outputOffset;
    }

    @Override // org.conscrypt.OpenSSLCipher
    int doFinalInternal(byte[] output, int outputOffset, int maximumLen) throws BadPaddingException, IllegalBlockSizeException, ShortBufferException {
        int writtenBytes;
        if (!isEncrypting() && !this.calledUpdate) {
            return 0;
        }
        int bytesLeft = output.length - outputOffset;
        if (bytesLeft >= maximumLen) {
            writtenBytes = NativeCrypto.EVP_CipherFinal_ex(this.cipherCtx, output, outputOffset);
        } else {
            byte[] lastBlock = new byte[maximumLen];
            int writtenBytes2 = NativeCrypto.EVP_CipherFinal_ex(this.cipherCtx, lastBlock, 0);
            if (writtenBytes2 > bytesLeft) {
                throw new ShortBufferException("buffer is too short: " + writtenBytes2 + " > " + bytesLeft);
            }
            if (writtenBytes2 > 0) {
                System.arraycopy(lastBlock, 0, output, outputOffset, writtenBytes2);
            }
            writtenBytes = writtenBytes2;
        }
        reset();
        return (outputOffset + writtenBytes) - outputOffset;
    }

    @Override // org.conscrypt.OpenSSLCipher
    int getOutputSizeForFinal(int inputLen) {
        if (this.modeBlockSize == 1) {
            return inputLen;
        }
        int buffered = NativeCrypto.get_EVP_CIPHER_CTX_buf_len(this.cipherCtx);
        if (getPadding() == OpenSSLCipher.Padding.NOPADDING) {
            return buffered + inputLen;
        }
        boolean finalUsed = NativeCrypto.get_EVP_CIPHER_CTX_final_used(this.cipherCtx);
        int totalLen = inputLen + buffered + (finalUsed ? this.modeBlockSize : 0);
        int totalLen2 = totalLen + ((totalLen % this.modeBlockSize != 0 || isEncrypting()) ? this.modeBlockSize : 0);
        return totalLen2 - (totalLen2 % this.modeBlockSize);
    }

    @Override // org.conscrypt.OpenSSLCipher
    int getOutputSizeForUpdate(int inputLen) {
        return getOutputSizeForFinal(inputLen);
    }

    private void reset() {
        NativeCrypto.EVP_CipherInit_ex(this.cipherCtx, 0L, this.encodedKey, this.iv, isEncrypting());
        this.calledUpdate = false;
    }
}
