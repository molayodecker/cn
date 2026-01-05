package en.openvem.standardv2.ui;

import android.graphics.Bitmap;

/* loaded from: classes3.dex */
public interface GiftPayView {
    void dissmissDialog();

    void getOrderAlipay();

    void paySuccess(String order_no);

    void setGiftTimeText(int time);

    void showDeliverMsg(int id, String msg);

    void showError(String msg);

    void showLoading();

    void showMsg(String msg);

    void showQrCode(Bitmap bitmap);
}
