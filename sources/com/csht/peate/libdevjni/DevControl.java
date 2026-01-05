package com.csht.peate.libdevjni;

/* loaded from: classes2.dex */
public class DevControl {
    static {
        try {
            System.loadLibrary("hardcontrol");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static native void devClose();

    public static native int devCtrl(int i, int i2);

    public static native int devOpen();

    public static native String uidRead();
}
