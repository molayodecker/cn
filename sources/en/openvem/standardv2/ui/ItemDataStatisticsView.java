package en.openvem.standardv2.ui;

import en.openvem.standardv2.model.DataListModel;
import en.openvem.standardv2.model.DataStatisticsModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface ItemDataStatisticsView {
    void setIndicatorViewPagerData(List<DataStatisticsModel> layer_data, List<DataListModel> goods_data);

    void setViewPager(int pos);
}
