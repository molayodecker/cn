package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.CoinInterfase;

/* loaded from: classes3.dex */
public class CoinCallBack {
    private static CoinInterfase coinInterfase;

    public static void setCallBack(CoinInterfase callBack) {
        coinInterfase = callBack;
    }

    public static void coinData(int count) {
        CoinInterfase coinInterfase2 = coinInterfase;
        if (coinInterfase2 == null) {
            return;
        }
        coinInterfase2.coinData(count);
    }
}
