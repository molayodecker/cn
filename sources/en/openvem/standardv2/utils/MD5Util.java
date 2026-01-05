package en.openvem.standardv2.utils;

import en.openvem.standardv2.config.ConfigUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class MD5Util {
    private static final char[] HEX_DIGITS = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};

    public static String getSign(JSONObject params) {
        try {
            String sign = SortUtils.formatUrlParam(SortUtils.jsonToHashMap(params), "UTF-8", true) + "&key=" + ConfigUtil.API_KEY;
            String md5 = encryptMd5(sign).toUpperCase();
            return md5;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String encryptMd5(String string) throws UnsupportedEncodingException {
        return encryptMd5(string, "UTF-8");
    }

    public static String encryptMd5(String string, String charSet) throws UnsupportedEncodingException {
        return new String(Hex.encodeHex(DigestUtils.md5(string.getBytes(charSet))));
    }

    public static String toHexString(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (int i = 0; i < b.length; i++) {
            char[] cArr = HEX_DIGITS;
            sb.append(cArr[(b[i] & 240) >>> 4]);
            sb.append(cArr[b[i] & 15]);
        }
        return sb.toString();
    }

    public static String getFileMD5(File file) throws NoSuchAlgorithmException, IOException {
        if (!file.isFile()) {
            return null;
        }
        byte[] buffer = new byte[1024];
        try {
            MessageDigest digest = MessageDigest.getInstance(MessageDigestAlgorithms.MD5);
            FileInputStream in = new FileInputStream(file);
            while (true) {
                int len = in.read(buffer, 0, 1024);
                if (len != -1) {
                    digest.update(buffer, 0, len);
                } else {
                    in.close();
                    BigInteger bigInt = new BigInteger(1, digest.digest());
                    return bigInt.toString(16);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String md5sum(String filename) throws NoSuchAlgorithmException, IOException {
        byte[] buffer = new byte[1024];
        try {
            InputStream fis = new FileInputStream(filename);
            MessageDigest md5 = MessageDigest.getInstance(MessageDigestAlgorithms.MD5);
            while (true) {
                int numRead = fis.read(buffer);
                if (numRead > 0) {
                    md5.update(buffer, 0, numRead);
                } else {
                    fis.close();
                    return toHexString(md5.digest());
                }
            }
        } catch (Exception e) {
            System.out.println("error");
            return null;
        }
    }
}
