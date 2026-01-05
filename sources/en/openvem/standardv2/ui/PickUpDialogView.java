package en.openvem.standardv2.ui;

import en.openvem.standardv2.model.GoodsDataModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface PickUpDialogView {
    void dismiss();

    void showPickUpDialog();

    void showPickUpDialogList(List<GoodsDataModel> list);

    void showPickuoDeliverStatus(int imageId, String msg);

    void showToast(String msg);
}
