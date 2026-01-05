package en.openvem.standardv2.ui;

import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import java.io.File;
import java.util.List;

/* loaded from: classes.dex */
public interface HomeBigView {
    void dismissFlipper();

    void hideGv();

    void hidePlayer();

    void initBanner(List<?> images);

    void initData(List<GoodsDataModel> data);

    void initListData(final List<CategroyDataModel> data);

    void notifyChanged();

    void setTem(String tem, String hum);

    void showFlipper();

    void showLuckyDialog(List<String> data, List<GoodsDataModel> goods_data);

    void showPayDialog(List<GoodsDataModel> data, int pos);

    void startDetailPlayer(List<GSYVideoModel> myvideoList, File appDir);
}
