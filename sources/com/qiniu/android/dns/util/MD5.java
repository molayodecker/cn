package com.qiniu.android.dns.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;

/* loaded from: classes2.dex */
public class MD5 {
    public static String encrypt(String s) throws NoSuchAlgorithmException {
        try {
            MessageDigest digest = MessageDigest.getInstance(MessageDigestAlgorithms.MD5);
            digest.update(s.getBytes());
            return Hex.encodeHexString(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}
