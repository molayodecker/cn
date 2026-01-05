package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.MotorTestInterfase;

/* loaded from: classes3.dex */
public class MotorTestCallBack {
    private static MotorTestInterfase motorTestInterfase;

    public static void setCallBack(MotorTestInterfase callBack) {
        motorTestInterfase = callBack;
    }

    public static void doMotorStatus(boolean status) {
        MotorTestInterfase motorTestInterfase2 = motorTestInterfase;
        if (motorTestInterfase2 == null) {
            return;
        }
        motorTestInterfase2.motorStatus(status);
    }
}
