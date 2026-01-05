package org.conscrypt;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import org.conscrypt.OpenSSLCipher;

/* loaded from: classes3.dex */
public class OpenSSLCipherChaCha20 extends OpenSSLCipher {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int BLOCK_SIZE_BYTES = 64;
    private static final int NONCE_SIZE_BYTES = 12;
    private int currentBlockConsumedBytes = 0;
    private int blockCounter = 0;

    @Override // org.conscrypt.OpenSSLCipher
    void engineInitInternal(byte[] encodedKey, AlgorithmParameterSpec params, SecureRandom random) throws InvalidKeyException, InvalidAlgorithmParameterException {
        if (params instanceof IvParameterSpec) {
            IvParameterSpec ivParams = (IvParameterSpec) params;
            if (ivParams.getIV().length != 12) {
                throw new InvalidAlgorithmParameterException("IV must be 12 bytes long");
            }
            this.iv = ivParams.getIV();
            return;
        }
        if (!isEncrypting()) {
            throw new InvalidAlgorithmParameterException("IV must be specified when decrypting");
        }
        this.iv = new byte[12];
        if (random != null) {
            random.nextBytes(this.iv);
        } else {
            NativeCrypto.RAND_bytes(this.iv);
        }
    }

    @Override // org.conscrypt.OpenSSLCipher
    int updateInternal(byte[] input, int inputOffset, int inputLen, byte[] output, int outputOffset, int maximumLen) throws ShortBufferException {
        int outputOffset2;
        int inputLenRemaining;
        int inputOffset2 = inputOffset;
        if (inputLen > output.length - outputOffset) {
            throw new ShortBufferException("Insufficient output space");
        }
        int i = this.currentBlockConsumedBytes;
        if (i > 0) {
            int len = Math.min(64 - i, inputLen);
            byte[] singleBlock = new byte[64];
            byte[] singleBlockOut = new byte[64];
            System.arraycopy(input, inputOffset2, singleBlock, this.currentBlockConsumedBytes, len);
            NativeCrypto.chacha20_encrypt_decrypt(singleBlock, 0, singleBlockOut, 0, 64, this.encodedKey, this.iv, this.blockCounter);
            System.arraycopy(singleBlockOut, this.currentBlockConsumedBytes, output, outputOffset, len);
            int i2 = this.currentBlockConsumedBytes + len;
            this.currentBlockConsumedBytes = i2;
            if (i2 < 64) {
                return len;
            }
            if (i2 == 64) {
                this.currentBlockConsumedBytes = 0;
                inputOffset2 += len;
                int inputLenRemaining2 = inputLen - len;
                this.blockCounter++;
                outputOffset2 = outputOffset + len;
                inputLenRemaining = inputLenRemaining2;
            } else {
                throw new AssertionError();
            }
        } else {
            outputOffset2 = outputOffset;
            inputLenRemaining = inputLen;
        }
        NativeCrypto.chacha20_encrypt_decrypt(input, inputOffset2, output, outputOffset2, inputLenRemaining, this.encodedKey, this.iv, this.blockCounter);
        this.currentBlockConsumedBytes = inputLenRemaining % 64;
        this.blockCounter += inputLenRemaining / 64;
        return inputLen;
    }

    @Override // org.conscrypt.OpenSSLCipher
    int doFinalInternal(byte[] output, int outputOffset, int maximumLen) throws BadPaddingException, IllegalBlockSizeException, ShortBufferException {
        reset();
        return 0;
    }

    private void reset() {
        this.blockCounter = 0;
        this.currentBlockConsumedBytes = 0;
    }

    @Override // org.conscrypt.OpenSSLCipher
    String getBaseCipherName() {
        return "ChaCha20";
    }

    @Override // org.conscrypt.OpenSSLCipher
    void checkSupportedKeySize(int keySize) throws InvalidKeyException {
        if (keySize != 32) {
            throw new InvalidKeyException("Unsupported key size: " + keySize + " bytes (must be 32)");
        }
    }

    @Override // org.conscrypt.OpenSSLCipher
    void checkSupportedMode(OpenSSLCipher.Mode mode) throws NoSuchAlgorithmException {
        if (mode != OpenSSLCipher.Mode.NONE) {
            throw new NoSuchAlgorithmException("Mode must be NONE");
        }
    }

    @Override // org.conscrypt.OpenSSLCipher
    void checkSupportedPadding(OpenSSLCipher.Padding padding) throws NoSuchPaddingException {
        if (padding != OpenSSLCipher.Padding.NOPADDING) {
            throw new NoSuchPaddingException("Must be NoPadding");
        }
    }

    @Override // org.conscrypt.OpenSSLCipher
    int getCipherBlockSize() {
        return 0;
    }

    @Override // org.conscrypt.OpenSSLCipher
    int getOutputSizeForFinal(int inputLen) {
        return inputLen;
    }

    @Override // org.conscrypt.OpenSSLCipher
    int getOutputSizeForUpdate(int inputLen) {
        return inputLen;
    }
}
