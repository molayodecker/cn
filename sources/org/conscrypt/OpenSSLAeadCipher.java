package org.conscrypt;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.ByteBuffer;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Arrays;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import org.conscrypt.OpenSSLCipher;

/* loaded from: classes3.dex */
public abstract class OpenSSLAeadCipher extends OpenSSLCipher {
    static final int DEFAULT_TAG_SIZE_BITS = 128;
    private static int lastGlobalMessageSize = 32;
    private byte[] aad;
    byte[] buf;
    int bufCount;
    long evpAead;
    private boolean mustInitialize;
    private byte[] previousIv;
    private byte[] previousKey;
    int tagLengthInBytes;

    abstract long getEVP_AEAD(int i) throws InvalidKeyException;

    public OpenSSLAeadCipher(OpenSSLCipher.Mode mode) {
        super(mode, OpenSSLCipher.Padding.NOPADDING);
    }

    private void checkInitialization() {
        if (this.mustInitialize) {
            throw new IllegalStateException("Cannot re-use same key and IV for multiple encryptions");
        }
    }

    private boolean arraysAreEqual(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= a[i] ^ b[i];
        }
        return diff == 0;
    }

    private void expand(int i) {
        int i2 = this.bufCount;
        int i3 = i2 + i;
        byte[] bArr = this.buf;
        if (i3 <= bArr.length) {
            return;
        }
        byte[] newbuf = new byte[(i2 + i) * 2];
        System.arraycopy(bArr, 0, newbuf, 0, i2);
        this.buf = newbuf;
    }

    private void reset() {
        this.aad = null;
        int lastBufSize = lastGlobalMessageSize;
        byte[] bArr = this.buf;
        if (bArr == null) {
            this.buf = new byte[lastBufSize];
        } else {
            int i = this.bufCount;
            if (i > 0 && i != lastBufSize) {
                lastGlobalMessageSize = i;
                if (bArr.length != i) {
                    this.buf = new byte[i];
                }
            }
        }
        this.bufCount = 0;
    }

    @Override // org.conscrypt.OpenSSLCipher
    void engineInitInternal(byte[] encodedKey, AlgorithmParameterSpec params, SecureRandom random) throws NoSuchMethodException, InvalidKeyException, ClassNotFoundException, SecurityException, InvalidAlgorithmParameterException {
        byte[] iv;
        int tagLenBits;
        if (params == null) {
            iv = null;
            tagLenBits = 128;
        } else {
            GCMParameters gcmParams = Platform.fromGCMParameterSpec(params);
            if (gcmParams != null) {
                byte[] iv2 = gcmParams.getIV();
                int tLen = gcmParams.getTLen();
                iv = iv2;
                tagLenBits = tLen;
            } else if (params instanceof IvParameterSpec) {
                IvParameterSpec ivParams = (IvParameterSpec) params;
                byte[] iv3 = ivParams.getIV();
                tagLenBits = 128;
                iv = iv3;
            } else {
                iv = null;
                tagLenBits = 128;
            }
        }
        checkSupportedTagLength(tagLenBits);
        this.tagLengthInBytes = tagLenBits / 8;
        boolean encrypting = isEncrypting();
        long evp_aead = getEVP_AEAD(encodedKey.length);
        this.evpAead = evp_aead;
        int expectedIvLength = NativeCrypto.EVP_AEAD_nonce_length(evp_aead);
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
                throw new InvalidAlgorithmParameterException("Expected IV length of " + expectedIvLength + " but was " + iv.length);
            }
        }
        if (isEncrypting() && iv != null && !allowsNonceReuse()) {
            byte[] bArr = this.previousKey;
            if (bArr != null && this.previousIv != null && arraysAreEqual(bArr, encodedKey) && arraysAreEqual(this.previousIv, iv)) {
                this.mustInitialize = true;
                throw new InvalidAlgorithmParameterException("When using AEAD key and IV must not be re-used");
            }
            this.previousKey = encodedKey;
            this.previousIv = iv;
        }
        this.mustInitialize = false;
        this.iv = iv;
        reset();
    }

    void checkSupportedTagLength(int tagLenBits) throws InvalidAlgorithmParameterException {
        if (tagLenBits % 8 != 0) {
            throw new InvalidAlgorithmParameterException("Tag length must be a multiple of 8; was " + tagLenBits);
        }
    }

    boolean allowsNonceReuse() {
        return false;
    }

    @Override // org.conscrypt.OpenSSLCipher, javax.crypto.CipherSpi
    protected int engineDoFinal(byte[] input, int inputOffset, int inputLen, byte[] output, int outputOffset) throws BadPaddingException, IllegalBlockSizeException, ShortBufferException {
        if (output != null && getOutputSizeForFinal(inputLen) > output.length - outputOffset) {
            throw new ShortBufferException("Insufficient output space");
        }
        return super.engineDoFinal(input, inputOffset, inputLen, output, outputOffset);
    }

    @Override // org.conscrypt.OpenSSLCipher
    int updateInternal(byte[] input, int inputOffset, int inputLen, byte[] output, int outputOffset, int maximumLen) throws ShortBufferException {
        checkInitialization();
        if (this.buf == null) {
            throw new IllegalStateException("Cipher not initialized");
        }
        ArrayUtils.checkOffsetAndCount(input.length, inputOffset, inputLen);
        if (inputLen > 0) {
            expand(inputLen);
            System.arraycopy(input, inputOffset, this.buf, this.bufCount, inputLen);
            this.bufCount += inputLen;
            return 0;
        }
        return 0;
    }

    private void throwAEADBadTagExceptionIfAvailable(String message, Throwable cause) throws BadPaddingException, NoSuchMethodException, SecurityException {
        try {
            Constructor<?> aeadBadTagConstructor = Class.forName("javax.crypto.AEADBadTagException").getConstructor(String.class);
            BadPaddingException badTagException = null;
            try {
                badTagException = (BadPaddingException) aeadBadTagConstructor.newInstance(message);
                badTagException.initCause(cause);
            } catch (IllegalAccessException e) {
            } catch (InstantiationException e2) {
            } catch (InvocationTargetException e22) {
                throw ((BadPaddingException) new BadPaddingException().initCause(e22.getTargetException()));
            }
            if (badTagException != null) {
                throw badTagException;
            }
        } catch (Exception e3) {
        }
    }

    @Override // org.conscrypt.OpenSSLCipher
    int doFinalInternal(byte[] output, int outputOffset, int maximumLen) throws IndexOutOfBoundsException, BadPaddingException, NoSuchMethodException, IllegalBlockSizeException, SecurityException, ShortBufferException {
        int bytesWritten;
        checkInitialization();
        try {
            if (isEncrypting()) {
                bytesWritten = NativeCrypto.EVP_AEAD_CTX_seal(this.evpAead, this.encodedKey, this.tagLengthInBytes, output, outputOffset, this.iv, this.buf, 0, this.bufCount, this.aad);
            } else {
                bytesWritten = NativeCrypto.EVP_AEAD_CTX_open(this.evpAead, this.encodedKey, this.tagLengthInBytes, output, outputOffset, this.iv, this.buf, 0, this.bufCount, this.aad);
            }
            if (isEncrypting()) {
                this.mustInitialize = true;
            }
            reset();
            return bytesWritten;
        } catch (BadPaddingException e) {
            throwAEADBadTagExceptionIfAvailable(e.getMessage(), e.getCause());
            throw e;
        }
    }

    @Override // org.conscrypt.OpenSSLCipher
    void checkSupportedPadding(OpenSSLCipher.Padding padding) throws NoSuchPaddingException {
        if (padding != OpenSSLCipher.Padding.NOPADDING) {
            throw new NoSuchPaddingException("Must be NoPadding for AEAD ciphers");
        }
    }

    @Override // org.conscrypt.OpenSSLCipher
    int getOutputSizeForUpdate(int inputLen) {
        return 0;
    }

    @Override // org.conscrypt.OpenSSLCipher
    int getOutputSizeForFinal(int inputLen) {
        return this.bufCount + inputLen + (isEncrypting() ? NativeCrypto.EVP_AEAD_max_overhead(this.evpAead) : 0);
    }

    @Override // javax.crypto.CipherSpi
    protected void engineUpdateAAD(byte[] input, int inputOffset, int inputLen) {
        checkInitialization();
        byte[] bArr = this.aad;
        if (bArr == null) {
            this.aad = Arrays.copyOfRange(input, inputOffset, inputOffset + inputLen);
            return;
        }
        int newSize = bArr.length + inputLen;
        byte[] newaad = new byte[newSize];
        System.arraycopy(bArr, 0, newaad, 0, bArr.length);
        System.arraycopy(input, inputOffset, newaad, this.aad.length, inputLen);
        this.aad = newaad;
    }

    @Override // javax.crypto.CipherSpi
    protected void engineUpdateAAD(ByteBuffer buf) {
        checkInitialization();
        byte[] bArr = this.aad;
        if (bArr == null) {
            byte[] bArr2 = new byte[buf.remaining()];
            this.aad = bArr2;
            buf.get(bArr2);
        } else {
            int newSize = bArr.length + buf.remaining();
            byte[] newaad = new byte[newSize];
            byte[] bArr3 = this.aad;
            System.arraycopy(bArr3, 0, newaad, 0, bArr3.length);
            buf.get(newaad, this.aad.length, buf.remaining());
            this.aad = newaad;
        }
    }
}
