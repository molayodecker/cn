package en.openvem.standardv2.config;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import kotlin.UByte;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;

/* loaded from: classes3.dex */
public class IntellaConfig {
    public static final String INTELLA_ACCOUNT = "S2PT90000";
    public static final String INTELLA_DEAL_PASSWORD = "9000";
    public static final String INTELLA_DEVICE_ID = "01304178";
    public static final String INTELLA_REFUND_PASSWORD = "9001";
    public static final String INTELLA_TRADE_KEY = "c4fe6b6dbe94790f232013154cb80fc5dd3ec9106d433492f20f038b1ce25656";
    public static final String INTELLA_URL = "https://a.intella.co/allpaypass/api/general";
    public static final String SQL_INTELLA_ACCOUNT = "intella_account";
    public static final String SQL_INTELLA_DEAL_PASSWORD = "intella_deal_password";
    public static final String SQL_INTELLA_REFUND_PASSWORD = "intella_refund_password";

    public static String getSHA256(String str) throws NoSuchAlgorithmException {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance(MessageDigestAlgorithms.SHA_256);
            messageDigest.update(str.getBytes("UTF-8"));
            String encodestr = byte2Hex(messageDigest.digest());
            return encodestr;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private static String byte2Hex(byte[] bytes) {
        StringBuffer stringBuffer = new StringBuffer();
        for (byte b : bytes) {
            String temp = Integer.toHexString(b & UByte.MAX_VALUE);
            if (temp.length() == 1) {
                stringBuffer.append(ConfigUtil.WX_FACE_YONG_UNKNOW);
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }
}
