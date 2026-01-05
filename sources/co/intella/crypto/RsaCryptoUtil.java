package co.intella.crypto;

import co.intella.net.Constant;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

/* loaded from: classes2.dex */
public class RsaCryptoUtil {
    public static String sign(String data, PrivateKey privateKey) throws Exception {
        byte[] signData = data.getBytes("UTF-8");
        Signature signer = Signature.getInstance(Constant.SIGN_MODE);
        signer.initSign(privateKey);
        signer.update(signData);
        return Base64.encode(signer.sign());
    }

    public static boolean verify(byte[] signData, byte[] data, PublicKey publicKey) throws Exception {
        Signature signer = Signature.getInstance(Constant.SIGN_MODE);
        signer.initVerify(publicKey);
        signer.update(data);
        return signer.verify(signData);
    }

    public static byte[] encrypt(String data, PublicKey publicKey) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(1, publicKey);
            byte[] encryptedData = cipher.doFinal(data.getBytes("UTF-8"));
            return encryptedData;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String decrypt(byte[] data, PrivateKey privateKey) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        try {
            Cipher cipher = Cipher.getInstance(Constant.RSA);
            cipher.init(2, privateKey);
            byte[] decryptData = cipher.doFinal(data);
            return new String(decryptData);
        } catch (Exception e) {
            return e.toString();
        }
    }
}
