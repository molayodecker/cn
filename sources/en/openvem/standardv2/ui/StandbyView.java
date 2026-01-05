package en.openvem.standardv2.ui;

import en.openvem.standardv2.model.AdDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import java.util.List;

/* loaded from: classes.dex */
public interface StandbyView {
    void initData(List<GoodsDataModel> data);

    void initView(List<AdDataModel> adData);

    void startPlay(int pos, String url);
}
