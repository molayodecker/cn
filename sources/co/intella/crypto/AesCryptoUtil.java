package co.intella.crypto;

import co.intella.model.IntegratedResponseBody;
import co.intella.net.Constant;
import com.google.gson.Gson;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes2.dex */
public class AesCryptoUtil {
    public static byte[] encrypt(SecretKey secretKey, byte[] iv, String plaintext) throws Exception {
        Cipher cipher = Cipher.getInstance(Constant.PADDING_MODE);
        cipher.init(1, secretKey, new IvParameterSpec(iv));
        return cipher.doFinal(plaintext.getBytes());
    }

    public static String decrypt(SecretKey secretKey, byte[] iv, byte[] encryptText) throws Exception {
        Cipher cipher = Cipher.getInstance(Constant.PADDING_MODE);
        cipher.init(2, secretKey, new IvParameterSpec(iv));
        byte[] decryptedText = cipher.doFinal(encryptText);
        return new String(decryptedText);
    }

    public static String decryptResponse(SecretKey secretKey, byte[] iv, String encryptResponse) throws Exception {
        if ("9995".equals(encryptResponse)) {
            return "System Error.";
        }
        IntegratedResponseBody integratedResponseBody = (IntegratedResponseBody) new Gson().fromJson(encryptResponse, IntegratedResponseBody.class);
        return decrypt(secretKey, iv, Base64.decode(integratedResponseBody.getResponse()));
    }

    public static SecretKey generateSecreteKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance(Constant.AES);
        keyGen.init(128, new SecureRandom());
        return keyGen.generateKey();
    }

    public static SecretKey generateSecreteKey(int keySize) throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance(Constant.AES);
        keyGen.init(keySize, new SecureRandom());
        return keyGen.generateKey();
    }

    public static SecretKey convertSecretKey(byte[] key) {
        return new SecretKeySpec(key, 0, key.length, Constant.AES);
    }
}
