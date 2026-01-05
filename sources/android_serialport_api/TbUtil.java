package android_serialport_api;

import en.openvem.standardv2.module.main.MyApplication;

/* loaded from: classes2.dex */
public class TbUtil {
    public static TbUtil instance;

    public static TbUtil getInstance() {
        if (instance == null) {
            instance = new TbUtil();
        }
        return instance;
    }

    public void initTb() {
        try {
            MyApplication.getInstance().initTbSdk(0, 4800, 250);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
