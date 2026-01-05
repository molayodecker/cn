package en.openvem.standardv2.module.CallBack;

import android.util.Log;
import en.openvem.standardv2.module.interfase.GoodsDataUpdateInterfase;
import org.json.JSONArray;

/* loaded from: classes3.dex */
public class GoodsDataUpdataCallBack {
    private static GoodsDataUpdateInterfase goodsDataUpdateInterfase;

    public static void setCallBack(GoodsDataUpdateInterfase callBack) {
        goodsDataUpdateInterfase = callBack;
    }

    public static void doCallBackMethod(String code, int code_status) {
        GoodsDataUpdateInterfase goodsDataUpdateInterfase2 = goodsDataUpdateInterfase;
        if (goodsDataUpdateInterfase2 == null) {
            return;
        }
        goodsDataUpdateInterfase2.update(code, code_status);
    }

    public static void updateStock(JSONArray data) {
        Log.e("GoodsDataUpdataCallBack", "updateStock start");
        GoodsDataUpdateInterfase goodsDataUpdateInterfase2 = goodsDataUpdateInterfase;
        if (goodsDataUpdateInterfase2 == null) {
            return;
        }
        goodsDataUpdateInterfase2.updateStock(data);
        Log.e("GoodsDataUpdataCallBack", "updateStock end");
    }

    public static void doCallBackMethod() {
        GoodsDataUpdateInterfase goodsDataUpdateInterfase2 = goodsDataUpdateInterfase;
        if (goodsDataUpdateInterfase2 == null) {
            return;
        }
        goodsDataUpdateInterfase2.update();
    }

    public static void doPostTem(String tem, String hum) {
        GoodsDataUpdateInterfase goodsDataUpdateInterfase2 = goodsDataUpdateInterfase;
        if (goodsDataUpdateInterfase2 == null) {
            return;
        }
        goodsDataUpdateInterfase2.postTem(tem, hum);
    }
}
