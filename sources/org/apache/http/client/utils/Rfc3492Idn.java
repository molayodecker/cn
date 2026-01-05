package org.apache.http.client.utils;

import java.util.StringTokenizer;

@Deprecated
/* loaded from: classes3.dex */
public class Rfc3492Idn implements Idn {
    private static final String ACE_PREFIX = "xn--";
    private static final int base = 36;
    private static final int damp = 700;
    private static final char delimiter = '-';
    private static final int initial_bias = 72;
    private static final int initial_n = 128;
    private static final int skew = 38;
    private static final int tmax = 26;
    private static final int tmin = 1;

    private int adapt(int delta, int numpoints, boolean firsttime) {
        int d;
        if (firsttime) {
            d = delta / 700;
        } else {
            d = delta / 2;
        }
        int d2 = d + (d / numpoints);
        int k = 0;
        while (d2 > 455) {
            d2 /= 35;
            k += 36;
        }
        return ((d2 * 36) / (d2 + 38)) + k;
    }

    private int digit(char c) {
        if (c >= 'A' && c <= 'Z') {
            return c - 'A';
        }
        if (c >= 'a' && c <= 'z') {
            return c - 'a';
        }
        if (c >= '0' && c <= '9') {
            return (c - '0') + 26;
        }
        throw new IllegalArgumentException("illegal digit: " + c);
    }

    @Override // org.apache.http.client.utils.Idn
    public String toUnicode(String punycode) {
        StringBuilder unicode = new StringBuilder(punycode.length());
        StringTokenizer tok = new StringTokenizer(punycode, ".");
        while (tok.hasMoreTokens()) {
            String t = tok.nextToken();
            if (unicode.length() > 0) {
                unicode.append('.');
            }
            if (t.startsWith(ACE_PREFIX)) {
                t = decode(t.substring(4));
            }
            unicode.append(t);
        }
        return unicode.toString();
    }

    protected String decode(String s) {
        int t;
        String input = s;
        int n = 128;
        int i = 0;
        int bias = 72;
        StringBuilder output = new StringBuilder(input.length());
        int lastdelim = input.lastIndexOf(45);
        if (lastdelim != -1) {
            output.append(input.subSequence(0, lastdelim));
            input = input.substring(lastdelim + 1);
        }
        while (!input.isEmpty()) {
            int oldi = i;
            int w = 1;
            int k = 36;
            while (!input.isEmpty()) {
                char c = input.charAt(0);
                input = input.substring(1);
                int digit = digit(c);
                i += digit * w;
                if (k <= bias + 1) {
                    t = 1;
                } else {
                    int t2 = bias + 26;
                    if (k >= t2) {
                        t = 26;
                    } else {
                        t = k - bias;
                    }
                }
                if (digit < t) {
                    break;
                }
                w *= 36 - t;
                k += 36;
            }
            int k2 = i - oldi;
            bias = adapt(k2, output.length() + 1, oldi == 0);
            n += i / (output.length() + 1);
            int i2 = i % (output.length() + 1);
            output.insert(i2, (char) n);
            i = i2 + 1;
        }
        return output.toString();
    }
}
