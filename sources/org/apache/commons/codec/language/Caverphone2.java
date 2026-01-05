package org.apache.commons.codec.language;

import com.google.android.exoplayer2.text.ttml.TtmlNode;
import com.qiniu.android.utils.Constants;
import en.openvem.standardv2.config.ConfigUtil;
import java.util.Locale;

/* loaded from: classes3.dex */
public class Caverphone2 extends AbstractCaverphone {
    private static final String TEN_1 = "1111111111";

    @Override // org.apache.commons.codec.StringEncoder
    public String encode(String source) {
        if (source != null && source.length() != 0) {
            String txt = source.toLowerCase(Locale.ENGLISH);
            return (txt.replaceAll("[^a-z]", "").replaceAll("e$", "").replaceAll("^cough", "cou2f").replaceAll("^rough", "rou2f").replaceAll("^tough", "tou2f").replaceAll("^enough", "enou2f").replaceAll("^trough", "trou2f").replaceAll("^gn", "2n").replaceAll("mb$", "m2").replaceAll("cq", "2q").replaceAll("ci", "si").replaceAll("ce", "se").replaceAll("cy", "sy").replaceAll("tch", "2ch").replaceAll("c", "k").replaceAll("q", "k").replaceAll("x", "k").replaceAll("v", "f").replaceAll("dg", Constants.NETWORK_CLASS_2_G).replaceAll("tio", "sio").replaceAll("tia", "sia").replaceAll("d", "t").replaceAll("ph", "fh").replaceAll("b", TtmlNode.TAG_P).replaceAll("sh", "s2").replaceAll("z", "s").replaceAll("^[aeiou]", "A").replaceAll("[aeiou]", "3").replaceAll("j", "y").replaceAll("^y3", "Y3").replaceAll("^y", "A").replaceAll("y", "3").replaceAll("3gh3", "3kh3").replaceAll("gh", "22").replaceAll("g", "k").replaceAll("s+", "S").replaceAll("t+", "T").replaceAll("p+", com.sun.org.apache.xml.internal.security.utils.Constants._TAG_P).replaceAll("k+", "K").replaceAll("f+", "F").replaceAll("m+", "M").replaceAll("n+", "N").replaceAll("w3", "W3").replaceAll("wh3", "Wh3").replaceAll("w$", "3").replaceAll("w", ConfigUtil.WX_FACE_YONG_NOT).replaceAll("^h", "A").replaceAll("h", ConfigUtil.WX_FACE_YONG_NOT).replaceAll("r3", "R3").replaceAll("r$", "3").replaceAll("r", ConfigUtil.WX_FACE_YONG_NOT).replaceAll("l3", "L3").replaceAll("l$", "3").replaceAll("l", ConfigUtil.WX_FACE_YONG_NOT).replaceAll(ConfigUtil.WX_FACE_YONG_NOT, "").replaceAll("3$", "A").replaceAll("3", "") + TEN_1).substring(0, TEN_1.length());
        }
        return TEN_1;
    }
}
