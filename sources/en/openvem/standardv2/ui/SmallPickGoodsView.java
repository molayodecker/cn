package en.openvem.standardv2.ui;

import en.openvem.standardv2.model.GoodsDataModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface SmallPickGoodsView {
    List<GoodsDataModel> selectGoods(String code, int boxId, int goods_num, List<GoodsDataModel> list);

    void showPickGoods(List<GoodsDataModel> data, int order_id, String order_no, String pickup_code);

    void showToast(String msg);
}
