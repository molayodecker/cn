package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.ReishmentInterfase;

/* loaded from: classes3.dex */
public class ReishmentCallBack {
    private static ReishmentInterfase goodsDataUpdateInterfase;

    public static void setCallBack(ReishmentInterfase callBack) {
        goodsDataUpdateInterfase = callBack;
    }

    public static void notice() {
        ReishmentInterfase reishmentInterfase = goodsDataUpdateInterfase;
        if (reishmentInterfase == null) {
            return;
        }
        reishmentInterfase.notice();
    }
}
