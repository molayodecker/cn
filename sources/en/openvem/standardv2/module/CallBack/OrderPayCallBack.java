package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.OrderPayInterface;

/* loaded from: classes3.dex */
public class OrderPayCallBack {
    private static OrderPayInterface callBack;

    public static void setCallBack(OrderPayInterface orderPayInterface) {
        callBack = orderPayInterface;
    }

    public static void orderPaySuccess(int order_id, String order_no) {
        OrderPayInterface orderPayInterface = callBack;
        if (orderPayInterface == null) {
            return;
        }
        orderPayInterface.orderPaySuccess(order_id, order_no);
    }
}
