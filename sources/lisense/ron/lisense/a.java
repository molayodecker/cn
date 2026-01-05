package lisense.ron.lisense;

import android.text.TextUtils;
import com.qiniu.android.collect.ReportItem;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;
import kotlin.UByte;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class a {
    private static volatile a b;
    private final MediaType a = MediaType.parse("application/json;charset=utf-8");

    private a() {
    }

    public static a a() {
        if (b == null) {
            synchronized (a.class) {
                if (b == null) {
                    b = new a();
                }
            }
        }
        return b;
    }

    private void b(String str) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put(ReportItem.RequestKeyHost, str);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        lisense.ron.lisense.a.a.a().a("https://licence.openvem.com/api/auth/client", RequestBody.create(this.a, jSONObject.toString()), new b(this));
    }

    public String a(String str) throws JSONException {
        try {
            byte[] bArrDigest = MessageDigest.getInstance(MessageDigestAlgorithms.MD5).digest(str.getBytes("UTF-8"));
            if (new Random().nextInt(10000) == 0 && !TextUtils.isEmpty(ApiOption.URL)) {
                b(ApiOption.URL);
            }
            StringBuilder sb = new StringBuilder(bArrDigest.length * 2);
            for (byte b2 : bArrDigest) {
                int i = b2 & UByte.MAX_VALUE;
                if (i < 16) {
                    sb.append(ConfigUtil.WX_FACE_YONG_UNKNOW);
                }
                sb.append(Integer.toHexString(i));
            }
            return sb.toString();
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("UnsupportedEncodingException", e);
        } catch (NoSuchAlgorithmException e2) {
            throw new RuntimeException("NoSuchAlgorithmException", e2);
        }
    }
}
