package com.tbtech.lynn.sell.c;

import com.qiniu.android.common.Constants;
import java.io.File;
import java.io.FileInputStream;

/* loaded from: classes2.dex */
public final class d {
    public static String a() {
        byte[] bArr;
        int i;
        byte[] bArr2;
        int i2;
        String str = null;
        try {
            if (new File("sys/class/net/wlan0/address").exists() && (i2 = new FileInputStream("sys/class/net/wlan0/address").read((bArr2 = new byte[8192]))) > 0) {
                str = new String(bArr2, 0, i2, Constants.UTF_8);
            }
            if ((str == null || str.length() == 0) && (i = new FileInputStream("sys/class/net/eth0/address").read((bArr = new byte[8192]))) > 0) {
                str = new String(bArr, 0, i, Constants.UTF_8);
            }
            if (str.length() == 0 || str == null) {
                return "";
            }
        } catch (Exception e) {
        }
        return str == null ? "" : str.trim();
    }
}
