package en.openvem.standardv2.ui;

import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import en.openvem.standardv2.model.GoodsDataModel;
import java.util.List;

/* loaded from: classes.dex */
public interface GiftView {
    void dismissFlipper();

    void hideGridView();

    void hidePlayer();

    void initBanner(List<?> images);

    void initGridViewData(List<GoodsDataModel> data);

    void notifyGridViewData();

    void restartApplication();

    void showFlipper();

    void showLuckyDialog(List<String> data, List<GoodsDataModel> goods_data);

    void showPayDialog(List<GoodsDataModel> data, int pos);

    void startDetailPlayer(List<GSYVideoModel> myvideoList);
}
