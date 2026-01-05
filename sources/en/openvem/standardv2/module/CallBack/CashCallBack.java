package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.CashInterfase;

/* loaded from: classes3.dex */
public class CashCallBack {
    private static CashInterfase cashInterfase;

    public static void setCallBack(CashInterfase callBack) {
        cashInterfase = callBack;
    }

    public static void pay(double count) {
        CashInterfase cashInterfase2 = cashInterfase;
        if (cashInterfase2 == null) {
            return;
        }
        cashInterfase2.pay(count);
    }

    public static void pay(String pay_code) {
        CashInterfase cashInterfase2 = cashInterfase;
        if (cashInterfase2 == null) {
            return;
        }
        cashInterfase2.pay(pay_code);
    }

    public static void pay() {
        CashInterfase cashInterfase2 = cashInterfase;
        if (cashInterfase2 == null) {
            return;
        }
        cashInterfase2.pay();
    }

    public static void yedPay() {
        CashInterfase cashInterfase2 = cashInterfase;
        if (cashInterfase2 == null) {
            return;
        }
        cashInterfase2.yedPay();
    }
}
