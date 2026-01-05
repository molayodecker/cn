package en.openvem.standardv2.ui;

import android.graphics.Bitmap;
import en.openvem.standardv2.model.GetOrderModel;

/* loaded from: classes.dex */
public interface SmallAccountView {
    void back();

    void deliver(int order_id, String order_no);

    void paySuccess(int order_id, String order_no);

    void readICButtonListener();

    void setAlipayBitmap(Bitmap bitmap);

    void setAlipayError(String msg);

    void setCoupos(boolean status);

    void setOrderTime(String msg);

    void setSimpleDraweeView(String uri);

    void setTotalPrice(String code, String totalPrice, String disAmount);

    void setTotalPriceAndNumber(String number, String price);

    void showCashDialog(double msg);

    void showCouponsDialog(String order_no);

    void showPayMentDialog(GetOrderModel getOrderModel);

    void showPosDialog(GetOrderModel getOrderModel, String m, boolean isClick);

    void showSmokePosDialog(GetOrderModel getOrderModel, String m, boolean isClick);

    void showWxPayScanDialog(GetOrderModel getOrderModel);

    void showYedPayDialog(GetOrderModel getOrderModel, String m);

    void startServie(int order_id, String url);

    void stopProgressSpinner();
}
