package com.tbtech.lynn.sell.c;

/* loaded from: classes2.dex */
public final class q {
    private static final char a = 191;

    public static String a(String str) {
        if (str == null) {
            return "";
        }
        char[] charArray = str.toCharArray();
        for (int i = 0; i < charArray.length; i++) {
            charArray[i] = (char) (charArray[i] + a);
        }
        return String.valueOf(charArray);
    }

    public static String b(String str) {
        if (str == null) {
            return "";
        }
        char[] charArray = str.toCharArray();
        for (int i = 0; i < charArray.length; i++) {
            charArray[i] = (char) (charArray[i] - 191);
        }
        return String.valueOf(charArray);
    }
}
