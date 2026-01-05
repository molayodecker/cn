package en.openvem.standardv2.ui;

import en.openvem.standardv2.model.LayerDataModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface ItemReplenishmentView {
    void dismissDialogLoading();

    int getSelect();

    void hideDataView();

    void notifyChanged();

    void setIndicatorViewPagerData(List<LayerDataModel> layer_data);

    void showDataView();

    void showDialogLoading(String text);
}
