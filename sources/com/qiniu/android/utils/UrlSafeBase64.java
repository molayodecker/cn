package com.qiniu.android.utils;

import android.util.Base64;
import java.io.UnsupportedEncodingException;

/* loaded from: classes2.dex */
public final class UrlSafeBase64 {
    public static String encodeToString(String data) {
        try {
            return encodeToString(data.getBytes(com.qiniu.android.common.Constants.UTF_8));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String encodeToString(byte[] data) {
        return Base64.encodeToString(data, 10);
    }

    public static byte[] decode(String data) {
        try {
            return Base64.decode(data, 10);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
