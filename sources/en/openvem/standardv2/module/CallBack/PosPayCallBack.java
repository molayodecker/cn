package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.PosPayInterface;

/* loaded from: classes3.dex */
public class PosPayCallBack {
    private static PosPayInterface callBack;

    public static void setCallBack(PosPayInterface orderPayInterface) {
        callBack = orderPayInterface;
    }

    public static void onPosPayFailed() {
        PosPayInterface posPayInterface = callBack;
        if (posPayInterface == null) {
            return;
        }
        posPayInterface.posPayFailed();
    }
}
