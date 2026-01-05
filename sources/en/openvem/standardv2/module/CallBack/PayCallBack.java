package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.PayInterfase;

/* loaded from: classes3.dex */
public class PayCallBack {
    private static PayInterfase payInterfase;

    public static void setCallBack(PayInterfase callBack) {
        payInterfase = callBack;
    }

    public static void success() {
        PayInterfase payInterfase2 = payInterfase;
        if (payInterfase2 == null) {
            return;
        }
        payInterfase2.success();
    }

    public static void doPay(String car_no) {
        PayInterfase payInterfase2 = payInterfase;
        if (payInterfase2 == null) {
            return;
        }
        payInterfase2.doPay(car_no);
    }
}
