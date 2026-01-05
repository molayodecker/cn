package org.apache.http.impl.cookie;

import java.util.BitSet;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import org.apache.http.cookie.ClientCookie;
import org.apache.http.cookie.CommonCookieAttributeHandler;
import org.apache.http.message.ParserCursor;

/* loaded from: classes3.dex */
public class LaxExpiresHandler extends AbstractCookieAttributeHandler implements CommonCookieAttributeHandler {
    private static final Pattern DAY_OF_MONTH_PATTERN;
    private static final BitSet DELIMS;
    private static final Map<String, Integer> MONTHS;
    private static final Pattern MONTH_PATTERN;
    private static final Pattern TIME_PATTERN;
    static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final Pattern YEAR_PATTERN;

    static {
        BitSet bitSet = new BitSet();
        bitSet.set(9);
        for (int b = 32; b <= 47; b++) {
            bitSet.set(b);
        }
        for (int b2 = 59; b2 <= 64; b2++) {
            bitSet.set(b2);
        }
        for (int b3 = 91; b3 <= 96; b3++) {
            bitSet.set(b3);
        }
        for (int b4 = 123; b4 <= 126; b4++) {
            bitSet.set(b4);
        }
        DELIMS = bitSet;
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>(12);
        map.put("jan", 0);
        map.put("feb", 1);
        map.put("mar", 2);
        map.put("apr", 3);
        map.put("may", 4);
        map.put("jun", 5);
        map.put("jul", 6);
        map.put("aug", 7);
        map.put("sep", 8);
        map.put("oct", 9);
        map.put("nov", 10);
        map.put("dec", 11);
        MONTHS = map;
        TIME_PATTERN = Pattern.compile("^([0-9]{1,2}):([0-9]{1,2}):([0-9]{1,2})([^0-9].*)?$");
        DAY_OF_MONTH_PATTERN = Pattern.compile("^([0-9]{1,2})([^0-9].*)?$");
        MONTH_PATTERN = Pattern.compile("^(jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)(.*)?$", 2);
        YEAR_PATTERN = Pattern.compile("^([0-9]{2,4})([^0-9].*)?$");
    }

    /* JADX WARN: Can't wrap try/catch for region: R(4:(3:68|6|(2:71|8)(7:(2:10|(4:74|12|89|84)(1:73))(1:72)|(2:14|(4:77|16|88|84)(1:76))(1:75)|(2:18|(4:80|20|87|84)(2:79|21))(1:78)|(2:23|(5:83|25|26|86|84)(1:82))(1:81)|27|85|84))|66|3|4) */
    @Override // org.apache.http.cookie.CookieAttributeHandler
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void parse(org.apache.http.cookie.SetCookie r22, java.lang.String r23) throws org.apache.http.cookie.MalformedCookieException, java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 406
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: org.apache.http.impl.cookie.LaxExpiresHandler.parse(org.apache.http.cookie.SetCookie, java.lang.String):void");
    }

    private void skipDelims(CharSequence buf, ParserCursor cursor) {
        int pos = cursor.getPos();
        int indexFrom = cursor.getPos();
        int indexTo = cursor.getUpperBound();
        for (int i = indexFrom; i < indexTo; i++) {
            char current = buf.charAt(i);
            if (!DELIMS.get(current)) {
                break;
            }
            pos++;
        }
        cursor.updatePos(pos);
    }

    private void copyContent(CharSequence buf, ParserCursor cursor, StringBuilder dst) {
        int pos = cursor.getPos();
        int indexFrom = cursor.getPos();
        int indexTo = cursor.getUpperBound();
        for (int i = indexFrom; i < indexTo; i++) {
            char current = buf.charAt(i);
            if (DELIMS.get(current)) {
                break;
            }
            pos++;
            dst.append(current);
        }
        cursor.updatePos(pos);
    }

    @Override // org.apache.http.cookie.CommonCookieAttributeHandler
    public String getAttributeName() {
        return ClientCookie.EXPIRES_ATTR;
    }
}
